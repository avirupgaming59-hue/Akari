package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveDone
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.Chapter
import com.example.model.ChapterSortMode
import com.example.ui.components.MangaCoverImage
import com.example.ui.components.formatRelativeDate
import com.example.ui.viewmodel.MangaDetailViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun MangaDetailScreen(
    viewModel: MangaDetailViewModel,
    onBack: () -> Unit,
    onOpenReader: (Long, Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    var descriptionExpanded by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showTrackerDialog by remember { mutableStateOf(false) }

    val manga = state.manga
    val selectionMode = state.selectedChapterIds.isNotEmpty()

    if (manga == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (selectionMode) {
                TopAppBar(
                    title = { Text("${state.selectedChapterIds.size} selected") },
                    navigationIcon = {
                        IconButton(onClick = viewModel::clearChapterSelection) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = viewModel::selectAllChapters) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all chapters")
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = { Text(manga.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("manga_detail_back")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::refreshChapters,
                            modifier = Modifier.testTag("manga_detail_refresh"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                        }
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier.testTag("manga_detail_filter"),
                        ) {
                            Icon(Icons.Rounded.FilterList, contentDescription = stringResource(R.string.action_filter))
                        }
                        IconButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${manga.title} — ${manga.url}")
                                }
                                context.startActivity(Intent.createChooser(intent, manga.title))
                            },
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    ),
                )
            }
        },
        floatingActionButton = {
            if (!selectionMode && state.chapters.isNotEmpty()) {
                val hasProgress = state.chapters.any { it.lastPageRead > 0 || it.read }
                ExtendedFloatingActionButton(
                    onClick = {
                        scope.launch {
                            val chId = viewModel.getResumeChapterId() ?: state.chapters.last().id
                            onOpenReader(manga.id, chId)
                        }
                    },
                    modifier = Modifier.testTag("manga_detail_start_reading"),
                    icon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                    text = {
                        val isVideo = manga.mediaType == com.example.model.MediaType.ANIME ||
                            manga.mediaType == com.example.model.MediaType.VIDEO
                        Text(
                            when {
                                isVideo && hasProgress -> "Continue episode"
                                isVideo -> "Watch episode"
                                hasProgress -> stringResource(R.string.action_continue_reading)
                                else -> stringResource(R.string.action_start_reading)
                            },
                        )
                    },
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = selectionMode) {
                Surface(tonalElevation = 6.dp, shadowElevation = 8.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(onClick = { viewModel.markSelectedRead(true) }) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark read")
                        }
                        IconButton(onClick = { viewModel.markSelectedRead(false) }) {
                            Icon(Icons.Rounded.RemoveDone, contentDescription = "Mark unread")
                        }
                        IconButton(onClick = { viewModel.bookmarkSelected(true) }) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = "Bookmark")
                        }
                        IconButton(onClick = viewModel::downloadSelected) {
                            Icon(Icons.Rounded.Download, contentDescription = "Download")
                        }
                        IconButton(onClick = viewModel::deleteSelectedDownloads) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete download")
                        }
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            if (state.isRefreshing) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            // Hero Header
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    MangaCoverImage(
                        coverUrl = manga.coverUrl,
                        localCoverKey = manga.localCoverKey,
                        contentDescription = manga.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .alpha(0.24f),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.surface,
                                    ),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        MangaCoverImage(
                            coverUrl = manga.coverUrl,
                            localCoverKey = manga.localCoverKey,
                            contentDescription = manga.title,
                            modifier = Modifier
                                .width(116.dp)
                                .aspectRatio(0.68f),
                            shape = MaterialTheme.shapes.medium,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = manga.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (manga.author.isNotBlank()) {
                                Text(
                                    text = manga.author,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${manga.mediaType.label} • ${manga.status.label} • ${manga.sourceName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Action Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (manga.inLibrary) {
                        Button(
                            onClick = viewModel::toggleFavorite,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manga_detail_favorite_button"),
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("In Library")
                        }
                    } else {
                        OutlinedButton(
                            onClick = viewModel::toggleFavorite,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manga_detail_favorite_button"),
                        ) {
                            Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add to Library")
                        }
                    }
                    OutlinedButton(
                        onClick = { showTrackerDialog = true },
                        modifier = Modifier.testTag("manga_detail_tracker_button"),
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.tracks.isEmpty()) "Track" else "${state.tracks.size}")
                    }
                    IconButton(
                        onClick = { showCategoryDialog = true },
                        modifier = Modifier.testTag("manga_detail_category_button"),
                    ) {
                        Icon(Icons.Rounded.Label, contentDescription = "Categories")
                    }
                    IconButton(
                        onClick = { showNotesDialog = true },
                        modifier = Modifier.testTag("manga_detail_notes_button"),
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = "Notes")
                    }
                }
            }

            // Description & Genres
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (manga.description.isNotBlank()) {
                        Text(
                            text = manga.description,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = if (descriptionExpanded) 20 else 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        TextButton(
                            onClick = { descriptionExpanded = !descriptionExpanded },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(
                                imageVector = if (descriptionExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                            )
                            Text(if (descriptionExpanded) "Less" else "More")
                        }
                    }

                    if (manga.notes.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Note: ${manga.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    if (manga.genres.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            manga.genres.forEach { genre ->
                                AssistChip(onClick = {}, label = { Text(genre) })
                            }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            // Chapter header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${state.chapters.size} chapter(s)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${state.chapters.count { !it.read }} unread",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Chapters
            items(state.chapters, key = { it.id }) { chapter ->
                val isSelected = chapter.id in state.selectedChapterIds
                ChapterRow(
                    chapter = chapter,
                    selected = isSelected,
                    onClick = {
                        if (selectionMode) {
                            viewModel.toggleChapterSelection(chapter.id)
                        } else {
                            onOpenReader(manga.id, chapter.id)
                        }
                    },
                    onLongClick = { viewModel.toggleChapterSelection(chapter.id) },
                    onDownloadClick = { viewModel.downloadSingleChapter(chapter) },
                )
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
                Text("Filter chapters", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.filterUnreadOnly,
                        onClick = {
                            viewModel.setChapterFilters(
                                !state.filterUnreadOnly,
                                state.filterBookmarkedOnly,
                                state.filterDownloadedOnly,
                            )
                        },
                        label = { Text("Unread") },
                    )
                    FilterChip(
                        selected = state.filterBookmarkedOnly,
                        onClick = {
                            viewModel.setChapterFilters(
                                state.filterUnreadOnly,
                                !state.filterBookmarkedOnly,
                                state.filterDownloadedOnly,
                            )
                        },
                        label = { Text("Bookmarked") },
                    )
                    FilterChip(
                        selected = state.filterDownloadedOnly,
                        onClick = {
                            viewModel.setChapterFilters(
                                state.filterUnreadOnly,
                                state.filterBookmarkedOnly,
                                !state.filterDownloadedOnly,
                            )
                        },
                        label = { Text("Downloaded") },
                    )
                }

                Text("Sort chapters", style = MaterialTheme.typography.titleMedium)
                ChapterSortMode.entries.forEach { mode ->
                    val active = state.sortMode == mode
                    Surface(
                        onClick = {
                            val nextDesc = if (active) !state.sortDescending else true
                            viewModel.setChapterSort(mode, nextDesc)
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
                        ) {
                            Text(mode.label)
                            if (active) {
                                Text(
                                    if (state.sortDescending) "Desc" else "Asc",
                                    color = MaterialTheme.colorScheme.primary,
                                )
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
            title = { Text("Assign categories") },
            text = {
                Column {
                    state.categories.forEach { cat ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                        viewModel.assignCategories(checkedIds.toList())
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

    if (showNotesDialog) {
        var noteText by remember(manga.notes) { mutableStateOf(manga.notes) }
        AlertDialog(
            onDismissRequest = { showNotesDialog = false },
            title = { Text("Manga notes") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal reading notes") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateNotes(noteText)
                        showNotesDialog = false
                    },
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showNotesDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showTrackerDialog) {
        var selectedTracker by remember { mutableStateOf("AniList") }
        var status by remember { mutableStateOf("Reading") }
        var chapterRead by remember { mutableDoubleStateOf(1.0) }
        var score by remember { mutableIntStateOf(8) }
        val trackers = listOf("AniList", "MyAnimeList", "MangaUpdates", "Kitsu", "MangaBaka")

        AlertDialog(
            onDismissRequest = { showTrackerDialog = false },
            title = { Text("Reading trackers") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.tracks.isNotEmpty()) {
                        state.tracks.forEach { tr ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(tr.trackerName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${tr.status} • Ch. ${tr.lastChapterRead.toInt()} • Score ${tr.score}/10",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteTrack(tr.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove tracker")
                                    }
                                }
                            }
                        }
                    }
                    Text("Log progress", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        trackers.forEach { name ->
                            FilterChip(
                                selected = selectedTracker == name,
                                onClick = { selectedTracker = name },
                                label = { Text(name) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Reading", "Completed", "Plan to Read").forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st) },
                            )
                        }
                    }
                    Text("Last chapter read: ${chapterRead.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = chapterRead.toFloat(),
                        onValueChange = { chapterRead = it.toDouble() },
                        valueRange = 0f..state.chapters.size.coerceAtLeast(1).toFloat(),
                    )
                    Text("Score: $score / 10", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = score.toFloat(),
                        onValueChange = { score = it.toInt() },
                        valueRange = 1f..10f,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.upsertTrack(selectedTracker, status, chapterRead, score)
                        showTrackerDialog = false
                    },
                ) { Text("Update tracker") }
            },
            dismissButton = {
                TextButton(onClick = { showTrackerDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChapterRow(
    chapter: Chapter,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDownloadClick: () -> Unit,
) {
    Surface(
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            Color.Transparent
        },
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("chapter_item_${chapter.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (chapter.bookmark) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "Bookmarked",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = chapter.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (chapter.read) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (chapter.read) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val progressText = if (!chapter.read && chapter.lastPageRead > 0) {
                    " • Page ${chapter.lastPageRead + 1}/${chapter.totalPages}"
                } else {
                    ""
                }
                Text(
                    text = "${formatRelativeDate(chapter.uploadedAt)} • ${chapter.scanlator}$progressText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (chapter.downloaded) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Downloaded",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                IconButton(onClick = onDownloadClick) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Download chapter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
