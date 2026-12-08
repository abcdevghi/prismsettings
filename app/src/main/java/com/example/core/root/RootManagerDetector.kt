package com.example.core.root

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.example.xposed.HookStatusBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class RootSolution(val displayName: String) {
    RESUKISU("ReSukiSU"),
    SUKISU("SukiSU Ultra"),
    KERNELSU("KernelSU"),
    APATCH("APatch"),
    MAGISK("Magisk"),
    GENERIC_SU("Generic Root"),
    NONE("Unrooted (Fallback)")
}

enum class PrivilegeTier(val label: String) {
    ROOT_AND_LSPOSED("Root + LSPosed Active"),
    ROOT_ONLY("Root Ready (Hook Inactive)"),
    FALLBACK_STANDARD("Standard Fallback Mode")
}

data class InstalledRootModule(
    val id: String,
    val name: String,
    val version: String,
    val author: String,
    val description: String,
    val isEnabled: Boolean,
    val pendingRemove: Boolean
)

data class RootEnvironmentStatus(
    val isRooted: Boolean = false,
    val solution: RootSolution = RootSolution.NONE,
    val managerPackage: String? = null,
    val managerVersion: String? = null,
    val suVersion: String = "Unavailable",
    val ksudVersion: String? = null,
    val susfsStatus: String = "Not Detected",
    val zygiskStatus: String = "Unknown",
    val selinuxMode: String = "Unknown",
    val kernelVersion: String = System.getProperty("os.version") ?: Build.VERSION.RELEASE,
    val lsposedActive: Boolean = false,
    val xposedApiVersion: Int = 0,
    val lsposedManagerInstalled: Boolean = false,
    val modules: List<InstalledRootModule> = emptyList()
) {
    val tier: PrivilegeTier
        get() = when {
            isRooted && lsposedActive -> PrivilegeTier.ROOT_AND_LSPOSED
            isRooted -> PrivilegeTier.ROOT_ONLY
            else -> PrivilegeTier.FALLBACK_STANDARD
        }
}

/**
 * Detects ReSukiSU, SukiSU Ultra, KernelSU, APatch, Magisk, SUSFS, Zygisk/ReZygisk,
 * and LSPosed module status, and launches the active Root Manager or LSPosed UI directly.
 */
object RootManagerDetector {

    private val knownManagerPackages = listOf(
        "com.resukisu.resukisu" to RootSolution.RESUKISU,
        "com.sukisu.ultra" to RootSolution.SUKISU,
        "me.weishu.kernelsu" to RootSolution.KERNELSU,
        "me.bmax.apatch" to RootSolution.APATCH,
        "com.topjohnwu.magisk" to RootSolution.MAGISK
    )

    suspend fun inspect(context: Context): RootEnvironmentStatus = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val isRooted = RootShell.probeRoot()
        val lsposedActive = runCatching { HookStatusBridge.isModuleActive() }.getOrDefault(false)
        val xposedApi = if (lsposedActive) runCatching { HookStatusBridge.getXposedBridgeVersion() }.getOrDefault(82) else 0
        val lsposedManagerInstalled = isPackageInstalled(pm, "org.lsposed.manager")

        var detectedPkg: String? = null
        var detectedSolution = RootSolution.NONE
        var detectedPkgVersion: String? = null

        for ((pkg, sol) in knownManagerPackages) {
            val info = getPackageInfoCompat(pm, pkg)
            if (info != null) {
                detectedPkg = pkg
                detectedSolution = sol
                detectedPkgVersion = info.versionName
                break
            }
        }

        val kernelVer = RootShell.execReadOnly("uname -r").stdout.ifBlank {
            System.getProperty("os.version") ?: "Linux"
        }

        val selinux = RootShell.execReadOnly("getenforce").stdout.ifBlank {
            RootShell.readSysfs("/sys/fs/selinux/enforce")?.let {
                if (it == "1") "Enforcing" else "Permissive"
            } ?: "Unknown"
        }

        if (!isRooted) {
            return@withContext RootEnvironmentStatus(
                isRooted = false,
                solution = detectedSolution,
                managerPackage = detectedPkg,
                managerVersion = detectedPkgVersion,
                suVersion = "No su binary / Denied",
                selinuxMode = selinux,
                kernelVersion = kernelVer,
                lsposedActive = lsposedActive,
                xposedApiVersion = xposedApi,
                lsposedManagerInstalled = lsposedManagerInstalled
            )
        }

        val suVer = RootShell.execRoot("su -v", recordLog = false).stdout.ifBlank { "Rooted (uid=0)" }
        val ksudVer = RootShell.execRoot(
            "(/data/adb/ksud --version || /data/adb/ksu/bin/ksud --version || ksud --version) 2>/dev/null",
            recordLog = false
        ).stdout.takeIf { it.isNotBlank() }

        val hasKsuDir = RootShell.execRoot("test -d /data/adb/ksu && echo 1", recordLog = false).stdout == "1"
        val hasMagiskDir = RootShell.execRoot("test -d /data/adb/magisk && echo 1", recordLog = false).stdout == "1"
        val hasApatchDir = RootShell.execRoot("test -d /data/adb/ap && echo 1", recordLog = false).stdout == "1"

