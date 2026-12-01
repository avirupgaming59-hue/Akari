package com.akari.reader.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.akari.reader.core.model.AiChatAttachment
import com.akari.reader.core.model.AiConversationTurn
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.GlossaryEntryEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

private const val TAG = "AiProviderRouter"

object GlossaryPromptBuilder {
    fun buildTranslationPrompt(
        sourceText: String,
        targetLanguageLabel: String,
        style: TranslationStyle,
        glossary: List<GlossaryEntryEntity>,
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
    dao: AkariDao,
    credentialStore: SecureCredentialStore,
    injectedHttpClient: OkHttpClient? = null,
) {
    private val httpClient = injectedHttpClient ?: OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val modelRepository = AiModelRepository(dao)
    val registry = AiProviderRegistry(
        firebaseProvider = FirebaseAiProvider(),
        geminiProvider = GeminiProvider(httpClient, credentialStore),
        customApiProvider = CustomApiProvider(httpClient, credentialStore),
    )
    val translationService = TranslationService(dao, modelRepository, registry)
    val ocrService = OcrService(dao, modelRepository, registry)
    val assistantService = AiAssistantService(modelRepository, registry)

    fun streamChatOrTranslation(prompt: String): Flow<String> {
        return assistantService.ask(prompt)
    }

    fun streamAssistantConversation(
        history: List<AiConversationTurn>,
        userPrompt: String,
        attachment: AiChatAttachment? = null,
    ): Flow<String> {
        return assistantService.askConversation(
            history = history,
            userPrompt = userPrompt,
            attachment = attachment,
        )
    }

    fun streamTranslationWithMemory(
        sourceText: String,
        targetLanguageCode: String,
        targetLanguageLabel: String,
        style: TranslationStyle,
        forceRefresh: Boolean = false,
    ): Flow<String> {
        return translationService.translateText(
            sourceText = sourceText,
            targetLanguageCode = targetLanguageCode,
            targetLanguageLabel = targetLanguageLabel,
            style = style,
            forceRefresh = forceRefresh,
        )
    }

    suspend fun translateMangaPage(
        bitmap: Bitmap,
        targetLanguageLabel: String,
        style: TranslationStyle,
    ): String {
        return ocrService.recognizeAndTranslatePage(bitmap, targetLanguageLabel, style)
    }

    suspend fun generateStructuredExtensionManifest(goalPrompt: String): String {
        val provider = modelRepository.activeProvider()
        val timeoutMs = provider.timeoutSeconds.coerceIn(15, 180) * 1000L
        return registry.resolve(provider.providerType)
            .generateExtensionJson(provider, goalPrompt, timeoutMs)
    }

    suspend fun testProviderConnection(provider: AiProviderEntity): Result<String> {
        return try {
            val timeoutMs = provider.timeoutSeconds.coerceIn(15, 180) * 1000L
            val msg = registry.resolve(provider.providerType).testConnection(provider, timeoutMs)
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Connection test timed out", e)
            Result.failure(IllegalStateException("Connection timed out after ${provider.timeoutSeconds}s."))
        } catch (e: Exception) {
            val safeMessage = AiSecretSanitizer.redact(e.localizedMessage ?: "Connection failed")
            Log.e(TAG, "Connection test failed: $safeMessage")
            Result.failure(IllegalStateException(safeMessage))
        }
    }
}
