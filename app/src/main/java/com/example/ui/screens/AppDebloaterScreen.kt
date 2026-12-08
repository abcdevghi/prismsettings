package com.example.ui.screens

import android.provider.Settings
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.system.AppEntry
import com.example.ui.AppFilter
import com.example.ui.components.ExpressiveGroupedCard
import com.example.ui.components.ExpressiveSearchPill
import com.example.ui.components.ExpressiveSectionHeader
import com.example.ui.theme.PrismAmber
import com.example.ui.theme.PrismEmerald

@Composable
fun AppDebloaterScreen(
    apps: List<AppEntry>,
    isLoading: Boolean,
    searchQuery: String,
    activeFilter: AppFilter,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (AppFilter) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleEnabled: (AppEntry) -> Unit,
    onForceStop: (AppEntry) -> Unit,
    onClearCache: (AppEntry) -> Unit,
    onUninstallOrRestore: (AppEntry) -> Unit,
    onOpenAppInfo: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item(key = "apps_header") {
            Column(modifier = Modifier.padding(bottom = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Apps & Debloater",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Freeze, stop, wipe cache, or remove One UI bloatware",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRefreshApps,
                        modifier = Modifier.testTag("refresh_apps_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh installed packages")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ExpressiveSearchPill(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Search app name or package ID…",
                    testTag = "apps_search_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = filter == activeFilter,
                            onClick = { onFilterChange(filter) },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("filter_${filter.name}")
                        )
                    }
                }
            }
        }

        item(key = "apps_count_header") {
            ExpressiveSectionHeader(
                title = activeFilter.label,
                trailingBadge = "${apps.size} packages"
            )
        }

        if (isLoading) {
            item(key = "apps_loading") {
                ExpressiveGroupedCard(index = 0, count = 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Scanning installed packages…", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        } else if (apps.isEmpty()) {
            item(key = "apps_empty") {
                ExpressiveGroupedCard(index = 0, count = 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No matching packages in this filter", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Switch to All or User apps to inspect every installed package.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(apps, key = { _, app -> app.packageName }) { idx, app ->
                AppPackageCard(
                    app = app,
                    index = idx,
                    count = apps.size,
                    onToggleEnabled = { onToggleEnabled(app) },
                    onForceStop = { onForceStop(app) },
                    onClearCache = { onClearCache(app) },
                    onUninstallOrRestore = { onUninstallOrRestore(app) },
                    onOpenAppInfo = {
                        onOpenAppInfo(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app.packageName)
                    }
                )
            }
        }
    }
}

@Composable
private fun AppPackageCard(
    app: AppEntry,
    index: Int,
    count: Int,
    onToggleEnabled: () -> Unit,
    onForceStop: () -> Unit,
    onClearCache: () -> Unit,
    onUninstallOrRestore: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    ExpressiveGroupedCard(
        index = index,
        count = count,
        modifier = Modifier.testTag("app_card_${app.packageName}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.packageName} • v${app.versionName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                val (badgeColor, badgeText) = when {
                    !app.isEnabled -> PrismAmber.copy(alpha = 0.2f) to "Frozen"
                    app.isSamsungBloat -> MaterialTheme.colorScheme.errorContainer to "Bloat"
                    app.isSystemApp -> MaterialTheme.colorScheme.secondaryContainer to "System"
                    else -> PrismEmerald.copy(alpha = 0.16f) to "User"
                }
                Surface(color = badgeColor, shape = CircleShape) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(onClick = onToggleEnabled) {
                    Icon(
                        imageVector = if (app.isEnabled) Icons.Rounded.AcUnit else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (app.isEnabled) "Freeze" else "Enable")
                }
                OutlinedButton(onClick = onForceStop) {
                    Icon(Icons.Rounded.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stop")
                }
                OutlinedButton(onClick = onClearCache) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cache")
                }
                OutlinedButton(onClick = onUninstallOrRestore) {
                    Icon(
                        imageVector = if (app.isEnabled) Icons.Rounded.DeleteOutline else Icons.Rounded.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (app.isEnabled) "Debloat" else "Restore")
                }
                IconButton(onClick = onOpenAppInfo) {
                    Icon(Icons.Rounded.Info, contentDescription = "Native App Info")
                }
            }
        }
    }
}
