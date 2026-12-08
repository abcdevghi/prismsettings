package com.example.core.system

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import com.example.core.root.RootShell
import com.example.xposed.HookStatusBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Unified Dual-Mode System Control Engine.
 * Executes privileged mutations via RootShell (`su`) when available,
 * and falls back cleanly to Android public APIs and Settings Intents otherwise.
 */
object SystemControlRepository {

    private val knownSamsungBloatPrefixes = setOf(
        "com.samsung.android.bixby",
        "com.samsung.android.visionintelligence",
        "com.samsung.android.app.spage",
        "com.samsung.android.ardrawing",
        "com.samsung.android.aremoji",
        "com.samsung.android.game.gamehome",
        "com.samsung.android.game.gametools",
        "com.samsung.android.game.gos",
        "com.samsung.android.app.tips",
        "com.samsung.android.kidsinstaller",
        "com.samsung.android.mateagent",
        "com.samsung.android.rubin.app",
        "com.facebook.katana",
        "com.facebook.system",
        "com.facebook.appmanager",
        "com.facebook.services",
        "com.microsoft.appmanager",
        "com.microsoft.skydrive",
        "com.netflix.mediaclient",
        "com.spotify.music"
    )

    suspend fun collectTelemetry(context: Context): DeviceTelemetry = withContext(Dispatchers.IO) {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL || plugged > 0
        val chargeLabel = when {
            status == BatteryManager.BATTERY_STATUS_FULL -> "Full"
            plugged == BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast Charging"
            plugged == BatteryManager.BATTERY_PLUGGED_USB -> "USB Charging"
            plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Charging"
            else -> "Discharging"
        }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.totalBytes.toFloat()
        val availBytes = statFs.availableBytes.toFloat()
        val totalGb = totalBytes / (1024f * 1024f * 1024f)
        val usedGb = ((totalBytes - availBytes) / (1024f * 1024f * 1024f)).coerceAtLeast(0f)

        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        @Suppress("DEPRECATION")
        val refreshRate = dm.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate ?: 60f

        val oneUiProp = RootShell.getProp("ro.build.version.oneui").takeIf { it.isNotBlank() }
        val oneUiFormatted = oneUiProp?.let { raw ->
            raw.toIntOrNull()?.let { code ->
                val major = code / 10000
                val minor = (code % 10000) / 100
                "$major.$minor"
            } ?: raw
        } ?: "8.0"

        val csc = RootShell.getProp("ro.csc.sales_code")
            .ifBlank { RootShell.getProp("persist.sys.csc.sales_code") }
            .ifBlank { "XXV / Global" }

        val zramBytes = RootShell.readSysfs("/sys/block/zram0/disksize")?.toLongOrNull() ?: 0L
        val swappiness = RootShell.readSysfs("/proc/sys/vm/swappiness")?.toIntOrNull() ?: 60

        DeviceTelemetry(
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            androidVersion = Build.VERSION.RELEASE ?: "16",
            sdkInt = Build.VERSION.SDK_INT,
            buildId = Build.DISPLAY ?: Build.ID,
            oneUiVersion = oneUiFormatted,
            activeCsc = csc,
            batteryPercent = pct,
            batteryTempC = tempTenths / 10f,
            batteryVoltageMv = voltageMv,
            isCharging = isCharging,
            chargeStatusLabel = chargeLabel,
            ramUsedMb = usedRamMb,
            ramTotalMb = totalRamMb,
            zramTotalMb = zramBytes / (1024L * 1024L),
            swappiness = swappiness,
            storageUsedGb = usedGb,
            storageTotalGb = totalGb,
            activeRefreshRateHz = refreshRate
        )
    }

    suspend fun readSetting(
        context: Context,
        namespace: SettingNamespace,
        key: String,
        defaultValue: String
    ): String = withContext(Dispatchers.IO) {
        val resolverValue = runCatching {
            when (namespace) {
                SettingNamespace.SYSTEM -> Settings.System.getString(context.contentResolver, key)
                SettingNamespace.SECURE -> Settings.Secure.getString(context.contentResolver, key)
                SettingNamespace.GLOBAL -> Settings.Global.getString(context.contentResolver, key)
            }
        }.getOrNull()
        if (!resolverValue.isNullOrBlank() && resolverValue != "null") {
            return@withContext resolverValue
        }
        if (RootShell.isRooted.value) {
            return@withContext RootShell.getSetting(namespace.cliName, key) ?: defaultValue
        }
        defaultValue
    }

