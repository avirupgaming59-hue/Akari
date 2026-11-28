package com.akari.reader.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AiProviderType {
    FIREBASE_AI_BUILTIN,
    CUSTOM_GEMINI,
    CUSTOM_OPENAI
}

@Serializable
enum class TranslationStyle(val promptDirective: String) {
    NATURAL("Natural, idiomatic, smooth everyday phrasing"),
    LITERAL("Faithful, close to original syntax and honorifics"),
    LITERARY("Expressive, polished editorial prose"),
    CONCISE("Clear and concise dialogue-focused phrasing")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}
