package eu.kanade.tachiyomi

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.AkariDatabase
import akari.core.database.AkariSettings
import akari.core.database.CatalogCacheRepository
import akari.core.database.ExtensionRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.RuntimeStateRepository
import akari.core.database.SettingsRepository
import akari.core.media.AkariThemePreset
import akari.core.media.AuthMode
import akari.core.media.ChapterOrEpisode
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.core.media.RuntimeKind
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
import akari.feature.extensionbuilder.DeclarativeJsoupRuntimeAdapter
import akari.feature.extensionbuilder.EcosystemRegistry
import akari.feature.extensionbuilder.ExtensionPackageImporter
import akari.feature.extensionbuilder.ExtensionRuntimeManager
import akari.feature.extensionbuilder.ExtensionRuntimeRegistry
import akari.feature.extensionbuilder.ExtensionSecurityValidator
import akari.feature.extensionbuilder.ImportedPackageFormat
import akari.feature.extensionbuilder.WasmSandboxRuntimeAdapter
import akari.feature.webintelligence.AkariBrowserWebViewClient
import akari.feature.webintelligence.PageClassification
import akari.feature.webintelligence.WebIntelligenceAnalyzer
import eu.kanade.tachiyomi.ui.hub.HubDestinationId
import eu.kanade.tachiyomi.ui.hub.buildHubToolCatalog
import eu.kanade.tachiyomi.ui.screens.filterExtensionsForMedia
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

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
    fun `ecosystem registry exposes all 33 ecosystems with honest compatibility levels`() {
        assertEquals(33, EcosystemRegistry.allEcosystems.size)
        assertEquals(33, EcosystemRegistry.allEcosystems.map { it.id }.distinct().size)

        val expectedNames = listOf(
            "Mihon", "Tachiyomi", "Aniyomi", "Aidoku", "Paperback", "Mangayomi",
            "Venera", "VeneraNext", "Kototoro", "Kotatsu", "Suwayomi", "Nyora",
            "Legado", "IReader", "LNReader", "Shosetsu", "Sora", "Tsundoku",
            "CloudStream", "TVBox", "HakuNeko", "Komikku", "Cimoc", "Houdoku",
            "UMA Plugin", "Fushi", "Anymex", "Dantotsu", "Dartotsu", "Usagi",
            "Moku", "Manatan", "Sumidoku",
        )
        assertEquals(expectedNames, EcosystemRegistry.allEcosystems.map { it.name })

        val mangaFiltered = EcosystemRegistry.filter(mediaType = MediaType.MANGA)
        val novelFiltered = EcosystemRegistry.filter(mediaType = MediaType.NOVEL)
        val animeFiltered = EcosystemRegistry.filter(mediaType = MediaType.ANIME)
        assertTrue(mangaFiltered.isNotEmpty())
        assertTrue(novelFiltered.isNotEmpty())
        assertTrue(animeFiltered.isNotEmpty())

        // APK ecosystems must stay honest CATALOG_AVAILABLE (no false claim of DEX execution)
        val mihon = EcosystemRegistry.findById("MIHON_APK")!!
        assertEquals(EcosystemCompatibilityLevel.CATALOG_AVAILABLE, mihon.compatibilityLevel)
        assertEquals(RuntimeKind.APK_METADATA_INSPECTOR, mihon.runtimeKind)

        // Native/compatible adapters and built-in presets resolve cleanly with honest levels
        assertEquals(EcosystemCompatibilityLevel.RUNTIME_AVAILABLE, EcosystemRegistry.findById("MANGAYOMI_JSON")!!.compatibilityLevel)
        assertEquals(EcosystemCompatibilityLevel.EXECUTION_VERIFIED, EcosystemRegistry.findById("SUWAYOMI_SERVER")!!.compatibilityLevel)
        assertEquals(EcosystemCompatibilityLevel.EXECUTION_VERIFIED, EcosystemRegistry.findById("LEGADO_BOOKSOURCE")!!.compatibilityLevel)
        assertEquals(EcosystemCompatibilityLevel.FULLY_COMPATIBLE, EcosystemRegistry.findById("AKARI_JS")!!.compatibilityLevel)
        assertEquals(EcosystemCompatibilityLevel.UNSUPPORTED, EcosystemRegistry.findById("CIMOC_SOURCE")!!.compatibilityLevel)
    }

    @Test
    fun `runtime manager seeds all 8 runtimes verifies health and isolates extension failures`() = runTest {
        val extRepo = ExtensionRepository(db)
        val runtimeStateRepo = RuntimeStateRepository(db)
        val cacheRepo = CatalogCacheRepository(db)
        val manager = ExtensionRuntimeManager(context, extRepo, runtimeStateRepo, cacheRepo)

        manager.seedRequiredRuntimes()
        val seeded = runtimeStateRepo.observeAll().first()
        assertEquals(ExtensionRuntimeRegistry.runtimes.size, seeded.size)
        assertEquals(8, seeded.size)

        // Verify required runtimes cleanly; optional runtimes require install before verify
        assertTrue(manager.verifyRuntimeHealth("declarative_jsoup").isSuccess)
        assertTrue(manager.verifyRuntimeHealth("repo_json_adapter").isSuccess)
        assertTrue(manager.verifyRuntimeHealth("opds_atom_parser").isFailure)
        assertTrue(manager.installOrInitializeRuntime("opds_atom_parser").isSuccess)
        assertTrue(manager.verifyRuntimeHealth("opds_atom_parser").isSuccess)
        val wasmAdapter = manager.runtimeFactory.getAdapter("wasm_sandbox_bridge") as WasmSandboxRuntimeAdapter
        assertTrue(wasmAdapter.validateWasmHeader(byteArrayOf(0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00)))
        assertFalse(wasmAdapter.validateWasmHeader(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x00, 0x00, 0x00, 0x00)))

        // Health monitor isolates an extension after 3 consecutive failures without crashing host
        val ext = ExtensionManifest(
            id = "flaky_ext",
            name = "Flaky Source",
            version = "1.0.0",
            ecosystem = "AKARI_DOM",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://example.org",
            permissions = listOf("DOM_EXTRACT", "NETWORK_PUBLIC_HTTPS"),
            scriptBody = "const akariSource = { listSelector: 'article', titleSelector: 'h1', chapterSelector: 'a' };",
            isEnabled = true,
            isApprovedByUser = true,
            runtimeId = "declarative_jsoup",
        )
        extRepo.installApproved(ext)
        manager.healthMonitor.recordFailure(ext, IllegalStateException("Timeout 1"))
        manager.healthMonitor.recordFailure(extRepo.getById(ext.id)!!, IllegalStateException("Timeout 2"))
        manager.healthMonitor.recordFailure(extRepo.getById(ext.id)!!, IllegalStateException("Timeout 3"))

        val isolated = extRepo.getById(ext.id)!!
        assertFalse(isolated.isEnabled)
        assertEquals("ISOLATED_DISABLED", isolated.healthStatus)
        assertEquals(3, isolated.errorCount)
    }

    @Test
    fun `four-stage builder validation installs extension per media type and uninstall preserves library`() = runTest {
        val libRepo = LibraryRepository(db)
        val extRepo = ExtensionRepository(db)
        val sampleHtml = "<html><body><article><h1 class='title'>Horizon Quest</h1>" +
            "<a class='chap' href='https://example.org/c1'>Chapter 1</a><p>Chapter intro text.</p></article></body></html>"

        val novelExt = ExtensionManifest(
            id = "novel_built_ext",
            name = "Novel Press",
            version = "1.0.0",
            ecosystem = "AKARI_DOM",
            mediaTypes = listOf(MediaType.NOVEL),
            baseUrl = "https://example.org/novels",
            permissions = listOf("DOM_EXTRACT", "NETWORK_PUBLIC_HTTPS"),
            scriptBody = "const akariSource = { listSelector: 'article', titleSelector: 'h1.title', chapterSelector: 'a.chap' };",
            listSelector = "article",
            titleSelector = "h1.title",
            chapterSelector = "a.chap",
            contentSelector = "p",
            runtimeId = "declarative_jsoup",
            isApprovedByUser = true,
        )
        val report = ExtensionSecurityValidator.runFourStageValidation(novelExt, sampleHtml)
        assertTrue(report.allPassed)
        assertEquals(4, report.stages.size)

        val runtimeManager = ExtensionRuntimeManager(context, extRepo, RuntimeStateRepository(db), CatalogCacheRepository(db))
        runtimeManager.seedRequiredRuntimes()
        runtimeManager.lifecycleManager.installOrUpdate(
            novelExt.copy(checksumSha256 = report.checksumSha256, validationReportSummary = "4/4 passed"),
        )

        // Filtering for NOVEL includes novel_built_ext, filtering for ANIME excludes it
        val allInstalled = extRepo.observeAll().first()
        assertEquals(1, filterExtensionsForMedia(allInstalled, MediaType.NOVEL).size)
        assertEquals(0, filterExtensionsForMedia(allInstalled, MediaType.ANIME).size)

        // Also test declarative Jsoup parsing directly on sample HTML
        val domAdapter = runtimeManager.runtimeFactory.getAdapter("declarative_jsoup") as DeclarativeJsoupRuntimeAdapter
        val parsedItems = domAdapter.parseCatalogFromHtml(novelExt, sampleHtml, novelExt.baseUrl, MediaType.NOVEL)
        assertEquals(1, parsedItems.size)
        assertEquals("Horizon Quest", parsedItems.first().title)

        // Add library item from extension, then uninstall extension -> library entry remains intact
        libRepo.upsertDeduped(
            LibraryEntry(id = "lib_1", mediaType = MediaType.NOVEL, title = "Horizon Quest", sourceId = novelExt.id),
        )
        runtimeManager.lifecycleManager.uninstall(novelExt.id)
        assertTrue(extRepo.snapshot().isEmpty())
        assertEquals(1, libRepo.snapshotEntries().size)
    }

    @Test
    fun `saf package importer validates akari zip json js wasm apk and rejects unsafe archives`() {
        // 1. Valid .akari archive
        val akariBytes = buildZipBytes(
            "manifest.json" to """
                {
                  "id": "pkg_1",
                  "name": "Valid Akari Pkg",
                  "version": "1.2.0",
                  "ecosystem": "AKARI_JS",
                  "mediaTypes": ["MANGA"],
                  "baseUrl": "https://example.org/manga",
                  "permissions": ["DOM_EXTRACT", "NETWORK_PUBLIC_HTTPS"]
                }
            """.trimIndent().toByteArray(),
            "source.js" to """const akariSource = { listSelector: "article", titleSelector: "h1", chapterSelector: "a" };""".toByteArray(),
        )
        val okAkari = ExtensionPackageImporter.inspectRawBytes(context, "sample.akari", akariBytes)
        assertTrue(okAkari.isValidForPreview)
        assertTrue(okAkari.isExecutableInAkari)
        assertEquals(ImportedPackageFormat.AKARI_PACKAGE, okAkari.format)
        assertNotNull(okAkari.candidateManifest)

        // 2. Path traversal in .zip rejected
        val traversalZip = buildZipBytes("../evil.js" to "bad()".toByteArray())
        val badTraversal = ExtensionPackageImporter.inspectRawBytes(context, "bad.zip", traversalZip)
        assertFalse(badTraversal.isValidForPreview)
        assertTrue(badTraversal.validationErrors.any { it.contains("traversal", ignoreCase = true) })

        // 3. DEX binary inside .zip rejected
        val dexZip = buildZipBytes(
            "manifest.json" to """{"id":"x","name":"X","baseUrl":"https://example.org"}""".toByteArray(),
            "classes.dex" to byteArrayOf(0x64, 0x65, 0x78),
        )
        val badDex = ExtensionPackageImporter.inspectRawBytes(context, "dex.zip", dexZip)
        assertFalse(badDex.isValidForPreview)

        // 4. Standalone .wasm rejected
        val standaloneWasm = ExtensionPackageImporter.inspectRawBytes(
            context,
            "module.wasm",
            byteArrayOf(0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00),
        )
        assertFalse(standaloneWasm.isValidForPreview)
        assertEquals(ImportedPackageFormat.WASM_BINARY, standaloneWasm.format)

        // 5. Valid .json manifest
        val jsonPkg = ExtensionPackageImporter.inspectRawBytes(
            context,
            "source.json",
            """{
                "id": "json_1",
                "name": "JSON Catalog",
                "ecosystem": "AKARI_DOM",
                "mediaTypes": ["ANIME"],
                "baseUrl": "https://example.org/anime",
                "permissions": ["DOM_EXTRACT", "NETWORK_PUBLIC_HTTPS"]
            }""".toByteArray(),
        )
        assertTrue(jsonPkg.isValidForPreview)
        assertTrue(jsonPkg.isExecutableInAkari)
        assertEquals(ImportedPackageFormat.JSON_MANIFEST, jsonPkg.format)

        // 6. Fake APK archive inspected read-only -> not executable
        val fakeApk = buildZipBytes("AndroidManifest.xml" to "<manifest/>".toByteArray())
        val apkInspect = ExtensionPackageImporter.inspectRawBytes(context, "mihon-ext.apk", fakeApk)
        assertEquals(ImportedPackageFormat.APK_ARCHIVE, apkInspect.format)
        assertFalse(apkInspect.isExecutableInAkari)
    }

    @Test
    fun `floating feature hub exposes all 5 categories and all destinations`() {
        val catalog = buildHubToolCatalog()
        val categories = catalog.map { it.categoryResId }.distinct()
        assertEquals(5, categories.size)
        assertTrue(categories.contains(R.string.hub_cat_browser))
        assertTrue(categories.contains(R.string.hub_cat_ai))
        assertTrue(categories.contains(R.string.hub_cat_cloud))
        assertTrue(categories.contains(R.string.hub_cat_extensions))
        assertTrue(categories.contains(R.string.hub_cat_data))
        assertEquals(HubDestinationId.entries.size, catalog.map { it.id }.distinct().size)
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
    fun `migrations 1 to 2 and 2 to 3 execute cleanly without error`() {
        val factory = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory()
        val helper = factory.create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(
                    object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(2) {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            db.execSQL(
                                """
                                CREATE TABLE IF NOT EXISTS extensions_installed (
                                    id TEXT NOT NULL PRIMARY KEY,
                                    name TEXT NOT NULL,
                                    version TEXT NOT NULL,
                                    ecosystem TEXT NOT NULL,
                                    mediaTypesCsv TEXT NOT NULL,
                                    baseUrl TEXT NOT NULL,
                                    permissionsCsv TEXT NOT NULL,
                                    scriptBody TEXT NOT NULL,
                                    isEnabled INTEGER NOT NULL,
                                    isApprovedByUser INTEGER NOT NULL,
                                    healthStatus TEXT NOT NULL,
                                    repositoryUrl TEXT NOT NULL,
                                    installedAt INTEGER NOT NULL
                                )
                                """.trimIndent(),
                            )
                        }

                        override fun onUpgrade(
                            db: androidx.sqlite.db.SupportSQLiteDatabase,
                            oldVersion: Int,
                            newVersion: Int,
                        ) = Unit
                    },
                )
                .build(),
        )
        helper.use {
            val v2Db = it.writableDatabase
            AkariDatabase.MIGRATION_1_2.migrate(v2Db)
            AkariDatabase.MIGRATION_2_3.migrate(v2Db)
            val cursor = v2Db.query(
                "SELECT name FROM sqlite_master WHERE type='table' AND name IN " +
                    "('ecosystem_states', 'runtime_states', 'cached_catalog_items')",
            )
            assertEquals(3, cursor.count)
            cursor.close()
        }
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

            var wrongPasswordRejected = false
            try {
                targetEngine.importFromStream(ByteArrayInputStream(encryptedBytes), "wrong-password".toCharArray())
            } catch (_: SecurityException) {
                wrongPasswordRejected = true
            }
            assertTrue(wrongPasswordRejected)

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

        settingsRepo.setCloudAiConsent(false)
        settingsRepo.setOfflineOnlyMode(false)
        assertEquals("local_on_device", router.route("firebase_gemini").providerId)

        settingsRepo.setCloudAiConsent(true)
        assertEquals("firebase_gemini", router.route("firebase_gemini").providerId)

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

    private fun buildZipBytes(vararg entries: Pair<String, ByteArray>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { zos ->
            for ((name, bytes) in entries) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(bytes)
                zos.closeEntry()
            }
        }
        return bos.toByteArray()
    }
}