    suspend fun writeSetting(
        context: Context,
        control: SettingControlItem,
        newValue: String
    ): WriteOutcome = withContext(Dispatchers.IO) {
        val ns = control.namespace
        val key = control.settingKey
        if (ns == null || key == null) {
            return@withContext WriteOutcome.FallbackIntentNeeded(
                control.fallbackIntentAction,
                "Action item opens system UI"
            )
        }

        // Special case: direct AudioManager volume or ringer mode if applicable
        if (key.startsWith("prism_audio_")) {
            return@withContext writeAudioControl(context, key, newValue)
        }

        // Root path first when available (handles system, secure, global, and One UI keys)
        if (RootShell.isRooted.value) {
            val res = RootShell.putSetting(ns.cliName, key, newValue)
            if (res.isSuccess) {
                applySideEffectsIfNeeded(key, newValue)
                return@withContext WriteOutcome.AppliedViaRoot("settings put ${ns.cliName} $key $newValue")
            }
        }

        // Unrooted fallback: Settings.System when WRITE_SETTINGS is granted
        if (ns == SettingNamespace.SYSTEM && Settings.System.canWrite(context)) {
            val ok = runCatching {
                Settings.System.putString(context.contentResolver, key, newValue)
            }.getOrDefault(false)
            if (ok) {
                return@withContext WriteOutcome.AppliedViaApi("Settings.System[$key] = $newValue")
            }
        }

        WriteOutcome.FallbackIntentNeeded(
            intentAction = control.fallbackIntentAction,
            reason = if (ns == SettingNamespace.SYSTEM) {
                "Grant 'Modify system settings' or Root to apply directly"
            } else {
                "Requires Root (su) for ${ns.cliName} namespace — tap to open native menu"
            }
        )
    }

    private suspend fun applySideEffectsIfNeeded(key: String, value: String) {
        when (key) {
            "airplane_mode_on" -> {
                val boolVal = value == "1"
                RootShell.execRoot("cmd connectivity airplane-mode ${if (boolVal) "enable" else "disable"}")
            }
            "wifi_on" -> {
                RootShell.execRoot("svc wifi ${if (value == "1") "enable" else "disable"}")
            }
            "bluetooth_on" -> {
                RootShell.execRoot("svc bluetooth ${if (value == "1") "enable" else "disable"}")
            }
            "nfc_on" -> {
                RootShell.execRoot("svc nfc ${if (value == "1") "enable" else "disable"}")
            }
            "ui_night_mode" -> {
                val cmdMode = when (value) {
                    "2" -> "yes"
                    "1" -> "no"
                    else -> "auto"
                }
                RootShell.execRoot("cmd uimode night $cmdMode")
            }
            "refresh_rate_mode" -> {
                when (value) {
                    "2" -> { // Peak 120Hz
                        RootShell.putSetting("system", "min_refresh_rate", "120.0")
                        RootShell.putSetting("system", "peak_refresh_rate", "120.0")
                    }
                    "1" -> { // Adaptive 120Hz
                        RootShell.putSetting("system", "min_refresh_rate", "24.0")
                        RootShell.putSetting("system", "peak_refresh_rate", "120.0")
                    }
                    "0" -> { // Standard 60Hz
                        RootShell.putSetting("system", "min_refresh_rate", "60.0")
                        RootShell.putSetting("system", "peak_refresh_rate", "60.0")
                    }
                }
            }
        }
    }

    private fun writeAudioControl(context: Context, key: String, value: String): WriteOutcome {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return runCatching {
            when (key) {
                "prism_audio_ringer_mode" -> {
                    val mode = when (value) {
                        "1" -> AudioManager.RINGER_MODE_VIBRATE
                        "0" -> AudioManager.RINGER_MODE_SILENT
                        else -> AudioManager.RINGER_MODE_NORMAL
                    }
                    am.ringerMode = mode
                }
                "prism_audio_media" -> setStreamPercent(am, AudioManager.STREAM_MUSIC, value.toFloat())
                "prism_audio_ring" -> setStreamPercent(am, AudioManager.STREAM_RING, value.toFloat())
                "prism_audio_notif" -> setStreamPercent(am, AudioManager.STREAM_NOTIFICATION, value.toFloat())
                "prism_audio_alarm" -> setStreamPercent(am, AudioManager.STREAM_ALARM, value.toFloat())
            }
            WriteOutcome.AppliedViaApi("AudioManager updated ($key)")
        }.getOrElse {
            WriteOutcome.FallbackIntentNeeded(Settings.ACTION_SOUND_SETTINGS, it.message ?: "DND policy access required")
        }
    }

