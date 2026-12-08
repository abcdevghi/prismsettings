package com.example.xposed

import androidx.annotation.Keep

/**
 * Self-hook bridge queried by the UI and hooked at runtime by PrismXposedEntry
 * when LSPosed injects this module into its own process.
 */
object HookStatusBridge {
    const val CONFIG_AUTHORITY = "com.aistudio.prismsettings.v8x9k2.hookconfig"
    const val PREFS_NAME = "prism_hook_config"

    const val KEY_INTERCEPT_ACTION_SETTINGS = "intercept_action_settings"
    const val KEY_HIJACK_SYSTEMUI_GEAR = "hijack_systemui_gear"
    const val KEY_REDIRECT_SEC_SETTINGS = "redirect_sec_settings"
    const val KEY_FORWARD_SUB_SETTINGS = "forward_sub_settings"

    const val EXTRA_BYPASS_HOOK = "prism_bypass_hook"
    const val EXTRA_TARGET_ACTION = "prism_target_action"

    const val PRISM_PACKAGE = "com.aistudio.prismsettings.v8x9k2"
    const val PRISM_MAIN_ACTIVITY = "com.example.MainActivity"
    const val STOCK_SETTINGS_PACKAGE = "com.android.settings"
    const val SYSTEM_UI_PACKAGE = "com.android.systemui"

    @Keep
    @JvmStatic
    fun isModuleActive(): Boolean = false

    @Keep
    @JvmStatic
    fun getXposedBridgeVersion(): Int = 0
}
