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
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.database.ExtensionRepository
import akari.core.database.WebsiteAnalysisRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.JetBrainsMonoFontFamily
import akari.core.designsystem.SquareShape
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
    websiteToExtensionEngine: WebsiteToExtensionEngine? = null,
    websiteAnalysisRepository: WebsiteAnalysisRepository? = null,
    onNavigateBack: () -> Unit,
    onOpenEcosystemManager: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installed by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    val maxTabIndex = if (websiteToExtensionEngine != null) 2 else 1
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, maxTabIndex)) }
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
        (EcosystemRegistry.builtInPresets + EcosystemRegistry.allEcosystems).filter { eco ->
            val rt = ExtensionRuntimeRegistry.findById(eco.runtimeId)
            val rtOk = rt?.capabilityLevel == akari.core.media.RuntimeCapabilityLevel.FULL_EXECUTION ||
                rt?.capabilityLevel == akari.core.media.RuntimeCapabilityLevel.LIMITED_BRIDGE
            val ecoOk = eco.compatibilityLevel in setOf(
                akari.core.media.EcosystemCompatibilityLevel.RUNTIME_AVAILABLE,
                akari.core.media.EcosystemCompatibilityLevel.INSTALLABLE,
                akari.core.media.EcosystemCompatibilityLevel.EXECUTION_VERIFIED,
                akari.core.media.EcosystemCompatibilityLevel.FULLY_COMPATIBLE,
            )
            rtOk && ecoOk &&
                eco.extensionFormat != akari.core.media.ExtensionFormat.APK_MODULE &&
                eco.extensionFormat != akari.core.media.ExtensionFormat.WASM_MODULE
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Extensions & AI Builder", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("ext_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(
                        onClick = { safPackageLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.size(40.dp).testTag("ext_import_saf_btn"),
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Import Extension Package", modifier = Modifier.size(19.dp))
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
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("AI Builder", style = MaterialTheme.typography.labelMedium) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Installed (${installed.size})", style = MaterialTheme.typography.labelMedium) })
                if (websiteToExtensionEngine != null) {
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.testTag("ext_w2e_tab"),
                        text = { Text("W2E 19-Step", style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }

            if (selectedTab == 2 && websiteToExtensionEngine != null) {
                W2EStudioPanel(
                    w2eEngine = websiteToExtensionEngine,
                    websiteAnalysisRepository = websiteAnalysisRepository,
                    initialUrl = targetUrl,
                    onExtensionInstalled = { selectedTab = 1 },
                )
            } else if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(AkariCompactUi.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().testTag("builder_url_input"),
                    )

                    Text("Target Content Types (Add (+) visibility)", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                label = { Text(mt.name, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(28.dp).testTag("builder_type_${mt.name.lowercase()}"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = extName,
                        onValueChange = { extName = it },
                        label = { Text("Extension Name") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().testTag("builder_name_input"),
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        builderEcosystems.forEach { eco ->
                            FilterChip(
                                selected = ecosystem == eco.id,
                                onClick = {
                                    ecosystem = eco.id
                                    fullValidation = null
                                },
                                label = { Text(eco.id, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(28.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AkariCompactTonalButton(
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
                            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Analyze Website", style = MaterialTheme.typography.labelMedium)
                        }

                        AkariCompactButton(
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
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" AI Generate", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    webReport?.let { rep ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = chapterSelector,
                        onValueChange = { chapterSelector = it; fullValidation = null },
                        label = { Text("Chapter / Episode CSS Selector") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = descriptionPrompt,
                        onValueChange = { descriptionPrompt = it },
                        label = { Text("Describe extraction behavior") },
                        textStyle = MaterialTheme.typography.bodySmall,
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
                        minLines = 4,
                    )

                    AkariCompactTonalButton(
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
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Run 4-Stage Build & Sandbox Validation", style = MaterialTheme.typography.labelMedium)
                    }

                    fullValidation?.let { rep ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (rep.allPassed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                        Checkbox(checked = userApproved, onCheckedChange = { userApproved = it }, modifier = Modifier.scale(0.85f))
                        Text(
                            "I reviewed the manifest, permissions, and 4-stage validation preview and approve installation.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    AkariCompactButton(
                        onClick = {
                            val candidate = buildCandidateManifest()
                            val validation = ExtensionSecurityValidator.runFourStageValidation(candidate, analyzedHtmlSample)
                            fullValidation = validation
                            if (!validation.allPassed) {
                                statusBanner = "Cannot install: all 4 validation stages must pass."
                                return@AkariCompactButton
                            }
                            if (!userApproved) {
                                statusBanner = "Explicit approval checkbox is required."
                                return@AkariCompactButton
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
                                val res = runtimeManager.lifecycleManager.installOrUpdate(readyManifest)
                                res.onSuccess {
                                    statusBanner = "Installed '${readyManifest.name}' for ${readyManifest.mediaTypes.joinToString()}! Now available directly in Add (+)."
                                    selectedTab = 1
                                }.onFailure { err ->
                                    statusBanner = "Install blocked: ${err.localizedMessage}"
                                }
                            }
                        },
                        enabled = userApproved && (fullValidation?.allPassed == true),
                        modifier = Modifier.fillMaxWidth().testTag("install_ext_btn"),
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Approve, Install & Register Extension", style = MaterialTheme.typography.labelMedium)
                    }

                    statusBanner?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(32.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(AkariCompactUi.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AkariCompactButton(
                            onClick = { safPackageLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Import .akari / .zip / .json", style = MaterialTheme.typography.labelMedium)
                        }
                        AkariCompactTonalButton(onClick = onOpenEcosystemManager) {
                            Text("33 Ecosystems", style = MaterialTheme.typography.labelMedium)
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
                                Column(modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${ext.name} v${ext.version}", style = MaterialTheme.typography.titleSmall)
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
                                                modifier = Modifier.scale(0.8f),
                                            )
                                            IconButton(onClick = { scope.launch { runtimeManager.lifecycleManager.uninstall(ext.id) } }, modifier = Modifier.size(36.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Uninstall", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    if (ext.healthStatus != "HEALTHY") {
                                        AkariCompactOutlinedButton(onClick = {
                                            scope.launch { runtimeManager.healthMonitor.repairExtension(ext) }
                                        }) {
                                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                            Text(" Reset & Repair Extension", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(32.dp))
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
                    val res = runtimeManager.lifecycleManager.installOrUpdate(
                        manifest = approvedManifest,
                        packageFiles = pkg.extractedFiles,
                    )
                    res.onSuccess {
                        statusBanner = "Imported '${approvedManifest.name}' via SAF (${pkg.format.name})."
                        pendingSafInspection = null
                        selectedTab = 1
                    }.onFailure { err ->
                        statusBanner = "Import install blocked: ${err.localizedMessage}"
                        pendingSafInspection = null
                    }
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
        shape = SquareShape,
        title = { Text("Extension Package Inspection", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("File: ${inspection.fileName} (${inspection.sizeBytes / 1024} KB)", style = MaterialTheme.typography.titleSmall)
                Text("Format: ${inspection.format.name}", style = MaterialTheme.typography.bodySmall)
                if (inspection.sha256.isNotBlank()) {
                    Text("SHA-256: ${inspection.sha256.take(24)}…", style = MaterialTheme.typography.labelSmall)
                }
                inspection.candidateManifest?.let { m ->
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        AkariStatusPill(label = m.ecosystem, icon = Icons.Default.Public)
                        AkariStatusPill(label = m.runtimeId, icon = Icons.Default.Build)
                    }
                    Text("Name: ${m.name} v${m.version}", style = MaterialTheme.typography.bodySmall)
                    Text("Content Types: ${m.mediaTypes.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    Text("Permissions: ${m.permissions.joinToString().ifBlank { "None" }}", style = MaterialTheme.typography.bodySmall)
                }
                if (inspection.validationErrors.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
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
            if (inspection.isValidForPreview && inspection.isExecutableInAkari && cand != null) {
                AkariCompactButton(
                    onClick = {
                        onApproveInstall(
                            cand.copy(
                                isApprovedByUser = true,
                                isEnabled = true,
                                healthStatus = "UNVERIFIED",
                            ),
                        )
                    },
                    modifier = Modifier.testTag("confirm_saf_ext_install_btn"),
                ) {
                    Text("Approve & Install", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                AkariCompactTextButton(onClick = onDismiss) { Text("Close", style = MaterialTheme.typography.labelMedium) }
            }
        },
        dismissButton = {
            if (inspection.isValidForPreview) {
                AkariCompactTextButton(onClick = onDismiss) { Text("Cancel", style = MaterialTheme.typography.labelMedium) }
            }
        },
    )
}
