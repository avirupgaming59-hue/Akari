package eu.kanade.tachiyomi.ui.screens

import akari.core.database.BookmarkRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.SettingsRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariHeroBanner
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.SquareShape
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.feature.extensionbuilder.ExtensionRuntimeManager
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        item {
            AkariHeroBanner(
                title = "AKARI Media & Web Hub",
                subtitle = "Local-first Manga, Novels, Anime, Extensions & Hybrid AI.",
                badge = "${settings?.authMode?.name ?: "LOCAL_ONLY"} · ${entries.size} Items",
                badgeIcon = Icons.Default.Shield,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AssistChip(
                    onClick = onOpenBrowser,
                    leadingIcon = {
                        Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text("Browser & DOM", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp).testTag("home_chip_browser"),
                )
                AssistChip(
                    onClick = onOpenAiWorkspace,
                    leadingIcon = {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text("AI Workspace", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp).testTag("home_chip_ai"),
                )
                AssistChip(
                    onClick = onOpenBackup,
                    leadingIcon = {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text("Encrypted Backup", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp).testTag("home_chip_backup"),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatCard(
                    title = "Manga",
                    count = mangaCount,
                    icon = Icons.Default.MenuBook,
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    title = "Novels",
                    count = novelCount,
                    icon = Icons.Default.Book,
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    title = "Anime",
                    count = animeCount,
                    icon = Icons.Default.Movie,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Text("Continue", style = MaterialTheme.typography.titleSmall)
        }

        if (history.isEmpty()) {
            item {
                AkariEmptyState(
                    icon = Icons.Default.PlayArrow,
                    title = "No Recent Activity",
                    message = "Open Manga, Novels, or Anime and tap Add (+) to browse extensions or import files.",
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    history.take(8).forEach { item ->
                        val type = runCatching { MediaType.valueOf(item.mediaType) }.getOrDefault(MediaType.MANGA)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                            modifier = Modifier
                                .width(184.dp)
                                .clickable { onOpenReader(item.libraryEntryId, item.chapterId, type) },
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                AkariStatusPill(label = type.name, icon = Icons.Default.PlayArrow)
                                Text(
                                    item.mediaTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    item.chapterTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (bookmarks.isNotEmpty()) {
            item {
                Text("Bookmarked Chapters (${bookmarks.size})", style = MaterialTheme.typography.titleSmall)
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    bookmarks.take(6).forEach { bm ->
                        AssistChip(
                            onClick = {
                                val parent = entries.firstOrNull { it.id == bm.libraryEntryId }
                                onOpenReader(bm.libraryEntryId, bm.id, parent?.mediaType ?: MediaType.MANGA)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                            },
                            label = { Text(bm.title, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(28.dp),
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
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
        Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(
                icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
            Text(count.toString(), style = MaterialTheme.typography.titleLarge)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaLibraryTab(
    mediaType: MediaType,
    libraryRepository: LibraryRepository,
    progressRepository: ReadingProgressRepository,
    runtimeManager: ExtensionRuntimeManager,
    onOpenReader: (entryId: String, chapterId: String, mediaType: MediaType) -> Unit,
    onSelectExtension: (ExtensionManifest) -> Unit,
    onOpenEcosystemManager: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
    onOpenUniversalCatalog: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val items by libraryRepository.observeByType(mediaType).collectAsStateWithLifecycle(emptyList())
    val compatibleExtCount by runtimeManager.extensionRepository.observeByMediaType(mediaType)
        .collectAsStateWithLifecycle(emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<LibraryEntry?>(null) }
    var showUnifiedAddSheet by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = items.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) ||
            it.author.contains(searchQuery, ignoreCase = true)
    }

    val mediaLabel = mediaType.name.lowercase().replaceFirstChar { it.uppercase() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text("Filter ${mediaType.name.lowercase()} library…", style = MaterialTheme.typography.bodySmall)
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(17.dp)) },
            textStyle = MaterialTheme.typography.bodySmall,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("library_search_${mediaType.name.lowercase()}"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AkariCompactButton(
                onClick = { showUnifiedAddSheet = true },
                modifier = Modifier.weight(1f).testTag("add_media_btn_${mediaType.name.lowercase()}"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add $mediaLabel", modifier = Modifier.size(15.dp))
                Text(" Add $mediaLabel", style = MaterialTheme.typography.labelMedium)
            }
            AkariCompactTonalButton(
                onClick = onOpenEcosystemManager,
                modifier = Modifier.testTag("quick_eco_${mediaType.name.lowercase()}"),
            ) {
                Icon(Icons.Default.Extension, contentDescription = "Sources", modifier = Modifier.size(15.dp))
                Text(" Sources (${compatibleExtCount.size})", style = MaterialTheme.typography.labelMedium)
            }
            if (mediaType == MediaType.MANGA) {
                AkariCompactTonalButton(
                    onClick = onOpenUniversalCatalog,
                    modifier = Modifier.testTag("quick_universal_catalog"),
                ) {
                    Icon(Icons.Default.Public, contentDescription = "Universal Catalog", modifier = Modifier.size(15.dp))
                    Text(" Catalog", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (filtered.isEmpty()) {
            AkariEmptyState(
                icon = when (mediaType) {
                    MediaType.MANGA -> Icons.Default.MenuBook
                    MediaType.NOVEL -> Icons.Default.Book
                    MediaType.ANIME -> Icons.Default.Movie
                },
                title = "Empty $mediaLabel Shelf",
                message = "Tap Add $mediaLabel to browse extensions or import files.",
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { entry ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedEntry = entry }
                            .testTag("library_card_${entry.id}"),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                entry.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.author.ifBlank { "Local Shelf" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            AkariStatusPill(
                                label = when {
                                    entry.localSafUri != null -> "SAF Linked"
                                    entry.sourceId != null -> "Extension Source"
                                    else -> "Local Shelf"
                                },
                                icon = Icons.Default.CheckCircle,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUnifiedAddSheet) {
        UnifiedAddMediaSheet(
            mediaType = mediaType,
            runtimeManager = runtimeManager,
            libraryRepository = libraryRepository,
            onDismiss = { showUnifiedAddSheet = false },
            onSelectExtension = onSelectExtension,
            onOpenEcosystemManager = onOpenEcosystemManager,
            onOpenExtensionManager = onOpenExtensionManager,
            onOpenRuntimeManager = onOpenRuntimeManager,
            onCreateOfflineShelf = { showCreateDialog = true },
            onMediaImported = { imported -> selectedEntry = imported },
        )
    }

    if (showCreateDialog) {
        var titleInput by remember { mutableStateOf("") }
        var authorInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            shape = SquareShape,
            title = { Text("Create Local $mediaLabel") },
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
                }
            },
            confirmButton = {
                AkariCompactButton(
                    enabled = titleInput.isNotBlank(),
                    onClick = {
                        val entryId = UUID.randomUUID().toString()
                        val entry = LibraryEntry(
                            id = entryId,
                            mediaType = mediaType,
                            title = titleInput.trim(),
                            author = authorInput.trim().ifBlank { "Independent" },
                        )
                        val chapters = (1..3).map { idx ->
                            ChapterOrEpisode(
                                id = UUID.randomUUID().toString(),
                                libraryEntryId = entryId,
                                title = if (mediaType == MediaType.ANIME) "Episode $idx" else "Chapter $idx",
                                number = idx.toFloat(),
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
                    Text("Save", style = MaterialTheme.typography.labelMedium)
                }
            },
            dismissButton = {
                AkariCompactTextButton(onClick = {
                    showCreateDialog = false
                }) { Text("Cancel", style = MaterialTheme.typography.labelMedium) }
            },
        )
    }

    val currentDetail = selectedEntry
    if (currentDetail != null) {
        val chapters by progressRepository.observeChapters(currentDetail.id).collectAsStateWithLifecycle(emptyList())
        ModalBottomSheet(onDismissRequest = { selectedEntry = null }, shape = SquareShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentDetail.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            currentDetail.author,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                libraryRepository.deleteEntry(currentDetail.id)
                                selectedEntry = null
                            }
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete Series",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Text("Chapters / Episodes (${chapters.size})", style = MaterialTheme.typography.titleSmall)
                chapters.forEach { ch ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedEntry = null
                            onOpenReader(currentDetail.id, ch.id, currentDetail.mediaType)
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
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
                                Text(
                                    subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (ch.isBookmarked) {
                                Icon(
                                    Icons.Default.Bookmark,
                                    contentDescription = "Bookmarked",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
