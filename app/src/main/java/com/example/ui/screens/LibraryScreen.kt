package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveDone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.LibraryDisplayMode
import com.example.model.LibraryMangaItem
import com.example.model.LibrarySortMode
import com.example.ui.components.MangaCoverImage
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    mainViewModel: MainViewModel,
    onOpenManga: (Long) -> Unit,
    onOpenReader: (Long, Long) -> Unit,
    onGoToBrowse: () -> Unit,
    onOpenCategories: () -> Unit,
) {
    val state by mainViewModel.libraryState.collectAsStateWithLifecycle()
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    val importDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val displayName = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull() ?: uri.lastPathSegment ?: "imported_book.epub"
            mainViewModel.importLocalDocument(uri, displayName) { newId ->
                onOpenManga(newId)
            }
        }
    }

    var searchActive by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showRemoveConfirm by remember { mutableStateOf(false) }

    val selectionMode = state.selectedMangaIds.isNotEmpty()
    val hasActiveFilter = prefs.filterUnreadOnly || prefs.filterDownloadedOnly

    Scaffold(
        topBar = {
            if (selectionMode) {
                TopAppBar(
                    title = { Text("${state.selectedMangaIds.size} selected") },
                    navigationIcon = {
                        IconButton(
                            onClick = mainViewModel::clearLibrarySelection,
                            modifier = Modifier.testTag("library_clear_selection"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear selection")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = mainViewModel::selectAllLibrary,
                            modifier = Modifier.testTag("library_select_all"),
                        ) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all")
                        }
                        IconButton(
                            onClick = mainViewModel::invertLibrarySelection,
                            modifier = Modifier.testTag("library_invert_selection"),
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = "Invert selection")
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = stringResource(R.string.tab_library),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "${state.items.size} title(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { searchActive = !searchActive },
                            modifier = Modifier.testTag("library_search_toggle"),
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.action_search))
                        }
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier.testTag("library_filter_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = stringResource(R.string.library_display_settings),
                                tint = if (hasActiveFilter) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showOverflow = true },
                                modifier = Modifier.testTag("library_more_menu"),
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = showOverflow,
                                onDismissRequest = { showOverflow = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.library_update_all)) },
                                    leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                                    onClick = {
                                        showOverflow = false
                                        mainViewModel.refreshLibraryUpdates()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.library_random_manga)) },
                                    leadingIcon = { Icon(Icons.Rounded.Shuffle, contentDescription = null) },
                                    onClick = {
                                        showOverflow = false
                                        state.items.randomOrNull()?.let { onOpenManga(it.manga.id) }
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Import EPUB / TXT / PDF / CBZ") },
                                    leadingIcon = { Icon(Icons.Rounded.UploadFile, contentDescription = null) },
                                    onClick = {
                                        showOverflow = false
                                        importDocumentLauncher.launch(
                                            arrayOf(
                                                "application/epub+zip",
                                                "application/pdf",
                                                "text/plain",
                                                "text/html",
                                                "application/zip",
                                                "*/*",
                                            ),
                                        )
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.more_categories)) },
                                    leadingIcon = { Icon(Icons.Rounded.Label, contentDescription = null) },
                                    onClick = {
                                        showOverflow = false
                                        onOpenCategories()
                                    },
                                )
                            }
                        }
                    },
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = selectionMode) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(
                            onClick = { showCategoryDialog = true },
                            modifier = Modifier.testTag("library_batch_category"),
                        ) {
                            Icon(Icons.Rounded.Label, contentDescription = "Change categories")
                        }
                        IconButton(
                            onClick = { mainViewModel.markSelectionRead(true) },
                            modifier = Modifier.testTag("library_batch_mark_read"),
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark as read")
                        }
                        IconButton(
                            onClick = { mainViewModel.markSelectionRead(false) },
                            modifier = Modifier.testTag("library_batch_mark_unread"),
                        ) {
                            Icon(Icons.Rounded.RemoveDone, contentDescription = "Mark as unread")
                        }
                        IconButton(
                            onClick = { showRemoveConfirm = true },
                            modifier = Modifier.testTag("library_batch_remove"),
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove from library",
                                tint = MaterialTheme.colorScheme.error,
                            )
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
            if (state.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            AnimatedVisibility(visible = searchActive || state.searchQuery.isNotEmpty()) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = mainViewModel::setLibrarySearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("library_search_input"),
                    placeholder = { Text(stringResource(R.string.library_search_hint)) },
                    singleLine = true,
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { mainViewModel.setLibrarySearch("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                )
            }

            if (state.categories.isNotEmpty()) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = state.selectedCategoryIndex.coerceIn(0, state.categories.size),
                    edgePadding = 12.dp,
                ) {
                    Tab(
                        selected = state.selectedCategoryIndex == 0,
                        onClick = { mainViewModel.selectCategoryIndex(0) },
                        text = { Text("All") },
                    )
                    state.categories.forEachIndexed { idx, cat ->
                        val tabIdx = idx + 1
                        Tab(
                            selected = state.selectedCategoryIndex == tabIdx,
                            onClick = { mainViewModel.selectCategoryIndex(tabIdx) },
                            text = { Text(cat.name) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("ALL" to "All Media", "MANGA" to "Manga / Comic", "NOVEL" to "Novels", "ANIME" to "Anime / Video").forEach { (key, label) ->
                    FilterChip(
                        selected = state.selectedMediaFilter == key,
                        onClick = { mainViewModel.setMediaFilter(key) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("library_media_chip_$key"),
                    )
                }
            }

            if (state.items.isEmpty()) {
                EmptyLibraryState(
                    isFiltered = state.searchQuery.isNotBlank() || hasActiveFilter,
                    onClearFilters = {
                        mainViewModel.setLibrarySearch("")
                        mainViewModel.setFilters(unreadOnly = false, downloadedOnly = false, bookmarkedOnly = false)
                    },
                    onBrowseSources = onGoToBrowse,
                )
            } else {
                when (prefs.libraryDisplayMode) {
                    LibraryDisplayMode.COMPACT_GRID, LibraryDisplayMode.COMFORTABLE_GRID -> {
                        val minCellWidth = if (prefs.libraryDisplayMode == LibraryDisplayMode.COMPACT_GRID) {
                            112.dp
                        } else {
                            148.dp
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = minCellWidth),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(state.items, key = { it.manga.id }) { item ->
                                val selected = item.manga.id in state.selectedMangaIds
                                LibraryGridCard(
                                    item = item,
                                    compact = prefs.libraryDisplayMode == LibraryDisplayMode.COMPACT_GRID,
                                    selected = selected,
                                    onClick = {
                                        if (selectionMode) {
                                            mainViewModel.toggleMangaSelection(item.manga.id)
                                        } else {
                                            onOpenManga(item.manga.id)
                                        }
                                    },
                                    onLongClick = { mainViewModel.toggleMangaSelection(item.manga.id) },
                                    onContinueClick = {
                                        scope.launch {
                                            val chId = mainViewModel.getFirstUnreadChapterId(item.manga.id)
                                            if (chId != null) {
                                                onOpenReader(item.manga.id, chId)
                                            } else {
                                                onOpenManga(item.manga.id)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }

                    LibraryDisplayMode.LIST -> {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(state.items, key = { it.manga.id }) { item ->
                                val selected = item.manga.id in state.selectedMangaIds
                                LibraryListRow(
                                    item = item,
                                    selected = selected,
                                    onClick = {
                                        if (selectionMode) {
                                            mainViewModel.toggleMangaSelection(item.manga.id)
                                        } else {
                                            onOpenManga(item.manga.id)
                                        }
                                    },
                                    onLongClick = { mainViewModel.toggleMangaSelection(item.manga.id) },
                                    onContinueClick = {
                                        scope.launch {
                                            val chId = mainViewModel.getFirstUnreadChapterId(item.manga.id)
                                            if (chId != null) onOpenReader(item.manga.id, chId)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Display mode", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LibraryDisplayMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.libraryDisplayMode == mode,
                            onClick = { mainViewModel.setDisplayMode(mode) },
                            label = { Text(mode.label) },
                        )
                    }
                }

                Text("Filter", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.filterUnreadOnly,
                        onClick = {
                            mainViewModel.setFilters(
                                !prefs.filterUnreadOnly,
                                prefs.filterDownloadedOnly,
                                prefs.filterBookmarkedOnly,
                            )
                        },
                        label = { Text("Unread") },
                    )
                    FilterChip(
                        selected = prefs.filterDownloadedOnly,
                        onClick = {
                            mainViewModel.setFilters(
                                prefs.filterUnreadOnly,
                                !prefs.filterDownloadedOnly,
                                prefs.filterBookmarkedOnly,
                            )
                        },
                        label = { Text("Downloaded") },
                    )
                }

                Text("Sort by", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LibrarySortMode.entries.forEach { sortMode ->
                        val active = prefs.librarySortMode == sortMode
                        Surface(
                            onClick = {
                                val nextAsc = if (active) !prefs.librarySortAscending else true
                                mainViewModel.setSortMode(sortMode, nextAsc)
                            },
                            color = if (active) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(sortMode.label)
                                if (active) {
                                    Text(
                                        text = if (prefs.librarySortAscending) "Asc" else "Desc",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showCategoryDialog) {
        val checkedIds = remember { mutableStateListOf<Long>() }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Set categories") },
            text = {
                Column {
                    state.categories.forEach { cat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Checkbox(
                                checked = cat.id in checkedIds,
                                onCheckedChange = { checked ->
                                    if (checked) checkedIds.add(cat.id) else checkedIds.remove(cat.id)
                                },
                            )
                            Text(cat.name)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mainViewModel.assignSelectionCategories(checkedIds.toList())
                        showCategoryDialog = false
                    },
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showRemoveConfirm) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            title = { Text("Remove from library?") },
            text = { Text("Remove ${state.selectedMangaIds.size} selected title(s) from your library?") },
            confirmButton = {
                Button(
                    onClick = {
                        mainViewModel.removeSelectionFromLibrary()
                        showRemoveConfirm = false
                    },
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryGridCard(
    item: LibraryMangaItem,
    compact: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onContinueClick: () -> Unit,
) {
    val borderModifier = if (selected) {
        Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .then(borderModifier)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("library_item_${item.manga.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(MaterialTheme.shapes.medium),
        ) {
            MangaCoverImage(
                coverUrl = item.manga.coverUrl,
                localCoverKey = item.manga.localCoverKey,
                contentDescription = item.manga.title,
                modifier = Modifier.fillMaxSize(),
                shape = MaterialTheme.shapes.medium,
            )

            // Top-left unread & downloaded badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (item.unreadCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = item.unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                if (item.downloadedCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "${item.downloadedCount} DL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(24.dp),
                )
            } else if (item.unreadCount > 0) {
                Surface(
                    onClick = onContinueClick,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Continue reading",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            if (compact) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                            ),
                        )
                        .padding(8.dp),
                ) {
                    Text(
                        text = item.manga.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (!compact) {
            Text(
                text = item.manga.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
            )
            Text(
                text = item.manga.sourceName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryListRow(
    item: LibraryMangaItem,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onContinueClick: () -> Unit,
) {
    Surface(
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("library_list_item_${item.manga.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MangaCoverImage(
                coverUrl = item.manga.coverUrl,
                localCoverKey = item.manga.localCoverKey,
                contentDescription = item.manga.title,
                modifier = Modifier
                    .width(56.dp)
                    .aspectRatio(0.72f),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.manga.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.manga.author.ifBlank { item.manga.sourceName }} • ${item.unreadCount} unread",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (item.unreadCount > 0) {
                IconButton(onClick = onContinueClick) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Continue reading")
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    isFiltered: Boolean,
    onClearFilters: () -> Unit,
    onBrowseSources: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MangaCoverImage(
            coverUrl = "",
            localCoverKey = "HERO",
            contentDescription = "AKARI Library Banner",
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            shape = MaterialTheme.shapes.large,
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = if (isFiltered) "No matching titles" else stringResource(R.string.library_empty_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isFiltered) {
                "Try clearing your search or display filters."
            } else {
                stringResource(R.string.library_empty_subtitle)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        if (isFiltered) {
            Button(onClick = onClearFilters) {
                Text("Reset filters")
            }
        } else {
            Button(
                onClick = onBrowseSources,
                modifier = Modifier.testTag("empty_library_browse_button"),
            ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.library_browse_sources))
            }
        }
    }
}
