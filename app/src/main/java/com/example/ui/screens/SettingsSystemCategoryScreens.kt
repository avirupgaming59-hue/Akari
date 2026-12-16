package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.local.AppPreferencesState
import com.example.data.security.SecurityManager
import com.example.data.storage.StorageAndSafManager
import com.example.ui.components.AkariSectionHeader
import com.example.ui.components.AkariSquareButton
import com.example.ui.components.AkariSquareCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UniversalViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemSettingsCategoryContent(
    categoryKey: String,
    prefs: AppPreferencesState,
    mainViewModel: MainViewModel,
    universalViewModel: UniversalViewModel,
    onOpenCloudBackup: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenUniversalRepositories: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    when (categoryKey) {
        "storage_saf" -> {
            val overview by mainViewModel.storageOverview.collectAsStateWithLifecycle()
            LaunchedEffect(prefs.sdCardPreferred) { mainViewModel.refreshStorageOverview() }

            val safLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocumentTree(),
            ) { uri ->
                if (uri != null) {
                    mainViewModel.persistSafFolder(uri)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AkariSectionHeader("Android 11+ SAF & SD Card Vault")
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Active Folder: ${prefs.safFolderDisplayName}", fontWeight = FontWeight.SemiBold)
                        overview?.let { stats ->
                            Text(
                                "Device Available: ${StorageAndSafManager.formatBytes(stats.availableDeviceBytes)} / ${StorageAndSafManager.formatBytes(stats.totalDeviceBytes)}" +
                                    if (stats.isLowStorage) " (LOW STORAGE)" else "",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text("AKARI Usage: ${StorageAndSafManager.formatBytes(stats.akariUsedBytes)}", style = MaterialTheme.typography.bodySmall)
                            HorizontalDivider()
                            stats.categories.forEach { cat ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${cat.label} (${cat.fileCount})", style = MaterialTheme.typography.bodySmall)
                                    Text(StorageAndSafManager.formatBytes(cat.sizeBytes), style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFontFamily)
                                }
                            }
                        }
                    }
                }
                AkariSquareButton(onClick = { safLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().testTag("storage_pick_saf")) {
                    Text("Pick SAF Download Directory")
                }
                SettingsSwitchRow("Prefer External SD Card Volume", prefs.sdCardPreferred) { on ->
                    mainViewModel.updatePreferences { it.copy(sdCardPreferred = on) }
                }
                SettingsSwitchRow("Auto-Clean Cache on Schedule", prefs.autoCleanCache) { on ->
                    mainViewModel.updatePreferences { it.copy(autoCleanCache = on) }
                }
                Text("Image Cache Limit: ${prefs.imageCacheLimitMb} MB")
                Slider(
                    value = prefs.imageCacheLimitMb.toFloat(),
                    onValueChange = { v -> mainViewModel.updatePreferences { it.copy(imageCacheLimitMb = v.roundToInt()) } },
                    valueRange = 50f..1000f,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AkariSquareButton(onClick = mainViewModel::clearImageCache, outlined = true, modifier = Modifier.weight(1f)) {
                        Text("Clear Cache")
                    }
                    AkariSquareButton(onClick = mainViewModel::clearAllDownloads, outlined = true, modifier = Modifier.weight(1f)) {
                        Text("Clear Downloads")
                    }
                }
            }
        }

        "security_lock" -> {
            var showPinDialog by remember { mutableStateOf(false) }
            val bioAvailable = remember { SecurityManager.isBiometricAvailable(context) }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AkariSectionHeader("App Lock & Privacy")
                SettingsSwitchRow("Enable App Lock Gate", prefs.appLockEnabled) { on ->
                    if (on && prefs.pinHash.isNullOrBlank()) {
                        showPinDialog = true
                    } else if (!on) {
                        mainViewModel.disableAppLock()
                    } else {
                        mainViewModel.updatePreferences { it.copy(appLockEnabled = true) }
                    }
                }
                SettingsSwitchRow(
                    "Biometric / Device Credential Unlock" + if (!bioAvailable) " (Unavailable)" else "",
                    prefs.biometricLockEnabled,
                ) { on ->
                    if (bioAvailable) {
                        mainViewModel.updatePreferences { it.copy(biometricLockEnabled = on, appLockEnabled = it.appLockEnabled || on) }
                    } else {
                        mainViewModel.postMessage("Biometric hardware not enrolled on this device")
                    }
                }
                SettingsSwitchRow("Block Screenshots & Recents Preview (FLAG_SECURE)", prefs.blockScreenshots) { on ->
                    mainViewModel.updatePreferences { it.copy(blockScreenshots = on) }
                }
                SettingsSwitchRow("Incognito Reading Mode", prefs.incognitoMode) { mainViewModel.setIncognitoMode(it) }

                Text("Auto-Lock Timeout After Backgrounding")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Immediate", 30 to "30s", 60 to "1 min", 300 to "5 min").forEach { (sec, lbl) ->
                        FilterChip(
                            selected = prefs.autoLockTimeoutSec == sec,
                            onClick = { mainViewModel.updatePreferences { it.copy(autoLockTimeoutSec = sec) } },
                            label = { Text(lbl) },
                        )
                    }
                }
                AkariSquareButton(onClick = { showPinDialog = true }, outlined = true, modifier = Modifier.fillMaxWidth().testTag("security_set_pin")) {
                    Text(if (prefs.pinHash == null) "Set 4+ Digit PIN" else "Change Security PIN")
                }
            }

            if (showPinDialog) {
                var pinInput by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showPinDialog = false },
                    title = { Text("Set App Lock PIN") },
                    text = {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinInput = it },
                            label = { Text("4–8 Digit Numeric PIN") },
                            singleLine = true,
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            mainViewModel.saveAppLockPin(pinInput)
                            showPinDialog = false
                        }) { Text("Save PIN") }
                    },
                    dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } },
                )
            }
        }

        "connection" -> {
            val connResult by mainViewModel.connectivityResult.collectAsStateWithLifecycle()
            var host by remember(prefs.proxyHost) { mutableStateOf(prefs.proxyHost) }
            var port by remember(prefs.proxyPort) { mutableStateOf(prefs.proxyPort.toString()) }
            var userAgent by remember(prefs.customUserAgent) { mutableStateOf(prefs.customUserAgent) }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AkariSectionHeader("Network, Proxy & DoH")
                SettingsSwitchRow("Offline Mode (Block Remote Traffic)", prefs.offlineMode) { on ->
                    mainViewModel.updatePreferences { it.copy(offlineMode = on) }
                }
                SettingsSwitchRow("Wi-Fi Only Downloads", prefs.wifiOnlyDownloads) { on ->
                    mainViewModel.updatePreferences { it.copy(wifiOnlyDownloads = on) }
                }
                SettingsSwitchRow("Prefer DNS-over-HTTPS (DoH)", prefs.dohEnabled) { on ->
                    mainViewModel.updatePreferences { it.copy(dohEnabled = on) }
                }
                SettingsSwitchRow("HTTP Proxy Enabled", prefs.proxyEnabled) { on ->
                    mainViewModel.updatePreferences { it.copy(proxyEnabled = on) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Proxy Host") }, singleLine = true, modifier = Modifier.weight(2f))
                    OutlinedTextField(value = port, onValueChange = { port = it.filter(Char::isDigit) }, label = { Text("Port") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = userAgent, onValueChange = { userAgent = it }, label = { Text("Custom User-Agent") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Request Timeout: ${prefs.requestTimeoutSec}s")
                Slider(value = prefs.requestTimeoutSec.toFloat(), onValueChange = { v -> mainViewModel.updatePreferences { it.copy(requestTimeoutSec = v.roundToInt()) } }, valueRange = 5f..60f)
                Text("Retry Count: ${prefs.retryCount}")
                Slider(value = prefs.retryCount.toFloat(), onValueChange = { v -> mainViewModel.updatePreferences { it.copy(retryCount = v.roundToInt()) } }, valueRange = 0f..5f, steps = 4)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AkariSquareButton(
                        onClick = {
                            mainViewModel.updatePreferences {
                                it.copy(
                                    proxyHost = host.trim(),
                                    proxyPort = port.toIntOrNull()?.coerceIn(1, 65535) ?: 8080,
                                    customUserAgent = userAgent.trim().ifBlank { "AKARI-Android/1.0" },
                                )
                            }
                            mainViewModel.postMessage("Connection config saved")
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Save") }
                    AkariSquareButton(onClick = mainViewModel::testConnectivity, outlined = true, modifier = Modifier.weight(1f)) {
                        Text("Test Ping")
                    }
                }
                connResult?.let { res ->
                    Text(res.statusText, style = MaterialTheme.typography.bodySmall, color = if (res.reachable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                }
            }
        }

        "universal_hub" -> {
            val u = prefs.universalSettings
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AkariSectionHeader("33 Extension Ecosystems & Safety")
                SettingsSwitchRow("Show Unsupported Foreign Entries", u.showIncompatibleExtensions) { on ->
                    universalViewModel.updateUniversalSettings(u.copy(showIncompatibleExtensions = on))
                }
                SettingsSwitchRow("Mihon Legacy Source Compatibility", u.mihonLegacyCompat) { on ->
                    universalViewModel.updateUniversalSettings(u.copy(mihonLegacyCompat = on))
                }
                SettingsSwitchRow("Enforce SHA-256 Key Pinning on Sync", u.requirePinnedSignatures) { on ->
                    universalViewModel.updateUniversalSettings(u.copy(requirePinnedSignatures = on))
                }
                SettingsSwitchRow("SCANCORE OCR Bridge Enabled", u.scancoreOcrEnhance) { on ->
                    universalViewModel.updateUniversalSettings(u.copy(scancoreOcrEnhance = on))
                }
                Text("Crash Circuit Breaker Threshold: ${u.maxCrashThreshold} faults")
                Slider(value = u.maxCrashThreshold.toFloat(), onValueChange = { v -> universalViewModel.updateUniversalSettings(u.copy(maxCrashThreshold = v.roundToInt())) }, valueRange = 1f..10f)
                AkariSquareButton(onClick = onOpenExtensionManager, modifier = Modifier.fillMaxWidth()) {
                    Text("Open 33-Ecosystem Extension Manager & Builder")
                }
                AkariSquareButton(onClick = onOpenUniversalRepositories, outlined = true, modifier = Modifier.fillMaxWidth()) {
                    Text("Manage Signed Repositories")
                }
            }
        }

        "diagnostics" -> {
            val integrity by mainViewModel.dbIntegrityReport.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { mainViewModel.runDatabaseIntegrityCheck() }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AkariSectionHeader("Database & Performance Diagnostics")
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(integrity ?: "Checking Room SQLite integrity…", style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFontFamily)
                        Text("Backup Schema v2 • WorkManager Hourly Sync: ${if (prefs.livingMasterBackupEnabled) "Active" else "Paused"}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                AkariSquareButton(onClick = mainViewModel::runDatabaseIntegrityCheck, modifier = Modifier.fillMaxWidth()) {
                    Text("Re-run PRAGMA integrity_check")
                }
                AkariSquareButton(onClick = onOpenCloudBackup, outlined = true, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Backup & Drive Console")
                }
            }
        }

        else -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AkariSectionHeader("Developer & Diagnostic Export")
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Package: ${BuildConfig.APPLICATION_ID}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                        Text("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                        Text("Preferences Schema: v${prefs.schemaVersion}", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                        Text("Active Theme: ${prefs.themeMode.label} (${prefs.cornerRadiusDp}dp square)", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall)
                    }
                }
                AkariSquareButton(
                    onClick = {
                        scope.launch {
                            val dump = mainViewModel.exportSettingsJson()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "AKARI Diagnostic Config")
                                putExtra(Intent.EXTRA_TEXT, dump.take(4000))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Diagnostic Config"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Share Diagnostic Snapshot") }
            }
        }
    }
}
