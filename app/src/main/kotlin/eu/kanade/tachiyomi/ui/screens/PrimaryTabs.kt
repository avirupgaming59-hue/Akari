package eu.kanade.tachiyomi.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.SafStorageHelper
import akari.core.database.BookmarkRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.SettingsRepository
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariHeroBanner
import akari.core.designsystem.AkariStatusPill
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import eu.kanade.tachiyomi.R
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun HomeTab(
    libraryRepository: LibraryRepository,
    historyRepository: HistoryRepository,
    bookmarkRepository: BookmarkRepository,
    settingsRepository: SettingsRepository,
    onOpenReader: (entryId: String, chapterId: String, mediaType: MediaType) -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    onOpenBackup: () -> Unit,
) {
    val entries by libraryRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val history by historyRepository.observeRecent().collectAsStateWithLifecycle(emptyList())
    val bookmarks by bookmarkRepository.observeBookmarks().collectAsStateWithLifecycle(emptyList())
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)

    val mangaCount = entries.count { it.mediaType == MediaType.MANGA }
    val novelCount = entries.count { it.mediaType == MediaType.NOVEL }
    val animeCount = entries.count { it.mediaType == MediaType.ANIME }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AkariHeroBanner(
                title = "AKARI Universal Media & Web Ecosystem",
                subtitle = "Local-first Manga, Novels, Anime, Web Intelligence, Sandboxed Extensions, and Hybrid AI — zero forced accounts.",
                badge = "${settings?.authMode?.name ?: "LOCAL_ONLY"} · ${entries.size} Library Items",
                badgeIcon = Icons.Default.Shield,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AssistChip(
                    onClick = onOpenBrowser,
                    leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) },
                    label = { Text("Browser & DOM") },
                    modifier = Modifier.testTag("home_chip_browser"),
                )
                AssistChip(
                    onClick = onOpenAiWorkspace,
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                    label = { Text("AI Workspace") },
                    modifier = Modifier.testTag("home_chip_ai"),
                )
                AssistChip(
                    onClick = onOpenBackup,
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
                    label = { Text("Encrypted Backup") },
                    modifier = Modifier.testTag("home_chip_backup"),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatCard(title = "Manga", count = mangaCount, icon = Icons.Default.MenuBook, modifier = Modifier.weight(1f))
                StatCard(title = "Novels", count = novelCount, icon = Icons.Default.Book, modifier = Modifier.weight(1f))
                StatCard(title = "Anime", count = animeCount, icon = Icons.Default.Movie, modifier = Modifier.weight(1f))
            }
        }

        item {
            Text("Continue Reading & Watching", style = MaterialTheme.typography.titleLarge)
        }

        if (history.isEmpty()) {
            item {
                AkariEmptyState(
                    icon = Icons.Default.PlayArrow,
                    title = "No Recent Activity Yet",
                    message = "Open Manga, Novels, or Anime tabs to import local .CBZ/.EPUB/.TXT/.MP4 files via SAF or create a local entry.",
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    history.take(8).forEach { item ->
                        val type = runCatching { MediaType.valueOf(item.mediaType) }.getOrDefault(MediaType.MANGA)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onOpenReader(item.libraryEntryId, item.chapterId, type) },
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                AkariStatusPill(label = type.name, icon = Icons.Default.PlayArrow)
                                Text(item.mediaTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.chapterTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (bookmarks.isNotEmpty()) {
            item {
                Text("Bookmarked Chapters (${bookmarks.size})", style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    bookmarks.take(6).forEach { bm ->
                        AssistChip(
                            onClick = {
                                val parent = entries.firstOrNull { it.id == bm.libraryEntryId }
                                onOpenReader(bm.libraryEntryId, bm.id, parent?.mediaType ?: MediaType.MANGA)
                            },
                            leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                            label = { Text(bm.title) },
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(64.dp)) }
    }
}

@Composable
private fun StatCard(
    title: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Text(count.toString(), style = MaterialTheme.typography.headlineSmall)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaLibraryTab(
    mediaType: MediaType,
    libraryRepository: LibraryRepository,
    progressRepository: ReadingProgressRepository,
    onOpenReader: (entryId: String, chapterId: String, mediaType: MediaType) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val items by libraryRepository.observeByType(mediaType).collectAsStateWithLifecycle(emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<LibraryEntry?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val safDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            SafStorageHelper.persistReadWritePermission(context, uri, includeWrite = false)
            val info = SafStorageHelper.inspectDocument(context, uri)
            val cleanTitle = info.displayName.substringBeforeLast('.').ifBlank { info.displayName }
            val entryId = UUID.randomUUID().toString()
            val chapterId = UUID.randomUUID().toString()
            val entry = LibraryEntry(
                id = entryId,
                mediaType = mediaType,
                title = cleanTitle,
                author = "Local SAF Import",
                description = "Imported via Android Storage Access Framework (${info.mimeType}).",
                localSafUri = uri.toString(),
            )
            val chapter = ChapterOrEpisode(
                id = chapterId,
                libraryEntryId = entryId,
                title = if (mediaType == MediaType.ANIME) "Episode 1 — ${info.displayName}" else "Chapter 1 — ${info.displayName}",
                number = 1f,
                localSafUri = uri.toString(),
                isDownloadedOffline = true,
            )
            scope.launch {
                val saved = libraryRepository.upsertDeduped(entry, listOf(chapter))
                selectedEntry = saved
            }
        }
    }

    val filtered = items.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.author.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Filter ${mediaType.name.lowercase()} library…") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("library_search_${mediaType.name.lowercase()}"),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val mimeFilter = when (mediaType) {
                        MediaType.MANGA -> arrayOf("application/zip", "application/vnd.comicbook+zip", "application/octet-stream", "*/*")
                        MediaType.NOVEL -> arrayOf("application/epub+zip", "text/plain", "*/*")
                        MediaType.ANIME -> arrayOf("video/*", "*/*")
                    }
                    safDocumentLauncher.launch(mimeFilter)
                },
                modifier = Modifier.weight(1f).testTag("saf_import_${mediaType.name.lowercase()}"),
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Text(" ${stringResource(R.string.action_import_saf)}")
            }
            FilledTonalButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("create_entry_${mediaType.name.lowercase()}"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" New")
            }
        }

        if (filtered.isEmpty()) {
            AkariEmptyState(
                icon = when (mediaType) {
                    MediaType.MANGA -> Icons.Default.MenuBook
                    MediaType.NOVEL -> Icons.Default.Book
                    MediaType.ANIME -> Icons.Default.Movie
                },
                title = "Your ${mediaType.name.lowercase().replaceFirstChar { it.uppercase() }} Shelf is Empty",
                message = "Import a .CBZ, .EPUB, .TXT, or video file via SAF, or tap New to create an offline series entry.",
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { entry ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedEntry = entry }
                            .testTag("library_card_${entry.id}"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = entry.author.ifBlank { "Local Shelf" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            AkariStatusPill(
                                label = if (entry.localSafUri != null) "SAF Linked" else "Local Shelf",
                                icon = Icons.Default.CheckCircle,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var titleInput by remember { mutableStateOf("") }
        var authorInput by remember { mutableStateOf("") }
        var streamUrlInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Local ${mediaType.name.lowercase().replaceFirstChar { it.uppercase() }}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_entry_title_input"),
                    )
                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        label = { Text("Author / Studio (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (mediaType == MediaType.ANIME) {
                        OutlinedTextField(
                            value = streamUrlInput,
                            onValueChange = { streamUrlInput = it },
                            label = { Text("HTTPS Stream URL (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = titleInput.isNotBlank(),
                    onClick = {
                        val entryId = UUID.randomUUID().toString()
                        val entry = LibraryEntry(
                            id = entryId,
                            mediaType = mediaType,
                            title = titleInput.trim(),
                            author = authorInput.trim().ifBlank { "Independent" },
                            sourceUrl = streamUrlInput.trim().takeIf { it.isNotBlank() },
                        )
                        val chapters = (1..3).map { idx ->
                            ChapterOrEpisode(
                                id = UUID.randomUUID().toString(),
                                libraryEntryId = entryId,
                                title = if (mediaType == MediaType.ANIME) "Episode $idx" else "Chapter $idx",
                                number = idx.toFloat(),
                                url = streamUrlInput.trim().takeIf { it.isNotBlank() },
                                totalPages = 8,
                            )
                        }
                        scope.launch {
                            libraryRepository.upsertDeduped(entry, chapters)
                            showCreateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_create_entry_btn"),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }

    val currentDetail = selectedEntry
    if (currentDetail != null) {
        val chapters by progressRepository.observeChapters(currentDetail.id).collectAsStateWithLifecycle(emptyList())
        ModalBottomSheet(onDismissRequest = { selectedEntry = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentDetail.title, style = MaterialTheme.typography.titleLarge)
                        Text(currentDetail.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                libraryRepository.deleteEntry(currentDetail.id)
                                selectedEntry = null
                            }
                        },
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Series")
                    }
                }

                Text("Chapters / Episodes (${chapters.size})", style = MaterialTheme.typography.titleMedium)
                chapters.forEach { ch ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedEntry = null
                            onOpenReader(currentDetail.id, ch.id, currentDetail.mediaType)
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.title, style = MaterialTheme.typography.titleSmall)
                                val subtitle = when {
                                    ch.isRead -> "Completed"
                                    ch.lastPageIndex > 0 -> "Resume page ${ch.lastPageIndex + 1}"
                                    ch.playbackPositionMs > 0L -> "Resume ${ch.playbackPositionMs / 1000}s"
                                    else -> "Tap to open"
                                }
                                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (ch.isBookmarked) {
                                Icon(Icons.Default.Bookmark, contentDescription = "Bookmarked", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
