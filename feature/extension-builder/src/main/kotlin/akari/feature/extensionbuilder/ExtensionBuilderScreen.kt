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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.database.ExtensionRepository
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.JetBrainsMonoFontFamily
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionBuilderScreen(
    aiEngine: AIExecutionEngine,
    extensionRepository: ExtensionRepository,
    initialUrl: String = "https://example.org/manga",
    initialSelectors: String = "",
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val installed by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }
    var targetUrl by remember { mutableStateOf(initialUrl) }
    var extName by remember { mutableStateOf("Custom Source") }
    var ecosystem by remember { mutableStateOf("AKARI_JS") }
    var descriptionPrompt by remember {
        mutableStateOf(
            if (initialSelectors.isNotBlank()) "Generate parser using: $initialSelectors"
            else "Extract manga chapters and title cards cleanly.",
        )
    }
    var scriptBody by remember {
        mutableStateOf(
            """
            // AKARI Sandboxed Source Manifest
            const akariSource = {
              id: "custom_source",
              listSelector: "article, .manga-item",
              titleSelector: "h1, .title",
              chapterSelector: "a[href*='chapter']"
            };
            """.trimIndent(),
        )
    }
    var validationReport by remember { mutableStateOf<ExtensionValidationReport?>(null) }
    var sandboxResult by remember { mutableStateOf<SandboxTestResult?>(null) }
    var userApproved by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    fun buildCandidateManifest(): ExtensionManifest {
        val safeId = extName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "custom_source" }
        return ExtensionManifest(
            id = safeId,
            name = extName.trim().ifBlank { "Custom Source" },
            version = "1.0.0",
            ecosystem = ecosystem,
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            baseUrl = targetUrl.trim(),
            permissions = listOf("NETWORK_PUBLIC_HTTPS", "DOM_EXTRACT"),
            scriptBody = scriptBody,
            isEnabled = userApproved,
            isApprovedByUser = userApproved,
            healthStatus = if (sandboxResult?.passed == true) "SANDBOX_PASSED" else "DRAFT",
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Extensions & AI Builder") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("ext_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("AI Builder") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Installed (${installed.size})") })
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AkariStatusPill(
                        label = "Sandboxed · Requires Static Check + Explicit Approval",
                        icon = Icons.Default.Security,
                    )

                    OutlinedTextField(
                        value = extName,
                        onValueChange = { extName = it },
                        label = { Text("Extension Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = { targetUrl = it },
                        label = { Text("Target HTTPS Website URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExtensionSecurityValidator.ALLOWED_ECOSYSTEMS.forEach { eco ->
                            FilterChip(
                                selected = ecosystem == eco,
                                onClick = { ecosystem = eco },
                                label = { Text(eco) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = descriptionPrompt,
                        onValueChange = { descriptionPrompt = it },
                        label = { Text("Describe extraction behavior") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val prompt = "Generate a safe, declarative $ecosystem parser snippet for $targetUrl. Goal: $descriptionPrompt. Use only listSelector, titleSelector, chapterSelector. No eval or filesystem calls."
                                    aiEngine.execute(AIRequest(AITaskType.EXTENSION_BUILD, prompt)).collect { ev ->
                                        when (ev) {
                                            is AIStreamEvent.Chunk -> scriptBody = ev.accumulatedText
                                            is AIStreamEvent.Completed -> {
                                                scriptBody = ev.finalText
                                                statusBanner = "Scaffold generated via ${ev.providerLabel}."
                                            }
                                            is AIStreamEvent.Failed -> statusBanner = ev.errorMessage
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.testTag("generate_ext_btn"),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Text(" Generate")
                        }

                        FilledTonalButton(
                            onClick = {
                                val manifest = buildCandidateManifest()
                                validationReport = ExtensionSecurityValidator.validate(manifest)
                                val sampleHtml = "<html><body><article><h1 class='title'>Sample Manga</h1><a href='https://example.org/chapter-1'>Chapter 1</a></article></body></html>"
                                sandboxResult = ExtensionSecurityValidator.runSandboxDryTest(manifest, sampleHtml)
                            },
                            modifier = Modifier.testTag("validate_sandbox_btn"),
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Text(" Validate & Test")
                        }
                    }

                    OutlinedTextField(
                        value = scriptBody,
                        onValueChange = {
                            scriptBody = it
                            userApproved = false
                        },
                        label = { Text("Generated Code & Selectors (Inspect Before Accepting)") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 6,
                    )

                    validationReport?.let { rep ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (rep.isValid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (rep.isValid) "Static Security Check Passed" else "Security Validation Blocked",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                rep.errors.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                rep.warnings.forEach { Text("• Warning: $it", style = MaterialTheme.typography.bodySmall) }
                                Text(
                                    "Permissions: ${rep.grantedPermissions.joinToString()}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }

                    sandboxResult?.let { sb ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Sandbox Result: ${if (sb.passed) "PASSED (${sb.executionMs}ms)" else "FAILED"}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                sb.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                sb.extractedPreview.forEach { Text(it, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = userApproved, onCheckedChange = { userApproved = it })
                        Text(
                            "I reviewed the manifest, permissions, and sandbox output and approve installation.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Button(
                        onClick = {
                            val manifest = buildCandidateManifest()
                            val rep = ExtensionSecurityValidator.validate(manifest)
                            validationReport = rep
                            if (!rep.isValid) {
                                statusBanner = "Fix security validation errors before installing."
                                return@Button
                            }
                            if (!userApproved) {
                                statusBanner = "Explicit approval checkbox is required."
                                return@Button
                            }
                            scope.launch {
                                extensionRepository.installApproved(manifest)
                                statusBanner = "Extension '${manifest.name}' installed safely."
                                selectedTab = 1
                            }
                        },
                        enabled = userApproved,
                        modifier = Modifier.fillMaxWidth().testTag("install_ext_btn"),
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null)
                        Text(" Approve & Install Extension")
                    }

                    statusBanner?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (installed.isEmpty()) {
                        AkariEmptyState(
                            icon = Icons.Default.CheckCircle,
                            title = "No Sandboxed Extensions Installed",
                            message = "Build and validate a source in the AI Builder tab or inspect sites in Universal Browser.",
                        )
                    } else {
                        installed.forEach { ext ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${ext.name} v${ext.version}", style = MaterialTheme.typography.titleMedium)
                                        Text("${ext.ecosystem} · ${ext.healthStatus}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(ext.baseUrl, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = ext.isEnabled,
                                            onCheckedChange = { enabled ->
                                                scope.launch { extensionRepository.setEnabled(ext.id, enabled) }
                                            },
                                        )
                                        IconButton(onClick = { scope.launch { extensionRepository.remove(ext.id) } }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Uninstall")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
