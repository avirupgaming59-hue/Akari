package com.akari.reader.data.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.akari.reader.core.model.AiChatAttachment
import com.akari.reader.core.model.AiConversationTurn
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
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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
import okio.BufferedSource
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object AiSecretSanitizer {
    private val keyRegex = Regex("""(AIza[0-9A-Za-z\-_]{12,}|sk-[0-9A-Za-z\-_]{10,}|Bearer\s+[0-9A-Za-z\-_.]{8,})""")

    fun redact(text: String, explicitSecret: String? = null): String {
        var cleaned = text
        if (!explicitSecret.isNullOrBlank()) {
            cleaned = cleaned.replace(explicitSecret, "[REDACTED]")
        }
        return keyRegex.replace(cleaned) { match ->
            if (match.value.startsWith("Bearer ", ignoreCase = true)) "Bearer [REDACTED]" else "[REDACTED]"
        }
    }

    fun formatHttpError(providerLabel: String, statusCode: Int, rawBody: String, apiKey: String? = null): String {
        val safeBody = redact(rawBody, apiKey).take(160)
        return when (statusCode) {
            401, 403 -> "$providerLabel rejected authorization (HTTP $statusCode). Check your API key or permissions."
            404 -> "$providerLabel model or endpoint not found (HTTP 404). Check the model ID and base URL."
            429 -> "$providerLabel rate limit reached (HTTP 429). Please retry in a moment."
            in 500..599 -> "$providerLabel service temporarily unavailable (HTTP $statusCode)."
            else -> "$providerLabel HTTP $statusCode${if (safeBody.isNotBlank()) ": $safeBody" else ""}"
        }
    }
}

object AiConversationContextLimiter {
    const val MAX_HISTORY_TURNS = 16
    const val MAX_HISTORY_CHARS = 24_000

    fun boundedTurns(history: List<AiConversationTurn>): List<AiConversationTurn> {
        if (history.isEmpty()) return emptyList()
        val tail = history.takeLast(MAX_HISTORY_TURNS)
        val kept = mutableListOf<AiConversationTurn>()
        var charCount = 0
        for (turn in tail.asReversed()) {
            val len = turn.text.length + (turn.attachmentName?.length ?: 0)
            if (kept.isNotEmpty() && charCount + len > MAX_HISTORY_CHARS) break
            kept.add(turn)
            charCount += len
        }
        return kept.asReversed()
    }
}

interface AiProvider {
    val type: AiProviderType
    fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String>
    fun streamConversation(
        provider: AiProviderEntity,
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment?,
        systemInstruction: String,
        timeoutMs: Long
    ): Flow<String> = streamText(
        provider = provider,
        prompt = buildFallbackConversationPrompt(systemInstruction, history, userPrompt, attachment),
        timeoutMs = timeoutMs
    )
    suspend fun generateVisionText(provider: AiProviderEntity, bitmap: Bitmap, prompt: String, timeoutMs: Long): String
    suspend fun generateExtensionJson(provider: AiProviderEntity, goalPrompt: String, timeoutMs: Long): String
    suspend fun testConnection(provider: AiProviderEntity, timeoutMs: Long): String
}

private fun buildFallbackConversationPrompt(
    systemInstruction: String,
    history: List<AiConversationTurn>,
    userPrompt: String,
    attachment: AiChatAttachment?
): String = buildString {
    if (systemInstruction.isNotBlank()) {
        append(systemInstruction).append("\n\n")
    }
    AiConversationContextLimiter.boundedTurns(history).forEach { turn ->
        append(if (turn.isUser) "User: " else "Assistant: ")
        if (!turn.attachmentName.isNullOrBlank()) {
            append("[Attachment: ").append(turn.attachmentName).append("] ")
        }
        append(turn.text).append('\n')
    }
    if (attachment != null && !attachment.textExcerpt.isNullOrBlank()) {
        append("\n[User Attached File: ").append(attachment.name).append("]\n")
        append(attachment.textExcerpt).append("\n\n")
    }
    append("User: ").append(userPrompt)
}

class FirebaseAiProvider : AiProvider {
    override val type: AiProviderType = AiProviderType.FIREBASE_AI_BUILTIN

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val modelCache = ConcurrentHashMap<String, GenerativeModel>()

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

