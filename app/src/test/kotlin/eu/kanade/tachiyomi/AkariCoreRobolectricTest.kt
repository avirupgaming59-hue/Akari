package eu.kanade.tachiyomi

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.AkariDatabase
import akari.core.database.AkariSettings
import akari.core.database.ExtensionRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.SettingsRepository
import akari.core.media.AkariThemePreset
import akari.core.media.AuthMode
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.feature.aicore.AIModelRegistry
import akari.feature.aicore.AIPrivacyManager
import akari.feature.aicore.AIProvider
import akari.feature.aicore.AIProviderHealth
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIRequestRouter
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.LocalOnDeviceAIProvider
import akari.feature.cloudbackup.BackupScope
import akari.feature.cloudbackup.EncryptedBackupEngine
import akari.feature.cloudbackup.PkceOAuthHelper
import akari.feature.cloudbackup.SyncConflictResolver
import akari.feature.extensionbuilder.ExtensionSecurityValidator
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.widget.FrameLayout
import akari.feature.webintelligence.AkariBrowserWebViewClient
import akari.feature.webintelligence.PageClassification
import akari.feature.webintelligence.WebIntelligenceAnalyzer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 35])
class AkariCoreRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AkariDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = AkariDatabase.createInMemory(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `first install starts in local-only mode without account and branded AKARI`() {
        val defaults = AkariSettings()
        assertEquals(AuthMode.LOCAL_ONLY, defaults.authMode)
        assertFalse(defaults.cloudAiConsentGranted)
        assertFalse(defaults.offlineOnlyMode)
        assertTrue(defaults.floatingHubVisible)
        assertEquals("AKARI", context.getString(R.string.app_name))
    }

    @Test
    fun `library upsert prevents duplicates and persists reading progress`() = runTest {
        val libraryRepo = LibraryRepository(db)
        val progressRepo = ReadingProgressRepository(db)

        val entry1 = LibraryEntry(
            id = "series-1",
            mediaType = MediaType.MANGA,
            title = "Lantern Chronicle",
            author = "A. Sato",
        )
        val ch1 = ChapterOrEpisode(
            id = "ch-1",
            libraryEntryId = "series-1",
            title = "Chapter 1",
            number = 1f,
            totalPages = 24,
        )
        libraryRepo.upsertDeduped(entry1, listOf(ch1))

        // Insert duplicate title+mediaType under another ID -> merges cleanly
        libraryRepo.upsertDeduped(
            entry1.copy(id = "series-duplicate", author = "A. Sato Updated"),
        )
        assertEquals(1, libraryRepo.snapshotEntries().size)
        assertEquals("series-1", libraryRepo.snapshotEntries().first().id)

        progressRepo.saveProgressAndRecordHistory(
            entry = entry1,
            chapterId = "ch-1",
            chapterTitle = "Chapter 1",
            pageIndex = 14,
            playbackPosMs = 0L,
            isRead = false,
        )
        val reloaded = progressRepo.getChapter("ch-1")!!
        assertEquals(14, reloaded.lastPageIndex)
        assertFalse(reloaded.isRead)
    }

    @Test
    fun `migration 1 to 2 executes cleanly without error`() {
        val sqlite = SQLiteDatabase.create(null)
        sqlite.close()
        // Validate migration object handles SupportSQLiteDatabase invocation cleanly
        val openHelper = db.openHelper.writableDatabase
        AkariDatabase.MIGRATION_1_2.migrate(openHelper)
        assertTrue(openHelper.isOpen)
    }

    @Test
    fun `encrypted backup roundtrip restores data and rejects wrong password or tampered payload`() = runTest {
        val libRepo = LibraryRepository(db)
        val progRepo = ReadingProgressRepository(db)
        val histRepo = HistoryRepository(db)
        val extRepo = ExtensionRepository(db)
        val settingsRepo = SettingsRepository(context)
        settingsRepo.updateTheme(AkariThemePreset.CATPPUCCIN, akari.core.media.ThemeMode.DARK, amoled = true)

        val entry = LibraryEntry(id = "n-1", mediaType = MediaType.NOVEL, title = "Skyline Notes")
        val ch = ChapterOrEpisode(id = "n-ch-1", libraryEntryId = "n-1", title = "Prologue", number = 1f, scrollOffsetPx = 420, isBookmarked = true)
        libRepo.upsertDeduped(entry, listOf(ch))

        val approvedExt = ExtensionManifest(
            id = "safe_ext",
            name = "Safe Source",
            version = "1.0.0",
            ecosystem = "AKARI_JS",
            mediaTypes = listOf(MediaType.NOVEL),
            baseUrl = "https://example.org",
            permissions = listOf("DOM_EXTRACT"),
            scriptBody = "const akariSource = { listSelector: 'article', titleSelector: 'h1', chapterSelector: 'a' };",
            isEnabled = true,
            isApprovedByUser = true,
        )
        extRepo.installApproved(approvedExt)

        val engine = EncryptedBackupEngine(db, libRepo, progRepo, histRepo, extRepo, settingsRepo)
        val out = ByteArrayOutputStream()
        val count = engine.exportToStream(
            output = out,
            password = "correct-horse-battery".toCharArray(),
            scope = BackupScope(),
            kdfIterations = 2000,
        )
        assertEquals(1, count)
        val encryptedBytes = out.toByteArray()
        assertFalse(String(encryptedBytes).contains("Skyline Notes"))

        // Restore into a brand-new database instance
        val targetDb = AkariDatabase.createInMemory(context)
        try {
            val targetLib = LibraryRepository(targetDb)
            val targetProg = ReadingProgressRepository(targetDb)
            val targetExt = ExtensionRepository(targetDb)
            val targetEngine = EncryptedBackupEngine(
                targetDb,
                targetLib,
                targetProg,
                HistoryRepository(targetDb),
                targetExt,
                settingsRepo,
            )

            val summary = targetEngine.importFromStream(
                ByteArrayInputStream(encryptedBytes),
                "correct-horse-battery".toCharArray(),
            )
            assertEquals(1, summary.restoredEntries)
            assertEquals(1, summary.restoredChapters)
            assertEquals(1, summary.restoredExtensions)
            assertEquals(420, targetProg.getChapter("n-ch-1")!!.scrollOffsetPx)
            assertTrue(targetProg.getChapter("n-ch-1")!!.isBookmarked)

            // Wrong password must throw SecurityException
            var wrongPasswordRejected = false
            try {
                targetEngine.importFromStream(ByteArrayInputStream(encryptedBytes), "wrong-password".toCharArray())
            } catch (_: SecurityException) {
                wrongPasswordRejected = true
            }
            assertTrue(wrongPasswordRejected)

            // Flip 1 byte in encrypted payload / GCM tag -> must throw SecurityException
            val tampered = encryptedBytes.copyOf()
            tampered[tampered.size - 10] = (tampered[tampered.size - 10].toInt() xor 0xFF).toByte()
            var tamperRejected = false
            try {
                targetEngine.importFromStream(ByteArrayInputStream(tampered), "correct-horse-battery".toCharArray())
            } catch (_: SecurityException) {
                tamperRejected = true
            }
            assertTrue(tamperRejected)
        } finally {
            targetDb.close()
        }
    }

    @Test
    fun `secret redactor scrubs tokens and ssrf guard blocks local addresses`() {
        val dirty = "Authorization: Bearer abc.def.ghi sk-1234567890abcdef github_pat_1234567890abcdef123456"
        val clean = KeystoreCryptoVault.redactSensitiveText(dirty)
        assertFalse(clean.contains("abc.def.ghi"))
        assertFalse(clean.contains("sk-1234567890"))
        assertFalse(clean.contains("github_pat_"))

        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("http://example.org") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://127.0.0.1/admin") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://localhost:8080") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://example.org/manga") is UrlValidationResult.Valid)
    }

    @Test
    fun `extension validator blocks dangerous scripts and allows sandbox dry-run on safe manifests`() {
        val dangerous = ExtensionManifest(
            id = "bad",
            name = "Bad Ext",
            version = "1.0",
            ecosystem = "AKARI_JS",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://127.0.0.1/local",
            permissions = listOf("DOM_EXTRACT"),
            scriptBody = "eval('alert(1)'); DexClassLoader('/sdcard/x.dex');",
        )
        val badReport = ExtensionSecurityValidator.validate(dangerous)
        assertFalse(badReport.isValid)
        assertTrue(badReport.errors.size >= 2)

        val safe = dangerous.copy(
            id = "good",
            name = "Good Ext",
            baseUrl = "https://example.org/manga",
            scriptBody = """
                const akariSource = {
                  listSelector: "article",
                  titleSelector: "h1",
                  chapterSelector: "a.chap"
                };
            """.trimIndent(),
        )
        val goodReport = ExtensionSecurityValidator.validate(safe)
        assertTrue(goodReport.isValid)

        val sandbox = ExtensionSecurityValidator.runSandboxDryTest(
            safe,
            "<html><body><article><h1>Horizon</h1><a class='chap' href='https://example.org/c1'>Ch 1</a></article></body></html>",
        )
        assertTrue(sandbox.passed)
        assertTrue(sandbox.extractedPreview.isNotEmpty())
    }

    @Test
    fun `web intelligence detects captcha and classifies novel chapters`() {
        val analyzer = WebIntelligenceAnalyzer()
        val captchaPage = analyzer.analyzeHtml(
            "https://example.org/protected",
            "<html><body><div class='cf-turnstile'></div><form><input type='password'/></form></body></html>",
        )
        assertEquals(PageClassification.ACCESS_BOUNDARY, captchaPage.classification)
        assertTrue(captchaPage.hasAuthOrCaptchaBoundary)

        val longParagraph = "Akari walked down the quiet cobblestone alley as autumn lanterns flickered over the river. ".repeat(18)
        val novelPage = analyzer.analyzeHtml(
            "https://example.org/novel/ch-1",
            "<html><head><title>Chapter 1</title></head><body><article><p>$longParagraph</p></article></body></html>",
        )
        assertEquals(PageClassification.NOVEL_CHAPTER, novelPage.classification)
        assertFalse(novelPage.hasAuthOrCaptchaBoundary)
        assertTrue(novelPage.extractedReaderText.contains("cobblestone alley"))
    }

    @Test
    fun `ai router enforces privacy consent and offline kill switch`() = runTest {
        val settingsRepo = SettingsRepository(context)
        val fakeCloud = object : AIProvider {
            override val providerId = "firebase_gemini"
            override val displayName = "Cloud Gemini"
            override val isLocal = false
            override val requiresInternet = true
            override val supportedModels = emptyList<akari.feature.aicore.AIModelSpec>()
            override suspend fun checkHealth() = AIProviderHealth(providerId, displayName, true, true, "OK")
            override fun streamGenerate(request: AIRequest): Flow<AIStreamEvent> = flowOf()
        }
        val registry = AIModelRegistry(listOf(LocalOnDeviceAIProvider(), fakeCloud))
        val router = AIRequestRouter(registry, AIPrivacyManager(settingsRepo))

        // Without consent, cloud request routes to local_on_device
        settingsRepo.setCloudAiConsent(false)
        settingsRepo.setOfflineOnlyMode(false)
        assertEquals("local_on_device", router.route("firebase_gemini").providerId)

        // Grant consent -> routes to cloud
        settingsRepo.setCloudAiConsent(true)
        assertEquals("firebase_gemini", router.route("firebase_gemini").providerId)

        // Enable offline-only -> overrides consent back to local
        settingsRepo.setOfflineOnlyMode(true)
        assertEquals("local_on_device", router.route("firebase_gemini").providerId)
    }

    @Test
    fun `sync conflict resolver preserves read and highest progress deterministically`() {
        val local = ChapterOrEpisode(
            id = "c1",
            libraryEntryId = "e1",
            title = "Ep 1",
            number = 1f,
            isRead = true,
            isBookmarked = false,
            lastPageIndex = 12,
            playbackPositionMs = 45_000L,
            revision = 3L,
            updatedAt = 2000L,
        )
        val remote = local.copy(
            isRead = false,
            isBookmarked = true,
            lastPageIndex = 8,
            playbackPositionMs = 90_000L,
            revision = 4L,
            updatedAt = 3000L,
        )
        val merged = SyncConflictResolver.mergeChapterProgress(local, remote)
        assertTrue(merged.isRead)
        assertTrue(merged.isBookmarked)
        assertEquals(12, merged.lastPageIndex)
        assertEquals(90_000L, merged.playbackPositionMs)
        assertEquals(4L, merged.revision)

        val pkce = PkceOAuthHelper.createChallenge()
        assertNotEquals(pkce.codeVerifier, pkce.codeChallenge)
    }

    @Test
    fun `browser webview client isolates renderer crash and detaches dead webview`() {
        val analyzer = WebIntelligenceAnalyzer()
        val container = FrameLayout(context)
        val webView = WebView(context)
        container.addView(webView)

        var loading = true
        var canGoBack = true
        var crashedFlag: Boolean? = null

        val client = AkariBrowserWebViewClient(
            analyzer = analyzer,
            onUrlUpdated = {},
            onLoadingChanged = { loading = it },
            onCanGoBackChanged = { canGoBack = it },
            onPageError = {},
            onRendererGone = { didCrash -> crashedFlag = didCrash },
        )

        val detail = object : RenderProcessGoneDetail() {
            override fun didCrash(): Boolean = true
            override fun rendererPriorityAtExit(): Int = WebView.RENDERER_PRIORITY_BOUND
        }

        val handled = client.onRenderProcessGone(webView, detail)
        assertTrue(handled)
        assertFalse(loading)
        assertFalse(canGoBack)
        assertEquals(true, crashedFlag)
        assertEquals(0, container.childCount)
    }
}
