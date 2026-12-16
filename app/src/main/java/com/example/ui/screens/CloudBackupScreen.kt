package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.cloud.findActivity
import com.example.data.security.SecurityManager
import com.example.data.storage.StorageAndSafManager
import com.example.ui.components.AkariSectionHeader
import com.example.ui.components.AkariSquareButton
import com.example.ui.components.AkariSquareCard
import com.example.ui.components.formatRelativeDate
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CloudAndBackupViewModel
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CloudBackupScreen(
    cloudVm: CloudAndBackupViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val uiState by cloudVm.uiState.collectAsStateWithLifecycle()
    val prefs by cloudVm.preferences.collectAsStateWithLifecycle()
    val history by cloudVm.backupHistory.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var passphrase by remember { mutableStateOf("") }
    var restoreLibrary by remember { mutableStateOf(true) }
    var restoreSettings by remember { mutableStateOf(true) }
    var restoreExtensions by remember { mutableStateOf(true) }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            cloudVm.clearMessage()
        }
    }

    val driveResolutionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (activity != null && result.resultCode == Activity.RESULT_OK) {
            cloudVm.handleDriveResolutionResult(activity, result.data)
        } else {
            cloudVm.clearPendingDriveConsent()
        }
    }

    LaunchedEffect(uiState.pendingDriveConsent) {
        uiState.pendingDriveConsent?.let { pending ->
            driveResolutionLauncher.launch(IntentSenderRequest.Builder(pending).build())
        }
    }

    val exportSafLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = mainViewModel.exportBackupJson().toByteArray(Charsets.UTF_8)
                val outBytes = when {
                    passphrase.isNotBlank() -> SecurityManager.encryptWithPassphrase(raw, passphrase)
                    prefs.backupEncrypted -> SecurityManager.encryptBytes(context, raw)
                    else -> raw
                }
                context.contentResolver.openOutputStream(uri)?.use { it.write(outBytes) }
                Toast.makeText(context, "Backup saved via SAF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importSafLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    val decoded = cloudVm.decodeBackupBytes(bytes, passphrase)
                    if (decoded != null) {
                        mainViewModel.repository.importBackupJson(
                            rawJson = decoded,
                            restoreLibrary = restoreLibrary,
                            restoreSettings = restoreSettings,
                            restoreExtensions = restoreExtensions,
                            conflictPolicy = prefs.backupConflictPolicy,
                        ).onSuccess { count ->
                            Toast.makeText(context, "Restored $count title(s)", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(context, "Restore failed: ${err.message}", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(context, "Could not decrypt file; verify passphrase.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Cloud, Drive 15 GB & Living Backup", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("cloud_backup_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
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
            if (uiState.busy) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            // Google Account & Drive 15 GB Card
            item {
                AkariSectionHeader("Google Account & Drive 15 GB")
                Spacer(Modifier.height(6.dp))
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (uiState.signedInUid != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(uiState.displayName ?: "Signed in", fontWeight = FontWeight.Bold)
                                    Text(uiState.email ?: uiState.signedInUid.orEmpty(), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            val ratio = if (prefs.driveQuotaTotalBytes > 0) {
                                (prefs.driveQuotaUsedBytes.toDouble() / prefs.driveQuotaTotalBytes.toDouble()).toFloat().coerceIn(0f, 1f)
                            } else 0f
                            Text(
                                "Drive Quota: ${StorageAndSafManager.formatBytes(prefs.driveQuotaUsedBytes)} / ${StorageAndSafManager.formatBytes(prefs.driveQuotaTotalBytes)}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                            LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AkariSquareButton(
                                    onClick = { activity?.let { cloudVm.authorizeGoogleDrive(it) } },
                                    modifier = Modifier.weight(1f).testTag("cloud_connect_drive"),
                                ) {
                                    Text(if (prefs.driveConnected) "Refresh Drive" else "Connect Drive 15 GB")
                                }
                                AkariSquareButton(
                                    onClick = { cloudVm.signOut(context) },
                                    outlined = true,
                                    modifier = Modifier.weight(1f).testTag("cloud_sign_out"),
                                ) { Text("Sign Out") }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.AccountCircle, contentDescription = null)
                                Text("Sign in with Google to unlock Drive 15 GB AppData sync & Firestore Living Master metadata.", style = MaterialTheme.typography.bodySmall)
                            }
                            AkariSquareButton(
                                onClick = { cloudVm.signInWithGoogle(context) },
                                modifier = Modifier.fillMaxWidth().testTag("cloud_google_sign_in"),
                            ) {
                                Text("Sign In With Google")
                            }
                        }
                    }
                }
            }

            // Living Master Backup & Encryption Controls
            item {
                AkariSectionHeader("Living Master & Encryption")
                Spacer(Modifier.height(6.dp))
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSwitchRow("Auto Hourly Living Master Backup", prefs.livingMasterBackupEnabled) { on ->
                            mainViewModel.updatePreferences { it.copy(livingMasterBackupEnabled = on) }
                        }
                        SettingsSwitchRow("Encrypt Backups (AES-256-GCM)", prefs.backupEncrypted) { on ->
                            cloudVm.updateBackupPreferences { it.copy(backupEncrypted = on) }
                        }
                        OutlinedTextField(
                            value = passphrase,
                            onValueChange = { passphrase = it },
                            label = { Text("Optional Portable Backup Passphrase") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Conflict Resolution Policy", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("MERGE_NEWEST", "OVERWRITE", "KEEP_LOCAL").forEach { policy ->
                                FilterChip(
                                    selected = prefs.backupConflictPolicy == policy,
                                    onClick = { cloudVm.updateBackupPreferences { it.copy(backupConflictPolicy = policy) } },
                                    label = { Text(policy.replace('_', ' ')) },
                                )
                            }
                        }
                        Text("Selective Restore Scope", style = MaterialTheme.typography.labelLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreLibrary, onCheckedChange = { restoreLibrary = it })
                            Text("Library", modifier = Modifier.padding(end = 10.dp))
                            Checkbox(checked = restoreSettings, onCheckedChange = { restoreSettings = it })
                            Text("Settings", modifier = Modifier.padding(end = 10.dp))
                            Checkbox(checked = restoreExtensions, onCheckedChange = { restoreExtensions = it })
                            Text("Extensions")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AkariSquareButton(
                                onClick = { cloudVm.runLivingMasterBackupNow("FULL", passphrase = passphrase) },
                                modifier = Modifier.weight(1f).testTag("backup_run_full"),
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Full Sync Now")
                            }
                            AkariSquareButton(
                                onClick = { cloudVm.runLivingMasterBackupNow("INCREMENTAL", passphrase = passphrase) },
                                outlined = true,
                                modifier = Modifier.weight(1f).testTag("backup_run_incremental"),
                            ) {
                                Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Incremental")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AkariSquareButton(
                                onClick = {
                                    val ext = if (prefs.backupEncrypted || passphrase.isNotBlank()) "akari-enc" else "json"
                                    exportSafLauncher.launch("akari-master.$ext")
                                },
                                outlined = true,
                                modifier = Modifier.weight(1f).testTag("backup_export_saf"),
                            ) {
                                Text("Export to SAF")
                            }
                            AkariSquareButton(
                                onClick = { importSafLauncher.launch(arrayOf("*/*")) },
                                outlined = true,
                                modifier = Modifier.weight(1f).testTag("backup_import_saf"),
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Restore SAF")
                            }
                        }
                    }
                }
            }

            if (uiState.driveFiles.isNotEmpty()) {
                item { AkariSectionHeader("Google Drive AppData Backups (${uiState.driveFiles.size})") }
                items(uiState.driveFiles, key = { it.id }) { file ->
                    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${StorageAndSafManager.formatBytes(file.sizeBytes)} • ${file.modifiedTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            AkariSquareButton(
                                onClick = {
                                    cloudVm.restoreFromDriveFile(file.id, passphrase, restoreLibrary, restoreSettings, restoreExtensions)
                                },
                                outlined = true,
                            ) { Text("Restore") }
                        }
                    }
                }
            }

            item { AkariSectionHeader("Local & Cloud Backup History (${history.size})") }
            if (history.isEmpty() && uiState.cloudBackups.isEmpty()) {
                item { Text("No backup snapshots recorded yet.", style = MaterialTheme.typography.bodySmall) }
            } else {
                items(history, key = { it.id }) { item ->
                    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("v${item.version} • ${item.mode}", fontWeight = FontWeight.Bold)
                                Text(if (item.encrypted) "AES-256" else "Plain JSON", style = MaterialTheme.typography.labelSmall)
                            }
                            Text("${item.destination} • ${item.itemCount} items • ${StorageAndSafManager.formatBytes(item.sizeBytes)}", style = MaterialTheme.typography.bodySmall)
                            Text("SHA-256: ${item.checksumSha256.take(24)}… • ${formatRelativeDate(item.createdAt)}", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFontFamily)
                        }
                    }
                }
            }
        }
    }
}