    private fun resolveModelName(provider: AiProviderEntity): String {
        val clean = provider.modelName.trim()
        return clean.ifBlank { "gemini-3.8-flash" }
    }

    private fun modelFor(provider: AiProviderEntity): GenerativeModel {
        val modelName = resolveModelName(provider)
        return modelCache.getOrPut(modelName) {
            Firebase.ai.generativeModel(modelName = modelName)
        }
    }

    private fun extensionAuthorModelFor(provider: AiProviderEntity): GenerativeModel {
        val modelName = resolveModelName(provider)
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = extensionSchema
            }
        )
    }

    override fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String> = flow {
        val model = modelFor(provider)
        val acc = StringBuilder()
        withTimeout(timeoutMs) {
            model.generateContentStream(prompt).collect { chunk ->
                currentCoroutineContext().ensureActive()
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    acc.append(part)
                    emit(acc.toString())
                }
            }
        }
        if (acc.isBlank()) {
            throw IllegalStateException("Firebase AI (${resolveModelName(provider)}) returned an empty response.")
        }
    }

    override fun streamConversation(
        provider: AiProviderEntity,
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment?,
        systemInstruction: String,
        timeoutMs: Long
    ): Flow<String> = flow {
        val model = modelFor(provider)
        val bounded = AiConversationContextLimiter.boundedTurns(history)
        val chatHistory = mutableListOf<Content>()
        if (systemInstruction.isNotBlank()) {
            chatHistory += content(role = "user") { text("System instructions: $systemInstruction") }
            chatHistory += content(role = "model") { text("Understood. Ready to help.") }
        }
        bounded.forEach { turn ->
            chatHistory += content(role = if (turn.isUser) "user" else "model") {
                val prefix = if (!turn.attachmentName.isNullOrBlank()) "[Attachment: ${turn.attachmentName}]\n" else ""
                text(prefix + turn.text)
            }
        }
        val userContent = content(role = "user") {
            if (attachment?.imageBase64 != null) {
                decodeBase64Bitmap(attachment.imageBase64)?.let { image(it) }
            }
            val textBlock = buildString {
                if (attachment?.textExcerpt != null) {
                    append("[User attached file: ").append(attachment.name).append("]\n")
                    append(attachment.textExcerpt).append("\n\n")
                }
                append(userPrompt)
            }
            text(textBlock)
        }
        val chat = model.startChat(history = chatHistory)
        val acc = StringBuilder()
        withTimeout(timeoutMs) {
            chat.sendMessageStream(userContent).collect { chunk ->
                currentCoroutineContext().ensureActive()
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    acc.append(part)
                    emit(acc.toString())
                }
            }
        }
        if (acc.isBlank()) {
            throw IllegalStateException("Firebase AI (${resolveModelName(provider)}) returned an empty response.")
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
            ?: throw IllegalStateException("Empty OCR response from ${resolveModelName(provider)}.")
    }

    override suspend fun generateExtensionJson(
        provider: AiProviderEntity,
        goalPrompt: String,
        timeoutMs: Long
    ): String = withTimeout(timeoutMs) {
        val response = extensionAuthorModelFor(provider).generateContent(
            "Create a safe, read-only declarative AKARI extension manifest (HTTPS only, no scripts or dynamic code) for: $goalPrompt"
        )
        val raw = response.text ?: throw IllegalStateException("Model returned empty schema JSON.")
        normalizeExtensionJson(raw, goalPrompt, json)
    }

    override suspend fun testConnection(provider: AiProviderEntity, timeoutMs: Long): String = withTimeout(timeoutMs) {
        val response = modelFor(provider).generateContent("Reply with 'AKARI Connected' in 2 words.")
        response.text?.trim().orEmpty().ifBlank { "Connected (${resolveModelName(provider)})" }
    }
}