    fun readAudioPercent(context: Context, stream: Int): Float {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val cur = am.getStreamVolume(stream)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun readRingerModeValue(context: Context): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return when (am.ringerMode) {
            AudioManager.RINGER_MODE_VIBRATE -> "1"
            AudioManager.RINGER_MODE_SILENT -> "0"
            else -> "2"
        }
    }

    private fun setStreamPercent(am: AudioManager, stream: Int, pct: Float) {
        val max = am.getStreamMaxVolume(stream)
        val target = (pct.coerceIn(0f, 1f) * max).toInt().coerceIn(0, max)
        am.setStreamVolume(stream, target, 0)
    }

    suspend fun loadCpuClusters(): List<CpuClusterInfo> = withContext(Dispatchers.IO) {
        val script = """
            for p in /sys/devices/system/cpu/cpufreq/policy*; do
              [ -d "${'$'}p" ] || continue
              name=${'$'}(basename "${'$'}p")
              cur=${'$'}(cat "${'$'}p/scaling_cur_freq" 2>/dev/null)
              min=${'$'}(cat "${'$'}p/scaling_min_freq" 2>/dev/null)
              max=${'$'}(cat "${'$'}p/scaling_max_freq" 2>/dev/null)
              gov=${'$'}(cat "${'$'}p/scaling_governor" 2>/dev/null)
              govs=${'$'}(cat "${'$'}p/scaling_available_governors" 2>/dev/null)
              freqs=${'$'}(cat "${'$'}p/scaling_available_frequencies" 2>/dev/null)
              echo "${'$'}name|${'$'}cur|${'$'}min|${'$'}max|${'$'}gov|${'$'}govs|${'$'}freqs"
            done
        """.trimIndent()
        val res = RootShell.execReadOnly(script)
        if (!res.isSuccess || res.stdout.isBlank()) {
            // Non-root fallback probe using java.io.File for readable sysfs nodes
            val fallbackList = mutableListOf<CpuClusterInfo>()
            val base = File("/sys/devices/system/cpu/cpufreq")
            base.listFiles()?.filter { it.name.startsWith("policy") }?.sortedBy { it.name }?.forEachIndexed { idx, dir ->
                val cur = runCatching { File(dir, "scaling_cur_freq").readText().trim().toLong() }.getOrDefault(0L)
                val min = runCatching { File(dir, "scaling_min_freq").readText().trim().toLong() }.getOrDefault(0L)
                val max = runCatching { File(dir, "scaling_max_freq").readText().trim().toLong() }.getOrDefault(0L)
                val gov = runCatching { File(dir, "scaling_governor").readText().trim() }.getOrDefault("schedutil")
                val govs = runCatching { File(dir, "scaling_available_governors").readText().trim().split(Regex("\\s+")) }
                    .getOrDefault(listOf("schedutil", "performance", "powersave"))
                val freqs = runCatching {
                    File(dir, "scaling_available_frequencies").readText().trim().split(Regex("\\s+")).mapNotNull { it.toLongOrNull() }
                }.getOrDefault(emptyList())
                fallbackList += CpuClusterInfo(idx, dir.name, cur, min, max, gov, govs, freqs)
            }
            return@withContext fallbackList
        }

        res.stdout.lineSequence().mapIndexedNotNull { idx, line ->
            val parts = line.split("|")
            if (parts.size < 6) return@mapIndexedNotNull null
            CpuClusterInfo(
                clusterId = idx,
                policyName = parts[0],
                currentFreqKhz = parts[1].toLongOrNull() ?: 0L,
                minFreqKhz = parts[2].toLongOrNull() ?: 0L,
                maxFreqKhz = parts[3].toLongOrNull() ?: 0L,
                currentGovernor = parts[4].ifBlank { "schedutil" },
                availableGovernors = parts[5].trim().split(Regex("\\s+")).filter { it.isNotBlank() },
                availableFreqsKhz = parts.getOrNull(6)?.trim()?.split(Regex("\\s+"))?.mapNotNull { it.toLongOrNull() } ?: emptyList()
            )
        }.toList()
    }

