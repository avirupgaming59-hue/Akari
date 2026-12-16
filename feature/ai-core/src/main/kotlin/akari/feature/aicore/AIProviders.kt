package akari.feature.aicore

import android.util.Log
import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.SettingsRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.mlkit.nl.languageid.LanguageIdentification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.coroutines.resume

private const val TAG = "AIProviders"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

/**
 * 100% offline deterministic & ML Kit Language ID assistant for low-memory API 30+ devices.
 */
class LocalOnDeviceAIProvider : AIProvider {
    override val providerId: String = "local_on_device"
    override val displayName: String = "On-Device Local Engine"
    override val isLocal: Boolean = true
    override val requiresInternet: Boolean = false
    override val supportedModels: List<AIModelSpec> = listOf(
        AIModelSpec(
            id = "mlkit-on-device",
            displayName = "ML Kit + Deterministic Local Analyzer",
            providerId = providerId,
            isLocal = true,
            supportsVision = false,
            supportsStreaming = false,
            costNotice = "Free · Runs offline on device",
        ),
    )

    override suspend fun checkHealth(): AIProviderHealth = AIProviderHealth(
        providerId = providerId,
        displayName = displayName,
        isAvailable = true,
        requiresInternet = false,
        statusDetail = "Ready offline (low-RAM footprint)",
    )

    override fun streamGenerate(request: AIRequest): Flow<AIStreamEvent> = flow {
        val detectedLang = detectLanguage(request.prompt)
        val reply = when (request.taskType) {
            AITaskType.WEB_ANALYSIS -> buildString {
                appendLine("[Local Deterministic Analyzer]")
                appendLine("• Detected input language: $detectedLang")
                appendLine("• Mode: Offline HTML/DOM heuristic inspection.")
                appendLine("• Tip: Enable Cloud AI in AI Settings + grant consent for deep semantic selector synthesis.")
            }
            AITaskType.EXTENSION_BUILD -> buildString {
                appendLine("// Generated Offline Extension Template (Manifest v1)")
                appendLine("// Review permissions and run Sandbox Test before approving.")
                appendLine("const akariSource = {")
                appendLine("  id: 'custom_local_source',")
                appendLine("  listSelector: 'article, .manga-item, .novel-card',")
                appendLine("  titleSelector: 'h1, h2, .title',")
                appendLine("  chapterSelector: 'a[href*=\"chapter\"], .chapter-list a'")
                appendLine("};")
            }
            AITaskType.OCR_TRANSLATION ->
                "[Local Glossary/Language ID: $detectedLang] On-device OCR extracted the text. Edit regions directly or enable a cloud AI provider for full neural translation."
            AITaskType.SUMMARIZATION -> {
                val sentences = request.prompt.split(Regex("[.!?।]+")).map { it.trim() }.filter { it.length > 15 }
                if (sentences.isEmpty()) {
                    "Local summary: ${request.prompt.take(240)}"
                } else {
                    "Local Extractive Summary ($detectedLang):\n• " + sentences.take(3).joinToString("\n• ")
                }
            }
            else -> buildString {
                appendLine("On-device Local Engine ($detectedLang) is active without internet or paid keys.")
                appendLine("• Prompt length: ${request.prompt.length} chars (${request.historyTurns.size} context turns).")
                appendLine("• Switch to Built-in Gemini (Firebase AI Logic) or add your own OpenAI-compatible key in AI Settings for full generative responses.")
            }
        }
        emit(AIStreamEvent.Completed(reply, "$displayName / mlkit-on-device", (reply.length / 4).coerceAtLeast(1)))
    }

    private suspend fun detectLanguage(text: String): String = suspendCancellableCoroutine { cont ->
        if (text.isBlank()) {
            cont.resume("und")
            return@suspendCancellableCoroutine
        }
        val identifier = LanguageIdentification.getClient()
        identifier.identifyLanguage(text.take(400))
            .addOnSuccessListener { code -> if (cont.isActive) cont.resume(code ?: "und") }
            .addOnFailureListener { if (cont.isActive) cont.resume("und") }
    }
}

/**
 * Built-in Gemini cloud adapter powered by Firebase AI Logic (`Firebase.ai` + App Check).
 * Requires zero hardcoded API keys. Defaults to `gemini-4-hydrogen` (ThinkingLevel.LOW)
 * with split-timeout failover to `gemini-3.5-flash-lite` (ThinkingLevel.MINIMAL).
 */
