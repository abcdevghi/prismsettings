package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.PrismViewModel
import com.example.ui.components.PrismMotion
import com.example.ui.screens.AppDebloaterScreen
import com.example.ui.screens.RootHookScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.TweaksSuiteScreen
import com.example.ui.theme.PrismSettingsTheme
import com.example.xposed.HookStatusBridge

private data class PrismNavItem(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {

    private val viewModel: PrismViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()

            PrismSettingsTheme(
                themeMode = userPrefs.themeMode,
                dynamicColor = userPrefs.dynamicColor
            ) {
                PrismSettingsApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val targetAction = intent?.getStringExtra(HookStatusBridge.EXTRA_TARGET_ACTION)
            ?: intent?.action
        viewModel.routeFromExternalIntentAction(targetAction)
    }
}

@Composable
fun PrismSettingsApp(viewModel: PrismViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val rootStatus by viewModel.rootStatus.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val settingValues by viewModel.settingValues.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val highlightedControlId by viewModel.highlightedControlId.collectAsStateWithLifecycle()

    val cpuClusters by viewModel.cpuClusters.collectAsStateWithLifecycle()
    val gpuInfo by viewModel.gpuInfo.collectAsStateWithLifecycle()
    val thermalZones by viewModel.thermalZones.collectAsStateWithLifecycle()
    val filteredProps by viewModel.filteredProps.collectAsStateWithLifecycle()
    val propFilterQuery by viewModel.propFilterQuery.collectAsStateWithLifecycle()

    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val appSearchQuery by viewModel.appSearchQuery.collectAsStateWithLifecycle()
    val appFilter by viewModel.appFilter.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()

    val hookConfig by viewModel.hookConfig.collectAsStateWithLifecycle()
    val shellLogs by viewModel.shellLogs.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.feedbackEvents.collect { event ->
            val actionLabel = if (!event.fallbackIntentAction.isNullOrBlank()) "Open Native" else null
            val res = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed && !event.fallbackIntentAction.isNullOrBlank()) {
                viewModel.launchSystemIntent(event.fallbackIntentAction)
            }
        }
    }

    val navItems = remember {
        listOf(
            PrismNavItem(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
            PrismNavItem(R.string.nav_tweaks, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_tweaks"),
            PrismNavItem(R.string.nav_apps, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_apps"),
            PrismNavItem(R.string.nav_hook, Icons.Rounded.Shield, Icons.Outlined.Shield, "nav_hook")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        navItems.forEachIndexed { idx, item ->
                            val selected = selectedTab == idx
                            val label = stringResource(item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(idx) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        navItems.forEachIndexed { idx, item ->
                            val selected = selectedTab == idx
                            val label = stringResource(item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(idx) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = selectedTab,
                    animationSpec = PrismMotion.effectsSpring(),
                    modifier = Modifier.weight(1f),
                    label = "mainTabCrossfade"
                ) { tab ->
                    when (tab) {
                        0 -> SettingsHubScreen(
                            telemetry = telemetry,
                            rootStatus = rootStatus,
                            settingValues = settingValues,
                            searchQuery = searchQuery,
                            searchResults = searchResults,
                            recentSearches = userPrefs.recentSearches,
                            selectedCategoryId = selectedCategoryId,
                            highlightedControlId = highlightedControlId,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onClearSearchHistory = viewModel::clearSearchHistory,
                            onSearchResultClick = viewModel::handleSearchSelection,
                            onOpenCategory = viewModel::openCategory,
                            onToggleOrSelectSetting = viewModel::applySetting,
                            onSliderPreview = viewModel::updateSettingOptimistic,
                            onLaunchIntent = { action -> viewModel.launchSystemIntent(action) },
                            onPrivilegeChipClick = { viewModel.selectTab(3) },
                            onRefreshTelemetry = viewModel::refreshTelemetryOnly
                        )

                        1 -> TweaksSuiteScreen(
                            telemetry = telemetry,
                            activeProfileName = userPrefs.activeKernelProfile,
                            settingValues = settingValues,
                            cpuClusters = cpuClusters,
                            gpuInfo = gpuInfo,
                            thermalZones = thermalZones,
                            props = filteredProps,
                            propFilterQuery = propFilterQuery,
                            onSelectKernelProfile = viewModel::selectKernelProfile,
                            onSetCpuGovernor = viewModel::setCpuGovernor,
                            onSetGpuGovernor = viewModel::setGpuGovernor,
                            onSetSwappiness = viewModel::setSwappiness,
                            onRunFsTrim = viewModel::runFsTrim,
                            onApplyAnimationBoost = viewModel::applyOneUiAnimationBoost,
                            onApplySetting = viewModel::applySetting,
                            onPropFilterChange = viewModel::updatePropFilter,
                            onEditProp = viewModel::editSystemProperty
                        )

                        2 -> AppDebloaterScreen(
                            apps = filteredApps,
                            isLoading = isLoadingApps,
                            searchQuery = appSearchQuery,
                            activeFilter = appFilter,
                            onSearchQueryChange = viewModel::updateAppSearchQuery,
                            onFilterChange = viewModel::updateAppFilter,
                            onRefreshApps = viewModel::refreshApps,
                            onToggleEnabled = viewModel::toggleAppEnabled,
                            onForceStop = viewModel::forceStopApp,
                            onClearCache = viewModel::clearAppCache,
                            onUninstallOrRestore = viewModel::uninstallOrRestoreApp,
                            onOpenAppInfo = { action, pkg -> viewModel.launchSystemIntent(action, pkg) }
                        )

                        else -> RootHookScreen(
                            rootStatus = rootStatus,
                            hookConfig = hookConfig,
                            shellLogs = shellLogs,
                            userPrefs = userPrefs,
                            onReProbeRoot = viewModel::reProbeRoot,
                            onOpenRootManager = viewModel::openRootManager,
                            onOpenLsposedManager = viewModel::openLsposedManager,
                            onLaunchStockSettingsBypass = viewModel::launchStockSettingsBypass,
                            onOpenWriteSettingsGrant = viewModel::openWriteSettingsGrant,
                            onToggleSelinux = viewModel::setSelinuxEnforcing,
                            onToggleRootModule = viewModel::toggleRootModule,
                            onUpdateHookFlag = viewModel::updateHookFlag,
                            onRunShellCommand = viewModel::runCustomShellCommand,
                            onClearShellLogs = viewModel::clearShellLogs,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetDynamicColor = viewModel::setDynamicColor
                        )
                    }
                }
            }
        }
    }
}
