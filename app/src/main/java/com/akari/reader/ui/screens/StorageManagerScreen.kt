package com.akari.reader.ui.screens

import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.core.model.StorageBackend
import com.akari.reader.ui.components.AkariSquareCard
import com.akari.reader.ui.components.AkariTopBar
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import com.akari.reader.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageManagerScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val storagePrefs by mainViewModel.storagePreferences.collectAsStateWithLifecycle()
    val report by mainViewModel.storageReport.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.storageBusy.collectAsStateWithLifecycle()
    val statusBanner by mainViewModel.statusBanner.collectAsStateWithLifecycle()

    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        mainViewModel.refreshStorageInspection()
    }

    val safTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) {
            mainViewModel.selectSafTreeUri(uri)
        }
    }

    val tokens = LocalAkariDesignTokens.current
    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text("AKARI Storage Manager") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("storage_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { mainViewModel.refreshStorageInspection() },
                        enabled = !isBusy,
                        modifier = Modifier.testTag("storage_refresh_button"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh storage report")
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
            if (statusBanner != null) {
                item {
                    AkariSquareCard(
                        containerColor = tokens.colors.highlightColor,
                        borderColor = tokens.colors.primaryAccent,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = statusBanner.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            if (report?.safMissingWarning == true) {
                item {
                    AkariSquareCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        borderColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                            Text(
                                text = "Linked SD / SAF folder is unreachable or permission was revoked. Re-select it or switch to Internal storage.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            item {
                val r = report
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "Active Root: ${storagePrefs.activeBackend.label}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        }
                        if (r != null) {
                            Text(
                                text = r.activeRootLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val usedRatio = if (r.internalTotalBytes > 0L) {
                                ((r.internalTotalBytes - r.internalFreeBytes).toFloat() / r.internalTotalBytes.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            LinearProgressIndicator(
                                progress = { usedRatio },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "AKARI Managed: ${Formatter.formatFileSize(context, r.totalAkariBytes)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "Free: ${Formatter.formatFileSize(context, r.internalFreeBytes)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text("Storage Location & SAF SD Card", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = storagePrefs.activeBackend == StorageBackend.INTERNAL,
                                onClick = { mainViewModel.switchStorageBackend(StorageBackend.INTERNAL) },
                                label = { Text("Internal AKARI") },
                            )
                            FilterChip(
                                selected = storagePrefs.activeBackend == StorageBackend.EXTERNAL_SAF,
                                onClick = { mainViewModel.switchStorageBackend(StorageBackend.EXTERNAL_SAF) },
                                leadingIcon = { Icon(Icons.Filled.SdStorage, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("SD / External SAF") },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { safTreeLauncher.launch(null) },
                                modifier = Modifier.testTag("storage_pick_saf_button"),
                            ) {
                                Icon(Icons.Filled.CreateNewFolder, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Choose SAF Folder")
                            }
                            OutlinedButton(
                                onClick = { mainViewModel.migrateInternalToSaf() },
                                enabled = !isBusy && storagePrefs.safTreeUri.isNotBlank(),
                                modifier = Modifier.testTag("storage_migrate_button"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Copy to SAF")
                            }
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text("Cache & Space Limits", style = MaterialTheme.typography.titleMedium)
                        Text("Cache Limit: ${storagePrefs.cacheCapMb} MB")
                        Slider(
                            value = storagePrefs.cacheCapMb.toFloat(),
                            onValueChange = { mb ->
                                mainViewModel.updateStoragePreferences { it.copy(cacheCapMb = mb.toInt()) }
                            },
                            valueRange = 50f..2048f,
                        )
                        Text("Low-Space Warning Threshold: ${storagePrefs.largeDownloadWarningMb} MB")
                        Slider(
                            value = storagePrefs.largeDownloadWarningMb.toFloat(),
                            onValueChange = { mb ->
                                mainViewModel.updateStoragePreferences { it.copy(largeDownloadWarningMb = mb.toInt()) }
                            },
                            valueRange = 50f..1000f,
                        )
                        Button(
                            onClick = { mainViewModel.clearStorageCaches() },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("storage_clear_cache_button"),
                        ) {
                            Icon(Icons.Filled.CleaningServices, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                "Clear Image & Temp Cache (${
                                    Formatter.formatFileSize(context, report?.imageCacheBytes ?: 0L)
                                })",
                            )
                        }
                    }
                }
            }

            val folderStats = report?.folderStats.orEmpty()
            if (folderStats.isNotEmpty()) {
                item {
                    Text("Managed AKARI Folders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(folderStats, key = { it.folderName }) { stat ->
                    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("AKARI/${stat.folderName}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${stat.fileCount} file(s)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(Formatter.formatFileSize(context, stat.byteCount), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            val duplicates = report?.duplicates.orEmpty()
            if (duplicates.isNotEmpty()) {
                item {
                    Text("Duplicate Files Detected (SHA-256)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(duplicates, key = { it.sha256 }) { dup ->
                    AkariSquareCard(
                        containerColor = tokens.colors.highlightColor,
                        borderColor = tokens.colors.primaryAccent,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Text(
                                text = "${dup.displayName} (${dup.fileLocations.size} copies • ${Formatter.formatFileSize(context, dup.wastedBytes)} extra)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = dup.fileLocations.joinToString("\n"),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
