package com.akari.reader.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.ChatTurn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiWorkspaceScreen(
    aiViewModel: AiWorkspaceViewModel,
    onSubmitAuthoredExtension: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAkariStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.translateTab, strings.assistantTab, strings.authorTab, strings.providersTab)

    val providers by aiViewModel.providers.collectAsStateWithLifecycle()
    val activeProvider = providers.find { it.isActive } ?: providers.firstOrNull()
    val glossary by aiViewModel.glossary.collectAsStateWithLifecycle()
    val translationMemory by aiViewModel.translationMemory.collectAsStateWithLifecycle()
    val targetLang by aiViewModel.targetLanguage.collectAsStateWithLifecycle()
    val style by aiViewModel.translationStyle.collectAsStateWithLifecycle()
    val translationInput by aiViewModel.translationInput.collectAsStateWithLifecycle()
    val translationState by aiViewModel.translationState.collectAsStateWithLifecycle()
    val chatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val chatState by aiViewModel.chatState.collectAsStateWithLifecycle()
    val authoredState by aiViewModel.authoredManifestState.collectAsStateWithLifecycle()
    val testMsg by aiViewModel.connectionTestMessage.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(strings.aiWorkspace)
                        Text(
                            text = activeProvider?.displayName ?: "Built-in Gemini",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ai_workspace_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) },
                        modifier = Modifier.testTag("ai_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> TranslateWorkspaceTab(
                    input = translationInput,
                    onInputChange = aiViewModel::setTranslationInput,
                    targetLang = targetLang,
                    style = style,
                    onUpdateSettings = aiViewModel::updateTranslationSettings,
                    onTranslate = { aiViewModel.runTextTranslation() },
                    translationState = translationState,
                    glossary = glossary,
                    translationMemoryCount = translationMemory.size,
                    onClearTranslationMemory = aiViewModel::clearTranslationMemory,
                    onAddGlossary = aiViewModel::saveGlossaryEntry,
                    onDeleteGlossary = aiViewModel::deleteGlossaryEntry
                )
                1 -> AssistantWorkspaceTab(
                    messages = chatMessages,
                    chatState = chatState,
                    onSend = aiViewModel::sendAssistantMessage
                )
                2 -> ExtensionAuthorTab(
                    authoredState = authoredState,
                    onGenerate = aiViewModel::generateExtensionManifest,
                    onReviewAndInstall = onSubmitAuthoredExtension
                )
                3 -> ProvidersWorkspaceTab(
                    providers = providers,
                    testMessage = testMsg,
                    hasSavedKey = aiViewModel::hasSavedKey,
                    isEncryptionReady = aiViewModel.isPersistentEncryptionReady(),
                    onActivate = aiViewModel::activateProvider,
                    onTest = aiViewModel::testProvider,
                    onAddCustom = aiViewModel::addCustomProvider,
                    onDeleteCustom = aiViewModel::deleteCustomProvider
                )
            }
        }
    }
}

