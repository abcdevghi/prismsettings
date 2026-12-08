package com.example.core.settings

import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import com.example.core.system.AppEntry
import com.example.core.system.CategoryAccentRole
import com.example.core.system.SegmentOption
import com.example.core.system.SettingCategory
import com.example.core.system.SettingControlItem
import com.example.core.system.SettingControlType
import com.example.core.system.SettingNamespace
import com.example.core.system.SystemPropertyItem

/**
 * Exhaustive One UI 8.0 Settings Catalog covering all 16 system categories,
 * Samsung-exclusive toggles (Motion Smoothness, RAM Plus, Battery Protection,
 * CSC Flags, Galaxy AI / Now Brief), and an ultra-fast weighted search engine.
 */
object OneUiSettingsCatalog {

    val categories: List<SettingCategory> = listOf(
        // 1. Core Essentials
        SettingCategory(
            id = "connections",
            title = "Network & Internet",
            subtitle = "Wi-Fi, mobile, Private DNS, NFC",
            groupLabel = "Essentials",
            icon = Icons.Rounded.Wifi,
            accentRole = CategoryAccentRole.PRIMARY,
            fallbackIntentAction = Settings.ACTION_WIRELESS_SETTINGS,
            keywords = listOf("wifi", "bluetooth", "nfc", "dns", "airplane", "5g", "hotspot", "tethering", "vpn", "sim"),
            items = listOf(
                SettingControlItem(
                    id = "conn_wifi",
                    categoryId = "connections",
                    title = "Wi-Fi",
                    subtitle = "Wireless network radio",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "wifi_on",
                    defaultValue = "1",
                    fallbackIntentAction = Settings.ACTION_WIFI_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("wireless", "internet", "wlan", "network")
                ),
                SettingControlItem(
                    id = "conn_bt",
                    categoryId = "connections",
                    title = "Bluetooth",
                    subtitle = "Bluetooth radio state",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "bluetooth_on",
                    defaultValue = "0",
                    fallbackIntentAction = Settings.ACTION_BLUETOOTH_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("bt", "buds", "audio", "pair", "le audio")
                ),
                SettingControlItem(
                    id = "conn_nfc",
                    categoryId = "connections",
                    title = "NFC & Contactless",
                    subtitle = "Tap-to-pay radio",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "nfc_on",
                    defaultValue = "1",
                    fallbackIntentAction = Settings.ACTION_NFC_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("tap to pay", "wallet", "rfid")
                ),
                SettingControlItem(
                    id = "conn_airplane",
                    categoryId = "connections",
                    title = "Airplane mode",
                    subtitle = "Disable all wireless radios",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "airplane_mode_on",
                    defaultValue = "0",
                    fallbackIntentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("flight mode", "offline", "radio")
                ),
                SettingControlItem(
                    id = "conn_private_dns",
                    categoryId = "connections",
                    title = "Private DNS",
                    subtitle = "Encrypted DNS-over-TLS mode",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "private_dns_mode",
                    defaultValue = "opportunistic",
                    segments = listOf(
                        SegmentOption("Off", "off"),
                        SegmentOption("Auto", "opportunistic"),
                        SegmentOption("Custom", "hostname")
                    ),
                    fallbackIntentAction = Settings.ACTION_WIRELESS_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("adguard", "cloudflare", "dns over tls", "nextdns")
                ),
                SettingControlItem(
                    id = "conn_dns_host",
                    categoryId = "connections",
                    title = "Private DNS hostname",
                    subtitle = "e.g. dns.adguard-dns.com",
                    controlType = SettingControlType.TEXT_INPUT,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "private_dns_specifier",
                    defaultValue = "dns.adguard-dns.com",
                    fallbackIntentAction = Settings.ACTION_WIRELESS_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("dot", "hostname", "adblock")
                ),
                SettingControlItem(
                    id = "conn_mobile_net",
                    categoryId = "connections",
                    title = "SIMs & mobile network",
                    subtitle = "5G, VoLTE, roaming, APNs",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_DATA_ROAMING_SETTINGS,
                    keywords = listOf("5g", "lte", "esim", "apn", "carrier")
                ),
                SettingControlItem(
                    id = "conn_hotspot",
                    categoryId = "connections",
                    title = "Hotspot & tethering",
                    subtitle = "Wi-Fi sharing and USB tether",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_WIRELESS_SETTINGS,
                    keywords = listOf("hotspot", "share", "tether")
                )
            )
        ),
        SettingCategory(
            id = "display",
            title = "Display",
            subtitle = "Brightness, 120Hz motion, dark theme",
            groupLabel = "Essentials",
            icon = Icons.Rounded.Brightness6,
            accentRole = CategoryAccentRole.PRIMARY,
            fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
            keywords = listOf("120hz", "refresh rate", "motion smoothness", "dark mode", "brightness", "timeout", "resolution", "eye comfort", "gestures"),
            items = listOf(
                SettingControlItem(
                    id = "disp_dark_mode",
                    categoryId = "display",
                    title = "Dark theme",
                    subtitle = "System night mode schedule",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "ui_night_mode",
                    defaultValue = "2",
                    segments = listOf(
                        SegmentOption("Auto", "0"),
                        SegmentOption("Light", "1"),
                        SegmentOption("Dark", "2")
                    ),
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("dark theme", "night mode", "amoled")
                ),
                SettingControlItem(
                    id = "disp_refresh_mode",
                    categoryId = "display",
                    title = "Motion smoothness",
                    subtitle = "60Hz, Adaptive, or Peak 120Hz",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "refresh_rate_mode",
                    defaultValue = "1",
                    segments = listOf(
                        SegmentOption("60Hz", "0"),
                        SegmentOption("Adaptive", "1"),
                        SegmentOption("Peak 120Hz", "2")
                    ),
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("120hz", "hz", "smoothness", "ltpo", "fps")
                ),
                SettingControlItem(
                    id = "disp_adaptive_brightness",
                    categoryId = "display",
                    title = "Adaptive brightness",
                    subtitle = "Auto-adjust screen luminance",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "screen_brightness_mode",
                    defaultValue = "1",
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("auto brightness", "luminance")
                ),
                SettingControlItem(
                    id = "disp_brightness",
                    categoryId = "display",
                    title = "Brightness level",
                    subtitle = "Manual backlight intensity",
                    controlType = SettingControlType.SLIDER,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "screen_brightness",
                    defaultValue = "140",
                    sliderMin = 10f,
                    sliderMax = 255f,
                    sliderStep = 5f,
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("dim", "nits", "backlight")
                ),
                SettingControlItem(
                    id = "disp_eye_comfort",
                    categoryId = "display",
                    title = "Eye comfort shield",
                    subtitle = "Reduce blue light",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "blue_light_filter",
                    defaultValue = "0",
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_NIGHT_DISPLAY_SETTINGS,
                    keywords = listOf("night light", "blue light", "warm")
                ),
                SettingControlItem(
                    id = "disp_timeout",
                    categoryId = "display",
                    title = "Screen timeout",
                    subtitle = "Auto-lock after inactivity",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "screen_off_timeout",
                    defaultValue = "60000",
                    segments = listOf(
                        SegmentOption("30s", "30000"),
                        SegmentOption("1m", "60000"),
                        SegmentOption("2m", "120000"),
                        SegmentOption("10m", "600000")
                    ),
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("sleep", "auto lock", "timeout")
                ),
                SettingControlItem(
                    id = "disp_net_speed",
                    categoryId = "display",
                    title = "Status bar network speed",
                    subtitle = "Live KB/s traffic indicator",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "network_speed_indicator",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("traffic", "kbps", "mbps", "status bar")
                )
            )
        ),
        SettingCategory(
            id = "sounds",
            title = "Sound & vibration",
            subtitle = "Volume, Dolby Atmos, haptics",
            groupLabel = "Essentials",
            icon = Icons.Rounded.VolumeUp,
            accentRole = CategoryAccentRole.SECONDARY,
            fallbackIntentAction = Settings.ACTION_SOUND_SETTINGS,
            keywords = listOf("volume", "ringtone", "dolby", "atmos", "haptic", "vibration", "mute"),
            items = listOf(
                SettingControlItem(
                    id = "snd_ringer_mode",
                    categoryId = "sounds",
                    title = "Sound mode",
                    subtitle = "Ringer profile",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "prism_audio_ringer_mode",
                    defaultValue = "2",
                    segments = listOf(
                        SegmentOption("Sound", "2"),
                        SegmentOption("Vibrate", "1"),
                        SegmentOption("Mute", "0")
                    ),
                    fallbackIntentAction = Settings.ACTION_SOUND_SETTINGS,
                    keywords = listOf("mute", "vibrate", "ringer")
                ),
                SettingControlItem(
                    id = "snd_media_vol",
                    categoryId = "sounds",
                    title = "Media volume",
                    subtitle = "Music, video, and games",
                    controlType = SettingControlType.SLIDER,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "prism_audio_media",
                    defaultValue = "0.6",
                    sliderMin = 0f,
                    sliderMax = 1f,
                    sliderStep = 0.05f,
                    sliderUnit = "%",
                    keywords = listOf("music", "speaker", "audio")
                ),
                SettingControlItem(
                    id = "snd_ring_vol",
                    categoryId = "sounds",
                    title = "Ring volume",
                    subtitle = "Incoming calls",
                    controlType = SettingControlType.SLIDER,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "prism_audio_ring",
                    defaultValue = "0.7",
                    sliderMin = 0f,
                    sliderMax = 1f,
                    sliderStep = 0.05f,
                    sliderUnit = "%",
                    keywords = listOf("call", "ring")
                ),
                SettingControlItem(
                    id = "snd_notif_vol",
                    categoryId = "sounds",
                    title = "Notification volume",
                    subtitle = "Alerts and messages",
                    controlType = SettingControlType.SLIDER,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "prism_audio_notif",
                    defaultValue = "0.6",
                    sliderMin = 0f,
                    sliderMax = 1f,
                    sliderStep = 0.05f,
                    sliderUnit = "%",
                    keywords = listOf("alerts", "chime")
                ),
                SettingControlItem(
                    id = "snd_dolby",
                    categoryId = "sounds",
                    title = "Dolby Atmos",
                    subtitle = "Spatial audio enhancement",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "dolby_atmos_enabled",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_SOUND_SETTINGS,
                    keywords = listOf("spatial", "eq", "equalizer")
                ),
                SettingControlItem(
                    id = "snd_haptics",
                    categoryId = "sounds",
                    title = "Touch feedback",
                    subtitle = "System vibration haptics",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "haptic_feedback_enabled",
                    defaultValue = "1",
                    fallbackIntentAction = Settings.ACTION_SOUND_SETTINGS,
                    keywords = listOf("vibrate", "touch", "feedback")
                )
            )
        ),
        SettingCategory(
            id = "battery_care",
            title = "Battery & device care",
            subtitle = "Power saver, 80% limit, RAM Plus",
            groupLabel = "Essentials",
            icon = Icons.Rounded.BatteryChargingFull,
            accentRole = CategoryAccentRole.PRIMARY,
            fallbackIntentAction = Settings.ACTION_BATTERY_SAVER_SETTINGS,
            keywords = listOf("battery", "ram plus", "virtual ram", "charging", "protection", "80%", "storage", "device care"),
            items = listOf(
                SettingControlItem(
                    id = "bat_saver",
                    categoryId = "battery_care",
                    title = "Battery saver",
                    subtitle = "Limit background activity & CPU boost",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "low_power",
                    defaultValue = "0",
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_BATTERY_SAVER_SETTINGS,
                    keywords = listOf("battery saver", "low power")
                ),
                SettingControlItem(
                    id = "bat_protection",
                    categoryId = "battery_care",
                    title = "Charging optimization",
                    subtitle = "Protect cell lifespan at 80%",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "protect_battery",
                    defaultValue = "1",
                    segments = listOf(
                        SegmentOption("Off", "0"),
                        SegmentOption("Basic", "1"),
                        SegmentOption("Adaptive", "2"),
                        SegmentOption("Max 80%", "3")
                    ),
                    isOneUiExclusive = true,
                    requiresRootForWrite = true,
                    keywords = listOf("80%", "85%", "charge limit", "cell health")
                ),
                SettingControlItem(
                    id = "bat_fast_charge",
                    categoryId = "battery_care",
                    title = "Super fast charging",
                    subtitle = "USB-PD PPS charging",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "adaptive_fast_charging",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("pps", "45w", "25w", "watt")
                ),
                SettingControlItem(
                    id = "bat_ram_plus",
                    categoryId = "battery_care",
                    title = "RAM Plus",
                    subtitle = "Virtual ZRAM swap size",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "ram_expand_size",
                    defaultValue = "4096",
                    segments = listOf(
                        SegmentOption("Off", "0"),
                        SegmentOption("2 GB", "2048"),
                        SegmentOption("4 GB", "4096"),
                        SegmentOption("8 GB", "8192")
                    ),
                    isOneUiExclusive = true,
                    requiresRootForWrite = true,
                    keywords = listOf("zram", "swap", "virtual memory", "ram plus")
                )
            )
        ),

        // 2. Apps, Notifications & Connected Devices
        SettingCategory(
            id = "apps_overview",
            title = "Apps",
            subtitle = "Default apps, permissions, debloater",
            groupLabel = "Apps & Devices",
            icon = Icons.Rounded.GridView,
            accentRole = CategoryAccentRole.TERTIARY,
            fallbackIntentAction = Settings.ACTION_APPLICATION_SETTINGS,
            keywords = listOf("apps", "default apps", "debloat", "freeze", "uninstall", "permissions"),
            items = listOf(
                SettingControlItem(
                    id = "apps_all",
                    categoryId = "apps_overview",
                    title = "All apps",
                    subtitle = "Open native Android app manager",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_APPLICATION_SETTINGS,
                    keywords = listOf("all apps", "storage")
                ),
                SettingControlItem(
                    id = "apps_defaults",
                    categoryId = "apps_overview",
                    title = "Default apps",
                    subtitle = "Browser, home launcher, phone & SMS",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                    keywords = listOf("default", "launcher", "browser")
                )
            )
        ),
        SettingCategory(
            id = "notifications",
            title = "Notifications",
            subtitle = "History, bubbles, lock screen",
            groupLabel = "Apps & Devices",
            icon = Icons.Rounded.NotificationsActive,
            accentRole = CategoryAccentRole.TERTIARY,
            fallbackIntentAction = Settings.ACTION_APP_NOTIFICATION_SETTINGS,
            keywords = listOf("notifications", "history", "edge lighting", "brief", "pop up", "bubbles"),
            items = listOf(
                SettingControlItem(
                    id = "notif_history",
                    categoryId = "notifications",
                    title = "Notification history",
                    subtitle = "Recent and snoozed alerts",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "notification_history_enabled",
                    defaultValue = "1",
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
                    keywords = listOf("history", "log", "missed")
                ),
                SettingControlItem(
                    id = "notif_bubbles",
                    categoryId = "notifications",
                    title = "Bubbles",
                    subtitle = "Floating conversation bubbles",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "notification_bubbles",
                    defaultValue = "1",
                    requiresRootForWrite = true,
                    keywords = listOf("chat heads", "floating")
                ),
                SettingControlItem(
                    id = "notif_lock_show",
                    categoryId = "notifications",
                    title = "Notifications on lock screen",
                    subtitle = "Show alert cards while locked",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "lock_screen_show_notifications",
                    defaultValue = "1",
                    requiresRootForWrite = true,
                    keywords = listOf("lock screen", "cards", "privacy")
                ),
                SettingControlItem(
                    id = "notif_app_mgr",
                    categoryId = "notifications",
                    title = "App notifications",
                    subtitle = "Manage per-app channels",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
                    keywords = listOf("channels", "mute app")
                )
            )
        ),
        SettingCategory(
            id = "connected_devices",
            title = "Connected devices",
            subtitle = "Quick Share, DeX, Cast, Link to Windows",
            groupLabel = "Apps & Devices",
            icon = Icons.Rounded.DevicesOther,
            accentRole = CategoryAccentRole.SECONDARY,
            fallbackIntentAction = Settings.ACTION_CAST_SETTINGS,
            keywords = listOf("dex", "quick share", "windows", "auto", "cast", "buds", "wearable"),
            items = listOf(
                SettingControlItem(
                    id = "dev_quick_share",
                    categoryId = "connected_devices",
                    title = "Quick Share visibility",
                    subtitle = "Nearby peer-to-peer file sharing",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "quick_share_visibility",
                    defaultValue = "1",
                    segments = listOf(
                        SegmentOption("Off", "0"),
                        SegmentOption("Contacts", "1"),
                        SegmentOption("Everyone", "2")
                    ),
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_CAST_SETTINGS,
                    keywords = listOf("nearby share", "airdrop", "transfer")
                ),
                SettingControlItem(
                    id = "dev_dex",
                    categoryId = "connected_devices",
                    title = "Samsung DeX",
                    subtitle = "Desktop mode over HDMI or wireless",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "dex_on_pc_enabled",
                    defaultValue = "0",
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_CAST_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("desktop", "hdmi", "monitor")
                ),
                SettingControlItem(
                    id = "dev_link_windows",
                    categoryId = "connected_devices",
                    title = "Link to Windows",
                    subtitle = "Cross-device clipboard & screen",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "ltw_enabled",
                    defaultValue = "0",
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_CAST_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("pc", "phone link", "microsoft")
                ),
                SettingControlItem(
                    id = "dev_android_auto",
                    categoryId = "connected_devices",
                    title = "Cast & wireless display",
                    subtitle = "Mirror screen to TV or monitor",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_CAST_SETTINGS,
                    keywords = listOf("smart view", "miracast", "tv", "car")
                )
            )
        ),

        // 3. Privacy, Security & Personalization
        SettingCategory(
            id = "security_privacy",
            title = "Security & privacy",
            subtitle = "Biometrics, permissions, Auto Blocker",
            groupLabel = "Privacy & Personalization",
            icon = Icons.Rounded.Security,
            accentRole = CategoryAccentRole.ERROR_ALERT,
            fallbackIntentAction = Settings.ACTION_SECURITY_SETTINGS,
            keywords = listOf("security", "privacy", "fingerprint", "biometrics", "auto blocker", "knox", "selinux", "permissions"),
            items = listOf(
                SettingControlItem(
                    id = "sec_biometrics",
                    categoryId = "security_privacy",
                    title = "Device unlock & biometrics",
                    subtitle = "Fingerprint, face unlock & PIN",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_SECURITY_SETTINGS,
                    keywords = listOf("face", "fingerprint", "pin", "password")
                ),
                SettingControlItem(
                    id = "sec_privacy_dashboard",
                    categoryId = "security_privacy",
                    title = "Privacy dashboard & permissions",
                    subtitle = "Camera, mic & location timeline",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_PRIVACY_SETTINGS,
                    keywords = listOf("camera", "microphone", "dashboard")
                ),
                SettingControlItem(
                    id = "sec_auto_blocker",
                    categoryId = "security_privacy",
                    title = "Auto Blocker",
                    subtitle = "Block sideloading & USB ADB commands",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "rampart_blocked_adb_cmd",
                    defaultValue = "0",
                    isOneUiExclusive = true,
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_SECURITY_SETTINGS,
                    keywords = listOf("rampart", "sideload", "adb block")
                )
            )
        ),
        SettingCategory(
            id = "location",
            title = "Location",
            subtitle = "GPS services, Wi-Fi scanning",
            groupLabel = "Privacy & Personalization",
            icon = Icons.Rounded.LocationOn,
            accentRole = CategoryAccentRole.PRIMARY,
            fallbackIntentAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
            keywords = listOf("gps", "location", "scanning", "sos", "emergency"),
            items = listOf(
                SettingControlItem(
                    id = "loc_mode",
                    categoryId = "location",
                    title = "Use location",
                    subtitle = "Master GPS provider",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "location_mode",
                    defaultValue = "3",
                    trueValue = "3",
                    falseValue = "0",
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
                    keywords = listOf("gps", "gnss", "maps")
                ),
                SettingControlItem(
                    id = "loc_wifi_scan",
                    categoryId = "location",
                    title = "Wi-Fi scanning",
                    subtitle = "Background scanning when Wi-Fi is off",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "wifi_scan_always_enabled",
                    defaultValue = "0",
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
                    keywords = listOf("battery drain", "scan")
                )
            )
        ),
        SettingCategory(
            id = "wallpaper_style",
            title = "Wallpaper & style",
            subtitle = "Material You colors, themed icons",
            groupLabel = "Privacy & Personalization",
            icon = Icons.Rounded.Palette,
            accentRole = CategoryAccentRole.SECONDARY,
            fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
            keywords = listOf("wallpaper", "monet", "color palette", "theme", "good lock", "icons"),
            items = listOf(
                SettingControlItem(
                    id = "wall_monet",
                    categoryId = "wallpaper_style",
                    title = "Dynamic color palette",
                    subtitle = "Extract Monet tones from wallpaper",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "theme_customization_overlay_packages",
                    defaultValue = "1",
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("material you", "accent")
                ),
                SettingControlItem(
                    id = "wall_picker",
                    categoryId = "wallpaper_style",
                    title = "Change wallpaper",
                    subtitle = "Home & lock screen artwork",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = "android.intent.action.SET_WALLPAPER",
                    keywords = listOf("background", "home screen")
                )
            )
        ),
        SettingCategory(
            id = "lockscreen_aod",
            title = "Lock screen & AOD",
            subtitle = "Always On Display, tap to show",
            groupLabel = "Privacy & Personalization",
            icon = Icons.Rounded.Lock,
            accentRole = CategoryAccentRole.TERTIARY,
            fallbackIntentAction = Settings.ACTION_SECURITY_SETTINGS,
            keywords = listOf("aod", "always on display", "lock screen", "clock", "now bar"),
            items = listOf(
                SettingControlItem(
                    id = "aod_mode",
                    categoryId = "lockscreen_aod",
                    title = "Always On Display",
                    subtitle = "Show clock & alerts when screen is off",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "aod_mode",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    fallbackIntentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    keywords = listOf("aod", "ambient")
                ),
                SettingControlItem(
                    id = "aod_tap_to_show",
                    categoryId = "lockscreen_aod",
                    title = "Tap to show AOD",
                    subtitle = "Illuminate for 10s on tap",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "aod_tap_to_show_mode",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("tap", "oled", "battery")
                )
            )
        ),

        // 4. System, Accounts, Developer & Niche Extras (Ordered at bottom by significance)
        SettingCategory(
            id = "general_management",
            title = "System & languages",
            subtitle = "Languages, keyboard, date, CSC shutter",
            groupLabel = "System",
            icon = Icons.Rounded.Tune,
            accentRole = CategoryAccentRole.PRIMARY,
            fallbackIntentAction = Settings.ACTION_LOCALE_SETTINGS,
            keywords = listOf("language", "keyboard", "date", "time", "csc", "shutter sound", "reset"),
            items = listOf(
                SettingControlItem(
                    id = "gen_languages",
                    categoryId = "general_management",
                    title = "Languages",
                    subtitle = "System & per-app locales",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_LOCALE_SETTINGS,
                    keywords = listOf("locale", "translation")
                ),
                SettingControlItem(
                    id = "gen_keyboard",
                    categoryId = "general_management",
                    title = "Keyboard",
                    subtitle = "Gboard, Samsung Keyboard & spell check",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
                    keywords = listOf("ime", "gboard", "typing")
                ),
                SettingControlItem(
                    id = "gen_datetime",
                    categoryId = "general_management",
                    title = "Date & time",
                    subtitle = "24-hour format & time zone",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_DATE_SETTINGS,
                    keywords = listOf("clock", "timezone", "ntp")
                ),
                SettingControlItem(
                    id = "gen_shutter_sound",
                    categoryId = "general_management",
                    title = "Disable camera shutter sound",
                    subtitle = "Override KR/JP CSC lock",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "csc_pref_camera_forced_shuttersound_key",
                    defaultValue = "0",
                    trueValue = "0",
                    falseValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("camera", "csc", "mute shutter", "silent camera")
                )
            )
        ),
        SettingCategory(
            id = "accounts_backup",
            title = "Accounts & backup",
            subtitle = "Google, Samsung, cloud sync",
            groupLabel = "System",
            icon = Icons.Rounded.AccountCircle,
            accentRole = CategoryAccentRole.SECONDARY,
            fallbackIntentAction = Settings.ACTION_SYNC_SETTINGS,
            keywords = listOf("google", "samsung account", "backup", "sync", "cloud", "users"),
            items = listOf(
                SettingControlItem(
                    id = "acc_manage",
                    categoryId = "accounts_backup",
                    title = "Accounts & sync",
                    subtitle = "Manage Google & Samsung accounts",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_SYNC_SETTINGS,
                    keywords = listOf("google", "email", "sync")
                ),
                SettingControlItem(
                    id = "acc_backup",
                    categoryId = "accounts_backup",
                    title = "Backup & restore",
                    subtitle = "System backup transport",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_PRIVACY_SETTINGS,
                    keywords = listOf("restore", "cloud")
                )
            )
        ),
        SettingCategory(
            id = "developer_about",
            title = "Developer options & about",
            subtitle = "ADB, 0.5x animations, build info",
            groupLabel = "System",
            icon = Icons.Rounded.Code,
            accentRole = CategoryAccentRole.SECONDARY,
            fallbackIntentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            keywords = listOf("developer", "adb", "usb debugging", "animation scale", "refresh rate overlay", "dpi", "about phone"),
            items = listOf(
                SettingControlItem(
                    id = "dev_adb",
                    categoryId = "developer_about",
                    title = "USB debugging",
                    subtitle = "Debug bridge over USB",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "adb_enabled",
                    defaultValue = "0",
                    requiresRootForWrite = true,
                    fallbackIntentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                    keywords = listOf("adb", "debug", "usb")
                ),
                SettingControlItem(
                    id = "dev_anim_window",
                    categoryId = "developer_about",
                    title = "Window animation scale",
                    subtitle = "Window transition speed",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "window_animation_scale",
                    defaultValue = "1.0",
                    segments = listOf(
                        SegmentOption("Off", "0.0"),
                        SegmentOption("0.5x", "0.5"),
                        SegmentOption("1.0x", "1.0"),
                        SegmentOption("1.5x", "1.5")
                    ),
                    requiresRootForWrite = true,
                    keywords = listOf("speed", "transitions", "fast")
                ),
                SettingControlItem(
                    id = "dev_anim_transition",
                    categoryId = "developer_about",
                    title = "Transition animation scale",
                    subtitle = "Activity switch speed",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "transition_animation_scale",
                    defaultValue = "1.0",
                    segments = listOf(
                        SegmentOption("Off", "0.0"),
                        SegmentOption("0.5x", "0.5"),
                        SegmentOption("1.0x", "1.0"),
                        SegmentOption("1.5x", "1.5")
                    ),
                    requiresRootForWrite = true,
                    keywords = listOf("transitions", "0.5x")
                ),
                SettingControlItem(
                    id = "dev_anim_animator",
                    categoryId = "developer_about",
                    title = "Animator duration scale",
                    subtitle = "Widget & spring motion speed",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "animator_duration_scale",
                    defaultValue = "1.0",
                    segments = listOf(
                        SegmentOption("Off", "0.0"),
                        SegmentOption("0.5x", "0.5"),
                        SegmentOption("1.0x", "1.0"),
                        SegmentOption("1.5x", "1.5")
                    ),
                    requiresRootForWrite = true,
                    keywords = listOf("animator", "speed")
                ),
                SettingControlItem(
                    id = "dev_show_refresh",
                    categoryId = "developer_about",
                    title = "Show refresh rate",
                    subtitle = "Live Hz overlay in corner",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "show_refresh_rate",
                    defaultValue = "0",
                    requiresRootForWrite = true,
                    keywords = listOf("fps", "hz", "overlay")
                ),
                SettingControlItem(
                    id = "dev_about_intent",
                    categoryId = "developer_about",
                    title = "About phone",
                    subtitle = "Model, IMEI, Knox & regulatory info",
                    controlType = SettingControlType.INTENT_LINK,
                    fallbackIntentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    keywords = listOf("imei", "model", "knox", "serial", "android version")
                )
            )
        ),
        SettingCategory(
            id = "modes_routines",
            title = "Modes & routines",
            subtitle = "Do Not Disturb, sleep grayscale",
            groupLabel = "Samsung Extras",
            icon = Icons.Rounded.Schedule,
            accentRole = CategoryAccentRole.PRIMARY,
            fallbackIntentAction = Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS,
            keywords = listOf("bixby routines", "automation", "sleep", "driving", "focus"),
            items = listOf(
                SettingControlItem(
                    id = "mode_dnd",
                    categoryId = "modes_routines",
                    title = "Do Not Disturb",
                    subtitle = "Mute calls and alerts",
                    controlType = SettingControlType.SEGMENTED,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "zen_mode",
                    defaultValue = "0",
                    segments = listOf(
                        SegmentOption("Off", "0"),
                        SegmentOption("Priority", "1"),
                        SegmentOption("Total", "2")
                    ),
                    fallbackIntentAction = Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS,
                    requiresRootForWrite = true,
                    keywords = listOf("dnd", "silent", "focus")
                ),
                SettingControlItem(
                    id = "mode_sleep_grayscale",
                    categoryId = "modes_routines",
                    title = "Grayscale mode",
                    subtitle = "Monochrome display filter",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SECURE,
                    settingKey = "accessibility_display_daltonizer_enabled",
                    defaultValue = "0",
                    requiresRootForWrite = true,
                    keywords = listOf("grayscale", "monochrome", "bedtime")
                )
            )
        ),
        SettingCategory(
            id = "galaxy_ai",
            title = "Galaxy AI & intelligence",
            subtitle = "On-device NPU, Live Translate, Now Brief",
            groupLabel = "Samsung Extras",
            icon = Icons.Rounded.AutoAwesome,
            accentRole = CategoryAccentRole.TERTIARY,
            fallbackIntentAction = Settings.ACTION_SETTINGS,
            keywords = listOf("galaxy ai", "now brief", "now bar", "call assist", "audio eraser", "on device"),
            items = listOf(
                SettingControlItem(
                    id = "ai_on_device_only",
                    categoryId = "galaxy_ai",
                    title = "Process data only on device",
                    subtitle = "Restrict AI tasks to local NPU",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.GLOBAL,
                    settingKey = "ai_process_on_device_only",
                    defaultValue = "0",
                    isOneUiExclusive = true,
                    requiresRootForWrite = true,
                    keywords = listOf("privacy", "npu", "offline ai", "local")
                ),
                SettingControlItem(
                    id = "ai_now_brief",
                    categoryId = "galaxy_ai",
                    title = "Now Brief & Now Bar",
                    subtitle = "Contextual lock screen cards",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "now_brief_enabled",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("now bar", "briefing", "widget", "one ui 8")
                ),
                SettingControlItem(
                    id = "ai_call_assist",
                    categoryId = "galaxy_ai",
                    title = "Call Assist live translate",
                    subtitle = "Real-time call voice translation",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "call_assist_live_translate",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("translate", "voice", "interpreter")
                ),
                SettingControlItem(
                    id = "ai_audio_eraser",
                    categoryId = "galaxy_ai",
                    title = "Audio Eraser",
                    subtitle = "Video noise isolation",
                    controlType = SettingControlType.SWITCH,
                    namespace = SettingNamespace.SYSTEM,
                    settingKey = "audio_eraser_enabled",
                    defaultValue = "1",
                    isOneUiExclusive = true,
                    keywords = listOf("noise", "wind", "voice isolation")
                )
            )
        )
    )

