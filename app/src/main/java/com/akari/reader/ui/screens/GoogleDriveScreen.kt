package com.akari.reader.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.data.cloud.DriveFileItem
import com.akari.reader.data.cloud.GoogleDriveManager
import com.akari.reader.ui.components.AkariSquareCard
import com.akari.reader.ui.components.AkariTopBar
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import com.akari.reader.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleDriveScreen(
    mainViewModel: MainViewModel,
    onStreamDriveVideo: (fileId: String, title: String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val connected by mainViewModel.driveConnected.collectAsStateWithLifecycle()
    val files by mainViewModel.driveFiles.collectAsStateWithLifecycle()
    val folderStack by mainViewModel.driveFolderStack.collectAsStateWithLifecycle()
    val nextPageToken by mainViewModel.driveNextPageToken.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.driveBusy.collectAsStateWithLifecycle()
    val statusMsg by mainViewModel.driveStatusMessage.collectAsStateWithLifecycle()
    val consentSender by mainViewModel.driveConsentSender.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var showBackupPassphraseDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = folderStack.size > 1) {
        mainViewModel.navigateDriveUp()
    }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            mainViewModel.handleDriveAuthResult(result.data)
        }
    }

    LaunchedEffect(consentSender) {
        val sender = consentSender ?: return@LaunchedEffect
        consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
        mainViewModel.consumeDriveConsentSender()
    }

    val tokens = LocalAkariDesignTokens.current
    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text("Google Drive Cloud") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (folderStack.size > 1) mainViewModel.navigateDriveUp() else onBack()
                        },
                        modifier = Modifier.testTag("drive_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (connected) {
                        IconButton(
                            onClick = { showBackupPassphraseDialog = true },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("drive_upload_backup_button"),
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = "Upload encrypted backup")
                        }
                        IconButton(
                            onClick = { mainViewModel.loadDriveFiles(searchQuery = searchQuery) },
                            enabled = !isBusy,
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh Drive listing")
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            item {
                AkariSquareCard(
                    containerColor = if (connected) tokens.colors.highlightColor else tokens.colors.cardBackground,
                    borderColor = if (connected) tokens.colors.primaryAccent else tokens.colors.borderColor,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (connected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = null,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (connected) "Google Drive Connected" else "Connect Google Drive",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Requests only drive.file and drive.readonly via official Play Services consent. Tokens remain encrypted on-device.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!connected) {
                                Button(
                                    onClick = { mainViewModel.startDriveAuthorization() },
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("drive_connect_button"),
                                ) {
                                    Icon(Icons.Filled.Security, contentDescription = null)
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Authorize Drive")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { mainViewModel.disconnectDrive() },
                                    modifier = Modifier.testTag("drive_disconnect_button"),
                                ) {
                                    Text("Disconnect")
                                }
                            }
                            TextButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GoogleDriveManager.REVOCATION_SETTINGS_URL))
                                    runCatching { context.startActivity(intent) }
                                },
                            ) {
                                Text("Revoke in Google")
                            }
                        }
                    }
                }
            }

            if (statusMsg != null) {
                item {
                    AkariSquareCard(
                        containerColor = tokens.colors.secondarySurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = statusMsg.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            if (connected) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search Google Drive") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("drive_search_input"),
                        )
                        Button(
                            onClick = { mainViewModel.loadDriveFiles(searchQuery = searchQuery) },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("drive_search_button"),
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = "Search")
                        }
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        folderStack.forEachIndexed { idx, crumb ->
                            TextButton(
                                onClick = {
                                    if (idx < folderStack.lastIndex) {
                                        mainViewModel.loadDriveFiles(folderId = crumb.id)
                                    }
                                },
                            ) {
                                Text(if (idx == 0) crumb.name else "/ ${crumb.name}")
                            }
                        }
                    }
                }

                items(files, key = { it.id }) { item ->
                    DriveFileRow(
                        item = item,
                        onOpenFolder = { mainViewModel.openDriveFolder(item) },
                        onImport = { mainViewModel.importDriveFileToLibrary(item) },
                        onStream = { onStreamDriveVideo(item.id, item.name) },
                    )
                }

                if (nextPageToken != null) {
                    item {
                        OutlinedButton(
                            onClick = { mainViewModel.loadDriveFiles(appendPageToken = nextPageToken) },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Load More Files")
                        }
                    }
                }
            }
        }
    }

    if (showBackupPassphraseDialog) {
        var passphrase by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBackupPassphraseDialog = false },
            title = { Text("Upload Encrypted Backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Creates an AES-256-GCM .akarienc archive (excluding API keys & OAuth tokens) in AKARI Backups.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text("Passphrase (min 8 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mainViewModel.uploadEncryptedBackupToDrive(passphrase)
                        showBackupPassphraseDialog = false
                    },
                    enabled = passphrase.length >= 8,
                ) {
                    Text("Upload")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showBackupPassphraseDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun DriveFileRow(
    item: DriveFileItem,
    onOpenFolder: () -> Unit,
    onImport: () -> Unit,
    onStream: () -> Unit,
) {
    val context = LocalContext.current
    val isVideo = item.mimeType.startsWith("video/") ||
        item.name.endsWith(".mp4", true) ||
        item.name.endsWith(".mkv", true) ||
        item.name.endsWith(".webm", true)

    AkariSquareCard(
        onClick = if (item.isFolder) onOpenFolder else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = if (item.isFolder) Icons.Filled.Folder else Icons.Filled.InsertDriveFile,
                    contentDescription = null,
                    tint = if (item.isFolder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val meta = if (item.isFolder) "Folder" else "${Formatter.formatFileSize(context, item.sizeBytes)} • ${item.mimeType}"
                    Text(
                        meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!item.isFolder) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isVideo) {
                        IconButton(onClick = onStream) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Stream video from Drive")
                        }
                    }
                    IconButton(onClick = onImport) {
                        Icon(Icons.Filled.Download, contentDescription = "Import file to AKARI library")
                    }
                }
            }
        }
    }
}
