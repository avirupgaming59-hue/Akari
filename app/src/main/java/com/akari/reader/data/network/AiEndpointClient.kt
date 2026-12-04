package com.akari.reader.data.network

import com.akari.reader.data.model.AiWorkspaceConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

sealed interface AiCallResult {
    data class Success(val text: String, val latencyMs: Long) : AiCallResult
    data class Error(val message: String) : AiCallResult
}

@Serializable
private data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.2,
)

@Serializable
private data class ChatMessage(
    val role: String,
    val content: String,
)

@Serializable
private data class ChatCompletionResponse(
    val choices: List<Choice> = emptyList(),
) {
    @Serializable
    data class Choice(
        val message: ChatMessage? = null,
    )
}

/**
 * User-configured AI endpoint client for AKARI Translation & Skills workspace.
 * Never logs or exposes API keys in returned error strings (ADR-003).
 */
class AiEndpointClient {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun testConnection(
        config: AiWorkspaceConfig,
        apiKey: String,
    ): AiCallResult = executeChat(
        config = config,
        apiKey = apiKey,
        systemPrompt = "You are AKARI's concise translation readiness assistant.",
        userPrompt = "Reply with 'OK' if this endpoint is ready.",
    )

    suspend fun translateText(
        config: AiWorkspaceConfig,
        apiKey: String,
        sourceText: String,
        glossaryHints: List<Pair<String, String>>,
    ): AiCallResult {
        val glossaryBlock = if (glossaryHints.isEmpty()) {
            ""
        } else {
            "\nGlossary terms to preserve:\n" + glossaryHints.joinToString("\n") { "- ${it.first} -> ${it.second}" }
        }
        val systemPrompt = buildString {
            append("Translate the passage into ${config.targetLanguage} ")
            append("using a ${config.translationStyle} tone. ")
            append("Preserve formatting and honorifics when appropriate. Return only the translation.")
            append(glossaryBlock)
        }
        return executeChat(
            config = config,
            apiKey = apiKey,
            systemPrompt = systemPrompt,
            userPrompt = sourceText,
        )
    }

    private suspend fun executeChat(
        config: AiWorkspaceConfig,
        apiKey: String,
        systemPrompt: String,
        userPrompt: String,
    ): AiCallResult = withContext(Dispatchers.IO) {
        if (!config.enabled) {
            return@withContext AiCallResult.Error("Enable AI Workspace in Settings or the workspace toggle first.")
        }
        val baseUrl = config.endpointUrl.trim().trimEnd('/')
        if (baseUrl.isBlank() || (!baseUrl.startsWith("https://") && !baseUrl.startsWith("http://"))) {
            return@withContext AiCallResult.Error("Configure a valid HTTPS endpoint URL.")
        }
        val targetUrl = if (baseUrl.endsWith("/chat/completions")) {
            baseUrl
        } else {
            "$baseUrl/chat/completions"
        }

        val timeoutSec = config.timeoutSeconds.coerceIn(5, 120).toLong()
        val client = OkHttpClient.Builder()
            .connectTimeout(timeoutSec, TimeUnit.SECONDS)
            .readTimeout(timeoutSec, TimeUnit.SECONDS)
            .build()

        val payload = json.encodeToString(
            ChatCompletionRequest(
                model = config.modelName.ifBlank { "gpt-4o-mini" },
                messages = listOf(
                    ChatMessage(role = "system", content = systemPrompt),
                    ChatMessage(role = "user", content = userPrompt),
                ),
            ),
        )

        val builder = Request.Builder()
            .url(targetUrl)
            .header("Content-Type", "application/json")
            .post(payload.toRequestBody("application/json".toMediaType()))

        if (apiKey.isNotBlank()) {
            builder.header("Authorization", "Bearer ${apiKey.trim()}")
        }

        val started = System.currentTimeMillis()
        try {
            client.newCall(builder.build()).execute().use { response ->
                val elapsed = System.currentTimeMillis() - started
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val sanitized = if (config.redactDiagnostics && apiKey.isNotBlank()) {
                        raw.replace(apiKey, "[REDACTED]")
                    } else {
                        raw
                    }
                    return@withContext AiCallResult.Error(
                        "HTTP ${response.code}: ${sanitized.take(180).ifBlank { "Endpoint error" }}",
                    )
                }
                val parsed = runCatching { json.decodeFromString<ChatCompletionResponse>(raw) }.getOrNull()
                val reply = parsed?.choices?.firstOrNull()?.message?.content?.trim()
                if (reply.isNullOrBlank()) {
                    AiCallResult.Error("Endpoint returned an empty completion.")
                } else {
                    AiCallResult.Success(reply, elapsed)
                }
            }
        } catch (e: Exception) {
            val msg = e.message ?: "Request failed"
            val safeMsg = if (config.redactDiagnostics && apiKey.isNotBlank()) {
                msg.replace(apiKey, "[REDACTED]")
            } else {
                msg
            }
            AiCallResult.Error(safeMsg)
        }
    }
}
