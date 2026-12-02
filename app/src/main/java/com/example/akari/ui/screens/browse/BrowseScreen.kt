package com.example.akari.ui.screens.browse

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akari.data.model.Manga
import com.example.akari.data.model.RepositoryTrust
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.components.AkariEmptyState
import com.example.akari.ui.components.MangaCoverImage
import com.example.akari.ui.screens.ai.EInkBadge
import com.example.akari.ui.screens.ai.EInkCard
import com.example.akari.ui.screens.ai.EInkOutlinedButton
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    repository: AkariRepository,
    onOpenSource: (sourceId: String, sourceName: String, latest: Boolean) -> Unit,
    onOpenGlobalSearch: (String) -> Unit,
    onOpenW2eAi: () -> Unit,
) {
    val sources by repository.sources.collectAsStateWithLifecycle(initialValue = emptyList())
    val repos by repository.preferences.universalRepositories.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddRepoDialog by rememberSaveable { mutableStateOf(false) }
    var repoStatusMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Browse", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = { onOpenGlobalSearch("") },
                        modifier = Modifier.testTag("browse_global_search_button"),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Global search")
                    }
                    if (selectedTab == 1) {
                        IconButton(
                            onClick = { showAddRepoDialog = true },
                            modifier = Modifier.testTag("add_repo_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add repository")
                        }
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
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Sources") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Repositories (${repos.size})") },
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(sources.sortedByDescending { it.isPinned }, key = { it.id }) { source ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSource(source.id, source.name, false) }
                                .testTag("source_card_${source.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(source.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${source.language.uppercase()} • ${source.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (source.supportsLatest) {
                                        TextButton(onClick = { onOpenSource(source.id, source.name, true) }) {
                                            Text("Latest")
                                        }
                                    }
                                    IconButton(onClick = { repository.preferences.toggleSourcePinned(source.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.PushPin,
                                            contentDescription = "Pin source",
                                            tint = if (source.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item {
                        EInkCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Website-to-Extension AI (W2E)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Create validated HTTPS CSS selector manifests.", style = MaterialTheme.typography.bodySmall)
                                }
                                EInkOutlinedButton(text = "Launch W2E", onClick = onOpenW2eAi)
                            }
                        }
                    }
                    repoStatusMessage?.let { msg ->
                        item {
                            EInkCard { Text(msg, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    items(repos, key = { it.id }) { repo ->
                        EInkCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(repo.manifest.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(repo.manifest.indexUrl, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Switch(
                                    checked = repo.enabled,
                                    onCheckedChange = { enabled -> repository.setRepositoryEnabled(repo.id, enabled) },
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                EInkBadge(text = repo.trust.name, highlighted = repo.isTrustedAndEnabled)
                                EInkBadge(text = "${repo.extensions.size} ext")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (repo.trust == RepositoryTrust.UNVERIFIED) {
                                    OutlinedButton(onClick = { repository.trustRepository(repo.id) }) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Trust")
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            repository.syncRepositoryMetadata(repo.id)
                                                .onSuccess { count -> repoStatusMessage = "Synced $count item(s) from ${repo.manifest.name}." }
                                                .onFailure { err -> repoStatusMessage = err.message ?: "Sync failed." }
                                        }
                                    },
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sync")
                                }
                                IconButton(onClick = { repository.removeRepository(repo.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove repository")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddRepoDialog) {
        var name by rememberSaveable { mutableStateOf("") }
        var indexUrl by rememberSaveable { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showAddRepoDialog = false },
            title = { Text("Add HTTPS Metadata Repository") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = indexUrl, onValueChange = { indexUrl = it }, label = { Text("HTTPS Index URL") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.addUniversalRepository(name, indexUrl)
                            .onSuccess {
                                repoStatusMessage = "Added untrusted repository ${it.manifest.name}. Review and tap Trust before syncing."
                                showAddRepoDialog = false
                            }
                            .onFailure { err ->
                                repoStatusMessage = err.message
                            }
                    },
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddRepoDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceBrowseScreen(
    repository: AkariRepository,
    sourceId: String,
    sourceName: String,
    initialQuery: String,
    latest: Boolean,
    onBack: () -> Unit,
    onOpenManga: (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var items by rememberSaveable { mutableStateOf<List<Manga>>(emptyList()) }
    var loading by rememberSaveable { mutableStateOf(true) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            errorMsg = null
            repository.browseSource(sourceId, query.takeIf { it.isNotBlank() }, latest)
                .onSuccess { items = it }
                .onFailure { errorMsg = it.message ?: "Failed to load catalogue" }
            loading = false
        }
    }

    LaunchedEffect(sourceId, latest) { load() }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(sourceName, fontWeight = FontWeight.Bold) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search $sourceName...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = { load() }) { Text("Go") }
            }

            when {
                loading -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { CircularProgressIndicator() }
                errorMsg != null -> AkariEmptyState(
                    icon = Icons.Rounded.Explore,
                    title = "Source unavailable",
                    subtitle = errorMsg ?: "",
                    action = { Button(onClick = { load() }) { Text("Retry") } },
                )
                items.isEmpty() -> AkariEmptyState(
                    icon = Icons.Rounded.Explore,
                    title = "No titles found",
                    subtitle = "Try another query or inspect Local Source.",
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(items, key = { "${it.sourceId}_${it.remoteUrl}" }) { manga ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch {
                                        val savedId = repository.ensureMangaSavedAndOpen(manga)
                                        if (savedId > 0) onOpenManga(savedId)
                                    }
                                },
                        ) {
                            MangaCoverImage(manga = manga, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                manga.title,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    repository: AkariRepository,
    initialQuery: String,
    onBack: () -> Unit,
    onOpenManga: (Long) -> Unit,
    onOpenAiSearch: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var localResults by rememberSaveable { mutableStateOf<List<Manga>>(emptyList()) }
    var remoteResults by rememberSaveable { mutableStateOf<List<Manga>>(emptyList()) }
    var loading by rememberSaveable { mutableStateOf(false) }

    fun runSearch() {
        scope.launch {
            loading = true
            localResults = repository.browseSource("local", query).getOrDefault(emptyList())
            remoteResults = repository.browseSource("mangadex", query).getOrDefault(emptyList())
            loading = false
        }
    }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) runSearch()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Global Search", fontWeight = FontWeight.Bold) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search all sources...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = { runSearch() }) { Text("Search") }
            }
            OutlinedButton(
                onClick = { onOpenAiSearch("Search library & extensions for: $query") },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Ask AI Search & Discovery Specialist")
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    if (localResults.isNotEmpty()) {
                        item { Text("Local Source (${localResults.size})", style = MaterialTheme.typography.labelLarge) }
                        items(localResults, key = { "loc_${it.id}" }) { manga ->
                            GlobalSearchRow(manga) {
                                scope.launch {
                                    val id = repository.ensureMangaSavedAndOpen(manga)
                                    if (id > 0) onOpenManga(id)
                                }
                            }
                        }
                    }
                    if (remoteResults.isNotEmpty()) {
                        item { Text("MangaDex (${remoteResults.size})", style = MaterialTheme.typography.labelLarge) }
                        items(remoteResults, key = { "md_${it.remoteUrl}" }) { manga ->
                            GlobalSearchRow(manga) {
                                scope.launch {
                                    val id = repository.ensureMangaSavedAndOpen(manga)
                                    if (id > 0) onOpenManga(id)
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
private fun GlobalSearchRow(manga: Manga, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MangaCoverImage(manga = manga, modifier = Modifier.width(48.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(manga.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(manga.author.ifBlank { manga.sourceName }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
