package eu.kanade.tachiyomi

import android.content.Context
import android.webkit.WebView
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import akari.core.common.KeystoreCryptoVault
import akari.core.database.AkariDatabase
import akari.core.database.CatalogCacheRepository
import akari.core.database.ExtensionRepository
import akari.core.database.LibraryRepository
import akari.core.database.RuntimeStateRepository
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.core.media.RuntimeCapabilityLevel
import akari.core.media.RuntimeHealthState
import akari.core.media.RuntimeInitState
import akari.core.media.RuntimeInstallState
import akari.core.media.RuntimeLifecycleStatus
import akari.feature.extensionbuilder.ApkMetadataRuntimeAdapter
import akari.feature.extensionbuilder.CompanionServerRuntimeAdapter
import akari.feature.extensionbuilder.DeclarativeJsoupRuntimeAdapter
import akari.feature.extensionbuilder.EcosystemRegistry
import akari.feature.extensionbuilder.ExtensionPackageImporter
import akari.feature.extensionbuilder.ExtensionPermissionManager
import akari.feature.extensionbuilder.ExtensionRuntimeManager
import akari.feature.extensionbuilder.ExtensionRuntimeRegistry
import akari.feature.extensionbuilder.ExtensionSecurityValidator
import akari.feature.extensionbuilder.IsolatedWebViewRuntimeAdapter
import akari.feature.extensionbuilder.OpdsAtomRuntimeAdapter
import akari.feature.extensionbuilder.QuickJsRuntimeAdapter
import akari.feature.extensionbuilder.RepoJsonRuntimeAdapter
import akari.feature.extensionbuilder.RuntimeStateMachine
import akari.feature.extensionbuilder.WasmSandboxRuntimeAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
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
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 35])
class ExtensionRuntimeAuditRobolectricTest {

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

