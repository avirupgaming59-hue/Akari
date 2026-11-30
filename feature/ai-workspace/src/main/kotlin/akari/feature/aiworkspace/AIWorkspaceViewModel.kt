package akari.feature.aiworkspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import akari.core.database.AIConversationEntity
import akari.core.database.AIConversationRepository
import akari.core.database.AIMessageEntity
import akari.core.database.LibraryRepository
import akari.core.database.SettingsRepository
import akari.core.media.LibraryEntry
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIModelSpec
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface WorkspaceStreamingState {
    data object Idle : WorkspaceStreamingState
    data class Streaming(val partialText: String, val providerLabel: String) : WorkspaceStreamingState
    data class Error(val message: String) : WorkspaceStreamingState
}

class AIWorkspaceViewModel(
    private val aiEngine: AIExecutionEngine,
    private val conversationRepo: AIConversationRepository,
    private val libraryRepository: LibraryRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _activeConversationId = MutableStateFlow(UUID.randomUUID().toString())
    val activeConversationId: StateFlow<String> = _activeConversationId.asStateFlow()

    private val _selectedTaskType = MutableStateFlow(AITaskType.CHAT)
    val selectedTaskType: StateFlow<AITaskType> = _selectedTaskType.asStateFlow()

    private val _attachedEntry = MutableStateFlow<LibraryEntry?>(null)
    val attachedEntry: StateFlow<LibraryEntry?> = _attachedEntry.asStateFlow()

    private val _streamingState = MutableStateFlow<WorkspaceStreamingState>(WorkspaceStreamingState.Idle)
    val streamingState: StateFlow<WorkspaceStreamingState> = _streamingState.asStateFlow()

    val conversations: StateFlow<List<AIConversationEntity>> = conversationRepo.observeConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<AIMessageEntity>> = _activeConversationId
        .flatMapLatest { id -> conversationRepo.observeMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryEntries: StateFlow<List<LibraryEntry>> = libraryRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), akari.core.database.AkariSettings())

    val availableModels: List<AIModelSpec> = aiEngine.registry.allModels()

    private var activeJob: Job? = null

    fun startNewConversation() {
        cancelGeneration()
        _activeConversationId.value = UUID.randomUUID().toString()
        _streamingState.value = WorkspaceStreamingState.Idle
    }

    fun selectConversation(id: String) {
        cancelGeneration()
        _activeConversationId.value = id
        _streamingState.value = WorkspaceStreamingState.Idle
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            conversationRepo.deleteConversation(id)
            if (_activeConversationId.value == id) {
                startNewConversation()
            }
        }
    }

    fun setTaskType(taskType: AITaskType) {
        _selectedTaskType.value = taskType
    }

    fun attachLibraryEntry(entry: LibraryEntry?) {
        _attachedEntry.value = entry
    }

    fun selectProviderAndModel(providerId: String, modelId: String) {
        viewModelScope.launch {
            settingsRepository.selectAiProvider(providerId, modelId)
        }
    }

    fun grantCloudConsent(granted: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCloudAiConsent(granted)
        }
    }

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return

        cancelGeneration()
        val convId = _activeConversationId.value
        val s = settings.value
        val title = trimmed.take(40)
        val contextPrefix = _attachedEntry.value?.let { entry ->
            "Context [${entry.mediaType.name}: ${entry.title} by ${entry.author} — ${entry.description.take(240)}]\n\n"
        }.orEmpty()

        activeJob = viewModelScope.launch {
            conversationRepo.appendTurn(
                conversationId = convId,
                title = title,
                providerId = s.selectedAiProviderId,
                modelId = s.selectedAiModelId,
                role = "user",
                content = trimmed,
            )

            val historyTurns = messages.value.map { it.role to it.content }
            val request = AIRequest(
                taskType = _selectedTaskType.value,
                prompt = contextPrefix + trimmed,
                systemInstruction = "You are AKARI's concise technical & reading assistant.",
                historyTurns = historyTurns,
                preferredProviderId = s.selectedAiProviderId,
                preferredModelId = s.selectedAiModelId,
            )

            _streamingState.value = WorkspaceStreamingState.Streaming("", "Routing…")
            try {
                aiEngine.execute(request).collect { event ->
                    when (event) {
                        is AIStreamEvent.Chunk -> {
                            _streamingState.value = WorkspaceStreamingState.Streaming(
                                partialText = event.accumulatedText,
                                providerLabel = event.providerLabel,
                            )
                        }
                        is AIStreamEvent.Completed -> {
                            conversationRepo.appendTurn(
                                conversationId = convId,
                                title = title,
                                providerId = s.selectedAiProviderId,
                                modelId = s.selectedAiModelId,
                                role = "assistant",
                                content = event.finalText,
                            )
                            _streamingState.value = WorkspaceStreamingState.Idle
                        }
                        is AIStreamEvent.Failed -> {
                            _streamingState.value = WorkspaceStreamingState.Error(event.errorMessage)
                        }
                    }
                }
            } catch (e: CancellationException) {
                _streamingState.value = WorkspaceStreamingState.Idle
                throw e
            }
        }
    }

    fun cancelGeneration() {
        activeJob?.cancel()
        activeJob = null
        _streamingState.value = WorkspaceStreamingState.Idle
    }

    suspend fun exportActiveTranscript(): String =
        conversationRepo.exportMarkdown(_activeConversationId.value)
}
