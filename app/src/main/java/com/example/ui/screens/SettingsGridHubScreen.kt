package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AkariSectionHeader
import com.example.ui.components.AkariSettingsGridTile
import com.example.ui.components.AkariSquareButton
import com.example.ui.components.AkariSquareCard
import com.example.ui.theme.LocalAkariDesignTokens
import com.example.ui.viewmodel.MainViewModel
import com.example.universal.AkariSettingsValidator
import kotlinx.coroutines.launch

data class SettingsGridEntry(
    val key: String,
    val title: String,
    val badge: String?,
    val icon: ImageVector,
    val keywords: List<String>,
)

val AkariSettingsCatalog = listOf(
    SettingsGridEntry("appearance", "Theme", "UI", Icons.Rounded.Palette, listOf("light", "dark", "e-ink", "square", "border", "white", "font", "color", "animation")),
    SettingsGridEntry("library", "Library", null, Icons.Rounded.CollectionsBookmark, listOf("sort", "auto update", "duplicate", "category", "tracker", "grid")),
    SettingsGridEntry("manga_reader", "Manga", null, Icons.AutoMirrored.Rounded.MenuBook, listOf("rtl", "ltr", "double page", "crop", "scale", "tap zone", "volume", "contrast")),
    SettingsGridEntry("novel_reader", "Novel", "TTS", Icons.Rounded.AutoAwesome, listOf("epub", "txt", "pdf", "font", "tts", "line spacing", "margins", "dictionary")),
    SettingsGridEntry("video_player", "Video", "Media3", Icons.Rounded.PlayCircle, listOf("anime", "subtitle", "pip", "speed", "aspect", "audio", "skip intro")),
    SettingsGridEntry("universal_hub", "Universal", "33", Icons.Rounded.Hub, listOf("mihon", "tachiyomi", "aniyomi", "fushi", "tsuki", "scancore", "extension", "adapter")),
    SettingsGridEntry("storage_saf", "Storage", "SAF", Icons.Rounded.Storage, listOf("sd card", "saf", "cache", "downloads", "cleanup", "android 11")),
    SettingsGridEntry("backup_drive", "Backup", "15GB", Icons.Rounded.Backup, listOf("drive", "living master", "restore", "encryption", "snapshot", "export")),
    SettingsGridEntry("account_sync", "Account", "Google", Icons.Rounded.AccountCircle, listOf("google sign-in", "cloud", "sync", "anilist", "mal")),
    SettingsGridEntry("security_lock", "Security", "AES", Icons.Rounded.Lock, listOf("biometric", "pin", "app lock", "flag_secure", "screenshot", "incognito")),
    SettingsGridEntry("interface_nav", "Interface", "5x", Icons.Rounded.ViewQuilt, listOf("5-column", "compact", "gesture", "status bar", "orientation")),
    SettingsGridEntry("connection", "Network", "DoH", Icons.Rounded.Wifi, listOf("proxy", "timeout", "retry", "dns", "user agent", "offline", "wifi")),
    SettingsGridEntry("ai_ocr", "AI & OCR", "Gemini", Icons.Rounded.Search, listOf("ocr", "translate", "gemini", "ml kit", "custom key")),
    SettingsGridEntry("diagnostics", "Speed", "RAM", Icons.Rounded.Speed, listOf("performance", "database", "integrity", "low ram", "battery")),
    SettingsGridEntry("developer", "Dev", "Logs", Icons.Rounded.DeveloperMode, listOf("debug", "json", "schema", "crash", "test")),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsGridHubScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenCloudBackup: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenUniversalRepositories: () -> Unit,
) {
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = LocalAkariDesignTokens.current

    var searchQuery by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = mainViewModel.exportSettingsJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(raw.toByteArray(Charsets.UTF_8)) }
                Toast.makeText(context, "Settings JSON exported", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!raw.isNullOrBlank()) mainViewModel.importSettingsJson(raw)
            }
        }
    }

    val conflicts = remember(prefs) {
        buildList {
            addAll(AkariSettingsValidator.validateConflicts(prefs.universalSettings))
            if (prefs.offlineMode && prefs.autoUpdateLibrary) {
                add("Offline Mode is enabled while Library Auto-Update is on; remote checks will pause.")
            }
            if (prefs.appLockEnabled && prefs.pinHash.isNullOrBlank() && !prefs.biometricLockEnabled) {
                add("App Lock is active without a PIN or Biometric unlock method; set a PIN in Security.")
            }
        }
    }

    val filteredEntries = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            AkariSettingsCatalog
        } else {
            AkariSettingsCatalog.filter { entry ->
                entry.title.contains(q, ignoreCase = true) ||
                    entry.keywords.any { it.contains(q, ignoreCase = true) }
            }
        }
    }

    val columns = if (prefs.fiveColumnSettingsGrid) 5 else 3

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.more_settings), fontWeight = FontWeight.Bold)
                        Text(
                            "Schema v${prefs.schemaVersion} • ${if (prefs.fiveColumnSettingsGrid) "5-Column Square Grid" else "3-Column Grid"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search all 23 settings domains (e.g. e-ink, tts, saf, proxy)…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_search_input"),
            )

            if (conflicts.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Settings Conflict Check", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onErrorContainer)
                        conflicts.forEach { issue ->
                            Text("• $issue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            AkariSectionHeader(
                title = "Universal Control Grid",
                trailing = "${filteredEntries.size} modules",
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("settings_five_column_grid"),
            ) {
                items(filteredEntries, key = { it.key }) { item ->
                    AkariSettingsGridTile(
                        title = item.title,
                        subtitle = null,
                        icon = item.icon,
                        badge = item.badge,
                        testTag = "settings_tile_${item.key}",
                        onClick = {
                            when (item.key) {
                                "backup_drive", "account_sync" -> onOpenCloudBackup()
                                else -> onOpenCategory(item.key)
                            }
                        },
                    )
                }
            }

            // Quick Actions & Settings Management Strip
            AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AkariSquareButton(
                            onClick = onOpenExtensionManager,
                            outlined = true,
                            modifier = Modifier.weight(1f).testTag("settings_open_ext_manager"),
                        ) {
                            Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ext Hub (33)", maxLines = 1)
                        }
                        AkariSquareButton(
                            onClick = onOpenUniversalRepositories,
                            outlined = true,
                            modifier = Modifier.weight(1f).testTag("settings_open_repos"),
                        ) {
                            Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Repos", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AkariSquareButton(
                            onClick = { exportSettingsLauncher.launch("akari-settings.json") },
                            outlined = true,
                            modifier = Modifier.weight(1f).testTag("settings_export_json"),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export JSON", maxLines = 1)
                        }
                        AkariSquareButton(
                            onClick = { importSettingsLauncher.launch(arrayOf("application/json")) },
                            outlined = true,
                            modifier = Modifier.weight(1f).testTag("settings_import_json"),
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Import JSON", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AkariSquareButton(
                            onClick = mainViewModel::resetTheme,
                            outlined = true,
                            modifier = Modifier.weight(1f).testTag("settings_reset_theme"),
                        ) {
                            Text("Reset Theme", maxLines = 1)
                        }
                        AkariSquareButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.weight(1f).testTag("settings_reset_all"),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset All", maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Restore Default Settings?") },
            text = { Text("This resets appearance, reader, player, connection, and AI preferences to factory defaults while keeping your library intact.") },
            confirmButton = {
                Button(
                    onClick = {
                        mainViewModel.resetAllSettings()
                        showResetConfirm = false
                    },
                ) { Text("Restore Defaults") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
