package com.akari.reader.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.core.model.AiChatAttachment
import com.akari.reader.core.model.AiConversationTurn
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel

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
    val pendingAttachment by aiViewModel.pendingAttachment.collectAsStateWithLifecycle()
    val authoredState by aiViewModel.authoredManifestState.collectAsStateWithLifecycle()
    val testMsg by aiViewModel.connectionTestMessage.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(strings.aiWorkspace)
                        Text(
                            text = activeProvider?.let { "${it.displayName} • ${it.modelName}" } ?: "Built-in Gemini",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                        text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                    onStop = { aiViewModel.stopTranslation(forReaderOverlay = false) },
                    onRetry = { aiViewModel.retryTranslation(forReaderOverlay = false) },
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
                    pendingAttachment = pendingAttachment,
                    onAttachFile = aiViewModel::attachUserSelectedFile,
                    onClearAttachment = aiViewModel::clearPendingAttachment,
                    onSend = aiViewModel::sendAssistantMessage,
                    onStop = aiViewModel::stopChat,
                    onRetry = aiViewModel::retryLastChat,
                    onClearChat = aiViewModel::clearChatHistory
                )
                2 -> ExtensionAuthorTab(
                    authoredState = authoredState,
                    onGenerate = aiViewModel::generateExtensionManifest,
                    onStop = aiViewModel::stopAuthoring,
                    onRetry = aiViewModel::retryAuthoring,
                    onReviewAndInstall = onSubmitAuthoredExtension
                )
                3 -> ProvidersWorkspaceTab(
                    providers = providers,
                    testMessage = testMsg,
                    hasSavedKey = aiViewModel::hasSavedKey,
                    isEncryptionReady = aiViewModel.isPersistentEncryptionReady(),
                    recommendedModelsFor = aiViewModel::recommendedModelsFor,
                    onActivate = aiViewModel::activateProvider,
                    onTest = aiViewModel::testProvider,
                    onAddCustom = aiViewModel::addCustomProvider,
                    onUpdateProvider = aiViewModel::updateProviderConfig,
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
    onStop: () -> Unit,
    onRetry: () -> Unit,
    translationState: AiUiState,
    glossary: List<GlossaryEntryEntity>,
    translationMemoryCount: Int,
    onClearTranslationMemory: () -> Unit,
    onAddGlossary: (String, String, String, String) -> Unit,
    onDeleteGlossary: (Long) -> Unit
) {
    var gSource by remember { mutableStateOf("") }
    var gTarget by remember { mutableStateOf("") }
    val isBusy = translationState is AiUiState.Loading || translationState is AiUiState.Streaming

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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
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
                label = { Text("Source text (Japanese, English, Bengali, or any script)") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_translate_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onTranslate,
                    enabled = input.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("ai_translate_button")
                ) {
                    Icon(Icons.Filled.Translate, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Translate")
                }
                if (isBusy) {
                    OutlinedButton(onClick = onStop, modifier = Modifier.testTag("ai_translate_stop")) {
                        Icon(Icons.Filled.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Stop")
                    }
                } else if (translationState is AiUiState.Success || translationState is AiUiState.Error) {
                    OutlinedButton(onClick = onRetry, modifier = Modifier.testTag("ai_translate_retry")) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Retry Fresh")
                    }
                }
            }
        }

        item {
            when (translationState) {
                is AiUiState.Loading -> CircularProgressIndicator()
                is AiUiState.Streaming -> ResultCard(title = "Streaming Translation", body = translationState.text)
                is AiUiState.Success -> ResultCard(title = "Translation Result", body = translationState.text)
                is AiUiState.Error -> ErrorCard(
                    message = translationState.message,
                    canRetry = translationState.canRetry,
                    onRetry = onRetry
                )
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
                            text = "Reuses identical translations locally.",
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
                    Text("Glossary (${glossary.size})", style = MaterialTheme.typography.titleMedium)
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
                        Text("Add Term")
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
    messages: List<AiConversationTurn>,
    chatState: AiUiState,
    pendingAttachment: AiChatAttachment?,
    onAttachFile: (Uri) -> Unit,
    onClearAttachment: () -> Unit,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onClearChat: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isBusy = chatState is AiUiState.Loading || chatState is AiUiState.Streaming

    val attachmentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onAttachFile)
    }

    LaunchedEffect(messages.size, chatState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (messages.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "${messages.size} turn(s) saved",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onClearChat, modifier = Modifier.testTag("ai_clear_chat_button")) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Clear History")
                }
            }
        }

        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("AKARI Assistant", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Ask about honorifics, idioms, plot recaps, or attach a text/image file for analysis.",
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
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        if (!turn.attachmentName.isNullOrBlank()) {
                            AssistChip(
                                onClick = {},
                                leadingIcon = { Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(turn.attachmentName) }
                            )
                        }
                        Text(
                            text = turn.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (turn.isUser) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (!turn.isUser && turn.providerLabel.isNotBlank()) {
                            Text(
                                text = turn.providerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item {
                when (chatState) {
                    is AiUiState.Loading -> CircularProgressIndicator()
                    is AiUiState.Streaming -> ResultCard("Streaming Reply", chatState.text)
                    is AiUiState.Error -> ErrorCard(
                        message = chatState.message,
                        canRetry = chatState.canRetry,
                        onRetry = onRetry
                    )
                    else -> Unit
                }
            }
        }

        if (pendingAttachment != null) {
            Spacer(modifier = Modifier.height(6.dp))
            InputChip(
                selected = true,
                onClick = {},
                label = { Text("Attached: ${pendingAttachment.name}") },
                trailingIcon = {
                    IconButton(onClick = onClearAttachment, modifier = Modifier.size(18.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove attachment")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = { attachmentPicker.launch(arrayOf("text/*", "image/*", "application/json")) },
                enabled = !isBusy,
                modifier = Modifier.testTag("ai_attach_file_button")
            ) {
                Icon(Icons.Filled.AttachFile, contentDescription = "Attach user-selected file")
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Ask AKARI…") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            if (isBusy) {
                Button(
                    onClick = onStop,
                    modifier = Modifier.testTag("ai_chat_stop_button")
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = "Stop generation")
                }
            } else {
                Button(
                    onClick = {
                        onSend(draft)
                        draft = ""
                    },
                    enabled = draft.isNotBlank() || pendingAttachment != null,
                    modifier = Modifier.testTag("ai_chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
private fun ExtensionAuthorTab(
    authoredState: AiUiState,
    onGenerate: (String) -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onReviewAndInstall: (String) -> Unit
) {
    var goal by remember { mutableStateOf("") }
    val isBusy = authoredState is AiUiState.Loading || authoredState is AiUiState.Streaming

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
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("Guided Extension Authoring", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Creates a declarative HTTPS JSON manifest for explicit permission review.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = goal,
                onValueChange = { goal = it },
                label = { Text("Describe catalog source (e.g., Public Bengali poetry API)") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_author_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onGenerate(goal) },
                    enabled = goal.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("ai_author_generate_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Generate Manifest")
                }
                if (isBusy) {
                    OutlinedButton(onClick = onStop) {
                        Icon(Icons.Filled.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Stop")
                    }
                }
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
                is AiUiState.Error -> ErrorCard(
                    message = authoredState.message,
                    canRetry = authoredState.canRetry,
                    onRetry = onRetry
                )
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
    recommendedModelsFor: (AiProviderType) -> List<String>,
    onActivate: (String) -> Unit,
    onTest: (AiProviderEntity) -> Unit,
    onAddCustom: (String, AiProviderType, String, String, String, Int) -> Unit,
    onUpdateProvider: (AiProviderEntity, String, String, String, Int, String?) -> Unit,
    onDeleteCustom: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingProvider by remember { mutableStateOf<AiProviderEntity?>(null) }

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
                        text = if (isEncryptionReady) "Keystore AES-256 storage active" else "Session-only key storage",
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
                    Text("Add API")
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
                                text = "${provider.providerType.name} • ${provider.modelName} • ${provider.timeoutSeconds}s timeout",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (provider.isBuiltIn) {
                                    "Built-in Firebase AI Logic"
                                } else {
                                    "${provider.baseUrl} • Key: ${if (hasSavedKey(provider.id)) "Encrypted" else "Missing"}"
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
                        IconButton(onClick = { editingProvider = provider }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit provider model & timeout")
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
        AddOrEditProviderDialog(
            existing = null,
            recommendedModelsFor = recommendedModelsFor,
            onDismiss = { showAddDialog = false },
            onSave = { name, type, model, url, key, timeout ->
                onAddCustom(name, type, model, url, key, timeout)
                showAddDialog = false
            }
        )
    }

    editingProvider?.let { target ->
        AddOrEditProviderDialog(
            existing = target,
            recommendedModelsFor = recommendedModelsFor,
            onDismiss = { editingProvider = null },
            onSave = { name, _, model, url, key, timeout ->
                onUpdateProvider(target, name, model, url, timeout, key.takeIf { it.isNotBlank() })
                editingProvider = null
            }
        )
    }
}

@Composable
private fun AddOrEditProviderDialog(
    existing: AiProviderEntity?,
    recommendedModelsFor: (AiProviderType) -> List<String>,
    onDismiss: () -> Unit,
    onSave: (String, AiProviderType, String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(existing?.displayName ?: "") }
    var type by remember { mutableStateOf(existing?.providerType ?: AiProviderType.CUSTOM_GEMINI) }
    val defaultModels = remember(type) { recommendedModelsFor(type) }
    var model by remember {
        mutableStateOf(existing?.modelName ?: defaultModels.firstOrNull() ?: "gemini-3-flash")
    }
    var baseUrl by remember {
        mutableStateOf(existing?.baseUrl ?: "https://generativelanguage.googleapis.com/v1beta")
    }
    var apiKey by remember { mutableStateOf("") }
    var timeoutSeconds by remember { mutableIntStateOf(existing?.timeoutSeconds ?: 60) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Key, contentDescription = null) },
        title = { Text(if (existing == null) "Add Custom AI Provider" else "Configure ${existing.displayName}") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                if (existing == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = type == AiProviderType.CUSTOM_GEMINI,
                            onClick = {
                                type = AiProviderType.CUSTOM_GEMINI
                                baseUrl = "https://generativelanguage.googleapis.com/v1beta"
                                model = recommendedModelsFor(type).firstOrNull() ?: "gemini-3-flash"
                            },
                            label = { Text("Custom Gemini") }
                        )
                        FilterChip(
                            selected = type == AiProviderType.CUSTOM_OPENAI,
                            onClick = {
                                type = AiProviderType.CUSTOM_OPENAI
                                baseUrl = "https://api.openai.com/v1"
                                model = recommendedModelsFor(type).firstOrNull() ?: "gpt-4o-mini"
                            },
                            label = { Text("OpenAI-Compat") }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Recommended Models", style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    recommendedModelsFor(type).forEach { candidate ->
                        FilterChip(
                            selected = model == candidate,
                            onClick = { model = candidate },
                            label = { Text(candidate) }
                        )
                    }
                }
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (existing?.isBuiltIn != true) {
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        label = { Text("HTTPS Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text(if (existing == null) "API Key (Encrypted)" else "New API Key (leave blank to keep)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text("Request Timeout: ${timeoutSeconds}s", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = timeoutSeconds.toFloat(),
                    onValueChange = { timeoutSeconds = it.toInt() },
                    valueRange = 15f..180f
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, type, model, baseUrl, apiKey, timeoutSeconds) },
                enabled = name.isNotBlank() && model.isNotBlank() &&
                    (existing?.isBuiltIn == true || baseUrl.startsWith("https://"))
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
private fun ErrorCard(
    message: String,
    canRetry: Boolean = false,
    onRetry: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyLarge
            )
            if (canRetry && onRetry != null) {
                OutlinedButton(onClick = onRetry) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Retry")
                }
            }
        }
    }
}
