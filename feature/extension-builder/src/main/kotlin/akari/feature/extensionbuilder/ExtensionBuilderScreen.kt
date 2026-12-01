package akari.feature.extensionbuilder

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.database.ExtensionRepository
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.JetBrainsMonoFontFamily
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeKind
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import akari.feature.webintelligence.WebIntelligenceAnalyzer
import akari.feature.webintelligence.WebStructureReport
import kotlinx.coroutines.launch
import java.net.URI

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExtensionBuilderScreen(
    aiEngine: AIExecutionEngine,
    extensionRepository: ExtensionRepository,
    webAnalyzer: WebIntelligenceAnalyzer,
    runtimeManager: ExtensionRuntimeManager,
    initialUrl: String = "https://example.org/manga",
    initialSelectors: String = "",
    initialEcosystemId: String = "AKARI_JS",
    initialTab: Int = 0,
    onNavigateBack: () -> Unit,
    onOpenEcosystemManager: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installed by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var targetUrl by remember { mutableStateOf(initialUrl) }
    var selectedMediaTypes by remember { mutableStateOf(setOf(MediaType.MANGA)) }
    var extName by remember {
        val host = runCatching { URI(initialUrl).host?.removePrefix("www.")?.substringBefore('.') }.getOrNull()
        mutableStateOf(host?.replaceFirstChar { it.uppercase() }?.plus(" Source") ?: "Custom Source")
    }
    var ecosystem by remember {
        mutableStateOf(
            EcosystemRegistry.findById(initialEcosystemId)?.id ?: "AKARI_JS",
        )
    }
    var descriptionPrompt by remember {
        mutableStateOf(
            if (initialSelectors.isNotBlank()) "Generate parser using: $initialSelectors"
            else "Extract title list, detail summary, and chapter/episode links cleanly.",
        )
    }
    var listSelector by remember { mutableStateOf("article, .manga-item, .book-item, .card") }
    var titleSelector by remember { mutableStateOf("h1, h2, .title, a") }
    var chapterSelector by remember { mutableStateOf("a[href*='chapter'], a[href*='episode'], .chapters a") }
    var contentSelector by remember { mutableStateOf("article p, .reader img, video source") }
    var analyzedHtmlSample by remember {
        mutableStateOf(
            "<html><head><title>Sample Series</title></head><body><article><h1 class='title'>Sample Series</h1><p>Synopsis preview text.</p><a href='https://example.org/chapter-1'>Chapter 1</a><img src='https://example.org/page1.jpg'/></article></body></html>",
        )
    }
    var webReport by remember { mutableStateOf<WebStructureReport?>(null) }
    var scriptBody by remember {
        mutableStateOf(
            """
            // AKARI Sandboxed Source Manifest v2
            const akariSource = {
              id: "custom_source",
              listSelector: "article, .manga-item, .book-item",
              titleSelector: "h1, h2, .title",
              chapterSelector: "a[href*='chapter']"
            };
            """.trimIndent(),
        )
    }
    var fullValidation by remember { mutableStateOf<FullBuildValidationReport?>(null) }
    var userApproved by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var pendingSafInspection by remember { mutableStateOf<PackageInspectionResult?>(null) }

    val safPackageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            pendingSafInspection = ExtensionPackageImporter.inspectSafPackage(context, uri)
        }
    }

    fun buildCandidateManifest(): ExtensionManifest {
        val ecoDef = EcosystemRegistry.findById(ecosystem)
        val safeId = extName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "custom_source" }
        val resolvedRuntime = ecoDef?.runtimeId ?: "quickjs_sandbox"
        return ExtensionManifest(
            id = safeId,
            name = extName.trim().ifBlank { "Custom Source" },
            version = "1.0.0",
            ecosystem = ecosystem,
            mediaTypes = selectedMediaTypes.toList().ifEmpty { listOf(MediaType.MANGA) },
            baseUrl = targetUrl.trim(),
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
            scriptBody = scriptBody,
            isEnabled = userApproved,
            isApprovedByUser = userApproved,
            healthStatus = if (fullValidation?.allPassed == true) "HEALTHY" else "DRAFT",
            runtimeId = resolvedRuntime,
            installSource = "AI_BUILDER",
            checksumSha256 = fullValidation?.checksumSha256.orEmpty(),
            validationReportSummary = fullValidation?.stages?.joinToString(" | ") { "${it.stageName}=${it.passed}" }.orEmpty(),
            listSelector = listSelector,
            titleSelector = titleSelector,
            chapterSelector = chapterSelector,
            contentSelector = contentSelector,
        )
    }

    val builderEcosystems = remember {
        EcosystemRegistry.builtInPresets +
            EcosystemRegistry.allEcosystems.filter { it.runtimeKind != RuntimeKind.APK_METADATA_INSPECTOR }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Extensions & AI Builder") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("ext_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { safPackageLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.testTag("ext_import_saf_btn"),
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Import Extension Package")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("AI Builder") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Installed (${installed.size})") })
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AkariStatusPill(
                        label = "Website -> Web Intelligence -> AI Parser -> 4-Stage Validation -> Install",
                        icon = Icons.Default.Security,
                    )

                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = {
                            targetUrl = it
                            fullValidation = null
                            userApproved = false
                        },
                        label = { Text("Target HTTPS Website URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("builder_url_input"),
                    )

                    Text("Target Content Types (determines Add (+) visibility)", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MediaType.entries.forEach { mt ->
                            val selected = mt in selectedMediaTypes
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedMediaTypes = if (selected && selectedMediaTypes.size > 1) {
                                        selectedMediaTypes - mt
                                    } else {
                                        selectedMediaTypes + mt
                                    }
                                    fullValidation = null
                                },
                                label = { Text(mt.name) },
                                modifier = Modifier.testTag("builder_type_${mt.name.lowercase()}"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = extName,
                        onValueChange = { extName = it },
                        label = { Text("Extension Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("builder_name_input"),
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        builderEcosystems.forEach { eco ->
                            FilterChip(
                                selected = ecosystem == eco.id,
                                onClick = {
                                    ecosystem = eco.id
                                    fullValidation = null
                                },
                                label = { Text(eco.id) },
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    statusBanner = "Analyzing website structure via Web Intelligence…"
                                    val probeManifest = buildCandidateManifest().copy(isApprovedByUser = true)
                                    val htmlResult = runCatching {
                                        runtimeManager.sandbox.fetchBoundedText(probeManifest, targetUrl.trim())
                                    }
                                    val htmlToInspect = htmlResult.getOrNull()?.takeIf { it.isNotBlank() } ?: analyzedHtmlSample
                                    analyzedHtmlSample = htmlToInspect
                                    val analyzed = webAnalyzer.analyzeHtml(targetUrl.trim(), htmlToInspect)
                                    webReport = analyzed
                                    analyzed.selectorCandidates.firstOrNull { it.purpose == "Series Cards" }?.let { listSelector = it.cssSelector }
                                    analyzed.selectorCandidates.firstOrNull { it.purpose == "Chapter Links" }?.let { chapterSelector = it.cssSelector }
                                    statusBanner = if (htmlResult.isSuccess) {
                                        "Live DOM analyzed (${analyzed.classification.name}, ${analyzed.selectorCandidates.size} selectors found)."
                                    } else {
                                        "Offline/blocked live fetch (${htmlResult.exceptionOrNull()?.localizedMessage}); analyzed local sample DOM instead."
                                    }
                                }
                            },
                            modifier = Modifier.testTag("builder_analyze_site_btn"),
                        ) {
                            Icon(Icons.Default.Public, contentDescription = null)
                            Text(" Analyze Website")
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    val typesLabel = selectedMediaTypes.joinToString()
                                    val prompt = "Generate a safe, declarative $ecosystem parser snippet for $targetUrl targeting $typesLabel. Goal: $descriptionPrompt. Discovered selectors: list='$listSelector', title='$titleSelector', chapter='$chapterSelector', content='$contentSelector'. Use only akariSource object fields. Never call eval or filesystem APIs."
                                    aiEngine.execute(AIRequest(AITaskType.EXTENSION_BUILD, prompt)).collect { ev ->
                                        when (ev) {
                                            is AIStreamEvent.Chunk -> scriptBody = ev.accumulatedText
                                            is AIStreamEvent.Completed -> {
                                                scriptBody = ev.finalText
                                                statusBanner = "Parser scaffold generated via ${ev.providerLabel}. Run 4-Stage Validate next."
                                            }
                                            is AIStreamEvent.Failed -> statusBanner = ev.errorMessage
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.testTag("generate_ext_btn"),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Text(" AI Generate")
                        }
                    }

                    webReport?.let { rep ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Web Intelligence: ${rep.title} (${rep.classification.name})", style = MaterialTheme.typography.titleSmall)
                                Text("Robots: ${rep.robotsPolicy} · Fingerprint: ${rep.structureFingerprint}", style = MaterialTheme.typography.labelSmall)
                                if (rep.hasAuthOrCaptchaBoundary && rep.boundaryReason != null) {
                                    Text(rep.boundaryReason!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = listSelector,
                        onValueChange = { listSelector = it; fullValidation = null },
                        label = { Text("List / Series Card CSS Selector") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = chapterSelector,
                        onValueChange = { chapterSelector = it; fullValidation = null },
                        label = { Text("Chapter / Episode CSS Selector") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = descriptionPrompt,
                        onValueChange = { descriptionPrompt = it },
                        label = { Text("Describe extraction behavior") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )

                    OutlinedTextField(
                        value = scriptBody,
                        onValueChange = {
                            scriptBody = it
                            fullValidation = null
                            userApproved = false
                        },
                        label = { Text("Generated Extension Implementation (QuickJS / Declarative)") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                    )

                    FilledTonalButton(
                        onClick = {
                            val candidate = buildCandidateManifest()
                            fullValidation = ExtensionSecurityValidator.runFourStageValidation(candidate, analyzedHtmlSample)
                            statusBanner = if (fullValidation?.allPassed == true) {
                                "All 4 validation stages passed! Review & approve to install."
                            } else {
                                "Validation blocked: fix failed stage(s) before installing."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("validate_sandbox_btn"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text(" Run 4-Stage Build & Sandbox Validation")
                    }

                    fullValidation?.let { rep ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (rep.allPassed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (rep.allPassed) "4-Stage Validation PASSED" else "4-Stage Validation FAILED",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                rep.stages.forEach { st ->
                                    Text(
                                        text = "${if (st.passed) "✓" else "✕"} ${st.stageName}: ${st.detail}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                if (rep.sandboxResult.extractedPreview.isNotEmpty()) {
                                    Text("Extracted Preview:", style = MaterialTheme.typography.labelMedium)
                                    rep.sandboxResult.extractedPreview.take(4).forEach { hit ->
                                        Text("  $hit", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = userApproved, onCheckedChange = { userApproved = it })
                        Text(
                            "I reviewed the manifest, permissions, and 4-stage validation preview and approve installation.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Button(
                        onClick = {
                            val candidate = buildCandidateManifest()
                            val validation = ExtensionSecurityValidator.runFourStageValidation(candidate, analyzedHtmlSample)
                            fullValidation = validation
                            if (!validation.allPassed) {
                                statusBanner = "Cannot install: all 4 validation stages must pass."
                                return@Button
                            }
                            if (!userApproved) {
                                statusBanner = "Explicit approval checkbox is required."
                                return@Button
                            }
                            val readyManifest = candidate.copy(
                                isEnabled = true,
                                isApprovedByUser = true,
                                healthStatus = "HEALTHY",
                                checksumSha256 = validation.checksumSha256,
                                validationReportSummary = validation.stages.joinToString(" | ") { "${it.stageName}=${it.passed}" },
                            )
                            scope.launch {
                                runtimeManager.seedRequiredRuntimes()
                                runtimeManager.lifecycleManager.installOrUpdate(readyManifest)
                                statusBanner = "Installed '${readyManifest.name}' for ${readyManifest.mediaTypes.joinToString()}! Now available directly in Add (+)."
                                selectedTab = 1
                            }
                        },
                        enabled = userApproved && (fullValidation?.allPassed == true),
                        modifier = Modifier.fillMaxWidth().testTag("install_ext_btn"),
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null)
                        Text(" Approve, Install & Register Extension")
                    }

                    statusBanner?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(48.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { safPackageLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Text(" Import .akari / .zip / .json")
                        }
                        FilledTonalButton(onClick = onOpenEcosystemManager) {
                            Text("33 Ecosystems")
                        }
                    }

                    if (installed.isEmpty()) {
                        AkariEmptyState(
                            icon = Icons.Default.CheckCircle,
                            title = "No Extensions Installed",
                            message = "Build a website extension in AI Builder, browse the 33 Ecosystem catalogs, or import an .akari/.zip/.json package.",
                        )
                    } else {
                        installed.forEach { ext ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${ext.name} v${ext.version}", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${ext.ecosystem} · ${ext.mediaTypes.joinToString()} · ${ext.runtimeId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                "Health: ${ext.healthStatus} · Source: ${ext.installSource}",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                            if (!ext.lastError.isNullOrBlank()) {
                                                Text("Error: ${ext.lastError}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(
                                                checked = ext.isEnabled,
                                                onCheckedChange = { enabled ->
                                                    scope.launch { runtimeManager.lifecycleManager.setEnabled(ext.id, enabled) }
                                                },
                                            )
                                            IconButton(onClick = { scope.launch { runtimeManager.lifecycleManager.uninstall(ext.id) } }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Uninstall")
                                            }
                                        }
                                    }
                                    if (ext.healthStatus != "HEALTHY") {
                                        OutlinedButton(onClick = {
                                            scope.launch { runtimeManager.healthMonitor.repairExtension(ext) }
                                        }) {
                                            Icon(Icons.Default.Build, contentDescription = null)
                                            Text(" Reset & Repair Extension")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(48.dp))
                }
            }
        }
    }

    pendingSafInspection?.let { pkg ->
        ExtensionImportPreviewDialog(
            inspection = pkg,
            onDismiss = { pendingSafInspection = null },
            onApproveInstall = { approvedManifest ->
                scope.launch {
                    runtimeManager.seedRequiredRuntimes()
                    runtimeManager.lifecycleManager.installOrUpdate(
                        manifest = approvedManifest,
                        packageFiles = pkg.extractedFiles,
                    )
                    statusBanner = "Imported '${approvedManifest.name}' via SAF (${pkg.format.name})."
                    pendingSafInspection = null
                    selectedTab = 1
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExtensionImportPreviewDialog(
    inspection: PackageInspectionResult,
    onDismiss: () -> Unit,
    onApproveInstall: (ExtensionManifest) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Extension Package Inspection") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("File: ${inspection.fileName} (${inspection.sizeBytes / 1024} KB)", style = MaterialTheme.typography.titleSmall)
                Text("Format: ${inspection.format.name}", style = MaterialTheme.typography.bodySmall)
                if (inspection.sha256.isNotBlank()) {
                    Text("SHA-256: ${inspection.sha256.take(24)}…", style = MaterialTheme.typography.labelSmall)
                }
                inspection.candidateManifest?.let { m ->
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AkariStatusPill(label = m.ecosystem, icon = Icons.Default.Public)
                        AkariStatusPill(label = m.runtimeId, icon = Icons.Default.Build)
                    }
                    Text("Name: ${m.name} v${m.version}", style = MaterialTheme.typography.bodySmall)
                    Text("Content Types: ${m.mediaTypes.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    Text("Permissions: ${m.permissions.joinToString().ifBlank { "None" }}", style = MaterialTheme.typography.bodySmall)
                }
                if (inspection.validationErrors.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text("Security / Compatibility Block", style = MaterialTheme.typography.titleSmall)
                            }
                            inspection.validationErrors.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
                inspection.validationWarnings.forEach { w ->
                    Text("Note: $w", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        confirmButton = {
            val cand = inspection.candidateManifest
            if (inspection.isValidForPreview && cand != null) {
                Button(
                    onClick = {
                        onApproveInstall(
                            cand.copy(
                                isApprovedByUser = true,
                                isEnabled = true,
                                healthStatus = "HEALTHY",
                            ),
                        )
                    },
                    modifier = Modifier.testTag("confirm_saf_ext_install_btn"),
                ) {
                    Text("Approve & Install")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (inspection.isValidForPreview) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
