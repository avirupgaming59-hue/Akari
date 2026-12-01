package eu.kanade.tachiyomi.ui.screens

import akari.core.common.KeystoreCryptoVault
import akari.core.database.DownloadRepository
import akari.core.database.EcosystemStateRepository
import akari.core.database.ExtensionRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.JetBrainsMonoFontFamily
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.feature.aicore.AIExecutionEngine
import akari.feature.extensionbuilder.DeclarativeJsoupRuntimeAdapter
import akari.feature.extensionbuilder.EcosystemRegistry
import akari.feature.extensionbuilder.ExtensionCompatibilityStatus
import akari.feature.extensionbuilder.ExtensionRuntimeManager
import akari.feature.extensionbuilder.ExtensionRuntimeRegistry
import akari.feature.extensionbuilder.QuickJsRuntimeAdapter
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceHealthAndRepoScreen(
    extensionRepository: ExtensionRepository,
    ecosystemStateRepository: EcosystemStateRepository,
    runtimeManager: ExtensionRuntimeManager,
    onNavigateBack: () -> Unit,
    onOpenEcosystemManager: () -> Unit,
    onOpenExtensionBuilder: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val extensions by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val ecoStates by ecosystemStateRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    var compatMap by remember { mutableStateOf<Map<String, ExtensionCompatibilityStatus>>(emptyMap()) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(extensions) {
        runtimeManager.seedRequiredRuntimes()
        val resolved = linkedMapOf<String, ExtensionCompatibilityStatus>()
        extensions.forEach { ext ->
            resolved[ext.id] = runtimeManager.compatibilityResolver.resolve(ext)
        }
        compatMap = resolved
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Source Health & Repositories", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("source_health_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AkariCompactUi.ScreenPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AkariCompactTonalButton(onClick = onOpenEcosystemManager) {
                        Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Ecosystems (${EcosystemRegistry.allEcosystems.size})", style = MaterialTheme.typography.labelMedium)
                    }
                    AkariCompactOutlinedButton(onClick = onOpenRuntimeManager) {
                        Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Runtimes (${ExtensionRuntimeRegistry.runtimes.size})", style = MaterialTheme.typography.labelMedium)
                    }
                    AkariCompactOutlinedButton(onClick = onOpenExtensionBuilder) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" AI Builder", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            feedback?.let { msg ->
                item {
                    AkariStatusPill(label = msg, icon = Icons.Default.HealthAndSafety)
                }
            }

            if (extensions.isEmpty()) {
                item {
                    AkariEmptyState(
                        icon = Icons.Default.Extension,
                        title = "No Extensions Monitored Yet",
                        message = "Install extensions from Ecosystem Manager, AI Builder, or SAF Package Import to monitor" +
                            "per-extension health and error isolation.",
                    )
                }
            } else {
                items(extensions, key = { it.id }) { ext ->
                    val compat = compatMap[ext.id]
                    val isHealthy = ext.isEnabled && ext.errorCount == 0 && (compat?.isRunnable ?: false)
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ext.name} v${ext.version}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${ext.ecosystem} · ${ext.runtimeId}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = ext.isEnabled,
                                    onCheckedChange = { scope.launch { extensionRepository.setEnabled(ext.id, it) } },
                                    modifier = Modifier.scale(0.8f),
                                )
                            }

                            AkariStatusPill(
                                label = "Health: ${ext.healthStatus} · Errors: ${ext.errorCount}",
                                icon = if (isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                            )
                            ext.lastError?.takeIf { it.isNotBlank() }?.let { err ->
                                Text("Last error: $err", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            compat?.let {
                                Text(it.summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (ext.errorCount > 0 || !ext.isEnabled) {
                                    AkariCompactTonalButton(
                                        onClick = {
                                            scope.launch {
                                                runtimeManager.healthMonitor.repairExtension(ext)
                                                feedback = "Reset health status for ${ext.name}."
                                            }
                                        },
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                        Text(" Repair / Enable", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                AkariCompactOutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            runtimeManager.lifecycleManager.uninstall(ext.id)
                                            feedback = "Uninstalled ${ext.name} (library entries kept)."
                                        }
                                    },
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(" Remove", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            if (ecoStates.isNotEmpty()) {
                item {
                    Text("Configured Repository Sync States (${ecoStates.size})", style = MaterialTheme.typography.titleSmall)
                }
                items(ecoStates, key = { it.ecosystemId }) { st ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${st.ecosystemId} (${if (st.isEnabled) "Enabled" else "Disabled"})", style = MaterialTheme.typography.titleSmall)
                            Text("Available: ${st.availableCount} · Updates: ${st.updateCount}", style = MaterialTheme.typography.bodySmall)
                            if (st.customRepoUrl.isNotBlank()) {
                                Text(st.customRepoUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            st.lastError?.takeIf { it.isNotBlank() }?.let { err ->
                                Text("Error: $err", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceAndTerminalScreen(
    runtimeManager: ExtensionRuntimeManager,
    extensionRepository: ExtensionRepository,
    startOnTerminal: Boolean = false,
    onNavigateBack: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val runtimeStates by runtimeManager.runtimeStateRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val extensions by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    var selectedTab by remember { mutableIntStateOf(if (startOnTerminal) 1 else 0) }
    var jsInput by remember {
        mutableStateOf(
            """
            const akariSource = {
              id: "sandbox_probe",
              listSelector: "article",
              titleSelector: "h2",
              chapterSelector: "a"
            };
            """.trimIndent(),
        )
    }
    var htmlInput by remember {
        mutableStateOf(
            "<article><h2>Akari Chronicles</h2><a href='https://example.org/ch1'>Chapter 1</a></article>",
        )
    }
    var terminalOutput by remember { mutableStateOf("Sandbox ready. Select Run QuickJS or Run DOM Extract.") }

    LaunchedEffect(Unit) {
        runtimeManager.seedRequiredRuntimes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Sandbox Workspace & Terminal", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("workspace_terminal_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Workspace (${extensions.size})", style = MaterialTheme.typography.labelMedium) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Runtime Terminal", style = MaterialTheme.typography.labelMedium) },
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(AkariCompactUi.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedTab == 0) {
                    AkariCompactTonalButton(onClick = onOpenRuntimeManager, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Open Full Runtime Manager", style = MaterialTheme.typography.labelMedium)
                    }
                    Text("Sandboxed Runtime Status (${runtimeStates.size})", style = MaterialTheme.typography.titleSmall)
                    runtimeStates.forEach { st ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${st.runtimeId} · ${st.healthStatus}", style = MaterialTheme.typography.titleSmall)
                                Text(st.diagnosticsLog, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                } else {
                    Text("QuickJS & DOM Selector Evaluator", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = jsInput,
                        onValueChange = { jsInput = it },
                        label = { Text("Sandboxed JS Manifest") },
                        minLines = 3,
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().testTag("terminal_js_input"),
                    )
                    OutlinedTextField(
                        value = htmlInput,
                        onValueChange = { htmlInput = it },
                        label = { Text("Test HTML Input") },
                        minLines = 2,
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().testTag("terminal_html_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AkariCompactButton(
                            onClick = {
                                scope.launch {
                                    val tempManifest = ExtensionManifest(
                                        id = "terminal_probe",
                                        name = "Terminal Probe",
                                        version = "1.0.0",
                                        ecosystem = "AKARI_JS",
                                        mediaTypes = listOf(MediaType.MANGA),
                                        baseUrl = "https://example.org",
                                        permissions = listOf("DOM_EXTRACT"),
                                        scriptBody = jsInput,
                                        listSelector = "article",
                                        titleSelector = "h2",
                                        chapterSelector = "a",
                                        runtimeId = "quickjs_sandbox",
                                    )
                                    val qjs = runtimeManager.runtimeFactory.getAdapter("quickjs_sandbox") as? QuickJsRuntimeAdapter
                                    val res = qjs?.evaluateSandboxedScript(tempManifest, htmlInput, "test")
                                    terminalOutput = res?.fold(
                                        onSuccess = { "QuickJS OK:\n$it" },
                                        onFailure = { "QuickJS Fallback / Notice: ${it.localizedMessage ?: it::class.simpleName}" },
                                    ) ?: "QuickJS adapter unavailable."
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("terminal_run_qjs_btn"),
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Run QuickJS", style = MaterialTheme.typography.labelMedium)
                        }
                        AkariCompactTonalButton(
                            onClick = {
                                val dom = runtimeManager.runtimeFactory.getAdapter("declarative_jsoup") as? DeclarativeJsoupRuntimeAdapter
                                val tempManifest = ExtensionManifest(
                                    id = "terminal_dom",
                                    name = "DOM Probe",
                                    version = "1.0.0",
                                    ecosystem = "AKARI_DOM",
                                    mediaTypes = listOf(MediaType.MANGA),
                                    baseUrl = "https://example.org",
                                    permissions = listOf("DOM_EXTRACT"),
                                    scriptBody = "const akariSource = { listSelector: 'article' };",
                                    listSelector = "article, .card, li",
                                    titleSelector = "h1, h2, h3, a",
                                    chapterSelector = "a",
                                )
                                val parsed = dom?.parseCatalogFromHtml(tempManifest, htmlInput, "https://example.org", MediaType.MANGA).orEmpty()
                                terminalOutput = if (parsed.isEmpty()) {
                                    "DOM Extract: 0 matches."
                                } else {
                                    parsed.joinToString("\n") { "• ${it.title} -> ${it.detailUrl}" }
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("terminal_run_dom_btn"),
                        ) {
                            Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Run DOM", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Text(
                            text = terminalOutput,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsAndTrackingScreen(
    downloadRepository: DownloadRepository,
    libraryRepository: LibraryRepository,
    historyRepository: HistoryRepository,
    startOnTracking: Boolean = false,
    onOpenReader: (entryId: String, chapterId: String, mediaType: MediaType) -> Unit,
    onOpenBackupAndSync: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val downloads by downloadRepository.observeOfflineDownloads().collectAsStateWithLifecycle(emptyList())
    val library by libraryRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val history by historyRepository.observeRecent().collectAsStateWithLifecycle(emptyList())
    var selectedTab by remember { mutableIntStateOf(if (startOnTracking) 1 else 0) }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Downloads & Tracking", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("downloads_tracking_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Offline Downloads (${downloads.size})", style = MaterialTheme.typography.labelMedium) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Reading & Watch Tracking", style = MaterialTheme.typography.labelMedium) },
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(AkariCompactUi.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedTab == 0) {
                    if (downloads.isEmpty()) {
                        item {
                            AkariEmptyState(
                                icon = Icons.Default.Download,
                                title = "No Offline Chapters Downloaded",
                                message = "Files imported via SAF or marked offline appear here for quick playback.",
                            )
                        }
                    } else {
                        items(downloads, key = { it.id }) { ch ->
                            val parent = library.firstOrNull { it.id == ch.libraryEntryId }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onOpenReader(ch.libraryEntryId, ch.id, parent?.mediaType ?: MediaType.MANGA)
                                },
                            ) {
                                Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(parent?.title ?: "Offline Title", style = MaterialTheme.typography.titleSmall)
                                    Text(ch.title, style = MaterialTheme.typography.bodySmall)
                                    AkariStatusPill(label = "Offline Ready", icon = Icons.Default.CheckCircle)
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("Local Library Progress Tracker", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Manga: ${library.count { it.mediaType == MediaType.MANGA }} · " +
                                        "Novels: ${library.count { it.mediaType == MediaType.NOVEL }} · " +
                                        "Anime: ${library.count { it.mediaType == MediaType.ANIME }}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text("Recent tracked sessions: ${history.size}", style = MaterialTheme.typography.bodySmall)
                                AkariCompactOutlinedButton(onClick = onOpenBackupAndSync) {
                                    Text("Configure Encrypted Backup / Sync", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    items(history, key = { it.id }) { h ->
                        val type = runCatching { MediaType.valueOf(h.mediaType) }.getOrDefault(MediaType.MANGA)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            modifier = Modifier.fillMaxWidth().clickable {
                                onOpenReader(h.libraryEntryId, h.chapterId, type)
                            },
                        ) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding)) {
                                Text(h.mediaTitle, style = MaterialTheme.typography.titleSmall)
                                Text("${h.chapterTitle} (${type.name})", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(
    libraryRepository: LibraryRepository,
    extensionRepository: ExtensionRepository,
    runtimeManager: ExtensionRuntimeManager,
    aiEngine: AIExecutionEngine,
    cryptoVault: KeystoreCryptoVault,
    onNavigateBack: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val library by libraryRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val extensions by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val runtimeSnapshots by runtimeManager.observeRuntimeSnapshots().collectAsStateWithLifecycle(emptyList())
    var runtimeAuditResult by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("AKARI System Diagnostics", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("diagnostics_back_btn")) {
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
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Subsystem Telemetry", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Registered Ecosystems: ${EcosystemRegistry.allEcosystems.size} (Manga, Novel, Anime, JS, OPDS, Companion)",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    val installedCount = runtimeSnapshots.count { it.installState == akari.core.media.RuntimeInstallState.INSTALLED }
                    val healthyCount = runtimeSnapshots.count { it.effectiveStatus == akari.core.media.RuntimeLifecycleStatus.HEALTHY }
                    Text(
                        "Hybrid Extension Runtimes: $installedCount/${ExtensionRuntimeRegistry.runtimes.size} installed · $healthyCount healthy",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text("Installed Extensions: ${extensions.size} (${extensions.count { it.isEnabled }} enabled)", style = MaterialTheme.typography.bodySmall)
                    Text("Library Entries (Room v5): ${library.size}", style = MaterialTheme.typography.bodySmall)
                    Text("AI Models Registered: ${aiEngine.registry.allModels().size}", style = MaterialTheme.typography.bodySmall)
                    Text("Keystore Vault Secrets: ${cryptoVault.listStoredSecretIds().size}", style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AkariCompactButton(
                    onClick = {
                        scope.launch {
                            runtimeManager.seedRequiredRuntimes()
                            val snaps = runtimeSnapshots.ifEmpty {
                                ExtensionRuntimeRegistry.runtimes.map { runtimeManager.toSnapshot(it, null) }
                            }
                            var ok = 0
                            var checked = 0
                            var skipped = 0
                            snaps.forEach { snap ->
                                if (snap.installState == akari.core.media.RuntimeInstallState.INSTALLED && snap.isEnabled) {
                                    checked++
                                    if (runtimeManager.verifyRuntimeHealth(snap.descriptor.id).isSuccess) ok++
                                } else {
                                    skipped++
                                }
                            }
                            runtimeAuditResult = "Verified $ok/$checked installed & enabled runtimes ($skipped uninstalled/disabled)."
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("diag_verify_all_btn"),
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                    Text(" Verify Installed Runtimes", style = MaterialTheme.typography.labelMedium)
                }
                AkariCompactOutlinedButton(
                    onClick = onOpenRuntimeManager,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Runtime Manager", style = MaterialTheme.typography.labelMedium)
                }
            }

            runtimeAuditResult?.let {
                AkariStatusPill(label = it, icon = Icons.Default.CheckCircle)
            }
        }
    }
}
