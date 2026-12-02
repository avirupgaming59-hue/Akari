package com.example.akari.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

/**
 * Shared Gemini inference gateway built on Firebase AI Logic (`Firebase.ai`).
 * Uses lazy initialization, `gemini-4-hydrogen` (ThinkingLevel.LOW) primary with
 * split-timeout automatic failover to `gemini-3.5-flash-lite` (ThinkingLevel.MINIMAL).
 */
class GeminiAiGateway {
    private val primaryTextModel by lazy {
        createModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val primaryW2eJsonModel by lazy {
        createW2eSchemaModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackW2eJsonModel by lazy {
        createW2eSchemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    data class GatewayResponse(
        val text: String,
        val modelUsed: String,
    )

    suspend fun generateText(
        systemPrompt: String,
        userPrompt: String,
        stream: Boolean = true,
        onChunk: ((String) -> Unit)? = null,
    ): GatewayResponse {
        val fullPrompt = "$systemPrompt\n\n$userPrompt"
        return runWithFallback(primaryTextModel, fallbackTextModel) { model, modelName ->
            val output = if (stream) {
                val buffer = StringBuilder()
                model.generateContentStream(fullPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onChunk?.invoke(buffer.toString())
                    }
                }
                buffer.toString()
            } else {
                model.generateContent(fullPrompt).text.orEmpty()
            }
            if (output.isBlank()) {
                error("Model returned an empty response.")
            }
            GatewayResponse(text = output, modelUsed = modelName)
        }
    }

    suspend fun generateVisionAnalysis(
        bitmap: Bitmap,
        instruction: String,
        stream: Boolean = true,
        onChunk: ((String) -> Unit)? = null,
    ): GatewayResponse {
        val prompt = content {
            image(bitmap)
            text(instruction)
        }
        return runWithFallback(primaryTextModel, fallbackTextModel) { model, modelName ->
            val output = if (stream) {
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onChunk?.invoke(buffer.toString())
                    }
                }
                buffer.toString()
            } else {
                model.generateContent(prompt).text.orEmpty()
            }
            if (output.isBlank()) {
                error("Vision model returned an empty response.")
            }
            GatewayResponse(text = output, modelUsed = modelName)
        }
    }

    suspend fun generateW2eStructuredJson(prompt: String): GatewayResponse {
        return runWithFallback(primaryW2eJsonModel, fallbackW2eJsonModel) { model, modelName ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            val result = buffer.toString()
            if (result.isBlank()) {
                error("Structured W2E model returned empty JSON.")
            }
            GatewayResponse(text = result, modelUsed = modelName)
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = 2048
            },
        )

    private fun createW2eSchemaModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        val w2eSchema = Schema.obj(
            properties = mapOf(
                "sourceId" to Schema.string(description = "Lowercase slug identifier"),
                "titleSelector" to Schema.string(description = "CSS selector for entry titles"),
                "chapterSelector" to Schema.string(description = "CSS selector for chapter links"),
                "imageSelector" to Schema.string(description = "CSS selector for page image elements"),
                "notes" to Schema.string(description = "Safety & parsing notes"),
            ),
            optionalProperties = listOf("notes"),
        )
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = w2eSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel, String) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, PRIMARY_MODEL) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary Gemini model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, FALLBACK_MODEL) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    companion object {
        private const val TAG = "GeminiAiGateway"
        const val PRIMARY_MODEL = "gemini-4-hydrogen"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests",
            "deadline exceeded",
        )
    }
}
