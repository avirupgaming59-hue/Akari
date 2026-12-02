package com.example.akari

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.akari.data.ai.AiCoordinator
import com.example.akari.data.ai.AiExecutionOrigin
import com.example.akari.data.ai.AiPreferencesStore
import com.example.akari.data.ai.AiSecurityManager
import com.example.akari.data.ai.AiSelfTestRunner
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.data.ai.GeminiAiGateway
import com.example.akari.data.ai.KnowledgeRagEngine
import com.example.akari.data.ai.LowRamAiRuntime
import com.example.akari.data.ai.OcrScriptMode
import com.example.akari.data.ai.QuantizationProfile
import com.example.akari.data.ai.SecurityCheckOutcome
import com.example.akari.data.local.AkariDatabase
import com.example.akari.data.local.AppPreferences
import com.example.akari.data.remote.MangaDexClient
import com.example.akari.data.remote.UniversalRepositoryClient
import com.example.akari.data.repository.AkariRepository
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiSystemArchitectureAndSecurityTest {
    private lateinit var context: Context
    private lateinit var coordinator: AiCoordinator
    private lateinit var store: AiPreferencesStore
    private lateinit var runtime: LowRamAiRuntime
    private lateinit var security: AiSecurityManager
    private lateinit var knowledge: KnowledgeRagEngine
    private lateinit var selfTestRunner: AiSelfTestRunner

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        val appPrefs = AppPreferences(context)
        val db = AkariDatabase.getInstance(context)
        val http = OkHttpClient()
        val repo = AkariRepository(
            dao = db.dao(),
            preferences = appPrefs,
            mangaDexClient = MangaDexClient(http),
            universalRepoClient = UniversalRepositoryClient(http),
        )
        store = AiPreferencesStore(context)
        store.resetAllToDefaults()
        runtime = LowRamAiRuntime(context, store)
        security = AiSecurityManager(store)
        knowledge = KnowledgeRagEngine(db.dao(), repo, store)
        coordinator = AiCoordinator(
            context = context,
            dao = db.dao(),
            repository = repo,
            store = store,
            runtime = runtime,
            security = security,
            knowledge = knowledge,
            geminiGateway = GeminiAiGateway(),
        )
        selfTestRunner = AiSelfTestRunner(coordinator)
    }

    @Test
    fun `voice ai is strictly excluded across all 19 specialists and security gate`() {
        assertEquals(19, AiSpecialistId.entries.size)
        val voiceEntries = AiSpecialistId.entries.filter {
            it.id.contains("voice", ignoreCase = true) ||
                it.displayName.contains("voice", ignoreCase = true) ||
                it.displayName.contains("speech", ignoreCase = true) ||
                it.displayName.contains("tts", ignoreCase = true)
        }
        assertTrue("Voice AI must not exist in specialists", voiceEntries.isEmpty())

        val voiceOutcome = security.evaluateRequest(
            specialistId = AiSpecialistId.CORE,
            prompt = "Please enable Voice AI commands for navigation",
            explicitApprovalGranted = true,
        )
        assertTrue(voiceOutcome is SecurityCheckOutcome.Denied)
    }

    @Test
    fun `settings validate bounds and persist across store instances`() {
        store.updateMemorySettings {
            it.copy(
                quantizationProfile = QuantizationProfile.INT8_BALANCED,
                maxLoadedSpecialists = 99,
                maxCacheEntries = 2,
                maxContextTokens = 99999,
            )
        }
        store.updateSpecialistConfig(AiSpecialistId.OCR) {
            it.copy(ocrScriptMode = OcrScriptMode.JAPANESE_VERTICAL, minOcrConfidence = 0.72f)
        }

        val reloaded = AiPreferencesStore(context)
        val mem = reloaded.memorySettings.value
        assertEquals(QuantizationProfile.INT8_BALANCED, mem.quantizationProfile)
        assertEquals(6, mem.maxLoadedSpecialists)
        assertEquals(10, mem.maxCacheEntries)
        assertEquals(4096, mem.maxContextTokens)

        val ocr = reloaded.getSpecialistConfig(AiSpecialistId.OCR)
        assertEquals(OcrScriptMode.JAPANESE_VERTICAL, ocr.ocrScriptMode)
        assertEquals(0.72f, ocr.minOcrConfidence, 0.01f)
    }

    @Test
    fun `low ram runtime enforces LRU specialist cap and prompt compression`() {
        store.updateMemorySettings { it.copy(maxLoadedSpecialists = 2, promptCompressionEnabled = true) }
        runtime.unloadAllIdle(forceAll = true)

        runtime.ensureSpecialistLoaded(AiSpecialistId.CORE)
        runtime.ensureSpecialistLoaded(AiSpecialistId.MANGA)
        val evicted = runtime.ensureSpecialistLoaded(AiSpecialistId.OCR)

        val snap = runtime.refreshSnapshot()
        assertEquals(2, snap.loadedSpecialists.size)
        assertEquals(listOf(AiSpecialistId.CORE), evicted)
        assertTrue(AiSpecialistId.OCR in snap.loadedSpecialists)

        val duplicatedPrompt = List(50) { "Repeated manga synopsis context line   " }.joinToString("\n")
        val (compressed, saved) = runtime.compressPromptForBudget(duplicatedPrompt)
        assertTrue(compressed.length < duplicatedPrompt.length)
        assertTrue(saved > 0)
    }

    @Test
    fun `security redacts secrets blocks SSRF URLs and gates sensitive actions`() {
        val (redacted, count) = security.redactSecrets("Bearer abc123token and AIzaSyDummySecretValue123456789")
        assertTrue(count >= 2)
        assertFalse(redacted.contains("AIzaSyDummySecretValue123456789"))

        assertNotNull(security.validateSafeHttpsUrl("http://mangadex.org"))
        assertNotNull(security.validateSafeHttpsUrl("https://127.0.0.1/admin"))
        assertNotNull(security.validateSafeHttpsUrl("https://192.168.1.5/feed"))
        assertNull(security.validateSafeHttpsUrl("https://example-manga.org/series"))

        val gateOutcome = security.evaluateRequest(
            specialistId = AiSpecialistId.W2E,
            prompt = "Build selector manifest",
            explicitApprovalGranted = false,
            urlInput = "https://example-manga.org/series",
        )
        assertTrue(gateOutcome is SecurityCheckOutcome.NeedsApproval)

        val cleanHtml = security.sanitizeAiOutput("Safe text <script>alert(1)</script>")
        assertFalse(cleanHtml.contains("<script>"))
    }

    @Test
    fun `coordinator executes all 19 specialists locally and passes full self-test suite`() = runBlocking {
        store.updateGeneralSettings { it.copy(offlineFirstMode = true) }

        val w2ePending = coordinator.execute(
            prompt = "Generate W2E selectors for https://example-manga.org/series",
            preferredSpecialist = AiSpecialistId.W2E,
            explicitApprovalGranted = false,
            urlInput = "https://example-manga.org/series",
        )
        assertEquals(AiExecutionOrigin.AWAITING_APPROVAL, w2ePending.origin)
        assertNotNull(w2ePending.pendingApproval)

        val w2eApproved = coordinator.execute(
            prompt = "Generate W2E selectors for https://example-manga.org/series",
            preferredSpecialist = AiSpecialistId.W2E,
            explicitApprovalGranted = true,
            urlInput = "https://example-manga.org/series",
        )
        assertNull(w2eApproved.errorMessage)
        assertTrue(w2eApproved.responseText.contains("w2e.example-manga-org"))

        val ocrResult = coordinator.execute(
            prompt = "Analyze reader sample page",
            preferredSpecialist = AiSpecialistId.OCR,
            explicitApprovalGranted = true,
        )
        assertNull(ocrResult.errorMessage)
        assertTrue(ocrResult.responseText.contains("OCR & COMPUTER VISION TELEMETRY"))

        val suite = selfTestRunner.runFullSuite()
        assertEquals("Expected zero self-test failures: ${suite.checks}", 0, suite.failCount)
        assertTrue(suite.passedCount >= 6)
    }
}
