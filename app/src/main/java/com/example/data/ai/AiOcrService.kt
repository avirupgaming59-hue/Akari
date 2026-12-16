package com.example.data.ai

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.AkariDao
import com.example.data.local.AppPreferencesState
import com.example.data.local.TranslationCacheEntity
import com.example.data.security.SecurityManager
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "AiOcrService"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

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

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE,
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret persisted synchronously.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance(),
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName,
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

data class OcrTranslationResult(
    val extractedText: String,
    val translatedText: String,
    val engineUsed: String,
    val fromCache: Boolean = false,
)

class AiOcrService(
    private val context: Context,
    private val dao: AkariDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val customHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .build()
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun recognizeTextOnDevice(bitmap: Bitmap): Result<String> = withContext(Dispatchers.Default) {
        runCatching {
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val input = InputImage.fromBitmap(bitmap, 0)
            suspendCancellableCoroutine { cont ->
                recognizer.process(input)
                    .addOnSuccessListener { result ->
                        cont.resume(result.text.trim())
                    }
                    .addOnFailureListener { err ->
                        cont.resumeWithException(err)
                    }
            }
        }
    }

    fun renderSpeechBubbleSampleBitmap(sampleLines: List<String>): Bitmap {
        val bmp = Bitmap.createBitmap(720, 420, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 34f
        }
        var y = 80f
        sampleLines.forEach { line ->
            canvas.drawText(line, 40f, y, paint)
            y += 64f
        }
        return bmp
    }

    suspend fun translateText(
        sourceText: String,
        targetLanguage: String,
        prefs: AppPreferencesState,
    ): Result<OcrTranslationResult> {
        val clean = sourceText.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("No text selected to translate."))
        }
        val hash = sha256Hex(clean)
        dao.getTranslationCache(hash, targetLanguage)?.let { cached ->
            return Result.success(
                OcrTranslationResult(
                    extractedText = clean,
                    translatedText = cached.translatedText,
                    engineUsed = cached.engine,
                    fromCache = true,
                ),
            )
        }

        if (prefs.aiEngineMode == "MLKIT_ONLY") {
            return Result.success(
                OcrTranslationResult(
                    extractedText = clean,
                    translatedText = "[On-device OCR extracted]: $clean (Switch AI Engine to Hybrid or Firebase AI for neural translation)",
                    engineUsed = "ML Kit On-Device",
                    fromCache = false,
                ),
            )
        }

        if (prefs.aiEngineMode == "CUSTOM_KEY") {
            val customKey = prefs.customAiKeyEncrypted?.let {
                SecurityManager.decryptString(context, it)
            }
            if (!customKey.isNullOrBlank()) {
                return callCustomEndpoint(
                    endpoint = prefs.customAiEndpoint,
                    model = prefs.customAiModel,
                    apiKey = customKey,
                    prompt = "Translate the following manga/novel text accurately into $targetLanguage. Return only the natural translation:\n\n$clean",
                    sourceText = clean,
                    targetLanguage = targetLanguage,
                )
            }
            return Result.failure(IllegalStateException("Custom AI API key not set in AI & OCR Settings."))
        }

        return try {
            val translated = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(
                    "Translate the following manga/light novel passage into natural $targetLanguage, preserving tone and speaker intent. Output only the translation:\n\n$clean",
                ).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString().trim()
            }
            if (translated.isBlank()) {
                Result.failure(IllegalStateException("Firebase AI returned an empty response."))
            } else {
                dao.upsertTranslationCache(
                    TranslationCacheEntity(
                        sourceHash = hash,
                        targetLang = targetLanguage,
                        sourceText = clean,
                        translatedText = translated,
                        engine = "Firebase AI Logic",
                        createdAt = System.currentTimeMillis(),
                    ),
                )
                Result.success(
                    OcrTranslationResult(
                        extractedText = clean,
                        translatedText = translated,
                        engineUsed = "Firebase AI Logic",
                    ),
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Translation timed out", e)
            Result.failure(Exception("Translation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Translation failed", e)
            Result.failure(e)
        }
    }

    suspend fun ocrAndTranslateMangaPage(
        bitmap: Bitmap,
        fallbackDialogueText: String?,
        targetLanguage: String,
        prefs: AppPreferencesState,
    ): Result<OcrTranslationResult> {
        val mlKitText = recognizeTextOnDevice(bitmap).getOrDefault("").ifBlank {
            fallbackDialogueText.orEmpty()
        }

        if (prefs.aiEngineMode == "MLKIT_ONLY") {
            return if (mlKitText.isNotBlank()) {
                Result.success(
                    OcrTranslationResult(
                        extractedText = mlKitText,
                        translatedText = "On-device ML Kit OCR:\n$mlKitText",
                        engineUsed = "ML Kit Text Recognition",
                    ),
                )
            } else {
                Result.failure(IllegalStateException("No readable text detected by on-device OCR."))
            }
        }

        if (prefs.aiEngineMode == "CUSTOM_KEY") {
            return translateText(mlKitText, targetLanguage, prefs)
        }

        return try {
            val responseText = runWithFallback { model ->
                val prompt = content {
                    image(bitmap)
                    text(
                        "Extract any manga speech bubbles or captions in reading order and translate them naturally into $targetLanguage. " +
                            if (mlKitText.isNotBlank()) "OCR hint: \"$mlKitText\". " else "" +
                            "Format clearly with Original -> Translation.",
                    )
                }
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString().trim()
            }
            if (responseText.isBlank()) {
                Result.failure(IllegalStateException("Model returned no translation."))
            } else {
                Result.success(
                    OcrTranslationResult(
                        extractedText = mlKitText.ifBlank { "Image Panel" },
                        translatedText = responseText,
                        engineUsed = "Firebase AI Vision + ML Kit",
                    ),
                )
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Vision OCR timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Vision OCR failed", e)
            Result.failure(e)
        }
    }

    suspend fun defineWordOrSummarize(
        text: String,
        prefs: AppPreferencesState,
    ): Result<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Select text first."))
        return try {
            val result = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(
                    "Provide a concise literary dictionary definition, nuance, and context note for: \"$clean\"",
                ).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString().trim()
            }
            if (result.isBlank()) Result.failure(IllegalStateException("Empty AI response."))
            else Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Dictionary lookup timed out."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Dictionary lookup failed", e)
            Result.failure(e)
        }
    }

    private suspend fun callCustomEndpoint(
        endpoint: String,
        model: String,
        apiKey: String,
        prompt: String,
        sourceText: String,
        targetLanguage: String,
    ): Result<OcrTranslationResult> = withContext(Dispatchers.IO) {
        runCatching {
            val safeEndpoint = endpoint.trim().takeIf { it.startsWith("https://") }
                ?: error("Custom AI endpoint must start with https://")
            val payload = """
                {
                  "model": ${jsonQuote(model.ifBlank { "gpt-4o-mini" })},
                  "messages": [{"role":"user","content":${jsonQuote(prompt)}}],
                  "temperature": 0.2
                }
            """.trimIndent()
            val req = Request.Builder()
                .url(safeEndpoint)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()
            customHttpClient.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "Custom AI returned HTTP ${resp.code}" }
                val raw = resp.body?.string().orEmpty()
                val root = json.parseToJsonElement(raw).jsonObject
                val content = root["choices"]?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
                    ?.trim().orEmpty()
                check(content.isNotBlank()) { "Custom AI returned blank content" }
                dao.upsertTranslationCache(
                    TranslationCacheEntity(
                        sourceHash = sha256Hex(sourceText),
                        targetLang = targetLanguage,
                        sourceText = sourceText,
                        translatedText = content,
                        engine = "Custom Key ($model)",
                        createdAt = System.currentTimeMillis(),
                    ),
                )
                OcrTranslationResult(
                    extractedText = sourceText,
                    translatedText = content,
                    engineUsed = "Custom Key ($model)",
                )
            }
        }
    }

    private fun jsonQuote(value: String): String =
        "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""

    private fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
