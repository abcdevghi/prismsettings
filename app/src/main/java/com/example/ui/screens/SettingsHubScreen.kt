package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.root.RootEnvironmentStatus
import com.example.core.settings.OneUiSettingsCatalog
import com.example.core.settings.SearchResultItem
import com.example.core.system.CategoryAccentRole
import com.example.core.system.DeviceTelemetry
import com.example.core.system.SettingCategory
import com.example.core.system.SettingControlItem
import com.example.core.system.SettingControlType
import com.example.ui.components.ExpressiveCategoryRow
import com.example.ui.components.ExpressiveGroupedCard
import com.example.ui.components.ExpressiveSearchPill
import com.example.ui.components.ExpressiveSectionHeader
import com.example.ui.components.ExpressiveSegmentedRow
import com.example.ui.components.ExpressiveSliderRow
import com.example.ui.components.ExpressiveSwitchRow
import com.example.ui.components.PrismMotion
import com.example.ui.components.PrivilegeStatusChip

@Composable
fun SettingsHubScreen(
    telemetry: DeviceTelemetry,
    rootStatus: RootEnvironmentStatus,
    settingValues: Map<String, String>,
    searchQuery: String,
    searchResults: List<SearchResultItem>,
    recentSearches: List<String>,
    selectedCategoryId: String?,
    highlightedControlId: String?,
    onSearchQueryChange: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onSearchResultClick: (SearchResultItem) -> Unit,
    onOpenCategory: (String?, String?) -> Unit,
    onToggleOrSelectSetting: (SettingControlItem, String) -> Unit,
    onSliderPreview: (SettingControlItem, String) -> Unit,
    onLaunchIntent: (String?) -> Unit,
    onPrivilegeChipClick: () -> Unit,
    onRefreshTelemetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 720.dp

        if (isWideLayout) {
            val activeCat = OneUiSettingsCatalog.getCategory(selectedCategoryId ?: "connections")
                ?: OneUiSettingsCatalog.categories.first()

            Row(modifier = Modifier.fillMaxSize()) {
                SettingsMasterPane(
                    telemetry = telemetry,
                    rootStatus = rootStatus,
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    recentSearches = recentSearches,
                    selectedCategoryId = activeCat.id,
                    onSearchQueryChange = onSearchQueryChange,
                    onClearSearchHistory = onClearSearchHistory,
                    onSearchResultClick = onSearchResultClick,
                    onOpenCategory = { id -> onOpenCategory(id, null) },
                    onPrivilegeChipClick = onPrivilegeChipClick,
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                )
                CategoryDetailPane(
                    category = activeCat,
                    settingValues = settingValues,
                    highlightedControlId = highlightedControlId,
                    showBackButton = false,
                    onBack = {},
                    onToggleOrSelectSetting = onToggleOrSelectSetting,
                    onSliderPreview = onSliderPreview,
                    onLaunchIntent = onLaunchIntent,
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                )
            }
        } else {
            val activeCat = selectedCategoryId?.let { OneUiSettingsCatalog.getCategory(it) }
            if (activeCat != null) {
                BackHandler { onOpenCategory(null, null) }
            }

            AnimatedContent(
                targetState = activeCat,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally(PrismMotion.spatialSpring()) { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 } + fadeOut())
                    } else {
                        (slideInHorizontally(PrismMotion.spatialSpring()) { -it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 4 } + fadeOut())
                    }
                },
                label = "settingsPaneTransition"
            ) { category ->
                if (category == null) {
                    SettingsMasterPane(
                        telemetry = telemetry,
                        rootStatus = rootStatus,
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        recentSearches = recentSearches,
                        selectedCategoryId = null,
                        onSearchQueryChange = onSearchQueryChange,
                        onClearSearchHistory = onClearSearchHistory,
                        onSearchResultClick = onSearchResultClick,
                        onOpenCategory = { id -> onOpenCategory(id, null) },
                        onPrivilegeChipClick = onPrivilegeChipClick,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CategoryDetailPane(
                        category = category,
                        settingValues = settingValues,
                        highlightedControlId = highlightedControlId,
                        showBackButton = true,
                        onBack = { onOpenCategory(null, null) },
                        onToggleOrSelectSetting = onToggleOrSelectSetting,
                        onSliderPreview = onSliderPreview,
                        onLaunchIntent = onLaunchIntent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsMasterPane(
    telemetry: DeviceTelemetry,
    rootStatus: RootEnvironmentStatus,
    searchQuery: String,
    searchResults: List<SearchResultItem>,
    recentSearches: List<String>,
    selectedCategoryId: String?,
    onSearchQueryChange: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onSearchResultClick: (SearchResultItem) -> Unit,
    onOpenCategory: (String) -> Unit,
    onPrivilegeChipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val groupedCategories = remember {
        OneUiSettingsCatalog.categories.groupBy { it.groupLabel }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        item(key = "pixel_header") {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    PrivilegeStatusChip(
                        rootStatus = rootStatus,
                        onClick = onPrivilegeChipClick
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                ExpressiveSearchPill(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            item(key = "search_header") {
                ExpressiveSectionHeader(
                    title = "Results",
                    trailingBadge = "${searchResults.size}"
                )
            }
            if (searchResults.isEmpty()) {
                item(key = "search_empty") {
                    ExpressiveGroupedCard(index = 0, count = 1) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching settings",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Try \"120Hz\", \"RAM Plus\", \"ReSukiSU\", \"DNS\", or a prop key.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = searchResults,
                    key = { _, item -> item.uniqueKey }
                ) { idx, item ->
                    SearchResultCard(
                        item = item,
                        index = idx,
                        count = searchResults.size,
                        onClick = { onSearchResultClick(item) }
                    )
                }
            }
        } else {
            if (recentSearches.isNotEmpty()) {
                item(key = "recent_searches") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        recentSearches.take(5).forEach { term ->
                            AssistChip(
                                onClick = { onSearchQueryChange(term) },
                                label = { Text(term) },
                                shape = CircleShape
                            )
                        }
                        TextButton(onClick = onClearSearchHistory) {
                            Text("Clear")
                        }
                    }
                }
            }

            groupedCategories.forEach { (groupLabel, cats) ->
                item(key = "group_spacer_$groupLabel") {
                    ExpressiveSectionHeader(title = groupLabel)
                }
                itemsIndexed(
                    items = cats,
                    key = { _, cat -> cat.id }
                ) { idx, cat ->
                    val dynamicSubtitle = when (cat.id) {
                        "battery_care" -> "${telemetry.batteryPercent}% • ${telemetry.chargeStatusLabel}"
                        "display" -> "${telemetry.activeRefreshRateHz.toInt()} Hz • ${cat.subtitle}"
                        "developer_about" -> "One UI ${telemetry.oneUiVersion} • Android ${telemetry.androidVersion}"
                        else -> cat.subtitle
                    }
                    val (iconTint, iconBg) = categoryColors(cat.accentRole)
                    ExpressiveCategoryRow(
                        title = cat.title,
                        subtitle = dynamicSubtitle,
                        icon = cat.icon,
                        iconTint = iconTint,
                        iconContainer = iconBg,
                        index = idx,
                        count = cats.size,
                        testTag = "category_${cat.id}",
                        isSelected = selectedCategoryId == cat.id,
                        onClick = { onOpenCategory(cat.id) }
                    )
                }
            }
            item(key = "bottom_pad") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: SearchResultItem,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    val (title, subtitle, badge) = when (item) {
        is SearchResultItem.CategoryMatch -> Triple(item.category.title, item.category.subtitle, "Category")
        is SearchResultItem.ControlMatch -> Triple(item.control.title, item.categoryTitle, "Setting")
        is SearchResultItem.PowerFeatureMatch -> Triple(item.title, item.subtitle, "Tweaks")
        is SearchResultItem.PropMatch -> Triple(item.prop.key, item.prop.value, "Prop")
        is SearchResultItem.AppMatch -> Triple(item.app.label, item.app.packageName, "App")
    }
    ExpressiveGroupedCard(
        index = index,
        count = count,
        onClick = onClick,
        modifier = Modifier.testTag("search_result_${item.uniqueKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = CircleShape
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun CategoryDetailPane(
    category: SettingCategory,
    settingValues: Map<String, String>,
    highlightedControlId: String?,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleOrSelectSetting: (SettingControlItem, String) -> Unit,
    onSliderPreview: (SettingControlItem, String) -> Unit,
    onLaunchIntent: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingTextControl by remember { mutableStateOf<SettingControlItem?>(null) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        item(key = "detail_header") {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("category_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.back_button_desc)
                                )
                            }
                        }
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = { onLaunchIntent(category.fallbackIntentAction) },
                        modifier = Modifier.testTag("open_native_category_intent")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open native menu",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Native")
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = if (showBackButton) 48.dp else 0.dp)
                )
            }
        }

        itemsIndexed(
            items = category.items,
            key = { _, item -> item.id }
        ) { idx, control ->
            val currentValue = settingValues[control.id] ?: control.defaultValue

            when (control.controlType) {
                SettingControlType.SWITCH -> {
                    val isChecked = currentValue == control.trueValue
                    ExpressiveSwitchRow(
                        title = control.title,
                        subtitle = control.subtitle,
                        checked = isChecked,
                        onCheckedChange = { checked ->
                            onToggleOrSelectSetting(
                                control,
                                if (checked) control.trueValue else control.falseValue
                            )
                        },
                        index = idx,
                        count = category.items.size,
                        testTag = "ctrl_${control.id}",
                        badge = if (control.isOneUiExclusive) "One UI" else null
                    )
                }

                SettingControlType.SEGMENTED -> {
                    ExpressiveSegmentedRow(
                        title = control.title,
                        subtitle = control.subtitle,
                        options = control.segments,
                        selectedValue = currentValue,
                        onSelect = { selected -> onToggleOrSelectSetting(control, selected) },
                        index = idx,
                        count = category.items.size,
                        testTag = "ctrl_${control.id}",
                        badge = if (control.isOneUiExclusive) "One UI" else null
                    )
                }

                SettingControlType.SLIDER -> {
                    val floatVal = currentValue.toFloatOrNull() ?: control.sliderMin
                    ExpressiveSliderRow(
                        title = control.title,
                        subtitle = control.subtitle,
                        value = floatVal,
                        min = control.sliderMin,
                        max = control.sliderMax,
                        unit = control.sliderUnit,
                        onValueChange = { next -> onSliderPreview(control, next.toString()) },
                        onValueChangeFinished = { finalVal ->
                            val out = if (control.sliderMax > 5f) kotlin.math.round(finalVal).toInt().toString() else finalVal.toString()
                            onToggleOrSelectSetting(control, out)
                        },
                        index = idx,
                        count = category.items.size,
                        testTag = "ctrl_${control.id}"
                    )
                }

                SettingControlType.TEXT_INPUT -> {
                    ExpressiveGroupedCard(
                        index = idx,
                        count = category.items.size,
                        isHighlighted = highlightedControlId == control.id,
                        onClick = { editingTextControl = control },
                        modifier = Modifier.testTag("ctrl_${control.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = control.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = currentValue.ifBlank { control.subtitle },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Edit value",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                SettingControlType.INTENT_LINK -> {
                    ExpressiveGroupedCard(
                        index = idx,
                        count = category.items.size,
                        isHighlighted = highlightedControlId == control.id,
                        onClick = { onLaunchIntent(control.fallbackIntentAction) },
                        modifier = Modifier.testTag("ctrl_${control.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = control.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = control.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open native Android setting",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    editingTextControl?.let { ctrl ->
        var draft by remember(ctrl.id) { mutableStateOf(settingValues[ctrl.id] ?: ctrl.defaultValue) }
        AlertDialog(
            onDismissRequest = { editingTextControl = null },
            title = { Text(ctrl.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ctrl.subtitle, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onToggleOrSelectSetting(ctrl, draft.trim())
                        editingTextControl = null
                    }
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTextControl = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun categoryColors(role: CategoryAccentRole): Pair<Color, Color> {
    return when (role) {
        CategoryAccentRole.PRIMARY -> MaterialTheme.colorScheme.onPrimaryContainer to MaterialTheme.colorScheme.primaryContainer
        CategoryAccentRole.SECONDARY -> MaterialTheme.colorScheme.onSecondaryContainer to MaterialTheme.colorScheme.secondaryContainer
        CategoryAccentRole.TERTIARY -> MaterialTheme.colorScheme.onTertiaryContainer to MaterialTheme.colorScheme.tertiaryContainer
        CategoryAccentRole.ERROR_ALERT -> MaterialTheme.colorScheme.onErrorContainer to MaterialTheme.colorScheme.errorContainer
    }
}
