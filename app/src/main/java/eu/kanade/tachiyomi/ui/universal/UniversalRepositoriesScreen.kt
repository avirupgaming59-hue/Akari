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
import eu.kanade.tachiyomi.source.universal.RepositoryAddResult
import eu.kanade.tachiyomi.source.universal.RepositoryTrust
import eu.kanade.domain.base.RepositoryIndexSyncResult
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import tachiyomi.presentation.core.util.collectAsState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalRepositoriesScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val preferences = remember { context.appGraph.akariUniversalPreferences }
    val scope = rememberCoroutineScope()
    val repositoriesPreference = preferences.repositories
    val repositories by repositoriesPreference.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Universal Repositories") },
                navigationIcon = { TextButton(onClick = { navigator.pop() }) { Text("Back") } },
                actions = { TextButton(onClick = { showAddDialog = true }) { Text("Add") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            Text(
                "Add HTTPS repository metadata sources. New repositories are disabled until you explicitly trust them. This does not install or run foreign APKs.",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            Text(
                "Native adapters: " + preferences.adapterRegistry.all().joinToString { it.id },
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
                        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(repository.manifest.name)
                                Text(repository.manifest.id)
                                Text(repository.manifest.indexUrl)
                                Text("Trust: ${repository.trust} • ${if (repository.enabled) "Enabled" else "Disabled"}")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (repository.trust == RepositoryTrust.USER_TRUSTED || repository.trust == RepositoryTrust.SIGNATURE_VERIFIED) {
                                        TextButton(onClick = {
                                            scope.launch {
                                                message = "Syncing ${repository.manifest.name}..."
                                                message = when (val result = preferences.syncRepositoryIndex(repository.id)) {
                                                    is RepositoryIndexSyncResult.Success -> "Sync complete: ${result.added} added, ${result.skipped} skipped. Imported entries remain untrusted."
                                                    is RepositoryIndexSyncResult.Failed -> "Sync failed: ${result.reason}"
                                                }
                                            }
                                        }) { Text("Sync index") }
                                    }
                                    if (repository.trust == RepositoryTrust.UNVERIFIED) {
                                        TextButton(onClick = {
                                            preferences.trustRepository(repository.id)
                                            message = "Repository trusted. It remains metadata-only."
                                        }) { Text("Trust") }
                                    }
                                    if (repository.trust == RepositoryTrust.USER_TRUSTED) {
                                        TextButton(onClick = {
                                            preferences.revokeRepository(repository.id)
                                            message = "Repository revoked and disabled."
                                        }) { Text("Revoke") }
                                    }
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add repository") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(id, { id = it }, label = { Text("Repository ID") }, singleLine = true)
                    OutlinedTextField(name, { name = it }, label = { Text("Display name") }, singleLine = true)
                    OutlinedTextField(url, { url = it }, label = { Text("HTTPS index URL") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    when (val result = preferences.addRepository(id, name, url)) {
                        is RepositoryAddResult.Added -> {
                            message = "Added as unverified and disabled. Review it before trusting."
                            id = ""
                            name = ""
                            url = ""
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
}
