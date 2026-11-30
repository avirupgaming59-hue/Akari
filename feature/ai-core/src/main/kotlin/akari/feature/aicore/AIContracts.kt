package akari.feature.aicore

import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow

enum class AITaskType {
    CHAT,
    CODE_ASSIST,
    WEB_ANALYSIS,
    EXTENSION_BUILD,
    OCR_TRANSLATION,
    SUMMARIZATION,
}

data class AIModelSpec(
    val id: String,
    val displayName: String,
    val providerId: String,
    val isLocal: Boolean,
    val supportsVision: Boolean,
    val supportsStreaming: Boolean,
    val costNotice: String,
)

data class AIRequest(
    val taskType: AITaskType,
    val prompt: String,
    val systemInstruction: String = "",
    val historyTurns: List<Pair<String, String>> = emptyList(),
    val preferredProviderId: String? = null,
    val preferredModelId: String? = null,
    val imageBitmap: Bitmap? = null,
)

sealed interface AIStreamEvent {
    data class Chunk(val accumulatedText: String, val providerLabel: String) : AIStreamEvent
    data class Completed(val finalText: String, val providerLabel: String, val estimatedTokens: Int) : AIStreamEvent
    data class Failed(val errorMessage: String, val providerLabel: String) : AIStreamEvent
}

data class AIProviderHealth(
    val providerId: String,
    val displayName: String,
    val isAvailable: Boolean,
    val requiresInternet: Boolean,
    val statusDetail: String,
)

interface AIProvider {
    val providerId: String
    val displayName: String
    val isLocal: Boolean
    val requiresInternet: Boolean
    val supportedModels: List<AIModelSpec>

    suspend fun checkHealth(): AIProviderHealth
    fun streamGenerate(request: AIRequest): Flow<AIStreamEvent>
}