    val allControls: List<SettingControlItem> = categories.flatMap { it.items }

    private val categoryById = categories.associateBy { it.id }

    fun getCategory(id: String): SettingCategory? = categoryById[id]
}

sealed interface SearchResultItem {
    val score: Int
    val uniqueKey: String

    data class CategoryMatch(
        val category: SettingCategory,
        override val score: Int
    ) : SearchResultItem {
        override val uniqueKey: String = "cat_${category.id}"
    }

    data class ControlMatch(
        val control: SettingControlItem,
        val categoryTitle: String,
        override val score: Int
    ) : SearchResultItem {
        override val uniqueKey: String = "ctrl_${control.id}"
    }

    data class PowerFeatureMatch(
        val id: String,
        val title: String,
        val subtitle: String,
        val targetTabIndex: Int,
        override val score: Int
    ) : SearchResultItem {
        override val uniqueKey: String = "pwr_$id"
    }

    data class PropMatch(
        val prop: SystemPropertyItem,
        override val score: Int
    ) : SearchResultItem {
        override val uniqueKey: String = "prop_${prop.key}"
    }

    data class AppMatch(
        val app: AppEntry,
        override val score: Int
    ) : SearchResultItem {
        override val uniqueKey: String = "app_${app.packageName}"
    }
}

