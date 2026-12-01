package akari.feature.aiworkspace

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.feature.aicore.AITaskType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIWorkspaceScreen(
    viewModel: AIWorkspaceViewModel,
    onNavigateBack: () -> Unit,
    onOpenAiSettings: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val streamingState by viewModel.streamingState.collectAsStateWithLifecycle()
    val attachedEntry by viewModel.attachedEntry.collectAsStateWithLifecycle()
    val libraryEntries by viewModel.libraryEntries.collectAsStateWithLifecycle()
    val activeTask by viewModel.selectedTaskType.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var showModelMenu by remember { mutableStateOf(false) }
    var showHistoryMenu by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }

    val activeModel = viewModel.availableModels.firstOrNull {
        it.providerId == settings.selectedAiProviderId && it.id == settings.selectedAiModelId
    } ?: viewModel.availableModels.first()

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = {
                    Column {
                        Text("AI Workspace", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = activeModel.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("ai_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showHistoryMenu = true }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.History, contentDescription = "Conversations", modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = showHistoryMenu, onDismissRequest = { showHistoryMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("New Conversation", style = MaterialTheme.typography.bodySmall) },
                                leadingIcon = { Icon(Icons.Default.AddComment, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                onClick = {
                                    viewModel.startNewConversation()
                                    showHistoryMenu = false
                                },
                            )
                            conversations.forEach { conv ->
                                DropdownMenuItem(
                                    text = { Text(conv.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    trailingIcon = {
                                        IconButton(onClick = { viewModel.deleteConversation(conv.id) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                                        }
                                    },
                                    onClick = {
                                        viewModel.selectConversation(conv.id)
                                        showHistoryMenu = false
                                    },
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                val md = viewModel.exportActiveTranscript()
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("AKARI AI Transcript", md))
                                Toast.makeText(context, "Transcript copied as Markdown", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Export Transcript", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onOpenAiSettings, modifier = Modifier.size(38.dp).testTag("ai_settings_btn")) {
                        Icon(Icons.Default.Settings, contentDescription = "AI Settings", modifier = Modifier.size(18.dp))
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
            // Provider switcher & task mode row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = AkariCompactUi.ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    AssistChip(
                        onClick = { showModelMenu = true },
                        label = { Text(if (activeModel.isLocal) "Offline Local" else "Cloud: ${activeModel.id}", style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        modifier = Modifier.height(28.dp),
                    )
                    DropdownMenu(expanded = showModelMenu, onDismissRequest = { showModelMenu = false }) {
                        viewModel.availableModels.forEach { model ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(model.displayName, style = MaterialTheme.typography.bodySmall)
                                        Text(model.costNotice, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    viewModel.selectProviderAndModel(model.providerId, model.id)
                                    showModelMenu = false
                                },
                            )
                        }
                    }
                }

                Box {
                    AssistChip(
                        onClick = { showAttachMenu = true },
                        label = { Text(attachedEntry?.title?.take(16) ?: "Attach Series", style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = { Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        modifier = Modifier.height(28.dp),
                    )
                    DropdownMenu(expanded = showAttachMenu, onDismissRequest = { showAttachMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("No Context", style = MaterialTheme.typography.bodySmall) },
                            onClick = {
                                viewModel.attachLibraryEntry(null)
                                showAttachMenu = false
                            },
                        )
                        libraryEntries.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text("${entry.mediaType.name}: ${entry.title}", style = MaterialTheme.typography.bodySmall) },
                                onClick = {
                                    viewModel.attachLibraryEntry(entry)
                                    showAttachMenu = false
                                },
                            )
                        }
                    }
                }

                listOf(
                    AITaskType.CHAT to "Chat",
                    AITaskType.CODE_ASSIST to "Code",
                    AITaskType.SUMMARIZATION to "Summarize",
                    AITaskType.OCR_TRANSLATION to "Translate",
                ).forEach { (task, label) ->
                    FilterChip(
                        selected = activeTask == task,
                        onClick = { viewModel.setTaskType(task) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(28.dp),
                    )
                }
            }

            if (!activeModel.isLocal && !settings.cloudAiConsentGranted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AkariCompactUi.ScreenPadding, vertical = 3.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(AkariCompactUi.CardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Cloud model selected. Grant privacy consent to send prompts online.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        AkariCompactTextButton(onClick = { viewModel.grantCloudConsent(true) }) {
                            Text("Allow", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Messages feed
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(AkariCompactUi.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (messages.isEmpty() && streamingState is WorkspaceStreamingState.Idle) {
                    item {
                        AkariEmptyState(
                            icon = Icons.Default.AutoAwesome,
                            title = "Provider-Agnostic AI Workspace",
                            message = "Runs offline with ML Kit & local analyzers by default, or switch to Gemini / BYOK endpoints anytime.",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                "Summarize the latest chapter notes",
                                "Draft a CSS selector for manga chapter links",
                                "Translate Japanese SFX terms to English & Bengali",
                            ).forEach { preset ->
                                AssistChip(
                                    onClick = { inputText = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.height(28.dp),
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            color = if (isUser) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.widthIn(max = 300.dp),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUser) "You" else msg.providerUsed,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                when (val sState = streamingState) {
                    is WorkspaceStreamingState.Streaming -> {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    AkariStatusPill(label = sState.providerLabel, icon = Icons.Default.AutoAwesome)
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    if (sState.partialText.isNotEmpty()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(sState.partialText, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    is WorkspaceStreamingState.Error -> {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Text(
                                    text = sState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }
                    WorkspaceStreamingState.Idle -> Unit
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask AKARI AI…", style = MaterialTheme.typography.bodySmall) },
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                    maxLines = 4,
                )
                if (streamingState is WorkspaceStreamingState.Streaming) {
                    IconButton(onClick = { viewModel.cancelGeneration() }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.StopCircle, contentDescription = "Cancel", modifier = Modifier.size(19.dp))
                    }
                } else {
                    AkariCompactButton(
                        onClick = {
                            val text = inputText
                            inputText = ""
                            viewModel.sendMessage(text)
                        },
                        enabled = inputText.isNotBlank(),
                        modifier = Modifier.testTag("ai_send_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(AkariCompactUi.IconSize))
                    }
                }
            }
        }
    }
}
