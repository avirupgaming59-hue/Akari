package eu.kanade.tachiyomi.ui.screens

import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.SquareShape
import akari.core.media.MediaType
import akari.core.media.UnifiedCatalogFilter
import akari.core.media.UniversalCatalogQuery
import akari.core.media.UniversalCatalogSort
import akari.core.media.UniversalMangaEntry
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UniversalMangaCatalogScreen(
    catalogRepository: UniversalMangaCatalogRepository,
    onNavigateBack: () -> Unit,
    onOpenReader: (entryId: String, chapterId: String, mediaType: MediaType) -> Unit,
    onOpenExtensionBuilder: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(UnifiedCatalogFilter.ALL) }
    var selectedSort by remember { mutableStateOf(UniversalCatalogSort.RECENT) }
    var selectedSourceId by remember { mutableStateOf<String?>(null) }
    var isSearchingRemote by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var multiSourceTarget by remember { mutableStateOf<UniversalMangaEntry?>(null) }

    val queryState = remember(searchQuery, selectedFilter, selectedSort, selectedSourceId) {
        UniversalCatalogQuery(
            searchQuery = searchQuery,
            filter = selectedFilter,
            sourceIdFilter = selectedSourceId,
            sortBy = selectedSort,
        )
    }
    val entries by catalogRepository.observeCatalog(queryState).collectAsStateWithLifecycle(emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Universal Manga Catalog", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(40.dp).testTag("universal_catalog_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AkariCompactUi.ScreenPadding, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search across library & sources…", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(17.dp)) },
                    singleLine = true,
                    shape = SquareShape,
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).testTag("universal_catalog_search_input"),
                )
                AkariCompactButton(
                    enabled = !isSearchingRemote,
                    onClick = {
                        scope.launch {
                            isSearchingRemote = true
                            val report = catalogRepository.searchAllSources(searchQuery)
                            isSearchingRemote = false
                            statusNotice = "Searched ${report.searchedSourceCount} source(s): ${report.totalItemsFound} items" +
                                if (report.errors.isNotEmpty()) " (${report.errors.size} notices)" else ""
                        }
                    },
                    modifier = Modifier.testTag("universal_catalog_search_sources_btn"),
                ) {
                    Text(if (isSearchingRemote) "Searching…" else "Live Search", style = MaterialTheme.typography.labelSmall)
                }
            }

            if (isSearchingRemote) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // All 11 UnifiedCatalogFilter modes
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                UnifiedCatalogFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        shape = SquareShape,
                        label = { Text(filter.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(28.dp).testTag("uc_filter_${filter.name}"),
                    )
                }
            }

            // Sort + Clear Source Filter row
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Sort:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                UniversalCatalogSort.entries.forEach { sort ->
                    FilterChip(
                        selected = selectedSort == sort,
                        onClick = { selectedSort = sort },
                        shape = SquareShape,
                        label = { Text(sort.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(26.dp).testTag("uc_sort_${sort.name}"),
                    )
                }
                if (selectedSourceId != null) {
                    FilterChip(
                        selected = true,
                        onClick = { selectedSourceId = null },
                        shape = SquareShape,
                        label = { Text("Source: $selectedSourceId ×", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(26.dp),
                    )
                }
            }

            statusNotice?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }

            if (entries.isEmpty()) {
                AkariEmptyState(
                    icon = Icons.Default.MenuBook,
                    title = "No Matching Manga",
                    message = "Import CBZ/folders, build a site extension in W2E Studio, or run Live Search.",
                )
                AkariCompactOutlinedButton(
                    onClick = onOpenExtensionBuilder,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Open W2E Studio", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(entries, key = { it.canonicalId }) { item ->
                        Card(
                            shape = SquareShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                                .clickable {
                                    scope.launch {
                                        val res = catalogRepository.ensureLibraryEntryAndFirstChapter(item)
                                        res.onSuccess { (libEntry, firstCh) ->
                                            if (firstCh != null) {
                                                onOpenReader(libEntry.id, firstCh.id, MediaType.MANGA)
                                            } else {
                                                statusNotice = "'${libEntry.title}' added to library (0 chapters found)."
                                            }
                                        }.onFailure { err ->
                                            statusNotice = "Open failed: ${err.localizedMessage}"
                                        }
                                    }
                                }
                                .testTag("uc_card_${item.canonicalId}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(AkariCompactUi.CardPadding),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${item.author.ifBlank { "Unknown" }} · ${item.primaryEcosystemId} · ${item.language.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                    if (item.linkedSources.size > 1 && item.libraryEntryId != null) {
                                        Surface(
                                            shape = SquareShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier
                                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                                                .clickable { multiSourceTarget = item }
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                                .testTag("uc_multisource_btn_${item.canonicalId}"),
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(Icons.Default.SwapHoriz, contentDescription = "Switch Source", modifier = Modifier.size(13.dp))
                                                Text("${item.linkedSources.size} sources", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (item.inLibrary) {
                                        AkariStatusPill(label = "Library (${item.unreadCount}/${item.chapterCount} unread)", icon = Icons.Default.CheckCircle)
                                    } else {
                                        AkariStatusPill(label = "Catalog", icon = Icons.Default.Public)
                                    }
                                    if (item.isDownloadedOffline) {
                                        AkariStatusPill(label = "Offline", icon = Icons.Default.Download)
                                    }
                                    if (item.hasBookmarks) {
                                        AkariStatusPill(label = "Bookmarked", icon = Icons.Default.Bookmark)
                                    }
                                    if (item.isFavorite) {
                                        AkariStatusPill(label = "Favorite", icon = Icons.Default.Star)
                                    }
                                    if (item.linkedSources.size > 1) {
                                        AkariStatusPill(label = "${item.linkedSources.size} Linked", icon = Icons.Default.Link)
                                    }
                                }

                                item.latestChapterTitle?.let { latest ->
                                    Text(
                                        text = "Latest: $latest",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(48.dp)) }
                }
            }
        }
    }

    multiSourceTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { multiSourceTarget = null },
            shape = SquareShape,
            title = { Text("Linked Sources: ${target.title}", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    target.linkedSources.forEach { occ ->
                        Card(
                            shape = SquareShape,
                            colors = CardDefaults.cardColors(
                                containerColor = if (occ.isPrimary) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                                .clickable {
                                    val libId = target.libraryEntryId ?: return@clickable
                                    scope.launch {
                                        catalogRepository.switchPrimarySource(libId, occ.sourceId)
                                        statusNotice = "Primary source set to ${occ.sourceName}."
                                        multiSourceTarget = null
                                    }
                                },
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "${occ.sourceName}${if (occ.isPrimary) " (Primary)" else ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text("${occ.ecosystemId} · ${occ.detailUrl}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                AkariCompactTonalButton(onClick = {
                    selectedSourceId = target.primarySourceId
                    multiSourceTarget = null
                }) {
                    Text("Filter by Primary", style = MaterialTheme.typography.labelMedium)
                }
            },
            dismissButton = {
                AkariCompactTextButton(onClick = { multiSourceTarget = null }) {
                    Text("Close", style = MaterialTheme.typography.labelMedium)
                }
            },
        )
    }
}
