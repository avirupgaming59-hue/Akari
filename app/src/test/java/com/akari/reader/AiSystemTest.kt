package com.akari.reader

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.AiConversationTurn
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.ai.AiConversationContextLimiter
import com.akari.reader.data.ai.AiProviderRouter
import com.akari.reader.data.ai.AiSecretSanitizer
import com.akari.reader.data.ai.TranslationService
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.TranslationMemoryEntity
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class AiSystemTest {

    private lateinit var server: MockWebServer
    private lateinit var db: AkariDatabase
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        server = MockWebServer()
        server.start()
        db = Room.inMemoryDatabaseBuilder(context, AkariDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
        server.shutdown()
    }

    @Test
    fun `gemini SSE stream yields incremental chunks and handles conversation`() = runBlocking {
        val sseBody = buildString {
            append("data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Hello \"}]}}]}\n\n")
            append("data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Akari!\"}]}}]}\n\n")
        }
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "text/event-stream")
                .setBody(sseBody),
        )

        val dao = db.akariDao()
        val store = SecureCredentialStore(context)
        val providerId = "custom_gemini_sse_test"
        store.saveApiKey(providerId, "AIzaTestFakeSecretKey123456789")
        dao.upsertAiProvider(
            AiProviderEntity(
                id = providerId,
                displayName = "Test Gemini",
                providerType = AiProviderType.CUSTOM_GEMINI,
                modelName = "gemini-3.8-flash",
                baseUrl = server.url("/v1beta").toString(),
                timeoutSeconds = 20,
                isActive = true,
                isBuiltIn = false,
            ),
        )

        val router = AiProviderRouter(dao, store, OkHttpClient())
        val emissions = router.streamAssistantConversation(
            history = listOf(AiConversationTurn("1", true, "Prior question", providerLabel = "Test")),
            userPrompt = "Greet me",
        ).toList()

        assertTrue(emissions.size >= 2)
        assertEquals("Hello ", emissions.first())
        assertEquals("Hello Akari!", emissions.last())

        val recorded = server.takeRequest()
        assertTrue(recorded.path.orEmpty().contains(":streamGenerateContent?alt=sse"))
        assertEquals("AIzaTestFakeSecretKey123456789", recorded.getHeader("x-goog-api-key"))
    }

    @Test
    fun `openai SSE stream handles delta chunks and redacts api key on 401 failure`() = runBlocking {
        val sseOpenAi = buildString {
            append("data: {\"choices\":[{\"delta\":{\"content\":\"Moon\"}}]}\n\n")
            append("data: {\"choices\":[{\"delta\":{\"content\":\"light\"}}]}\n\n")
            append("data: [DONE]\n\n")
        }
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "text/event-stream")
                .setBody(sseOpenAi),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("{\"error\":{\"message\":\"Invalid key sk-secretTokenValue999999\"}}"),
        )

        val dao = db.akariDao()
        val store = SecureCredentialStore(context)
        val providerId = "custom_openai_sse_test"
        store.saveApiKey(providerId, "sk-secretTokenValue999999")
        dao.upsertAiProvider(
            AiProviderEntity(
                id = providerId,
                displayName = "Custom OpenAI",
                providerType = AiProviderType.CUSTOM_OPENAI,
                modelName = "gpt-4.1-mini",
                baseUrl = server.url("/v1").toString(),
                timeoutSeconds = 20,
                isActive = true,
                isBuiltIn = false,
            ),
        )

        val router = AiProviderRouter(dao, store, OkHttpClient())
        val streamValues = router.streamChatOrTranslation("Hi").toList()
        assertEquals(listOf("Moon", "Moonlight"), streamValues)

        val err = runCatching {
            router.streamChatOrTranslation("Trigger 401").toList()
        }.exceptionOrNull()
        assertTrue(err != null)
        val msg = err?.message.orEmpty()
        assertFalse("Secret key must never leak in error message", msg.contains("sk-secretTokenValue999999"))
        assertTrue(msg.contains("401"))
    }

    @Test
    fun `translation memory serves cached output unless forceRefresh is true`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "text/event-stream")
                .setBody("data: {\"choices\":[{\"delta\":{\"content\":\"Fresh Translation\"}}]}\n\ndata: [DONE]\n\n"),
        )

        val dao = db.akariDao()
        val store = SecureCredentialStore(context)
        val providerId = "openai_tm_test"
        store.saveApiKey(providerId, "sk-tmTest1234567890")
        dao.upsertAiProvider(
            AiProviderEntity(
                id = providerId,
                displayName = "OpenAI TM",
                providerType = AiProviderType.CUSTOM_OPENAI,
                modelName = "gpt-4.1-mini",
                baseUrl = server.url("/v1").toString(),
                timeoutSeconds = 20,
                isActive = true,
                isBuiltIn = false,
            ),
        )
        val sourceText = "Dawn breaks"
        dao.upsertTranslationMemory(
            TranslationMemoryEntity(
                sourceHash = TranslationService.hashText(sourceText),
                sourceText = sourceText,
                translatedText = "Cached Translation",
                targetLanguage = "bn",
                style = TranslationStyle.NATURAL.name,
                providerId = providerId,
            ),
        )

        val router = AiProviderRouter(dao, store, OkHttpClient())
        val cachedOut = router.streamTranslationWithMemory(
            sourceText = sourceText,
            targetLanguageCode = "bn",
            targetLanguageLabel = "Bengali",
            style = TranslationStyle.NATURAL,
            forceRefresh = false,
        ).toList()
        assertEquals(listOf("Cached Translation"), cachedOut)
        assertEquals(0, server.requestCount)

        val freshOut = router.streamTranslationWithMemory(
            sourceText = sourceText,
            targetLanguageCode = "bn",
            targetLanguageLabel = "Bengali",
            style = TranslationStyle.NATURAL,
            forceRefresh = true,
        ).toList()
        assertEquals(listOf("Fresh Translation"), freshOut)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `conversation context limiter bounds turns and characters`() {
        val turns = (1..30).map { idx ->
            AiConversationTurn(
                id = "t_$idx",
                isUser = idx % 2 == 1,
                text = "Turn $idx " + "x".repeat(2000),
                providerLabel = "Test",
            )
        }
        val bounded = AiConversationContextLimiter.boundedTurns(turns)
        assertTrue(bounded.size <= AiConversationContextLimiter.MAX_HISTORY_TURNS)
        assertTrue(bounded.sumOf { it.text.length } <= AiConversationContextLimiter.MAX_HISTORY_CHARS)
        assertEquals("t_30", bounded.last().id)

        val redacted = AiSecretSanitizer.redact("Error using AIzaSyD1234567890abcd and Bearer tok_abcdefghij")
        assertFalse(redacted.contains("AIzaSyD1234567890abcd"))
        assertFalse(redacted.contains("tok_abcdefghij"))
    }

    @Test
    fun `ocr helper surfaces explicit error when page bitmap is null`() {
        val vm = AiWorkspaceViewModel(ApplicationProvider.getApplicationContext())
        vm.runMangaPageOcrTranslation(null)
        val state = vm.readerOverlayState.value
        assertTrue(state is AiUiState.Error)
        assertTrue((state as AiUiState.Error).message.contains("bitmap", ignoreCase = true))
    }
}
