package com.example.ui

import android.app.Application
import android.media.AudioManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.root.RootEnvironmentStatus
import com.example.core.root.RootManagerDetector
import com.example.core.root.RootShell
import com.example.core.root.ShellLogEntry
import com.example.core.settings.OneUiSettingsCatalog
import com.example.core.settings.SearchResultItem
import com.example.core.settings.SettingsSearchEngine
import com.example.core.system.AppEntry
import com.example.core.system.CpuClusterInfo
import com.example.core.system.DeviceTelemetry
import com.example.core.system.GpuInfo
import com.example.core.system.KernelProfile
import com.example.core.system.PrismPreferencesRepository
import com.example.core.system.PrismUserPreferences
import com.example.core.system.SettingControlItem
import com.example.core.system.SettingNamespace
import com.example.core.system.SystemControlRepository
import com.example.core.system.SystemPropertyItem
import com.example.core.system.ThermalZoneInfo
import com.example.core.system.WriteOutcome
import com.example.xposed.HookConfigProvider
import com.example.xposed.HookStatusBridge
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppFilter(val label: String) {
    BLOAT("Samsung Bloat"),
    ALL("All"),
    SYSTEM("System"),
    USER("User"),
    DISABLED("Frozen / Disabled")
}

data class HookConfigState(
    val interceptActionSettings: Boolean = true,
    val hijackSystemUiGear: Boolean = true,
    val redirectSecSettings: Boolean = true,
    val forwardSubSettings: Boolean = true
)

data class UiFeedbackEvent(
    val message: String,
    val fallbackIntentAction: String? = null
)