class GeminiProvider(
    private val httpClient: OkHttpClient,
    private val credentialStore: SecureCredentialStore
) : AiProvider {
    override val type: AiProviderType = AiProviderType.CUSTOM_GEMINI

    override fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String> =
        streamConversation(
            provider = provider,
            history = emptyList(),
            userPrompt = prompt,
            attachment = null,
            systemInstruction = "",
            timeoutMs = timeoutMs
        )

    override fun streamConversation(
        provider: AiProviderEntity,
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment?,
        systemInstruction: String,
        timeoutMs: Long
    ): Flow<String> = flow {
        val apiKey = credentialStore.getApiKey(provider.id)
            ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")
        val base = validatedBaseUrl(provider.baseUrl, "https://generativelanguage.googleapis.com/v1beta")
        val model = provider.modelName.trim().ifBlank { "gemini-3.8-flash" }
        val bodyJson = buildGeminiRequestBody(history, userPrompt, attachment, systemInstruction)
        val client = clientWithTimeout(httpClient, timeoutMs)

        // Try real SSE endpoint first; fall back cleanly if endpoint only accepts unary generateContent.
        val sseUrl = "$base/models/$model:streamGenerateContent?alt=sse"
        val sseReq = Request.Builder()
            .url(sseUrl)
            .header("x-goog-api-key", apiKey)
            .header("Accept", "text/event-stream")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        var emittedAny = false
        var shouldFallbackUnary = false
        withContext(Dispatchers.IO) {
            client.newCall(sseReq).execute().use { resp ->
                val contentType = resp.header("Content-Type").orEmpty()
                if (!resp.isSuccessful) {
                    val errBody = resp.body?.string().orEmpty()
                    if (resp.code == 404 || resp.code == 405 || resp.code == 501) {
                        shouldFallbackUnary = true
                    } else {
                        throw IllegalStateException(AiSecretSanitizer.formatHttpError("Custom Gemini", resp.code, errBody, apiKey))
                    }
                } else if (!contentType.contains("text/event-stream", ignoreCase = true)) {
                    val unaryBody = resp.body?.string().orEmpty()
                    val text = extractGeminiCandidateText(unaryBody)
                    if (text.isNotBlank()) {
                        emittedAny = true
                        emit(text)
                    } else {
                        shouldFallbackUnary = true
                    }
                } else {
                    val source = resp.body?.source()
                    if (source != null) {
                        val acc = StringBuilder()
                        readSseDataEvents(source) { data ->
                            currentCoroutineContext().ensureActive()
                            val chunkText = extractGeminiCandidateText(data)
                            if (chunkText.isNotEmpty()) {
                                // Handle both incremental chunks and cumulative snapshots safely.
                                if (acc.isNotEmpty() && chunkText.startsWith(acc.toString())) {
                                    acc.clear()
                                    acc.append(chunkText)
                                } else {
                                    acc.append(chunkText)
                                }
                                emittedAny = true
                                emit(acc.toString())
                            }
                        }
                    }
                }
            }
        }
        if (shouldFallbackUnary && !emittedAny) {
            val unary = executeUnaryGemini(client, base, model, apiKey, bodyJson)
            emit(unary)
        } else if (!emittedAny) {
            throw IllegalStateException("Custom Gemini returned an empty response or was filtered by safety policy.")
        }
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
            val base = validatedBaseUrl(provider.baseUrl, "https://generativelanguage.googleapis.com/v1beta")
            val model = provider.modelName.trim().ifBlank { "gemini-3.8-flash" }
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
            executeUnaryGemini(clientWithTimeout(httpClient, timeoutMs), base, model, apiKey, bodyJson)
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
            val base = validatedBaseUrl(provider.baseUrl, "https://generativelanguage.googleapis.com/v1beta")
            val model = provider.modelName.trim().ifBlank { "gemini-3.8-flash" }
            val bodyJson = buildGeminiRequestBody(emptyList(), prompt, null, "")
            executeUnaryGemini(clientWithTimeout(httpClient, timeoutMs), base, model, apiKey, bodyJson)
        }
    }

    private fun executeUnaryGemini(
        client: OkHttpClient,
        base: String,
        model: String,
        apiKey: String,
        bodyJson: JSONObject
    ): String {
        val req = Request.Builder()
            .url("$base/models/$model:generateContent")
            .header("x-goog-api-key", apiKey)
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()
        return client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException(AiSecretSanitizer.formatHttpError("Custom Gemini", resp.code, body, apiKey))
            }
            extractGeminiCandidateText(body).ifBlank {
                throw IllegalStateException("Custom Gemini returned an empty candidate or safety-filtered response.")
            }
        }
    }

    private fun buildGeminiRequestBody(
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment?,
        systemInstruction: String
    ): JSONObject {
        val contents = JSONArray()
        AiConversationContextLimiter.boundedTurns(history).forEach { turn ->
            val role = if (turn.isUser) "user" else "model"
            val text = if (!turn.attachmentName.isNullOrBlank()) {
                "[Attachment: ${turn.attachmentName}]\n${turn.text}"
            } else {
                turn.text
            }
            contents.put(
                JSONObject()
                    .put("role", role)
                    .put("parts", JSONArray().put(JSONObject().put("text", text)))
            )
        }
        val currentParts = JSONArray()
        val combinedUserText = buildString {
            if (!attachment?.textExcerpt.isNullOrBlank()) {
                append("[User attached file: ").append(attachment?.name).append("]\n")
                append(attachment?.textExcerpt).append("\n\n")
            }
            append(userPrompt)
        }
        currentParts.put(JSONObject().put("text", combinedUserText))
        if (!attachment?.imageBase64.isNullOrBlank()) {
            currentParts.put(
                JSONObject().put(
                    "inlineData",
                    JSONObject()
                        .put("mimeType", attachment?.mimeType?.ifBlank { "image/jpeg" } ?: "image/jpeg")
                        .put("data", attachment?.imageBase64)
                )
            )
        }
        contents.put(
            JSONObject()
                .put("role", "user")
                .put("parts", currentParts)
        )
        return JSONObject().apply {
            if (systemInstruction.isNotBlank()) {
                put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                )
            }
            put("contents", contents)
        }
    }

    private fun extractGeminiCandidateText(rawJson: String): String {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return ""
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val first = candidates.optJSONObject(0) ?: return ""
        val content = first.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val partText = parts.optJSONObject(i)?.optString("text", "").orEmpty()
            sb.append(partText)
        }
        return sb.toString()
    }
}