/**
 * Ultra-fast weighted search engine indexing all 16 One UI 8.0 categories, controls,
 * Samsung/Root power features, live getprop entries, and installed packages.
 */
object SettingsSearchEngine {

    private data class PowerFeatureDescriptor(
        val id: String,
        val title: String,
        val subtitle: String,
        val targetTabIndex: Int,
        val keywords: List<String>
    )

    private val powerFeatures = listOf(
        PowerFeatureDescriptor(
            id = "cpu_gpu",
            title = "CPU & GPU Governor Tuner",
            subtitle = "Adjust scaling governors, min/max clocks & gaming profiles",
            targetTabIndex = 1,
            keywords = listOf("cpu", "gpu", "governor", "schedutil", "performance", "clock", "overclock", "kernel")
        ),
        PowerFeatureDescriptor(
            id = "thermal_zram",
            title = "Thermal Zones & ZRAM Swappiness",
            subtitle = "Inspect live SoC temperatures, vm.swappiness & fstrim",
            targetTabIndex = 1,
            keywords = listOf("thermal", "temperature", "zram", "swappiness", "fstrim", "ram plus")
        ),
        PowerFeatureDescriptor(
            id = "prop_editor",
            title = "System Property (resetprop / build.prop)",
            subtitle = "Search & edit live Android / One UI system properties",
            targetTabIndex = 1,
            keywords = listOf("build.prop", "resetprop", "setprop", "getprop", "csc", "spoof")
        ),
        PowerFeatureDescriptor(
            id = "csc_tweaks",
            title = "Samsung CSC & Hidden Tweaks",
            subtitle = "Active CSC sales code, camera shutter, 120Hz & RAM Plus",
            targetTabIndex = 1,
            keywords = listOf("csc", "samsung", "one ui", "shutter", "ram plus", "band")
        ),
        PowerFeatureDescriptor(
            id = "debloater",
            title = "One UI System App Debloater",
            subtitle = "Freeze, uninstall for user 0, or restore Samsung bloatware",
            targetTabIndex = 2,
            keywords = listOf("debloat", "bloatware", "freeze", "bixby", "uninstall", "disable")
        ),
        PowerFeatureDescriptor(
            id = "resukisu_hook",
            title = "ReSukiSU & LSPosed System Hook",
            subtitle = "Root manager telemetry, SUSFS status, QS gear hijack & su console",
            targetTabIndex = 3,
            keywords = listOf("resukisu", "sukisu", "kernelsu", "magisk", "susfs", "lsposed", "xposed", "hook", "qs gear", "selinux")
        )
    )

