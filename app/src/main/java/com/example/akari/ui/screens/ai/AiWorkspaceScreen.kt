package com.example.akari.ui.screens.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.akari.data.ai.AiExecutionOrigin
import com.example.akari.data.ai.AiRuntimeSnapshot
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.data.ai.AiTaskResult
import com.example.akari.data.ai.GeneralAiSettings
import com.example.akari.ui.theme.AkariTheme
import com.example.akari.ui.theme.JetBrainsMono

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiWorkspaceScreen(
    viewModel: AiViewModel,
    initialSpecialistId: String,
    initialMangaId: Long,
    initialPrompt: String,
    onBack: () -> Unit,
    onOpenSpecialists: () -> Unit,
    onOpenSpecialistSettings: (String) -> Unit,
    onOpenModelsPerformance: () -> Unit,
    onOpenKnowledge: () -> Unit,
    onOpenSecurityAudit: () -> Unit,
    onOpenDiagnosticsSelfTest: () -> Unit,
) {
    val selectedSpecialist by viewModel.selectedSpecialist.collectAsStateWithLifecycle()
    val autoRoute by viewModel.autoRouteMode.collectAsStateWithLifecycle()
    val generalSettings by viewModel.generalSettings.collectAsStateWithLifecycle()
    val runtime by viewModel.runtimeSnapshot.collectAsStateWithLifecycle()
    val taskState by viewModel.taskState.collectAsStateWithLifecycle()

    var promptText by rememberSaveable { mutableStateOf(initialPrompt) }
    var targetUrlText by rememberSaveable { mutableStateOf("https://example-manga.org/series") }

    LaunchedEffect(initialSpecialistId, initialPrompt) {
        val spec = AiSpecialistId.fromId(initialSpecialistId)
        viewModel.selectSpecialist(spec, autoRoute = initialSpecialistId == "core" && initialPrompt.isBlank())
        if (initialPrompt.isNotBlank()) {
            promptText = initialPrompt
            viewModel.submitTask(
                prompt = initialPrompt,
                targetMangaId = initialMangaId.takeIf { it > 0L },
                overrideSpecialist = spec,
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("AKARI AI WORKSPACE", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono)
                        Text(
                            text = if (generalSettings.offlineFirstMode) "OFFLINE LOCAL + RAG" else "HYBRID LOCAL + GEMINI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenSpecialistSettings(selectedSpecialist.id) },
                        modifier = Modifier.testTag("ai_settings_shortcut"),
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Specialist settings")
                    }
                },
            )
        },
    ) { padding ->
        AiWorkspaceBody(
            modifier = Modifier.padding(padding),
            selectedSpecialist = selectedSpecialist,
            autoRoute = autoRoute,
            generalSettings = generalSettings,
            runtime = runtime,
            taskState = taskState,
            promptText = promptText,
            targetUrlText = targetUrlText,
            onPromptChange = { promptText = it },
            onUrlChange = { targetUrlText = it },
            onSelectSpecialist = { id, auto -> viewModel.selectSpecialist(id, auto) },
            onToggleOffline = { offline ->
                viewModel.updateGeneralSettings { it.copy(offlineFirstMode = offline) }
            },
            onSubmit = {
                viewModel.submitTask(
                    prompt = promptText,
                    targetMangaId = initialMangaId.takeIf { it > 0L },
                    urlInput = if (selectedSpecialist == AiSpecialistId.W2E) targetUrlText else null,
                )
            },
            onConfirmApproval = viewModel::confirmPendingApproval,
            onDismissApproval = viewModel::dismissPendingApproval,
            onSaveInsight = viewModel::saveInsightToKnowledge,
            onOpenSpecialists = onOpenSpecialists,
            onOpenModelsPerformance = onOpenModelsPerformance,
            onOpenKnowledge = onOpenKnowledge,
            onOpenSecurityAudit = onOpenSecurityAudit,
            onOpenDiagnosticsSelfTest = onOpenDiagnosticsSelfTest,
        )
    }
}