class CustomApiProvider(
    private val httpClient: OkHttpClient,
    private val credentialStore: SecureCredentialStore
) : AiProvider {
    override val type: AiProviderType = AiProviderType.CUSTOM_OPENAI

    override fun streamText(provider: AiProviderEntity, prompt: String, timeoutMs: Long): Flow<String> =
        streamConversation(
            provider = provider,
            history = emptyList(),
            userPrompt = prompt,
            attachment = null,
            systemInstruction = "",
            timeoutMs = timeoutMs
        )

    override fun streamConversation(
        provider: AiProviderEntity,
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment?,
        systemInstruction: String,
        timeoutMs: Long
    ): Flow<String> = flow {
        val apiKey = credentialStore.getApiKey(provider.id)
            ?: throw IllegalStateException("No API key saved in secure storage for ${provider.displayName}.")
        val base = validatedBaseUrl(provider.baseUrl, "https://api.openai.com/v1")
        val url = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
        val client = clientWithTimeout(httpClient, timeoutMs)

        val messages = buildOpenAiMessages(history, userPrompt, attachment, systemInstruction)
        val sseBody = JSONObject().apply {
            put("model", provider.modelName)
            put("stream", true)
            put("messages", messages)
        }
        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $apiKey")
            .header("Accept", "text/event-stream")
            .post(sseBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        var emittedAny = false
        var fallbackUnary = false
        withContext(Dispatchers.IO) {
            client.newCall(req).execute().use { resp ->
                val contentType = resp.header("Content-Type").orEmpty()
                if (!resp.isSuccessful) {
                    val err = resp.body?.string().orEmpty()
                    if (resp.code == 400 && err.contains("stream", ignoreCase = true)) {
                        fallbackUnary = true
                    } else {
                        throw IllegalStateException(AiSecretSanitizer.formatHttpError("Custom OpenAI", resp.code, err, apiKey))
                    }
                } else if (!contentType.contains("text/event-stream", ignoreCase = true)) {
                    val raw = resp.body?.string().orEmpty()
                    val text = extractOpenAiMessageText(raw)
                    if (text.isNotBlank()) {
                        emittedAny = true
                        emit(text)
                    } else {
                        fallbackUnary = true
                    }
                } else {
                    val source = resp.body?.source()
                    if (source != null) {
                        val acc = StringBuilder()
                        readSseDataEvents(source) { data ->
                            currentCoroutineContext().ensureActive()
                            if (data == "[DONE]") return@readSseDataEvents
                            val delta = extractOpenAiDeltaText(data)
                            if (delta.isNotEmpty()) {
                                acc.append(delta)
                                emittedAny = true
                                emit(acc.toString())
                            }
                        }
                    }
                }
            }
        }
        if (fallbackUnary && !emittedAny) {
            val unaryBody = JSONObject().apply {
                put("model", provider.modelName)
                put("messages", messages)
            }
            emit(executeUnaryOpenAi(client, url, apiKey, unaryBody))
        } else if (!emittedAny) {
            throw IllegalStateException("Custom OpenAI endpoint returned an empty response.")
        }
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
            val base = validatedBaseUrl(provider.baseUrl, "https://api.openai.com/v1")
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
            executeUnaryOpenAi(clientWithTimeout(httpClient, timeoutMs), url, apiKey, bodyJson)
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
            val base = validatedBaseUrl(provider.baseUrl, "https://api.openai.com/v1")
            val url = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
            val bodyJson = JSONObject().apply {
                put("model", provider.modelName)
                put("messages", buildOpenAiMessages(emptyList(), prompt, null, ""))
            }
            executeUnaryOpenAi(clientWithTimeout(httpClient, timeoutMs), url, apiKey, bodyJson)
        }
    }

    private fun executeUnaryOpenAi(
        client: OkHttpClient,
        url: String,
        apiKey: String,
        bodyJson: JSONObject
    ): String {
        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $apiKey")
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()
        return client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException(AiSecretSanitizer.formatHttpError("Custom OpenAI", resp.code, body, apiKey))
            }
            extractOpenAiMessageText(body).ifBlank {
                throw IllegalStateException("Custom OpenAI endpoint returned an empty choice.")
            }
        }
    }

    private fun buildOpenAiMessages(
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment?,
        systemInstruction: String
    ): JSONArray {
        val messages = JSONArray()
        if (systemInstruction.isNotBlank()) {
            messages.put(JSONObject().put("role", "system").put("content", systemInstruction))
        }
        AiConversationContextLimiter.boundedTurns(history).forEach { turn ->
            val text = if (!turn.attachmentName.isNullOrBlank()) {
                "[Attachment: ${turn.attachmentName}]\n${turn.text}"
            } else {
                turn.text
            }
            messages.put(
                JSONObject()
                    .put("role", if (turn.isUser) "user" else "assistant")
                    .put("content", text)
            )
        }
        val combinedText = buildString {
            if (!attachment?.textExcerpt.isNullOrBlank()) {
                append("[User attached file: ").append(attachment?.name).append("]\n")
                append(attachment?.textExcerpt).append("\n\n")
            }
            append(userPrompt)
        }
        if (!attachment?.imageBase64.isNullOrBlank()) {
            val contentArr = JSONArray()
                .put(JSONObject().put("type", "text").put("text", combinedText))
                .put(
                    JSONObject().put("type", "image_url").put(
                        "image_url",
                        JSONObject().put(
                            "url",
                            "data:${attachment?.mimeType?.ifBlank { "image/jpeg" } ?: "image/jpeg"};base64,${attachment?.imageBase64}"
                        )
                    )
                )
            messages.put(JSONObject().put("role", "user").put("content", contentArr))
        } else {
            messages.put(JSONObject().put("role", "user").put("content", combinedText))
        }
        return messages
    }

    private fun extractOpenAiMessageText(rawJson: String): String {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return ""
        val choices = root.optJSONArray("choices") ?: return ""
        if (choices.length() == 0) return ""
        val msg = choices.optJSONObject(0)?.optJSONObject("message") ?: return ""
        return msg.optString("content", "")
    }

    private fun extractOpenAiDeltaText(rawJson: String): String {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return ""
        val choices = root.optJSONArray("choices") ?: return ""
        if (choices.length() == 0) return ""
        val first = choices.optJSONObject(0) ?: return ""
        val delta = first.optJSONObject("delta")
        if (delta != null && delta.has("content") && !delta.isNull("content")) {
            return delta.optString("content", "")
        }
        val msg = first.optJSONObject("message")
        return msg?.optString("content", "").orEmpty()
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
        AiProviderType.CUSTOM_GEMINI -> listOf("gemini-3.8-flash", "gemini-3.5-flash-lite", "gemini-2.0-flash")
        AiProviderType.CUSTOM_OPENAI -> listOf("gpt-4.1-mini", "gpt-4o-mini", "deepseek-chat", "qwen-plus")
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
        style: TranslationStyle,
        forceRefresh: Boolean
    ): Flow<String> = flow {
        val hash = hashText(sourceText)
        if (!forceRefresh) {
            val cached = dao.findTranslationMemory(hash, targetLanguageCode, style.name)
            if (cached != null) {
                emit(cached.translatedText)
                return@flow
            }
        }

        val glossary = dao.getGlossarySnapshot()
        val prompt = GlossaryPromptBuilder.buildTranslationPrompt(
            sourceText = sourceText,
            targetLanguageLabel = targetLanguageLabel,
            style = style,
            glossary = glossary
        )
        val providerEntity = modelRepository.activeProvider()
        val timeoutMs = providerEntity.timeoutSeconds.coerceIn(15, 180) * 1000L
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
        val timeoutMs = provider.timeoutSeconds.coerceIn(15, 180) * 1000L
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
        val timeoutMs = provider.timeoutSeconds.coerceIn(15, 180) * 1000L
        registry.resolve(provider.providerType)
            .streamText(provider, prompt, timeoutMs)
            .collect { emit(it) }
    }

    fun askConversation(
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment? = null,
        systemInstruction: String = AKARI_ASSISTANT_SYSTEM_PROMPT
    ): Flow<String> = flow {
        val provider = modelRepository.activeProvider()
        val timeoutMs = provider.timeoutSeconds.coerceIn(15, 180) * 1000L
        registry.resolve(provider.providerType)
            .streamConversation(
                provider = provider,
                history = history,
                userPrompt = userPrompt,
                attachment = attachment,
                systemInstruction = systemInstruction,
                timeoutMs = timeoutMs
            )
            .collect { emit(it) }
    }

    companion object {
        const val AKARI_ASSISTANT_SYSTEM_PROMPT =
            "You are AKARI Assistant, a concise, knowledgeable companion for manga, light novels, anime, Japanese/Bengali/English translation nuances, and local reading workflows. Never fabricate URLs or cite unprovided files."
    }
}

