package com.akari.reader.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionPermission
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.GlossaryEntryEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.concurrent.TimeUnit

private const val TAG = "AiProviderRouter"

object GlossaryPromptBuilder {
    fun buildTranslationPrompt(
        sourceText: String,
        targetLanguageLabel: String,
        style: TranslationStyle,
        glossary: List<GlossaryEntryEntity>
    ): String {
        val relevantTerms = glossary.filter {
            sourceText.contains(it.sourceTerm, ignoreCase = true)
        }.take(20)

        val glossaryBlock = if (relevantTerms.isEmpty()) {
            ""
        } else {
            val rules = relevantTerms.joinToString("\n") {
                "- \"${it.sourceTerm}\" -> \"${it.targetTerm}\"" +
                    if (it.notes.isNotBlank()) " (${it.notes})" else ""
            }
            "\nMandatory Glossary:\n$rules\n"
        }

        return """
            You are AKARI's literary and manga translation engine.
            Detect the source language automatically and translate into $targetLanguageLabel.
            Style directive: ${style.promptDirective}.
            $glossaryBlock
            Preserve paragraph breaks and character voice. Output the translation clearly without unnecessary preamble.

            Source text:
            $sourceText
        """.trimIndent()
    }
}

class AiProviderRouter(
    private val dao: AkariDao,
    private val credentialStore: SecureCredentialStore
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val flashModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val flashLiteModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite")
    }

    private val extensionSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "id" to Schema.string(description = "Unique reverse-domain extension id such as source.custom.example"),
                "name" to Schema.string(description = "Human-readable extension display name"),
                "version" to Schema.string(description = "Semantic version such as 1.0.0"),
                "author" to Schema.string(description = "Author name"),
                "description" to Schema.string(description = "Short description of what catalog this source accesses"),
                "mediaTypes" to Schema.array(
                    items = Schema.enumeration(listOf("MANGA", "NOVEL", "ANIME")),
                    description = "Supported media categories"
                ),
                "baseUrl" to Schema.string(description = "HTTPS base URL for the source"),
                "searchPath" to Schema.string(description = "Search path template with {query}"),
                "permissions" to Schema.array(
                    items = Schema.enumeration(
                        listOf("NETWORK_HTTPS", "READ_LOCAL_DOCUMENT", "AI_TRANSLATION_BRIDGE")
                    ),
                    description = "Minimal required permissions"
                )
            )
        )
    }

    private val extensionAuthorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = extensionSchema
            }
        )
    }

    private suspend fun activeProvider(): AiProviderEntity {
        return dao.getActiveAiProvider() ?: AiProviderEntity(
            id = "builtin_firebase_flash",
            displayName = "AKARI Built-in Gemini (Firebase AI)",
            providerType = AiProviderType.FIREBASE_AI_BUILTIN,
            modelName = "gemini-3.8-flash",
            baseUrl = "Firebase AI Logic (App Check)",
            timeoutSeconds = 60,
            isActive = true,
            isBuiltIn = true
        )
    }

    private fun firebaseModelFor(provider: AiProviderEntity) =
        if (provider.modelName.contains("lite", ignoreCase = true)) flashLiteModel else flashModel

    fun streamChatOrTranslation(prompt: String): Flow<String> = flow {
        val provider = activeProvider()
        val timeoutMs = provider.timeoutSeconds.coerceIn(30, 60) * 1000L

        when (provider.providerType) {
            AiProviderType.FIREBASE_AI_BUILTIN -> {
                val model = firebaseModelFor(provider)
                val acc = StringBuilder()
                withTimeout(timeoutMs) {
                    model.generateContentStream(prompt).collect { chunk ->
                        val part = chunk.text.orEmpty()
                        if (part.isNotEmpty()) {
                            acc.append(part)
                            emit(acc.toString())
                        }
                    }
                }
                if (acc.isBlank()) {
                    throw IllegalStateException("Firebase AI returned an empty response.")
                }
            }

            AiProviderType.CUSTOM_GEMINI, AiProviderType.CUSTOM_OPENAI -> {
                val text = generateUnaryCustom(provider, prompt, timeoutMs)
                emit(text)
            }
        }
    }

    suspend fun translateMangaPage(
        bitmap: Bitmap,
        targetLanguageLabel: String,
        style: TranslationStyle
    ): String {
        val provider = activeProvider()
        val timeoutMs = provider.timeoutSeconds.coerceIn(30, 60) * 1000L
        val glossary = dao.getGlossarySnapshot()
        val glossaryHint = if (glossary.isNotEmpty()) {
            "Apply these glossary terms when seen: " + glossary.take(15).joinToString("; ") {
                "${it.sourceTerm}=${it.targetTerm}"
            }
        } else ""

        val promptText = """
            Read all speech bubbles, captions, and sound effects in this manga page in reading order.
            Translate them into $targetLanguageLabel using a ${style.promptDirective} style.
            $glossaryHint
            Format as numbered lines: [Bubble #] Original -> Translation.
        """.trimIndent()

        return when (provider.providerType) {
            AiProviderType.FIREBASE_AI_BUILTIN -> {
                val model = firebaseModelFor(provider)
                withTimeout(timeoutMs) {
                    val response = model.generateContent(
                        content {
                            image(bitmap)
                            text(promptText)
                        }
                    )
                    response.text?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Empty OCR response from Gemini.")
                }
            }

            AiProviderType.CUSTOM_GEMINI -> {
                translateMangaWithCustomGemini(provider, bitmap, promptText, timeoutMs)
            }

            AiProviderType.CUSTOM_OPENAI -> {
                translateMangaWithCustomOpenAi(provider, bitmap, promptText, timeoutMs)
            }
        }
    }

    suspend fun generateStructuredExtensionManifest(goalPrompt: String): String {
        val provider = activeProvider()
        val timeoutMs = provider.timeoutSeconds.coerceIn(30, 60) * 1000L

        return when (provider.providerType) {
            AiProviderType.FIREBASE_AI_BUILTIN -> {
                val response = withTimeout(timeoutMs) {
                    extensionAuthorModel.generateContent(
                        "Create a safe, read-only declarative AKARI extension manifest (HTTPS only, no scripts or dynamic code) for: $goalPrompt"
                    )
                }
                val raw = response.text ?: throw IllegalStateException("Model returned empty schema JSON.")
                val obj = JSONObject(raw)
                val mediaTypes = obj.optJSONArray("mediaTypes")?.let { arr ->
                    (0 until arr.length()).mapNotNull { idx ->
                        runCatching { MediaType.valueOf(arr.getString(idx)) }.getOrNull()
                    }
                }.orEmpty().ifEmpty { listOf(MediaType.MANGA) }
                val perms = obj.optJSONArray("permissions")?.let { arr ->
                    (0 until arr.length()).mapNotNull { idx ->
                        runCatching { ExtensionPermission.valueOf(arr.getString(idx)) }.getOrNull()
                    }
                }.orEmpty().ifEmpty { listOf(ExtensionPermission.NETWORK_HTTPS) }

                val manifest = ExtensionManifest(
                    id = obj.optString("id", "source.akari.custom"),
                    name = obj.optString("name", "Custom Source"),
                    version = obj.optString("version", "1.0.0"),
                    author = obj.optString("author", "AKARI Author"),
                    description = obj.optString("description", goalPrompt),
                    mediaTypes = mediaTypes,
                    baseUrl = obj.optString("baseUrl", "https://example.org"),
                    searchPath = obj.optString("searchPath", "/search?q={query}"),
                    permissions = perms,
                    isAiGenerated = true
                )
                json.encodeToString(manifest)
            }

            AiProviderType.CUSTOM_GEMINI, AiProviderType.CUSTOM_OPENAI -> {
                val prompt = """
                    Return ONLY raw JSON matching:
                    {"id":"source.custom.name","name":"...","version":"1.0.0","author":"AKARI","description":"...","mediaTypes":["MANGA"],"baseUrl":"https://...","searchPath":"/search?q={query}","permissions":["NETWORK_HTTPS"],"isAiGenerated":true}
                    Request: $goalPrompt
                """.trimIndent()
                generateUnaryCustom(provider, prompt, timeoutMs)
            }
        }
    }

    suspend fun testProviderConnection(provider: AiProviderEntity): Result<String> {
        return try {
            val timeoutMs = provider.timeoutSeconds.coerceIn(30, 60) * 1000L
            when (provider.providerType) {
                AiProviderType.FIREBASE_AI_BUILTIN -> {
                    val response = withTimeout(timeoutMs) {
                        firebaseModelFor(provider).generateContent("Reply with 'AKARI Gemini Connected' in 3 words.")
                    }
                    Result.success(response.text?.trim().orEmpty().ifBlank { "Connected" })
                }
                AiProviderType.CUSTOM_GEMINI, AiProviderType.CUSTOM_OPENAI -> {
                    val text = generateUnaryCustom(
                        provider,
                        "Reply with 'Connected' in one word.",
                        timeoutMs
                    )
                    Result.success(text.trim())
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Connection test timed out", e)
            Result.failure(IllegalStateException("Connection timed out after ${provider.timeoutSeconds}s."))
        } catch (e: Exception) {
            Log.e(TAG, "Connection test failed", e)
            Result.failure(e)
        }
    }

    private suspend fun generateUnaryCustom(
        provider: AiProviderEntity,
        prompt: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")

            when (provider.providerType) {
                AiProviderType.CUSTOM_GEMINI -> {
                    val base = provider.baseUrl.trimEnd('/')
                        .ifBlank { "https://generativelanguage.googleapis.com/v1beta" }
                    if (!base.startsWith("https://")) {
                        throw IllegalArgumentException("Custom endpoint must use HTTPS.")
                    }
                    val url = "$base/models/${provider.modelName}:generateContent"
                    val bodyJson = JSONObject().apply {
                        put("contents", JSONArray().put(
                            JSONObject().put("parts", JSONArray().put(
                                JSONObject().put("text", prompt)
                            ))
                        ))
                    }
                    val req = Request.Builder()
                        .url(url)
                        .header("x-goog-api-key", apiKey)
                        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) error("Custom Gemini HTTP ${resp.code}: ${body.take(180)}")
                        JSONObject(body)
                            .getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                    }
                }

                AiProviderType.CUSTOM_OPENAI -> {
                    val base = provider.baseUrl.trimEnd('/')
                        .ifBlank { "https://api.openai.com/v1" }
                    if (!base.startsWith("https://")) {
                        throw IllegalArgumentException("Custom endpoint must use HTTPS.")
                    }
                    val url = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
                    val bodyJson = JSONObject().apply {
                        put("model", provider.modelName)
                        put("messages", JSONArray().put(
                            JSONObject().apply {
                                put("role", "user")
                                put("content", prompt)
                            }
                        ))
                    }
                    val req = Request.Builder()
                        .url(url)
                        .header("Authorization", "Bearer $apiKey")
                        .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) error("Custom OpenAI HTTP ${resp.code}: ${body.take(180)}")
                        JSONObject(body)
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")
                    }
                }

                AiProviderType.FIREBASE_AI_BUILTIN -> error("Handled by Firebase AI Logic")
            }
        }
    }

    private suspend fun translateMangaWithCustomGemini(
        provider: AiProviderEntity,
        bitmap: Bitmap,
        promptText: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved for ${provider.displayName}.")
            val base = provider.baseUrl.trimEnd('/')
                .ifBlank { "https://generativelanguage.googleapis.com/v1beta" }
            val b64 = bitmapToBase64Jpeg(bitmap)
            val parts = JSONArray()
                .put(JSONObject().put("text", promptText))
                .put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", b64)
                        }
                    )
                )
            val bodyJson = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", parts)))
            val req = Request.Builder()
                .url("$base/models/${provider.modelName}:generateContent")
                .header("x-goog-api-key", apiKey)
                .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Custom Gemini Vision HTTP ${resp.code}")
                JSONObject(body)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        }
    }

    private suspend fun translateMangaWithCustomOpenAi(
        provider: AiProviderEntity,
        bitmap: Bitmap,
        promptText: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved for ${provider.displayName}.")
            val base = provider.baseUrl.trimEnd('/').ifBlank { "https://api.openai.com/v1" }
            val url = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
            val b64 = bitmapToBase64Jpeg(bitmap)
            val contentArr = JSONArray()
                .put(JSONObject().put("type", "text").put("text", promptText))
                .put(
                    JSONObject().put("type", "image_url").put(
                        "image_url",
                        JSONObject().put("url", "data:image/jpeg;base64,$b64")
                    )
                )
            val bodyJson = JSONObject().apply {
                put("model", provider.modelName)
                put(
                    "messages",
                    JSONArray().put(
                        JSONObject().apply {
                            put("role", "user")
                            put("content", contentArr)
                        }
                    )
                )
            }
            val req = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $apiKey")
                .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Custom OpenAI Vision HTTP ${resp.code}")
                JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
            }
        }
    }

    private fun bitmapToBase64Jpeg(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 82, stream)
        return Base64.getEncoder().encodeToString(stream.toByteArray())
    }
}
