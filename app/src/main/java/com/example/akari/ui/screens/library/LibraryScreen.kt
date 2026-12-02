package com.example.akari.ui.screens.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akari.data.model.LibraryDisplayMode
import com.example.akari.data.model.LibrarySortMode
import com.example.akari.data.model.MangaWithStats
import com.example.akari.ui.components.AkariEmptyState
import com.example.akari.ui.components.LibraryBadgePill
import com.example.akari.ui.components.MangaCoverImage
import com.example.akari.ui.components.StatusBanners
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenManga: (Long) -> Unit,
    onNavigateBrowse: () -> Unit,
    onOpenGlobalSearch: (String) -> Unit,
    isExpandedScreen: Boolean,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showFilterSheet by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectionMode = state.selectedMangaIds.isNotEmpty()
    BackHandler(enabled = selectionMode || state.isSearchActive) {
        if (selectionMode) {
            viewModel.clearSelection()
        } else {
            viewModel.setSearchActive(false)
        }
    }

    val tabs = remember(state.categories, state.showCategoryTabs) {
        if (state.showCategoryTabs && state.categories.isNotEmpty()) {
            state.categories
        } else {
            emptyList()
        }
    }
    val pageCount = if (tabs.isEmpty()) 1 else tabs.size
    val pagerState = rememberPagerState(initialPage = 0) { pageCount }

    LaunchedEffect(pageCount) {
        if (pagerState.currentPage >= pageCount) {
            pagerState.scrollToPage((pageCount - 1).coerceAtLeast(0))
        }
    }

    Scaffold(
        topBar = {
            if (selectionMode) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = viewModel::clearSelection) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel selection")
                        }
                    },
                    title = { Text("${state.selectedMangaIds.size} selected") },
                    actions = {
                        IconButton(
                            onClick = {
                                val currentCatId = tabs.getOrNull(pagerState.currentPage)?.id
                                viewModel.selectAll(state.itemsForCategory(currentCatId).map { it.manga.id })
                            },
                        ) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all")
                        }
                    },
                )
            } else if (state.isSearchActive) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { viewModel.setSearchActive(false) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search")
                        }
                    },
                    title = {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::setSearchQuery,
                            placeholder = { Text("Filter library...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input"),
                        )
                    },
                    actions = {
                        if (state.searchQuery.isNotBlank()) {
                            TextButton(onClick = { onOpenGlobalSearch(state.searchQuery) }) {
                                Text("Global")
                            }
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Library", fontWeight = FontWeight.Bold)
                            LibraryBadgePill(
                                text = state.allManga.size.toString(),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setSearchActive(true) },
                            modifier = Modifier.testTag("library_search_button"),
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search library")
                        }
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier.testTag("library_filter_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = "Filter & Display",
                                tint = if (state.hasActiveFilters) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                        IconButton(
                            onClick = viewModel::refreshLibrary,
                            modifier = Modifier.testTag("library_refresh_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Update library")
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (selectionMode) {
                BottomAppBar {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(onClick = { showCategoryDialog = true }) {
                            Icon(Icons.AutoMirrored.Rounded.Label, contentDescription = "Set categories")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove from library")
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            StatusBanners(
                downloadedOnly = state.globalDownloadedOnly,
                incognitoMode = state.incognitoMode,
            )

            if (tabs.size > 1) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage.coerceIn(0, tabs.lastIndex),
                    edgePadding = 12.dp,
                ) {
                    tabs.forEachIndexed { index, category ->
                        val count = state.itemsForCategory(category.id).size
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            text = {
                                Text("${category.name} ($count)")
                            },
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refreshLibrary,
                modifier = Modifier.weight(1f),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val categoryId = tabs.getOrNull(page)?.id
                    val items = state.itemsForCategory(categoryId)

                    if (items.isEmpty()) {
                        AkariEmptyState(
                            icon = Icons.Rounded.CollectionsBookmark,
                            title = if (state.searchQuery.isNotBlank() || state.hasActiveFilters) {
                                "No matching titles"
                            } else {
                                "Your library is empty"
                            },
                            subtitle = if (state.searchQuery.isNotBlank() || state.hasActiveFilters) {
                                "Try clearing your search or filters, or search global sources."
                            } else {
                                "Discover manga and light novels in Browse and add them to your library."
                            },
                            action = {
                                if (state.searchQuery.isNotBlank()) {
                                    Button(onClick = { onOpenGlobalSearch(state.searchQuery) }) {
                                        Text("Search \"${state.searchQuery}\" globally")
                                    }
                                } else {
                                    Button(onClick = onNavigateBrowse) {
                                        Icon(Icons.Rounded.Explore, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Browse Sources")
                                    }
                                }
                            },
                        )
                    } else {
                        val effectiveColumns = if (isExpandedScreen) {
                            (state.gridColumns + 2).coerceAtMost(7)
                        } else {
                            state.gridColumns
                        }
                        when (state.displayMode) {
                            LibraryDisplayMode.LIST -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(items, key = { it.manga.id }) { item ->
                                        LibraryListRow(
                                            item = item,
                                            isSelected = item.manga.id in state.selectedMangaIds,
                                            showUnreadBadge = state.showUnreadBadges,
                                            showDownloadedBadge = state.showDownloadedBadges,
                                            onClick = {
                                                if (selectionMode) {
                                                    viewModel.toggleSelection(item.manga.id)
                                                } else {
                                                    onOpenManga(item.manga.id)
                                                }
                                            },
                                            onLongClick = { viewModel.toggleSelection(item.manga.id) },
                                        )
                                    }
                                }
                            }
                            LibraryDisplayMode.COMPACT_GRID, LibraryDisplayMode.COMFORTABLE_GRID -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(effectiveColumns),
                                    contentPadding = PaddingValues(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(items, key = { it.manga.id }) { item ->
                                        LibraryGridCard(
                                            item = item,
                                            compact = state.displayMode == LibraryDisplayMode.COMPACT_GRID,
                                            isSelected = item.manga.id in state.selectedMangaIds,
                                            showUnreadBadge = state.showUnreadBadges,
                                            showDownloadedBadge = state.showDownloadedBadges,
                                            onClick = {
                                                if (selectionMode) {
                                                    viewModel.toggleSelection(item.manga.id)
                                                } else {
                                                    onOpenManga(item.manga.id)
                                                }
                                            },
                                            onLongClick = { viewModel.toggleSelection(item.manga.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        LibrarySettingsSheet(
            state = state,
            onDismiss = { showFilterSheet = false },
            onToggleUnread = viewModel::toggleUnreadFilter,
            onToggleDownloaded = viewModel::toggleDownloadedFilter,
            onToggleStarted = viewModel::toggleStartedFilter,
            onSelectDisplayMode = viewModel::setDisplayMode,
            onSelectSortMode = viewModel::setSortMode,
            onSetGridColumns = viewModel::setGridColumns,
        )
    }

    if (showCategoryDialog) {
        var chosen by remember { mutableStateOf(emptySet<Long>()) }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Assign categories") },
            text = {
                Column {
                    state.categories.forEach { cat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Checkbox(
                                checked = cat.id in chosen,
                                onCheckedChange = { checked ->
                                    chosen = if (checked) chosen + cat.id else chosen - cat.id
                                },
                            )
                            Text(cat.name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.assignCategoriesToSelected(chosen)
                        showCategoryDialog = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove from library?") },
            text = { Text("Remove ${state.selectedMangaIds.size} selected titles from your library?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeSelectedFromLibrary()
                        showDeleteConfirm = false
                    },
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryGridCard(
    item: MangaWithStats,
    compact: Boolean,
    isSelected: Boolean,
    showUnreadBadge: Boolean,
    showDownloadedBadge: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(if (isSelected) 2.dp else 0.dp, borderColor, RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("library_manga_card_${item.manga.id}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MangaCoverImage(
                manga = item.manga,
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 8,
            )

            // Badges top-start
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (showDownloadedBadge && item.downloadedCount > 0) {
                    LibraryBadgePill(
                        text = item.downloadedCount.toString(),
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    )
                }
                if (showUnreadBadge && item.unreadCount > 0) {
                    LibraryBadgePill(
                        text = item.unreadCount.toString(),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            if (compact) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                            ),
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = item.manga.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (!compact) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.manga.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryListRow(
    item: MangaWithStats,
    isSelected: Boolean,
    showUnreadBadge: Boolean,
    showDownloadedBadge: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else Color.Transparent,
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("library_manga_row_${item.manga.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MangaCoverImage(
            manga = item.manga,
            modifier = Modifier.width(48.dp),
            cornerRadius = 6,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.manga.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.manga.author.ifBlank { item.manga.sourceName },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (showDownloadedBadge && item.downloadedCount > 0) {
                LibraryBadgePill(
                    text = item.downloadedCount.toString(),
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
            }
            if (showUnreadBadge && item.unreadCount > 0) {
                LibraryBadgePill(
                    text = item.unreadCount.toString(),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibrarySettingsSheet(
    state: LibraryUiState,
    onDismiss: () -> Unit,
    onToggleUnread: () -> Unit,
    onToggleDownloaded: () -> Unit,
    onToggleStarted: () -> Unit,
    onSelectDisplayMode: (LibraryDisplayMode) -> Unit,
    onSelectSortMode: (LibrarySortMode) -> Unit,
    onSetGridColumns: (Int) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("Filters", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.filterUnreadOnly,
                    onClick = onToggleUnread,
                    label = { Text("Unread") },
                )
                FilterChip(
                    selected = state.filterDownloadedOnly,
                    onClick = onToggleDownloaded,
                    label = { Text("Downloaded") },
                )
                FilterChip(
                    selected = state.filterStartedOnly,
                    onClick = onToggleStarted,
                    label = { Text("Started") },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Text("Display mode", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryDisplayMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.displayMode == mode,
                        onClick = { onSelectDisplayMode(mode) },
                        label = { Text(mode.label.substringBefore(" ")) },
                    )
                }
            }

            if (state.displayMode != LibraryDisplayMode.LIST) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Grid columns: ${state.gridColumns}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = state.gridColumns.toFloat(),
                    onValueChange = { onSetGridColumns(it.roundToInt()) },
                    valueRange = 2f..5f,
                    steps = 2,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Text("Sort by", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LibrarySortMode.entries.forEach { mode ->
                val isSelected = state.sortMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .combinedClickable(onClick = { onSelectSortMode(mode) })
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = if (state.sortAscending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                            contentDescription = "Sort direction",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
