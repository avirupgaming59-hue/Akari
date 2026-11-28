package com.akari.reader.data.ai

import android.graphics.Bitmap
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionPermission
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.TranslationMemoryEntity
import com.akari.reader.domain.OcrServiceContract
import com.akari.reader.domain.TranslationServiceContract
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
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
import java.security.MessageDigest
import java.util.Base64

interface AiProvider {
    val type: AiProviderType
    fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String>
    suspend fun generateVisionText(provider: AiProviderEntity, bitmap: Bitmap, prompt: String, timeoutMs: Long): String
    suspend fun generateExtensionJson(provider: AiProviderEntity, goalPrompt: String, timeoutMs: Long): String
    suspend fun testConnection(provider: AiProviderEntity, timeoutMs: Long): String
}

class FirebaseAiProvider : AiProvider {
    override val type: AiProviderType = AiProviderType.FIREBASE_AI_BUILTIN

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    private val flashModel by lazy { Firebase.ai.generativeModel("gemini-3.8-flash") }
    private val flashLiteModel by lazy { Firebase.ai.generativeModel("gemini-3.5-flash-lite") }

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

    private fun modelFor(provider: AiProviderEntity) =
        if (provider.modelName.contains("lite", ignoreCase = true)) flashLiteModel else flashModel

    override fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String> = flow {
        val model = modelFor(provider)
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

    override suspend fun generateVisionText(
        provider: AiProviderEntity,
        bitmap: Bitmap,
        prompt: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        val response = modelFor(provider).generateContent(
            content {
                image(bitmap)
                text(prompt)
            }
        )
        response.text?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Empty OCR response from Gemini.")
    }

    override suspend fun generateExtensionJson(
        provider: AiProviderEntity,
        goalPrompt: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        val response = extensionAuthorModel.generateContent(
            "Create a safe, read-only declarative AKARI extension manifest (HTTPS only, no scripts or dynamic code) for: $goalPrompt"
        )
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

    override suspend fun testConnection(provider: AiProviderEntity, timeoutMs: Long): String = withTimeout(timeoutMs) {
        val response = modelFor(provider).generateContent("Reply with 'AKARI Gemini Connected' in 3 words.")
        response.text?.trim().orEmpty().ifBlank { "Connected" }
    }
}

class GeminiProvider(
    private val httpClient: OkHttpClient,
    private val credentialStore: SecureCredentialStore
) : AiProvider {
    override val type: AiProviderType = AiProviderType.CUSTOM_GEMINI

    override fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String> = flow {
        emit(generateUnary(provider, prompt, timeoutMs))
    }

    override suspend fun generateVisionText(
        provider: AiProviderEntity,
        bitmap: Bitmap,
        prompt: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")
            val base = provider.baseUrl.trimEnd('/').ifBlank { "https://generativelanguage.googleapis.com/v1beta" }
            if (!base.startsWith("https://")) throw IllegalArgumentException("Custom endpoint must use HTTPS.")
            val b64 = bitmapToBase64Jpeg(bitmap)
            val parts = JSONArray()
                .put(JSONObject().put("text", prompt))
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

    override suspend fun generateExtensionJson(provider: AiProviderEntity, goalPrompt: String, timeoutMs: Long): String {
        val prompt = """
            Return ONLY raw JSON matching:
            {"id":"source.custom.name","name":"...","version":"1.0.0","author":"AKARI","description":"...","mediaTypes":["MANGA"],"baseUrl":"https://...","searchPath":"/search?q={query}","permissions":["NETWORK_HTTPS"],"isAiGenerated":true}
            Request: $goalPrompt
        """.trimIndent()
        return generateUnary(provider, prompt, timeoutMs)
    }

    override suspend fun testConnection(provider: AiProviderEntity, timeoutMs: Long): String {
        return generateUnary(provider, "Reply with 'Connected' in one word.", timeoutMs).trim()
    }

    private suspend fun generateUnary(provider: AiProviderEntity, prompt: String, timeoutMs: Long): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")
            val base = provider.baseUrl.trimEnd('/').ifBlank { "https://generativelanguage.googleapis.com/v1beta" }
            if (!base.startsWith("https://")) throw IllegalArgumentException("Custom endpoint must use HTTPS.")
            val bodyJson = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
            }
            val req = Request.Builder()
                .url("$base/models/${provider.modelName}:generateContent")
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
    }
}

class CustomApiProvider(
    private val httpClient: OkHttpClient,
    private val credentialStore: SecureCredentialStore
) : AiProvider {
    override val type: AiProviderType = AiProviderType.CUSTOM_OPENAI

    override fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String> = flow {
        emit(generateUnary(provider, prompt, timeoutMs))
    }

    override suspend fun generateVisionText(
        provider: AiProviderEntity,
        bitmap: Bitmap,
        prompt: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")
            val base = provider.baseUrl.trimEnd('/').ifBlank { "https://api.openai.com/v1" }
            if (!base.startsWith("https://")) throw IllegalArgumentException("Custom endpoint must use HTTPS.")
            val url = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
            val b64 = bitmapToBase64Jpeg(bitmap)
            val contentArr = JSONArray()
                .put(JSONObject().put("type", "text").put("text", prompt))
                .put(
                    JSONObject().put("type", "image_url").put(
                        "image_url",
                        JSONObject().put("url", "data:image/jpeg;base64,$b64")
                    )
                )
            val bodyJson = JSONObject().apply {
                put("model", provider.modelName)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", contentArr)
                }))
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

