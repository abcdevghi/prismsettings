package com.example.xposed

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * LSPosed / Xposed entry point registered via assets/xposed_init.
 * Scopes:
 *  - com.aistudio.prismsettings.v8x9k2 (self-check verification)
 *  - com.android.settings (One UI / AOSP Settings homepage & base activity redirection)
 *  - com.android.systemui (Quick Settings gear icon hijack)
 *  - android (System-wide android.settings.SETTINGS intent routing)
 */
class PrismXposedEntry : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        when (lpparam.packageName) {
            HookStatusBridge.PRISM_PACKAGE -> hookSelf(lpparam)
            HookStatusBridge.STOCK_SETTINGS_PACKAGE -> hookSamsungSettings(lpparam)
            HookStatusBridge.SYSTEM_UI_PACKAGE -> hookSystemUi(lpparam)
            "android" -> hookSystemFramework(lpparam)
        }
    }

    private fun hookSelf(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                "com.example.xposed.HookStatusBridge",
                lpparam.classLoader,
                "isModuleActive",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        param.result = true
                    }
                }
            )
            XposedHelpers.findAndHookMethod(
                "com.example.xposed.HookStatusBridge",
                lpparam.classLoader,
                "getXposedBridgeVersion",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        param.result = XposedBridge.getXposedVersion()
                    }
                }
            )
        }.onFailure { XposedBridge.log(it) }
    }

    private fun hookSamsungSettings(lpparam: XC_LoadPackage.LoadPackageParam) {
        val candidateActivities = listOf(
            "com.android.settings.homepage.SettingsHomepageActivity",
            "com.samsung.android.settings.homepage.SecSettingsHomepageActivity",
            "com.android.settings.Settings"
        )
        candidateActivities.forEach { className ->
            runCatching {
                val clazz = XposedHelpers.findClassIfExists(className, lpparam.classLoader)
                if (clazz != null) {
                    XposedHelpers.findAndHookMethod(
                        clazz,
                        "onCreate",
                        Bundle::class.java,
                        object : XC_MethodHook() {
                            override fun beforeHookedMethod(param: MethodHookParam) {
                                val activity = param.thisObject as? Activity ?: return
                                val incoming = activity.intent ?: return
                                if (incoming.getBooleanExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, false)) {
                                    return
                                }
                                val config = readConfig(activity)
                                val shouldRedirect = config.getBoolean(
                                    HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS,
                                    true
                                )
                                if (!shouldRedirect) return

                                val forwardSub = config.getBoolean(
                                    HookStatusBridge.KEY_FORWARD_SUB_SETTINGS,
                                    true
                                )
                                val action = incoming.action
                                val isRootLaunch = action == null ||
                                    action == Intent.ACTION_MAIN ||
                                    action == "android.settings.SETTINGS"
                                if (!isRootLaunch && !forwardSub) return

                                val redirect = buildPrismIntent(action)
                                activity.startActivity(redirect)
                                activity.finish()
                            }
                        }
                    )
                }
            }.onFailure { XposedBridge.log(it) }
        }
    }

    private fun hookSystemUi(lpparam: XC_LoadPackage.LoadPackageParam) {
        // Hook SystemUI ActivityStarter implementations so QS Settings gear taps launch Prism Settings
        val starterClasses = listOf(
            "com.android.systemui.statusbar.phone.ActivityStarterImpl",
            "com.android.systemui.statusbar.phone.StatusBarActivityStarter",
            "com.android.systemui.qs.QSFooterViewController",
            "com.android.systemui.qs.footer.ui.viewmodel.FooterActionsViewModel"
        )
        starterClasses.forEach { className ->
            runCatching {
                val clazz = XposedHelpers.findClassIfExists(className, lpparam.classLoader) ?: return@forEach
                XposedBridge.hookAllMethods(clazz, "postStartActivityDismissingKeyguard", object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val intent = param.args?.firstOrNull { it is Intent } as? Intent ?: return
                        if (!isSettingsIntent(intent)) return
                        if (intent.getBooleanExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, false)) return
                        val context = extractContext(param.thisObject) ?: return
                        if (!readConfig(context).getBoolean(HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR, true)) return

                        val idx = param.args.indexOfFirst { it is Intent }
                        if (idx >= 0) {
                            param.args[idx] = buildPrismIntent(intent.action)
                        }
                    }
                })
                XposedBridge.hookAllMethods(clazz, "startActivity", object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val intent = param.args?.firstOrNull { it is Intent } as? Intent ?: return
                        if (!isSettingsIntent(intent)) return
                        if (intent.getBooleanExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, false)) return
                        val context = extractContext(param.thisObject) ?: return
                        if (!readConfig(context).getBoolean(HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR, true)) return

                        val idx = param.args.indexOfFirst { it is Intent }
                        if (idx >= 0) {
                            param.args[idx] = buildPrismIntent(intent.action)
                        }
                    }
                })
            }.onFailure { XposedBridge.log(it) }
        }
    }

    private fun hookSystemFramework(lpparam: XC_LoadPackage.LoadPackageParam) {
        // Intercept android.settings.SETTINGS intent resolution inside system_server
        runCatching {
            val clazz = XposedHelpers.findClassIfExists(
                "com.android.server.wm.ActivityStarter",
                lpparam.classLoader
            ) ?: return
            XposedBridge.hookAllMethods(clazz, "execute", object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val request = runCatching { XposedHelpers.getObjectField(param.thisObject, "mRequest") }.getOrNull()
                        ?: return
                    val intent = runCatching { XposedHelpers.getObjectField(request, "intent") as? Intent }.getOrNull()
                        ?: return
                    if (intent.getBooleanExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, false)) return
                    if (intent.action != "android.settings.SETTINGS") return
                    if (intent.component?.packageName == HookStatusBridge.PRISM_PACKAGE) return

                    val context = runCatching {
                        val service = XposedHelpers.getObjectField(param.thisObject, "mService")
                        XposedHelpers.getObjectField(service, "mContext") as? Context
                    }.getOrNull() ?: return

                    if (!readConfig(context).getBoolean(HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS, true)) {
                        return
                    }

                    intent.component = ComponentName(
                        HookStatusBridge.PRISM_PACKAGE,
                        HookStatusBridge.PRISM_MAIN_ACTIVITY
                    )
                    intent.setPackage(HookStatusBridge.PRISM_PACKAGE)
                }
            })
        }.onFailure { XposedBridge.log(it) }
    }

    private fun isSettingsIntent(intent: Intent): Boolean {
        val action = intent.action
        val pkg = intent.`package` ?: intent.component?.packageName
        return action == "android.settings.SETTINGS" ||
            pkg == HookStatusBridge.STOCK_SETTINGS_PACKAGE
    }

    private fun buildPrismIntent(originalAction: String?): Intent {
        return Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName(
                HookStatusBridge.PRISM_PACKAGE,
                HookStatusBridge.PRISM_MAIN_ACTIVITY
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (!originalAction.isNullOrBlank()) {
                putExtra(HookStatusBridge.EXTRA_TARGET_ACTION, originalAction)
            }
        }
    }

    private fun extractContext(target: Any?): Context? {
        if (target == null) return null
        if (target is Context) return target
        return runCatching { XposedHelpers.getObjectField(target, "mContext") as? Context }.getOrNull()
            ?: runCatching { XposedHelpers.getObjectField(target, "context") as? Context }.getOrNull()
    }

    private fun readConfig(context: Context): Bundle {
        return runCatching {
            val uri = Uri.parse("content://${HookStatusBridge.CONFIG_AUTHORITY}")
            context.contentResolver.call(uri, "getConfig", null, null) ?: Bundle()
        }.getOrDefault(Bundle())
    }
}
