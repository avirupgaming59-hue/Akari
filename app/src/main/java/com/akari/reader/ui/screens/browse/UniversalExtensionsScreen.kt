package com.akari.reader.ui.screens.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.UniversalRepository

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UniversalExtensionsScreen(
    viewModel: BrowseViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddDialog by remember { mutableStateOf(false) }
    var trustReviewTarget by remember { mutableStateOf<UniversalRepository?>(null) }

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
                title = { Text("Universal Extensions") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_universal_repo_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add repository")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Security boundary (ADR-004): Repositories store metadata only. Newly added HTTPS repositories start unverified and require explicit confirmation before syncing or enabling extensions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            items(state.repositories, key = { it.id }) { repo ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(repo.manifest.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    repo.manifest.indexUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = repo.enabled,
                                enabled = repo.trust == RepositoryTrust.USER_TRUSTED || repo.trust == RepositoryTrust.SIGNATURE_VERIFIED,
                                onCheckedChange = { viewModel.toggleRepositoryEnabled(repo.id, it) },
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AssistChip(
                                onClick = {},
                                label = { Text(repo.trust.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (repo.trust) {
                                            RepositoryTrust.SIGNATURE_VERIFIED -> Icons.Rounded.VerifiedUser
                                            RepositoryTrust.USER_TRUSTED -> Icons.Rounded.CheckCircle
                                            RepositoryTrust.REVOKED -> Icons.Rounded.Block
                                            RepositoryTrust.UNVERIFIED -> Icons.Rounded.Warning
                                        },
                                        contentDescription = null,
                                    )
                                },
                            )
                            repo.manifest.ecosystems.forEach { eco ->
                                AssistChip(onClick = {}, label = { Text(eco.label) })
                            }
                        }

                        if (repo.manifest.signingKeyFingerprint != null) {
                            Text(
                                text = "SHA-256 fingerprint: ${repo.manifest.signingKeyFingerprint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (repo.trust == RepositoryTrust.UNVERIFIED) {
                                OutlinedButton(onClick = { trustReviewTarget = repo }) {
                                    Text("Review & Trust")
                                }
                            } else if (repo.isTrustedAndEnabled()) {
                                OutlinedButton(
                                    onClick = { viewModel.syncRepository(repo.id) },
                                    enabled = state.syncingRepoId != repo.id,
                                ) {
                                    if (state.syncingRepoId == repo.id) {
                                        CircularProgressIndicator(modifier = Modifier.height(16.dp).width(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.Sync, contentDescription = null)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sync")
                                }
                                TextButton(onClick = { viewModel.revokeRepository(repo.id) }) {
                                    Text("Revoke")
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { viewModel.removeRepository(repo.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove repository")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var indexUrl by remember { mutableStateOf("") }
        var catalogueUrl by remember { mutableStateOf("") }
        var fingerprint by remember { mutableStateOf("") }
        var selectedEco by remember { mutableStateOf(ExtensionEcosystem.MIHON) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add HTTPS repository") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Repository name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = indexUrl,
                        onValueChange = { indexUrl = it },
                        label = { Text("HTTPS Index URL") },
                        placeholder = { Text("https://example.org/index.json") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = catalogueUrl,
                        onValueChange = { catalogueUrl = it },
                        label = { Text("Catalogue JSON URL (optional)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = fingerprint,
                        onValueChange = { fingerprint = it },
                        label = { Text("SHA-256 fingerprint (optional)") },
                        singleLine = true,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            ExtensionEcosystem.MIHON,
                            ExtensionEcosystem.MANGAYOMI,
                            ExtensionEcosystem.LNREADER,
                            ExtensionEcosystem.AIDOKU,
                        ).forEach { eco ->
                            FilterChip(
                                selected = selectedEco == eco,
                                onClick = { selectedEco = eco },
                                label = { Text(eco.label) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addRepository(
                        name = name,
                        indexUrl = indexUrl,
                        catalogueUrl = catalogueUrl,
                        fingerprint = fingerprint,
                        ecosystems = setOf(selectedEco),
                    )
                    showAddDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }

    trustReviewTarget?.let { repo ->
        AlertDialog(
            onDismissRequest = { trustReviewTarget = null },
            title = { Text("Trust repository?") },
            text = {
                Text(
                    "Confirm trusting '${repo.manifest.name}' (${repo.manifest.indexUrl}). Only trust HTTPS repositories whose maintainers and signing fingerprint you verify.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.trustRepository(repo.id)
                    trustReviewTarget = null
                }) { Text("Trust & Enable") }
            },
            dismissButton = {
                TextButton(onClick = { trustReviewTarget = null }) { Text("Cancel") }
            },
        )
    }
}