        if (detectedSolution == RootSolution.NONE) {
            detectedSolution = when {
                suVer.contains("resukisu", ignoreCase = true) -> RootSolution.RESUKISU
                suVer.contains("sukisu", ignoreCase = true) -> RootSolution.SUKISU
                hasKsuDir || ksudVer != null -> RootSolution.KERNELSU
                hasApatchDir -> RootSolution.APATCH
                hasMagiskDir || suVer.contains("magisk", ignoreCase = true) -> RootSolution.MAGISK
                else -> RootSolution.GENERIC_SU
            }
        } else if (detectedSolution == RootSolution.KERNELSU &&
            (suVer.contains("resukisu", ignoreCase = true) || kernelVer.contains("resukisu", ignoreCase = true))
        ) {
            detectedSolution = RootSolution.RESUKISU
        }

        val susfsProbe = RootShell.execRoot(
            "(test -e /data/adb/susfs4ksu && echo 'SUSFS4KSU Installed') || " +
                "(cat /proc/kallsyms 2>/dev/null | grep -m1 susfs >/dev/null && echo 'Kernel SUSFS Active') || " +
                "((/data/adb/ksu/bin/ksu_susfs show version || ksu_susfs show version) 2>/dev/null)",
            recordLog = false
        ).stdout.ifBlank { "Not Detected" }

        val zygiskProbe = RootShell.execRoot(
            "(test -d /data/adb/modules/rezygisk && test ! -f /data/adb/modules/rezygisk/disable && echo 'ReZygisk Active') || " +
                "(test -d /data/adb/modules/zygisksu && test ! -f /data/adb/modules/zygisksu/disable && echo 'ZygiskNext Active') || " +
                "(test -f /data/adb/magisk/zygisk && echo 'Magisk Zygisk') || echo 'Standard / None'",
            recordLog = false
        ).stdout.ifBlank { "Unknown" }

        val modules = loadModules()

        RootEnvironmentStatus(
            isRooted = true,
            solution = detectedSolution,
            managerPackage = detectedPkg,
            managerVersion = detectedPkgVersion,
            suVersion = suVer,
            ksudVersion = ksudVer,
            susfsStatus = susfsProbe,
            zygiskStatus = zygiskProbe,
            selinuxMode = selinux,
            kernelVersion = kernelVer,
            lsposedActive = lsposedActive,
            xposedApiVersion = xposedApi,
            lsposedManagerInstalled = lsposedManagerInstalled,
            modules = modules
        )
    }

    private suspend fun loadModules(): List<InstalledRootModule> {
        val script = """
            for d in /data/adb/modules/*; do
              [ -d "${'$'}d" ] || continue
              id=${'$'}(basename "${'$'}d")
              name=${'$'}(grep -m1 '^name=' "${'$'}d/module.prop" 2>/dev/null | cut -d= -f2-)
              ver=${'$'}(grep -m1 '^version=' "${'$'}d/module.prop" 2>/dev/null | cut -d= -f2-)
              author=${'$'}(grep -m1 '^author=' "${'$'}d/module.prop" 2>/dev/null | cut -d= -f2-)
              desc=${'$'}(grep -m1 '^description=' "${'$'}d/module.prop" 2>/dev/null | cut -d= -f2-)
              dis=0; [ -f "${'$'}d/disable" ] && dis=1
              rem=0; [ -f "${'$'}d/remove" ] && rem=1
              echo "${'$'}id|${'$'}name|${'$'}ver|${'$'}author|${'$'}desc|${'$'}dis|${'$'}rem"
            done
        """.trimIndent()
        val res = RootShell.execRoot(script, recordLog = false)
        if (!res.isSuccess || res.stdout.isBlank()) return emptyList()
        return res.stdout.lineSequence()
            .filter { it.contains("|") }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size < 7) return@mapNotNull null
                InstalledRootModule(
                    id = parts[0],
                    name = parts[1].ifBlank { parts[0] },
                    version = parts[2].ifBlank { "1.0" },
                    author = parts[3].ifBlank { "Unknown" },
                    description = parts[4],
                    isEnabled = parts[5] != "1",
                    pendingRemove = parts[6] == "1"
                )
            }
            .sortedBy { it.name.lowercase() }
            .toList()
    }

    suspend fun setModuleEnabled(moduleId: String, enabled: Boolean): Boolean {
        val safeId = moduleId.replace(Regex("[^a-zA-Z0-9._-]"), "")
        val cmd = if (enabled) {
            "rm -f /data/adb/modules/$safeId/disable"
        } else {
            "touch /data/adb/modules/$safeId/disable"
        }
        return RootShell.execRoot(cmd).isSuccess
    }

    fun launchRootManager(context: Context, detectedPackage: String?): Boolean {
        val pm = context.packageManager
        val candidates = listOfNotNull(detectedPackage) + knownManagerPackages.map { it.first }
        for (pkg in candidates.distinct()) {
            val intent = pm.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return true
            }
        }
        return false
    }

    suspend fun launchLsposedManager(context: Context): Boolean {
        val pm = context.packageManager
        val direct = pm.getLaunchIntentForPackage("org.lsposed.manager")
        if (direct != null) {
            direct.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(direct)
            return true
        }
        if (RootShell.isRooted.value) {
            val res = RootShell.execRoot(
                "am start -a android.intent.action.MAIN -c org.lsposed.manager.LAUNCH_MANAGER com.android.shell/.BugreportWarningActivity"
            )
            if (res.isSuccess) return true
        }
        return false
    }

    private fun isPackageInstalled(pm: PackageManager, pkg: String): Boolean {
        return getPackageInfoCompat(pm, pkg) != null
    }

    private fun getPackageInfoCompat(pm: PackageManager, pkg: String) = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(pkg, 0)
        }
    }.getOrNull()
}
