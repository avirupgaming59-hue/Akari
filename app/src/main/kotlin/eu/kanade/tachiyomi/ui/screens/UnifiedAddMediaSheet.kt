package eu.kanade.tachiyomi.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.SafStorageHelper
import akari.core.database.LibraryRepository
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.feature.extensionbuilder.ExtensionCompatibilityStatus
import akari.feature.extensionbuilder.ExtensionImportPreviewDialog
import akari.feature.extensionbuilder.ExtensionPackageImporter
import akari.feature.extensionbuilder.ExtensionRuntimeManager
import akari.feature.extensionbuilder.PackageInspectionResult
import kotlinx.coroutines.launch
import java.util.UUID

enum class ExtensionFilterMode { ALL, READY, DISABLED_OR_ISSUES }

/**
 * Pure filtering logic shared with automated tests.
 */
fun filterExtensionsForMedia(
    extensions: List<ExtensionManifest>,
    mediaType: MediaType,
    query: String = "",
): List<ExtensionManifest> = extensions.filter { ext ->
    mediaType in ext.mediaTypes && (
        query.isBlank() ||
            ext.name.contains(query, ignoreCase = true) ||
            ext.ecosystem.contains(query, ignoreCase = true)
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedAddMediaSheet(
    mediaType: MediaType,
    runtimeManager: ExtensionRuntimeManager,
    libraryRepository: LibraryRepository,
    onDismiss: () -> Unit,
    onSelectExtension: (ExtensionManifest) -> Unit,
    onOpenEcosystemManager: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
    onCreateOfflineShelf: () -> Unit,
    onMediaImported: (LibraryEntry) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allExtensions by runtimeManager.extensionRepository.observeByMediaType(mediaType)
        .collectAsStateWithLifecycle(emptyList())

    var extQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(ExtensionFilterMode.ALL) }
    var compatMap by remember { mutableStateOf<Map<String, ExtensionCompatibilityStatus>>(emptyMap()) }
    var pendingSafPackage by remember { mutableStateOf<PackageInspectionResult?>(null) }
    var importFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(allExtensions) {
        runtimeManager.seedRequiredRuntimes()
        val resolved = linkedMapOf<String, ExtensionCompatibilityStatus>()
        allExtensions.forEach { ext ->
            resolved[ext.id] = runtimeManager.compatibilityResolver.resolve(ext)
        }
        compatMap = resolved
    }

    val multiFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                var lastSaved: LibraryEntry? = null
                uris.forEachIndexed { idx, uri ->
                    SafStorageHelper.persistReadWritePermission(context, uri, includeWrite = false)
                    val info = SafStorageHelper.inspectDocument(context, uri)
                    val cleanTitle = info.displayName.substringBeforeLast('.').ifBlank { info.displayName }
                    val entryId = UUID.randomUUID().toString()
                    val entry = LibraryEntry(
                        id = entryId,
                        mediaType = mediaType,
                        title = cleanTitle,
                        author = "Local SAF Import",
                        description = "Imported via SAF (${info.mimeType})",
                        localSafUri = uri.toString(),
                    )
                    val chapter = ChapterOrEpisode(
                        id = UUID.randomUUID().toString(),
                        libraryEntryId = entryId,
                        title = if (mediaType == MediaType.ANIME) "Episode ${idx + 1} — ${info.displayName}" else "Chapter ${idx + 1} — ${info.displayName}",
                        number = (idx + 1).toFloat(),
                        localSafUri = uri.toString(),
                        isDownloadedOffline = true,
                    )
                    lastSaved = libraryRepository.upsertDeduped(entry, listOf(chapter))
                }
                lastSaved?.let {
                    onDismiss()
                    onMediaImported(it)
                }
            }
        }
    }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { treeUri: Uri? ->
        if (treeUri != null) {
            scope.launch {
                SafStorageHelper.persistReadWritePermission(context, treeUri, includeWrite = false)
                val children = SafStorageHelper.listTreeChildren(context, treeUri)
                val entryId = UUID.randomUUID().toString()
                val title = treeUri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')?.ifBlank { "Local Folder" } ?: "Local Folder"
                val entry = LibraryEntry(
                    id = entryId,
                    mediaType = mediaType,
                    title = title,
                    author = "Local SAF Folder (${children.size} files)",
                    description = "Imported directory via Storage Access Framework.",
                    localSafUri = treeUri.toString(),
                )
                val chapters = children.take(100).mapIndexed { idx, doc ->
                    ChapterOrEpisode(
                        id = UUID.randomUUID().toString(),
                        libraryEntryId = entryId,
                        title = doc.displayName,
                        number = (idx + 1).toFloat(),
                        localSafUri = doc.uri.toString(),
                        isDownloadedOffline = true,
                    )
                }
                val saved = libraryRepository.upsertDeduped(entry, chapters)
                onDismiss()
                onMediaImported(saved)
            }
        }
    }

    val extPackageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            pendingSafPackage = ExtensionPackageImporter.inspectSafPackage(context, uri)
        }
    }

    val filtered = remember(allExtensions, extQuery, filterMode, compatMap) {
        filterExtensionsForMedia(allExtensions, mediaType, extQuery).filter { ext ->
            val runnable = ext.isEnabled && (compatMap[ext.id]?.isRunnable ?: false)
            when (filterMode) {
                ExtensionFilterMode.ALL -> true
                ExtensionFilterMode.READY -> runnable
                ExtensionFilterMode.DISABLED_OR_ISSUES -> !runnable
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add ${mediaType.name.lowercase().replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.headlineSmall,
            )

            // SECTION 1: INSTALLED EXTENSIONS FIRST
            Text(
                text = "1. Browse Installed Extensions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            OutlinedTextField(
                value = extQuery,
                onValueChange = { extQuery = it },
                placeholder = { Text("Search installed ${mediaType.name.lowercase()} sources…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("unified_add_ext_search"),
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filterMode == ExtensionFilterMode.ALL,
                    onClick = { filterMode = ExtensionFilterMode.ALL },
                    label = { Text("All (${allExtensions.size})") },
                )
                FilterChip(
                    selected = filterMode == ExtensionFilterMode.READY,
                    onClick = { filterMode = ExtensionFilterMode.READY },
                    label = { Text("Ready") },
                )
                FilterChip(
                    selected = filterMode == ExtensionFilterMode.DISABLED_OR_ISSUES,
                    onClick = { filterMode = ExtensionFilterMode.DISABLED_OR_ISSUES },
                    label = { Text("Disabled / Issues") },
                )
            }

            importFeedback?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            if (filtered.isEmpty()) {
                AkariEmptyState(
                    icon = Icons.Default.Extension,
                    title = "No Compatible ${mediaType.name.lowercase().replaceFirstChar { it.uppercase() }} Extensions Installed",
                    message = "Install extensions from Ecosystem Manager, build one with AI Extension Builder, or import an .akari/.zip/.json package below.",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            onOpenEcosystemManager()
                        },
                        modifier = Modifier.weight(1f).testTag("empty_ext_eco_btn"),
                    ) {
                        Icon(Icons.Default.Public, contentDescription = null)
                        Text(" Ecosystems (33)")
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenExtensionManager()
                        },
                        modifier = Modifier.weight(1f).testTag("empty_ext_manage_btn"),
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null)
                        Text(" Manage / AI Build")
                    }
                }
            } else {
                filtered.forEach { ext ->
                    val compat = compatMap[ext.id]
                    val isUsable = ext.isEnabled && (compat?.isRunnable ?: false)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isUsable) {
                                onDismiss()
                                onSelectExtension(ext)
                            }
                            .testTag("add_sheet_ext_${ext.id}"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${ext.name} v${ext.version}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${ext.ecosystem} · ${ext.runtimeId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                AkariStatusPill(
                                    label = when {
                                        !ext.isEnabled -> "Disabled"
                                        isUsable -> "Ready · Tap to Browse"
                                        else -> compat?.summary ?: "Incompatible / Runtime Missing"
                                    },
                                    icon = if (isUsable) Icons.Default.CheckCircle else Icons.Default.Warning,
                                )
                            }
                            if (!isUsable && compat?.runtimeInstalled == false) {
                                OutlinedButton(onClick = {
                                    onDismiss()
                                    onOpenRuntimeManager()
                                }) {
                                    Text("Fix Runtime")
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { extPackageLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.testTag("add_sheet_import_ext_btn"),
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Text(" Import Extension (.akari/.zip/.json)")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenEcosystemManager()
                    },
                ) {
                    Icon(Icons.Default.Public, contentDescription = null)
                    Text(" Browse Ecosystems")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenExtensionManager()
                    },
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Text(" Manage Extensions")
                }
            }

            // VISUAL DIVIDER BETWEEN EXTENSIONS AND LOCAL SAF IMPORT
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            // SECTION 2: LOCAL MEDIA IMPORT (SAF)
            Text(
                text = "2. Import Local ${mediaType.name.lowercase().replaceFirstChar { it.uppercase() }} from Device (SAF)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = when (mediaType) {
                    MediaType.MANGA -> "Supports .CBZ, .CBR, .ZIP, image folders, and individual image files."
                    MediaType.NOVEL -> "Supports .EPUB, .TXT, .HTML, and local document folders."
                    MediaType.ANIME -> "Supports locally stored .MP4, .MKV, .WEBM, and video folders."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val mimes = when (mediaType) {
                            MediaType.MANGA -> arrayOf("application/vnd.comicbook+zip", "application/zip", "image/*", "*/*")
                            MediaType.NOVEL -> arrayOf("application/epub+zip", "text/plain", "text/html", "*/*")
                            MediaType.ANIME -> arrayOf("video/*", "*/*")
                        }
                        multiFileLauncher.launch(mimes)
                    },
                    modifier = Modifier.weight(1f).testTag("saf_import_${mediaType.name.lowercase()}"),
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Text(" Pick Files")
                }
                FilledTonalButton(
                    onClick = { folderLauncher.launch(null) },
                    modifier = Modifier.weight(1f).testTag("saf_folder_${mediaType.name.lowercase()}"),
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null)
                    Text(" Pick Folder")
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onCreateOfflineShelf()
                },
                modifier = Modifier.fillMaxWidth().testTag("create_entry_${mediaType.name.lowercase()}"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" Create Local Offline Shelf Entry")
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    pendingSafPackage?.let { inspection ->
        ExtensionImportPreviewDialog(
            inspection = inspection,
            onDismiss = { pendingSafPackage = null },
            onApproveInstall = { approved ->
                scope.launch {
                    runtimeManager.seedRequiredRuntimes()
                    runtimeManager.lifecycleManager.installOrUpdate(
                        manifest = approved,
                        packageFiles = inspection.extractedFiles,
                    )
                    importFeedback = "Installed '${approved.name}' from device storage."
                    pendingSafPackage = null
                }
            },
        )
    }
}
