package com.akari.reader.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.core.model.AiChatAttachment
import com.akari.reader.core.model.AiConversationTurn
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.data.ai.AiSecretSanitizer
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.data.local.TranslationMemoryEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.UUID

private const val TAG = "AiWorkspaceVM"

class AiWorkspaceViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository
    private val prefs = app.preferencesRepository
    private val aiRouter = app.aiRouter
    private val credentialStore = app.secureCredentialStore

    private var translateJob: Job? = null
    private var readerOverlayJob: Job? = null
    private var chatJob: Job? = null
    private var authorJob: Job? = null

    private var lastTranslateText: String = ""
    private var lastTranslateForOverlay: Boolean = false
    private var lastOcrBitmap: Bitmap? = null
    private var lastChatPrompt: String = ""
    private var lastChatAttachment: AiChatAttachment? = null
    private var lastAuthorGoal: String = ""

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

    val chatMessages: StateFlow<List<AiConversationTurn>> = repository.aiChatTurns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _translationInput = MutableStateFlow("")
    val translationInput: StateFlow<String> = _translationInput.asStateFlow()

    private val _translationState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val translationState: StateFlow<AiUiState> = _translationState.asStateFlow()

    private val _readerOverlayState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val readerOverlayState: StateFlow<AiUiState> = _readerOverlayState.asStateFlow()

    private val _chatState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val chatState: StateFlow<AiUiState> = _chatState.asStateFlow()

    private val _pendingAttachment = MutableStateFlow<AiChatAttachment?>(null)
    val pendingAttachment: StateFlow<AiChatAttachment?> = _pendingAttachment.asStateFlow()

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

    fun runTextTranslation(
        sourceText: String = _translationInput.value,
        forReaderOverlay: Boolean = false,
        forceRefresh: Boolean = false,
    ) {
        if (sourceText.isBlank()) return
        lastTranslateText = sourceText
        lastTranslateForOverlay = forReaderOverlay
        val targetState = if (forReaderOverlay) _readerOverlayState else _translationState
        val activeJob = if (forReaderOverlay) readerOverlayJob else translateJob
        activeJob?.cancel()

        val job = viewModelScope.launch {
            targetState.value = AiUiState.Loading
            try {
                var latest = ""
                aiRouter.streamTranslationWithMemory(
                    sourceText = sourceText,
                    targetLanguageCode = targetLanguage.value,
                    targetLanguageLabel = languageLabel(targetLanguage.value),
                    style = translationStyle.value,
                    forceRefresh = forceRefresh,
                ).collect { accumulated ->
                    latest = accumulated
                    targetState.value = AiUiState.Streaming(accumulated)
                }
                targetState.value = if (latest.isNotBlank()) {
                    AiUiState.Success(latest)
                } else {
                    AiUiState.Error("Model returned an empty translation.", canRetry = true)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out")
                targetState.value = AiUiState.Error(
                    "Translation timed out. Try a shorter excerpt or increase provider timeout.",
                    canRetry = true,
                )
            } catch (_: CancellationException) {
                targetState.value = AiUiState.Idle
            } catch (e: Exception) {
                val safe = AiSecretSanitizer.redact(e.localizedMessage ?: "Translation failed.")
                Log.e(TAG, "Translation failed: $safe")
                targetState.value = AiUiState.Error(safe, canRetry = true)
            }
        }
        if (forReaderOverlay) readerOverlayJob = job else translateJob = job
    }

    fun stopTranslation(forReaderOverlay: Boolean = false) {
        if (forReaderOverlay) {
            readerOverlayJob?.cancel()
            readerOverlayJob = null
            _readerOverlayState.value = AiUiState.Idle
        } else {
            translateJob?.cancel()
            translateJob = null
            _translationState.value = AiUiState.Idle
        }
    }

    fun retryTranslation(forReaderOverlay: Boolean = lastTranslateForOverlay) {
        if (lastTranslateText.isNotBlank()) {
            runTextTranslation(
                sourceText = lastTranslateText,
                forReaderOverlay = forReaderOverlay,
                forceRefresh = true,
            )
        }
    }

    fun runMangaPageOcrTranslation(bitmap: Bitmap?) {
        if (bitmap == null) {
            _readerOverlayState.value = AiUiState.Error(
                "Unable to capture this manga page bitmap for OCR. Wait for the page to finish loading and try again.",
                canRetry = false,
            )
            return
        }
        lastOcrBitmap = bitmap
        readerOverlayJob?.cancel()
        readerOverlayJob = viewModelScope.launch {
            _readerOverlayState.value = AiUiState.Loading
            try {
                val scaled = ImageCacheManager.downscaleBitmapIfNeeded(bitmap, maxDimensionPx = 1600)
                val translated = aiRouter.translateMangaPage(
                    bitmap = scaled,
                    targetLanguageLabel = languageLabel(targetLanguage.value),
                    style = translationStyle.value,
                )
                _readerOverlayState.value = AiUiState.Success(translated)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Manga OCR timed out")
                _readerOverlayState.value = AiUiState.Error("Manga OCR timed out. Please retry.", canRetry = true)
            } catch (_: CancellationException) {
                _readerOverlayState.value = AiUiState.Idle
            } catch (e: Exception) {
                val safe = AiSecretSanitizer.redact(e.localizedMessage ?: "Manga OCR translation failed.")
                Log.e(TAG, "Manga OCR failed: $safe")
                _readerOverlayState.value = AiUiState.Error(safe, canRetry = true)
            }
        }
    }

    fun retryOcr() {
        runMangaPageOcrTranslation(lastOcrBitmap)
    }

    fun reportReaderOverlayError(message: String) {
        _readerOverlayState.value = AiUiState.Error(message, canRetry = false)
    }

    fun resetReaderOverlay() {
        readerOverlayJob?.cancel()
        readerOverlayJob = null
        _readerOverlayState.value = AiUiState.Idle
    }

    fun attachUserSelectedFile(uri: Uri) {
        viewModelScope.launch {
            val attachment = withContext(Dispatchers.IO) {
                readUserSelectedAttachment(uri)
            }
            if (attachment != null) {
                _pendingAttachment.value = attachment
            } else {
                _chatState.value =
                    AiUiState.Error(
                        "Could not read selected attachment (supports text/markdown/JSON <= 250KB or image <= 10MB).",
                        canRetry = false,
                    )
            }
        }
    }

    fun clearPendingAttachment() {
        _pendingAttachment.value = null
    }

    fun sendAssistantMessage(userText: String) {
        val clean = userText.trim()
        val attachment = _pendingAttachment.value
        if (clean.isEmpty() && attachment == null) return
        val effectivePrompt = clean.ifBlank { "Please analyze the attached file (${attachment?.name})." }

        lastChatPrompt = effectivePrompt
        lastChatAttachment = attachment
        _pendingAttachment.value = null

        val historyBeforeTurn = chatMessages.value
        val activeProviderLabel = providers.value.firstOrNull { it.isActive }?.modelName.orEmpty()

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            repository.saveAiChatTurn(
                AiConversationTurn(
                    id = UUID.randomUUID().toString(),
                    isUser = true,
                    text = effectivePrompt,
                    attachmentName = attachment?.name,
                    attachmentMime = attachment?.mimeType,
                    providerLabel = activeProviderLabel,
                ),
            )
            _chatState.value = AiUiState.Loading
            try {
                var latest = ""
                aiRouter.streamAssistantConversation(
                    history = historyBeforeTurn,
                    userPrompt = effectivePrompt,
                    attachment = attachment,
                ).collect { accumulated ->
                    latest = accumulated
                    _chatState.value = AiUiState.Streaming(accumulated)
                }
                if (latest.isNotBlank()) {
                    repository.saveAiChatTurn(
                        AiConversationTurn(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = latest,
                            providerLabel = activeProviderLabel,
                        ),
                    )
                    _chatState.value = AiUiState.Idle
                } else {
                    _chatState.value = AiUiState.Error("Assistant returned an empty response.", canRetry = true)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Assistant timed out")
                _chatState.value = AiUiState.Error("Assistant timed out.", canRetry = true)
            } catch (_: CancellationException) {
                _chatState.value = AiUiState.Idle
            } catch (e: Exception) {
                val safe = AiSecretSanitizer.redact(e.localizedMessage ?: "Assistant failed.")
                Log.e(TAG, "Assistant failed: $safe")
                _chatState.value = AiUiState.Error(safe, canRetry = true)
            }
        }
    }

    fun stopChat() {
        chatJob?.cancel()
        chatJob = null
        _chatState.value = AiUiState.Idle
    }

    fun retryLastChat() {
        if (lastChatPrompt.isBlank()) return
        val historySnapshot = chatMessages.value.dropLastWhile { !it.isUser }
        val activeProviderLabel = providers.value.firstOrNull { it.isActive }?.modelName.orEmpty()
        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            _chatState.value = AiUiState.Loading
            try {
                var latest = ""
                aiRouter.streamAssistantConversation(
                    history = historySnapshot.dropLast(1),
                    userPrompt = lastChatPrompt,
                    attachment = lastChatAttachment,
                ).collect { accumulated ->
                    latest = accumulated
                    _chatState.value = AiUiState.Streaming(accumulated)
                }
                if (latest.isNotBlank()) {
                    repository.saveAiChatTurn(
                        AiConversationTurn(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = latest,
                            providerLabel = activeProviderLabel,
                        ),
                    )
                    _chatState.value = AiUiState.Idle
                } else {
                    _chatState.value = AiUiState.Error("Assistant returned an empty response.", canRetry = true)
                }
            } catch (_: CancellationException) {
                _chatState.value = AiUiState.Idle
            } catch (e: Exception) {
                _chatState.value =
                    AiUiState.Error(
                        AiSecretSanitizer.redact(e.localizedMessage ?: "Assistant failed."),
                        canRetry = true,
                    )
            }
        }
    }

    fun clearChatHistory() {
        chatJob?.cancel()
        _chatState.value = AiUiState.Idle
        viewModelScope.launch { repository.clearAiChatTurns() }
    }

    fun generateExtensionManifest(goalDescription: String) {
        if (goalDescription.isBlank()) return
        lastAuthorGoal = goalDescription
        authorJob?.cancel()
        authorJob = viewModelScope.launch {
            _authoredManifestState.value = AiUiState.Loading
            try {
                val json = aiRouter.generateStructuredExtensionManifest(goalDescription)
                _authoredManifestState.value = AiUiState.Success(json)
            } catch (e: TimeoutCancellationException) {
                _authoredManifestState.value = AiUiState.Error("Extension authoring timed out.", canRetry = true)
            } catch (_: CancellationException) {
                _authoredManifestState.value = AiUiState.Idle
            } catch (e: Exception) {
                val safe = AiSecretSanitizer.redact(e.localizedMessage ?: "Failed to generate extension manifest.")
                _authoredManifestState.value = AiUiState.Error(safe, canRetry = true)
            }
        }
    }

    fun stopAuthoring() {
        authorJob?.cancel()
        authorJob = null
        _authoredManifestState.value = AiUiState.Idle
    }

    fun retryAuthoring() {
        if (lastAuthorGoal.isNotBlank()) {
            generateExtensionManifest(lastAuthorGoal)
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
                    notes = notes.trim(),
                ),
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
        apiKey: String,
        timeoutSeconds: Int = 60,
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
                    timeoutSeconds = timeoutSeconds.coerceIn(15, 180),
                    isActive = true,
                    isBuiltIn = false,
                ),
                activate = true,
            )
        }
    }

    fun updateProviderConfig(
        provider: AiProviderEntity,
        displayName: String,
        modelName: String,
        baseUrl: String,
        timeoutSeconds: Int,
        newApiKey: String?,
    ) {
        if (displayName.isBlank() || modelName.isBlank()) return
        viewModelScope.launch {
            if (!newApiKey.isNullOrBlank()) {
                credentialStore.saveApiKey(provider.id, newApiKey)
            }
            repository.saveCustomAiProvider(
                provider.copy(
                    displayName = displayName.trim(),
                    modelName = modelName.trim(),
                    baseUrl = if (provider.isBuiltIn) provider.baseUrl else baseUrl.trim(),
                    timeoutSeconds = timeoutSeconds.coerceIn(15, 180),
                ),
                activate = provider.isActive,
            )
        }
    }

    fun deleteCustomProvider(id: String) {
        viewModelScope.launch {
            credentialStore.clearApiKey(id)
            repository.deleteCustomAiProvider(id)
        }
    }

    fun recommendedModelsFor(type: AiProviderType): List<String> = aiRouter.modelRepository.recommendedModelsFor(type)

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

    private fun readUserSelectedAttachment(uri: Uri): AiChatAttachment? {
        val resolver = app.contentResolver
        val mime = resolver.getType(uri).orEmpty().lowercase()
        val displayName = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        } ?: uri.lastPathSegment ?: "attachment"

        return if (mime.startsWith("image/") ||
            displayName.endsWith(".jpg", true) ||
            displayName.endsWith(".jpeg", true) ||
            displayName.endsWith(".png", true) ||
            displayName.endsWith(".webp", true)
        ) {
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            if (rawBytes.size > 10 * 1024 * 1024) return null
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null
            val scaled = ImageCacheManager.downscaleBitmapIfNeeded(decoded, maxDimensionPx = 1280)
            val jpegStream = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, jpegStream)
            val b64 = Base64.getEncoder().encodeToString(jpegStream.toByteArray())
            AiChatAttachment(
                name = displayName,
                mimeType = "image/jpeg",
                imageBase64 = b64,
                sizeBytes = rawBytes.size.toLong(),
            )
        } else {
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            if (rawBytes.size > 250 * 1024) return null
            val text = com.akari.reader.core.media.NovelParser.decodeBytesWithBom(rawBytes)
            AiChatAttachment(
                name = displayName,
                mimeType = mime.ifBlank { "text/plain" },
                textExcerpt = text.take(12_000),
                sizeBytes = rawBytes.size.toLong(),
            )
        }
    }

    private fun languageLabel(code: String): String = when (code) {
        "bn" -> "Bengali (বাংলা)"
        "ja" -> "Japanese (日本語)"
        "en" -> "English"
        else -> code
    }
}
