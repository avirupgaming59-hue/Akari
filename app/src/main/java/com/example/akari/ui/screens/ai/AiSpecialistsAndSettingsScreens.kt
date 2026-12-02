package com.example.akari.ui.screens.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.data.ai.CloudRoutingMode
import com.example.akari.data.ai.OcrScriptMode
import com.example.akari.data.ai.SpecialistCategory
import com.example.akari.data.ai.SpecialistConfig
import com.example.akari.data.ai.SummaryDepth
import com.example.akari.data.ai.TranslationTone
import com.example.akari.ui.theme.AkariTheme
import com.example.akari.ui.theme.JetBrainsMono
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSpecialistsScreen(
    viewModel: AiViewModel,
    onBack: () -> Unit,
    onOpenSettings: (AiSpecialistId) -> Unit,
    onLaunchInWorkspace: (AiSpecialistId) -> Unit,
) {
    val configs by viewModel.specialistConfigs.collectAsStateWithLifecycle()
    val runtime by viewModel.runtimeSnapshot.collectAsStateWithLifecycle()
    var filterQuery by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text("19 AI SPECIALISTS", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono)
                },
            )
        },
    ) { padding ->
        val filtered = AiSpecialistId.entries.filter { spec ->
            filterQuery.isBlank() ||
                spec.displayName.contains(filterQuery, ignoreCase = true) ||
                spec.category.label.contains(filterQuery, ignoreCase = true) ||
                spec.description.contains(filterQuery, ignoreCase = true)
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    label = { Text("Filter 19 AI specialists (Voice AI excluded)") },
                    singleLine = true,
                    shape = EInkSquareShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("specialists_filter_input"),
                )
            }
            SpecialistCategory.entries.forEach { cat ->
                val catItems = filtered.filter { it.category == cat }
                if (catItems.isNotEmpty()) {
                    item(key = "cat_${cat.name}") {
                        EInkSectionHeader(
                            title = cat.label,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(catItems, key = { it.id }) { spec ->
                        val cfg = configs[spec] ?: SpecialistConfig(spec)
                        val isLoaded = spec in runtime.loadedSpecialists
                        SpecialistDirectoryCard(
                            spec = spec,
                            cfg = cfg,
                            isLoaded = isLoaded,
                            onToggleEnabled = { enabled ->
                                viewModel.updateSpecialistConfig(spec) { it.copy(enabled = enabled) }
                            },
                            onOpenSettings = { onOpenSettings(spec) },
                            onLaunch = { onLaunchInWorkspace(spec) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialistDirectoryCard(
    spec: AiSpecialistId,
    cfg: SpecialistConfig,
    isLoaded: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onLaunch: () -> Unit,
) {
    EInkCard(modifier = Modifier.testTag("specialist_card_${spec.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                EInkBadge(text = spec.shortCode, highlighted = isLoaded)
                Text(spec.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Switch(
                checked = cfg.enabled,
                onCheckedChange = onToggleEnabled,
                modifier = Modifier.testTag("specialist_toggle_${spec.id}"),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(spec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EInkBadge(text = "~${spec.estimatedMemoryMb}MB")
            EInkBadge(text = if (spec.supportsCloudInference) "HYBRID" else "LOCAL ONLY")
            Spacer(modifier = Modifier.weight(1f))
            EInkOutlinedButton(
                text = "Settings",
                onClick = onOpenSettings,
                modifier = Modifier.testTag("specialist_settings_btn_${spec.id}"),
            )
            EInkButton(
                text = "Open",
                onClick = onLaunch,
                modifier = Modifier.testTag("specialist_launch_btn_${spec.id}"),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSpecialistSettingsScreen(
    viewModel: AiViewModel,
    specialistId: String,
    onBack: () -> Unit,
) {
    val spec = AiSpecialistId.fromId(specialistId)
    val general by viewModel.generalSettings.collectAsStateWithLifecycle()
    val configs by viewModel.specialistConfigs.collectAsStateWithLifecycle()
    val cfg = configs[spec] ?: SpecialistConfig(spec)

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text("${spec.shortCode} SETTINGS", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono)
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                EInkSectionHeader(
                    title = spec.displayName,
                    subtitle = "All settings persist locally and apply directly to runtime execution.",
                )
            }
            item {
                EInkSwitchRow(
                    title = "Enable ${spec.displayName}",
                    subtitle = "Allow coordinator and UI quick-actions to dispatch to this specialist",
                    checked = cfg.enabled,
                    onCheckedChange = { enabled ->
                        viewModel.updateSpecialistConfig(spec) { it.copy(enabled = enabled) }
                    },
                    modifier = Modifier.testTag("spec_setting_enabled"),
                )
            }
            if (spec.supportsCloudInference) {
                item {
                    EInkSwitchRow(
                        title = "Allow Gemini Cloud Synthesis",
                        subtitle = "Permit Firebase AI Logic cloud enrichment when offline mode is off",
                        checked = cfg.allowCloudFallback,
                        onCheckedChange = { allow ->
                            viewModel.updateSpecialistConfig(spec) { it.copy(allowCloudFallback = allow) }
                        },
                    )
                }
            }
            item {
                EInkSwitchRow(
                    title = "Require Explicit User Approval",
                    subtitle = "Pause sensitive actions behind an interactive confirmation card",
                    checked = cfg.requireUserApproval,
                    onCheckedChange = { req ->
                        viewModel.updateSpecialistConfig(spec) { it.copy(requireUserApproval = req) }
                    },
                )
            }
            item {
                SpecialistSpecificControls(
                    spec = spec,
                    cfg = cfg,
                    onUpdate = { transform -> viewModel.updateSpecialistConfig(spec, transform) },
                )
            }
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                EInkSectionHeader(title = "Global AI Core Defaults")
            }
            item {
                EInkSwitchRow(
                    title = "Master AI Switch",
                    subtitle = "Global enable/disable across all 19 AI domains",
                    checked = general.aiMasterEnabled,
                    onCheckedChange = { v -> viewModel.updateGeneralSettings { it.copy(aiMasterEnabled = v) } },
                )
            }
            item {
                EInkSwitchRow(
                    title = "Offline-First Local Mode",
                    subtitle = "Restrict inference strictly to local specialists & RAG (zero cloud traffic)",
                    checked = general.offlineFirstMode,
                    onCheckedChange = { v -> viewModel.updateGeneralSettings { it.copy(offlineFirstMode = v) } },
                )
            }
            item {
                EInkSwitchRow(
                    title = "Auto-Route Coordinator Prompts",
                    subtitle = "Automatically classify user queries to the matching specialist",
                    checked = general.enableCoordinatorAutoRouting,
                    onCheckedChange = { v -> viewModel.updateGeneralSettings { it.copy(enableCoordinatorAutoRouting = v) } },
                )
            }
            item {
                EInkSwitchRow(
                    title = "Streaming Gemini Responses",
                    subtitle = "Stream incremental chunks for lower Time-to-First-Token",
                    checked = general.streamingResponses,
                    onCheckedChange = { v -> viewModel.updateGeneralSettings { it.copy(streamingResponses = v) } },
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CloudRoutingMode.entries.forEach { mode ->
                        EInkOutlinedButton(
                            text = mode.name.substringBefore("_"),
                            onClick = { viewModel.updateGeneralSettings { it.copy(cloudRoutingMode = mode) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            item {
                EInkOutlinedButton(
                    text = "Reset All AI Settings to Defaults",
                    onClick = viewModel::resetAllAiSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_all_ai_settings_btn"),
                )
            }
        }
    }
}

@Composable
private fun SpecialistSpecificControls(
    spec: AiSpecialistId,
    cfg: SpecialistConfig,
    onUpdate: ((SpecialistConfig) -> SpecialistConfig) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EInkSectionHeader(title = "${spec.shortCode} Domain Behavior")
        when (spec) {
            AiSpecialistId.CORE -> {
                EInkSliderRow(
                    title = "Multi-Step Planning Depth",
                    valueLabel = "${cfg.multiStepPlanningDepth} steps",
                    value = cfg.multiStepPlanningDepth.toFloat(),
                    valueRange = 1f..5f,
                    onValueChange = { v -> onUpdate { it.copy(multiStepPlanningDepth = v.roundToInt()) } },
                )
                EInkSwitchRow(
                    title = "Include Execution Trace",
                    subtitle = "Show specialist routing steps in responses",
                    checked = cfg.includeExecutionTrace,
                    onCheckedChange = { v -> onUpdate { it.copy(includeExecutionTrace = v) } },
                )
            }
            AiSpecialistId.MANGA -> {
                EInkSwitchRow(
                    title = "Spoiler Guard",
                    subtitle = "Limit summaries to unread boundary chapters",
                    checked = cfg.spoilerGuardEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(spoilerGuardEnabled = v) } },
                )
                EInkSwitchRow(
                    title = "Detect Filler Arcs",
                    subtitle = "Flag non-canonical or filler intervals in series notes",
                    checked = cfg.detectFillerArcs,
                    onCheckedChange = { v -> onUpdate { it.copy(detectFillerArcs = v) } },
                )
                EInkSwitchRow(
                    title = "Analyze Panel Context & Notes",
                    subtitle = "Include reader notes during manga intelligence queries",
                    checked = cfg.analyzePanelContext,
                    onCheckedChange = { v -> onUpdate { it.copy(analyzePanelContext = v) } },
                )
            }
            AiSpecialistId.NOVEL -> {
                EInkSwitchRow(
                    title = "Track World Glossary Entities",
                    subtitle = "Attach glossary terminology to light novel summaries",
                    checked = cfg.trackGlossaryEntities,
                    onCheckedChange = { v -> onUpdate { it.copy(trackGlossaryEntities = v) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryDepth.entries.forEach { d ->
                        EInkOutlinedButton(
                            text = if (cfg.summaryDepth == d) "[${d.label}]" else d.label,
                            onClick = { onUpdate { it.copy(summaryDepth = d) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            AiSpecialistId.ANIME -> {
                EInkSliderRow(
                    title = "Episode Adaptation Offset",
                    valueLabel = "${cfg.episodeSyncOffset} ep",
                    value = cfg.episodeSyncOffset.toFloat(),
                    valueRange = -12f..12f,
                    onValueChange = { v -> onUpdate { it.copy(episodeSyncOffset = v.roundToInt()) } },
                )
                EInkSwitchRow(
                    title = "Highlight Canonical Broadcast Order",
                    subtitle = "Prioritize canon sequence over recap specials",
                    checked = cfg.highlightCanonicalOrder,
                    onCheckedChange = { v -> onUpdate { it.copy(highlightCanonicalOrder = v) } },
                )
            }
            AiSpecialistId.OCR -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OcrScriptMode.entries.take(3).forEach { mode ->
                        EInkOutlinedButton(
                            text = if (cfg.ocrScriptMode == mode) "[${mode.name.take(4)}]" else mode.name.take(4),
                            onClick = { onUpdate { it.copy(ocrScriptMode = mode) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                EInkSwitchRow(
                    title = "E-Ink Contrast Preprocessing",
                    subtitle = "Apply grayscale + 1.35x contrast curve before OCR",
                    checked = cfg.preprocessContrastBoost,
                    onCheckedChange = { v -> onUpdate { it.copy(preprocessContrastBoost = v) } },
                )
                EInkSliderRow(
                    title = "Minimum OCR Confidence",
                    valueLabel = formatPercent(cfg.minOcrConfidence),
                    value = cfg.minOcrConfidence,
                    valueRange = 0.30f..0.95f,
                    onValueChange = { v -> onUpdate { it.copy(minOcrConfidence = v) } },
                )
            }
            AiSpecialistId.TRANSLATION -> {
                EInkSwitchRow(
                    title = "Preserve Japanese Honorifics",
                    subtitle = "Retain -san, -kun, -senpai suffixes during translation",
                    checked = cfg.preserveHonorifics,
                    onCheckedChange = { v -> onUpdate { it.copy(preserveHonorifics = v) } },
                )
                EInkSwitchRow(
                    title = "Use Translation Memory Glossary",
                    subtitle = "Match known series terms before generating translations",
                    checked = cfg.useTranslationMemory,
                    onCheckedChange = { v -> onUpdate { it.copy(useTranslationMemory = v) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TranslationTone.entries.forEach { t ->
                        EInkOutlinedButton(
                            text = if (cfg.translationTone == t) "[${t.label}]" else t.label,
                            onClick = { onUpdate { it.copy(translationTone = t) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            AiSpecialistId.EXTENSION -> {
                EInkSwitchRow(
                    title = "Strict Manifest Schema Validation",
                    subtitle = "Enforce UniversalExtensionManifest validation on inspect",
                    checked = cfg.strictManifestValidation,
                    onCheckedChange = { v -> onUpdate { it.copy(strictManifestValidation = v) } },
                )
                EInkSwitchRow(
                    title = "Block Untrusted Repositories",
                    subtitle = "Warn & restrict untrusted or revoked metadata sources",
                    checked = cfg.blockUntrustedRepos,
                    onCheckedChange = { v -> onUpdate { it.copy(blockUntrustedRepos = v) } },
                )
            }
            AiSpecialistId.W2E -> {
                EInkSwitchRow(
                    title = "HTTPS-Only Target Policy",
                    subtitle = "Reject non-HTTPS, localhost, or private IP targets",
                    checked = cfg.allowedHttpsOnly,
                    onCheckedChange = { v -> onUpdate { it.copy(allowedHttpsOnly = v) } },
                )
                EInkSwitchRow(
                    title = "Sandbox Dry-Run Validation",
                    subtitle = "Validate generated selectors before outputting blueprint",
                    checked = cfg.sandboxDryRunBeforeSave,
                    onCheckedChange = { v -> onUpdate { it.copy(sandboxDryRunBeforeSave = v) } },
                )
                EInkSliderRow(
                    title = "Max Generated Selectors",
                    valueLabel = "${cfg.maxGeneratedSelectors}",
                    value = cfg.maxGeneratedSelectors.toFloat(),
                    valueRange = 5f..40f,
                    onValueChange = { v -> onUpdate { it.copy(maxGeneratedSelectors = v.roundToInt()) } },
                )
            }
            AiSpecialistId.READING -> {
                EInkSliderRow(
                    title = "Daily Reading Goal",
                    valueLabel = "${cfg.dailyReadingGoalChapters} ch/day",
                    value = cfg.dailyReadingGoalChapters.toFloat(),
                    valueRange = 1f..50f,
                    onValueChange = { v -> onUpdate { it.copy(dailyReadingGoalChapters = v.roundToInt()) } },
                )
                EInkSliderRow(
                    title = "Stalled Series Threshold",
                    valueLabel = "${cfg.detectStalledSeriesDays} days",
                    value = cfg.detectStalledSeriesDays.toFloat(),
                    valueRange = 3f..60f,
                    onValueChange = { v -> onUpdate { it.copy(detectStalledSeriesDays = v.roundToInt()) } },
                )
            }
            AiSpecialistId.SEARCH -> {
                EInkSwitchRow(
                    title = "Fuzzy Typo Tolerance",
                    subtitle = "Match partial and prefix stems across titles & tags",
                    checked = cfg.fuzzyTypoTolerance,
                    onCheckedChange = { v -> onUpdate { it.copy(fuzzyTypoTolerance = v) } },
                )
                EInkSliderRow(
                    title = "Max Search Results",
                    valueLabel = "${cfg.maxSearchResults}",
                    value = cfg.maxSearchResults.toFloat(),
                    valueRange = 5f..50f,
                    onValueChange = { v -> onUpdate { it.copy(maxSearchResults = v.roundToInt()) } },
                )
            }
            AiSpecialistId.RECOMMENDATION -> {
                EInkSwitchRow(
                    title = "Exclude Library Duplicates",
                    subtitle = "Filter out titles already present in your shelf",
                    checked = cfg.excludeLibraryDuplicates,
                    onCheckedChange = { v -> onUpdate { it.copy(excludeLibraryDuplicates = v) } },
                )
                EInkSliderRow(
                    title = "Genre Similarity Weight",
                    valueLabel = formatPercent(cfg.weightGenreSimilarity),
                    value = cfg.weightGenreSimilarity,
                    valueRange = 0.1f..1.0f,
                    onValueChange = { v -> onUpdate { it.copy(weightGenreSimilarity = v) } },
                )
            }
            AiSpecialistId.PERFORMANCE -> {
                EInkSliderRow(
                    title = "RAM Pressure Auto-Trim Threshold",
                    valueLabel = "${cfg.ramPressureThresholdPercent}%",
                    value = cfg.ramPressureThresholdPercent.toFloat(),
                    valueRange = 50f..95f,
                    onValueChange = { v -> onUpdate { it.copy(ramPressureThresholdPercent = v.roundToInt()) } },
                )
                EInkSwitchRow(
                    title = "Aggressive Cache & Idle Trim",
                    subtitle = "Halve LRU inference cache automatically during pressure audits",
                    checked = cfg.aggressiveBitmapTrim,
                    onCheckedChange = { v -> onUpdate { it.copy(aggressiveBitmapTrim = v) } },
                )
            }
            AiSpecialistId.DATABASE -> {
                EInkSwitchRow(
                    title = "Flag Orphan Records",
                    subtitle = "Inspect dangling track records missing library entries",
                    checked = cfg.autoFlagOrphanRecords,
                    onCheckedChange = { v -> onUpdate { it.copy(autoFlagOrphanRecords = v) } },
                )
                EInkSwitchRow(
                    title = "Allow Destructive Cleanup",
                    subtitle = "Keep OFF for safe read-only Room diagnostics",
                    checked = cfg.allowDestructiveCleanup,
                    onCheckedChange = { v -> onUpdate { it.copy(allowDestructiveCleanup = v) } },
                )
            }
            AiSpecialistId.SECURITY -> {
                EInkSwitchRow(
                    title = "Redact Secrets from Prompts",
                    subtitle = "Mask API keys, bearer tokens, and passwords before inference",
                    checked = cfg.redactSecretsFromPrompts,
                    onCheckedChange = { v -> onUpdate { it.copy(redactSecretsFromPrompts = v) } },
                )
                EInkSwitchRow(
                    title = "Audit All AI Reads & Writes",
                    subtitle = "Record security access trail entries",
                    checked = cfg.auditAllReadsWrites,
                    onCheckedChange = { v -> onUpdate { it.copy(auditAllReadsWrites = v) } },
                )
            }
            AiSpecialistId.AUTOMATION -> {
                EInkSwitchRow(
                    title = "Allow Background Rule Execution",
                    subtitle = "Keep OFF to restrict smart actions to foreground sessions",
                    checked = cfg.allowBackgroundRules,
                    onCheckedChange = { v -> onUpdate { it.copy(allowBackgroundRules = v) } },
                )
                EInkSliderRow(
                    title = "Max Actions Per Trigger",
                    valueLabel = "${cfg.maxActionsPerTrigger}",
                    value = cfg.maxActionsPerTrigger.toFloat(),
                    valueRange = 1f..5f,
                    onValueChange = { v -> onUpdate { it.copy(maxActionsPerTrigger = v.roundToInt()) } },
                )
            }
            AiSpecialistId.UI -> {
                EInkSwitchRow(
                    title = "E-Ink High Contrast Audit",
                    subtitle = "Enforce sharp square outlines and high-contrast typography",
                    checked = cfg.einkHighContrastAudit,
                    onCheckedChange = { v -> onUpdate { it.copy(einkHighContrastAudit = v) } },
                )
            }
            AiSpecialistId.DIAGNOSTICS -> {
                EInkSwitchRow(
                    title = "Include Recent Failure Summary",
                    subtitle = "Surface recent AI errors in diagnostics reports",
                    checked = cfg.includeStackSummary,
                    onCheckedChange = { v -> onUpdate { it.copy(includeStackSummary = v) } },
                )
                EInkSwitchRow(
                    title = "Auto-Check App Check & Room DB",
                    subtitle = "Verify Firebase initialization and Room row accessibility",
                    checked = cfg.autoCheckAppCheckAndDb,
                    onCheckedChange = { v -> onUpdate { it.copy(autoCheckAppCheckAndDb = v) } },
                )
            }
            AiSpecialistId.KNOWLEDGE -> {
                EInkSwitchRow(
                    title = "Learn From Saved User Insights",
                    subtitle = "Allow workspace feedback to enrich local RAG documents",
                    checked = cfg.learnFromUserFeedback,
                    onCheckedChange = { v -> onUpdate { it.copy(learnFromUserFeedback = v) } },
                )
                EInkSwitchRow(
                    title = "Prune Low-Confidence Entries",
                    subtitle = "Automatically remove unverified duplicates during indexing",
                    checked = cfg.pruneLowConfidenceEntries,
                    onCheckedChange = { v -> onUpdate { it.copy(pruneLowConfidenceEntries = v) } },
                )
            }
            AiSpecialistId.MEDIA_PROCESSING -> {
                EInkSliderRow(
                    title = "Max Vision Dimension",
                    valueLabel = "${cfg.maxImageDimensionPx}px",
                    value = cfg.maxImageDimensionPx.toFloat(),
                    valueRange = 512f..2048f,
                    onValueChange = { v -> onUpdate { it.copy(maxImageDimensionPx = v.roundToInt()) } },
                )
                EInkSwitchRow(
                    title = "Strip EXIF Metadata Before Vision",
                    subtitle = "Remove camera/location metadata before image analysis",
                    checked = cfg.stripExifBeforeVision,
                    onCheckedChange = { v -> onUpdate { it.copy(stripExifBeforeVision = v) } },
                )
                EInkSliderRow(
                    title = "WebP Compression Quality",
                    valueLabel = "${cfg.compressWebpQuality}%",
                    value = cfg.compressWebpQuality.toFloat(),
                    valueRange = 40f..95f,
                    onValueChange = { v -> onUpdate { it.copy(compressWebpQuality = v.roundToInt()) } },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SpecialistDirectoryCardPreview() {
    AkariTheme {
        SpecialistDirectoryCard(
            spec = AiSpecialistId.MANGA,
            cfg = SpecialistConfig(AiSpecialistId.MANGA),
            isLoaded = true,
            onToggleEnabled = {},
            onOpenSettings = {},
            onLaunch = {},
        )
    }
}
