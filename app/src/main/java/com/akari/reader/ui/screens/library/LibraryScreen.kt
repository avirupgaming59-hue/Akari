package com.akari.reader.ui.screens.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.akari.reader.data.local.CategoryEntity
import com.akari.reader.data.model.LibraryDisplayMode
import com.akari.reader.data.model.LibraryFilterTriState
import com.akari.reader.data.model.LibrarySortMode
import com.akari.reader.ui.components.EmptyStateView
import com.akari.reader.ui.components.MangaCoverImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenManga: (Long) -> Unit,
    onContinueReading: (Long, Long) -> Unit,
    onOpenBrowse: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { viewModel.importLocalFile(it) }
    }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val categories = state.categories
    val pagerState = rememberPagerState(pageCount = { categories.size.coerceAtLeast(1) })
    val inSelection = state.selectedMangaIds.isNotEmpty()
    val currentCategory = categories.getOrNull(pagerState.currentPage)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (inSelection) {
                TopAppBar(
                    title = { Text("${state.selectedMangaIds.size} selected") },
                    navigationIcon = {
                        IconButton(onClick = viewModel::clearSelection) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            currentCategory?.let { viewModel.selectAllInCategory(it.id) }
                        }) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all")
                        }
                    },
                )
            } else if (state.isSearchActive) {
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            placeholder = { Text("Search library…") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input"),
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.setSearchActive(false) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search")
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Library",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            val totalCount = state.itemsByCategory.values.flatten()
                                .distinctBy { it.details.manga.id }.size
                            if (totalCount > 0) {
                                Spacer(Modifier.width(8.dp))
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ) {
                                    Text(totalCount.toString())
                                }
                            }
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
                            onClick = { showSettingsSheet = true },
                            modifier = Modifier.testTag("library_filter_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = "Filter and display",
                                tint = if (state.filterState.hasActiveFilters) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                        IconButton(
                            onClick = { importLauncher.launch(arrayOf("application/zip", "application/x-cbz", "text/plain", "*/*")) },
                            modifier = Modifier.testTag("library_import_button"),
                        ) {
                            Icon(Icons.Rounded.FileOpen, contentDescription = "Import CBZ or TXT")
                        }
                        IconButton(
                            onClick = viewModel::refreshLibrary,
                            modifier = Modifier.testTag("library_refresh_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Check for updates")
                        }
                    },
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = inSelection) {
                Surface(
                    tonalElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(onClick = { showCategoryDialog = true }) {
                            Icon(Icons.Rounded.Label, contentDescription = "Set categories")
                        }
                        IconButton(onClick = { viewModel.markSelectedRead(true) }) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark read")
                        }
                        IconButton(onClick = viewModel::downloadSelected) {
                            Icon(Icons.Rounded.Download, contentDescription = "Download unread")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Remove from library",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (state.settings.showCategoryTabs && categories.size > 1) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage.coerceIn(0, categories.lastIndex),
                    edgePadding = 16.dp,
                ) {
                    categories.forEachIndexed { index, category ->
                        val count = state.itemsByCategory[category.id]?.size ?: 0
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            text = { Text("${category.name} ($count)") },
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refreshLibrary,
                modifier = Modifier.fillMaxSize(),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    val cat = categories.getOrNull(page)
                    val items = state.itemsByCategory[cat?.id].orEmpty()

                    if (items.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Rounded.CollectionsBookmark,
                            title = if (state.searchQuery.isNotBlank() || state.filterState.hasActiveFilters) {
                                "No matching titles"
                            } else {
                                "Your library is empty"
                            },
                            subtitle = if (state.searchQuery.isNotBlank() || state.filterState.hasActiveFilters) {
                                "Try clearing your active search query or filters."
                            } else {
                                "Browse sources or import a local CBZ / TXT file to start reading."
                            },
                            actionLabel = if (state.filterState.hasActiveFilters) "Reset filters" else "Open Browse",
                            onAction = {
                                if (state.filterState.hasActiveFilters) {
                                    viewModel.resetFilters()
                                } else {
                                    onOpenBrowse()
                                }
                            },
                        )
                    } else {
                        LibraryItemsView(
                            items = items,
                            displayMode = state.settings.libraryDisplayMode,
                            columns = state.settings.gridColumns,
                            selectedIds = state.selectedMangaIds,
                            showUnreadBadge = state.settings.showUnreadBadge,
                            showDownloadedBadge = state.settings.showDownloadedBadge,
                            showContinueButton = state.settings.showContinueReadingButton,
                            onItemClick = { item ->
                                if (inSelection) {
                                    viewModel.toggleSelection(item.details.manga.id)
                                } else {
                                    onOpenManga(item.details.manga.id)
                                }
                            },
                            onItemLongClick = { item ->
                                viewModel.toggleSelection(item.details.manga.id)
                            },
                            onContinueClick = { item ->
                                val ch = item.nextUnreadChapter
                                if (ch != null) {
                                    onContinueReading(item.details.manga.id, ch.id)
                                } else {
                                    onOpenManga(item.details.manga.id)
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
        ) {
            LibrarySettingsSheetContent(
                state = state,
                onCycleFilter = viewModel::cycleFilter,
                onResetFilters = viewModel::resetFilters,
                onDisplayModeChange = viewModel::setDisplayMode,
                onSortChange = viewModel::setSort,
                onGridColumnsChange = viewModel::setGridColumns,
                onToggleBadge = viewModel::toggleBadge,
            )
        }
    }

    if (showCategoryDialog) {
        CategoryAssignmentDialog(
            categories = categories,
            onDismiss = { showCategoryDialog = false },
            onApply = { chosen ->
                viewModel.assignSelectedCategories(chosen)
                showCategoryDialog = false
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove from library?") },
            text = { Text("Selected titles (${state.selectedMangaIds.size}) will be removed from your library.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeSelectedFromLibrary()
                    showDeleteConfirm = false
                }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryItemsView(
    items: List<LibraryMangaUiItem>,
    displayMode: LibraryDisplayMode,
    columns: Int,
    selectedIds: Set<Long>,
    showUnreadBadge: Boolean,
    showDownloadedBadge: Boolean,
    showContinueButton: Boolean,
    onItemClick: (LibraryMangaUiItem) -> Unit,
    onItemLongClick: (LibraryMangaUiItem) -> Unit,
    onContinueClick: (LibraryMangaUiItem) -> Unit,
) {
    if (displayMode == LibraryDisplayMode.LIST) {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(items, key = { it.details.manga.id }) { item ->
                val selected = item.details.manga.id in selectedIds
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = { onItemClick(item) },
                            onLongClick = { onItemLongClick(item) },
                        )
                        .testTag("library_item_${item.details.manga.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MangaCoverImage(
                            coverKey = item.details.manga.coverKey,
                            contentDescription = item.details.manga.title,
                            modifier = Modifier
                                .size(width = 52.dp, height = 74.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.details.manga.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${item.details.manga.sourceName} • ${item.details.manga.contentFormat.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (showUnreadBadge && item.unreadCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Text(item.unreadCount.toString())
                            }
                            Spacer(Modifier.width(6.dp))
                        }
                        if (showContinueButton && item.nextUnreadChapter != null) {
                            IconButton(onClick = { onContinueClick(item) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Continue reading")
                            }
                        }
                    }
                }
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(items, key = { it.details.manga.id }) { item ->
                val selected = item.details.manga.id in selectedIds
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (selected) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                            } else {
                                Modifier
                            },
                        )
                        .combinedClickable(
                            onClick = { onItemClick(item) },
                            onLongClick = { onItemLongClick(item) },
                        )
                        .testTag("library_item_${item.details.manga.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(12.dp)),
                    ) {
                        MangaCoverImage(
                            coverKey = item.details.manga.coverKey,
                            contentDescription = item.details.manga.title,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (displayMode == LibraryDisplayMode.COMPACT_GRID) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                        ),
                                    ),
                            )
                            Text(
                                text = item.details.manga.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (showDownloadedBadge && item.downloadedCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary,
                                ) {
                                    Text(
                                        text = "${item.downloadedCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (showUnreadBadge && item.unreadCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ) {
                                    Text(
                                        text = "${item.unreadCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        if (showContinueButton && item.nextUnreadChapter != null) {
                            Surface(
                                onClick = { onContinueClick(item) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Continue reading",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (displayMode == LibraryDisplayMode.COMFORTABLE_GRID) {
                        Text(
                            text = item.details.manga.title,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp, bottom = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibrarySettingsSheetContent(
    state: LibraryUiState,
    onCycleFilter: (String) -> Unit,
    onResetFilters: () -> Unit,
    onDisplayModeChange: (LibraryDisplayMode) -> Unit,
    onSortChange: (LibrarySortMode, Boolean) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onToggleBadge: (String, Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Filter", style = MaterialTheme.typography.titleMedium)
            if (state.filterState.hasActiveFilters) {
                TextButton(onClick = onResetFilters) { Text("Reset") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TriChip("Unread", state.filterState.unread) { onCycleFilter("unread") }
            TriChip("Downloaded", state.filterState.downloaded) { onCycleFilter("downloaded") }
            TriChip("Completed", state.filterState.completed) { onCycleFilter("completed") }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TriChip("Started", state.filterState.started) { onCycleFilter("started") }
            TriChip("Bookmarked", state.filterState.bookmarked) { onCycleFilter("bookmarked") }
        }

        HorizontalDivider()

        Text("Sort", style = MaterialTheme.typography.titleMedium)
        LibrarySortMode.entries.forEach { mode ->
            val selected = state.settings.librarySortMode == mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Row {
                    IconButton(
                        onClick = { onSortChange(mode, true) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            Icons.Rounded.ArrowUpward,
                            contentDescription = "Sort ascending",
                            tint = if (selected && state.settings.librarySortAscending) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(
                        onClick = { onSortChange(mode, false) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            Icons.Rounded.ArrowDownward,
                            contentDescription = "Sort descending",
                            tint = if (selected && !state.settings.librarySortAscending) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        Text("Display", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            LibraryDisplayMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = state.settings.libraryDisplayMode == mode,
                    onClick = { onDisplayModeChange(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, LibraryDisplayMode.entries.size),
                ) {
                    Text(mode.label.split(" ").first(), maxLines = 1)
                }
            }
        }

        if (state.settings.libraryDisplayMode != LibraryDisplayMode.LIST) {
            Text(
                text = "Grid columns: ${state.settings.gridColumns}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = state.settings.gridColumns.toFloat(),
                onValueChange = { onGridColumnsChange(it.toInt()) },
                valueRange = 2f..5f,
                steps = 2,
            )
        }

        SheetToggleRow("Unread badge", state.settings.showUnreadBadge) { onToggleBadge("unread", it) }
        SheetToggleRow("Downloaded badge", state.settings.showDownloadedBadge) { onToggleBadge("downloaded", it) }
        SheetToggleRow("Continue reading button", state.settings.showContinueReadingButton) { onToggleBadge("continue", it) }
        SheetToggleRow("Show category tabs", state.settings.showCategoryTabs) { onToggleBadge("tabs", it) }
    }
}

@Composable
private fun TriChip(label: String, state: LibraryFilterTriState, onClick: () -> Unit) {
    val prefix = when (state) {
        LibraryFilterTriState.OFF -> ""
        LibraryFilterTriState.INCLUDE -> "+ "
        LibraryFilterTriState.EXCLUDE -> "− "
    }
    FilterChip(
        selected = state != LibraryFilterTriState.OFF,
        onClick = onClick,
        label = { Text("$prefix$label") },
        leadingIcon = if (state == LibraryFilterTriState.INCLUDE) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else if (state == LibraryFilterTriState.EXCLUDE) {
            { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else {
            null
        },
    )
}

@Composable
private fun SheetToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CategoryAssignmentDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onApply: (List<Long>) -> Unit,
) {
    var selected by remember { mutableStateOf(setOf<Long>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign categories") },
        text = {
            Column {
                categories.forEach { cat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = cat.id in selected,
                            onCheckedChange = { checked ->
                                selected = if (checked) selected + cat.id else selected - cat.id
                            },
                        )
                        Text(cat.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(selected.toList()) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
