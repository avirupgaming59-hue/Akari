package akari.feature.cloudbackup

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.CloudJobEntity
import akari.core.database.CloudJobRepository
import akari.core.database.SettingsRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudRuntimeScreen(
    settingsRepository: SettingsRepository,
    cloudJobRepository: CloudJobRepository,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val jobs by cloudJobRepository.observeJobs().collectAsStateWithLifecycle(emptyList())

    var endpointInput by remember(settings?.cloudRuntimeEndpoint) {
        mutableStateOf(settings?.cloudRuntimeEndpoint.orEmpty())
    }
    var selectedJobType by remember { mutableStateOf("HEALTH_PROBE") }
    var statusNote by remember { mutableStateOf<String?>(null) }

    val okHttp = remember { NetworkSecurityUtils.createOkHttpClient(connectTimeoutSec = 10, readTimeoutSec = 15) }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Cloud Runtime & Workers", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("cloud_runtime_back_btn")) {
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
            AkariStatusPill(
                label = "Zero-Cost Optional Worker · HTTPS + SSRF Protected",
                icon = Icons.Default.Shield,
            )

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Remote Worker / Self-Hosted Endpoint", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = endpointInput,
                        onValueChange = { endpointInput = it },
                        label = { Text("HTTPS Worker URL (Optional)") },
                        placeholder = { Text("https://worker.example.org/health", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().testTag("cloud_endpoint_input"),
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("HEALTH_PROBE", "EXTENSION_DRY_RUN", "BACKUP_SYNC").forEach { kind ->
                            FilterChip(
                                selected = selectedJobType == kind,
                                onClick = { selectedJobType = kind },
                                label = { Text(kind, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(28.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AkariCompactTonalButton(
                            onClick = {
                                scope.launch {
                                    when (val check = NetworkSecurityUtils.validatePublicHttpsUrl(endpointInput)) {
                                        is UrlValidationResult.Valid -> {
                                            settingsRepository.setCloudRuntimeEndpoint(check.normalizedUrl)
                                            statusNote = "Saved valid HTTPS endpoint: ${check.normalizedUrl}"
                                        }
                                        is UrlValidationResult.Rejected -> {
                                            statusNote = check.reason
                                        }
                                    }
                                }
                            },
                        ) {
                            Text("Save Endpoint", style = MaterialTheme.typography.labelMedium)
                        }

                        AkariCompactButton(
                            onClick = {
                                scope.launch {
                                    val url = endpointInput.trim()
                                    val check = NetworkSecurityUtils.validatePublicHttpsUrl(url)
                                    val jobId = UUID.randomUUID().toString()
                                    if (check is UrlValidationResult.Rejected) {
                                        statusNote = check.reason
                                        cloudJobRepository.recordJob(
                                            CloudJobEntity(
                                                id = jobId,
                                                runtimeEndpoint = url.ifBlank { "none" },
                                                jobType = selectedJobType,
                                                status = "BLOCKED",
                                                logs = check.reason,
                                            ),
                                        )
                                        return@launch
                                    }
                                    val validUrl = (check as UrlValidationResult.Valid).normalizedUrl
                                    val resultText = withContext(Dispatchers.IO) {
                                        runCatching {
                                            val req = Request.Builder().url(validUrl).get().build()
                                            okHttp.newCall(req).execute().use { resp ->
                                                "HTTP ${resp.code} (${resp.message}) in ${resp.receivedResponseAtMillis - resp.sentRequestAtMillis}ms"
                                            }
                                        }.getOrElse { "Network error: ${it.localizedMessage}" }
                                    }
                                    val finalStatus = if (resultText.startsWith("HTTP 2")) "COMPLETED" else "FAILED"
                                    cloudJobRepository.recordJob(
                                        CloudJobEntity(
                                            id = jobId,
                                            runtimeEndpoint = validUrl,
                                            jobType = selectedJobType,
                                            status = finalStatus,
                                            logs = resultText,
                                        ),
                                    )
                                    statusNote = resultText
                                }
                            },
                            modifier = Modifier.testTag("dispatch_cloud_job_btn"),
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                            Text(" Probe / Dispatch", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            statusNote?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            Text("Execution & Health History (${jobs.size})", style = MaterialTheme.typography.titleSmall)
            if (jobs.isEmpty()) {
                AkariEmptyState(
                    icon = Icons.Default.CloudQueue,
                    title = "No Cloud Worker Jobs",
                    message = "AKARI runs entirely on-device by default. Configure an optional HTTPS worker endpoint above to monitor uptime and jobs.",
                )
            } else {
                jobs.forEach { job ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${job.jobType} · ${job.status}", style = MaterialTheme.typography.titleSmall)
                                Text(job.runtimeEndpoint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(job.logs, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { scope.launch { cloudJobRepository.deleteJob(job.id) } }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete job", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
