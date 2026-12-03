package akari.feature.extensionbuilder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import akari.core.database.LibraryRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.SquareShape
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceCatalogBrowserScreen(
    extensionId: String,
    mediaType: MediaType,
    runtimeManager: ExtensionRuntimeManager,
    libraryRepository: LibraryRepository,
    onNavigateBack: () -> Unit,
    onOpenExtensionBuilder: (url: String, ecosystemId: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cachedEntities by runtimeManager.catalogCacheRepository.observeForExtension(extensionId)
        .collectAsStateWithLifecycle(emptyList())

    var manifest by remember { mutableStateOf<ExtensionManifest?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var catalogItems by remember { mutableStateOf<List<CatalogMediaItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedDetail by remember { mutableStateOf<CatalogSeriesDetail?>(null) }
    var addedNotice by remember { mutableStateOf<String?>(null) }

    suspend fun loadCatalog(query: String) {
        val ext = manifest ?: return
        isLoading = true
        errorMessage = null
        val result = runtimeManager.executionEngine.searchCatalog(ext, query, mediaType)
        isLoading = false
        result.onSuccess { items ->
            catalogItems = items
            if (items.isEmpty() && cachedEntities.isNotEmpty() && query.isBlank()) {
                catalogItems = cachedEntities.map {
                    CatalogMediaItem(
                        id = it.id,
                        title = it.title,
                        author = it.author,
                        coverUrl = it.coverUrl,
                        detailUrl = it.detailUrl,
                        summary = it.summary,
                        mediaType = runCatching { MediaType.valueOf(it.mediaType) }.getOrDefault(mediaType),
                        sourceExtensionId = it.extensionId,
                        ecosystemId = it.ecosystemId,
                    )
                }
            }
        }.onFailure { err ->
            errorMessage = err.localizedMessage ?: "Failed to browse source catalog."
            if (cachedEntities.isNotEmpty()) {
                catalogItems = cachedEntities.map {
                    CatalogMediaItem(
                        id = it.id,
                        title = it.title,
                        author = it.author,
                        coverUrl = it.coverUrl,
                        detailUrl = it.detailUrl,
                        summary = it.summary,
                        mediaType = runCatching { MediaType.valueOf(it.mediaType) }.getOrDefault(mediaType),
                        sourceExtensionId = it.extensionId,
                        ecosystemId = it.ecosystemId,
                    )
                }
            }
        }
    }

    LaunchedEffect(extensionId) {
        val loaded = runtimeManager.extensionRepository.getById(extensionId)
        manifest = loaded
        if (loaded != null) {
            loadCatalog("")
        } else {
            errorMessage = "Extension '$extensionId' is no longer installed."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text(manifest?.name ?: "Source Catalog", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("catalog_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { scope.launch { loadCatalog(searchQuery) } }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Catalog", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AkariCompactUi.ScreenPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            manifest?.let { ext ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AkariStatusPill(label = ext.ecosystem, icon = Icons.Default.Public)
                    AkariStatusPill(label = ext.runtimeId, icon = Icons.Default.Build)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search ${manifest?.name ?: "source"} catalog…", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).testTag("catalog_search_input"),
                )
                AkariCompactButton(
                    onClick = { scope.launch { loadCatalog(searchQuery) } },
                    modifier = Modifier.testTag("catalog_search_btn"),
                ) {
                    Text("Search", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            addedNotice?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            errorMessage?.let { err ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
                            Text("Catalog Execution Notice", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AkariCompactTonalButton(onClick = { scope.launch { loadCatalog(searchQuery) } }) {
                                Text("Retry", style = MaterialTheme.typography.labelMedium)
                            }
                            manifest?.let { ext ->
                                AkariCompactButton(onClick = { onOpenExtensionBuilder(ext.baseUrl, ext.ecosystem) }) {
                                    Text("Adjust Selectors", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            if (catalogItems.isEmpty() && !isLoading) {
                AkariEmptyState(
                    icon = Icons.Default.Public,
                    title = "No Catalog Results",
                    message = "Try another search query, refresh, or tune the extension selectors in AI Extension Builder.",
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(catalogItems, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val ext = manifest ?: return@clickable
                                    scope.launch {
                                        isLoading = true
                                        val res = runtimeManager.executionEngine.loadDetails(ext, item)
                                        isLoading = false
                                        res.onSuccess { detail ->
                                            selectedDetail = detail
                                        }.onFailure { err ->
                                            errorMessage = err.localizedMessage ?: "Failed to load details for '${item.title}'."
                                        }
                                    }
                                }
                                .testTag("catalog_item_${item.id}"),
                        ) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (item.author.isNotBlank()) {
                                    Text(item.author, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                if (item.summary.isNotBlank()) {
                                    Text(item.summary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDetail?.let { detail ->
        ModalBottomSheet(onDismissRequest = { selectedDetail = null }, shape = SquareShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(detail.item.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${detail.item.mediaType.name} · Source: ${manifest?.name ?: detail.item.sourceExtensionId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (detail.description.isNotBlank()) {
                    Text(detail.description, style = MaterialTheme.typography.bodySmall)
                }

                AkariCompactButton(
                    onClick = {
                        scope.launch {
                            val entryId = UUID.randomUUID().toString()
                            val entry = LibraryEntry(
                                id = entryId,
                                mediaType = mediaType,
                                title = detail.item.title,
                                author = detail.item.author.ifBlank { manifest?.name ?: "Extension Source" },
                                description = detail.description,
                                coverUri = detail.item.coverUrl,
                                sourceId = detail.item.sourceExtensionId,
                                sourceUrl = detail.item.detailUrl,
                            )
                            val chapters = detail.chapters.map { ch ->
                                ChapterOrEpisode(
                                    id = UUID.randomUUID().toString(),
                                    libraryEntryId = entryId,
                                    title = ch.title,
                                    number = ch.number,
                                    url = ch.url,
                                )
                            }
                            libraryRepository.upsertDeduped(entry, chapters)
                            addedNotice = "Added '${detail.item.title}' (${chapters.size} entries) to your ${mediaType.name.lowercase()} library."
                            selectedDetail = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("catalog_add_to_library_btn"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                    Text(" Add to AKARI Library", style = MaterialTheme.typography.labelMedium)
                }

                Text("Available Chapters / Episodes (${detail.chapters.size})", style = MaterialTheme.typography.titleSmall)
                if (detail.chapters.isEmpty()) {
                    Text(
                        "No chapters or episodes were extracted from this source page. Check selectors in AI Extension Builder or refresh later.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    detail.chapters.take(25).forEach { ch ->
                        Text("• ${ch.title}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