class FirebaseGeminiAIProvider : AIProvider {
    override val providerId: String = "firebase_gemini"
    override val displayName: String = "Gemini (Firebase AI Logic)"
    override val isLocal: Boolean = false
    override val requiresInternet: Boolean = true
    override val supportedModels: List<AIModelSpec> = listOf(
        AIModelSpec(
            id = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen (Default)",
            providerId = providerId,
            isLocal = false,
            supportsVision = true,
            supportsStreaming = true,
            costNotice = "Cloud · App Check protected · No key required",
        ),
        AIModelSpec(
            id = "gemini-3.5-flash-lite",
            displayName = "Gemini 3.5 Flash-Lite (Fast)",
            providerId = providerId,
            isLocal = false,
            supportsVision = true,
            supportsStreaming = true,
            costNotice = "Cloud · Low latency · No key required",
        ),
        AIModelSpec(
            id = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            providerId = providerId,
            isLocal = false,
            supportsVision = true,
            supportsStreaming = true,
            costNotice = "Cloud · App Check protected · No key required",
        ),
        AIModelSpec(
            id = "gemini-4-argon",
            displayName = "Gemini 4 Argon (Deep Reasoning)",
            providerId = providerId,
            isLocal = false,
            supportsVision = true,
            supportsStreaming = true,
            costNotice = "Cloud · Advanced reasoning (Blaze plan)",
        ),
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val hydrogenModel by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val liteModel by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val flashModel by lazy { createModel("gemini-3.8-flash", ThinkingLevel.LOW) }
    private val argonModel by lazy { createModel("gemini-4-argon", ThinkingLevel.LOW) }

    private fun resolveModel(modelId: String?): GenerativeModel = when (modelId) {
        "gemini-3.5-flash-lite" -> liteModel
        "gemini-3.8-flash" -> flashModel
        "gemini-4-argon" -> argonModel
        else -> hydrogenModel
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        if (primary === fallback) {
            return withTimeout(PRIMARY_TIMEOUT_MS + FALLBACK_TIMEOUT_MS) { block(primary) }
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Gemini model hit transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override suspend fun checkHealth(): AIProviderHealth = AIProviderHealth(
        providerId = providerId,
        displayName = displayName,
        isAvailable = true,
        requiresInternet = true,
        statusDetail = "Firebase AI Logic configured (App Check)",
    )

    override fun streamGenerate(request: AIRequest): Flow<AIStreamEvent> = flow {
        val modelId = request.preferredModelId?.takeIf { it.isNotBlank() } ?: "gemini-4-hydrogen"
        val label = "$displayName / $modelId"
        val primary = resolveModel(modelId)
        val combinedPrompt = buildString {
            if (request.systemInstruction.isNotBlank()) {
                appendLine("System: ${request.systemInstruction}")
                appendLine()
            }
            for ((role, text) in request.historyTurns.takeLast(6)) {
                appendLine("${role.uppercase()}: $text")
            }
            appendLine("USER: ${request.prompt}")
        }

        try {
            val bitmap = request.imageBitmap
            if (bitmap != null) {
                val out = runWithFallback(primary, liteModel) { model ->
                    val response = model.generateContent(
                        content {
                            image(bitmap)
                            text(combinedPrompt)
                        },
                    )
                    response.text.orEmpty()
                }
                if (out.isBlank()) {
                    emit(AIStreamEvent.Failed("Model returned an empty response.", label))
                } else {
                    emit(AIStreamEvent.Completed(out, label, (out.length / 4).coerceAtLeast(1)))
                }
            } else {
                val finalStr = runWithFallback(primary, liteModel) { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(combinedPrompt).collect { chunk ->
                        val part = chunk.text.orEmpty()
                        if (part.isNotEmpty()) {
                            accumulated.append(part)
                            emit(AIStreamEvent.Chunk(accumulated.toString(), label))
                        }
                    }
                    accumulated.toString()
                }
                if (finalStr.isBlank()) {
                    emit(AIStreamEvent.Failed("Model returned an empty stream.", label))
                } else {
                    emit(AIStreamEvent.Completed(finalStr, label, (finalStr.length / 4).coerceAtLeast(1)))
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Firebase AI timed out after failover", e)
            emit(AIStreamEvent.Failed("Request timed out. Please try again.", label))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI error", e)
            val safeMsg = KeystoreCryptoVault.redactSensitiveText(e.localizedMessage ?: "Firebase AI error")
            emit(AIStreamEvent.Failed(safeMsg, label))
        }
    }
}

/**
 * Provider-agnostic OpenAI-compatible REST adapter (supports OpenAI, Groq, Together, OpenRouter,
 * or user's self-hosted Cloudflare Worker proxy). Credentials read from Android Keystore vault.
 */
class OpenAiCompatibleAIProvider(
    private val vault: KeystoreCryptoVault,
    private val settingsRepository: SettingsRepository,
    private val okHttpClient: OkHttpClient = NetworkSecurityUtils.createOkHttpClient(),
) : AIProvider {
    override val providerId: String = "openai_byok"
    override val displayName: String = "Custom / OpenAI-Compatible (BYOK)"
    override val isLocal: Boolean = false
    override val requiresInternet: Boolean = true
    override val supportedModels: List<AIModelSpec> = listOf(
        AIModelSpec(
            id = "gpt-4o-mini",
            displayName = "BYOK Chat Model (Configurable ID)",
            providerId = providerId,
            isLocal = false,
            supportsVision = false,
            supportsStreaming = false,
            costNotice = "Cloud · Uses your own Keystore-stored API key",
        ),
    )

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun checkHealth(): AIProviderHealth {
        val hasKey = vault.hasSecret(SECRET_API_KEY_ID)
        val url = settingsRepository.settings.first().customOpenAiBaseUrl
        val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(url, allowPrivateLanForSelfHosted = true)
        return AIProviderHealth(
            providerId = providerId,
            displayName = displayName,
            isAvailable = hasKey && urlCheck is UrlValidationResult.Valid,
            requiresInternet = true,
            statusDetail = when {
                !hasKey -> "No API key stored in Keystore vault"
                urlCheck is UrlValidationResult.Rejected -> urlCheck.reason
                else -> "Configured ($url)"
            },
        )
    }

    override fun streamGenerate(request: AIRequest): Flow<AIStreamEvent> = flow {
        val settings = settingsRepository.settings.first()
        val apiKey = vault.readSecret(SECRET_API_KEY_ID)
        val modelId = request.preferredModelId?.takeIf { it.isNotBlank() } ?: "gpt-4o-mini"
        val label = "$displayName / $modelId"

        if (apiKey.isNullOrBlank()) {
            emit(AIStreamEvent.Failed("Add an API key in AI Settings first (stored in Android Keystore).", label))
            return@flow
        }

        val validated = NetworkSecurityUtils.validatePublicHttpsUrl(
            settings.customOpenAiBaseUrl.trimEnd('/') + "/chat/completions",
            allowPrivateLanForSelfHosted = true,
        )
        val endpoint = when (validated) {
            is UrlValidationResult.Valid -> validated.normalizedUrl
            is UrlValidationResult.Rejected -> {
                emit(AIStreamEvent.Failed(validated.reason, label))
                return@flow
            }
        }

        try {
            val payload = buildJsonObject {
                put("model", modelId)
                put(
                    "messages",
                    buildJsonArray {
                        if (request.systemInstruction.isNotBlank()) {
                            add(
                                buildJsonObject {
                                    put("role", "system")
                                    put("content", request.systemInstruction)
                                },
                            )
                        }
                        for ((r, txt) in request.historyTurns.takeLast(6)) {
                            add(
                                buildJsonObject {
                                    put("role", if (r == "model") "assistant" else r)
                                    put("content", txt)
                                },
                            )
                        }
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put("content", request.prompt)
                            },
                        )
                    },
                )
            }

            val httpReq = Request.Builder()
                .url(endpoint)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val responseText = withTimeout(45_000L) {
                okHttpClient.newCall(httpReq).execute().use { resp ->
                    val bodyStr = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("HTTP ${resp.code}: ${KeystoreCryptoVault.redactSensitiveText(bodyStr.take(200))}")
                    }
                    val root = json.parseToJsonElement(bodyStr).jsonObject
                    val choices = root["choices"]?.jsonArray
                    choices?.firstOrNull()?.jsonObject
                        ?.get("message")?.jsonObject
                        ?.get("content")?.jsonPrimitive?.content
                        ?: throw IllegalStateException("Empty response payload from endpoint.")
                }
            }
            emit(AIStreamEvent.Completed(responseText, label, (responseText.length / 4).coerceAtLeast(1)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "BYOK request failed", e)
            emit(AIStreamEvent.Failed(KeystoreCryptoVault.redactSensitiveText(e.localizedMessage ?: "Request failed"), label))
        }
    }

    companion object {
        const val SECRET_API_KEY_ID = "ai_byok_api_key"
    }
}
