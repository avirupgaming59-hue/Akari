package com.akari.reader.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.core.ecosystem.EcosystemRegistry
import com.akari.reader.core.ecosystem.ExtensionLifecycleState
import com.akari.reader.core.ecosystem.InstallProgressUpdate
import com.akari.reader.core.ecosystem.RuntimeKind
import com.akari.reader.data.local.DependencyCacheEntity
import com.akari.reader.data.local.UniversalExtensionEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.AkariSquareCard
import com.akari.reader.ui.components.AkariTopBar
import com.akari.reader.ui.components.akariButtonColors
import com.akari.reader.ui.components.akariCardBorder
import com.akari.reader.ui.components.akariFlatElevation
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionDetailScreen(
    extensionId: String,
    extensionFlow: Flow<UniversalExtensionEntity?>,
    dependenciesFlow: Flow<List<DependencyCacheEntity>>,
    installProgress: InstallProgressUpdate?,
    onBack: () -> Unit,
    onCheckCompatibility: (String) -> Unit,
    onInstallAndVerify: (String) -> Unit,
    onTestExecute: (String) -> Unit,
    onOpenInBrowse: (UniversalExtensionEntity) -> Unit,
    onUninstall: (String) -> Unit,
) {
    val strings = LocalAkariStrings.current
    val tokens = LocalAkariDesignTokens.current
    val extension by extensionFlow.collectAsStateWithLifecycle(initialValue = null)
    val dependencies by dependenciesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(extensionId) {
        onCheckCompatibility(extensionId)
    }

    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text(extension?.name ?: strings.extensionDetails) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("extension_detail_back"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        val ext = extension
        if (ext == null) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
            ) {
                Text("Extension record unavailable.", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        val lifecycle = runCatching { ExtensionLifecycleState.valueOf(ext.lifecycleState) }
            .getOrDefault(ExtensionLifecycleState.DISCOVERED)
        val runtime = runCatching { RuntimeKind.valueOf(ext.runtimeKind) }
            .getOrDefault(RuntimeKind.HTTP_API_BRIDGE)
        val ecosystem = EcosystemRegistry.findById(ext.ecosystemId)
        val isBusy = lifecycle == ExtensionLifecycleState.DOWNLOADING ||
            lifecycle == ExtensionLifecycleState.VERIFYING_INTEGRITY
        val isUnsupported = lifecycle == ExtensionLifecycleState.UNSUPPORTED
        val hasError = lifecycle == ExtensionLifecycleState.ERROR || ext.lastError.isNotBlank()

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = 48.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                AkariSquareCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = ext.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("extension_detail_title"),
                        )
                        Text(
                            text = "Source: ${ecosystem?.name ?: ext.ecosystemId} • ${ext.repoUrl}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AssistChip(
                                onClick = { onCheckCompatibility(ext.id) },
                                label = { Text("v${ext.availableVersion}") },
                            )
                            AssistChip(
                                onClick = { },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when {
                                            ext.verifiedExecutable -> Icons.Filled.CheckCircle
                                            isUnsupported || hasError -> Icons.Filled.ErrorOutline
                                            else -> Icons.Filled.VerifiedUser
                                        },
                                        contentDescription = lifecycle.label,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                label = { Text(lifecycle.label) },
                            )
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = installProgress != null && isBusy) {
                    AkariSquareCard(
                        containerColor = tokens.colors.highlightColor,
                        borderColor = tokens.colors.primaryAccent,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text(
                                text = installProgress?.message ?: "Working…",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            LinearProgressIndicator(
                                progress = { ((installProgress?.progressPercent ?: 0) / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Runtime & Compatibility",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Runtime: ${runtime.label}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Format: ${ext.formatType} • Min Android API: ${ext.minSdk} (Device: ${Build.VERSION.SDK_INT})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (ext.requiredAbisCsv.isNotBlank()) {
                            Text(
                                text = "Required ABI: ${ext.requiredAbisCsv} • Device ABIs: ${Build.SUPPORTED_ABIS.joinToString()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (ext.compatibilityNote.isNotBlank()) {
                            Text(
                                text = ext.compatibilityNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUnsupported) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            if (ext.lastError.isNotBlank()) {
                item {
                    Card(
                        shape = AkariDesignContract.SquareContainerShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        border = akariCardBorder(MaterialTheme.colorScheme.error),
                        elevation = akariFlatElevation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extension_detail_error"),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = ext.lastError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = { onInstallAndVerify(ext.id) },
                        enabled = !isBusy && !isUnsupported,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("extension_install_button"),
                    ) {
                        Icon(
                            imageVector = if (ext.installedAt > 0L) Icons.Filled.Refresh else Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            when {
                                ext.verifiedExecutable -> strings.verifyExecution
                                ext.installedAt > 0L -> strings.updateExtension
                                else -> strings.installExtension
                            },
                        )
                    }

                    if (ext.verifiedExecutable) {
                        Button(
                            onClick = { onOpenInBrowse(ext) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("extension_open_browse_button"),
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.openInBrowse)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (ext.verifiedExecutable) {
                        OutlinedButton(
                            onClick = { onTestExecute(ext.id) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Test Execution")
                        }
                    }
                    if (ext.installedAt > 0L) {
                        OutlinedButton(
                            onClick = { onUninstall(ext.id) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.uninstallExtension)
                        }
                    }
                }
            }

            if (dependencies.isNotEmpty()) {
                item {
                    Text(
                        text = "Verified Dependencies (${dependencies.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                items(dependencies, key = { it.id }) { dep ->
                    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Text(
                                text = "${dep.packageName} v${dep.version}",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = "Mirror: ${dep.mirrorOrigin} • License: ${dep.license}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "SHA-256: ${dep.sha256.take(24)}… (${if (dep.verified) "Verified" else "Unverified"})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}
