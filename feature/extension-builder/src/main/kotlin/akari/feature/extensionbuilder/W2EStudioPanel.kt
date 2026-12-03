package akari.feature.extensionbuilder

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import akari.core.database.WebsiteAnalysisRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.SquareShape
import akari.core.media.MediaType
import akari.core.media.W2EStageResult
import akari.core.media.W2EStageStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun W2EStudioPanel(
    w2eEngine: WebsiteToExtensionEngine,
    websiteAnalysisRepository: WebsiteAnalysisRepository? = null,
    initialUrl: String = "https://example.org/manga",
    onExtensionInstalled: (String) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val recentHistory by (websiteAnalysisRepository?.observeRecent()
        ?: kotlinx.coroutines.flow.flowOf(emptyList()))
        .collectAsStateWithLifecycle(emptyList())

    var urlInput by remember { mutableStateOf(initialUrl) }
    var nameOverride by remember { mutableStateOf("") }
    var selectedMediaTypes by remember { mutableStateOf(setOf(MediaType.MANGA)) }
    var allowWebViewFallback by remember { mutableStateOf(true) }
    var isRunning by remember { mutableStateOf(false) }
    var liveStages by remember { mutableStateOf<List<W2EStageResult>>(emptyList()) }
    var generationResult by remember { mutableStateOf<W2EGenerationResult?>(null) }
    var userApproved by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AkariCompactUi.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AkariStatusPill(
            label = "19-Step AI Website-to-Extension Studio",
            icon = Icons.Default.AutoAwesome,
        )

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("Target Website HTTPS URL") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().testTag("w2e_url_input"),
        )

        OutlinedTextField(
            value = nameOverride,
            onValueChange = { nameOverride = it },
            label = { Text("Extension Name (Optional)") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().testTag("w2e_name_input"),
        )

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
                    },
                    shape = SquareShape,
                    label = { Text(mt.name, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp),
                )
            }
            FilterChip(
                selected = allowWebViewFallback,
                onClick = { allowWebViewFallback = !allowWebViewFallback },
                shape = SquareShape,
                label = { Text("WebView Fallback", style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.height(28.dp),
            )
        }

        AkariCompactButton(
            enabled = !isRunning && urlInput.isNotBlank(),
            onClick = {
                scope.launch {
                    isRunning = true
                    userApproved = false
                    generationResult = null
                    statusMessage = "Running 19-step analysis & synthesis…"
                    val res = w2eEngine.generateExtension(
                        targetUrl = urlInput.trim(),
                        preferredName = nameOverride.trim().ifBlank { null },
                        mediaTypes = selectedMediaTypes.toList(),
                        allowWebViewFallback = allowWebViewFallback,
                        onStageProgress = { liveStages = it },
                    )
                    isRunning = false
                    res.onSuccess { gen ->
                        generationResult = gen
                        liveStages = gen.stages
                        statusMessage = "19-step pipeline completed for '${gen.manifest.name}'. Approve below to install."
                    }.onFailure { err ->
                        statusMessage = "W2E blocked: ${err.localizedMessage}"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("w2e_run_pipeline_btn"),
        ) {
            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
            Text(" Run 19-Step W2E Pipeline", style = MaterialTheme.typography.labelMedium)
        }

        if (isRunning) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        statusMessage?.let { msg ->
            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        if (liveStages.isNotEmpty()) {
            Card(
                shape = SquareShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Pipeline Stages (${liveStages.count { it.status == W2EStageStatus.PASSED || it.status == W2EStageStatus.FALLBACK }}/${liveStages.size})", style = MaterialTheme.typography.titleSmall)
                    liveStages.forEach { st ->
                        val badge = when (st.status) {
                            W2EStageStatus.PASSED -> "PASS"
                            W2EStageStatus.FALLBACK -> "WV/FB"
                            W2EStageStatus.SKIPPED -> "SKIP"
                            W2EStageStatus.FAILED -> "FAIL"
                            W2EStageStatus.RUNNING -> "RUN"
                            W2EStageStatus.PENDING -> "WAIT"
                        }
                        Text(
                            text = "[$badge] ${st.name}: ${st.detail}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (st.status == W2EStageStatus.FAILED) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
            }
        }

        generationResult?.let { gen ->
            Card(
                shape = SquareShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("Staged Manifest: ${gen.manifest.name} (${gen.manifest.id})", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        AkariStatusPill(
                            label = if (gen.validationReport.allPassed) "4-Stage Validated" else "Needs Fix",
                            icon = if (gen.validationReport.allPassed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                        )
                        gen.exportedZipFile?.let { file ->
                            AkariStatusPill(label = file.name, icon = Icons.Default.Public)
                        }
                    }
                    Text("List: ${gen.manifest.listSelector}", style = MaterialTheme.typography.labelSmall)
                    Text("Chapters: ${gen.manifest.chapterSelector}", style = MaterialTheme.typography.labelSmall)
                    Text("Pages: ${gen.manifest.contentSelector}", style = MaterialTheme.typography.labelSmall)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = userApproved,
                            onCheckedChange = { userApproved = it },
                            modifier = Modifier.scale(0.85f).testTag("w2e_approve_checkbox"),
                        )
                        Text(
                            "I verified the 19-step analysis and approve installing this extension.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    AkariCompactButton(
                        enabled = userApproved && gen.validationReport.allPassed,
                        onClick = {
                            scope.launch {
                                val installRes = w2eEngine.approveAndInstall(gen, userApproved = userApproved)
                                installRes.onSuccess { installed ->
                                    statusMessage = "Installed '${installed.name}' via W2E Studio!"
                                    onExtensionInstalled(installed.id)
                                }.onFailure { err ->
                                    statusMessage = "Install blocked: ${err.localizedMessage}"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("w2e_install_btn"),
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Approve & Install W2E Extension", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (recentHistory.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            AkariStatusPill(label = "Recent W2E History (${recentHistory.size})", icon = Icons.Default.History)
            recentHistory.take(5).forEach { rec ->
                Card(
                    shape = SquareShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Text("${rec.domain} · ${rec.structureSummary}", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "Lang: ${rec.detectedLanguage} · Conf: ${(rec.confidenceScore * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