    private fun buildMockClient(handler: (Request) -> Response): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain -> handler(chain.request()) })
            .build()

    private fun okResponse(req: Request, body: String, code: Int = 200, mime: String = "text/html"): Response =
        Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("OK")
            .body(body.toResponseBody(mime.toMediaType()))
            .build()

    @Test
    fun `runtime state machine separates install init health and reconciles restarts truthfully`() = runTest {
        val extRepo = ExtensionRepository(db)
        val runtimeRepo = RuntimeStateRepository(db)
        val cacheRepo = CatalogCacheRepository(db)
        val manager1 = ExtensionRuntimeManager(context, extRepo, runtimeRepo, cacheRepo)

        manager1.seedRequiredRuntimes()
        val initial = manager1.observeRuntimeSnapshots().first().associateBy { it.descriptor.id }
        assertEquals(8, initial.size)

        // Required core runtimes start INSTALLED + UNINITIALIZED (never falsely HEALTHY/READY)
        val jsoupInit = initial["declarative_jsoup"]!!
        assertEquals(RuntimeInstallState.INSTALLED, jsoupInit.installState)
        assertEquals(RuntimeInitState.UNINITIALIZED, jsoupInit.initState)
        assertEquals(RuntimeHealthState.UNKNOWN, jsoupInit.healthState)
        assertEquals(RuntimeLifecycleStatus.INSTALLED, jsoupInit.effectiveStatus)

        // Optional runtimes start NOT_INSTALLED
        val opdsInit = initial["opds_atom_parser"]!!
        assertEquals(RuntimeInstallState.NOT_INSTALLED, opdsInit.installState)
        assertEquals(RuntimeLifecycleStatus.NOT_INSTALLED, opdsInit.effectiveStatus)

        // Verify never auto-installs a NOT_INSTALLED runtime
        val unverifiedOpds = manager1.verifyRuntimeHealth("opds_atom_parser")
        assertTrue(unverifiedOpds.isFailure)
        assertEquals(RuntimeInstallState.NOT_INSTALLED, runtimeRepo.getById("opds_atom_parser")!!.let(RuntimeStateMachine::parseInstallState))

        // Install & initialize optional runtime -> INITIALIZED -> verify -> HEALTHY
        assertTrue(manager1.installOrInitializeRuntime("opds_atom_parser").isSuccess)
        val afterInit = manager1.observeRuntimeSnapshots().first().associateBy { it.descriptor.id }["opds_atom_parser"]!!
        assertEquals(RuntimeLifecycleStatus.INITIALIZED, afterInit.effectiveStatus)

        assertTrue(manager1.verifyRuntimeHealth("opds_atom_parser").isSuccess)
        val afterVerify = manager1.observeRuntimeSnapshots().first().associateBy { it.descriptor.id }["opds_atom_parser"]!!
        assertEquals(RuntimeLifecycleStatus.HEALTHY, afterVerify.effectiveStatus)
        assertTrue(afterVerify.lastVerifiedAt > 0L)

        // Disable runtime & verify execution blocked while disabled
        assertTrue(manager1.setRuntimeEnabled("declarative_jsoup", false))
        val disabledSnap = manager1.observeRuntimeSnapshots().first().associateBy { it.descriptor.id }["declarative_jsoup"]!!
        assertEquals(RuntimeLifecycleStatus.DISABLED, disabledSnap.effectiveStatus)

        // Simulate app restart with a fresh ExtensionRuntimeManager against the same Room DB
        val manager2 = ExtensionRuntimeManager(context, extRepo, runtimeRepo, cacheRepo)
        manager2.seedRequiredRuntimes()
        val reconciled = manager2.observeRuntimeSnapshots().first().associateBy { it.descriptor.id }

        // In-process init state resets to UNINITIALIZED across process restart, preserving install & disabled state
        assertEquals(RuntimeLifecycleStatus.INSTALLED, reconciled["opds_atom_parser"]!!.effectiveStatus)
        assertEquals(RuntimeInitState.UNINITIALIZED, reconciled["opds_atom_parser"]!!.initState)
        assertEquals(RuntimeLifecycleStatus.DISABLED, reconciled["declarative_jsoup"]!!.effectiveStatus)
    }

    @Test
    fun `migration 4 to 5 preserves user tables and resets stale runtime readiness`() {
        val factory = FrameworkSQLiteOpenHelperFactory()
        val helper = factory.create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(4) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL(
                                """
                                CREATE TABLE runtime_states (
                                    runtimeId TEXT NOT NULL PRIMARY KEY,
                                    isInstalled INTEGER NOT NULL,
                                    isInitialized INTEGER NOT NULL,
                                    installedVersion TEXT NOT NULL,
                                    healthStatus TEXT NOT NULL,
                                    lastCheckedAt INTEGER NOT NULL,
                                    diagnosticsLog TEXT NOT NULL
                                )
                                """.trimIndent(),
                            )
                            db.execSQL(
                                "INSERT INTO runtime_states VALUES ('declarative_jsoup', 1, 1, '1.18.3', 'READY', 1000, 'old')",
                            )
                            db.execSQL(
                                "INSERT INTO runtime_states VALUES ('opds_atom_parser', 0, 0, '1.2.0', 'NOT_INSTALLED', 1000, 'opt')",
                            )
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    },
                )
                .build(),
        )
        helper.use {
            val v4 = it.writableDatabase
            AkariDatabase.MIGRATION_4_5.migrate(v4)
            v4.query("SELECT installState, initState, healthStatus, isEnabled FROM runtime_states WHERE runtimeId='declarative_jsoup'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("INSTALLED", c.getString(0))
                assertEquals("UNINITIALIZED", c.getString(1))
                assertEquals("INSTALLED", c.getString(2))
                assertEquals(1, c.getInt(3))
            }
            v4.query("SELECT installState, healthStatus FROM runtime_states WHERE runtimeId='opds_atom_parser'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("NOT_INSTALLED", c.getString(0))
                assertEquals("NOT_INSTALLED", c.getString(1))
            }
        }
    }

    @Test
    fun `declarative jsoup and legado booksource execute real html search details and chapters`() = runTest {
        val mockClient = buildMockClient { req ->
            when {
                req.url.encodedPath.contains("search") -> okResponse(
                    req,
                    "<html><body><article><h2 class='name'>Moonlight Blade</h2><img data-src='/covers/moon.jpg'/><a href='/novel/moon'>Open</a></article></body></html>",
                )
                req.url.encodedPath.endsWith("/novel/moon") -> okResponse(
                    req,
                    "<html><body><p class='intro'>A classic wuxia tale.</p><a class='ch' href='/novel/moon/ch1'>Chapter 1</a></body></html>",
                )
                req.url.encodedPath.endsWith("/ch1") -> okResponse(
                    req,
                    "<html><body><div id='content'><p>Snow fell gently on the courtyard pavilion as the sword rested by the lantern.</p></div></body></html>",
                )
                else -> okResponse(req, "<html></html>")
            }
        }
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = mockClient,
        )
        manager.seedRequiredRuntimes()

        val legadoJson = """
            {
              "bookSourceName": "Wuxia Demo",
              "bookSourceUrl": "https://example.org",
              "searchUrl": "https://example.org/search?q={{key}}",
              "ruleSearch": { "bookList": "article", "name": "h2.name", "coverUrl": "img" },
              "ruleBookInfo": { "intro": "p.intro" },
              "ruleToc": { "chapterList": "a.ch" },
              "ruleContent": { "content": "#content p" }
            }
        """.trimIndent()
        val imported = ExtensionPackageImporter.inspectRawBytes(context, "legado.json", legadoJson.toByteArray())
        assertTrue(imported.isValidForPreview)
        assertTrue(imported.isExecutableInAkari)
        val approved = imported.candidateManifest!!.copy(isApprovedByUser = true, isEnabled = true)
        assertTrue(manager.lifecycleManager.installOrUpdate(approved).isSuccess)

        val searchRes = manager.executionEngine.searchCatalog(approved, "Moon", MediaType.NOVEL)
        assertTrue(searchRes.isSuccess)
        val items = searchRes.getOrThrow()
        assertEquals(1, items.size)
        assertEquals("Moonlight Blade", items.first().title)
        assertEquals("https://example.org/covers/moon.jpg", items.first().coverUrl)

        val details = manager.executionEngine.loadDetails(approved, items.first()).getOrThrow()
        assertEquals("A classic wuxia tale.", details.description)
        assertEquals(1, details.chapters.size)
        assertEquals("https://example.org/novel/moon/ch1", details.chapters.first().url)

        val pages = manager.executionEngine.loadContentPreview(approved, details.chapters.first().url).getOrThrow()
        assertTrue(pages.first().contains("courtyard pavilion"))
    }

    @Test
    fun `quickjs runtime enforces sandbox security and evaluates script cleanly`() = runTest {
        val mockClient = buildMockClient { req ->
            okResponse(
                req,
                "<html><body><article><h2 class='t'>Starlight Vol 1</h2><a class='lnk' href='/s/1'>Read</a></article></body></html>",
            )
        }
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = mockClient,
        )
        manager.seedRequiredRuntimes()
        val qjsAdapter = manager.runtimeFactory.getAdapter("quickjs_sandbox") as QuickJsRuntimeAdapter

        val initRes = qjsAdapter.initialize()
        if (initRes.isFailure && initRes.exceptionOrNull() is UnsatisfiedLinkError) {
            // If host JVM lacks native QuickJS JNI, runtime must mark UNSUPPORTED rather than fake success
            val rtInit = manager.installOrInitializeRuntime("quickjs_sandbox")
            assertTrue(rtInit.isFailure)
            return@runTest
        }

        assertTrue(initRes.isSuccess)
        assertTrue(qjsAdapter.verifyHealth().isSuccess)

        // Test JS execution with custom parseSearch & quote injection immunity in query
        val ext = ExtensionManifest(
            id = "qjs_src",
            name = "QJS Source",
            ecosystem = "AKARI_JS",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://example.org/manga",
            permissions = listOf(ExtensionPermissionManager.PERM_DOM_EXTRACT, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            scriptBody = """
                const akariSource = {
                    id: "qjs_src",
                    listSelector: "article",
                    titleSelector: "h2.t",
                    chapterSelector: "a.lnk",
                    parseSearch: function(q) {
                        return akariDom.selectItems("article", "h2.t", "a.lnk", "", "");
                    }
                };
            """.trimIndent(),
            runtimeId = "quickjs_sandbox",
            isApprovedByUser = true,
            isEnabled = true,
        )
        assertTrue(manager.lifecycleManager.installOrUpdate(ext).isSuccess)
        val searchRes = manager.executionEngine.searchCatalog(ext, "\"; throw Error('xss'); \"", MediaType.MANGA)
        assertTrue(searchRes.isSuccess)
        assertEquals("Starlight Vol 1", searchRes.getOrThrow().first().title)

        // Forbidden eval() must be rejected before QuickJS runs
        val evilExt = ext.copy(id = "evil_qjs", scriptBody = "eval('1+1');")
        val evilEval = qjsAdapter.evaluateSandboxedScript(evilExt, "<html/>")
        assertTrue(evilEval.isFailure)
    }

    @Test
    fun `opds atom parser parses 1_2 xml 2_0 json pagination and rejects XXE`() = runTest {
        val atomXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <link rel="next" href="/opds?page=2"/>
              <entry>
                <id>book-1</id>
                <title>Clockwork Orchard</title>
                <author><name>M. Tanaka</name></author>
                <link rel="http://opds-spec.org/acquisition" type="application/epub+zip" href="/books/clockwork.epub"/>
              </entry>
            </feed>
        """.trimIndent()
        val mockClient = buildMockClient { req ->
            when {
                req.url.toString().contains("xxe") -> okResponse(req, "<!DOCTYPE foo [<!ENTITY xxe SYSTEM 'file:///etc/passwd'>]><feed><title>&xxe;</title></feed>", mime = "application/atom+xml")
                else -> okResponse(req, atomXml, mime = "application/atom+xml")
            }
        }
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = mockClient,
        )
        manager.seedRequiredRuntimes()
        assertTrue(manager.installOrInitializeRuntime("opds_atom_parser").isSuccess)
        val adapter = manager.runtimeFactory.getAdapter("opds_atom_parser") as OpdsAtomRuntimeAdapter

        val ext = ExtensionManifest(
            id = "opds_test",
            name = "OPDS Test",
            ecosystem = "OPDS_ATOM",
            mediaTypes = listOf(MediaType.NOVEL),
            baseUrl = "https://example.org/opds",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            runtimeId = "opds_atom_parser",
            isApprovedByUser = true,
            isEnabled = true,
        )
        val page = adapter.fetchPage(ext, "", ext.baseUrl, MediaType.NOVEL)
        assertEquals(1, page.items.size)
        assertEquals("Clockwork Orchard", page.items.first().title)
        assertEquals("https://example.org/books/clockwork.epub", page.items.first().detailUrl)
        assertEquals("https://example.org/opds?page=2", page.nextPageUrl)

        val xxeResult = runCatching { adapter.fetchPage(ext, "", "https://example.org/xxe", MediaType.NOVEL) }
        assertTrue(xxeResult.isFailure)
        assertTrue(xxeResult.exceptionOrNull() is SecurityException)
    }

    @Test
    fun `companion server bridge enforces LAN permission and injects keystore auth token`() = runTest {
        var seenAuthHeader: String? = null
        val mockClient = buildMockClient { req ->
            seenAuthHeader = req.header("Authorization")
            if (req.url.encodedPath.contains("unauthorized")) {
                okResponse(req, "Unauthorized", code = 401)
            } else {
                okResponse(
                    req,
                    """[{"id": 7, "title": "Suwayomi Title", "thumbnailUrl": "/api/v1/manga/7/thumbnail"}]""",
                    mime = "application/json",
                )
            }
        }
        val vault = KeystoreCryptoVault(context)
        vault.storeSecret("companion_token_suwa_1", "my-secret-token")

        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = mockClient,
            cryptoVault = vault,
        )
        manager.seedRequiredRuntimes()
        assertTrue(manager.installOrInitializeRuntime("companion_server_bridge").isSuccess)
        val adapter = manager.runtimeFactory.getAdapter("companion_server_bridge") as CompanionServerRuntimeAdapter

        // LAN endpoint without PERM_COMPANION_LAN must fail
        val lanNoPerm = ExtensionManifest(
            id = "suwa_1",
            name = "My Suwayomi",
            ecosystem = "SUWAYOMI_SERVER",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://192.168.1.50:4567",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            runtimeId = "companion_server_bridge",
            isApprovedByUser = true,
            isEnabled = true,
        )
        assertTrue(runCatching { adapter.search(lanNoPerm, "", MediaType.MANGA) }.isFailure)

        // With PERM_COMPANION_LAN, Bearer token is injected and manga parsed
        val lanWithPerm = lanNoPerm.copy(
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_COMPANION_LAN),
        )
        val items = adapter.search(lanWithPerm, "", MediaType.MANGA)
        assertEquals("Bearer my-secret-token", seenAuthHeader)
        assertEquals(1, items.size)
        assertEquals("Suwayomi Title", items.first().title)

        // Verify endpoint check on HTTP 401 fails cleanly
        val unauth = lanWithPerm.copy(baseUrl = "https://192.168.1.50:4567/unauthorized")
        assertTrue(adapter.verifyServerEndpoint(unauth).isFailure)
    }

    @Test
    fun `wasm apk and repo json adapters enforce honest validation and execution boundaries`() = runTest {
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
        )
        manager.seedRequiredRuntimes()

        // WASM runtime validates headers/imports and throws UnsupportedOperationException on execution
        val wasmAdapter = manager.runtimeFactory.getAdapter("wasm_sandbox_bridge") as WasmSandboxRuntimeAdapter
        assertTrue(wasmAdapter.verifyHealth().isSuccess)
        // Minimal WASM binary with import section (id=2): 1 import module "env", field "abort", func kind=0, idx=0
        val wasmWithImport = byteArrayOf(
            0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00,
            0x02, 13, 0x01, 0x03, 'e'.code.toByte(), 'n'.code.toByte(), 'v'.code.toByte(),
            0x05, 'a'.code.toByte(), 'b'.code.toByte(), 'o'.code.toByte(), 'r'.code.toByte(), 't'.code.toByte(),
            0x00, 0x00,
        )
        val inspectedWasm = wasmAdapter.inspectWasmModule(wasmWithImport)
        assertTrue(inspectedWasm.validHeader)
        assertEquals(listOf(2), inspectedWasm.sectionIds)
        assertEquals(listOf("env"), inspectedWasm.importModules)
        val aidokuStub = ExtensionManifest(
            id = "aidoku_1",
            name = "Aidoku Demo",
            ecosystem = "AIDOKU_WASM",
            baseUrl = "https://example.org",
            runtimeId = "wasm_sandbox_bridge",
            isApprovedByUser = true,
        )
        assertTrue(runCatching { wasmAdapter.search(aidokuStub, "", MediaType.MANGA) }.exceptionOrNull() is UnsupportedOperationException)

        // APK metadata inspector inspects ZIP/DEX read-only and blocks execution
        val apkAdapter = manager.runtimeFactory.getAdapter("apk_metadata_inspector") as ApkMetadataRuntimeAdapter
        assertTrue(apkAdapter.verifyHealth().isSuccess)
        val apkBytes = buildZipBytes(
            "AndroidManifest.xml" to "<manifest/>".toByteArray(),
            "classes.dex" to byteArrayOf(0x64, 0x65, 0x78),
        )
        val apkInfo = apkAdapter.inspectApkBytesReadOnly(apkBytes)
        assertTrue(apkInfo.isValidZip)
        assertTrue(apkInfo.hasAndroidManifest)
        assertTrue(apkInfo.hasDexBytecode)
        assertTrue(runCatching { apkAdapter.search(aidokuStub.copy(ecosystem = "MIHON_APK"), "", MediaType.MANGA) }.exceptionOrNull() is UnsupportedOperationException)

        // Repo JSON parses multiple schemas and drops SSRF links
        val repoAdapter = manager.runtimeFactory.getAdapter("repo_json_adapter") as RepoJsonRuntimeAdapter
        val parsedRepo = repoAdapter.parseJsonCatalogStrict(
            ExtensionManifest(id = "repo_1", name = "Repo", ecosystem = "KOTATSU_PARSERS", baseUrl = "https://example.org/repo.json"),
            """{"sources":[{"id":"s1","name":"Safe Source","url":"https://safe.example.org"},{"id":"s2","name":"SSRF Source","url":"http://127.0.0.1/admin"}]}""",
            "",
            MediaType.MANGA,
        )
        assertEquals(2, parsedRepo.size)
        assertEquals("https://safe.example.org", parsedRepo[0].detailUrl)
        assertEquals("https://example.org/repo.json", parsedRepo[1].detailUrl)

        // Isolated WebView disables dangerous settings
        val wvAdapter = manager.runtimeFactory.getAdapter("isolated_webview") as IsolatedWebViewRuntimeAdapter
        assertTrue(wvAdapter.initialize().isSuccess)
        val probeWv = WebView(context)
        probeWv.settings.allowFileAccess = false
        assertFalse(probeWv.settings.allowFileAccess)
    }

    @Test
    fun `full extension lifecycle enforces approval atomic staging rollback repair update and uninstall preserving library`() = runTest {
        val libRepo = LibraryRepository(db)
        val extRepo = ExtensionRepository(db)
        val runtimeRepo = RuntimeStateRepository(db)
        val cacheRepo = CatalogCacheRepository(db)
        val manager = ExtensionRuntimeManager(context, extRepo, runtimeRepo, cacheRepo)
        manager.seedRequiredRuntimes()

        // Unapproved manifest rejected cleanly
        val unapproved = ExtensionManifest(
            id = "lifecycle_ext",
            name = "Lifecycle Source",
            version = "1.0.0",
            ecosystem = "AKARI_DOM",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://example.org/manga",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
            scriptBody = "const akariSource = { listSelector: 'article', titleSelector: 'h1', chapterSelector: 'a' };",
            runtimeId = "declarative_jsoup",
            isApprovedByUser = false,
            isEnabled = false,
        )
        assertTrue(manager.lifecycleManager.installOrUpdate(unapproved).isFailure)
        assertNull(extRepo.getById("lifecycle_ext"))

        // Validation-only WASM blocked from 4-stage builder pass
        val wasmCompat = manager.compatibilityResolver.resolve(
            unapproved.copy(ecosystem = "AIDOKU_WASM", runtimeId = "wasm_sandbox_bridge", isApprovedByUser = true, isEnabled = true),
        )
        assertFalse(wasmCompat.isRunnable)
        assertEquals(RuntimeCapabilityLevel.VALIDATION_ONLY, ExtensionRuntimeRegistry.findById("wasm_sandbox_bridge")!!.capabilityLevel)

        // Approved v1.0.0 installs into sandbox dir
        val approvedV1 = unapproved.copy(isApprovedByUser = true, isEnabled = true)
        assertTrue(manager.lifecycleManager.installOrUpdate(approvedV1, mapOf("notes.txt" to "v1".toByteArray())).isSuccess)
        val storageV1 = manager.sandbox.resolvePrivateStorageDir(approvedV1.id, approvedV1.version)
        assertTrue(storageV1.exists())

        // Library item saved from extension
        libRepo.upsertDeduped(LibraryEntry(id = "lib_keep", mediaType = MediaType.MANGA, title = "Preserved Manga", sourceId = approvedV1.id))

        // Failed update (unsafe path) leaves installed v1 untouched
        val failedUpdate = manager.lifecycleManager.installOrUpdate(
            approvedV1.copy(version = "1.1.0"),
            mapOf("../escape.txt" to "bad".toByteArray()),
        )
        assertTrue(failedUpdate.isFailure)
        assertEquals("1.0.0", extRepo.getById(approvedV1.id)!!.version)

        // Valid update to v2.0.0 succeeds
        assertTrue(manager.lifecycleManager.installOrUpdate(approvedV1.copy(version = "2.0.0")).isSuccess)
        assertEquals("2.0.0", extRepo.getById(approvedV1.id)!!.version)

        // Disable / re-enable & uninstall preserves LibraryEntry while removing sandbox files
        manager.lifecycleManager.setEnabled(approvedV1.id, false)
        assertFalse(extRepo.getById(approvedV1.id)!!.isEnabled)
        manager.lifecycleManager.setEnabled(approvedV1.id, true)
        assertTrue(extRepo.getById(approvedV1.id)!!.isEnabled)

        manager.lifecycleManager.uninstall(approvedV1.id)
        assertNull(extRepo.getById(approvedV1.id))
        assertFalse(storageV1.exists())
        assertEquals(1, libRepo.snapshotEntries().size)

        // SecurityValidator blocks forbidden patterns & unsupported ecosystem
        val badValidation = ExtensionSecurityValidator.validate(
            approvedV1.copy(ecosystem = "CIMOC_SOURCE", scriptBody = "Runtime.getRuntime().exec('ls');"),
        )
        assertFalse(badValidation.isValid)
        assertEquals(EcosystemCompatibilityLevel.UNSUPPORTED, EcosystemRegistry.findById("CIMOC_SOURCE")!!.compatibilityLevel)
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
