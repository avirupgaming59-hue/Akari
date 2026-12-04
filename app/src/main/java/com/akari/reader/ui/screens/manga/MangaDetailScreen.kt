package com.akari.reader.ui.screens.manga

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveDone
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.TrackEntity
import com.akari.reader.data.model.ChapterFilterMode
import com.akari.reader.data.model.ChapterSortMode
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService
import com.akari.reader.ui.components.MangaCoverImage
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MangaDetailScreen(
    mangaId: Long,
    viewModel: MangaDetailViewModel,
    onBack: () -> Unit,
    onOpenReader: (Long, Long) -> Unit,
) {
    LaunchedEffect(mangaId) {
        viewModel.load(mangaId)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val details = state.details
    val manga = details?.manga
    val selectionActive = state.selectedChapterIds.isNotEmpty()

    var expandDescription by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showTrackSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showReadingModeMenu by remember { mutableStateOf(false) }

    val nextUnreadChapter = remember(details) {
        val asc = details?.chapters.orEmpty().sortedBy { it.chapterNumber }
        asc.firstOrNull { !it.read } ?: asc.firstOrNull()
    }

    Scaffold(
        topBar = {
            if (selectionActive) {
                TopAppBar(
                    title = { Text("${state.selectedChapterIds.size} selected") },
                    navigationIcon = {
                        IconButton(onClick = viewModel::clearChapterSelection) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear chapter selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = viewModel::selectAllChapters) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all chapters")
                        }
                        IconButton(onClick = { viewModel.markSelectedRead(true) }) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark selected read")
                        }
                        IconButton(onClick = { viewModel.markSelectedRead(false) }) {
                            Icon(Icons.Rounded.RemoveDone, contentDescription = "Mark selected unread")
                        }
                        IconButton(onClick = viewModel::downloadSelected) {
                            Icon(Icons.Rounded.Download, contentDescription = "Download selected")
                        }
                        IconButton(onClick = viewModel::deleteDownloadedSelected) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove selected downloads")
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = manga?.title ?: "Loading...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("manga_detail_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = viewModel::refreshChapters) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh chapters")
                        }
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier.testTag("chapter_filter_button"),
                        ) {
                            Icon(Icons.Rounded.FilterList, contentDescription = "Filter and sort chapters")
                        }
                    },
                )
            }
        },
        floatingActionButton = {
            if (manga != null && nextUnreadChapter != null && !selectionActive) {
                val started = details.chapters.any { it.read || it.lastPageRead > 0 }
                ExtendedFloatingActionButton(
                    onClick = { onOpenReader(manga.id, nextUnreadChapter.id) },
                    icon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                    text = { Text(if (started) "Resume" else "Start") },
                    modifier = Modifier.testTag("manga_read_fab"),
                )
            }
        },
    ) { innerPadding ->
        if (manga == null || details == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Title unavailable", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            if (state.isRefreshing) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    MangaCoverImage(
                        coverKey = manga.coverKey,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .alpha(0.24f),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background,
                                    ),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        MangaCoverImage(
                            coverKey = manga.coverKey,
                            contentDescription = manga.title,
                            modifier = Modifier
                                .size(width = 112.dp, height = 160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = manga.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            if (manga.author.isNotBlank()) {
                                Text(
                                    text = manga.author,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = manga.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = manga.sourceName,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action strip: Library, Categories, Track, Notes, Reader Mode
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ActionColumnButton(
                        icon = if (manga.inLibrary) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (manga.inLibrary) "In library" else "Add to library",
                        highlighted = manga.inLibrary,
                        testTag = "manga_favorite_button",
                        onClick = viewModel::toggleFavorite,
                    )
                    ActionColumnButton(
                        icon = Icons.Rounded.Label,
                        label = if (details.categoryRefs.isEmpty()) "Categories" else "${details.categoryRefs.size} cats",
                        highlighted = details.categoryRefs.isNotEmpty(),
                        testTag = "manga_categories_button",
                        onClick = { showCategoryDialog = true },
                    )
                    ActionColumnButton(
                        icon = Icons.Rounded.Sync,
                        label = if (state.tracks.isEmpty()) "Tracking" else "${state.tracks.size} tracked",
                        highlighted = state.tracks.isNotEmpty(),
                        testTag = "manga_tracking_button",
                        onClick = { showTrackSheet = true },
                    )
                    Box {
                        ActionColumnButton(
                            icon = Icons.Rounded.MenuBook,
                            label = if (manga.readingMode == ReadingMode.DEFAULT) "Mode" else manga.readingMode.label,
                            highlighted = manga.readingMode != ReadingMode.DEFAULT,
                            testTag = "manga_reading_mode_button",
                            onClick = { showReadingModeMenu = true },
                        )
                        DropdownMenu(
                            expanded = showReadingModeMenu,
                            onDismissRequest = { showReadingModeMenu = false },
                        ) {
                            ReadingMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(mode.label) },
                                    onClick = {
                                        viewModel.setReadingMode(mode)
                                        showReadingModeMenu = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Synopsis + Genres + Notes
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = manga.description.ifBlank { "No synopsis provided." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expandDescription) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { expandDescription = !expandDescription },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandDescription = !expandDescription }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (expandDescription) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expandDescription) "Collapse synopsis" else "Expand synopsis",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }

                    if (manga.genres.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            manga.genres.forEach { genre ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(genre, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showNotesDialog = true }
                            .testTag("manga_notes_card"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Notes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = manga.notes.ifBlank { "Tap to add personal reading notes..." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (manga.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit notes", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Chapter header
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${state.filteredChapters.size} chapter(s)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.filterMode != ChapterFilterMode.ALL) {
                        Text(
                            text = state.filterMode.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            items(state.filteredChapters, key = { it.id }) { chapter ->
                ChapterRow(
                    chapter = chapter,
                    selected = chapter.id in state.selectedChapterIds,
                    selectionMode = selectionActive,
                    onClick = {
                        if (selectionActive) {
                            viewModel.toggleChapterSelection(chapter.id)
                        } else {
                            onOpenReader(manga.id, chapter.id)
                        }
                    },
                    onLongClick = { viewModel.toggleChapterSelection(chapter.id) },
                    onDownloadClick = { viewModel.downloadChapter(chapter) },
                )
            }
        }
    }

    if (showNotesDialog && manga != null) {
        var noteText by remember(manga.notes) { mutableStateOf(manga.notes) }
        AlertDialog(
            onDismissRequest = { showNotesDialog = false },
            title = { Text("Manga Notes") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal notes") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveNotes(noteText)
                    showNotesDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNotesDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showCategoryDialog && details != null) {
        val chosen = remember(details.categoryRefs) {
            mutableStateListOf<Long>().apply { addAll(details.categoryRefs.map { it.categoryId }) }
        }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Set categories") },
            text = {
                Column {
                    state.categories.forEach { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (cat.id in chosen) chosen.remove(cat.id) else chosen.add(cat.id)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = cat.id in chosen,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (cat.id !in chosen) chosen.add(cat.id)
                                    } else {
                                        chosen.remove(cat.id)
                                    }
                                },
                            )
                            Text(cat.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setCategories(chosen.toList())
                    showCategoryDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Filter chapters", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChapterFilterMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.filterMode == mode,
                            onClick = { viewModel.setFilterMode(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }
                HorizontalDivider()
                Text("Sort chapters", style = MaterialTheme.typography.titleMedium)
                ChapterSortMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val nextDesc = if (state.sortMode == mode) !state.sortDescending else true
                                viewModel.setSort(mode, nextDesc)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = state.sortMode == mode,
                            onClick = {
                                val nextDesc = if (state.sortMode == mode) !state.sortDescending else true
                                viewModel.setSort(mode, nextDesc)
                            },
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(mode.label, modifier = Modifier.weight(1f))
                        if (state.sortMode == mode) {
                            Text(
                                text = if (state.sortDescending) "Desc" else "Asc",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showTrackSheet && manga != null) {
        ModalBottomSheet(onDismissRequest = { showTrackSheet = false }) {
            TrackingSheetContent(
                mangaTitle = manga.title,
                totalChapters = details?.chapters?.size ?: 0,
                tracks = state.tracks,
                onUpsertTrack = viewModel::upsertTrack,
                onDeleteTrack = viewModel::deleteTrack,
            )
        }
    }
}

@Composable
private fun ActionColumnButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = tint)
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ChapterRow(
    chapter: ChapterEntity,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDownloadClick: () -> Unit,
) {
    val dateStr = remember(chapter.dateUpload) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(chapter.dateUpload))
    }
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("chapter_row_${chapter.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (chapter.bookmark) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Bookmarked chapter",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 4.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (!chapter.read) FontWeight.Medium else FontWeight.Normal,
                    color = if (chapter.read) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val progressNote = buildString {
                    append(dateStr)
                    if (chapter.scanlator.isNotBlank()) append(" • ${chapter.scanlator}")
                    if (!chapter.read && chapter.lastPageRead > 0) {
                        append(" • Page ${chapter.lastPageRead + 1}")
                    }
                }
                Text(
                    text = progressNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!selectionMode) {
                IconButton(onClick = onDownloadClick) {
                    Icon(
                        imageVector = if (chapter.downloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                        contentDescription = if (chapter.downloaded) "Chapter downloaded" else "Download chapter",
                        tint = if (chapter.downloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrackingSheetContent(
    mangaTitle: String,
    totalChapters: Int,
    tracks: List<TrackEntity>,
    onUpsertTrack: (TrackerService, String, TrackReadingStatus, Float, Int, Float) -> Unit,
    onDeleteTrack: (Long) -> Unit,
) {
    var selectedTracker by remember { mutableStateOf(TrackerService.ANILIST) }
    val existing = tracks.firstOrNull { it.tracker == selectedTracker }
    var status by remember(existing, selectedTracker) {
        mutableStateOf(existing?.status ?: TrackReadingStatus.READING)
    }
    var chapterProgress by remember(existing, selectedTracker) {
        mutableFloatStateOf(existing?.lastChapterRead ?: 1f)
    }
    var score by remember(existing, selectedTracker) {
        mutableFloatStateOf(existing?.score ?: 8f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tracking", style = MaterialTheme.typography.titleLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TrackerService.entries.forEach { service ->
                val isTracked = tracks.any { it.tracker == service }
                FilterChip(
                    selected = selectedTracker == service,
                    onClick = { selectedTracker = service },
                    label = {
                        Text(if (isTracked) "${service.displayName} ✓" else service.displayName)
                    },
                )
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TrackReadingStatus.entries.forEach { st ->
                FilterChip(
                    selected = status == st,
                    onClick = { status = st },
                    label = { Text(st.label) },
                )
            }
        }

        Column {
            Text(
                "Chapters read: ${chapterProgress.toInt()} / ${totalChapters.coerceAtLeast(1)}",
                style = MaterialTheme.typography.labelMedium,
            )
            Slider(
                value = chapterProgress,
                onValueChange = { chapterProgress = it },
                valueRange = 0f..totalChapters.coerceAtLeast(10).toFloat(),
            )
        }

        Column {
            Text("Score: ${score.toInt()} / ${selectedTracker.maxScore}", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = score,
                onValueChange = { score = it },
                valueRange = 0f..selectedTracker.maxScore.toFloat(),
                steps = selectedTracker.maxScore - 1,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (existing != null) {
                OutlinedButton(
                    onClick = { onDeleteTrack(existing.id) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Untrack")
                }
            }
            androidx.compose.material3.Button(
                onClick = {
                    onUpsertTrack(
                        selectedTracker,
                        mangaTitle,
                        status,
                        chapterProgress.toInt().toFloat(),
                        totalChapters,
                        score.toInt().toFloat(),
                    )
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(if (existing != null) "Update" else "Add Tracker")
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
