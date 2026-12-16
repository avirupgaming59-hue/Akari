package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.formatRelativeDate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UniversalViewModel
import com.example.universal.AdapterRegistry
import com.example.universal.HostPlatform
import com.example.universal.RepositoryTrust

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalRepositoriesScreen(
    universalViewModel: UniversalViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenExtensionStores: () -> Unit,
) {
    val repositories by universalViewModel.repositories.collectAsStateWithLifecycle()
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val message by universalViewModel.message.collectAsStateWithLifecycle()
    val syncingId by universalViewModel.syncingRepoId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            universalViewModel.clearMessage()
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var catalogueUrl by remember { mutableStateOf("") }
    var signingKeyFingerprint by remember { mutableStateOf("") }
    var mihonStoreIndexUrl by remember { mutableStateOf("") }
    var confirmMihonStoreId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Universal Repositories") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("universal_repos_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenExtensionStores) {
                        Icon(Icons.Rounded.Storefront, contentDescription = "Mihon stores")
                    }
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("universal_repos_add"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add repository")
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
            if (syncingId != null) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "Security & Trust Boundary",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Repositories start unverified and disabled. A SHA-256 fingerprint pins signed metadata. Catalogues discover metadata only; installation uses Mihon's extension store and APK signature checks.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                "Reviewed profiles: ${AdapterRegistry.reviewedProfiles.joinToString()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                            )
                        }
                    }
                }

                if (repositories.isEmpty()) {
                    item {
                        Text("No repositories added yet.", modifier = Modifier.padding(12.dp))
                    }
                } else {
                    items(repositories, key = { it.manifest.id }) { repo ->
                        val trusted = repo.trust == RepositoryTrust.USER_TRUSTED ||
                            repo.trust == RepositoryTrust.SIGNATURE_VERIFIED
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("universal_repo_card_${repo.manifest.id}"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = repo.manifest.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    AssistChip(
                                        onClick = {},
                                        leadingIcon = {
                                            if (repo.trust == RepositoryTrust.SIGNATURE_VERIFIED) {
                                                Icon(
                                                    Icons.Rounded.VerifiedUser,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        },
                                        label = { Text(repo.trust.label) },
                                    )
                                }

                                Text(
                                    text = "${repo.manifest.id} • ${if (repo.enabled) "Enabled" else "Disabled"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = repo.manifest.indexUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                )
                                repo.manifest.signingKeyFingerprint?.let { fp ->
                                    Text(
                                        text = "Pinned SHA-256: $fp",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                }
                                repo.lastSyncedAt?.let { synced ->
                                    Text(
                                        text = "Last synced: ${formatRelativeDate(synced)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                val visibleExtensions = repo.extensions
                                    .map { ext -> ext to AdapterRegistry.resolve(ext, HostPlatform.ANDROID) }
                                    .filter { (_, match) ->
                                        prefs.universalSettings.showIncompatibleExtensions || match.isSupported
                                    }

                                if (visibleExtensions.isNotEmpty()) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    visibleExtensions.forEach { (ext, match) ->
                                        val compat = if (match.isSupported) {
                                            "Adapter match: ${match.compatibility.level}"
                                        } else {
                                            match.compatibility.reason ?: "No reviewed adapter"
                                        }
                                        Text(
                                            text = "• ${ext.name} ${ext.version} (${ext.ecosystem}) — $compat",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (match.isSupported) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (repo.trust == RepositoryTrust.UNVERIFIED) {
                                        Button(
                                            onClick = { universalViewModel.trustRepository(repo.manifest.id) },
                                            modifier = Modifier.testTag("repo_trust_${repo.manifest.id}"),
                                        ) { Text("Trust") }
                                        TextButton(
                                            onClick = { universalViewModel.removeRepository(repo.manifest.id) },
                                        ) { Text("Remove") }
                                    } else if (trusted) {
                                        if (repo.enabled) {
                                            TextButton(
                                                onClick = {
                                                    universalViewModel.syncRepository(repo.manifest.id, false)
                                                },
                                            ) { Text("Sync index") }
                                            if (repo.manifest.extensionCatalogueUrl != null) {
                                                TextButton(
                                                    onClick = {
                                                        universalViewModel.syncRepository(repo.manifest.id, true)
                                                    },
                                                ) { Text("Sync catalogue") }
                                            }
                                            if (repo.manifest.mihonStoreIndexUrl != null) {
                                                TextButton(
                                                    onClick = { confirmMihonStoreId = repo.manifest.id },
                                                ) { Text("Add Mihon store") }
                                            }
                                        }
                                    }
                                }
                                if (trusted) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            onClick = {
                                                universalViewModel.setRepositoryEnabled(
                                                    repo.manifest.id,
                                                    !repo.enabled,
                                                )
                                            },
                                        ) { Text(if (repo.enabled) "Disable" else "Enable") }
                                        TextButton(
                                            onClick = { universalViewModel.revokeRepository(repo.manifest.id) },
                                        ) { Text("Revoke") }
                                        TextButton(
                                            onClick = { universalViewModel.removeRepository(repo.manifest.id) },
                                        ) { Text("Remove") }
                                    }
                                } else if (repo.trust == RepositoryTrust.REVOKED) {
                                    TextButton(
                                        onClick = { universalViewModel.removeRepository(repo.manifest.id) },
                                    ) { Text("Remove") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add repository") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = id,
                        onValueChange = { id = it },
                        label = { Text("Repository ID") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("HTTPS index URL") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = catalogueUrl,
                        onValueChange = { catalogueUrl = it },
                        label = { Text("Extension catalogue URL (optional)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = signingKeyFingerprint,
                        onValueChange = { signingKeyFingerprint = it },
                        label = { Text("Pinned SHA-256 fingerprint (64 hex, optional)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = mihonStoreIndexUrl,
                        onValueChange = { mihonStoreIndexUrl = it },
                        label = { Text("Native Mihon store index URL (optional)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        universalViewModel.addRepository(
                            id = id,
                            name = name,
                            indexUrl = url,
                            catalogueUrl = catalogueUrl,
                            signingKeyFingerprint = signingKeyFingerprint,
                            mihonStoreIndexUrl = mihonStoreIndexUrl,
                        ) {
                            id = ""
                            name = ""
                            url = ""
                            catalogueUrl = ""
                            signingKeyFingerprint = ""
                            mihonStoreIndexUrl = ""
                            showAddDialog = false
                        }
                    },
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }

    confirmMihonStoreId?.let { repositoryId ->
        AlertDialog(
            onDismissRequest = { confirmMihonStoreId = null },
            title = { Text("Add native Mihon extension store?") },
            text = {
                Text(
                    "This connects the declared store to AKARI's Mihon extension store registry. APK signatures and extension trust remain enforced separately.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        universalViewModel.connectMihonStore(repositoryId) {
                            confirmMihonStoreId = null
                            onOpenExtensionStores()
                        }
                    },
                ) { Text("Add store") }
            },
            dismissButton = {
                TextButton(onClick = { confirmMihonStoreId = null }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalSettingsScreen(
    universalViewModel: UniversalViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenRepositories: () -> Unit,
) {
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val settings = prefs.universalSettings

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Universal Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("universal_settings_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onOpenRepositories) { Text("Repositories") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Manga & Comic Reader", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Active and powered by AKARI's multi-mode reader (RTL, LTR, Vertical, Long Strip). Configure defaults in Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Novel & Light Novel Reader", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Active and powered by AKARI's pure-Kotlin EPUB/TXT/HTML/PDF engine with Android TextToSpeech narration and Gemini/ML Kit translation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Anime & Video Player", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Active and powered by Jetpack Media3 ExoPlayer with PiP, playback speed, quality/track/subtitle offset controls, and Skip Intro markers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                HorizontalDivider()
                Spacer(Modifier.height(4.dp))
                Text("Universal Extensions", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Show entries without an adapter match",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(
                        checked = settings.showIncompatibleExtensions,
                        onCheckedChange = { checked ->
                            universalViewModel.updateUniversalSettings(
                                settings.copy(showIncompatibleExtensions = checked),
                            )
                        },
                    )
                }
                Text(
                    "Repository synchronization is manual. Foreign catalogue entries never execute; native Mihon APK trust remains separate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onOpenRepositories) {
                    Text("Manage repositories")
                }
            }
        }
    }
}
