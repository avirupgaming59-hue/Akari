package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.Manga
import com.example.ui.components.MangaCoverImage
import com.example.ui.viewmodel.BrowseViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.universal.AdapterRegistry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    mainViewModel: MainViewModel,
    browseViewModel: BrowseViewModel,
    onOpenManga: (Long) -> Unit,
    onOpenUniversalRepositories: () -> Unit,
    onOpenExtensionStores: () -> Unit,
    onOpenExtensionManager: () -> Unit,
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val browseState by browseViewModel.uiState.collectAsStateWithLifecycle()
    val libraryState by mainViewModel.libraryState.collectAsStateWithLifecycle()
    val extensionStores by mainViewModel.extensionStores.collectAsStateWithLifecycle()
    var migrationSourceId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_browse)) },
                actions = {
                    IconButton(
                        onClick = onOpenUniversalRepositories,
                        modifier = Modifier.testTag("browse_universal_hub_button"),
                    ) {
                        Icon(Icons.Rounded.Hub, contentDescription = "Universal Repositories")
                    }
                    IconButton(
                        onClick = onOpenExtensionStores,
                        modifier = Modifier.testTag("browse_extension_stores_button"),
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = "Mihon Extension Stores")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            PrimaryTabRow(selectedTabIndex = selectedSubTab) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text(stringResource(R.string.browse_sources)) },
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text(stringResource(R.string.browse_extensions)) },
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text(stringResource(R.string.browse_migrate)) },
                )
            }

            when (selectedSubTab) {
                0 -> SourcesSubTab(
                    browseState = browseState,
                    onQueryChange = browseViewModel::updateQuery,
                    onSearchSubmit = { browseViewModel.searchRemote() },
                    onOpenManga = { manga ->
                        if (manga.id > 0L) {
                            onOpenManga(manga.id)
                        } else {
                            browseViewModel.openRemoteManga(manga, onOpenManga)
                        }
                    },
                )
                1 -> ExtensionsSubTab(
                    storeCount = extensionStores.size,
                    onOpenUniversalRepositories = onOpenUniversalRepositories,
                    onOpenExtensionStores = onOpenExtensionStores,
                    onOpenExtensionManager = onOpenExtensionManager,
                )
                2 -> MigrateSubTab(
                    libraryTitles = libraryState.items.map { it.manga },
                    remoteTargets = browseState.remoteManga,
                    selectedSourceMangaId = migrationSourceId,
                    onSelectSource = { migrationSourceId = it },
                    onMigrateTo = { sourceId, target ->
                        browseViewModel.migrateManga(sourceId, target) { newId ->
                            migrationSourceId = null
                            onOpenManga(newId)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SourcesSubTab(
    browseState: com.example.ui.viewmodel.BrowseUiState,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onOpenManga: (Manga) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = browseState.query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("browse_global_search_input"),
                placeholder = { Text(stringResource(R.string.browse_global_search_hint)) },
                singleLine = true,
            )
            Button(
                onClick = onSearchSubmit,
                modifier = Modifier.testTag("browse_search_submit"),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = "Search")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (browseState.localManga.isNotEmpty()) {
                item {
                    Text(
                        text = "AKARI Local Archive (Offline)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(browseState.localManga, key = { it.remoteId }) { manga ->
                            SourceMangaCard(manga = manga, opening = false, onClick = { onOpenManga(manga) })
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("MangaDex (Live Public API)", style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = onSearchSubmit) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reload MangaDex")
                    }
                }
            }

            if (browseState.isLoadingRemote) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (browseState.remoteError != null && browseState.remoteManga.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("MangaDex unavailable", style = MaterialTheme.typography.titleSmall)
                            Text(
                                browseState.remoteError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onSearchSubmit) { Text("Retry") }
                        }
                    }
                }
            } else {
                item {
                    // Display remote results in a 3-column wrapped grid inside LazyColumn
                    val rows = browseState.remoteManga.chunked(3)
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowItems.forEach { manga ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        SourceMangaCard(
                                            manga = manga,
                                            opening = browseState.openingMangaId == manga.remoteId,
                                            onClick = { onOpenManga(manga) },
                                        )
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceMangaCard(
    manga: Manga,
    opening: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(114.dp)
            .clickable(enabled = !opening, onClick = onClick)
            .testTag("browse_manga_${manga.remoteId}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f),
        ) {
            MangaCoverImage(
                coverUrl = manga.coverUrl,
                localCoverKey = manga.localCoverKey,
                contentDescription = manga.title,
                modifier = Modifier.fillMaxSize(),
            )
            if (opening) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = manga.title,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ExtensionsSubTab(
    storeCount: Int,
    onOpenUniversalRepositories: () -> Unit,
    onOpenExtensionStores: () -> Unit,
    onOpenExtensionManager: () -> Unit,
) {
    val catalog = remember { AdapterRegistry.builtInEcosystemCatalog() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("AKARI Universal Extension Hub (33 Ecosystems)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Manage installed extensions, compile sandboxed JSON parsers in Extension Builder, or sync signed HTTPS repositories.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onOpenExtensionManager,
                        modifier = Modifier.fillMaxWidth().testTag("extensions_open_manager_builder"),
                    ) {
                        Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Extension Manager & Builder")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenUniversalRepositories,
                            modifier = Modifier.weight(1f).testTag("extensions_open_universal_repos"),
                        ) {
                            Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Repositories")
                        }
                        OutlinedButton(onClick = onOpenExtensionStores, modifier = Modifier.weight(1f)) {
                            Text("Mihon ($storeCount)")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Inventoried Extension Ecosystems",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(catalog, key = { it.id.name }) { eco ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(eco.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                        AssistChip(onClick = {}, label = { Text(eco.status) })
                    }
                    Text(
                        text = "${eco.platforms.joinToString()} • ${eco.content.joinToString()} • ${eco.packageTypes.joinToString()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = eco.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MigrateSubTab(
    libraryTitles: List<Manga>,
    remoteTargets: List<Manga>,
    selectedSourceMangaId: Long?,
    onSelectSource: (Long?) -> Unit,
    onMigrateTo: (Long, Manga) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = if (selectedSourceMangaId == null) {
                    "Step 1: Choose a library title to migrate"
                } else {
                    "Step 2: Choose a MangaDex replacement target"
                },
                style = MaterialTheme.typography.titleMedium,
            )
            if (selectedSourceMangaId != null) {
                TextButton(onClick = { onSelectSource(null) }) { Text("Change source title") }
            }
        }

        if (selectedSourceMangaId == null) {
            items(libraryTitles, key = { it.id }) { manga ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSource(manga.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MangaCoverImage(
                            coverUrl = manga.coverUrl,
                            localCoverKey = manga.localCoverKey,
                            contentDescription = manga.title,
                            modifier = Modifier
                                .width(46.dp)
                                .aspectRatio(0.72f),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(manga.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                manga.sourceName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Migrate")
                    }
                }
            }
        } else {
            if (remoteTargets.isEmpty()) {
                item {
                    Text(
                        "Search MangaDex in the Sources tab first to load migration candidates.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(remoteTargets, key = { it.remoteId }) { target ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMigrateTo(selectedSourceMangaId, target) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MangaCoverImage(
                                coverUrl = target.coverUrl,
                                localCoverKey = target.localCoverKey,
                                contentDescription = target.title,
                                modifier = Modifier
                                    .width(46.dp)
                                    .aspectRatio(0.72f),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(target.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${target.sourceName} • ${target.status.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Button(onClick = { onMigrateTo(selectedSourceMangaId, target) }) {
                                Text("Migrate")
                            }
                        }
                    }
                }
            }
        }
    }
}