    suspend fun loadGpuInfo(): GpuInfo? = withContext(Dispatchers.IO) {
        val kgsl = "/sys/class/kgsl/kgsl-3d0/devfreq"
        val res = RootShell.execReadOnly(
            "if [ -d $kgsl ]; then " +
                "echo \"Adreno|$kgsl|$(cat $kgsl/cur_freq 2>/dev/null)|$(cat $kgsl/min_freq 2>/dev/null)|$(cat $kgsl/max_freq 2>/dev/null)|$(cat $kgsl/governor 2>/dev/null)|$(cat $kgsl/available_governors 2>/dev/null)\"; " +
                "fi"
        )
        if (res.isSuccess && res.stdout.contains("|")) {
            val p = res.stdout.split("|")
            if (p.size >= 7) {
                return@withContext GpuInfo(
                    driverType = p[0],
                    sysfsBasePath = p[1],
                    currentFreqMhz = (p[2].toLongOrNull() ?: 0L) / 1_000_000L,
                    minFreqMhz = (p[3].toLongOrNull() ?: 0L) / 1_000_000L,
                    maxFreqMhz = (p[4].toLongOrNull() ?: 0L) / 1_000_000L,
                    currentGovernor = p[5].ifBlank { "msm-adreno-tz" },
                    availableGovernors = p[6].trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                )
            }
        }
        null
    }

