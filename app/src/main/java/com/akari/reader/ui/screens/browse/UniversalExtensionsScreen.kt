package com.akari.reader.ui.screens.browse

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.ecosystem.CapabilitySupportState
import com.akari.reader.ecosystem.EcosystemCompatibilityStage
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.EcosystemUiSummary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UniversalExtensionsScreen(
    viewModel: BrowseViewModel,
    onBack: () -> Unit,
    onOpenEcosystemBrowser: (ExtensionEcosystem) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var trustReviewTarget by remember { mutableStateOf<UniversalRepository?>(null) }
    var inspectedEcosystem by remember { mutableStateOf<EcosystemUiSummary?>(null) }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    // Keep inspectedEcosystem synced when verification completes
    val activeInspected = inspectedEcosystem?.let { current ->
        state.ecosystems.firstOrNull { it.descriptor.ecosystem == current.descriptor.ecosystem } ?: current
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Universal Ecosystems") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            if (activeTab == 1) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_universal_repo_fab"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add repository")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PrimaryTabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Ecosystems (${state.ecosystems.size})") },
                    modifier = Modifier.testTag("tab_all_ecosystems"),
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Repositories (${state.repositories.size})") },
                    modifier = Modifier.testTag("tab_repositories"),
                )
            }

            if (activeTab == 0) {
                EcosystemsDirectoryTab(
                    state = state,
                    onSearchChange = viewModel::setEcosystemSearchQuery,
                    onContentFilterChange = viewModel::setEcosystemContentTypeFilter,
                    onStageFilterChange = viewModel::setEcosystemStageFilter,
                    onVerifyAll = viewModel::verifyAllEcosystems,
                    onVerifyOne = viewModel::verifyEcosystem,
                    onInspect = { inspectedEcosystem = it },
                    onBrowse = onOpenEcosystemBrowser,
                )
            } else {
                RepositoriesManagementTab(
                    state = state,
                    onReviewTrust = { trustReviewTarget = it },
                    onToggleEnabled = viewModel::toggleRepositoryEnabled,
                    onSync = viewModel::syncRepository,
                    onRevoke = viewModel::revokeRepository,
                    onRemove = viewModel::removeRepository,
                )
            }
        }
    }

    activeInspected?.let { summary ->
        val eco = summary.descriptor.ecosystem
        EcosystemDetailAndConfigSheet(
            summary = summary,
            onDismiss = { inspectedEcosystem = null },
            onSaveConfig = { cfg -> viewModel.saveEcosystemConfig(eco, cfg) },
            onVerify = { viewModel.verifyEcosystem(eco) },
            onDisableRuntime = { viewModel.disableEcosystemRuntime(eco) },
            onToggleExtensionEnabled = { extId, enabled ->
                if (enabled) {
                    viewModel.enableEcosystemExtension(eco, extId)
                } else {
                    viewModel.disableEcosystemExtension(eco, extId)
                }
            },
            onUninstallExtension = { extId -> viewModel.uninstallEcosystemExtension(eco, extId) },
            onBrowse = {
                inspectedEcosystem = null
                onOpenEcosystemBrowser(eco)
            },
        )
    }

    if (showAddDialog) {
        AddRepositoryDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, indexUrl, catalogueUrl, fingerprint, eco ->
                viewModel.addRepository(
                    name = name,
                    indexUrl = indexUrl,
                    catalogueUrl = catalogueUrl,
                    fingerprint = fingerprint,
                    ecosystems = setOf(eco),
                )
                showAddDialog = false
            },
        )
    }

    trustReviewTarget?.let { repo ->
        AlertDialog(
            onDismissRequest = { trustReviewTarget = null },
            title = { Text("Trust repository?") },
            text = {
                Text(
                    "Confirm trusting '${repo.manifest.name}' (${repo.manifest.indexUrl}). Only trust HTTPS repositories whose maintainers and signing fingerprint you verify.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.trustRepository(repo.id)
                    trustReviewTarget = null
                }) { Text("Trust & Enable") }
            },
            dismissButton = {
                TextButton(onClick = { trustReviewTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EcosystemsDirectoryTab(
    state: BrowseUiState,
    onSearchChange: (String) -> Unit,
    onContentFilterChange: (ExtensionContentType?) -> Unit,
    onStageFilterChange: (EcosystemCompatibilityStage?) -> Unit,
    onVerifyAll: () -> Unit,
    onVerifyOne: (ExtensionEcosystem) -> Unit,
    onInspect: (EcosystemUiSummary) -> Unit,
    onBrowse: (ExtensionEcosystem) -> Unit,
) {
    val verifiedCount = state.ecosystems.count { it.isVerifiedFullyCompatible }
    val configReqCount = state.ecosystems.count { it.stage == EcosystemCompatibilityStage.CONFIGURATION_REQUIRED }
    val partialCount = state.ecosystems.count { it.stage == EcosystemCompatibilityStage.PARTIAL }
    val offlineCount = state.ecosystems.count { it.stage == EcosystemCompatibilityStage.NETWORK_UNAVAILABLE }
    val filtered = state.filteredEcosystems

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("ecosystems_lazy_list"),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$verifiedCount / ${state.ecosystems.size} Full Compatible",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("ecosystem_summary_counter"),
                            )
                            Text(
                                text = "Config Req: $configReqCount • Partial: $partialCount • Offline: $offlineCount • Zero arbitrary binary execution.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                    Button(
                        onClick = onVerifyAll,
                        enabled = !state.isVerifyingAll,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_all_ecosystems_button"),
                    ) {
                        if (state.isVerifyingAll) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Verifying 33 Contracts...")
                        } else {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Verify All 33 Ecosystem Contracts")
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.ecosystemSearchQuery,
                onValueChange = onSearchChange,
                label = { Text("Search 33 ecosystems (name, protocol, format)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ecosystem_search_input"),
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = state.selectedContentType == null,
                    onClick = { onContentFilterChange(null) },
                    label = { Text("All Media") },
                    modifier = Modifier.testTag("filter_content_all"),
                )
                ExtensionContentType.entries.forEach { type ->
                    FilterChip(
                        selected = state.selectedContentType == type,
                        onClick = {
                            onContentFilterChange(if (state.selectedContentType == type) null else type)
                        },
                        label = { Text(type.label) },
                        modifier = Modifier.testTag("filter_content_${type.name.lowercase()}"),
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    null to "All Stages",
                    EcosystemCompatibilityStage.NATIVE_FULL to "Native Full",
                    EcosystemCompatibilityStage.BRIDGED_FULL to "Bridged Full",
                    EcosystemCompatibilityStage.CONFIGURATION_REQUIRED to "Config Required",
                    EcosystemCompatibilityStage.PARTIAL to "Partial",
                    EcosystemCompatibilityStage.NETWORK_UNAVAILABLE to "Network Unavailable",
                    EcosystemCompatibilityStage.BLOCKED to "Blocked",
                ).forEach { (stage, label) ->
                    FilterChip(
                        selected = state.selectedStageFilter == stage,
                        onClick = { onStageFilterChange(stage) },
                        label = { Text(label) },
                    )
                }
            }
        }

        items(filtered, key = { it.descriptor.stableId }) { summary ->
            val desc = summary.descriptor
            val isVerifying = state.verifyingEcosystem == desc.ecosystem
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ecosystem_card_${desc.stableId}"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = desc.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (desc.isReferenceImplementation) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "REF",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Text(
                                text = "${desc.originalPlatform} • ${desc.packageFormat}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        AssistChip(
                            onClick = { onInspect(summary) },
                            label = { Text(summary.stage.label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (summary.stage) {
                                        EcosystemCompatibilityStage.NATIVE_FULL,
                                        EcosystemCompatibilityStage.BRIDGED_FULL,
                                        -> Icons.Rounded.VerifiedUser
                                        EcosystemCompatibilityStage.CONFIGURATION_REQUIRED -> Icons.Rounded.Settings
                                        EcosystemCompatibilityStage.NETWORK_UNAVAILABLE -> Icons.Rounded.Warning
                                        EcosystemCompatibilityStage.BLOCKED,
                                        EcosystemCompatibilityStage.UNSUPPORTED,
                                        -> Icons.Rounded.Block
                                        else -> Icons.Rounded.Extension
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }

                    Text(
                        text = desc.sourceProtocol,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        desc.supportedContentTypes.forEach { ct ->
                            AssistChip(onClick = {}, label = { Text(ct.label) })
                        }
                        AssistChip(
                            onClick = { onInspect(summary) },
                            label = { Text(if (summary.health.configured) "Configured" else "Setup Req.") },
                        )
                        AssistChip(
                            onClick = { onInspect(summary) },
                            label = { Text(if (summary.health.connected) "Connected" else "Offline") },
                        )
                        if (summary.installedExtensions.isNotEmpty()) {
                            AssistChip(
                                onClick = { onInspect(summary) },
                                label = { Text("${summary.health.enabledCount}/${summary.installedExtensions.size} Ext") },
                            )
                        }
                        if (summary.health.lastLatencyMs != null) {
                            AssistChip(onClick = {}, label = { Text("${summary.health.lastLatencyMs} ms") })
                        }
                    }

                    summary.health.lastError?.let { err ->
                        Text(
                            text = "Issue: $err",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            onClick = { onVerifyOne(desc.ecosystem) },
                            enabled = !isVerifying,
                            modifier = Modifier.testTag("verify_eco_${desc.stableId}"),
                        ) {
                            if (isVerifying) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (summary.isVerifiedFullyCompatible) "Re-verify" else "Verify")
                        }
                        FilledTonalButton(
                            onClick = { onBrowse(desc.ecosystem) },
                            modifier = Modifier.testTag("browse_eco_${desc.stableId}"),
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Browse")
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = { onInspect(summary) },
                            modifier = Modifier.testTag("inspect_eco_${desc.stableId}"),
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Configure and inspect ${desc.displayName}")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EcosystemDetailAndConfigSheet(
    summary: EcosystemUiSummary,
    onDismiss: () -> Unit,
    onSaveConfig: (EcosystemRuntimeConfig) -> Unit,
    onVerify: () -> Unit,
    onDisableRuntime: () -> Unit,
    onToggleExtensionEnabled: (String, Boolean) -> Unit,
    onUninstallExtension: (String) -> Unit,
    onBrowse: () -> Unit,
) {
    val desc = summary.descriptor
    var baseUrl by remember(desc.stableId, summary.config) { mutableStateOf(summary.config.baseUrl) }
    var repoUrl by remember(desc.stableId, summary.config) { mutableStateOf(summary.config.repositoryIndexUrl) }
    var apiToken by remember(desc.stableId, summary.config) { mutableStateOf(summary.config.apiToken) }
    var allowLan by remember(desc.stableId, summary.config) { mutableStateOf(summary.config.allowLocalLanHttp) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "${desc.displayName} (${desc.stableId})",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Stage: ${summary.stage.label} • Runtime: ${desc.runtimeType.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Platform: ${desc.originalPlatform} | Format: ${desc.packageFormat} | License: ${desc.licenseId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Boundary: ${desc.executionBoundaryNote}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (desc.requiredConfiguration.isNotEmpty()) {
                Text(
                    text = "Required Setup: ${desc.requiredConfiguration.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            HorizontalDivider()
            Text("Runtime & Endpoint Configuration", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text("Server / Endpoint URL (HTTPS or LAN)") },
                placeholder = { Text(desc.officialApiBaseUrl ?: "https://your-host:port") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = repoUrl,
                onValueChange = { repoUrl = it },
                label = { Text("Repository Index URL (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = apiToken,
                onValueChange = { apiToken = it },
                label = { Text("API Key / Bearer Token (optional, stored redacted)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Allow local LAN HTTP (192.168.x / .local)", style = MaterialTheme.typography.bodySmall)
                Switch(checked = allowLan, onCheckedChange = { allowLan = it })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSaveConfig(
                            summary.config.copy(
                                baseUrl = baseUrl.trim(),
                                repositoryIndexUrl = repoUrl.trim(),
                                apiToken = apiToken.trim(),
                                allowLocalLanHttp = allowLan,
                            ),
                        )
                    },
                ) { Text("Save Config") }
                OutlinedButton(onClick = onVerify) { Text("Verify") }
                FilledTonalButton(onClick = onBrowse) { Text("Open Browser") }
            }

            if (summary.health.initialized) {
                TextButton(onClick = onDisableRuntime) {
                    Text("Stop & Dispose Runtime")
                }
            }

            summary.health.verificationEvidence?.let { ev ->
                HorizontalDivider()
                Text("Verification Evidence", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${ev.verificationType.label} • Adapter v${ev.adapterVersion} (Protocol ${ev.protocolVersion})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = ev.evidenceSummary,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (ev.passedChecks.isNotEmpty()) {
                    Text(
                        text = "Passed: ${ev.passedChecks.joinToString(" | ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (ev.skippedChecks.isNotEmpty()) {
                    Text(
                        text = "Skipped: ${ev.skippedChecks.joinToString(" | ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (ev.failedChecks.isNotEmpty()) {
                    Text(
                        text = "Failed: ${ev.failedChecks.joinToString(" | ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            if (summary.installedExtensions.isNotEmpty()) {
                HorizontalDivider()
                Text("Installed Extensions (${summary.installedExtensions.size})", style = MaterialTheme.typography.titleSmall)
                summary.installedExtensions.forEach { ext ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ext.manifest.name} (v${ext.manifest.version})",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = if (ext.enabled) "Enabled" else "Disabled",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = ext.enabled,
                            onCheckedChange = { onToggleExtensionEnabled(ext.manifest.id, it) },
                        )
                        IconButton(onClick = { onUninstallExtension(ext.manifest.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Uninstall ${ext.manifest.name}")
                        }
                    }
                }
            }

            HorizontalDivider()
            Text("Capability Matrix", style = MaterialTheme.typography.titleSmall)
            summary.capabilityMatrix.entries.forEach { (cap, capState) ->
                val badge = when (capState) {
                    is CapabilitySupportState.Native -> "Native: ${capState.detail}"
                    is CapabilitySupportState.Bridged -> "Bridged: ${capState.mechanism}"
                    is CapabilitySupportState.Partial -> "Partial: ${capState.supported} (${capState.limitation})"
                    is CapabilitySupportState.ConfigurationRequired -> "Config Required: ${capState.requiredConfig}"
                    is CapabilitySupportState.Blocked -> "Blocked: ${capState.boundaryReason}"
                    is CapabilitySupportState.NotApplicable -> "Not Applicable: ${capState.reason}"
                    is CapabilitySupportState.Unsupported -> "Unsupported: ${capState.blocker}"
                }
                Text(
                    text = "• ${cap.label}: $badge",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepositoriesManagementTab(
    state: BrowseUiState,
    onReviewTrust: (UniversalRepository) -> Unit,
    onToggleEnabled: (String, Boolean) -> Unit,
    onSync: (String) -> Unit,
    onRevoke: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Security boundary (ADR-004): Repositories store metadata only. Newly added HTTPS repositories start unverified and require explicit confirmation before syncing or enabling extensions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        items(state.repositories, key = { it.id }) { repo ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(repo.manifest.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                repo.manifest.indexUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = repo.enabled,
                            enabled = repo.trust == RepositoryTrust.USER_TRUSTED || repo.trust == RepositoryTrust.SIGNATURE_VERIFIED,
                            onCheckedChange = { onToggleEnabled(repo.id, it) },
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text(repo.trust.label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (repo.trust) {
                                        RepositoryTrust.SIGNATURE_VERIFIED -> Icons.Rounded.VerifiedUser
                                        RepositoryTrust.USER_TRUSTED -> Icons.Rounded.CheckCircle
                                        RepositoryTrust.REVOKED -> Icons.Rounded.Block
                                        RepositoryTrust.UNVERIFIED -> Icons.Rounded.Warning
                                    },
                                    contentDescription = null,
                                )
                            },
                        )
                        repo.manifest.ecosystems.forEach { eco ->
                            AssistChip(onClick = {}, label = { Text(eco.label) })
                        }
                    }

                    if (repo.manifest.signingKeyFingerprint != null) {
                        Text(
                            text = "SHA-256 fingerprint: ${repo.manifest.signingKeyFingerprint}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (repo.trust == RepositoryTrust.UNVERIFIED) {
                            OutlinedButton(onClick = { onReviewTrust(repo) }) {
                                Text("Review & Trust")
                            }
                        } else if (repo.isTrustedAndEnabled()) {
                            OutlinedButton(
                                onClick = { onSync(repo.id) },
                                enabled = state.syncingRepoId != repo.id,
                            ) {
                                if (state.syncingRepoId == repo.id) {
                                    CircularProgressIndicator(modifier = Modifier.height(16.dp).width(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.Sync, contentDescription = null)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("Sync")
                            }
                            TextButton(onClick = { onRevoke(repo.id) }) {
                                Text("Revoke")
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { onRemove(repo.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove repository")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddRepositoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, ExtensionEcosystem) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var indexUrl by remember { mutableStateOf("") }
    var catalogueUrl by remember { mutableStateOf("") }
    var fingerprint by remember { mutableStateOf("") }
    var selectedEco by remember { mutableStateOf(ExtensionEcosystem.MIHON) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add HTTPS repository") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Repository name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = indexUrl,
                    onValueChange = { indexUrl = it },
                    label = { Text("HTTPS Index URL") },
                    placeholder = { Text("https://example.org/index.json") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = catalogueUrl,
                    onValueChange = { catalogueUrl = it },
                    label = { Text("Catalogue JSON URL (optional)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = fingerprint,
                    onValueChange = { fingerprint = it },
                    label = { Text("SHA-256 fingerprint (optional)") },
                    singleLine = true,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExtensionEcosystem.registeredAll.forEach { eco ->
                        FilterChip(
                            selected = selectedEco == eco,
                            onClick = { selectedEco = eco },
                            label = { Text(eco.label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, indexUrl, catalogueUrl, fingerprint, selectedEco) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