@Composable
fun AiWorkspaceBody(
    modifier: Modifier = Modifier,
    selectedSpecialist: AiSpecialistId,
    autoRoute: Boolean,
    generalSettings: GeneralAiSettings,
    runtime: AiRuntimeSnapshot,
    taskState: AiTaskUiState,
    promptText: String,
    targetUrlText: String,
    onPromptChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onSelectSpecialist: (AiSpecialistId, Boolean) -> Unit,
    onToggleOffline: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onConfirmApproval: (com.example.akari.data.ai.AiPendingApproval) -> Unit,
    onDismissApproval: () -> Unit,
    onSaveInsight: (String, String) -> Unit,
    onOpenSpecialists: () -> Unit,
    onOpenModelsPerformance: () -> Unit,
    onOpenKnowledge: () -> Unit,
    onOpenSecurityAudit: () -> Unit,
    onOpenDiagnosticsSelfTest: () -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Low-RAM & Security Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EInkMetricTile(
                    label = "FREE RAM",
                    value = "${runtime.availableDeviceRamMb} MB",
                    modifier = Modifier.weight(1f),
                )
                EInkMetricTile(
                    label = "LOADED",
                    value = "${runtime.loadedSpecialists.size} MODS",
                    modifier = Modifier.weight(1f),
                )
                EInkMetricTile(
                    label = "CACHE HITS",
                    value = "${runtime.cacheHitCount}",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Workspace Navigation Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EInkOutlinedButton(
                    text = "19 Specialists",
                    onClick = onOpenSpecialists,
                    modifier = Modifier.testTag("nav_ai_specialists"),
                )
                EInkOutlinedButton(
                    text = "Memory & Models",
                    onClick = onOpenModelsPerformance,
                    modifier = Modifier.testTag("nav_ai_models"),
                )
                EInkOutlinedButton(
                    text = "Knowledge RAG",
                    onClick = onOpenKnowledge,
                    modifier = Modifier.testTag("nav_ai_knowledge"),
                )
                EInkOutlinedButton(
                    text = "Security & Audit",
                    onClick = onOpenSecurityAudit,
                    modifier = Modifier.testTag("nav_ai_security"),
                )
                EInkOutlinedButton(
                    text = "Self-Test & Diag",
                    onClick = onOpenDiagnosticsSelfTest,
                    modifier = Modifier.testTag("nav_ai_diagnostics"),
                )
            }
        }

        // Mode + Specialist Selector
        item {
            EInkCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EInkSectionHeader(
                        title = "Coordinator & Specialist Target",
                        subtitle = if (autoRoute) "Auto-routing across 19 domains" else "Pinned: ${selectedSpecialist.displayName}",
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = EInkSquareShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = if (generalSettings.offlineFirstMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onToggleOffline(!generalSettings.offlineFirstMode) }
                            .testTag("ai_offline_mode_chip"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (generalSettings.offlineFirstMode) "OFFLINE" else "HYBRID",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        SpecialistChip(
                            label = "AUTO",
                            selected = autoRoute,
                            onClick = { onSelectSpecialist(AiSpecialistId.CORE, true) },
                        )
                    }
                    items(AiSpecialistId.entries) { spec ->
                        SpecialistChip(
                            label = spec.shortCode,
                            selected = !autoRoute && selectedSpecialist == spec,
                            onClick = { onSelectSpecialist(spec, false) },
                        )
                    }
                }
            }
        }

        // Prompt Console
        item {
            EInkCard {
                OutlinedTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    label = { Text("Ask AKARI AI (text / visual only)") },
                    placeholder = { Text("e.g., Summarize Astral Horizon, OCR sample page, check DB health...") },
                    shape = EInkSquareShape,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_prompt_input"),
                )
                if (!autoRoute && selectedSpecialist == AiSpecialistId.W2E) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = targetUrlText,
                        onValueChange = onUrlChange,
                        label = { Text("HTTPS Source URL for W2E") },
                        singleLine = true,
                        shape = EInkSquareShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_w2e_url_input"),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QuickPromptChip("Library Pace") {
                        onSelectSpecialist(AiSpecialistId.READING, false)
                        onPromptChange("Analyze my reading pace and suggest next chapters")
                    }
                    QuickPromptChip("OCR Page") {
                        onSelectSpecialist(AiSpecialistId.OCR, false)
                        onPromptChange("Preprocess and analyze reader sample page for OCR")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    EInkButton(
                        text = "RUN",
                        onClick = onSubmit,
                        enabled = taskState !is AiTaskUiState.Loading,
                        modifier = Modifier.testTag("ai_send_button"),
                    )
                }
            }
        }

        // Execution Output / Approval Gate / Error Surface
        item {
            when (taskState) {
                is AiTaskUiState.Idle -> {
                    EInkCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                "19 AI Specialists ready (Zero Voice AI). Select a domain or enter a prompt to begin.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                is AiTaskUiState.Loading -> {
                    EInkCard {
                        Text("Running specialist & RAG context...", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
                is AiTaskUiState.Streaming -> {
                    EInkCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            EInkBadge(text = taskState.specialist.shortCode, highlighted = true)
                            Text("STREAMING OUTPUT", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(taskState.partialText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                is AiTaskUiState.NeedsApproval -> {
                    val pending = taskState.pending
                    EInkCard(
                        borderColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("ai_approval_card"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("USER APPROVAL REQUIRED", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(pending.summary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(pending.riskReason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EInkButton(
                                text = "Approve & Run",
                                onClick = { onConfirmApproval(pending) },
                                modifier = Modifier.weight(1f).testTag("ai_approve_button"),
                            )
                            EInkOutlinedButton(
                                text = "Deny",
                                onClick = onDismissApproval,
                                modifier = Modifier.weight(1f).testTag("ai_deny_button"),
                            )
                        }
                    }
                }
                is AiTaskUiState.Error -> {
                    EInkCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                        borderColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("ai_error_banner"),
                    ) {
                        EInkBadge(text = "ERROR", error = true)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(taskState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        if (!taskState.localFallbackText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Local Domain Context:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(taskState.localFallbackText, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is AiTaskUiState.Success -> {
                    val res = taskState.result
                    EInkCard(modifier = Modifier.testTag("ai_result_card")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                EInkBadge(text = res.specialistId.shortCode, highlighted = true)
                                EInkBadge(text = res.origin.label)
                            }
                            Text(
                                "${res.durationMs}ms • ${res.modelUsed}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMono,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(res.responseText, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "RAG hits: ${res.citations.size} • Saved ~${res.compressedTokensSaved} tokens",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            IconButton(
                                onClick = { onSaveInsight(res.title, res.responseText.take(600)) },
                                modifier = Modifier.testTag("ai_save_knowledge_button"),
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save insight to knowledge base")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialistChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .background(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                EInkSquareShape,
            )
            .border(1.dp, MaterialTheme.colorScheme.outline, EInkSquareShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun QuickPromptChip(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, EInkSquareShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun AiWorkspacePreview() {
    AkariTheme {
        AiWorkspaceBody(
            selectedSpecialist = AiSpecialistId.MANGA,
            autoRoute = false,
            generalSettings = GeneralAiSettings(),
            runtime = AiRuntimeSnapshot(
                totalDeviceRamMb = 4096,
                availableDeviceRamMb = 1420,
                heapUsedMb = 48,
                heapMaxMb = 256,
                ramUsagePercent = 65,
                isLowMemoryDevice = true,
                batteryPercent = 82,
                loadedSpecialists = listOf(AiSpecialistId.CORE, AiSpecialistId.MANGA),
                cacheEntryCount = 4,
                cacheHitCount = 7,
                cacheMissCount = 2,
                activeTaskCount = 0,
            ),
            taskState = AiTaskUiState.Success(
                AiTaskResult(
                    requestId = "preview",
                    specialistId = AiSpecialistId.MANGA,
                    title = "Manga Specialist",
                    responseText = "MANGA INTELLIGENCE — Astral Horizon\nProgress: 1/3 chapters read (Spoiler Guard ON)",
                    origin = AiExecutionOrigin.LOCAL_SPECIALIST,
                    durationMs = 14,
                    compressedTokensSaved = 18,
                ),
            ),
            promptText = "Summarize Astral Horizon without spoilers",
            targetUrlText = "https://example-manga.org/series",
            onPromptChange = {},
            onUrlChange = {},
            onSelectSpecialist = { _, _ -> },
            onToggleOffline = {},
            onSubmit = {},
            onConfirmApproval = {},
            onDismissApproval = {},
            onSaveInsight = { _, _ -> },
            onOpenSpecialists = {},
            onOpenModelsPerformance = {},
            onOpenKnowledge = {},
            onOpenSecurityAudit = {},
            onOpenDiagnosticsSelfTest = {},
        )
    }
}