@OptIn(FlowPreview::class)
class PrismViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefsRepo = PrismPreferencesRepository(appContext)

    val userPrefs: StateFlow<PrismUserPreferences> = prefsRepo.preferences.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrismUserPreferences()
    )

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _rootStatus = MutableStateFlow(RootEnvironmentStatus())
    val rootStatus: StateFlow<RootEnvironmentStatus> = _rootStatus.asStateFlow()

    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _settingValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val settingValues: StateFlow<Map<String, String>> = _settingValues.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    private val _highlightedControlId = MutableStateFlow<String?>(null)
    val highlightedControlId: StateFlow<String?> = _highlightedControlId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cpuClusters = MutableStateFlow<List<CpuClusterInfo>>(emptyList())
    val cpuClusters: StateFlow<List<CpuClusterInfo>> = _cpuClusters.asStateFlow()

    private val _gpuInfo = MutableStateFlow<GpuInfo?>(null)
    val gpuInfo: StateFlow<GpuInfo?> = _gpuInfo.asStateFlow()

    private val _thermalZones = MutableStateFlow<List<ThermalZoneInfo>>(emptyList())
    val thermalZones: StateFlow<List<ThermalZoneInfo>> = _thermalZones.asStateFlow()

    private val _systemProps = MutableStateFlow<List<SystemPropertyItem>>(emptyList())
    val systemProps: StateFlow<List<SystemPropertyItem>> = _systemProps.asStateFlow()

    private val _propFilterQuery = MutableStateFlow("")
    val propFilterQuery: StateFlow<String> = _propFilterQuery.asStateFlow()

    private val _installedApps = MutableStateFlow<List<AppEntry>>(emptyList())
    val installedApps: StateFlow<List<AppEntry>> = _installedApps.asStateFlow()

    private val _appSearchQuery = MutableStateFlow("")
    val appSearchQuery: StateFlow<String> = _appSearchQuery.asStateFlow()

    private val _appFilter = MutableStateFlow(AppFilter.BLOAT)
    val appFilter: StateFlow<AppFilter> = _appFilter.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _hookConfig = MutableStateFlow(loadHookConfig())
    val hookConfig: StateFlow<HookConfigState> = _hookConfig.asStateFlow()

    val shellLogs: StateFlow<List<ShellLogEntry>> = RootShell.logs

    private val _feedbackEvents = MutableSharedFlow<UiFeedbackEvent>(extraBufferCapacity = 8)
    val feedbackEvents: SharedFlow<UiFeedbackEvent> = _feedbackEvents.asSharedFlow()

    val searchResults: StateFlow<List<SearchResultItem>> = combine(
        _searchQuery.debounce(60),
        _systemProps,
        _installedApps
    ) { query, props, apps ->
        if (query.isBlank()) emptyList() else SettingsSearchEngine.search(query, props, apps)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProps: StateFlow<List<SystemPropertyItem>> = combine(
        _propFilterQuery.debounce(60),
        _systemProps
    ) { query, props ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) props.take(120)
        else props.filter { it.key.lowercase().contains(q) || it.value.lowercase().contains(q) }.take(120)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredApps: StateFlow<List<AppEntry>> = combine(
        _appSearchQuery.debounce(60),
        _appFilter,
        _installedApps
    ) { query, filter, apps ->
        val q = query.trim().lowercase()
        apps.filter { app ->
            val matchesFilter = when (filter) {
                AppFilter.BLOAT -> app.isSamsungBloat
                AppFilter.ALL -> true
                AppFilter.SYSTEM -> app.isSystemApp
                AppFilter.USER -> !app.isSystemApp
                AppFilter.DISABLED -> !app.isEnabled
            }
            val matchesQuery = q.isEmpty() ||
                app.label.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _rootStatus.value = RootManagerDetector.inspect(appContext)
            _telemetry.value = SystemControlRepository.collectTelemetry(appContext)
            loadCatalogValues()
            loadPowerTelemetry()
            loadAppsInternal()
        }
    }

    fun refreshTelemetryOnly() {
        viewModelScope.launch {
            _telemetry.value = SystemControlRepository.collectTelemetry(appContext)
            _cpuClusters.value = SystemControlRepository.loadCpuClusters()
            _gpuInfo.value = SystemControlRepository.loadGpuInfo()
            _thermalZones.value = SystemControlRepository.loadThermalZones()
        }
    }

    fun reProbeRoot() {
        viewModelScope.launch {
            _rootStatus.value = RootManagerDetector.inspect(appContext)
            val status = _rootStatus.value
            val msg = if (status.isRooted) {
                "Root verified via ${status.solution.displayName} (${status.suVersion})"
            } else {
                "su denied or unavailable — running in Standard Fallback Mode"
            }
            _feedbackEvents.tryEmit(UiFeedbackEvent(msg))
            loadCatalogValues()
            loadPowerTelemetry()
        }
    }

    private suspend fun loadCatalogValues() {
        val map = mutableMapOf<String, String>()
        for (item in OneUiSettingsCatalog.allControls) {
            val key = item.settingKey ?: continue
            val valStr = when (key) {
                "prism_audio_ringer_mode" -> SystemControlRepository.readRingerModeValue(appContext)
                "prism_audio_media" -> SystemControlRepository.readAudioPercent(appContext, AudioManager.STREAM_MUSIC).toString()
                "prism_audio_ring" -> SystemControlRepository.readAudioPercent(appContext, AudioManager.STREAM_RING).toString()
                "prism_audio_notif" -> SystemControlRepository.readAudioPercent(appContext, AudioManager.STREAM_NOTIFICATION).toString()
                else -> {
                    val ns = item.namespace ?: continue
                    SystemControlRepository.readSetting(appContext, ns, key, item.defaultValue)
                }
            }
            map[item.id] = valStr
        }
        _settingValues.value = map
    }

    private suspend fun loadPowerTelemetry() {
        _cpuClusters.value = SystemControlRepository.loadCpuClusters()
        _gpuInfo.value = SystemControlRepository.loadGpuInfo()
        _thermalZones.value = SystemControlRepository.loadThermalZones()
        _systemProps.value = SystemControlRepository.loadSystemProperties()
    }

    private suspend fun loadAppsInternal() {
        _isLoadingApps.value = true
        _installedApps.value = SystemControlRepository.loadInstalledApps(appContext)
        _isLoadingApps.value = false
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun openCategory(categoryId: String?, highlightControlId: String? = null) {
        _selectedCategoryId.value = categoryId
        _highlightedControlId.value = highlightControlId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitSearchToHistory(query: String) {
        viewModelScope.launch { prefsRepo.addRecentSearch(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { prefsRepo.clearRecentSearches() }
    }

    fun handleSearchSelection(item: SearchResultItem) {
        commitSearchToHistory(_searchQuery.value)
        when (item) {
            is SearchResultItem.CategoryMatch -> {
                _selectedTab.value = 0
                openCategory(item.category.id, null)
            }
            is SearchResultItem.ControlMatch -> {
                _selectedTab.value = 0
                openCategory(item.control.categoryId, item.control.id)
            }
            is SearchResultItem.PowerFeatureMatch -> {
                _selectedTab.value = item.targetTabIndex
            }
            is SearchResultItem.AppMatch -> {
                _appFilter.value = AppFilter.ALL
                _appSearchQuery.value = item.app.packageName
                _selectedTab.value = 2
            }
            is SearchResultItem.PropMatch -> {
                _propFilterQuery.value = item.prop.key
                _selectedTab.value = 1
            }
        }
    }

    fun updateSettingOptimistic(control: SettingControlItem, newValue: String) {
        _settingValues.value = _settingValues.value + (control.id to newValue)
    }

    fun applySetting(control: SettingControlItem, newValue: String) {
        val previous = _settingValues.value[control.id] ?: control.defaultValue
        _settingValues.value = _settingValues.value + (control.id to newValue)

        viewModelScope.launch {
            when (val outcome = SystemControlRepository.writeSetting(appContext, control, newValue)) {
                is WriteOutcome.AppliedViaRoot -> {
                    _feedbackEvents.tryEmit(UiFeedbackEvent("Applied: ${control.title}"))
                    if (control.settingKey == "refresh_rate_mode") {
                        _telemetry.value = SystemControlRepository.collectTelemetry(appContext)
                    }
                }
                is WriteOutcome.AppliedViaApi -> {
                    _feedbackEvents.tryEmit(UiFeedbackEvent("Updated: ${control.title}"))
                }
                is WriteOutcome.FallbackIntentNeeded -> {
                    _settingValues.value = _settingValues.value + (control.id to previous)
                    _feedbackEvents.tryEmit(
                        UiFeedbackEvent(
                            message = outcome.reason,
                            fallbackIntentAction = outcome.intentAction
                        )
                    )
                }
                is WriteOutcome.Failed -> {
                    _settingValues.value = _settingValues.value + (control.id to previous)
                    _feedbackEvents.tryEmit(UiFeedbackEvent(outcome.message))
                }
            }
        }
    }

    fun applyOneUiAnimationBoost() {
        viewModelScope.launch {
            val animIds = listOf("dev_anim_window", "dev_anim_transition", "dev_anim_animator")
            val controls = OneUiSettingsCatalog.allControls.filter { it.id in animIds }
            var appliedCount = 0
            for (ctrl in controls) {
                val res = SystemControlRepository.writeSetting(appContext, ctrl, "0.5")
                if (res is WriteOutcome.AppliedViaRoot || res is WriteOutcome.AppliedViaApi) {
                    _settingValues.value = _settingValues.value + (ctrl.id to "0.5")
                    appliedCount++
                }
            }
            val msg = if (appliedCount > 0) {
                "All 3 animation scales set to 0.5x"
            } else {
                "Root (su) required for global animation scale write"
            }
            _feedbackEvents.tryEmit(UiFeedbackEvent(msg))
        }
    }

    fun selectKernelProfile(profile: KernelProfile) {
        viewModelScope.launch {
            prefsRepo.setKernelProfile(profile)
            val ok = SystemControlRepository.applyKernelProfile(profile, _cpuClusters.value)
            _cpuClusters.value = SystemControlRepository.loadCpuClusters()
            _telemetry.value = SystemControlRepository.collectTelemetry(appContext)
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(
                    if (ok) "${profile.label} profile applied" else "Root required to write cpufreq/sysctl"
                )
            )
        }
    }

    fun setCpuGovernor(policyName: String, governor: String) {
        viewModelScope.launch {
            val ok = SystemControlRepository.setCpuGovernor(policyName, governor)
            _cpuClusters.value = SystemControlRepository.loadCpuClusters()
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(if (ok) "$policyName -> $governor" else "Root required for CPU sysfs")
            )
        }
    }

    fun setGpuGovernor(basePath: String, governor: String) {
        viewModelScope.launch {
            val ok = SystemControlRepository.setGpuGovernor(basePath, governor)
            _gpuInfo.value = SystemControlRepository.loadGpuInfo()
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(if (ok) "GPU governor -> $governor" else "Root required for GPU sysfs")
            )
        }
    }

    fun setSwappiness(value: Int) {
        viewModelScope.launch {
            val ok = SystemControlRepository.setSwappiness(value)
            _telemetry.value = SystemControlRepository.collectTelemetry(appContext)
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(if (ok) "vm.swappiness = $value" else "Root required for sysctl")
            )
        }
    }

    fun runFsTrim() {
        viewModelScope.launch {
            val out = SystemControlRepository.runFsTrim()
            _feedbackEvents.tryEmit(UiFeedbackEvent(out))
        }
    }

    fun updatePropFilter(query: String) {
        _propFilterQuery.value = query
    }

    fun editSystemProperty(key: String, newValue: String) {
        viewModelScope.launch {
            val res = RootShell.setOrResetProp(key, newValue)
            _systemProps.value = SystemControlRepository.loadSystemProperties()
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(
                    if (res.isSuccess) "Updated $key = $newValue"
                    else "Failed to set $key (Root required)"
                )
            )
        }
    }

    fun updateAppSearchQuery(query: String) {
        _appSearchQuery.value = query
    }

    fun updateAppFilter(filter: AppFilter) {
        _appFilter.value = filter
    }

    fun refreshApps() {
        viewModelScope.launch { loadAppsInternal() }
    }

    fun toggleAppEnabled(app: AppEntry) {
        viewModelScope.launch {
            val targetEnable = !app.isEnabled
            val ok = SystemControlRepository.setAppEnabled(app.packageName, targetEnable)
            if (ok) {
                loadAppsInternal()
                _feedbackEvents.tryEmit(
                    UiFeedbackEvent("${if (targetEnable) "Enabled" else "Frozen"} ${app.label}")
                )
            } else {
                _feedbackEvents.tryEmit(UiFeedbackEvent("Root required to freeze/enable ${app.label}"))
            }
        }
    }

    fun forceStopApp(app: AppEntry) {
        viewModelScope.launch {
            val ok = SystemControlRepository.forceStopApp(app.packageName)
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(if (ok) "Force stopped ${app.label}" else "Root required for am force-stop")
            )
        }
    }

    fun clearAppCache(app: AppEntry) {
        viewModelScope.launch {
            val ok = SystemControlRepository.clearAppCache(app.packageName)
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(if (ok) "Cleared cache for ${app.label}" else "Root required to wipe app cache")
            )
        }
    }

    fun uninstallOrRestoreApp(app: AppEntry) {
        viewModelScope.launch {
            val ok = if (app.isEnabled) {
                SystemControlRepository.uninstallAppForUserZero(app.packageName)
            } else {
                SystemControlRepository.restoreSystemApp(app.packageName)
            }
            if (ok) loadAppsInternal()
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(
                    if (ok) "Package state updated for ${app.label}" else "Root required for pm user 0 action"
                )
            )
        }
    }

    fun setSelinuxEnforcing(enforcing: Boolean) {
        viewModelScope.launch {
            val ok = SystemControlRepository.setSelinuxEnforcing(enforcing)
            _rootStatus.value = RootManagerDetector.inspect(appContext)
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(
                    if (ok) "SELinux set to ${if (enforcing) "Enforcing" else "Permissive"}"
                    else "Root required (or locked by kernel) for setenforce"
                )
            )
        }
    }

    fun toggleRootModule(moduleId: String, enabled: Boolean) {
        viewModelScope.launch {
            val ok = RootManagerDetector.setModuleEnabled(moduleId, enabled)
            _rootStatus.value = RootManagerDetector.inspect(appContext)
            _feedbackEvents.tryEmit(
                UiFeedbackEvent(
                    if (ok) "Module $moduleId ${if (enabled) "enabled" else "disabled"} (reboot to apply)"
                    else "Failed to toggle module $moduleId"
                )
            )
        }
    }

    fun updateHookFlag(key: String, value: Boolean) {
        HookConfigProvider.setFlag(appContext, key, value)
        _hookConfig.value = loadHookConfig()
        _feedbackEvents.tryEmit(UiFeedbackEvent("LSPosed hook rule updated"))
    }

    fun runCustomShellCommand(cmd: String) {
        if (cmd.isBlank()) return
        viewModelScope.launch {
            val res = RootShell.execRoot(cmd.trim())
            _feedbackEvents.tryEmit(
                UiFeedbackEvent("Exit ${res.exitCode}: ${res.stdout.ifBlank { res.stderr }.take(80)}")
            )
        }
    }

    fun clearShellLogs() {
        RootShell.clearLogs()
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun openRootManager() {
        val launched = RootManagerDetector.launchRootManager(appContext, _rootStatus.value.managerPackage)
        if (!launched) {
            _feedbackEvents.tryEmit(
                UiFeedbackEvent("No ReSukiSU / KernelSU / Magisk / APatch app found")
            )
        }
    }

    fun openLsposedManager() {
        viewModelScope.launch {
            val ok = RootManagerDetector.launchLsposedManager(appContext)
            if (!ok) {
                _feedbackEvents.tryEmit(
                    UiFeedbackEvent("LSPosed Manager not detected (dial *#*#5776733#*#* or check notification)")
                )
            }
        }
    }

    fun launchStockSettingsBypass() {
        val ok = SystemControlRepository.launchStockSettingsBypass(appContext)
        if (!ok) {
            _feedbackEvents.tryEmit(UiFeedbackEvent("Stock Samsung Settings package not found"))
        }
    }

    fun launchSystemIntent(action: String?, packageData: String? = null) {
        val ok = SystemControlRepository.launchSystemIntent(appContext, action, packageData)
        if (!ok) {
            _feedbackEvents.tryEmit(UiFeedbackEvent("System activity unavailable on this build"))
        }
    }

    fun openWriteSettingsGrant() {
        SystemControlRepository.openWriteSettingsPermission(appContext)
    }

    fun routeFromExternalIntentAction(action: String?) {
        if (action.isNullOrBlank()) return
        val match = when (action) {
            android.provider.Settings.ACTION_WIFI_SETTINGS,
            android.provider.Settings.ACTION_BLUETOOTH_SETTINGS,
            android.provider.Settings.ACTION_NFC_SETTINGS,
            android.provider.Settings.ACTION_WIRELESS_SETTINGS -> "connections"
            android.provider.Settings.ACTION_DISPLAY_SETTINGS,
            android.provider.Settings.ACTION_NIGHT_DISPLAY_SETTINGS -> "display"
            android.provider.Settings.ACTION_SOUND_SETTINGS -> "sounds"
            android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS -> "battery_care"
            android.provider.Settings.ACTION_SECURITY_SETTINGS,
            android.provider.Settings.ACTION_PRIVACY_SETTINGS -> "security_privacy"
            android.provider.Settings.ACTION_APPLICATION_SETTINGS -> "apps_overview"
            android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS -> "developer_about"
            else -> null
        }
        if (match != null) {
            _selectedTab.value = 0
            openCategory(match, null)
        }
    }

    private fun loadHookConfig(): HookConfigState {
        return HookConfigState(
            interceptActionSettings = HookConfigProvider.getFlag(appContext, HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS, true),
            hijackSystemUiGear = HookConfigProvider.getFlag(appContext, HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR, true),
            redirectSecSettings = HookConfigProvider.getFlag(appContext, HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS, true),
            forwardSubSettings = HookConfigProvider.getFlag(appContext, HookStatusBridge.KEY_FORWARD_SUB_SETTINGS, true)
        )
    }
}
