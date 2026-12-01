package com.akari.reader.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.ReadingStatus
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.viewmodel.ReaderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailScreen(
    mediaId: String,
    readerViewModel: ReaderViewModel,
    availableCategories: List<String> = listOf("Default"),
    onBack: () -> Unit,
    onToggleLibrary: (String, Boolean) -> Unit,
    onOpenChapter: (mediaId: String, chapterId: String, mediaType: MediaType) -> Unit,
) {
    val strings = LocalAkariStrings.current
    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val isLoading by readerViewModel.isLoadingChapters.collectAsStateWithLifecycle()
    val error by readerViewModel.chapterError.collectAsStateWithLifecycle()

    var selectedChapterIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val selectionMode = selectedChapterIds.isNotEmpty()
    var showCategoryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    val tokens = com.akari.reader.ui.theme.LocalAkariDesignTokens.current
    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            com.akari.reader.ui.components.AkariTopBar(
                title = {
                    Text(
                        text = if (selectionMode) "${selectedChapterIds.size} selected" else (media?.title ?: "Details"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    if (selectionMode) {
                        IconButton(onClick = { selectedChapterIds = emptySet() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear selection")
                        }
                    } else {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (selectionMode) {
                        IconButton(onClick = { selectedChapterIds = chapters.map { it.id }.toSet() }) {
                            Icon(Icons.Filled.SelectAll, contentDescription = "Select all")
                        }
                        IconButton(
                            onClick = {
                                readerViewModel.markChaptersRead(selectedChapterIds.toList(), true)
                                selectedChapterIds = emptySet()
                            },
                        ) {
                            Icon(Icons.Filled.DoneAll, contentDescription = "Mark selected read")
                        }
                        IconButton(
                            onClick = {
                                val currentMedia = media ?: return@IconButton
                                val chosen = chapters.filter { it.id in selectedChapterIds }
                                readerViewModel.queueBulkDownloads(currentMedia, chosen)
                                selectedChapterIds = emptySet()
                            },
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = "Download selected")
                        }
                    } else {
                        media?.let { m ->
                            IconButton(onClick = { readerViewModel.toggleFavorite(m.id, !m.isFavorite) }) {
                                Icon(
                                    imageVector = if (m.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = if (m.isFavorite) "Unfavorite" else "Favorite",
                                    tint = if (m.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = { readerViewModel.refreshChapters() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh chapters")
                        }
                    }
                },
            )
        },
    ) { padding ->
        val currentMedia = media
        if (currentMedia == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val totalWords = remember(currentMedia.wordCount, chapters) {
            if (currentMedia.wordCount > 0) {
                currentMedia.wordCount
            } else {
                chapters.sumOf { ch -> ch.textContent.split(Regex("\\s+")).count { it.isNotBlank() } }
            }
        }
        val estMinutes = remember(totalWords, chapters) {
            val fromChapters = chapters.sumOf { it.estimatedReadMinutes }
            if (fromChapters > 0) fromChapters else (totalWords / 220).coerceAtLeast(if (totalWords > 0) 1 else 0)
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 100.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (currentMedia.coverUrl.isNotBlank()) {
                        AsyncImage(
                            model = currentMedia.coverUrl,
                            contentDescription = currentMedia.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(116.dp, 168.dp)
                                .clip(MaterialTheme.shapes.medium),
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = currentMedia.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${currentMedia.author} • ${currentMedia.sourceName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (currentMedia.mediaType == MediaType.NOVEL && totalWords > 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(onClick = {}, label = { Text("$totalWords words") })
                                AssistChip(onClick = {}, label = { Text("~${estMinutes}m read") })
                            }
                        }
                        Text(
                            text = currentMedia.synopsis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (currentMedia.inLibrary) {
                        OutlinedButton(
                            onClick = { onToggleLibrary(currentMedia.id, false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_library_button"),
                        ) {
                            Icon(Icons.Filled.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.inLibrary)
                        }
                    } else {
                        Button(
                            onClick = { onToggleLibrary(currentMedia.id, true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_library_button"),
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.addToLibrary)
                        }
                    }

                    val resumeChapter = chapters.firstOrNull { !it.isRead } ?: chapters.firstOrNull()
                    if (resumeChapter != null) {
                        Button(
                            onClick = {
                                onOpenChapter(currentMedia.id, resumeChapter.id, currentMedia.mediaType)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_reading_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(if (currentMedia.mediaType == MediaType.ANIME) "Watch" else "Read")
                        }
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    AssistChip(
                        onClick = { showCategoryDialog = true },
                        leadingIcon = { Icon(Icons.Filled.Category, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(currentMedia.categoriesCsv.ifBlank { currentMedia.category }) },
                    )
                    val activeStatus = runCatching { ReadingStatus.valueOf(currentMedia.readingStatus) }
                        .getOrDefault(ReadingStatus.UNSET)
                    ReadingStatus.entries.forEach { st ->
                        FilterChip(
                            selected = activeStatus == st,
                            onClick = { readerViewModel.updateReadingStatus(currentMedia.id, st) },
                            label = { Text(st.label) },
                        )
                    }
                }
            }

            if (currentMedia.mediaType == MediaType.ANIME &&
                currentMedia.sourceId.contains("anilist", ignoreCase = true) &&
                chapters.none { it.videoStreamUrl.isNotBlank() }
            ) {
                item {
                    com.akari.reader.ui.components.AkariSquareCard(
                        containerColor = tokens.colors.secondarySurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "AniList catalog entry: episode list is ready for watch tracking. Open any episode to" +
                                "attach a local file, Google Drive video, or HTTPS stream.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${strings.chaptersAndEpisodes} (${chapters.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (chapters.isNotEmpty() && !selectionMode) {
                        OutlinedButton(onClick = { selectedChapterIds = chapters.map { it.id }.toSet() }) {
                            Icon(Icons.Filled.SelectAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Select")
                        }
                    }
                }
            }

            if (isLoading && chapters.isEmpty()) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (error != null) {
                item {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            items(chapters, key = { it.id }) { chapter ->
                val isSelected = chapter.id in selectedChapterIds
                ChapterRow(
                    chapter = chapter,
                    mediaType = currentMedia.mediaType,
                    selectionMode = selectionMode,
                    isSelected = isSelected,
                    onClick = {
                        if (selectionMode) {
                            selectedChapterIds = if (isSelected) selectedChapterIds - chapter.id else selectedChapterIds + chapter.id
                        } else {
                            onOpenChapter(currentMedia.id, chapter.id, currentMedia.mediaType)
                        }
                    },
                    onToggleSelect = {
                        selectedChapterIds = if (isSelected) selectedChapterIds - chapter.id else selectedChapterIds + chapter.id
                    },
                    onToggleRead = {
                        readerViewModel.markChaptersRead(listOf(chapter.id), !chapter.isRead)
                    },
                    onDownload = { readerViewModel.queueDownload(currentMedia, chapter) },
                )
            }
        }
    }

    if (showCategoryDialog && media != null) {
        val currentMedia = media!!
        val initialSet = currentMedia.categoriesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
        var chosen by remember(currentMedia.categoriesCsv) { mutableStateOf(initialSet) }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Assign Categories") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableCategories.distinct().forEach { cat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    chosen = if (cat in chosen) chosen - cat else chosen + cat
                                },
                        ) {
                            Checkbox(
                                checked = cat in chosen,
                                onCheckedChange = {
                                    chosen = if (cat in chosen) chosen - cat else chosen + cat
                                },
                            )
                            Text(cat)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        readerViewModel.updateMediaCategories(currentMedia.id, chosen.toList().ifEmpty { listOf("Default") })
                        showCategoryDialog = false
                    },
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCategoryDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ChapterRow(
    chapter: ChapterEntity,
    mediaType: MediaType,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onToggleRead: () -> Unit,
    onDownload: () -> Unit,
) {
    val tokens = com.akari.reader.ui.theme.LocalAkariDesignTokens.current
    com.akari.reader.ui.components.AkariSquareCard(
        containerColor = if (isSelected) tokens.colors.selectionColor else tokens.colors.cardBackground,
        borderColor = if (isSelected) tokens.colors.primaryAccent else tokens.colors.borderColor,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_row_${chapter.id}"),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (chapter.isRead) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val metaText = buildString {
                    append(if (chapter.isRead) "Read" else "Unread")
                    if (mediaType == MediaType.NOVEL && chapter.estimatedReadMinutes > 0) {
                        append(" • ~${chapter.estimatedReadMinutes}m")
                    }
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!selectionMode) {
                IconButton(onClick = onToggleRead) {
                    Icon(
                        imageVector = Icons.Filled.DoneAll,
                        contentDescription = if (chapter.isRead) "Mark unread" else "Mark read",
                        tint = if (chapter.isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDownload) {
                    Icon(
                        imageVector = if (chapter.isDownloaded) Icons.Filled.CheckCircle else Icons.Filled.Download,
                        contentDescription = if (chapter.isDownloaded) "Downloaded" else "Download",
                        tint = if (chapter.isDownloaded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}
