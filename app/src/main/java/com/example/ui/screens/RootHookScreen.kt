package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.root.RootEnvironmentStatus
import com.example.core.root.ShellLogEntry
import com.example.core.system.PrismUserPreferences
import com.example.core.system.SegmentOption
import com.example.ui.HookConfigState
import com.example.ui.components.ExpressiveButtonGroup
import com.example.ui.components.ExpressiveGroupedCard
import com.example.ui.components.ExpressiveSectionHeader
import com.example.ui.components.ExpressiveSwitchRow
import com.example.ui.theme.PrismAmber
import com.example.ui.theme.PrismEmerald
import com.example.xposed.HookStatusBridge

@Composable
fun RootHookScreen(
    rootStatus: RootEnvironmentStatus,
    hookConfig: HookConfigState,
    shellLogs: List<ShellLogEntry>,
    userPrefs: PrismUserPreferences,
    onReProbeRoot: () -> Unit,
    onOpenRootManager: () -> Unit,
    onOpenLsposedManager: () -> Unit,
    onLaunchStockSettingsBypass: () -> Unit,
    onOpenWriteSettingsGrant: () -> Unit,
    onToggleSelinux: (Boolean) -> Unit,
    onToggleRootModule: (String, Boolean) -> Unit,
    onUpdateHookFlag: (String, Boolean) -> Unit,
    onRunShellCommand: (String) -> Unit,
    onClearShellLogs: () -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var shellInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item(key = "hook_header") {
            Column(modifier = Modifier.padding(bottom = 10.dp)) {
                Text(
                    text = "Root & LSPosed",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ReSukiSU / KernelSU / Magisk integration & System Settings hijack",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "root_hero") {
            val heroGradient = Brush.linearGradient(
                colors = if (rootStatus.isRooted) {
                    listOf(
                        PrismEmerald.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    )
                } else {
                    listOf(
                        PrismAmber.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            )
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(heroGradient)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (rootStatus.isRooted) PrismEmerald else PrismAmber,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = rootStatus.solution.displayName,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "${rootStatus.suVersion} • SELinux ${rootStatus.selinuxMode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onReProbeRoot,
                            modifier = Modifier.testTag("reprobe_root_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Re-probe root")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow("Kernel", rootStatus.kernelVersion)
                    rootStatus.ksudVersion?.let { InfoRow("ksud", it) }
                    InfoRow("SUSFS", rootStatus.susfsStatus)
                    InfoRow("Zygisk", rootStatus.zygiskStatus)
                    InfoRow(
                        "LSPosed Hook",
                        if (rootStatus.lsposedActive) "Active (Xposed API ${rootStatus.xposedApiVersion})"
                        else "Inactive (Enable in LSPosed Manager)"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenRootManager,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_root_manager_button")
                        ) {
                            Text(
                                text = "Open ${if (rootStatus.managerPackage != null) rootStatus.solution.displayName else "ReSukiSU"}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenLsposedManager,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_lsposed_button")
                        ) {
                            Text("LSPosed", maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onLaunchStockSettingsBypass,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("launch_stock_bypass_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.open_stock_settings), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (!rootStatus.isRooted) {
                            OutlinedButton(
                                onClick = onOpenWriteSettingsGrant,
                                modifier = Modifier.testTag("grant_write_settings_button")
                            ) {
                                Text("Write Perms")
                            }
                        }
                    }
                }
            }
        }

        item(key = "lsposed_header") {
            ExpressiveSectionHeader(
                title = "LSPosed System Replacement Hooks",
                trailingBadge = if (rootStatus.lsposedActive) "Hooked" else "Scope Ready"
            )
        }

        item(key = "hook_action_settings") {
            ExpressiveSwitchRow(
                title = "Intercept ACTION_SETTINGS",
                subtitle = "Route global Settings intents to Prism Settings",
                checked = hookConfig.interceptActionSettings,
                onCheckedChange = { onUpdateHookFlag(HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS, it) },
                index = 0,
                count = 4,
                testTag = "hook_intercept_action_settings"
            )
        }

        item(key = "hook_qs_gear") {
            ExpressiveSwitchRow(
                title = "Hijack Quick Settings gear",
                subtitle = "Open Prism Settings from the One UI QS gear",
                checked = hookConfig.hijackSystemUiGear,
                onCheckedChange = { onUpdateHookFlag(HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR, it) },
                index = 1,
                count = 4,
                testTag = "hook_qs_gear"
            )
        }

        item(key = "hook_sec_settings") {
            ExpressiveSwitchRow(
                title = "Replace stock One UI Settings",
                subtitle = "Redirect com.android.settings (bypassable)",
                checked = hookConfig.redirectSecSettings,
                onCheckedChange = { onUpdateHookFlag(HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS, it) },
                index = 2,
                count = 4,
                testTag = "hook_sec_settings"
            )
        }

        item(key = "hook_sub_settings") {
            ExpressiveSwitchRow(
                title = "Forward deep-link sub-settings",
                subtitle = "Route Wi-Fi, Display & App links into Prism",
                checked = hookConfig.forwardSubSettings,
                onCheckedChange = { onUpdateHookFlag(HookStatusBridge.KEY_FORWARD_SUB_SETTINGS, it) },
                index = 3,
                count = 4,
                testTag = "hook_sub_settings"
            )
        }

        item(key = "selinux_header") {
            Spacer(modifier = Modifier.height(6.dp))
            ExpressiveSectionHeader(title = "Security & Appearance")
        }

        item(key = "selinux_toggle") {
            val isEnforcing = rootStatus.selinuxMode.equals("Enforcing", ignoreCase = true)
            ExpressiveSwitchRow(
                title = "SELinux Enforcing Mode",
                subtitle = "Toggle setenforce 1 (Enforcing) / 0 (Permissive) if kernel permits",
                checked = isEnforcing,
                onCheckedChange = onToggleSelinux,
                index = 0,
                count = 3,
                testTag = "selinux_switch",
                badge = rootStatus.selinuxMode
            )
        }

        item(key = "theme_mode_card") {
            ExpressiveGroupedCard(index = 1, count = 3) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Prism Theme Mode", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    ExpressiveButtonGroup(
                        options = listOf(
                            SegmentOption("System", "SYSTEM"),
                            SegmentOption("Dark", "DARK"),
                            SegmentOption("Light", "LIGHT")
                        ),
                        selectedValue = userPrefs.themeMode,
                        onSelect = onSetThemeMode
                    )
                }
            }
        }

        item(key = "dynamic_color_card") {
            ExpressiveSwitchRow(
                title = "Material You Dynamic Color",
                subtitle = "Adapt Prism Cobalt palette to wallpaper Monet colors",
                checked = userPrefs.dynamicColor,
                onCheckedChange = onSetDynamicColor,
                index = 2,
                count = 3,
                testTag = "dynamic_color_switch"
            )
        }

        if (rootStatus.modules.isNotEmpty()) {
            item(key = "modules_header") {
                Spacer(modifier = Modifier.height(6.dp))
                ExpressiveSectionHeader(
                    title = "${rootStatus.solution.displayName} Modules",
                    trailingBadge = "${rootStatus.modules.size} installed"
                )
            }
            itemsIndexed(rootStatus.modules, key = { _, m -> m.id }) { idx, mod ->
                ExpressiveGroupedCard(index = idx, count = rootStatus.modules.size) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${mod.name} (${mod.version})",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = mod.description.ifBlank { "by ${mod.author}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = mod.isEnabled,
                            onCheckedChange = { onToggleRootModule(mod.id, it) }
                        )
                    }
                }
            }
        }

        item(key = "console_header") {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveSectionHeader(
                    title = "Root Shell Console",
                    trailingBadge = "${shellLogs.size} cmds",
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClearShellLogs) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear shell log")
                }
            }
        }

        item(key = "console_input") {
            ExpressiveGroupedCard(index = 0, count = shellLogs.size.coerceAtLeast(1) + 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = shellInput,
                        onValueChange = { shellInput = it },
                        placeholder = { Text("Run su command (e.g. uname -a, getenforce)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shell_command_input")
                    )
                    Button(
                        onClick = {
                            onRunShellCommand(shellInput)
                            shellInput = ""
                        },
                        modifier = Modifier.testTag("run_shell_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Run command")
                    }
                }
            }
        }

        itemsIndexed(shellLogs.take(20), key = { _, log -> log.id }) { idx, log ->
            ExpressiveGroupedCard(index = idx + 1, count = shellLogs.take(20).size + 1) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${if (log.usedRoot) "#" else "$"} ${log.command}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "exit ${log.exitCode} • ${log.durationMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (log.exitCode == 0) PrismEmerald else MaterialTheme.colorScheme.error
                        )
                    }
                    if (log.outputPreview.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = log.outputPreview,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
