package akari.feature.cloudbackup

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.KeystoreCryptoVault
import akari.core.common.SafStorageHelper
import akari.core.database.CloudJobRepository
import akari.core.database.SettingsRepository
import akari.core.database.SyncCheckpointEntity
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariStatusPill
import akari.core.media.AuthMode
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupAndSyncScreen(
    backupEngine: EncryptedBackupEngine,
    settingsRepository: SettingsRepository,
    cloudJobRepository: CloudJobRepository,
    cryptoVault: KeystoreCryptoVault,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val checkpoints by cloudJobRepository.observeCheckpoints().collectAsStateWithLifecycle(emptyList())

    var password by remember { mutableStateOf("") }
    var backupScope by remember { mutableStateOf(BackupScope()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var oauthClientId by remember { mutableStateOf(cryptoVault.readSecret("google_oauth_client_id").orEmpty()) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val pwd = password.toCharArray()
                val res = backupEngine.exportToUri(context, uri, pwd, backupScope)
                pwd.fill('\u0000')
                statusMessage = res.fold(
                    onSuccess = { count -> "Encrypted .akaribk created ($count library entries, zero secrets exported)." },
                    onFailure = { err -> "Backup failed: ${err.localizedMessage}" },
                )
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val pwd = password.toCharArray()
                val res = backupEngine.importFromUri(context, uri, pwd)
                pwd.fill('\u0000')
                statusMessage = res.fold(
                    onSuccess = { sum ->
                        "Restored ${sum.restoredEntries} entries, ${sum.restoredChapters} chapters, ${sum.restoredExtensions} extensions."
                    },
                    onFailure = { err -> "Restore rejected: ${err.localizedMessage}" },
                )
            }
        }
    }

    val backupTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            SafStorageHelper.persistReadWritePermission(context, uri, includeWrite = true)
            scope.launch {
                settingsRepository.setSafBackupTreeUri(uri.toString())
                backupEngine.enforceRollingRetention(
                    context = context,
                    treeUri = uri,
                    keepCount = settings?.rollingBackupRetentionCount ?: 5,
                )
                statusMessage = "Auto-retention folder linked (keeps last ${settings?.rollingBackupRetentionCount ?: 5} backups)."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Encrypted Backup & Sync", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("backup_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(AkariCompactUi.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AkariStatusPill(
                label = "AES-256-GCM · PBKDF2-HMAC-SHA256 · Zero Secrets Exported",
                icon = Icons.Default.Lock,
            )

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Portable Encrypted Backup (.akaribk)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Backup Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().testTag("backup_password_input"),
                    )

                    Text("Backup Scope", style = MaterialTheme.typography.labelMedium)
                    ScopeToggleRow("Library Entries", backupScope.includeLibrary) {
                        backupScope = backupScope.copy(includeLibrary = it)
                    }
                    ScopeToggleRow("Reading & Playback Progress", backupScope.includeProgress) {
                        backupScope = backupScope.copy(includeProgress = it)
                    }
                    ScopeToggleRow("Bookmarks", backupScope.includeBookmarks) {
                        backupScope = backupScope.copy(includeBookmarks = it)
                    }
                    ScopeToggleRow("Theme & Reader Settings", backupScope.includeSettings) {
                        backupScope = backupScope.copy(includeSettings = it)
                    }
                    ScopeToggleRow("Approved Extension Manifests", backupScope.includeExtensions) {
                        backupScope = backupScope.copy(includeExtensions = it)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AkariCompactButton(
                            enabled = password.isNotBlank(),
                            onClick = {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                exportLauncher.launch("akari_backup_$stamp.akaribk")
                            },
                            modifier = Modifier.weight(1f).testTag("create_backup_btn"),
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Create", style = MaterialTheme.typography.labelMedium)
                        }
                        AkariCompactTonalButton(
                            enabled = password.isNotBlank(),
                            onClick = { restoreLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f).testTag("restore_backup_btn"),
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Restore", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    AkariCompactTonalButton(
                        onClick = { backupTreeLauncher.launch(null) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Choose Rolling Retention Folder", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            statusMessage?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(it, modifier = Modifier.padding(AkariCompactUi.CardPadding), style = MaterialTheme.typography.bodySmall)
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Optional Account & Sync Mode", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        "AKARI works 100% locally without an account. Enable sync only if you want multi-device progress checkpoints.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            AuthMode.LOCAL_ONLY to "Mode A: Local Only",
                            AuthMode.OPTIONAL_CLOUD_SYNC to "Mode B: Cloud Sync",
                            AuthMode.PORTABLE_BACKUP to "Mode C: Portable",
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = settings?.authMode == mode,
                                onClick = { scope.launch { settingsRepository.setAuthMode(mode) } },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(28.dp),
                            )
                        }
                    }

                    if (settings?.authMode != AuthMode.LOCAL_ONLY) {
                        OutlinedTextField(
                            value = oauthClientId,
                            onValueChange = {
                                oauthClientId = it
                                cryptoVault.storeSecret("google_oauth_client_id", it)
                            },
                            label = { Text("OAuth 2.0 PKCE Client ID (Stored in Keystore)") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AkariCompactTonalButton(
                            enabled = oauthClientId.isNotBlank(),
                            onClick = {
                                val pkce = PkceOAuthHelper.createChallenge()
                                val url = PkceOAuthHelper.buildGoogleDriveAuthUrl(
                                    clientId = oauthClientId.trim(),
                                    redirectUri = "akari://oauth2redirect",
                                    challenge = pkce,
                                )
                                scope.launch {
                                    cloudJobRepository.saveSyncCheckpoint(
                                        SyncCheckpointEntity(
                                            providerId = settings?.authMode?.name ?: "SYNC",
                                            lastSyncedRevision = System.currentTimeMillis(),
                                            lastSyncedAt = System.currentTimeMillis(),
                                            accountEmail = "PKCE Challenge Ready",
                                        ),
                                    )
                                }
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                        ) {
                            Text("Launch OAuth 2.0 PKCE Consent", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (checkpoints.isNotEmpty()) {
                        Text("Sync Checkpoints", style = MaterialTheme.typography.labelMedium)
                        checkpoints.forEach { cp ->
                            Text(
                                "• ${cp.providerId}: rev ${cp.lastSyncedRevision} (${cp.accountEmail})",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ScopeToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.scale(0.85f))
    }
}
