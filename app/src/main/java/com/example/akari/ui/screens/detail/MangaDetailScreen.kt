package com.example.akari.ui.screens.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.data.model.DownloadStatus
import com.example.akari.data.model.MangaStatus
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.components.MangaCoverImage
import com.example.akari.ui.screens.ai.EInkCard
import com.example.akari.ui.screens.ai.EInkOutlinedButton
import com.example.akari.ui.screens.ai.EInkSectionHeader
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MangaDetailScreen(
    repository: AkariRepository,
    mangaId: Long,
    onBack: () -> Unit,
    onOpenReader: (Long, Long) -> Unit,
    onOpenAiAssist: (specialistId: String, mangaId: Long, prompt: String) -> Unit,
) {
    val manga by repository.observeManga(mangaId).collectAsStateWithLifecycle(initialValue = null)
    val chapters by repository.observeChapters(mangaId).collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    val currentManga = manga
    var notesDraft by rememberSaveable(currentManga?.id) { mutableStateOf(currentManga?.notes.orEmpty()) }

    LaunchedEffect(currentManga?.notes) {
        if (currentManga != null && notesDraft.isEmpty() && currentManga.notes.isNotEmpty()) {
            notesDraft = currentManga.notes
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(currentManga?.title ?: "Details", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {
                    IconButton(onClick = { scope.launch { repository.toggleChapterSort(mangaId) } }) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Sort chapters")
                    }
                    IconButton(onClick = { scope.launch { repository.refreshMangaChapters(mangaId) } }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh chapters")
                    }
                },
            )
        },
    ) { padding ->
        if (currentManga == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Series not found")
            }
            return@Scaffold
        }

        val orderedChapters = if (currentManga.sortDescending) {
            chapters.sortedByDescending { it.chapterNumber }
        } else {
            chapters.sortedBy { it.chapterNumber }
        }
        val resumeChapter = orderedChapters.lastOrNull { !it.read } ?: orderedChapters.firstOrNull()

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    MangaCoverImage(manga = currentManga, modifier = Modifier.width(104.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(currentManga.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(currentManga.author.ifBlank { "Unknown author" }, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${MangaStatus.fromCode(currentManga.status).label} • ${currentManga.sourceName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { scope.launch { repository.toggleFavorite(mangaId) } },
                                modifier = Modifier.testTag("detail_favorite_button"),
                            ) {
                                Icon(
                                    if (currentManga.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite",
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (currentManga.favorite) "In Library" else "Add")
                            }
                            if (resumeChapter != null) {
                                Button(
                                    onClick = { onOpenReader(mangaId, resumeChapter.id) },
                                    modifier = Modifier.testTag("detail_read_button"),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Read")
                                }
                            }
                        }
                    }
                }
            }

            if (currentManga.description.isNotBlank()) {
                item {
                    Text(currentManga.description, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (currentManga.genres.isNotEmpty()) {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        currentManga.genres.forEach { genre ->
                            AssistChip(onClick = {}, label = { Text(genre) })
                        }
                    }
                }
            }

            // Contextual AI Assist (E-Ink square card, zero voice AI)
            item {
                EInkCard {
                    EInkSectionHeader(
                        title = "AKARI AI Companion",
                        subtitle = "Spoiler-safe analysis, glossary translation, and anime/reading sync",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        EInkOutlinedButton(
                            text = "Manga Recap",
                            onClick = {
                                onOpenAiAssist(
                                    AiSpecialistId.MANGA.id,
                                    mangaId,
                                    "Summarize ${currentManga.title} safely up to my current reading progress.",
                                )
                            },
                            modifier = Modifier.weight(1f).testTag("detail_ai_recap_button"),
                        )
                        EInkOutlinedButton(
                            text = "Translate / Glossary",
                            onClick = {
                                onOpenAiAssist(
                                    AiSpecialistId.TRANSLATION.id,
                                    mangaId,
                                    "Review terms and synopsis for ${currentManga.title}: ${currentManga.description.take(160)}",
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Reader Notes
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        label = { Text("Personal notes (indexed by RAG)") },
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { scope.launch { repository.updateMangaNotes(mangaId, notesDraft) } }) {
                        Text("Save")
                    }
                }
            }

            item {
                Text("${orderedChapters.size} Chapters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(orderedChapters, key = { it.id }) { chapter ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenReader(mangaId, chapter.id) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).alpha(if (chapter.read) 0.55f else 1f)) {
                        Text(chapter.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            buildString {
                                if (chapter.scanlator.isNotBlank()) append("${chapter.scanlator} • ")
                                append("Page ${chapter.lastPageRead + 1}/${chapter.totalPages.coerceAtLeast(1)}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { scope.launch { repository.setChaptersBookmarked(listOf(chapter.id), !chapter.bookmark) } }) {
                        Icon(
                            if (chapter.bookmark) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark chapter",
                        )
                    }
                    IconButton(
                        onClick = {
                            if (chapter.downloadStatus != DownloadStatus.DOWNLOADED.code) {
                                repository.enqueueDownload(chapter)
                            }
                        },
                    ) {
                        Icon(
                            if (chapter.downloadStatus == DownloadStatus.DOWNLOADED.code) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = "Download chapter",
                        )
                    }
                }
            }
        }
    }
}
