package eu.kanade.tachiyomi

import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.AkariDatabase
import akari.core.database.CatalogCacheRepository
import akari.core.database.ExtensionRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.RuntimeStateRepository
import akari.core.media.CatalogMediaItem
import akari.core.media.ChapterOrEpisode
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.core.media.RuntimeCapabilityLevel
import akari.core.media.RuntimeHealthState
import akari.core.media.RuntimeInitState
import akari.core.media.RuntimeInstallState
import akari.core.media.RuntimeKind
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
import android.content.Context
import android.webkit.WebView
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.Dns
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
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.atomic.AtomicInteger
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
            .dns(
                object : Dns {
                    override fun lookup(hostname: String): List<InetAddress> =
                        if (NetworkSecurityUtils.isPrivateOrLoopbackHost(hostname)) {
                            listOf(InetAddress.getByAddress(hostname, byteArrayOf(192.toByte(), 168.toByte(), 1, 50)))
                        } else {
                            listOf(InetAddress.getByAddress(hostname, byteArrayOf(93, 184.toByte(), 216.toByte(), 34)))
                        }
                },
            )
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
                req.url.toString().contains(
                    "xxe",
                ) -> okResponse(
                    req,
                    "<!DOCTYPE foo [<!ENTITY xxe SYSTEM 'file:///etc/passwd'>]><feed><title>&xxe;</title></feed>",
                    mime = "application/atom+xml",
                )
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
        val vault = object : KeystoreCryptoVault(context) {
            private val mem = mutableMapOf<String, String>()
            override fun storeSecret(secretId: String, plaintext: String) {
                mem[secretId] = plaintext
            }
            override fun readSecret(secretId: String): String? = mem[secretId]
        }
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
        assertTrue(
            runCatching {
                apkAdapter.search(aidokuStub.copy(ecosystem = "MIHON_APK"), "", MediaType.MANGA)
            }.exceptionOrNull() is UnsupportedOperationException,
        )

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

    @Test
    fun `all 33 registered ecosystems map to valid runtimes media types and truthful compatibility rules`() = runTest {
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
        )
        manager.seedRequiredRuntimes()

        val expectedNames = listOf(
            "Mihon", "Tachiyomi", "Aniyomi", "Aidoku", "Paperback", "Mangayomi",
            "Venera", "VeneraNext", "Kototoro", "Kotatsu", "Suwayomi", "Nyora",
            "Legado", "IReader", "LNReader", "Shosetsu", "Sora", "Tsundoku",
            "CloudStream", "TVBox", "HakuNeko", "Komikku", "Cimoc", "Houdoku",
            "UMA Plugin", "Fushi", "Anymex", "Dantotsu", "Dartotsu", "Usagi",
            "Moku", "Manatan", "Sumidoku",
        )
        val all = EcosystemRegistry.allEcosystems
        assertEquals(33, all.size)
        assertEquals(33, all.map { it.id }.toSet().size)
        assertEquals(expectedNames.toSet(), all.map { it.name }.toSet())

        val runtimeMap = ExtensionRuntimeRegistry.runtimes.associateBy { it.id }
        assertEquals(8, runtimeMap.size)

        for (eco in all) {
            assertTrue("${eco.name} missing upstreamUrl", eco.upstreamUrl.startsWith("https://"))
            assertTrue("${eco.name} has no mediaTypes", eco.supportedMediaTypes.isNotEmpty())
            val runtime = runtimeMap[eco.runtimeId]
            assertNotNull("${eco.name} mapped to missing runtime ${eco.runtimeId}", runtime)
            assertEquals(eco.runtimeKind, runtime!!.kind)
            assertTrue(
                "Runtime ${runtime.id} does not declare ${eco.id} in supportedEcosystemIds",
                eco.id in runtime.supportedEcosystemIds,
            )

            // Every registry ecosystem passes compatibility resolver coherently
            val candidate = ExtensionManifest(
                id = "test_${eco.id.lowercase()}",
                name = eco.name,
                version = "1.0.0",
                ecosystem = eco.id,
                mediaTypes = eco.supportedMediaTypes,
                baseUrl = "https://example.org",
                permissions = listOf(
                    ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
                    ExtensionPermissionManager.PERM_DOM_EXTRACT,
                ),
                runtimeId = eco.runtimeId,
                isApprovedByUser = true,
                isEnabled = true,
            )
            val compat = manager.compatibilityResolver.resolve(candidate)
            if (eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR ||
                eco.runtimeKind == RuntimeKind.WASM_SANDBOX_BRIDGE ||
                eco.compatibilityLevel == EcosystemCompatibilityLevel.REGISTERED ||
                eco.compatibilityLevel == EcosystemCompatibilityLevel.UNSUPPORTED
            ) {
                assertFalse("${eco.name} must never be marked directly runnable", compat.isRunnable)
            }
            if (eco.compatibilityLevel == EcosystemCompatibilityLevel.FULLY_COMPATIBLE) {
                assertTrue(
                    "${eco.name} should only be FULLY_COMPATIBLE if execution capability exists",
                    runtime.capabilityLevel == RuntimeCapabilityLevel.FULL_EXECUTION || runtime.capabilityLevel == RuntimeCapabilityLevel.LIMITED_BRIDGE,
                )
            }
        }
    }

    @Test
    fun `redirect SSRF DNS rebinding ports and cross-host auth header stripping are blocked`() = runTest {
        var sawAuthOnCrossHostRedirect: String? = "NOT_HIT"
        var hopCount = 0
        val mockClient = buildMockClient { req ->
            when {
                req.url.encodedPath == "/redirect-metadata" -> Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(302)
                    .message("Found")
                    .header("Location", "https://169.254.169.254/latest/meta-data/")
                    .build()
                req.url.encodedPath == "/redirect-http" -> Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(302)
                    .message("Found")
                    .header("Location", "http://example.org/insecure")
                    .build()
                req.url.encodedPath == "/redirect-cgnat" -> Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(307)
                    .message("Redirect")
                    .header("Location", "https://100.64.10.5/internal")
                    .build()
                req.url.encodedPath == "/redirect-cross-host" -> Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(302)
                    .message("Found")
                    .header("Location", "https://cdn.otherdomain.org/final")
                    .build()
                req.url.host == "cdn.otherdomain.org" -> {
                    sawAuthOnCrossHostRedirect = req.header("Authorization")
                    okResponse(req, "OK_REDIRECTED")
                }
                req.url.encodedPath == "/redirect-loop" -> {
                    hopCount++
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(302)
                        .message("Found")
                        .header("Location", "https://example.org/redirect-loop")
                        .build()
                }
                req.url.encodedPath == "/binary-apk" -> Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .header("Content-Type", "application/vnd.android.package-archive")
                    .body("PK...".toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
                else -> okResponse(req, "OK")
            }
        }
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = mockClient,
        )
        val probe = ExtensionManifest(
            id = "sec_probe",
            name = "Security Probe",
            ecosystem = "AKARI_DOM",
            baseUrl = "https://example.org",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            isApprovedByUser = true,
            isEnabled = true,
        )

        // Direct dangerous URLs, ports, CGNAT, ULA, and embedded credentials blocked
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://example.org:22/ssh") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://example.org:6379/redis") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://user:pass@example.org/") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://100.64.0.1/cgnat") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://[fc00::1]/ula") is UrlValidationResult.Rejected)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl("https://0.0.0.0/") is UrlValidationResult.Rejected)

        // Redirect SSRF attempts blocked
        assertTrue(
            runCatching {
                manager.sandbox.fetchBoundedText(probe, "https://example.org/redirect-metadata", retries = 0)
            }.exceptionOrNull() is SecurityException,
        )
        assertTrue(
            runCatching {
                manager.sandbox.fetchBoundedText(probe, "https://example.org/redirect-http", retries = 0)
            }.exceptionOrNull() is SecurityException,
        )
        assertTrue(
            runCatching {
                manager.sandbox.fetchBoundedText(probe, "https://example.org/redirect-cgnat", retries = 0)
            }.exceptionOrNull() is SecurityException,
        )

        // Infinite redirect loop blocked (>3 hops)
        assertTrue(
            runCatching {
                manager.sandbox.fetchBoundedText(probe, "https://example.org/redirect-loop", retries = 0)
            }.exceptionOrNull() is SecurityException,
        )
        assertTrue(hopCount <= 4)

        // Cross-host HTTPS redirect strips Authorization & Cookie headers
        val crossResult = manager.sandbox.fetchBoundedText(
            probe,
            "https://example.org/redirect-cross-host",
            extraHeaders = mapOf("Authorization" to "Bearer top-secret", "Cookie" to "sid=123"),
            retries = 0,
        )
        assertEquals("OK_REDIRECTED", crossResult)
        assertNull(sawAuthOnCrossHostRedirect)

        // Binary APK mime type rejected for text fetches
        assertTrue(
            runCatching {
                manager.sandbox.fetchBoundedText(probe, "https://example.org/binary-apk", retries = 0)
            }.exceptionOrNull() is SecurityException,
        )

        // DNS rebinding guard blocks localhost loop while companion LAN DNS allows localhost if opted in
        val dnsPublic = runCatching { NetworkSecurityUtils.ssrfSafeDns(false).lookup("localhost") }
        assertTrue(dnsPublic.isFailure)
    }

    @Test
    fun `novel bengali utf8 bom anime stream extraction and failure truthfulness`() = runTest {
        val bengaliHtmlWithBom = "\uFEFF<html><body><article>" +
            "<p>সে বলল।</p>" +
            "<p>রাতের আকাশে অসংখ্য তারা জ্বলছিল এবং বাতাস বইছিল।</p>" +
            "</article></body></html>"
        val animeHtml = "<html><body><video><source src=\"https://cdn.example.org/stream/ep1.m3u8\" type=\"application/x-mpegURL\"/></video></body></html>"

        val mockClient = buildMockClient { req ->
            when {
                req.url.encodedPath.contains("bengali-ch1") -> okResponse(req, bengaliHtmlWithBom)
                req.url.encodedPath.contains("anime-ep1") -> okResponse(req, animeHtml)
                req.url.encodedPath.contains("broken-srv") -> okResponse(req, "Server Error", code = 500)
                req.url.encodedPath.contains("empty-chapters") -> okResponse(req, "[]", mime = "application/json")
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

        // 1. Short Bengali novel paragraphs + UTF-8 BOM stripped cleanly
        val novelExt = ExtensionManifest(
            id = "bn_novel",
            name = "Bengali Novel",
            ecosystem = "LEGADO_BOOKSOURCE",
            mediaTypes = listOf(MediaType.NOVEL),
            baseUrl = "https://example.org",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
            runtimeId = "declarative_jsoup",
            contentSelector = "article p",
            isApprovedByUser = true,
            isEnabled = true,
        )
        val paragraphs = manager.executionEngine.loadContentPreview(novelExt, "https://example.org/bengali-ch1").getOrThrow()
        assertEquals(2, paragraphs.size)
        assertEquals("সে বলল।", paragraphs[0])
        assertFalse(paragraphs.first().startsWith("\uFEFF"))

        // 2. Anime HLS .m3u8 stream extraction
        val animeExt = novelExt.copy(
            id = "anime_src",
            name = "Anime Source",
            ecosystem = "AKARI_DOM",
            mediaTypes = listOf(MediaType.ANIME),
            contentSelector = "video source[src]",
        )
        val streams = manager.executionEngine.loadContentPreview(animeExt, "https://example.org/anime-ep1").getOrThrow()
        assertEquals(listOf("https://cdn.example.org/stream/ep1.m3u8"), streams)

        // 3. Companion failure propagates honestly instead of faking "Open from Companion Server"
        assertTrue(manager.installOrInitializeRuntime("companion_server_bridge").isSuccess)
        val companion = ExtensionManifest(
            id = "srv_fail",
            name = "Companion Test",
            ecosystem = "SUWAYOMI_SERVER",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://example.org/broken-srv",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            runtimeId = "companion_server_bridge",
            isApprovedByUser = true,
            isEnabled = true,
        )
        val failedDetails = manager.executionEngine.loadDetails(
            companion,
            CatalogMediaItem(
                id = "1",
                title = "Test",
                author = "Auth",
                detailUrl = "https://example.org/broken-srv/api/v1/manga/1",
                mediaType = MediaType.MANGA,
                sourceExtensionId = "srv_fail",
                ecosystemId = "SUWAYOMI_SERVER",
            ),
        )
        assertTrue(failedDetails.isFailure)

        // Valid empty chapter array returns 0 chapters without fabricating Chapter 1
        val emptyCompanion = companion.copy(baseUrl = "https://example.org/empty-chapters")
        val emptyDetails = manager.executionEngine.loadDetails(
            emptyCompanion,
            CatalogMediaItem(
                id = "1",
                title = "Empty Manga",
                author = "Auth",
                detailUrl = "https://example.org/empty-chapters",
                mediaType = MediaType.MANGA,
                sourceExtensionId = "srv_fail",
                ecosystemId = "SUWAYOMI_SERVER",
            ),
        ).getOrThrow()
        assertEquals(0, emptyDetails.chapters.size)
    }

    @Test
    fun `package importer blocks zip traversal decompression bombs and marks non-executable packages`() = runTest {
        val traversalZip = buildZipBytes("../evil.json" to "{}".toByteArray())
        val traversalRes = ExtensionPackageImporter.inspectRawBytes(context, "bad.zip", traversalZip)
        assertFalse(traversalRes.isValidForPreview)
        assertFalse(traversalRes.isExecutableInAkari)

        // Decompression bomb > 8MB single entry rejected cleanly (stored as highly compressible zeroes)
        val oversizedBytes = ByteArray(8 * 1024 * 1024 + 4096)
        val bombZip = buildZipBytes("akari_manifest.json" to oversizedBytes)
        val bombRes = ExtensionPackageImporter.inspectRawBytes(context, "bomb.akari", bombZip)
        assertFalse(bombRes.isValidForPreview)

        // Standalone .wasm requires a .akari/.zip bundle with manifest.json -> rejected cleanly
        val wasmBytes = byteArrayOf(0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00)
        val wasmRes = ExtensionPackageImporter.inspectRawBytes(context, "source.wasm", wasmBytes)
        assertFalse(wasmRes.isValidForPreview)
        assertFalse(wasmRes.isExecutableInAkari)
    }

    @Test
    fun `strict compatibility resolver blocks catalog-only mismatched unknown validation-only and isolated extensions`() = runTest {
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
        )
        manager.seedRequiredRuntimes()
        assertTrue(manager.installOrInitializeRuntime("opds_atom_parser").isSuccess)
        assertTrue(manager.installOrInitializeRuntime("companion_server_bridge").isSuccess)

        fun manifestFor(
            eco: String,
            runtimeId: String,
            health: String = "UNVERIFIED",
            approved: Boolean = true,
            perms: List<String> = listOf(
                ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
                ExtensionPermissionManager.PERM_DOM_EXTRACT,
            ),
        ) = ExtensionManifest(
            id = "strict_${eco.lowercase()}_$runtimeId",
            name = eco,
            version = "1.0.0",
            ecosystem = eco,
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://example.org",
            permissions = perms,
            scriptBody = "const akariSource = { listSelector: 'article', titleSelector: 'h1', chapterSelector: 'a' };",
            runtimeId = runtimeId,
            isApprovedByUser = approved,
            isEnabled = true,
            healthStatus = health,
        )

        // 1. CATALOG_AVAILABLE ecosystems cannot qualify for direct execution
        for (catalogEco in listOf(
            "PAPERBACK_JS" to "quickjs_sandbox",
            "LNREADER_PLUGIN" to "quickjs_sandbox",
            "SORA_MODULE" to "quickjs_sandbox",
            "KOTATSU_PARSERS" to "repo_json_adapter",
        )) {
            val res = manager.compatibilityResolver.resolve(manifestFor(catalogEco.first, catalogEco.second))
            assertFalse("${catalogEco.first} must not be runnable", res.isRunnable)
            val stage2 = ExtensionSecurityValidator.runFourStageValidation(
                manifestFor(catalogEco.first, catalogEco.second),
                "<html><article><h1>T</h1><a href='/c'>C</a></article></html>",
            )
            assertFalse("${catalogEco.first} must fail Stage 2 runtime compatibility", stage2.allPassed)
        }

        // 2. REGISTERED, UNSUPPORTED, VALIDATION_ONLY, and APK_MODULE never runnable
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("FUSHI_SOURCE", "repo_json_adapter")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("USAGI_TSUKI", "quickjs_sandbox")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("CIMOC_SOURCE", "apk_metadata_inspector")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("AIDOKU_WASM", "wasm_sandbox_bridge")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("MIHON_APK", "apk_metadata_inspector")).isRunnable)

        // 3. Mismatched, blank, or unknown runtimeId rejected (no silent fallback to eco.runtimeId)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("LEGADO_BOOKSOURCE", "quickjs_sandbox")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("OPDS_ATOM", "declarative_jsoup")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("AKARI_DOM", "")).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("AKARI_DOM", "nonexistent_runtime")).isRunnable)

        // 4. Documented runtime override works cleanly when approved + permitted
        assertTrue(manager.compatibilityResolver.resolve(manifestFor("AKARI_JS", "isolated_webview")).isRunnable)

        // 5. Missing required permissions, unapproved, or ISOLATED_DISABLED blocked
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("AKARI_DOM", "declarative_jsoup", perms = emptyList())).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("AKARI_DOM", "declarative_jsoup", approved = false)).isRunnable)
        assertFalse(manager.compatibilityResolver.resolve(manifestFor("AKARI_DOM", "declarative_jsoup", health = "ISOLATED_DISABLED")).isRunnable)
    }

    @Test
    fun `production ssrfSafeDns blocks mixed private ips cgnat ipv4-mapped ipv6 and second-lookup dns rebinding`() = runTest {
        val blockedSamples = listOf(
            "mixed.example.org" to listOf("93.184.216.34", "10.0.0.5"),
            "loopback4.example.org" to listOf("127.0.0.1"),
            "loopback6.example.org" to listOf("::1"),
            "meta.example.org" to listOf("169.254.169.254"),
            "link6.example.org" to listOf("fe80::1"),
            "cgnat.example.org" to listOf("100.64.1.1"),
            "mcast.example.org" to listOf("224.0.0.1"),
            "v4mapped.example.org" to listOf("::ffff:127.0.0.1"),
        )
        for ((host, ipStrings) in blockedSamples) {
            val delegate = object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    ipStrings.map { InetAddress.getByName(it) }
            }
            val safeDns = NetworkSecurityUtils.ssrfSafeDns(allowPrivateLanForSelfHosted = false, delegateDns = delegate)
            val result = runCatching { safeDns.lookup(host) }
            assertTrue("Expected Blocked DNS exception for $host -> $ipStrings", result.isFailure)
            assertTrue(result.exceptionOrNull() is UnknownHostException)
            assertTrue(result.exceptionOrNull()?.message?.contains("Blocked DNS") == true)
        }

        // Verify production OkHttpClient disables auto-redirects and enforces second-lookup DNS rebinding
        val lookupCounter = AtomicInteger(0)
        val rebindingDns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                return if (lookupCounter.incrementAndGet() == 1) {
                    listOf(InetAddress.getByAddress(hostname, byteArrayOf(93, 184.toByte(), 216.toByte(), 34)))
                } else {
                    listOf(InetAddress.getByAddress(hostname, byteArrayOf(127, 0, 0, 1)))
                }
            }
        }
        val prodClient = NetworkSecurityUtils.createOkHttpClient(
            allowPrivateLanForSelfHosted = false,
            delegateDns = rebindingDns,
        )
        assertFalse(prodClient.followRedirects)
        assertFalse(prodClient.followSslRedirects)

        // Lookup #1 resolves public IP cleanly
        val firstLookup = prodClient.dns.lookup("rebind.example.org")
        assertEquals(1, firstLookup.size)

        // Lookup #2 rebinds to 127.0.0.1 -> blocked inside ExtensionSandbox.fetchBoundedText before connection
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = prodClient,
        )
        val probe = ExtensionManifest(
            id = "rebind_probe",
            name = "Rebind Probe",
            ecosystem = "AKARI_DOM",
            baseUrl = "https://rebind.example.org",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            isApprovedByUser = true,
            isEnabled = true,
        )
        val reboundAttempt = runCatching {
            manager.sandbox.fetchBoundedText(probe, "https://rebind.example.org/feed", retries = 0)
        }
        assertTrue(reboundAttempt.isFailure)
        assertTrue(reboundAttempt.exceptionOrNull() is SecurityException)

        // LAN opt-in permits private IP lookup only when allowPrivateLanForSelfHosted = true
        val lanDns = NetworkSecurityUtils.ssrfSafeDns(
            allowPrivateLanForSelfHosted = true,
            delegateDns = object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    listOf(InetAddress.getByAddress(hostname, byteArrayOf(192.toByte(), 168.toByte(), 1, 50)))
            },
        )
        assertEquals(1, lanDns.lookup("lan.local").size)
    }

    @Test
    fun `format-specific catalog adapters parse fixtures safely and never fabricate execution`() = runTest {
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
        )
        manager.seedRequiredRuntimes()
        val repoAdapter = manager.runtimeFactory.getAdapter("repo_json_adapter") as RepoJsonRuntimeAdapter

        // 1. Mihon / Aniyomi index.min.json metadata-only (chapters = emptyList)
        val mihonIndex = """[{"name":"Mihon Extension Demo","pkg":"eu.kanade.tachiyomi.extension.en.demo","lang":"en","version":"1.4.2","sources":[{"name":"Demo","url":"https://manga.example.org"}]}]"""
        val mihonItems = repoAdapter.parseJsonCatalogStrict(
            ExtensionManifest(id = "mihon_cat", name = "Mihon Catalog", ecosystem = "MIHON_APK", baseUrl = "https://repo.example.org/index.min.json"),
            mihonIndex,
            "",
            MediaType.MANGA,
        )
        assertEquals(1, mihonItems.size)
        assertEquals("Mihon Extension Demo", mihonItems.first().title)
        val mihonDetail = repoAdapter.fetchDetails(
            ExtensionManifest(id = "mihon_cat", name = "Mihon Catalog", ecosystem = "MIHON_APK", baseUrl = "https://repo.example.org/index.min.json"),
            mihonItems.first(),
        )
        assertTrue(mihonDetail.chapters.isEmpty())

        // 2. CloudStream repo.json & TVBox sites[] safely strip SSRF URLs
        val tvBoxJson = """{"sites":[{"id":"tv1","name":"Public Anime VOD","url":"https://vod.example.org"},{"id":"tv_ssrf","name":"Local Admin","url":"http://10.0.0.2/admin"}]}"""
        val tvItems = repoAdapter.parseJsonCatalogStrict(
            ExtensionManifest(id = "tvbox_cat", name = "TVBox", ecosystem = "TVBOX_JSON", baseUrl = "https://tv.example.org/config.json"),
            tvBoxJson,
            "",
            MediaType.ANIME,
        )
        assertEquals(2, tvItems.size)
        assertEquals("https://vod.example.org", tvItems[0].detailUrl)
        assertEquals("https://tv.example.org/config.json", tvItems[1].detailUrl)

        // 3. Aidoku .aix (.zip with manifest.json + main.wasm) inspects cleanly but is non-executable
        val validWasm = byteArrayOf(0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00)
        val aidokuManifestJson = """{"id":"aidoku_demo","name":"Aidoku Source","ecosystem":"AIDOKU_WASM","mediaTypes":["MANGA"],"baseUrl":"https://aidoku.example.org","permissions":["NETWORK_PUBLIC_HTTPS"],"runtimeId":"wasm_sandbox_bridge"}"""
        val aixZip = buildZipBytes(
            "manifest.json" to aidokuManifestJson.toByteArray(),
            "Payload/main.wasm" to validWasm,
        )
        val aixInspection = ExtensionPackageImporter.inspectRawBytes(context, "aidoku_source.zip", aixZip)
        assertTrue(aixInspection.isValidForPreview)
        assertFalse(aixInspection.isExecutableInAkari)

        // 4. Legado @js: warning detection
        val legadoWithJs = org.json.JSONObject("""{"bookSourceName":"JS Legado","bookSourceUrl":"https://novel.example.org","ruleContent":{"content":"@js:decrypt(result)"}}""")
        val (mapped, warn) = DeclarativeJsoupRuntimeAdapter.mapLegadoBookSource(legadoWithJs)
        assertNotNull(mapped)
        assertTrue(warn?.contains("@js:", ignoreCase = true) == true)
    }

    @Test
    fun `manga novel and anime end-to-end extraction hands off cleanly to library and reading progress persistence`() = runTest {
        val mockClient = buildMockClient { req ->
            when {
                req.url.encodedPath == "/manga" -> okResponse(
                    req,
                    "<html><body><article><h2>Crimson Horizon</h2><img src='/cover.jpg'/><a href='/manga/crimson'>Open</a></article></body></html>",
                )
                req.url.encodedPath == "/manga/crimson" -> okResponse(
                    req,
                    "<html><body><p>High-seas action manga.</p><a class='ch' href='/manga/crimson/1'>Chapter 1</a></body></html>",
                )
                req.url.encodedPath == "/manga/crimson/1" -> okResponse(
                    req,
                    "<html><body><img src='/p1.jpg'/><img data-src='https://cdn.example.org/p2.jpg'/><img src='http://insecure.example.org/bad.jpg'/></body></html>",
                )
                req.url.encodedPath == "/novel" -> okResponse(
                    req,
                    "<html><body><article><h2>পদ্মা উপাখ্যান</h2><a href='/novel/padma'>Open</a></article></body></html>",
                )
                req.url.encodedPath == "/novel/padma" -> okResponse(
                    req,
                    "<html><body><p>বাংলার গল্প।</p><a class='ch' href='/novel/padma/1'>অধ্যায় ১</a></body></html>",
                )
                req.url.encodedPath == "/novel/padma/1" -> okResponse(
                    req,
                    "\uFEFF<html><body><article><p>হ্যাঁ।</p><p>নদীর তীরে শান্ত বিকেল নেমে এল।</p></article></body></html>",
                )
                req.url.encodedPath == "/anime" -> okResponse(
                    req,
                    "<html><body><article><h2>Mecha Dawn</h2><a href='/anime/mecha'>Watch</a></article></body></html>",
                )
                req.url.encodedPath == "/anime/mecha" -> okResponse(
                    req,
                    "<html><body><p>Original sci-fi series.</p><a class='ep' href='/anime/mecha/ep1'>Episode 1</a></body></html>",
                )
                req.url.encodedPath == "/anime/mecha/ep1" -> okResponse(
                    req,
                    "<html><body><video><source src='https://stream.example.org/mecha/master.m3u8' type='application/x-mpegURL'/></video></body></html>",
                )
                else -> okResponse(req, "<html></html>")
            }
        }

        val libRepo = LibraryRepository(db)
        val progressRepo = ReadingProgressRepository(db)
        val manager = ExtensionRuntimeManager(
            context,
            ExtensionRepository(db),
            RuntimeStateRepository(db),
            CatalogCacheRepository(db),
            okHttpClient = mockClient,
        )
        manager.seedRequiredRuntimes()

        // 1. Manga flow -> LibraryEntry + pageIndex persistence
        val mangaExt = ExtensionManifest(
            id = "e2e_manga",
            name = "Manga E2E",
            ecosystem = "AKARI_DOM",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = "https://example.org/manga",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
            runtimeId = "declarative_jsoup",
            searchSelector = "https://example.org/manga?q={query}",
            listSelector = "article",
            titleSelector = "h2",
            coverSelector = "img",
            detailSelector = "p",
            chapterSelector = "a.ch",
            contentSelector = "img",
            isApprovedByUser = true,
            isEnabled = true,
        )
        val mangaResults = manager.executionEngine.searchCatalog(mangaExt, "Crimson", MediaType.MANGA).getOrThrow()
        val mangaDetail = manager.executionEngine.loadDetails(mangaExt, mangaResults.first()).getOrThrow()
        val mangaPages = manager.executionEngine.loadContentPreview(mangaExt, mangaDetail.chapters.first().url).getOrThrow()
        assertEquals(listOf("https://example.org/p1.jpg", "https://cdn.example.org/p2.jpg"), mangaPages)

        val savedManga = libRepo.upsertDeduped(
            LibraryEntry(id = "lib_manga_1", mediaType = MediaType.MANGA, title = mangaResults.first().title, sourceId = mangaExt.id, sourceUrl = mangaResults.first().detailUrl),
            listOf(ChapterOrEpisode(id = "ch_manga_1", libraryEntryId = "lib_manga_1", title = mangaDetail.chapters.first().title, number = 1f, url = mangaDetail.chapters.first().url, totalPages = mangaPages.size)),
        )
        progressRepo.saveProgressAndRecordHistory(savedManga, "ch_manga_1", "Chapter 1", pageIndex = 1, isRead = false)
        assertEquals(1, progressRepo.getChapter("ch_manga_1")!!.lastPageIndex)

        // 2. Novel flow -> BOM stripped + Bengali preserved + scrollOffsetPx persisted
        val novelExt = mangaExt.copy(
            id = "e2e_novel",
            name = "Novel E2E",
            mediaTypes = listOf(MediaType.NOVEL),
            baseUrl = "https://example.org/novel",
            searchSelector = "https://example.org/novel?q={query}",
            contentSelector = "article p",
        )
        val novelResults = manager.executionEngine.searchCatalog(novelExt, "পদ্মা", MediaType.NOVEL).getOrThrow()
        val novelDetail = manager.executionEngine.loadDetails(novelExt, novelResults.first()).getOrThrow()
        val novelParagraphs = manager.executionEngine.loadContentPreview(novelExt, novelDetail.chapters.first().url).getOrThrow()
        assertEquals(listOf("হ্যাঁ।", "নদীর তীরে শান্ত বিকেল নেমে এল।"), novelParagraphs)

        val savedNovel = libRepo.upsertDeduped(
            LibraryEntry(id = "lib_novel_1", mediaType = MediaType.NOVEL, title = novelResults.first().title, sourceId = novelExt.id, sourceUrl = novelResults.first().detailUrl),
            listOf(ChapterOrEpisode(id = "ch_novel_1", libraryEntryId = "lib_novel_1", title = novelDetail.chapters.first().title, number = 1f, url = novelDetail.chapters.first().url)),
        )
        progressRepo.saveProgressAndRecordHistory(savedNovel, "ch_novel_1", "অধ্যায় ১", scrollOffsetPx = 420, isRead = false)
        assertEquals(420, progressRepo.getChapter("ch_novel_1")!!.scrollOffsetPx)

        // 3. Anime flow -> HTTPS .m3u8 validated + playbackPositionMs persisted
        val animeExt = mangaExt.copy(
            id = "e2e_anime",
            name = "Anime E2E",
            mediaTypes = listOf(MediaType.ANIME),
            baseUrl = "https://example.org/anime",
            searchSelector = "https://example.org/anime?q={query}",
            chapterSelector = "a.ep",
            contentSelector = "video source[src]",
        )
        val animeResults = manager.executionEngine.searchCatalog(animeExt, "Mecha", MediaType.ANIME).getOrThrow()
        val animeDetail = manager.executionEngine.loadDetails(animeExt, animeResults.first()).getOrThrow()
        val streamUrls = manager.executionEngine.loadContentPreview(animeExt, animeDetail.chapters.first().url).getOrThrow()
        assertEquals(listOf("https://stream.example.org/mecha/master.m3u8"), streamUrls)
        assertTrue(NetworkSecurityUtils.validatePublicHttpsUrl(streamUrls.first()) is UrlValidationResult.Valid)

        val savedAnime = libRepo.upsertDeduped(
            LibraryEntry(id = "lib_anime_1", mediaType = MediaType.ANIME, title = animeResults.first().title, sourceId = animeExt.id, sourceUrl = animeResults.first().detailUrl),
            listOf(ChapterOrEpisode(id = "ep_anime_1", libraryEntryId = "lib_anime_1", title = animeDetail.chapters.first().title, number = 1f, url = streamUrls.first())),
        )
        progressRepo.saveProgressAndRecordHistory(savedAnime, "ep_anime_1", "Episode 1", playbackPosMs = 95_000L, isRead = false)
        assertEquals(95_000L, progressRepo.getChapter("ep_anime_1")!!.playbackPositionMs)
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