internal suspend fun readSseDataEvents(source: BufferedSource, onEvent: suspend (String) -> Unit) {
    val eventBuffer = StringBuilder()
    while (!source.exhausted()) {
        currentCoroutineContext().ensureActive()
        val line = source.readUtf8Line() ?: break
        if (line.isEmpty()) {
            if (eventBuffer.isNotEmpty()) {
                val payload = eventBuffer.toString().trim()
                eventBuffer.clear()
                if (payload.isNotEmpty()) {
                    onEvent(payload)
                }
            }
        } else if (line.startsWith("data:")) {
            val content = line.removePrefix("data:").trimStart()
            if (eventBuffer.isNotEmpty()) eventBuffer.append('\n')
            eventBuffer.append(content)
        }
    }
    if (eventBuffer.isNotEmpty()) {
        val payload = eventBuffer.toString().trim()
        if (payload.isNotEmpty()) onEvent(payload)
    }
}

private fun validatedBaseUrl(rawUrl: String, defaultUrl: String): String {
    val base = rawUrl.trimEnd('/').ifBlank { defaultUrl }
    if (!base.startsWith("https://") && !base.startsWith("http://127.0.0.1") && !base.startsWith("http://localhost")) {
        throw IllegalArgumentException("Custom endpoint must use HTTPS.")
    }
    return base
}

private fun clientWithTimeout(baseClient: OkHttpClient, timeoutMs: Long): OkHttpClient {
    return baseClient.newBuilder()
        .readTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .writeTimeout(timeoutMs, TimeUnit.MILLISECONDS)
        .callTimeout(timeoutMs + 10_000L, TimeUnit.MILLISECONDS)
        .build()
}

private fun normalizeExtensionJson(raw: String, goalPrompt: String, json: Json): String {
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
    return json.encodeToString(manifest)
}

private fun bitmapToBase64Jpeg(bitmap: Bitmap): String {
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 82, stream)
    return Base64.getEncoder().encodeToString(stream.toByteArray())
}

private fun decodeBase64Bitmap(b64: String): Bitmap? = runCatching {
    val bytes = Base64.getDecoder().decode(b64)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}.getOrNull()
