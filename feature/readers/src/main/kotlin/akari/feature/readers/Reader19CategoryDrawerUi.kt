package akari.feature.readers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TabletAndroid
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import akari.core.media.MangaReaderSettings
import akari.core.media.catalog.CategoryDrawerSummary
import akari.core.media.catalog.DeviceHardwareCapabilities
import akari.core.media.catalog.GlobalSettingSearchHit
import akari.core.media.catalog.MangaReader19CategoryCatalog
import akari.core.media.catalog.ReaderDedicatedEditorType
import akari.core.media.catalog.ReaderDrawerCategory
import akari.core.media.catalog.ReaderSettingControlType
import akari.core.media.catalog.ReaderSettingEntry
import akari.core.media.catalog.ReaderSettingStateAdapter
import kotlin.math.roundToInt

/**
 * Main 19-Category Navigation List (screen 1 inside the Reader Settings Drawer).
 * Never dumps all 800 settings into a single continuous list.
 */
@Composable
internal fun Reader19CategoryHomeView(
    summaries: List<CategoryDrawerSummary>,
    activeProfileName: String,
    globalQuery: String,
    onGlobalQueryChange: (String) -> Unit,
    onSelectCategory: (ReaderDrawerCategory) -> Unit,
    onSelectSearchHit: (ReaderSettingEntry) -> Unit,
    onApplyProfile: (String) -> Unit,
    selectedCategoryHighlight: ReaderDrawerCategory? = null,
    modifier: Modifier = Modifier,
) {
    val searchHits: List<GlobalSettingSearchHit> = remember(globalQuery) {
        if (globalQuery.isBlank()) emptyList() else MangaReader19CategoryCatalog.searchAll(globalQuery)
    }

    Column(modifier = modifier.fillMaxSize().background(ReaderMonochromePalette.PaperWhite)) {
        // Global 800-Setting Search Input
        MonoSearchField(
            query = globalQuery,
            placeholder = "Search all 800 settings (#001-800, SET-ID, EN / বাংলা)...",
            onQueryChange = onGlobalQueryChange,
            testTag = "global_800_search_input",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )

        if (globalQuery.isNotBlank()) {
            // Instant Search Results Across All 800 Settings
            Text(
                text = "${searchHits.size} match(es) across 19 categories",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = ReaderMonochromePalette.InkMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("global_search_results_list"),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (searchHits.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ReaderMonochromePalette.HairlineBorder, ReaderMonochromePalette.CornerSharp)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No matching setting found in #001-800.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ReaderMonochromePalette.InkMuted,
                            )
                        }
                    }
                } else {
                    items(searchHits, key = { it.entry.number }) { hit ->
                        GlobalSearchHitCard(
                            entry = hit.entry,
                            onClick = { onSelectSearchHit(hit.entry) },
                        )
                    }
                }
            }
        } else {
            // Quick Profiles Strip
            val profiles = listOf("Default", "Night OLED", "Webtoon Flow", "E-Ink Crisp", "Tablet Spread")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                profiles.forEach { profile ->
                    val selected = activeProfileName == profile
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = 1.dp,
                                color = if (selected) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
                                shape = ReaderMonochromePalette.CornerSharp,
                            )
                            .background(if (selected) ReaderMonochromePalette.InkBlack else ReaderMonochromePalette.CardSurface)
                            .clickable { onApplyProfile(profile) }
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                            .testTag("quick_profile_${profile.replace(' ', '_')}"),
                    ) {
                        Text(
                            text = profile,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
                            maxLines = 1,
                        )
                    }
                }
            }

            HorizontalDivider(color = ReaderMonochromePalette.HairlineBorder, thickness = 1.dp, modifier = Modifier.padding(top = 4.dp))

            // Strict 19 Category Drawers Directory
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("category_19_list"),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                items(summaries, key = { it.category.name }) { summary ->
                    CategoryDirectoryRow(
                        summary = summary,
                        selected = summary.category == selectedCategoryHighlight,
                        onClick = { onSelectCategory(summary.category) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryDirectoryRow(
    summary: CategoryDrawerSummary,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cat = summary.category
    Surface(
        color = if (selected) ReaderMonochromePalette.ElevatedSurface else ReaderMonochromePalette.CardSurface,
        contentColor = ReaderMonochromePalette.InkBlack,
        shape = ReaderMonochromePalette.CornerSharp,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("open_category_drawer_${cat.categoryNumber}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
                    .background(ReaderMonochromePalette.PaperWhite),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconForDrawerCategory(cat),
                    contentDescription = cat.exactTitle,
                    tint = ReaderMonochromePalette.InkBlack,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = cat.categoryNumber.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ReaderMonochromePalette.PaperWhite,
                        modifier = Modifier
                            .background(ReaderMonochromePalette.InkBlack, ReaderMonochromePalette.CornerPill)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                    Text(
                        text = cat.exactTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ReaderMonochromePalette.InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = cat.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = ReaderMonochromePalette.InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${summary.totalCount} Settings",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ReaderMonochromePalette.InkBlack,
                    )
                    Text("·", color = ReaderMonochromePalette.InkMuted)
                    Text(
                        text = "${summary.implementedCount} Wired",
                        style = MaterialTheme.typography.labelSmall,
                        color = ReaderMonochromePalette.InkSecondary,
                    )
                    Text("·", color = ReaderMonochromePalette.InkMuted)
                    Text(
                        text = if (summary.hardwareAvailable) "Available" else summary.hardwareNotice,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (summary.hardwareAvailable) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (summary.hardwareAvailable) ReaderMonochromePalette.InkSecondary else ReaderMonochromePalette.InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Open ${cat.exactTitle}",
                tint = ReaderMonochromePalette.InkBlack,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun GlobalSearchHitCard(
    entry: ReaderSettingEntry,
    onClick: () -> Unit,
) {
    Surface(
        color = ReaderMonochromePalette.CardSurface,
        shape = ReaderMonochromePalette.CornerSharp,
        border = BorderStroke(1.dp, ReaderMonochromePalette.HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("search_hit_${entry.specId}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = entry.specId,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ReaderMonochromePalette.PaperWhite,
                        modifier = Modifier
                            .background(ReaderMonochromePalette.InkBlack, ReaderMonochromePalette.CornerPill)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                    Text(
                        text = entry.exactName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ReaderMonochromePalette.InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${entry.drawerCategory.exactTitle} -> ${entry.subcategory}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ReaderMonochromePalette.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Jump to ${entry.exactName}",
                tint = ReaderMonochromePalette.InkBlack,
            )
        }
    }
}

/**
 * Independent Category Drawer displaying Header, Category Search, Visual Editor launcher,
 * Collapsible Subcategories, Compact Individual Setting Rows, and Category Reset confirmation.
 */
@Composable
internal fun CategoryDrawerDetailView(
    category: ReaderDrawerCategory,
    settings: MangaReaderSettings,
    capabilities: DeviceHardwareCapabilities,
    cacheSizeKb: Int,
    cacheBudgetKb: Int,
    highlightedSettingNumber: Int?,
    showBackButton: Boolean,
    onBackToCategories: () -> Unit,
    onMutate: SettingsMutator,
    onResetCategory: (ReaderDrawerCategory) -> Unit,
    onOpenEditor: (ReaderDedicatedEditorType) -> Unit,
    onSpecialAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var catQuery by remember(category) { mutableStateOf("") }
    var confirmResetCat by remember { mutableStateOf(false) }

    val allCatEntries = remember(category) { MangaReader19CategoryCatalog.entriesForCategory(category) }
    val filteredEntries = remember(category, catQuery) {
        MangaReader19CategoryCatalog.filterCategory(category, catQuery)
    }
    val subcategories = remember(filteredEntries) {
        filteredEntries.map { it.subcategory }.distinct()
    }
    val implementedCount = remember(allCatEntries) { allCatEntries.count { it.implementationStatus.countsAsImplemented } }
    val (hwAvailable, hwNotice) = remember(category, capabilities) {
        capabilities.availabilityFor(category.defaultHardwareRequirement)
    }

    // Subcategory expansion state: default first 2 subcategories expanded, OR target subcategory when jumped from search
    val expandedSubs = remember(category) {
        mutableStateMapOf<String, Boolean>().apply {
            val subs = allCatEntries.map { it.subcategory }.distinct()
            subs.forEachIndexed { idx, s -> put(s, idx < 2) }
        }
    }
    LaunchedEffect(highlightedSettingNumber, category) {
        if (highlightedSettingNumber != null) {
            val targetEntry = allCatEntries.firstOrNull { it.number == highlightedSettingNumber }
            if (targetEntry != null) {
                expandedSubs[targetEntry.subcategory] = true
            }
        }
    }

    // Build flat LazyColumn list model (Subcategory headers + expanded rows) for instant scroll-to-highlighted
    val flatItems = remember(filteredEntries, subcategories, expandedSubs.toMap(), catQuery) {
        buildList<CategoryListItem> {
            subcategories.forEach { sub ->
                val subEntries = filteredEntries.filter { it.subcategory == sub }
                val isExpanded = catQuery.isNotBlank() || (expandedSubs[sub] == true)
                add(CategoryListItem.SubHeader(sub, subEntries.size, isExpanded))
                if (isExpanded) {
                    subEntries.forEach { e -> add(CategoryListItem.SettingRow(e)) }
                }
            }
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(highlightedSettingNumber, flatItems.size) {
        if (highlightedSettingNumber != null) {
            val idx = flatItems.indexOfFirst { it is CategoryListItem.SettingRow && it.entry.number == highlightedSettingNumber }
            if (idx >= 0) {
                listState.animateScrollToItem(idx)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().background(ReaderMonochromePalette.PaperWhite)) {
        // Category Drawer Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ReaderMonochromePalette.CardSurface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (showBackButton) {
                    IconButton(onClick = onBackToCategories, modifier = Modifier.testTag("category_drawer_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to 19 Categories",
                            tint = ReaderMonochromePalette.InkBlack,
                        )
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    imageVector = iconForDrawerCategory(category),
                    contentDescription = null,
                    tint = ReaderMonochromePalette.InkBlack,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = category.exactTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ReaderMonochromePalette.InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${allCatEntries.size} Settings · $implementedCount Wired · $hwNotice",
                        style = MaterialTheme.typography.labelSmall,
                        color = ReaderMonochromePalette.InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            OutlinedButton(
                onClick = { confirmResetCat = true },
                shape = ReaderMonochromePalette.CornerSharp,
                border = BorderStroke(1.dp, ReaderMonochromePalette.StrongBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ReaderMonochromePalette.InkBlack),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("reset_category_btn"),
            ) {
                Text("Reset Cat", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = category.description,
            style = MaterialTheme.typography.labelSmall,
            color = ReaderMonochromePalette.InkMuted,
            modifier = Modifier
                .fillMaxWidth()
                .background(ReaderMonochromePalette.CardSurface)
                .padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
        )
        HorizontalDivider(color = ReaderMonochromePalette.StrongBorder, thickness = 1.dp)

        // Category-Scoped Search + Optional Visual Editor Launch
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MonoSearchField(
                query = catQuery,
                placeholder = "Filter ${category.shortTitle}...",
                onQueryChange = { catQuery = it },
                testTag = "category_search_input",
                modifier = Modifier.weight(1f),
            )
            category.primaryEditorType?.let { editor ->
                OutlinedButton(
                    onClick = { onOpenEditor(editor) },
                    shape = ReaderMonochromePalette.CornerSharp,
                    border = BorderStroke(1.dp, ReaderMonochromePalette.StrongBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ReaderMonochromePalette.InkBlack,
                        contentColor = ReaderMonochromePalette.PaperWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("open_primary_editor_${editor.name}"),
                ) {
                    Text("Visual Editor", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!hwAvailable) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
                    .background(ReaderMonochromePalette.ElevatedSurface)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("category_hardware_notice"),
            ) {
                Text(
                    text = hwNotice,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ReaderMonochromePalette.InkBlack,
                )
            }
        }

        // Subcategories + Setting Rows
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("category_settings_list"),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            items(
                items = flatItems,
                key = { item ->
                    when (item) {
                        is CategoryListItem.SubHeader -> "sub_${item.title}"
                        is CategoryListItem.SettingRow -> "set_${item.entry.number}"
                    }
                },
            ) { item ->
                when (item) {
                    is CategoryListItem.SubHeader -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
                                .background(ReaderMonochromePalette.ElevatedSurface)
                                .clickable {
                                    expandedSubs[item.title] = !(expandedSubs[item.title] == true)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("subcategory_header_${item.title.replace(' ', '_')}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${item.title} (${item.count})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ReaderMonochromePalette.InkBlack,
                            )
                            Icon(
                                imageVector = if (item.expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (item.expanded) "Collapse ${item.title}" else "Expand ${item.title}",
                                tint = ReaderMonochromePalette.InkBlack,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    is CategoryListItem.SettingRow -> {
                        val e = item.entry
                        val currentVal = ReaderSettingStateAdapter.readValueString(e, settings)
                        val modified = ReaderSettingStateAdapter.isModifiedFromDefault(e, settings)
                        val (rowHwAvail, rowHwNotice) = capabilities.availabilityFor(e.hardwareRequirement)
                        CompactSettingCardRow(
                            entry = e,
                            currentValue = currentVal,
                            isModified = modified,
                            isHighlighted = e.number == highlightedSettingNumber,
                            hwAvailable = rowHwAvail,
                            hwNotice = rowHwNotice,
                            cacheSizeKb = cacheSizeKb,
                            cacheBudgetKb = cacheBudgetKb,
                            onChangeValue = { newVal ->
                                val (uGlobal, uOverride) = ReaderSettingStateAdapter.applyValue(e, newVal)
                                onMutate(uGlobal, uOverride)
                            },
                            onResetSingle = {
                                val (rGlobal, rOverride) = ReaderSettingStateAdapter.resetEntry(e)
                                onMutate(rGlobal, rOverride)
                            },
                            onOpenEditor = onOpenEditor,
                            onSpecialAction = onSpecialAction,
                        )
                    }
                }
            }
        }
    }

    if (confirmResetCat) {
        AlertDialog(
            onDismissRequest = { confirmResetCat = false },
            containerColor = ReaderMonochromePalette.PaperWhite,
            titleContentColor = ReaderMonochromePalette.InkBlack,
            textContentColor = ReaderMonochromePalette.InkSecondary,
            title = { Text("Reset ${category.exactTitle}?", fontWeight = FontWeight.Bold) },
            text = { Text("Restore all ${allCatEntries.size} settings in this category to defaults for the active scope?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmResetCat = false
                        onResetCategory(category)
                    },
                    modifier = Modifier.testTag("confirm_reset_category_btn"),
                ) {
                    Text("Reset", color = ReaderMonochromePalette.InkBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetCat = false }) {
                    Text("Cancel", color = ReaderMonochromePalette.InkSecondary)
                }
            },
        )
    }
}

private sealed interface CategoryListItem {
    data class SubHeader(val title: String, val count: Int, val expanded: Boolean) : CategoryListItem
    data class SettingRow(val entry: ReaderSettingEntry) : CategoryListItem
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactSettingCardRow(
    entry: ReaderSettingEntry,
    currentValue: String,
    isModified: Boolean,
    isHighlighted: Boolean,
    hwAvailable: Boolean,
    hwNotice: String,
    cacheSizeKb: Int,
    cacheBudgetKb: Int,
    onChangeValue: (String) -> Unit,
    onResetSingle: () -> Unit,
    onOpenEditor: (ReaderDedicatedEditorType) -> Unit,
    onSpecialAction: (String) -> Unit,
) {
    Surface(
        color = if (isHighlighted) ReaderMonochromePalette.ElevatedSurface else ReaderMonochromePalette.PaperWhite,
        shape = ReaderMonochromePalette.CornerSharp,
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = if (isHighlighted) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
        ),
        modifier = Modifier.fillMaxWidth().testTag("setting_row_${entry.specId}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "#${entry.formattedNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ReaderMonochromePalette.PaperWhite,
                        modifier = Modifier
                            .background(ReaderMonochromePalette.InkBlack, ReaderMonochromePalette.CornerPill)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                    Text(
                        text = entry.exactName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ReaderMonochromePalette.InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = entry.implementationStatus.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = ReaderMonochromePalette.InkSecondary,
                        modifier = Modifier
                            .border(1.dp, ReaderMonochromePalette.HairlineBorder, ReaderMonochromePalette.CornerPill)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                    if (isModified) {
                        IconButton(
                            onClick = onResetSingle,
                            modifier = Modifier.testTag("reset_single_${entry.specId}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Reset ${entry.exactName}",
                                tint = ReaderMonochromePalette.InkBlack,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Text(
                text = "${entry.specId} · ${entry.shortDescription}",
                style = MaterialTheme.typography.labelSmall,
                color = ReaderMonochromePalette.InkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )

            if (!hwAvailable) {
                Text(
                    text = hwNotice,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = ReaderMonochromePalette.InkBlack,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            Spacer(Modifier.height(4.dp))

            // Interactive Control
            when (entry.controlType) {
                ReaderSettingControlType.TOGGLE -> {
                    val checked = currentValue.equals("true", ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { onChangeValue((!checked).toString()) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (checked) "Enabled" else "Disabled",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = ReaderMonochromePalette.InkBlack,
                        )
                        Switch(
                            checked = checked,
                            onCheckedChange = { onChangeValue(it.toString()) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ReaderMonochromePalette.PaperWhite,
                                checkedTrackColor = ReaderMonochromePalette.InkBlack,
                                uncheckedThumbColor = ReaderMonochromePalette.InkBlack,
                                uncheckedTrackColor = ReaderMonochromePalette.PaperWhite,
                                uncheckedBorderColor = ReaderMonochromePalette.StrongBorder,
                            ),
                            modifier = Modifier.testTag("control_${entry.specId}"),
                        )
                    }
                }
                ReaderSettingControlType.CHOICE -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        entry.options.forEach { opt ->
                            val selected = currentValue.equals(opt, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .border(
                                        1.dp,
                                        if (selected) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
                                        ReaderMonochromePalette.CornerSharp,
                                    )
                                    .background(if (selected) ReaderMonochromePalette.InkBlack else ReaderMonochromePalette.CardSurface)
                                    .clickable { onChangeValue(opt) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                ReaderSettingControlType.SLIDER -> {
                    val fVal = (currentValue.toFloatOrNull() ?: entry.defaultValue.toFloatOrNull() ?: entry.rangeMin)
                        .coerceIn(entry.rangeMin, entry.rangeMax)
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Value", style = MaterialTheme.typography.labelSmall, color = ReaderMonochromePalette.InkSecondary)
                            Text(
                                text = "${formatNumber(fVal, entry.rangeStep)}${if (entry.unitSuffix.isNotEmpty()) " ${entry.unitSuffix}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Slider(
                            value = fVal,
                            onValueChange = { next ->
                                onChangeValue(formatNumber(next, entry.rangeStep))
                            },
                            valueRange = entry.rangeMin..entry.rangeMax,
                            colors = SliderDefaults.colors(
                                thumbColor = ReaderMonochromePalette.InkBlack,
                                activeTrackColor = ReaderMonochromePalette.InkBlack,
                                inactiveTrackColor = ReaderMonochromePalette.HairlineBorder,
                            ),
                            modifier = Modifier.testTag("control_${entry.specId}"),
                        )
                    }
                }
                ReaderSettingControlType.STEPPER -> {
                    val fVal = (currentValue.toFloatOrNull() ?: entry.defaultValue.toFloatOrNull() ?: entry.rangeMin)
                        .coerceIn(entry.rangeMin, entry.rangeMax)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${formatNumber(fVal, entry.rangeStep)} ${entry.unitSuffix}".trim(),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val next = (fVal - entry.rangeStep).coerceAtLeast(entry.rangeMin)
                                    onChangeValue(formatNumber(next, entry.rangeStep))
                                },
                                shape = ReaderMonochromePalette.CornerSharp,
                                border = BorderStroke(1.dp, ReaderMonochromePalette.StrongBorder),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) { Text("−", fontWeight = FontWeight.Bold, color = ReaderMonochromePalette.InkBlack) }
                            OutlinedButton(
                                onClick = {
                                    val next = (fVal + entry.rangeStep).coerceAtMost(entry.rangeMax)
                                    onChangeValue(formatNumber(next, entry.rangeStep))
                                },
                                shape = ReaderMonochromePalette.CornerSharp,
                                border = BorderStroke(1.dp, ReaderMonochromePalette.StrongBorder),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) { Text("+", fontWeight = FontWeight.Bold, color = ReaderMonochromePalette.InkBlack) }
                        }
                    }
                }
                ReaderSettingControlType.TEXT_INPUT -> {
                    MonoSearchField(
                        query = currentValue,
                        placeholder = entry.defaultValue,
                        onQueryChange = onChangeValue,
                        testTag = "control_${entry.specId}",
                    )
                }
                ReaderSettingControlType.EDITOR_ACTION -> {
                    OutlinedButton(
                        onClick = {
                            if (entry.editorType != null) {
                                onOpenEditor(entry.editorType!!)
                            } else {
                                onSpecialAction(entry.backingKey)
                            }
                        },
                        shape = ReaderMonochromePalette.CornerSharp,
                        border = BorderStroke(1.dp, ReaderMonochromePalette.StrongBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ReaderMonochromePalette.CardSurface,
                            contentColor = ReaderMonochromePalette.InkBlack,
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("control_${entry.specId}"),
                    ) {
                        Text(
                            text = entry.defaultValue.ifBlank { "Open" },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                ReaderSettingControlType.READONLY_STATUS -> {
                    val liveText = when (entry.backingKey) {
                        "cache_live_status" -> "RAM Cache: ${cacheSizeKb / 1024} / ${cacheBudgetKb / 1024} MB"
                        "eink_hw_status" -> hwNotice
                        else -> currentValue.ifBlank { entry.defaultValue }
                    }
                    Text(
                        text = liveText,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = ReaderMonochromePalette.InkBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ReaderMonochromePalette.HairlineBorder, ReaderMonochromePalette.CornerSharp)
                            .background(ReaderMonochromePalette.CardSurface)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun MonoSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
            .background(ReaderMonochromePalette.PaperWhite)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search",
            tint = ReaderMonochromePalette.InkBlack,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = ReaderMonochromePalette.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(ReaderMonochromePalette.InkBlack),
                textStyle = TextStyle(
                    color = ReaderMonochromePalette.InkBlack,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                ),
                modifier = Modifier.fillMaxWidth().testTag(testTag),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = ReaderMonochromePalette.InkBlack,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun formatNumber(value: Float, step: Float): String = when {
    step >= 1f -> value.roundToInt().toString()
    step >= 0.09f -> String.format("%.1f", value)
    else -> String.format("%.2f", value)
}

internal fun iconForDrawerCategory(category: ReaderDrawerCategory): ImageVector = when (category) {
    ReaderDrawerCategory.READING_SYSTEM_AND_PAGE_LAYOUT -> Icons.Outlined.Book
    ReaderDrawerCategory.CHAPTER_AND_READING_PROGRESSION -> Icons.Outlined.AutoAwesomeMotion
    ReaderDrawerCategory.NAVIGATION -> Icons.Outlined.Navigation
    ReaderDrawerCategory.TOUCH_AND_GESTURES -> Icons.Outlined.TouchApp
    ReaderDrawerCategory.ZOOM_AND_MAGNIFICATION -> Icons.Outlined.ZoomIn
    ReaderDrawerCategory.KEYBOARD_MOUSE_AND_CONTROLLER -> Icons.Outlined.Gamepad
    ReaderDrawerCategory.READER_INTERFACE -> Icons.Outlined.PhoneAndroid
    ReaderDrawerCategory.DISPLAY_AND_APPEARANCE -> Icons.Outlined.Palette
    ReaderDrawerCategory.IMAGE_PROCESSING -> Icons.Outlined.Crop
    ReaderDrawerCategory.EINK_AND_SCREEN_OPTIMIZATION -> Icons.Outlined.Contrast
    ReaderDrawerCategory.PAGE_TRANSITIONS_AND_PRELOADING -> Icons.Outlined.KeyboardArrowDown
    ReaderDrawerCategory.CACHE_AND_PERFORMANCE -> Icons.Outlined.Build
    ReaderDrawerCategory.DOWNLOADS -> Icons.Outlined.Download
    ReaderDrawerCategory.LOCAL_FILES_AND_LIBRARY -> Icons.Outlined.FolderOpen
    ReaderDrawerCategory.PAGE_EXPORT_AND_ANNOTATION -> Icons.Outlined.SaveAlt
    ReaderDrawerCategory.OCR_AND_TRANSLATION -> Icons.Outlined.Translate
    ReaderDrawerCategory.FONTS_THEMES_AND_PROFILES -> Icons.Outlined.Brush
    ReaderDrawerCategory.TABLET_AND_DESKTOP -> Icons.Outlined.TabletAndroid
    ReaderDrawerCategory.CONFIGURATION_AND_CUSTOMIZATION -> Icons.Outlined.Tune
}
