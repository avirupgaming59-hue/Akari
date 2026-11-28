package com.akari.reader.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.data.local.ExtensionRepoEntity
import com.akari.reader.localization.LocalAkariStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionsScreen(
    extensions: List<ExtensionManifestEntity>,
    repos: List<ExtensionRepoEntity>,
    onBack: () -> Unit,
    onImportJsonFile: () -> Unit,
    onSubmitManifestJson: (String) -> Unit,
    onRemoveExtension: (String) -> Unit,
    onAddRepo: (url: String, name: String) -> Unit,
    onRemoveRepo: (String) -> Unit
) {
    val strings = LocalAkariStrings.current
    var repoUrl by remember { mutableStateOf("") }
    var repoName by remember { mutableStateOf("") }
    var manifestJsonInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.extensions) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 90.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "Zero-Trust Declarative Extensions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Every third-party or AI-authored manifest is validated (HTTPS-only, zero executable code) and requires your explicit permission approval before activation.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Installed Adapters (${extensions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(extensions, key = { it.id }) { ext ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "Approved",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${ext.name} v${ext.version}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "${ext.mediaTypesCsv} • ${ext.baseUrl}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Permissions: ${ext.permissionsCsv}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (!ext.id.startsWith("source.akari.")) {
                            IconButton(onClick = { onRemoveExtension(ext.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Uninstall extension")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text("Import or Validate Manifest JSON", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(
                            onClick = onImportJsonFile,
                            modifier = Modifier.testTag("import_extension_json_button")
                        ) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Pick .json Manifest via File Picker")
                        }
                        OutlinedTextField(
                            value = manifestJsonInput,
                            onValueChange = { manifestJsonInput = it },
                            label = { Text("Paste extension manifest JSON") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("extension_json_input")
                        )
                        Button(
                            onClick = {
                                onSubmitManifestJson(manifestJsonInput)
                            },
                            enabled = manifestJsonInput.isNotBlank(),
                            modifier = Modifier.testTag("validate_extension_button")
                        ) {
                            Text("Validate & Review Permissions")
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text("Extension Repositories (${repos.size})", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = repoName,
                            onValueChange = { repoName = it },
                            singleLine = true,
                            label = { Text("Repository Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = repoUrl,
                            onValueChange = { repoUrl = it },
                            singleLine = true,
                            label = { Text("HTTPS Repository Index URL") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onAddRepo(repoUrl, repoName)
                                repoUrl = ""
                                repoName = ""
                            },
                            enabled = repoUrl.isNotBlank()
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Add Repository")
                        }
                        repos.forEach { repo ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(repo.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = repo.url,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onRemoveRepo(repo.url) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove repo")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
