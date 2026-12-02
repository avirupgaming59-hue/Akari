package com.example.akari.ui.screens.ai

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.example.akari.data.ai.QuantizationProfile
import com.example.akari.data.ai.SelfTestCheck
import com.example.akari.data.ai.SelfTestStatus
import com.example.akari.ui.theme.AkariTheme
import com.example.akari.ui.theme.JetBrainsMono
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiModelsPerformanceScreen(
    viewModel: AiViewModel,
    onBack: () -> Unit,
) {
    val runtime by viewModel.runtimeSnapshot.collectAsStateWithLifecycle()
    val mem by viewModel.memorySettings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("LOW-RAM & MODELS", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono) },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    EInkMetricTile("RAM USED", "${runtime.ramUsagePercent}%", Modifier.weight(1f))
                    EInkMetricTile("HEAP", "${runtime.heapUsedMb}/${runtime.heapMaxMb}M", Modifier.weight(1f))
                    EInkMetricTile("CACHE", "${runtime.cacheEntryCount}/${mem.maxCacheEntries}", Modifier.weight(1f))
                }
            }
            item {
                EInkCard {
                    EInkSectionHeader(
                        title = "Quantization & Memory Tier (Android 11+)",
                        subtitle = mem.quantizationProfile.label,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuantizationProfile.entries.forEach { profile ->
                            EInkOutlinedButton(
                                text = if (mem.quantizationProfile == profile) "[${profile.name.substringBefore("_")}]" else profile.name.substringBefore("_"),
                                onClick = { viewModel.updateMemorySettings { it.copy(quantizationProfile = profile) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EInkButton(
                            text = "Unload All Idle",
                            onClick = viewModel::unloadAllIdle,
                            modifier = Modifier.weight(1f).testTag("unload_all_idle_button"),
                        )
                        EInkOutlinedButton(
                            text = "Clear Cache",
                            onClick = viewModel::clearInferenceCache,
                            modifier = Modifier.weight(1f).testTag("clear_cache_button"),
                        )
                    }
                }
            }
            item {
                EInkSwitchRow(
                    title = "Low-RAM Optimization Mode",
                    subtitle = "Cap active specialist slots and trim context budgets aggressively",
                    checked = mem.lowRamModeEnabled,
                    onCheckedChange = { v -> viewModel.updateMemorySettings { it.copy(lowRamModeEnabled = v) } },
                )
            }
            item {
                EInkSwitchRow(
                    title = "Prompt Compression",
                    subtitle = "Deduplicate blank/repeated context lines prior to inference",
                    checked = mem.promptCompressionEnabled,
                    onCheckedChange = { v -> viewModel.updateMemorySettings { it.copy(promptCompressionEnabled = v) } },
                )
            }
            item {
                EInkSwitchRow(
                    title = "LRU Result Cache",
                    subtitle = "Serve repeated specialist queries from local memory cache",
                    checked = mem.resultCacheEnabled,
                    onCheckedChange = { v -> viewModel.updateMemorySettings { it.copy(resultCacheEnabled = v) } },
                )
            }
            item {
                EInkSliderRow(
                    title = "Max Loaded Specialists",
                    valueLabel = "${mem.maxLoadedSpecialists} slots",
                    value = mem.maxLoadedSpecialists.toFloat(),
                    valueRange = 1f..6f,
                    onValueChange = { v -> viewModel.updateMemorySettings { it.copy(maxLoadedSpecialists = v.roundToInt()) } },
                )
            }
            item {
                EInkSliderRow(
                    title = "Max Context Budget",
                    valueLabel = "${mem.maxContextTokens} tok",
                    value = mem.maxContextTokens.toFloat(),
                    valueRange = 512f..4096f,
                    onValueChange = { v -> viewModel.updateMemorySettings { it.copy(maxContextTokens = v.roundToInt()) } },
                )
            }
            item {
                EInkSectionHeader(title = "Currently Loaded In Memory (${runtime.loadedSpecialists.size})")
            }
            items(runtime.loadedSpecialists, key = { it.id }) { spec ->
                EInkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${spec.displayName} (~${spec.estimatedMemoryMb}MB)", style = MaterialTheme.typography.bodyMedium)
                        EInkOutlinedButton(text = "Unload", onClick = { viewModel.unloadSpecialist(spec) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiKnowledgeScreen(
    viewModel: AiViewModel,
    onBack: () -> Unit,
) {
    val stats by viewModel.knowledgeStats.collectAsStateWithLifecycle()
    val kSettings by viewModel.knowledgeSettings.collectAsStateWithLifecycle()
    val hits by viewModel.ragSearchHits.collectAsStateWithLifecycle()
    val docs by viewModel.knowledgeDocs.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var noteTitle by rememberSaveable { mutableStateOf("") }
    var noteContent by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("KNOWLEDGE & RAG", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono) },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    EInkMetricTile("INDEXED", "${stats.totalDocuments}", Modifier.weight(1f))
                    EInkMetricTile("VERIFIED", "${stats.verifiedCount}", Modifier.weight(1f))
                    EInkMetricTile("STALE", "${stats.staleCount}", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    EInkButton(
                        text = "Rebuild RAG Index",
                        onClick = viewModel::rebuildRagIndex,
                        modifier = Modifier.weight(1f).testTag("rebuild_rag_button"),
                    )
                    EInkOutlinedButton(
                        text = "Prune Low-Conf",
                        onClick = viewModel::pruneLowConfidenceKnowledge,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                EInkSwitchRow(
                    title = "Enable Local RAG Retrieval",
                    subtitle = "Inject top matching library, note, and manifest chunks into prompts",
                    checked = kSettings.ragEnabled,
                    onCheckedChange = { v -> viewModel.updateKnowledgeSettings { it.copy(ragEnabled = v) } },
                )
            }
            item {
                EInkSwitchRow(
                    title = "Deduplicate Indexed Chunks",
                    subtitle = "Skip repeated knowledge records during rebuilds",
                    checked = kSettings.deduplicateOnIndex,
                    onCheckedChange = { v -> viewModel.updateKnowledgeSettings { it.copy(deduplicateOnIndex = v) } },
                )
            }
            item {
                EInkCard {
                    EInkSectionHeader(title = "Test Semantic Search")
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search indexed knowledge...") },
                        singleLine = true,
                        shape = EInkSquareShape,
                        modifier = Modifier.fillMaxWidth().testTag("rag_search_input"),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EInkButton(
                        text = "Search Index",
                        onClick = { viewModel.searchRag(searchQuery) },
                        modifier = Modifier.fillMaxWidth().testTag("rag_search_button"),
                    )
                    hits.forEach { hit ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "• ${hit.document.title} (${formatPercent(hit.score)}) [${hit.document.kind.label}]",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            item {
                EInkCard {
                    EInkSectionHeader(title = "Add Learned Knowledge Note")
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        shape = EInkSquareShape,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("Fact or lore summary") },
                        shape = EInkSquareShape,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EInkButton(
                        text = "Save & Index",
                        onClick = {
                            viewModel.saveInsightToKnowledge(noteTitle, noteContent)
                            noteTitle = ""
                            noteContent = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item {
                EInkSectionHeader(title = "Indexed Sources (${docs.size})")
            }
            items(docs.take(15), key = { it.id }) { doc ->
                EInkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        EInkBadge(text = doc.kind.label)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(doc.content.take(140), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSecurityAuditScreen(
    viewModel: AiViewModel,
    onBack: () -> Unit,
) {
    val general by viewModel.generalSettings.collectAsStateWithLifecycle()
    val configs by viewModel.specialistConfigs.collectAsStateWithLifecycle()
    val securityCfg = configs[AiSpecialistId.SECURITY]
    val rules by viewModel.automationRules.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLog.collectAsStateWithLifecycle()
    val activityLogs by viewModel.activityLog.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("SECURITY & AUDIT", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono) },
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
                EInkSwitchRow(
                    title = "Require Approval For Sensitive Actions",
                    subtitle = "Pause W2E, Extension inspection, DB, Security & Automation behind user confirmation",
                    checked = general.requireApprovalForSensitiveActions,
                    onCheckedChange = { v -> viewModel.updateGeneralSettings { it.copy(requireApprovalForSensitiveActions = v) } },
                )
            }
            if (securityCfg != null) {
                item {
                    EInkSwitchRow(
                        title = "Redact API Keys & Secrets in Prompts",
                        subtitle = "Scrub tokens before local or Gemini inference",
                        checked = securityCfg.redactSecretsFromPrompts,
                        onCheckedChange = { v ->
                            viewModel.updateSpecialistConfig(AiSpecialistId.SECURITY) { it.copy(redactSecretsFromPrompts = v) }
                        },
                    )
                }
            }
            item { EInkSectionHeader(title = "Guarded Automation Rules") }
            items(rules, key = { it.id }) { rule ->
                EInkSwitchRow(
                    title = rule.name,
                    subtitle = "${rule.triggerEvent} — ${rule.actionDescription}",
                    checked = rule.enabled,
                    onCheckedChange = { enabled -> viewModel.toggleAutomationRule(rule.id, enabled) },
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EInkSectionHeader(title = "Security Audit Trail (${auditLogs.size})", modifier = Modifier.weight(1f))
                    EInkOutlinedButton(text = "Clear", onClick = viewModel::clearAuditLog)
                }
            }
            items(auditLogs.take(20), key = { it.id }) { log ->
                EInkCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EInkBadge(text = log.specialistId.shortCode, highlighted = true)
                        EInkBadge(text = log.action)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${log.targetResource} -> ${log.outcome} (redactions=${log.redactionsApplied})", style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EInkSectionHeader(title = "AI Activity History (${activityLogs.size})", modifier = Modifier.weight(1f))
                    EInkOutlinedButton(text = "Clear", onClick = viewModel::clearActivityHistory)
                }
            }
            items(activityLogs.take(15), key = { it.id }) { act ->
                EInkCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EInkBadge(text = act.specialistId.shortCode)
                        EInkBadge(text = act.origin.label, error = !act.success)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${act.promptSummary} (${act.durationMs}ms)", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDiagnosticsSelfTestScreen(
    viewModel: AiViewModel,
    onBack: () -> Unit,
) {
    val report by viewModel.selfTestReport.collectAsStateWithLifecycle()
    val running by viewModel.isRunningSelfTests.collectAsStateWithLifecycle()
    val runtime by viewModel.runtimeSnapshot.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("DIAGNOSTICS & SELF-TEST", fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono) },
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
                EInkCard {
                    EInkSectionHeader(
                        title = "Automated System Audit & Self-Tests",
                        subtitle = "Verifies Voice AI exclusion, all 19 specialists, settings bounds, security redaction, Low-RAM LRU, and RAG.",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    EInkButton(
                        text = if (running) "Running Suite..." else "Run Full Self-Test Suite",
                        onClick = viewModel::runSelfTests,
                        enabled = !running,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_self_test_button"),
                    )
                    if (running) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    EInkMetricTile("FREE RAM", "${runtime.availableDeviceRamMb}M", Modifier.weight(1f))
                    EInkMetricTile("BATTERY", "${runtime.batteryPercent}%", Modifier.weight(1f))
                    EInkMetricTile("PASSED", "${report?.passedCount ?: 0}/${report?.checks?.size ?: 7}", Modifier.weight(1f))
                }
            }
            report?.let { suite ->
                items(suite.checks, key = { it.id }) { check ->
                    SelfTestCheckCard(check)
                }
            }
        }
    }
}

@Composable
private fun SelfTestCheckCard(check: SelfTestCheck) {
    EInkCard(
        borderColor = when (check.status) {
            SelfTestStatus.PASS -> MaterialTheme.colorScheme.outline
            SelfTestStatus.WARN -> MaterialTheme.colorScheme.primary
            SelfTestStatus.FAIL -> MaterialTheme.colorScheme.error
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EInkBadge(
                    text = check.status.label,
                    highlighted = check.status == SelfTestStatus.PASS,
                    error = check.status == SelfTestStatus.FAIL,
                )
                EInkBadge(text = check.module)
            }
            Text("${check.durationMs}ms", style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMono)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(check.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(check.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true)
@Composable
private fun SelfTestCheckCardPreview() {
    AkariTheme {
        SelfTestCheckCard(
            SelfTestCheck(
                id = "audit-19-specialists",
                module = "Architecture",
                name = "Verify all 19 AI specialists registered",
                status = SelfTestStatus.PASS,
                detail = "All 19 required specialist domains registered cleanly (0 Voice AI)",
                durationMs = 4,
            ),
        )
    }
}
