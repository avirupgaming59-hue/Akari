package akari.feature.extensionbuilder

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
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.SquareShape
import akari.core.media.RuntimeCapabilityLevel
import akari.core.media.RuntimeInitState
import akari.core.media.RuntimeInstallState
import akari.core.media.RuntimeLifecycleStatus
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RuntimeManagerScreen(
    runtimeManager: ExtensionRuntimeManager,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snapshots by runtimeManager.observeRuntimeSnapshots().collectAsStateWithLifecycle(emptyList())
    var diagBanner by remember { mutableStateOf<String?>(null) }
    var detailSnapshot by remember { mutableStateOf<RuntimeStatusSnapshot?>(null) }

    LaunchedEffect(Unit) {
        runtimeManager.seedRequiredRuntimes()
    }

    val effectiveSnapshots = remember(snapshots) {
        snapshots.ifEmpty {
            ExtensionRuntimeRegistry.runtimes.map { runtimeManager.toSnapshot(it, null) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Runtime Manager", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("runtime_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                var healthy = 0
                                var checked = 0
                                var skipped = 0
                                effectiveSnapshots.forEach { snap ->
                                    if (snap.installState == RuntimeInstallState.INSTALLED && snap.isEnabled) {
                                        checked++
                                        if (runtimeManager.verifyRuntimeHealth(snap.descriptor.id).isSuccess) {
                                            healthy++
                                        }
                                    } else {
                                        skipped++
                                    }
                                }
                                diagBanner = "Diagnostics: $healthy/$checked installed & enabled healthy ($skipped skipped)."
                            }
                        },
                        modifier = Modifier.size(40.dp).testTag("runtime_diag_all_btn"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Run Installed Runtime Diagnostics", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AkariCompactUi.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            diagBanner?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(effectiveSnapshots, key = { it.descriptor.id }) { snap ->
                    val desc = snap.descriptor
                    val isInstalled = snap.installState == RuntimeInstallState.INSTALLED
                    val isInitialized = snap.initState == RuntimeInitState.INITIALIZED
                    val statusIcon = when (snap.effectiveStatus) {
                        RuntimeLifecycleStatus.HEALTHY,
                        RuntimeLifecycleStatus.INITIALIZED -> Icons.Default.CheckCircle
                        RuntimeLifecycleStatus.ERROR,
                        RuntimeLifecycleStatus.UNSUPPORTED -> Icons.Default.ErrorOutline
                        RuntimeLifecycleStatus.DISABLED -> Icons.Default.PauseCircle
                        else -> Icons.Default.Warning
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.fillMaxWidth().testTag("runtime_card_${desc.id}"),
                    ) {
                        Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${desc.name} v${snap.installedVersion}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${if (desc.isRequired) "Core" else "Optional"} · ${desc.memoryLimitMb}MB cap · ${desc.timeoutMs}ms timeout",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AkariStatusPill(
                                    label = snap.effectiveStatus.name,
                                    icon = statusIcon,
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                AkariStatusPill(
                                    label = "Install: ${snap.installState.name}",
                                    icon = Icons.Default.Memory,
                                )
                                AkariStatusPill(
                                    label = "Init: ${snap.initState.name}",
                                    icon = Icons.Default.PlayArrow,
                                )
                                AkariStatusPill(
                                    label = desc.capabilityLevel.shortLabel(),
                                    icon = Icons.Default.Info,
                                )
                            }

                            Text(desc.description, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Ecosystems (${desc.supportedEcosystemIds.size}): ${desc.supportedEcosystemIds.joinToString()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )

                            if (snap.lastVerifiedAt > 0L) {
                                val verifiedStr = remember(snap.lastVerifiedAt) {
                                    SimpleDateFormat("MMM d, HH:mm:ss", Locale.getDefault()).format(Date(snap.lastVerifiedAt))
                                }
                                Text(
                                    "Last verified: $verifiedStr · Health: ${snap.healthState.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (!snap.lastError.isNullOrBlank()) {
                                Text(
                                    "Error: ${snap.lastError}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            } else if (snap.diagnosticsLog.isNotBlank()) {
                                Text("Diagnostics: ${snap.diagnosticsLog}", style = MaterialTheme.typography.labelSmall)
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AkariCompactButton(
                                    enabled = snap.isEnabled,
                                    onClick = {
                                        scope.launch {
                                            val res = runtimeManager.installOrInitializeRuntime(desc.id)
                                            diagBanner = res.getOrElse { "Failed (${desc.name}): ${it.localizedMessage}" }
                                        }
                                    },
                                    modifier = Modifier.testTag("runtime_install_${desc.id}"),
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(
                                        when {
                                            !isInstalled -> " Install"
                                            !isInitialized -> " Initialize"
                                            else -> " Re-init"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                AkariCompactTonalButton(
                                    enabled = isInstalled && snap.isEnabled,
                                    onClick = {
                                        scope.launch {
                                            val res = runtimeManager.verifyRuntimeHealth(desc.id)
                                            diagBanner = res.getOrElse { "Verify notice (${desc.name}): ${it.localizedMessage}" }
                                        }
                                    },
                                    modifier = Modifier.testTag("runtime_verify_${desc.id}"),
                                ) {
                                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(" Verify", style = MaterialTheme.typography.labelMedium)
                                }
                                if (isInstalled) {
                                    AkariCompactOutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                val next = !snap.isEnabled
                                                runtimeManager.setRuntimeEnabled(desc.id, next)
                                                diagBanner = "${desc.name} ${if (next) "enabled" else "disabled"}."
                                            }
                                        },
                                        modifier = Modifier.testTag("runtime_toggle_${desc.id}"),
                                    ) {
                                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                        Text(if (snap.isEnabled) " Disable" else " Enable", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                if (!desc.isRequired && isInstalled) {
                                    AkariCompactOutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                runtimeManager.uninstallOptionalRuntime(desc.id)
                                                diagBanner = "Uninstalled optional runtime ${desc.name}."
                                            }
                                        },
                                        modifier = Modifier.testTag("runtime_uninstall_${desc.id}"),
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                        Text(" Uninstall", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                AkariCompactOutlinedButton(
                                    onClick = { detailSnapshot = snap },
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(" Details", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(48.dp)) }
            }
        }
    }

    detailSnapshot?.let { snap ->
        val desc = snap.descriptor
        AlertDialog(
            onDismissRequest = { detailSnapshot = null },
            shape = SquareShape,
            title = { Text("${desc.name} Diagnostics", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("ID: ${desc.id} · v${snap.installedVersion}", style = MaterialTheme.typography.titleSmall)
                    Text("Effective Status: ${snap.effectiveStatus.name}", style = MaterialTheme.typography.bodySmall)
                    Text("Install State: ${snap.installState.name} · Init: ${snap.initState.name} · Health: ${snap.healthState.name}", style = MaterialTheme.typography.bodySmall)
                    Text("Capability: ${desc.capabilityLevel.name}", style = MaterialTheme.typography.bodySmall)
                    if (desc.capabilityNote.isNotBlank()) {
                        Text("Capability Note: ${desc.capabilityNote}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Limits: ${desc.memoryLimitMb} MB RAM · ${desc.timeoutMs} ms timeout", style = MaterialTheme.typography.bodySmall)
                    Text("Diagnostics Log: ${snap.diagnosticsLog}", style = MaterialTheme.typography.bodySmall)
                    if (!snap.lastError.isNullOrBlank()) {
                        Text("Last Error: ${snap.lastError}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                AkariCompactTextButton(onClick = { detailSnapshot = null }) {
                    Text("Close", style = MaterialTheme.typography.labelMedium)
                }
            },
        )
    }
}

private fun RuntimeCapabilityLevel.shortLabel(): String = when (this) {
    RuntimeCapabilityLevel.FULL_EXECUTION -> "Full Execution"
    RuntimeCapabilityLevel.LIMITED_BRIDGE -> "Bridge / Limited"
    RuntimeCapabilityLevel.VALIDATION_ONLY -> "Validation Only"
    RuntimeCapabilityLevel.CATALOG_ONLY -> "Catalog / Metadata"
    RuntimeCapabilityLevel.UNSUPPORTED -> "Unsupported"
}