    fun search(
        query: String,
        props: List<SystemPropertyItem>,
        apps: List<AppEntry>,
        limit: Int = 36
    ): List<SearchResultItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val tokens = q.split(Regex("\\s+")).filter { it.isNotEmpty() }

        val results = ArrayList<SearchResultItem>(limit + 8)

        // 1. Score Categories
        for (cat in OneUiSettingsCatalog.categories) {
            val score = scoreFields(
                q, tokens,
                primary = cat.title,
                secondary = cat.subtitle,
                keywords = cat.keywords
            )
            if (score > 0) {
                results += SearchResultItem.CategoryMatch(cat, score + 18)
            }
        }

        // 2. Score Individual Settings Controls
        for (ctrl in OneUiSettingsCatalog.allControls) {
            val catTitle = OneUiSettingsCatalog.getCategory(ctrl.categoryId)?.title.orEmpty()
            val score = scoreFields(
                q, tokens,
                primary = ctrl.title,
                secondary = "${ctrl.subtitle} ${ctrl.settingKey.orEmpty()}",
                keywords = ctrl.keywords
            )
            if (score > 0) {
                results += SearchResultItem.ControlMatch(ctrl, catTitle, score + 10)
            }
        }

        // 3. Score Root / Kernel / ReSukiSU / LSPosed Power Features
        for (pf in powerFeatures) {
            val score = scoreFields(
                q, tokens,
                primary = pf.title,
                secondary = pf.subtitle,
                keywords = pf.keywords
            )
            if (score > 0) {
                results += SearchResultItem.PowerFeatureMatch(
                    id = pf.id,
                    title = pf.title,
                    subtitle = pf.subtitle,
                    targetTabIndex = pf.targetTabIndex,
                    score = score + 12
                )
            }
        }

