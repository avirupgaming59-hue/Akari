package eu.kanade.tachiyomi.ui.screens

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.KeystoreCryptoVault
import akari.core.database.BookmarkRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.SettingsRepository
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.media.AkariThemePreset
import akari.core.media.MediaType
import akari.core.media.ThemeMode
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIProviderHealth
import akari.feature.aicore.OpenAiCompatibleAIProvider
import kotlinx.coroutines.launch

@Composable
fun MoreTab(
    settingsRepository: SettingsRepository,
    onOpenBrowser: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenOcrStudio: () -> Unit,
    onOpenEcosystemManager: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
    onOpenExtensionBuilder: () -> Unit,
    onOpenBackupAndSync: () -> Unit,
    onOpenCloudRuntime: () -> Unit,
    onOpenDownloadsTracking: () -> Unit,
    onOpenPrivacyDashboard: () -> Unit,
    onOpenHistoryBookmarks: () -> Unit,
    onOpenDiagnostics: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tools & Ecosystem", style = MaterialTheme.typography.titleLarge)

        MoreNavCard("Ecosystem Manager (33 Ecosystems)", "Manga, Novel, Anime, JS, OPDS, WASM & Server adapters", Icons.Default.Public, "more_ecosystem", onOpenEcosystemManager)
        MoreNavCard("Runtime Manager (8 Runtimes)", "Install, initialize, verify, or uninstall sandboxed engines", Icons.Default.Memory, "more_runtime", onOpenRuntimeManager)
        MoreNavCard("Extension Manager & AI Builder", "Create, validate, and import .akari/.zip/.json packages", Icons.Default.Extension, "more_ext", onOpenExtensionBuilder)
        MoreNavCard("Universal Browser & DOM", "Inspect web pages, Smart Reader & selectors", Icons.Default.Public, "more_browser", onOpenBrowser)
        MoreNavCard("AI Workspace & Models", "Local ML Kit, Firebase Gemini & BYOK settings", Icons.Default.AutoAwesome, "more_ai", onOpenAiWorkspace)
        MoreNavCard("Manga OCR & Glossary", "On-device bubble detection & translation memory", Icons.Default.Translate, "more_ocr", onOpenOcrStudio)
        MoreNavCard("Downloads & Tracking", "Offline chapters, episodes & progress tracking", Icons.Default.Download, "more_downloads", onOpenDownloadsTracking)
        MoreNavCard("Encrypted Backup & Sync", "AES-256-GCM .akaribk & optional PKCE sync", Icons.Default.Lock, "more_backup", onOpenBackupAndSync)
        MoreNavCard("Cloud Runtime & Workers", "HTTPS worker probes & job logs", Icons.Default.CloudQueue, "more_cloud", onOpenCloudRuntime)
        MoreNavCard("History & Bookmarks", "Reading history and saved chapters", Icons.Default.History, "more_history", onOpenHistoryBookmarks)
        MoreNavCard("Privacy & Security Dashboard", "Consent gates, offline lock & Keystore vault", Icons.Default.Shield, "more_privacy", onOpenPrivacyDashboard)
        MoreNavCard("AI Provider Settings", "Configure Gemini / Keystore BYOK endpoints", Icons.Default.Security, "more_ai_settings", onOpenAiSettings)
        MoreNavCard("System Diagnostics", "Database, runtime health checks & vault telemetry", Icons.Default.Security, "more_diagnostics", onOpenDiagnostics)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Palette, contentDescription = null)
                    Text("Appearance & Theme Studio", style = MaterialTheme.typography.titleMedium)
                }

                val currentPreset = settings?.themePreset ?: AkariThemePreset.TOKYO_NIGHT
                val currentMode = settings?.themeMode ?: ThemeMode.SYSTEM
                val currentAmoled = settings?.isAmoled ?: false

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AkariThemePreset.entries.forEach { preset ->
                        FilterChip(
                            selected = currentPreset == preset,
                            onClick = { scope.launch { settingsRepository.updateTheme(preset, currentMode, currentAmoled) } },
                            label = { Text(preset.name.replace('_', ' ')) },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = currentMode == mode,
                            onClick = { scope.launch { settingsRepository.updateTheme(currentPreset, mode, currentAmoled) } },
                            label = { Text(mode.name) },
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Pure Black AMOLED Surface")
                    Switch(
                        checked = currentAmoled,
                        onCheckedChange = { scope.launch { settingsRepository.updateTheme(currentPreset, currentMode, it) } },
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Show Floating Feature Hub")
                    Switch(
                        checked = settings?.floatingHubVisible ?: true,
                        onCheckedChange = { scope.launch { settingsRepository.setFloatingHubVisible(it) } },
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Require Biometric App Lock")
                    Switch(
                        checked = settings?.biometricLockEnabled ?: false,
                        onCheckedChange = { scope.launch { settingsRepository.setBiometricLock(it) } },
                    )
                }

                Text("App Language", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system" to "System", "en" to "English", "bn" to "বাংলা").forEach { (tag, label) ->
                        FilterChip(
                            selected = (settings?.appLanguageTag ?: "system") == tag,
                            onClick = {
                                scope.launch { settingsRepository.setLanguageTag(tag) }
                                val locales = if (tag == "system") LocaleListCompat.getEmptyLocaleList()
                                else LocaleListCompat.forLanguageTags(tag)
                                AppCompatDelegate.setApplicationLocales(locales)
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        MoreNavCard("About AKARI & Open-Source Attribution", "Apache-2.0 License · Mihon upstream credits", Icons.Default.Info, "more_about") {
            showAboutDialog = true
        }
        Spacer(Modifier.height(72.dp))
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About AKARI") },
            text = {
                Text(
                    "AKARI is a standalone local-first Android media, web intelligence, and hybrid AI application.\n\n" +
                        "Licensed under Apache-2.0. Preserves upstream Mihon / Tachiyomi attribution per LICENSE and NOTICE.md.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun MoreNavCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(tag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AISettingsScreen(
    aiEngine: AIExecutionEngine,
    settingsRepository: SettingsRepository,
    cryptoVault: KeystoreCryptoVault,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)

    var baseUrl by remember(settings?.customOpenAiBaseUrl) {
        mutableStateOf(settings?.customOpenAiBaseUrl ?: "https://api.openai.com/v1")
    }
    var byokApiKey by remember { mutableStateOf("") }
    var hasStoredKey by remember { mutableStateOf(cryptoVault.hasSecret(OpenAiCompatibleAIProvider.SECRET_API_KEY_ID)) }
    var healthList by remember { mutableStateOf<List<AIProviderHealth>>(emptyList()) }
    var statusText by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Providers & Models") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("ai_settings_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AkariStatusPill(
                label = "Session Requests: ${aiEngine.usageTracker.currentSessionCount()} · Tokens: ${settings?.aiTokensUsedTotal ?: 0}",
                icon = Icons.Default.AutoAwesome,
            )

            Text("Select Active Provider & Model", style = MaterialTheme.typography.titleMedium)
            aiEngine.registry.allModels().forEach { model ->
                val selected = settings?.selectedAiProviderId == model.providerId && settings?.selectedAiModelId == model.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    modifier = Modifier.fillMaxWidth().clickable {
                        scope.launch { settingsRepository.selectAiProvider(model.providerId, model.id) }
                    },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(model.displayName, style = MaterialTheme.typography.titleSmall)
                        Text(model.costNotice, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Custom / OpenAI-Compatible Endpoint (BYOK)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        label = { Text("HTTPS Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = byokApiKey,
                        onValueChange = { byokApiKey = it },
                        label = { Text(if (hasStoredKey) "Key Stored in Keystore (Enter to replace)" else "API Key (Encrypted in Keystore)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("byok_key_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    settingsRepository.setCustomOpenAiUrl(baseUrl)
                                    if (byokApiKey.isNotBlank()) {
                                        cryptoVault.storeSecret(OpenAiCompatibleAIProvider.SECRET_API_KEY_ID, byokApiKey.trim())
                                        byokApiKey = ""
                                        hasStoredKey = true
                                    }
                                    statusText = "Endpoint & Keystore vault updated."
                                }
                            },
                            modifier = Modifier.testTag("save_byok_btn"),
                        ) {
                            Text("Save")
                        }
                        if (hasStoredKey) {
                            FilledTonalButton(
                                onClick = {
                                    cryptoVault.deleteSecret(OpenAiCompatibleAIProvider.SECRET_API_KEY_ID)
                                    hasStoredKey = false
                                    statusText = "Stored BYOK API key wiped from Keystore."
                                },
                            ) {
                                Text("Wipe Key")
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = {
                    scope.launch { healthList = aiEngine.healthMonitor.checkAll() }
                },
                modifier = Modifier.fillMaxWidth().testTag("check_ai_health_btn"),
            ) {
                Text("Run Provider Health Check")
            }

            healthList.forEach { h ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${h.displayName}: ${if (h.isAvailable) "ONLINE" else "UNAVAILABLE"}", style = MaterialTheme.typography.titleSmall)
                        Text(h.statusDetail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            statusText?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyDashboardScreen(
    settingsRepository: SettingsRepository,
    cryptoVault: KeystoreCryptoVault,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    var secretIds by remember { mutableStateOf(cryptoVault.listStoredSecretIds()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy & Security Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("privacy_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Strict Offline-Only Lock", style = MaterialTheme.typography.titleMedium)
                            Text("Blocks all cloud AI providers and forces on-device execution.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = settings?.offlineOnlyMode ?: false,
                            onCheckedChange = { scope.launch { settingsRepository.setOfflineOnlyMode(it) } },
                            modifier = Modifier.testTag("privacy_offline_switch"),
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cloud AI Consent", style = MaterialTheme.typography.titleMedium)
                            Text("Allows sending prompts/pages to Gemini or configured BYOK provider.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = settings?.cloudAiConsentGranted ?: false,
                            onCheckedChange = { scope.launch { settingsRepository.setCloudAiConsent(it) } },
                            modifier = Modifier.testTag("privacy_consent_switch"),
                        )
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Android Keystore Encrypted Vault", style = MaterialTheme.typography.titleMedium)
                    Text("Stored keys (${secretIds.size}): ${secretIds.joinToString().ifBlank { "None" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Hardware-backed AES-256-GCM secrets are never included in .akaribk backups.", style = MaterialTheme.typography.labelSmall)
                    FilledTonalButton(
                        onClick = {
                            cryptoVault.clearAllSecrets()
                            secretIds = cryptoVault.listStoredSecretIds()
                        },
                        enabled = secretIds.isNotEmpty(),
                    ) {
                        Text("Wipe All Vault Secrets")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBookmarksScreen(
    libraryRepository: LibraryRepository,
    historyRepository: HistoryRepository,
    bookmarkRepository: BookmarkRepository,
    onOpenReader: (entryId: String, chapterId: String, mediaType: MediaType) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val entries by libraryRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val history by historyRepository.observeRecent().collectAsStateWithLifecycle(emptyList())
    val bookmarks by bookmarkRepository.observeBookmarks().collectAsStateWithLifecycle(emptyList())
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History & Bookmarks") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("history_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (selectedTab == 0 && history.isNotEmpty()) {
                        IconButton(onClick = { scope.launch { historyRepository.clearAll() } }) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear All History")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("History (${history.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Bookmarks (${bookmarks.size})") })
            }
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (selectedTab == 0) {
                    if (history.isEmpty()) {
                        AkariEmptyState(Icons.Default.History, "No Reading History", "Chapters and episodes you open appear here.")
                    } else {
                        history.forEach { item ->
                            val type = runCatching { MediaType.valueOf(item.mediaType) }.getOrDefault(MediaType.MANGA)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onOpenReader(item.libraryEntryId, item.chapterId, type)
                                },
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.mediaTitle, style = MaterialTheme.typography.titleSmall)
                                        Text(item.chapterTitle, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { scope.launch { historyRepository.remove(item.id) } }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (bookmarks.isEmpty()) {
                        AkariEmptyState(Icons.Default.Bookmark, "No Bookmarks", "Tap the bookmark icon inside any reader to save chapters.")
                    } else {
                        bookmarks.forEach { bm ->
                            val parent = entries.firstOrNull { it.id == bm.libraryEntryId }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onOpenReader(bm.libraryEntryId, bm.id, parent?.mediaType ?: MediaType.MANGA)
                                },
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(parent?.title ?: "Series", style = MaterialTheme.typography.titleSmall)
                                        Text(bm.title, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { scope.launch { bookmarkRepository.toggleBookmark(bm.id, false) } }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove Bookmark")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
