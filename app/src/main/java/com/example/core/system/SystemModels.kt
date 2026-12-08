package com.example.core.system

import androidx.compose.ui.graphics.vector.ImageVector

enum class SettingNamespace(val cliName: String) {
    SYSTEM("system"),
    SECURE("secure"),
    GLOBAL("global")
}

data class DeviceTelemetry(
    val deviceModel: String = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}",
    val androidVersion: String = android.os.Build.VERSION.RELEASE ?: "16",
    val sdkInt: Int = android.os.Build.VERSION.SDK_INT,
    val buildId: String = android.os.Build.DISPLAY ?: "",
    val oneUiVersion: String = "8.0",
    val activeCsc: String = "Unknown",
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val isCharging: Boolean = false,
    val chargeStatusLabel: String = "Discharging",
    val ramUsedMb: Long = 0,
    val ramTotalMb: Long = 0,
    val zramTotalMb: Long = 0,
    val swappiness: Int = 60,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val activeRefreshRateHz: Float = 60f
)

data class CpuClusterInfo(
    val clusterId: Int,
    val policyName: String,
    val currentFreqKhz: Long,
    val minFreqKhz: Long,
    val maxFreqKhz: Long,
    val currentGovernor: String,
    val availableGovernors: List<String>,
    val availableFreqsKhz: List<Long>
)

data class GpuInfo(
    val driverType: String,
    val currentFreqMhz: Long,
    val minFreqMhz: Long,
    val maxFreqMhz: Long,
    val currentGovernor: String,
    val availableGovernors: List<String>,
    val sysfsBasePath: String
)

data class ThermalZoneInfo(
    val name: String,
    val type: String,
    val tempCelsius: Float
)

enum class KernelProfile(val label: String, val subtitle: String, val targetGovernor: String, val swappiness: Int) {
    STOCK_BALANCED("Balanced", "Adaptive schedutil & stock thermal envelope", "schedutil", 60),
    PEAK_GAMING("Peak Gaming", "Performance governor, locked max clocks, low swap", "performance", 20),
    ULTRA_BATTERY("Ultra Battery", "Powersave scaling & aggressive background clamp", "powersave", 90)
}

data class SystemPropertyItem(
    val key: String,
    val value: String,
    val isReadOnly: Boolean = key.startsWith("ro.")
)

data class AppEntry(
    val packageName: String,
    val label: String,
    val versionName: String,
    val isSystemApp: Boolean,
    val isSamsungBloat: Boolean,
    val isEnabled: Boolean,
    val uid: Int
)

enum class SettingControlType {
    SWITCH,
    SEGMENTED,
    SLIDER,
    INTENT_LINK,
    TEXT_INPUT
}

data class SegmentOption(
    val label: String,
    val value: String
)

data class SettingControlItem(
    val id: String,
    val categoryId: String,
    val title: String,
    val subtitle: String,
    val controlType: SettingControlType,
    val namespace: SettingNamespace? = null,
    val settingKey: String? = null,
    val defaultValue: String = "0",
    val trueValue: String = "1",
    val falseValue: String = "0",
    val segments: List<SegmentOption> = emptyList(),
    val sliderMin: Float = 0f,
    val sliderMax: Float = 1f,
    val sliderStep: Float = 0.1f,
    val sliderUnit: String = "",
    val fallbackIntentAction: String? = null,
    val fallbackComponent: Pair<String, String>? = null,
    val requiresRootForWrite: Boolean = false,
    val isOneUiExclusive: Boolean = false,
    val keywords: List<String> = emptyList()
)

data class SettingCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val groupLabel: String,
    val icon: ImageVector,
    val accentRole: CategoryAccentRole,
    val fallbackIntentAction: String,
    val items: List<SettingControlItem>,
    val keywords: List<String> = emptyList()
)

enum class CategoryAccentRole {
    PRIMARY,
    SECONDARY,
    TERTIARY,
    ERROR_ALERT
}

sealed interface WriteOutcome {
    data class AppliedViaRoot(val command: String) : WriteOutcome
    data class AppliedViaApi(val detail: String) : WriteOutcome
    data class FallbackIntentNeeded(val intentAction: String?, val reason: String) : WriteOutcome
    data class Failed(val message: String) : WriteOutcome
}