@Composable
private fun TranslateWorkspaceTab(
    input: String,
    onInputChange: (String) -> Unit,
    targetLang: String,
    style: TranslationStyle,
    onUpdateSettings: (String, TranslationStyle) -> Unit,
    onTranslate: () -> Unit,
    translationState: AiUiState,
    glossary: List<GlossaryEntryEntity>,
    translationMemoryCount: Int,
    onClearTranslationMemory: () -> Unit,
    onAddGlossary: (String, String, String, String) -> Unit,
    onDeleteGlossary: (Long) -> Unit
) {
    var gSource by remember { mutableStateOf("") }
    var gTarget by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Target Language", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("bn" to "বাংলা", "en" to "English", "ja" to "日本語").forEach { (code, label) ->
                    FilterChip(
                        selected = targetLang == code,
                        onClick = { onUpdateSettings(code, style) },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            Text("Translation Style", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TranslationStyle.entries.forEach { st ->
                    FilterChip(
                        selected = style == st,
                        onClick = { onUpdateSettings(targetLang, st) },
                        label = { Text(st.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                label = { Text("Paste Japanese, English, or Bengali text to translate") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_translate_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onTranslate,
                enabled = input.isNotBlank() && translationState !is AiUiState.Loading,
                modifier = Modifier.testTag("ai_translate_button")
            ) {
                Icon(Icons.Filled.Translate, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Translate with Active Provider")
            }
        }

        item {
            when (translationState) {
                is AiUiState.Loading -> CircularProgressIndicator()
                is AiUiState.Streaming -> ResultCard(title = "Streaming Translation", body = translationState.text)
                is AiUiState.Success -> ResultCard(title = "Translation Result", body = translationState.text)
                is AiUiState.Error -> ErrorCard(translationState.message)
                AiUiState.Idle -> Unit
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Translation Memory ($translationMemoryCount cached)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Reuses identical translations locally before calling cloud models.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (translationMemoryCount > 0) {
                        OutlinedButton(onClick = onClearTranslationMemory) {
                            Text("Clear")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("Translation Glossary (${glossary.size})", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = gSource,
                            onValueChange = { gSource = it },
                            label = { Text("Source Term") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gTarget,
                            onValueChange = { gTarget = it },
                            label = { Text("Target Term") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            onAddGlossary(gSource, gTarget, targetLang, "")
                            gSource = ""
                            gTarget = ""
                        },
                        enabled = gSource.isNotBlank() && gTarget.isNotBlank()
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Add Glossary Term")
                    }
                }
            }
        }

        items(glossary, key = { it.id }) { entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${entry.sourceTerm} → ${entry.targetTerm}", style = MaterialTheme.typography.titleMedium)
                        Text("Target: ${entry.targetLanguage}", style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { onDeleteGlossary(entry.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete glossary entry")
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantWorkspaceTab(
    messages: List<ChatTurn>,
    chatState: AiUiState,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("AKARI Skills Assistant", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Ask about manga honorifics, Bengali/Japanese literary idioms, character names, or reading recommendations.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { turn ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (turn.isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = turn.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (turn.isUser) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            item {
                when (chatState) {
                    is AiUiState.Loading -> CircularProgressIndicator()
                    is AiUiState.Streaming -> ResultCard("AKARI", chatState.text)
                    is AiUiState.Error -> ErrorCard(chatState.message)
                    else -> Unit
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Ask AKARI Skills…") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            Button(
                onClick = {
                    onSend(draft)
                    draft = ""
                },
                enabled = draft.isNotBlank() && chatState !is AiUiState.Loading,
                modifier = Modifier.testTag("ai_chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
private fun ExtensionAuthorTab(
    authoredState: AiUiState,
    onGenerate: (String) -> Unit,
    onReviewAndInstall: (String) -> Unit
) {
    var goal by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("Guided Extension Authoring", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Generates a safe declarative HTTPS manifest JSON via structured schema output. All generated manifests require validation and explicit user permission confirmation—never auto-executed.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = goal,
                onValueChange = { goal = it },
                label = { Text("Describe the public catalog source (e.g., Public domain Bengali poetry API)") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_author_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onGenerate(goal) },
                enabled = goal.isNotBlank() && authoredState !is AiUiState.Loading,
                modifier = Modifier.testTag("ai_author_generate_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Generate Safe Manifest Draft")
            }
        }

        item {
            when (authoredState) {
                is AiUiState.Loading -> CircularProgressIndicator()
                is AiUiState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text("Generated Manifest Preview", style = MaterialTheme.typography.titleMedium)
                            Text(authoredState.text, style = MaterialTheme.typography.bodyMedium)
                            Button(
                                onClick = { onReviewAndInstall(authoredState.text) },
                                modifier = Modifier.testTag("review_authored_extension_button")
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Validate & Review Permissions")
                            }
                        }
                    }
                }
                is AiUiState.Error -> ErrorCard(authoredState.message)
                else -> Unit
            }
        }
    }
}

@Composable
private fun ProvidersWorkspaceTab(
    providers: List<AiProviderEntity>,
    testMessage: String?,
    hasSavedKey: (String) -> Boolean,
    isEncryptionReady: Boolean,
    onActivate: (String) -> Unit,
    onTest: (AiProviderEntity) -> Unit,
    onAddCustom: (String, AiProviderType, String, String, String) -> Unit,
    onDeleteCustom: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Providers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isEncryptionReady) "Android Keystore AES-256 encryption active" else "Session-only memory key storage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_custom_ai_provider_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add Custom API")
                }
            }
        }

        if (testMessage != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = testMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        items(providers, key = { it.id }) { provider ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (provider.isActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = provider.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${provider.providerType.name} • ${provider.modelName}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (provider.isBuiltIn) {
                                    "Ready out of the box via Firebase App Check (no key needed)"
                                } else {
                                    "${provider.baseUrl} • Key stored: ${if (hasSavedKey(provider.id)) "Yes (Encrypted)" else "Missing"}"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (provider.isActive) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Active provider")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!provider.isActive) {
                            Button(onClick = { onActivate(provider.id) }) {
                                Text("Set Active")
                            }
                        }
                        OutlinedButton(onClick = { onTest(provider) }) {
                            Text("Test")
                        }
                        if (!provider.isBuiltIn) {
                            IconButton(onClick = { onDeleteCustom(provider.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete provider")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCustomProviderDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, type, model, url, key ->
                onAddCustom(name, type, model, url, key)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddCustomProviderDialog(
    onDismiss: () -> Unit,
    onSave: (String, AiProviderType, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(AiProviderType.CUSTOM_GEMINI) }
    var model by remember { mutableStateOf("gemini-3.8-flash") }
    var baseUrl by remember { mutableStateOf("https://generativelanguage.googleapis.com/v1beta") }
    var apiKey by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Key, contentDescription = null) },
        title = { Text("Add Custom AI API Provider") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == AiProviderType.CUSTOM_GEMINI,
                        onClick = {
                            type = AiProviderType.CUSTOM_GEMINI
                            baseUrl = "https://generativelanguage.googleapis.com/v1beta"
                            model = "gemini-3.8-flash"
                        },
                        label = { Text("Custom Gemini") }
                    )
                    FilterChip(
                        selected = type == AiProviderType.CUSTOM_OPENAI,
                        onClick = {
                            type = AiProviderType.CUSTOM_OPENAI
                            baseUrl = "https://api.openai.com/v1"
                            model = "gpt-4o-mini"
                        },
                        label = { Text("OpenAI-Compat") }
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model ID") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("HTTPS Base URL") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key (stored in Android Keystore)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, type, model, baseUrl, apiKey) },
                enabled = name.isNotBlank() && model.isNotBlank() && baseUrl.startsWith("https://")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ResultCard(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(14.dp)
        )
    }
}