        // 4. Score Installed Apps (capped at top 8 matches)
        var appMatches = 0
        for (app in apps) {
            val score = scoreFields(
                q, tokens,
                primary = app.label,
                secondary = app.packageName,
                keywords = if (app.isSamsungBloat) listOf("bloat", "samsung") else emptyList()
            )
            if (score > 0) {
                results += SearchResultItem.AppMatch(app, score - 5)
                appMatches++
                if (appMatches >= 8 && results.size > limit) break
            }
        }

        // 5. Score System Props (capped at top 8 matches)
        var propMatches = 0
        for (prop in props) {
            val score = scoreFields(
                q, tokens,
                primary = prop.key,
                secondary = prop.value,
                keywords = emptyList()
            )
            if (score > 0) {
                results += SearchResultItem.PropMatch(prop, score - 8)
                propMatches++
                if (propMatches >= 8) break
            }
        }

        return results.sortedByDescending { it.score }.take(limit)
    }

    private fun scoreFields(
        query: String,
        tokens: List<String>,
        primary: String,
        secondary: String,
        keywords: List<String>
    ): Int {
        val p = primary.lowercase()
        val s = secondary.lowercase()
        val kJoined = keywords.joinToString(" ").lowercase()

        var score = 0
        if (p == query) score += 120
        else if (p.startsWith(query)) score += 90
        else if (p.contains(query)) score += 65

        if (keywords.any { it.equals(query, ignoreCase = true) }) score += 85
        else if (kJoined.contains(query)) score += 45

        if (s.contains(query)) score += 30

        if (tokens.size > 1) {
            val combined = "$p $s $kJoined"
            if (tokens.all { combined.contains(it) }) {
                score += 50
            }
        } else if (score == 0) {
            // Subsequence fuzzy fallback for quick abbreviations (e.g. "120hz", "aod")
            val combined = "$p $kJoined"
            if (isSubsequence(query, combined)) {
                score += 18
            }
        }
        return score
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        if (needle.length < 3 || needle.length > 16) return false
        var ni = 0
        for (ch in haystack) {
            if (ch == needle[ni]) {
                ni++
                if (ni == needle.length) return true
            }
        }
        return false
    }
}
