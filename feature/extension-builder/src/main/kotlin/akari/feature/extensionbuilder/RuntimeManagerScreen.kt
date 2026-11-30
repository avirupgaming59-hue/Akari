package akari.feature.extensionbuilder

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import akari.core.designsystem.AkariStatusPill
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuntimeManagerScreen(
    runtimeManager: ExtensionRuntimeManager,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val runtimeStates by runtimeManager.runtimeStateRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    var diagBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runtimeManager.seedRequiredRuntimes()
    }

    val stateById = remember(runtimeStates) { runtimeStates.associateBy { it.runtimeId } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Runtime Manager") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("runtime_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                var healthy = 0
                                ExtensionRuntimeRegistry.runtimes.forEach { r ->
                                    if (runtimeManager.verifyRuntimeHealth(r.id).isSuccess) healthy++
                                }
                                diagBanner = "Diagnostics complete: $healthy/${ExtensionRuntimeRegistry.runtimes.size} runtimes healthy."
                            }
                        },
                        modifier = Modifier.testTag("runtime_diag_all_btn"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Run All Runtime Diagnostics")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            diagBanner?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(ExtensionRuntimeRegistry.runtimes, key = { it.id }) { desc ->
                    val st = stateById[desc.id]
                    val isInstalled = st?.isInstalled ?: desc.isRequired
                    val isHealthy = st?.healthStatus == "HEALTHY" || st?.healthStatus == "READY"

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.fillMaxWidth().testTag("runtime_card_${desc.id}"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${desc.name} v${desc.version}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${if (desc.isRequired) "Required Core" else "Optional"} · ${desc.memoryLimitMb}MB RAM cap · ${desc.timeoutMs}ms timeout",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AkariStatusPill(
                                    label = st?.healthStatus ?: if (isInstalled) "READY" else "NOT_INSTALLED",
                                    icon = if (isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                                )
                            }

                            Text(desc.description, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Supported Ecosystems (${desc.supportedEcosystemIds.size}): ${desc.supportedEcosystemIds.joinToString()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (!st?.diagnosticsLog.isNullOrBlank()) {
                                Text("Log: ${st?.diagnosticsLog}", style = MaterialTheme.typography.labelSmall)
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val res = runtimeManager.installOrInitializeRuntime(desc.id)
                                            diagBanner = res.getOrElse { "Failed: ${it.localizedMessage}" }
                                        }
                                    },
                                    modifier = Modifier.testTag("runtime_install_${desc.id}"),
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null)
                                    Text(if (isInstalled) " Initialize / Update" else " Install")
                                }
                                FilledTonalButton(
                                    onClick = {
                                        scope.launch {
                                            val res = runtimeManager.verifyRuntimeHealth(desc.id)
                                            diagBanner = res.getOrElse { "Health failure: ${it.localizedMessage}" }
                                        }
                                    },
                                ) {
                                    Icon(Icons.Default.Build, contentDescription = null)
                                    Text(" Repair / Verify")
                                }
                                if (!desc.isRequired && isInstalled) {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                runtimeManager.uninstallOptionalRuntime(desc.id)
                                                diagBanner = "Uninstalled optional runtime ${desc.name}."
                                            }
                                        },
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null)
                                        Text(" Uninstall")
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}
