package com.akari.reader.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.data.local.TranslationMemoryEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AiWorkspaceVM"

data class ChatTurn(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String
)

class AiWorkspaceViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository
    private val prefs = app.preferencesRepository
    private val aiRouter = app.aiRouter
    private val credentialStore = app.secureCredentialStore

    val providers: StateFlow<List<AiProviderEntity>> = repository.aiProviders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val glossary: StateFlow<List<GlossaryEntryEntity>> = repository.glossary
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val translationMemory: StateFlow<List<TranslationMemoryEntity>> = repository.translationMemory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val targetLanguage: StateFlow<String> = prefs.aiTargetLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "bn")

    val translationStyle: StateFlow<TranslationStyle> = prefs.aiTranslationStyle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TranslationStyle.NATURAL)

    private val _translationInput = MutableStateFlow("")
    val translationInput: StateFlow<String> = _translationInput.asStateFlow()

    private val _translationState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val translationState: StateFlow<AiUiState> = _translationState.asStateFlow()

    private val _readerOverlayState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val readerOverlayState: StateFlow<AiUiState> = _readerOverlayState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatTurn>>(emptyList())
    val chatMessages: StateFlow<List<ChatTurn>> = _chatMessages.asStateFlow()

    private val _chatState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val chatState: StateFlow<AiUiState> = _chatState.asStateFlow()

    private val _authoredManifestState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val authoredManifestState: StateFlow<AiUiState> = _authoredManifestState.asStateFlow()

    private val _connectionTestMessage = MutableStateFlow<String?>(null)
    val connectionTestMessage: StateFlow<String?> = _connectionTestMessage.asStateFlow()

    fun setTranslationInput(text: String) {
        _translationInput.value = text
    }

    fun updateTranslationSettings(langCode: String, style: TranslationStyle) {
        viewModelScope.launch {
            prefs.setAiTranslationSettings(langCode, style)
        }
    }

    fun runTextTranslation(sourceText: String = _translationInput.value, forReaderOverlay: Boolean = false) {
        if (sourceText.isBlank()) return
        val targetState = if (forReaderOverlay) _readerOverlayState else _translationState
        viewModelScope.launch {
            targetState.value = AiUiState.Loading
            try {
                var latest = ""
                aiRouter.streamTranslationWithMemory(
                    sourceText = sourceText,
                    targetLanguageCode = targetLanguage.value,
                    targetLanguageLabel = languageLabel(targetLanguage.value),
                    style = translationStyle.value
                ).collect { accumulated ->
                    latest = accumulated
                    targetState.value = AiUiState.Streaming(accumulated)
                }
                targetState.value = if (latest.isNotBlank()) {
                    AiUiState.Success(latest)
                } else {
                    AiUiState.Error("Model returned an empty translation.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                targetState.value = AiUiState.Error("Translation timed out. Try a shorter excerpt or increase provider timeout.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                targetState.value = AiUiState.Error(e.localizedMessage ?: "Translation failed.")
            }
        }
    }

    fun runMangaPageOcrTranslation(bitmap: Bitmap) {
        viewModelScope.launch {
            _readerOverlayState.value = AiUiState.Loading
            try {
                val translated = aiRouter.translateMangaPage(
                    bitmap = bitmap,
                    targetLanguageLabel = languageLabel(targetLanguage.value),
                    style = translationStyle.value
                )
                _readerOverlayState.value = AiUiState.Success(translated)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Manga OCR timed out", e)
                _readerOverlayState.value = AiUiState.Error("Manga OCR timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Manga OCR failed", e)
                _readerOverlayState.value = AiUiState.Error(e.localizedMessage ?: "Manga OCR translation failed.")
            }
        }
    }

    fun resetReaderOverlay() {
        _readerOverlayState.value = AiUiState.Idle
    }

    fun sendAssistantMessage(userText: String) {
        val clean = userText.trim()
        if (clean.isEmpty()) return
        _chatMessages.value = _chatMessages.value + ChatTurn(isUser = true, text = clean)

        viewModelScope.launch {
            _chatState.value = AiUiState.Loading
            val prompt = """
                You are AKARI Skills Assistant, a concise, knowledgeable companion for manga, light novels, anime, translation nuances, and Japanese/Bengali/English reading help.
                User question: $clean
            """.trimIndent()
            try {
                var latest = ""
                aiRouter.streamChatOrTranslation(prompt).collect { accumulated ->
                    latest = accumulated
                    _chatState.value = AiUiState.Streaming(accumulated)
                }
                if (latest.isNotBlank()) {
                    _chatMessages.value = _chatMessages.value + ChatTurn(isUser = false, text = latest)
                    _chatState.value = AiUiState.Idle
                } else {
                    _chatState.value = AiUiState.Error("Assistant returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Assistant timed out", e)
                _chatState.value = AiUiState.Error("Assistant timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant failed", e)
                _chatState.value = AiUiState.Error(e.localizedMessage ?: "Assistant failed.")
            }
        }
    }

    fun generateExtensionManifest(goalDescription: String) {
        if (goalDescription.isBlank()) return
        viewModelScope.launch {
            _authoredManifestState.value = AiUiState.Loading
            try {
                val json = aiRouter.generateStructuredExtensionManifest(goalDescription)
                _authoredManifestState.value = AiUiState.Success(json)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Extension authoring timed out", e)
                _authoredManifestState.value = AiUiState.Error("Extension authoring timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Extension authoring failed", e)
                _authoredManifestState.value = AiUiState.Error(e.localizedMessage ?: "Failed to generate extension manifest.")
            }
        }
    }

    fun saveGlossaryEntry(sourceTerm: String, targetTerm: String, targetLang: String, notes: String) {
        if (sourceTerm.isBlank() || targetTerm.isBlank()) return
        viewModelScope.launch {
            repository.saveGlossaryEntry(
                GlossaryEntryEntity(
                    sourceTerm = sourceTerm.trim(),
                    targetTerm = targetTerm.trim(),
                    targetLanguage = targetLang,
                    notes = notes.trim()
                )
            )
        }
    }

    fun deleteGlossaryEntry(id: Long) {
        viewModelScope.launch { repository.deleteGlossaryEntry(id) }
    }

    fun activateProvider(id: String) {
        viewModelScope.launch { repository.setActiveAiProvider(id) }
    }

    fun addCustomProvider(
        displayName: String,
        providerType: AiProviderType,
        modelName: String,
        baseUrl: String,
        apiKey: String
    ) {
        if (displayName.isBlank() || modelName.isBlank()) return
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        viewModelScope.launch {
            if (apiKey.isNotBlank()) {
                credentialStore.saveApiKey(id, apiKey)
            }
            repository.saveCustomAiProvider(
                AiProviderEntity(
                    id = id,
                    displayName = displayName.trim(),
                    providerType = providerType,
                    modelName = modelName.trim(),
                    baseUrl = baseUrl.trim(),
                    timeoutSeconds = 60,
                    isActive = true,
                    isBuiltIn = false
                ),
                activate = true
            )
        }
    }

    fun deleteCustomProvider(id: String) {
        viewModelScope.launch {
            credentialStore.clearApiKey(id)
            repository.deleteCustomAiProvider(id)
        }
    }

    fun hasSavedKey(providerId: String): Boolean = credentialStore.hasApiKey(providerId)

    fun isPersistentEncryptionReady(): Boolean = credentialStore.isPersistentEncryptionReady()

    fun clearTranslationMemory() {
        viewModelScope.launch { repository.clearTranslationMemory() }
    }

    fun testProvider(provider: AiProviderEntity) {
        viewModelScope.launch {
            _connectionTestMessage.value = "Testing ${provider.displayName}…"
            aiRouter.testProviderConnection(provider)
                .onSuccess { msg ->
                    _connectionTestMessage.value = "${provider.displayName}: $msg"
                }
                .onFailure { err ->
                    _connectionTestMessage.value = "${provider.displayName} error: ${err.localizedMessage}"
                }
        }
    }

    fun clearTestMessage() {
        _connectionTestMessage.value = null
    }

    private fun languageLabel(code: String): String = when (code) {
        "bn" -> "Bengali (বাংলা)"
        "ja" -> "Japanese (日本語)"
        "en" -> "English"
        else -> code
    }
}
