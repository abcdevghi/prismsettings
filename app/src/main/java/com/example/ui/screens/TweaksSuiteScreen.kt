package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.settings.OneUiSettingsCatalog
import com.example.core.system.CpuClusterInfo
import com.example.core.system.DeviceTelemetry
import com.example.core.system.GpuInfo
import com.example.core.system.KernelProfile
import com.example.core.system.SegmentOption
import com.example.core.system.SettingControlItem
import com.example.core.system.SystemPropertyItem
import com.example.core.system.ThermalZoneInfo
import com.example.ui.components.ExpressiveButtonGroup
import com.example.ui.components.ExpressiveGroupedCard
import com.example.ui.components.ExpressiveSearchPill
import com.example.ui.components.ExpressiveSectionHeader
import com.example.ui.components.ExpressiveSegmentedRow
import com.example.ui.components.ExpressiveSwitchRow
import kotlin.math.roundToInt

@Composable
fun TweaksSuiteScreen(
    telemetry: DeviceTelemetry,
    activeProfileName: String,
    settingValues: Map<String, String>,
    cpuClusters: List<CpuClusterInfo>,
    gpuInfo: GpuInfo?,
    thermalZones: List<ThermalZoneInfo>,
    props: List<SystemPropertyItem>,
    propFilterQuery: String,
    onSelectKernelProfile: (KernelProfile) -> Unit,
    onSetCpuGovernor: (String, String) -> Unit,
    onSetGpuGovernor: (String, String) -> Unit,
    onSetSwappiness: (Int) -> Unit,
    onRunFsTrim: () -> Unit,
    onApplyAnimationBoost: () -> Unit,
    onApplySetting: (SettingControlItem, String) -> Unit,
    onPropFilterChange: (String) -> Unit,
    onEditProp: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var swappinessSlider by remember(telemetry.swappiness) {
        mutableFloatStateOf(telemetry.swappiness.toFloat())
    }
    var editingProp by remember { mutableStateOf<SystemPropertyItem?>(null) }

    val refreshControl = remember { OneUiSettingsCatalog.allControls.first { it.id == "disp_refresh_mode" } }
    val ramPlusControl = remember { OneUiSettingsCatalog.allControls.first { it.id == "bat_ram_plus" } }
    val batProtectControl = remember { OneUiSettingsCatalog.allControls.first { it.id == "bat_protection" } }
    val shutterControl = remember { OneUiSettingsCatalog.allControls.first { it.id == "gen_shutter_sound" } }
    val netSpeedControl = remember { OneUiSettingsCatalog.allControls.first { it.id == "disp_net_speed" } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item(key = "tweaks_header") {
            Column(modifier = Modifier.padding(bottom = 10.dp)) {
                Text(
                    text = "Tweaks & Kernel",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Samsung CSC, Motion Smoothness, RAM Plus, CPU/GPU & resetprop",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "kernel_profile_header") {
            ExpressiveSectionHeader(title = "Performance Profile", trailingBadge = "Instant Apply")
        }

        item(key = "kernel_profiles") {
            ExpressiveGroupedCard(index = 0, count = 1) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val options = KernelProfile.entries.map { SegmentOption(it.label, it.name) }
                    ExpressiveButtonGroup(
                        options = options,
                        selectedValue = activeProfileName,
                        onSelect = { name ->
                            KernelProfile.entries.firstOrNull { it.name == name }?.let(onSelectKernelProfile)
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val activeObj = KernelProfile.entries.firstOrNull { it.name == activeProfileName }
                        ?: KernelProfile.STOCK_BALANCED
                    Text(
                        text = activeObj.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "oneui_csc_header") {
            Spacer(modifier = Modifier.height(6.dp))
            ExpressiveSectionHeader(title = "One UI 8.0 & CSC Tweaks", trailingBadge = "CSC ${telemetry.activeCsc}")
        }

        item(key = "csc_refresh") {
            ExpressiveSegmentedRow(
                title = refreshControl.title,
                subtitle = refreshControl.subtitle,
                options = refreshControl.segments,
                selectedValue = settingValues[refreshControl.id] ?: refreshControl.defaultValue,
                onSelect = { onApplySetting(refreshControl, it) },
                index = 0,
                count = 6,
                testTag = "tweak_refresh_mode"
            )
        }

        item(key = "csc_ram_plus") {
            ExpressiveSegmentedRow(
                title = ramPlusControl.title,
                subtitle = ramPlusControl.subtitle,
                options = ramPlusControl.segments,
                selectedValue = settingValues[ramPlusControl.id] ?: ramPlusControl.defaultValue,
                onSelect = { onApplySetting(ramPlusControl, it) },
                index = 1,
                count = 6,
                testTag = "tweak_ram_plus"
            )
        }

        item(key = "csc_bat_protect") {
            ExpressiveSegmentedRow(
                title = batProtectControl.title,
                subtitle = batProtectControl.subtitle,
                options = batProtectControl.segments,
                selectedValue = settingValues[batProtectControl.id] ?: batProtectControl.defaultValue,
                onSelect = { onApplySetting(batProtectControl, it) },
                index = 2,
                count = 6,
                testTag = "tweak_bat_protect"
            )
        }

        item(key = "csc_shutter") {
            val checked = (settingValues[shutterControl.id] ?: shutterControl.defaultValue) == shutterControl.trueValue
            ExpressiveSwitchRow(
                title = shutterControl.title,
                subtitle = shutterControl.subtitle,
                checked = checked,
                onCheckedChange = { onApplySetting(shutterControl, if (it) shutterControl.trueValue else shutterControl.falseValue) },
                index = 3,
                count = 6,
                testTag = "tweak_shutter_sound"
            )
        }

        item(key = "csc_net_speed") {
            val checked = (settingValues[netSpeedControl.id] ?: netSpeedControl.defaultValue) == netSpeedControl.trueValue
            ExpressiveSwitchRow(
                title = netSpeedControl.title,
                subtitle = netSpeedControl.subtitle,
                checked = checked,
                onCheckedChange = { onApplySetting(netSpeedControl, if (it) netSpeedControl.trueValue else netSpeedControl.falseValue) },
                index = 4,
                count = 6,
                testTag = "tweak_net_speed"
            )
        }

        item(key = "csc_anim_boost") {
            ExpressiveGroupedCard(index = 5, count = 6) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "One-Tap 0.5x Snappy UI Boost",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Set Window, Transition & Animator scales to 0.5x",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onApplyAnimationBoost,
                        modifier = Modifier.testTag("anim_boost_button")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("0.5x")
                    }
                }
            }
        }

        item(key = "cpu_gpu_header") {
            Spacer(modifier = Modifier.height(6.dp))
            ExpressiveSectionHeader(
                title = "CPU & GPU Governors",
                trailingBadge = "${cpuClusters.size} clusters"
            )
        }

        if (cpuClusters.isEmpty()) {
            item(key = "cpu_empty") {
                ExpressiveGroupedCard(index = 0, count = 1) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "CPU cpufreq nodes hidden in unprivileged sandbox",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "On a rooted One UI 8.0 device, policy0/policy4/policy7 governors and min/max frequencies appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(cpuClusters, key = { _, c -> c.policyName }) { idx, cluster ->
                val count = cpuClusters.size + (if (gpuInfo != null) 1 else 0)
                ExpressiveGroupedCard(index = idx, count = count) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = cluster.policyName.uppercase(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "${cluster.currentFreqKhz / 1000} MHz (${cluster.minFreqKhz / 1000}–${cluster.maxFreqKhz / 1000})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cluster.availableGovernors.forEach { gov ->
                                FilterChip(
                                    selected = gov == cluster.currentGovernor,
                                    onClick = { onSetCpuGovernor(cluster.policyName, gov) },
                                    label = { Text(gov, style = MaterialTheme.typography.labelMedium) }
                                )
                            }
                        }
                    }
                }
            }
        }

        gpuInfo?.let { gpu ->
            item(key = "gpu_card") {
                ExpressiveGroupedCard(index = cpuClusters.size, count = cpuClusters.size + 1) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${gpu.driverType} GPU",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${gpu.currentFreqMhz} MHz (Max ${gpu.maxFreqMhz})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            gpu.availableGovernors.forEach { gov ->
                                FilterChip(
                                    selected = gov == gpu.currentGovernor,
                                    onClick = { onSetGpuGovernor(gpu.sysfsBasePath, gov) },
                                    label = { Text(gov, style = MaterialTheme.typography.labelMedium) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "thermal_zram_header") {
            Spacer(modifier = Modifier.height(6.dp))
            ExpressiveSectionHeader(title = "Thermal, ZRAM & Storage Trim")
        }

        item(key = "swappiness_card") {
            ExpressiveGroupedCard(index = 0, count = 2) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("vm.swappiness", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${swappinessSlider.roundToInt()} • ZRAM ${telemetry.zramTotalMb} MB",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = swappinessSlider,
                        onValueChange = { swappinessSlider = it },
                        onValueChangeFinished = { onSetSwappiness(swappinessSlider.roundToInt()) },
                        valueRange = 0f..100f
                    )
                    if (thermalZones.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            thermalZones.take(8).forEach { zone ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Thermostat,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${zone.type}: ${"%.1f".format(zone.tempCelsius)}°C",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "fstrim_card") {
            ExpressiveGroupedCard(index = 1, count = 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Run UFS /ext4 fstrim", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Reclaim flash blocks on /data for sustained I/O speed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = onRunFsTrim,
                        modifier = Modifier.testTag("fstrim_button")
                    ) {
                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Trim")
                    }
                }
            }
        }

        item(key = "props_header") {
            Spacer(modifier = Modifier.height(6.dp))
            ExpressiveSectionHeader(
                title = "System Properties (resetprop)",
                trailingBadge = "${props.size} shown"
            )
            ExpressiveSearchPill(
                query = propFilterQuery,
                onQueryChange = onPropFilterChange,
                placeholder = "Filter getprop keys (e.g. ro.csc, persist.sys)…",
                testTag = "prop_search_input",
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        itemsIndexed(props, key = { _, p -> p.key }) { idx, prop ->
            ExpressiveGroupedCard(
                index = idx,
                count = props.size,
                onClick = { editingProp = prop },
                modifier = Modifier.testTag("prop_${prop.key}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prop.key,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = prop.value.ifBlank { "(empty)" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit property",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    editingProp?.let { prop ->
        var draftVal by remember(prop.key) { mutableStateOf(prop.value) }
        AlertDialog(
            onDismissRequest = { editingProp = null },
            title = { Text("Edit Property", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = prop.key,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = draftVal,
                        onValueChange = { draftVal = it },
                        label = { Text("Value") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (prop.isReadOnly) {
                        Text(
                            text = "Read-only ro.* prop — uses Magisk/ReSukiSU resetprop when rooted.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditProp(prop.key, draftVal)
                        editingProp = null
                    }
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingProp = null }) { Text("Cancel") }
            }
        )
    }
}
