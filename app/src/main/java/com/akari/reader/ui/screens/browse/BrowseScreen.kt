package com.akari.reader.ui.screens.browse

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.data.local.MangaWithDetails
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.ui.components.MangaCoverImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    viewModel: BrowseViewModel,
    onOpenSource: (Long, String) -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onOpenUniversalExtensions: () -> Unit,
    onOpenEcosystem: (ExtensionEcosystem) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val titles = listOf("Sources", "Extensions", "Migrate")

    var migrationTarget by remember { mutableStateOf<MangaWithDetails?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { viewModel.importLocalFile(it) }
    }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Browse") },
                actions = {
                    IconButton(
                        onClick = onOpenGlobalSearch,
                        modifier = Modifier.testTag("browse_global_search_button"),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Global search")
                    }
                    IconButton(
                        onClick = { importLauncher.launch(arrayOf("application/zip", "application/x-cbz", "text/plain", "*/*")) },
                    ) {
                        Icon(Icons.Rounded.FileOpen, contentDescription = "Import local archive")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                titles.forEachIndexed { index, label ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(label) },
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (page) {
                    0 -> SourcesTabContent(
                        state = state,
                        onOpenSource = onOpenSource,
                        onOpenEcosystem = onOpenEcosystem,
                        onPinToggle = viewModel::togglePinSource,
                        onImportLocal = { importLauncher.launch(arrayOf("*/*")) },
                    )
                    1 -> ExtensionsTabContent(
                        state = state,
                        onOpenUniversalExtensions = onOpenUniversalExtensions,
                        onToggleExtension = viewModel::toggleExtensionInstalled,
                    )
                    else -> MigrateTabContent(
                        library = state.catalog.filter { it.manga.inLibrary },
                        onMigrateClick = { migrationTarget = it },
                    )
                }
            }
        }
    }

    migrationTarget?.let { target ->
        var newSource by remember(target.manga.id) { mutableStateOf("Akari Showcase") }
        var newTitle by remember(target.manga.id) { mutableStateOf(target.manga.title) }
        AlertDialog(
            onDismissRequest = { migrationTarget = null },
            title = { Text("Migrate title") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Transfer '${target.manga.title}' from ${target.manga.sourceName} while keeping chapters and progress.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Target title") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = newSource,
                        onValueChange = { newSource = it },
                        label = { Text("Destination source") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.migrateManga(target.manga.id, newTitle, newSource)
                    migrationTarget = null
                }) { Text("Migrate") }
            },
            dismissButton = {
                TextButton(onClick = { migrationTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SourcesTabContent(
    state: BrowseUiState,
    onOpenSource: (Long, String) -> Unit,
    onOpenEcosystem: (ExtensionEcosystem) -> Unit,
    onPinToggle: (Long) -> Unit,
    onImportLocal: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(state.sources, key = { it.id }) { source ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        val eco = source.ecosystemStableId?.let { ExtensionEcosystem.fromStableId(it) }
                        if (eco != null) {
                            onOpenEcosystem(eco)
                        } else {
                            onOpenSource(source.id, source.name)
                        }
                    }
                    .testTag("source_item_${source.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            imageVector = if (source.isLocal) Icons.Rounded.Folder else Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(source.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${source.lang.uppercase()} • ${source.titleCount} title(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            source.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (source.isLocal) {
                        FilledTonalButton(onClick = onImportLocal) {
                            Text("Import")
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = { onPinToggle(source.id) }) {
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

@Composable
private fun ExtensionsTabContent(
    state: BrowseUiState,
    onOpenUniversalExtensions: () -> Unit,
    onToggleExtension: (String, String) -> Unit,
) {
    val allExtensions = state.repositories.flatMap { repo ->
        repo.extensions.map { ext -> repo to ext }
    }
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Universal Ecosystems & Repositories",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val verifiedCount = state.ecosystems.count { it.isVerifiedFullyCompatible }
                    val configuredCount = state.ecosystems.count { it.health.configured }
                    Text(
                        "${state.ecosystems.size} registered ecosystems ($verifiedCount full compatible, $configuredCount configured) • ${state.repositories.size} repository(ies).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onOpenUniversalExtensions,
                        modifier = Modifier.testTag("manage_universal_repos_button"),
                    ) {
                        Text("Open Universal Ecosystems Hub")
                    }
                }
            }
        }

        items(allExtensions, key = { "${it.first.id}_${it.second.id}" }) { (repo, ext) ->
            val trusted = repo.trust == RepositoryTrust.USER_TRUSTED || repo.trust == RepositoryTrust.SIGNATURE_VERIFIED
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Extension,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ext.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${ext.ecosystem.label} • v${ext.version} • ${ext.compatibility.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Repo: ${repo.manifest.name} (${repo.trust.label})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    OutlinedButton(
                        enabled = trusted && repo.enabled,
                        onClick = { onToggleExtension(repo.id, ext.id) },
                    ) {
                        Text(if (ext.installed) "Remove" else "Enable")
                    }
                }
            }
        }
    }
}

@Composable
private fun MigrateTabContent(
    library: List<MangaWithDetails>,
    onMigrateClick: (MangaWithDetails) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(library, key = { it.manga.id }) { item ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onMigrateClick(item) },
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MangaCoverImage(
                        coverKey = item.manga.coverKey,
                        contentDescription = item.manga.title,
                        modifier = Modifier
                            .size(width = 46.dp, height = 64.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.manga.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Current: ${item.manga.sourceName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Migrate")
                }
            }
        }
    }
}
