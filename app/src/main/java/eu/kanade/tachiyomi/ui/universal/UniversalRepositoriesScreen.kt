package eu.kanade.tachiyomi.ui.universal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.domain.base.MihonStoreConnectionResult
import eu.kanade.domain.base.RepositoryCatalogueSyncResult
import eu.kanade.domain.base.RepositoryIndexSyncResult
import eu.kanade.tachiyomi.source.universal.HostPlatform
import eu.kanade.tachiyomi.source.universal.RepositoryAddResult
import eu.kanade.tachiyomi.source.universal.RepositoryTrust
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import mihon.core.navigation.ExtensionStoresRoute
import mihon.core.navigation.LocalNavigator
import tachiyomi.presentation.core.util.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalRepositoriesScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val preferences = remember { context.appGraph.akariUniversalPreferences }
    val scope = rememberCoroutineScope()
    val repositoriesPreference = preferences.repositories
    val repositories by repositoriesPreference.collectAsState()
    val settings by preferences.settings.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var catalogueUrl by remember { mutableStateOf("") }
    var signingKeyFingerprint by remember { mutableStateOf("") }
    var mihonStoreIndexUrl by remember { mutableStateOf("") }
    var confirmMihonStoreId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Universal Repositories") },
                navigationIcon = { TextButton(onClick = { navigator.pop() }) { Text("Back") } },
                actions = {
                    TextButton(onClick = { navigator.push(ExtensionStoresRoute) }) { Text("Mihon stores") }
                    TextButton(onClick = { showAddDialog = true }) { Text("Add") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Text(
                "Repositories start disabled and require explicit trust. A signing-key fingerprint " +
                    "pins signed metadata. Catalogues discover metadata only; installation uses the existing " +
                    "Mihon store and APK signature checks.",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            Text(
                "Reviewed compatibility profiles: " + preferences.adapterRegistry.all().joinToString { it.id },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            message?.let {
                Text(it, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
            if (repositories.isEmpty()) {
                Text("No repositories added yet.", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(repositories, key = { it.id }) { repository ->
                        val repositoryTrusted =
                            repository.trust == RepositoryTrust.USER_TRUSTED ||
                                repository.trust == RepositoryTrust.SIGNATURE_VERIFIED
                        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(repository.manifest.name)
                                Text(repository.manifest.id)
                                Text(repository.manifest.indexUrl)
                                repository.manifest.signingKeyFingerprint?.let { Text("Pinned SHA-256: $it") }
                                Text(
                                    "Metadata trust: ${repository.trust} • " +
                                        if (repository.enabled) "Enabled" else "Disabled",
                                )
                                repository.extensions
                                    .map { extension ->
                                        extension to preferences.adapterRegistry.resolve(
                                            extension,
                                            HostPlatform.ANDROID,
                                        )
                                    }
                                    .filter { (_, match) ->
                                        settings.extensions.showIncompatibleExtensions || match.isSupported
                                    }
                                    .forEach { (extension, match) ->
                                        val compatibilityText = if (match.isSupported) {
                                            "Adapter match (metadata): ${match.compatibility.level}"
                                        } else {
                                            "No adapter match: ${match.compatibility.reason ?: "no reviewed adapter"}"
                                        }
                                        Text(
                                            "${extension.name} ${extension.version} • ${extension.ecosystem} • " +
                                                compatibilityText,
                                            modifier = Modifier.padding(start = 8.dp),
                                        )
                                    }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (repositoryTrusted && repository.enabled) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            TextButton(onClick = {
                                                scope.launch {
                                                    message = "Syncing ${repository.manifest.name}..."
                                                    val result = preferences.syncRepositoryIndex(
                                                        repository.id,
                                                    )
                                                    message = when (result) {
                                                        is RepositoryIndexSyncResult.Success -> {
                                                            val signatureStatus = if (result.signatureVerified) {
                                                                " Repository signature verified."
                                                            } else {
                                                                " Imported entries remain untrusted."
                                                            }
                                                            "Sync complete: ${result.added} added, " +
                                                                "${result.skipped} skipped.$signatureStatus"
                                                        }
                                                        is RepositoryIndexSyncResult.Failed ->
                                                            "Sync failed: ${result.reason}"
                                                    }
                                                }
                                            }) { Text("Sync index") }
                                            if (repository.manifest.extensionCatalogueUrl != null) {
                                                TextButton(onClick = {
                                                    scope.launch {
                                                        message = "Syncing extension catalogue..."
                                                        val result = preferences.syncRepositoryCatalogue(
                                                            repository.id,
                                                        )
                                                        message = when (result) {
                                                            is RepositoryCatalogueSyncResult.Success -> {
                                                                val signatureStatus = if (result.signatureVerified) {
                                                                    " Signature verified."
                                                                } else {
                                                                    " Metadata only."
                                                                }
                                                                "Catalogue synced: ${result.discovered} entries." +
                                                                    signatureStatus
                                                            }
                                                            is RepositoryCatalogueSyncResult.Failed ->
                                                                "Catalogue sync failed: ${result.reason}"
                                                        }
                                                    }
                                                }) { Text("Sync catalogue") }
                                            }
                                        }
                                    }
                                    if (repository.trust == RepositoryTrust.UNVERIFIED) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = {
                                                preferences.trustRepository(repository.id)
                                                message = "Repository trusted. " +
                                                    "Foreign catalogue entries remain metadata-only."
                                            }) { Text("Trust") }
                                            TextButton(onClick = {
                                                preferences.removeRepository(repository.id)
                                                message = "Repository removed."
                                            }) { Text("Remove") }
                                        }
                                    } else if (repositoryTrusted) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (repository.manifest.mihonStoreIndexUrl != null && repository.enabled) {
                                                TextButton(onClick = { confirmMihonStoreId = repository.id }) {
                                                    Text("Add Mihon store")
                                                }
                                            }
                                            TextButton(onClick = {
                                                preferences.setRepositoryEnabled(repository.id, !repository.enabled)
                                                message = if (repository.enabled) {
                                                    "Repository disabled."
                                                } else {
                                                    "Repository enabled."
                                                }
                                            }) { Text(if (repository.enabled) "Disable" else "Enable") }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = {
                                                preferences.revokeRepository(repository.id)
                                                message = "Repository revoked and disabled."
                                            }) { Text("Revoke") }
                                            TextButton(onClick = {
                                                preferences.removeRepository(repository.id)
                                                message = "Repository removed."
                                            }) { Text("Remove") }
                                        }
                                    } else {
                                        TextButton(onClick = {
                                            preferences.removeRepository(repository.id)
                                            message = "Repository removed."
                                        }) { Text("Remove") }
                                    }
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(id, { id = it }, label = { Text("Repository ID") }, singleLine = true)
                    OutlinedTextField(name, { name = it }, label = { Text("Display name") }, singleLine = true)
                    OutlinedTextField(url, { url = it }, label = { Text("HTTPS index URL") }, singleLine = true)
                    OutlinedTextField(
                        catalogueUrl,
                        { catalogueUrl = it },
                        label = { Text("Extension catalogue URL (optional)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        signingKeyFingerprint,
                        { signingKeyFingerprint = it },
                        label = { Text("Pinned SHA-256 fingerprint (optional, 64 hex characters)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        mihonStoreIndexUrl,
                        { mihonStoreIndexUrl = it },
                        label = { Text("Native Mihon store index URL (optional)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    when (
                        val result = preferences.addRepository(
                            id = id,
                            name = name,
                            indexUrl = url,
                            extensionCatalogueUrl = catalogueUrl,
                            signingKeyFingerprint = signingKeyFingerprint,
                            mihonStoreIndexUrl = mihonStoreIndexUrl,
                        )
                    ) {
                        is RepositoryAddResult.Added -> {
                            message = "Added as unverified and disabled. Review it before trusting."
                            id = ""
                            name = ""
                            url = ""
                            catalogueUrl = ""
                            signingKeyFingerprint = ""
                            mihonStoreIndexUrl = ""
                            showAddDialog = false
                        }
                        is RepositoryAddResult.Invalid -> message = result.issues.joinToString { it.message }
                        RepositoryAddResult.DuplicateId -> message = "That repository ID already exists."
                        RepositoryAddResult.DuplicateUrl -> message = "That repository URL already exists."
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }

    confirmMihonStoreId?.let { repositoryId ->
        val repository = repositories.firstOrNull { it.id.equals(repositoryId, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { confirmMihonStoreId = null },
            title = { Text("Add native Mihon extension store?") },
            text = {
                Text(
                    "This adds the declared store to Mihon's existing extension manager. " +
                        "APK signatures and extension trust are still checked separately.",
                )
            },
            confirmButton = {
                Button(
                    enabled = repository != null,
                    onClick = {
                        scope.launch {
                            when (val result = preferences.connectMihonStore(repositoryId)) {
                                MihonStoreConnectionResult.Connected -> {
                                    message = "Mihon extension store added."
                                    navigator.push(ExtensionStoresRoute)
                                }
                                MihonStoreConnectionResult.AlreadyConnected ->
                                    message = "Mihon extension store is already connected."
                                is MihonStoreConnectionResult.Failed ->
                                    message = "Could not add Mihon store: ${result.reason}"
                            }
                            confirmMihonStoreId = null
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