    suspend fun loadThermalZones(): List<ThermalZoneInfo> = withContext(Dispatchers.IO) {
        val res = RootShell.execReadOnly(
            "for z in /sys/class/thermal/thermal_zone*; do " +
                "[ -d \"\$z\" ] || continue; " +
                "echo \"$(basename \"\$z\")|$(cat \"\$z/type\" 2>/dev/null)|$(cat \"\$z/temp\" 2>/dev/null)\"; " +
                "done | head -n 16"
        )
        if (!res.isSuccess || res.stdout.isBlank()) return@withContext emptyList()
        res.stdout.lineSequence().mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 3) return@mapNotNull null
            val rawTemp = p[2].toFloatOrNull() ?: return@mapNotNull null
            val celsius = if (rawTemp > 200f) rawTemp / 1000f else rawTemp
            if (celsius < -20f || celsius > 150f) return@mapNotNull null
            ThermalZoneInfo(name = p[0], type = p[1].ifBlank { p[0] }, tempCelsius = celsius)
        }.toList()
    }

    suspend fun setCpuGovernor(policyName: String, governor: String): Boolean {
        val safePolicy = policyName.replace(Regex("[^a-zA-Z0-9_-]"), "")
        val safeGov = governor.replace(Regex("[^a-zA-Z0-9_-]"), "")
        return RootShell.writeSysfs("/sys/devices/system/cpu/cpufreq/$safePolicy/scaling_governor", safeGov).isSuccess
    }

    suspend fun setCpuBounds(policyName: String, minKhz: Long, maxKhz: Long): Boolean {
        val safePolicy = policyName.replace(Regex("[^a-zA-Z0-9_-]"), "")
        val r1 = RootShell.writeSysfs("/sys/devices/system/cpu/cpufreq/$safePolicy/scaling_min_freq", minKhz.toString())
        val r2 = RootShell.writeSysfs("/sys/devices/system/cpu/cpufreq/$safePolicy/scaling_max_freq", maxKhz.toString())
        return r1.isSuccess || r2.isSuccess
    }

    suspend fun setGpuGovernor(basePath: String, governor: String): Boolean {
        val safeGov = governor.replace(Regex("[^a-zA-Z0-9_-]"), "")
        return RootShell.writeSysfs("$basePath/governor", safeGov).isSuccess
    }

    suspend fun applyKernelProfile(profile: KernelProfile, clusters: List<CpuClusterInfo>): Boolean {
        var anyApplied = false
        for (cluster in clusters) {
            val gov = if (profile.targetGovernor in cluster.availableGovernors) {
                profile.targetGovernor
            } else {
                cluster.availableGovernors.firstOrNull() ?: cluster.currentGovernor
            }
            if (setCpuGovernor(cluster.policyName, gov)) anyApplied = true
        }
        if (RootShell.execRoot("sysctl -w vm.swappiness=${profile.swappiness}").isSuccess) {
            anyApplied = true
        }
        return anyApplied
    }

    suspend fun setSwappiness(value: Int): Boolean {
        return RootShell.execRoot("sysctl -w vm.swappiness=${value.coerceIn(0, 100)}").isSuccess
    }

    suspend fun setSelinuxEnforcing(enforcing: Boolean): Boolean {
        return RootShell.execRoot("setenforce ${if (enforcing) 1 else 0}").isSuccess
    }

    suspend fun runFsTrim(): String {
        val res = RootShell.execRoot("fstrim -v /data || sm fstrim")
        return res.stdout.ifBlank { res.stderr }.ifBlank { "Trim completed (exit ${res.exitCode})" }
    }

    suspend fun loadSystemProperties(): List<SystemPropertyItem> = withContext(Dispatchers.IO) {
        val res = RootShell.execReadOnly("getprop")
        if (!res.isSuccess || res.stdout.isBlank()) return@withContext emptyList()
        val regex = Regex("^\\[([^\\]]+)]: \\[(.*)]$")
        res.stdout.lineSequence().mapNotNull { line ->
            val m = regex.matchEntire(line.trim()) ?: return@mapNotNull null
            SystemPropertyItem(key = m.groupValues[1], value = m.groupValues[2])
        }.sortedBy { it.key }.toList()
    }

    suspend fun loadInstalledApps(context: Context): List<AppEntry> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val rootPackagesMap = mutableMapOf<String, Boolean>() // pkg -> isEnabled

        if (RootShell.isRooted.value) {
            val allRes = RootShell.execReadOnly("pm list packages -u")
            val disRes = RootShell.execReadOnly("pm list packages -d")
            val disabledSet = disRes.stdout.lineSequence()
                .map { it.removePrefix("package:").trim() }
                .filter { it.isNotBlank() }
                .toSet()
            allRes.stdout.lineSequence()
                .map { it.removePrefix("package:").trim() }
                .filter { it.isNotBlank() }
                .forEach { pkg -> rootPackagesMap[pkg] = pkg !in disabledSet }
        }

        val installedInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(PackageManager.MATCH_DISABLED_COMPONENTS.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(PackageManager.GET_META_DATA)
        }

        val infoByPkg = installedInfos.associateBy { it.packageName }
        val allPkgs = (infoByPkg.keys + rootPackagesMap.keys).distinct()

        allPkgs.map { pkg ->
            val ai = infoByPkg[pkg]
            val label = ai?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() }
                ?: pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
            val version = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).versionName
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0).versionName
                }
            }.getOrNull() ?: "—"
            val isSys = ai != null && ((ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)
            val isEnabled = rootPackagesMap[pkg] ?: (ai?.enabled ?: true)
            val isBloat = knownSamsungBloatPrefixes.any { pkg.startsWith(it) }
            AppEntry(
                packageName = pkg,
                label = label,
                versionName = version,
                isSystemApp = isSys,
                isSamsungBloat = isBloat,
                isEnabled = isEnabled,
                uid = ai?.uid ?: -1
            )
        }.sortedWith(compareBy<AppEntry> { !it.isSamsungBloat }.thenBy { it.label.lowercase() })
    }

    suspend fun forceStopApp(packageName: String): Boolean {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "")
        return RootShell.execRoot("am force-stop $safePkg").isSuccess
    }

    suspend fun setAppEnabled(packageName: String, enable: Boolean): Boolean {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "")
        val cmd = if (enable) "pm enable $safePkg" else "pm disable-user --user 0 $safePkg"
        return RootShell.execRoot(cmd).isSuccess
    }

    suspend fun uninstallAppForUserZero(packageName: String): Boolean {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "")
        return RootShell.execRoot("pm uninstall -k --user 0 $safePkg").isSuccess
    }

    suspend fun restoreSystemApp(packageName: String): Boolean {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "")
        return RootShell.execRoot("cmd package install-existing $safePkg").isSuccess
    }

    suspend fun clearAppCache(packageName: String): Boolean {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "")
        return RootShell.execRoot("rm -rf /data/data/$safePkg/cache/* /data/user/0/$safePkg/cache/*").isSuccess
    }

    fun launchSystemIntent(context: Context, action: String?, packageData: String? = null): Boolean {
        if (action.isNullOrBlank()) return false
        return runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, true)
                if (packageData != null) {
                    data = Uri.fromParts("package", packageData, null)
                }
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchStockSettingsBypass(context: Context): Boolean {
        return runCatching {
            val pm = context.packageManager
            val stockIntent = pm.getLaunchIntentForPackage(HookStatusBridge.STOCK_SETTINGS_PACKAGE)
                ?: Intent(Settings.ACTION_SETTINGS).apply {
                    setPackage(HookStatusBridge.STOCK_SETTINGS_PACKAGE)
                }
            stockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            stockIntent.putExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, true)
            context.startActivity(stockIntent)
            true
        }.getOrElse {
            runCatching {
                val fallback = Intent().apply {
                    component = ComponentName(
                        "com.android.settings",
                        "com.android.settings.homepage.SettingsHomepageActivity"
                    )
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(HookStatusBridge.EXTRA_BYPASS_HOOK, true)
                }
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun openWriteSettingsPermission(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