    override suspend fun generateExtensionJson(provider: AiProviderEntity, goalPrompt: String, timeoutMs: Long): String {
        val prompt = """
            Return ONLY raw JSON matching:
            {"id":"source.custom.name","name":"...","version":"1.0.0","author":"AKARI","description":"...","mediaTypes":["MANGA"],"baseUrl":"https://...","searchPath":"/search?q={query}","permissions":["NETWORK_HTTPS"],"isAiGenerated":true}
            Request: $goalPrompt
        """.trimIndent()
        return generateUnary(provider, prompt, timeoutMs)
    }

    override suspend fun testConnection(provider: AiProviderEntity, timeoutMs: Long): String {
        return generateUnary(provider, "Reply with 'Connected' in one word.", timeoutMs).trim()
    }

    private suspend fun generateUnary(provider: AiProviderEntity, prompt: String, timeoutMs: Long): String = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            val apiKey = credentialStore.getApiKey(provider.id)
                ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")
            val base = provider.baseUrl.trimEnd('/').ifBlank { "https://api.openai.com/v1" }
            if (!base.startsWith("https://")) throw IllegalArgumentException("Custom endpoint must use HTTPS.")
            val url = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
            val bodyJson = JSONObject().apply {
                put("model", provider.modelName)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                }))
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
    }
}

class AiProviderRegistry(
    firebaseProvider: FirebaseAiProvider,
    geminiProvider: GeminiProvider,
    customApiProvider: CustomApiProvider
) {
    private val map: Map<AiProviderType, AiProvider> = mapOf(
        AiProviderType.FIREBASE_AI_BUILTIN to firebaseProvider,
        AiProviderType.CUSTOM_GEMINI to geminiProvider,
        AiProviderType.CUSTOM_OPENAI to customApiProvider
    )

    fun resolve(type: AiProviderType): AiProvider = map.getValue(type)
}

class AiModelRepository(private val dao: AkariDao) {
    suspend fun activeProvider(): AiProviderEntity {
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

    fun recommendedModelsFor(type: AiProviderType): List<String> = when (type) {
        AiProviderType.FIREBASE_AI_BUILTIN -> listOf("gemini-3.8-flash", "gemini-3.5-flash-lite")
        AiProviderType.CUSTOM_GEMINI -> listOf("gemini-3.8-flash", "gemini-2.5-pro", "gemini-2.5-flash")
        AiProviderType.CUSTOM_OPENAI -> listOf("gpt-4o-mini", "gpt-4.1-mini", "deepseek-chat")
    }
}

class TranslationService(
    private val dao: AkariDao,
    private val modelRepository: AiModelRepository,
    private val registry: AiProviderRegistry
) : TranslationServiceContract {

    override fun translateText(
        sourceText: String,
        targetLanguageCode: String,
        targetLanguageLabel: String,
        style: TranslationStyle
    ): Flow<String> = flow {
        val hash = hashText(sourceText)
        val cached = dao.findTranslationMemory(hash, targetLanguageCode, style.name)
        if (cached != null) {
            emit(cached.translatedText)
            return@flow
        }

        val glossary = dao.getGlossarySnapshot()
        val prompt = GlossaryPromptBuilder.buildTranslationPrompt(
            sourceText = sourceText,
            targetLanguageLabel = targetLanguageLabel,
            style = style,
            glossary = glossary
        )
        val providerEntity = modelRepository.activeProvider()
        val timeoutMs = providerEntity.timeoutSeconds.coerceIn(30, 60) * 1000L
        var finalOutput = ""
        registry.resolve(providerEntity.providerType)
            .streamText(providerEntity, prompt, timeoutMs)
            .collect { acc ->
                finalOutput = acc
                emit(acc)
            }
        if (finalOutput.isNotBlank()) {
            dao.upsertTranslationMemory(
                TranslationMemoryEntity(
                    sourceHash = hash,
                    sourceText = sourceText.take(1200),
                    translatedText = finalOutput,
                    targetLanguage = targetLanguageCode,
                    style = style.name,
                    providerId = providerEntity.id
                )
            )
        }
    }

    override suspend fun lookupCachedTranslation(
        sourceText: String,
        targetLanguageCode: String,
        style: TranslationStyle
    ): String? {
        return dao.findTranslationMemory(hashText(sourceText), targetLanguageCode, style.name)?.translatedText
    }

    companion object {
        fun hashText(text: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(text.trim().toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}

class OcrService(
    private val dao: AkariDao,
    private val modelRepository: AiModelRepository,
    private val registry: AiProviderRegistry
) : OcrServiceContract {

    override suspend fun recognizeAndTranslatePage(
        bitmap: Bitmap,
        targetLanguageLabel: String,
        style: TranslationStyle
    ): String {
        val provider = modelRepository.activeProvider()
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
        return registry.resolve(provider.providerType)
            .generateVisionText(provider, bitmap, promptText, timeoutMs)
    }
}

class AiAssistantService(
    private val modelRepository: AiModelRepository,
    private val registry: AiProviderRegistry
) {
    fun ask(prompt: String): Flow<String> = flow {
        val provider = modelRepository.activeProvider()
        val timeoutMs = provider.timeoutSeconds.coerceIn(30, 60) * 1000L
        registry.resolve(provider.providerType)
            .streamText(provider, prompt, timeoutMs)
            .collect { emit(it) }
    }
}

private fun bitmapToBase64Jpeg(bitmap: Bitmap): String {
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 82, stream)
    return Base64.getEncoder().encodeToString(stream.toByteArray())
}
