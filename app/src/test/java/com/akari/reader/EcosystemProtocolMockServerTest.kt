package com.akari.reader

import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.model.UniversalRepositoryManifest
import com.akari.reader.ecosystem.AkariUniversalEcosystemManager
import com.akari.reader.ecosystem.EcosystemCompatibilityStage
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemCredentials
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.VerificationType
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EcosystemProtocolMockServerTest {

    private lateinit var server: MockWebServer
    private lateinit var manager: AkariUniversalEcosystemManager
    private lateinit var baseUrl: String

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        baseUrl = server.url("/").toString().trimEnd('/')
        manager = AkariUniversalEcosystemManager()
    }

    @After
    fun tearDown() {
        manager.runtimeManager.disposeAll()
        server.shutdown()
    }

    @Test
    fun httpClientRejectsSsrfPrivateLanAndStripsAuthHeadersOnCrossOriginRedirects() = runTest {
        // External plaintext HTTP rejected
        assertTrue(manager.httpClient.validateEndpointUrl("http://external-site.org/api", allowLocalLanHttp = false).isFailure)

        // Embedded URL credentials rejected
        assertTrue(manager.httpClient.validateEndpointUrl("https://user:secretpass@example.org/api", allowLocalLanHttp = true).isFailure)

        // Cloud metadata & unspecified addresses unconditionally blocked even with allowLocalLanHttp = true
        assertTrue(manager.httpClient.validateEndpointUrl("http://169.254.169.254/latest/meta-data", allowLocalLanHttp = true).isFailure)
        assertTrue(manager.httpClient.validateEndpointUrl("http://0.0.0.0:8080/api", allowLocalLanHttp = true).isFailure)
        assertTrue(manager.httpClient.validateEndpointUrl("http://[fe80::1]/api", allowLocalLanHttp = true).isFailure)

        // Private LAN HTTP rejected without opt-in, accepted with allowLocalLanHttp = true
        assertTrue(manager.httpClient.validateEndpointUrl("http://192.168.1.10:8080", allowLocalLanHttp = false).isFailure)
        assertTrue(manager.httpClient.validateEndpointUrl("http://172.16.0.5:8080", allowLocalLanHttp = false).isFailure)
        assertTrue(manager.httpClient.validateEndpointUrl("http://[::1]:8080", allowLocalLanHttp = false).isFailure)
        assertTrue(manager.httpClient.validateEndpointUrl("http://192.168.1.10:8080", allowLocalLanHttp = true).isSuccess)
        assertTrue(manager.httpClient.validateEndpointUrl("http://nas.local:8080", allowLocalLanHttp = true).isSuccess)

        // Secret token redaction
        val secretToken = "super_secret_token_9911"
        val cfg = EcosystemRuntimeConfig(baseUrl = "$baseUrl/missing", apiToken = secretToken)
        assertFalse(cfg.redactedSummary().contains(secretToken))

        server.enqueue(MockResponse().setResponseCode(500).setBody("Internal Error $secretToken"))
        val res = manager.httpClient.getString(ExtensionEcosystem.KOMGA, "$baseUrl/fail", cfg)
        assertTrue(res.isFailure)
        assertFalse(res.exceptionOrNull()?.message.orEmpty().contains(secretToken))

        // Cross-origin redirect strips Authorization / X-API-Key / X-Emby-Token
        val targetServer = MockWebServer()
        targetServer.start()
        try {
            val targetUrl = "http://127.0.0.1:${targetServer.port}/target"
            server.enqueue(MockResponse().setResponseCode(302).addHeader("Location", targetUrl))
            targetServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"ok":true}"""))

            val redirectRes = manager.httpClient.getString(
                ecosystem = ExtensionEcosystem.KOMGA,
                url = "$baseUrl/redirect-start",
                config = EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = secretToken),
                headers = mapOf(
                    "Authorization" to "Bearer $secretToken",
                    "X-API-Key" to secretToken,
                    "X-Emby-Token" to secretToken,
                ),
            )
            assertTrue(redirectRes.isSuccess)
            val recordedTarget = targetServer.takeRequest()
            assertNull(recordedTarget.getHeader("Authorization"))
            assertNull(recordedTarget.getHeader("X-API-Key"))
            assertNull(recordedTarget.getHeader("X-Emby-Token"))
        } finally {
            targetServer.shutdown()
        }
    }

    @Test
    fun komgaRestApiEndToEndVerifySearchChaptersAndPagesWork() = runTest {
        var lastApiKey: String? = null
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                lastApiKey = request.getHeader("X-API-Key")
                val p = request.path.orEmpty()
                return when {
                    p.startsWith("/api/v1/books/book-1/pages") -> MockResponse().setBody(
                        """[{"number":1},{"number":2},{"number":3}]""",
                    )
                    p.contains("/books") -> MockResponse().setBody(
                        """{"content":[{"id":"book-1","name":"Volume 1","number":1,"media":{"pagesCount":3}}]}""",
                    )
                    p.startsWith("/api/v1/series") -> MockResponse().setBody(
                        """{"content":[{"id":"ser-1","name":"Cyber Courier","metadata":{"summary":"Neo-Tokyo sci-fi","publisher":"Akari"}}]}""",
                    )
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        val cfg = EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = "komga-api-key")
        manager.saveConfig(ExtensionEcosystem.KOMGA, cfg).getOrThrow()

        val snap = manager.verifyEcosystemContract(ExtensionEcosystem.KOMGA).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, snap.stage)
        assertTrue(snap.connected)
        assertEquals(VerificationType.FULL_PIPELINE, snap.verificationEvidence?.verificationType)
        assertEquals("komga-api-key", lastApiKey)

        val items = manager.search(ExtensionEcosystem.KOMGA, "komga.server", "Cyber").getOrThrow()
        assertEquals(1, items.size)
        assertEquals("Cyber Courier", items.first().title)

        val units = manager.getUnits(ExtensionEcosystem.KOMGA, items.first()).getOrThrow()
        assertEquals(1, units.size)

        val pages = manager.resolveMangaPages(ExtensionEcosystem.KOMGA, units.first()).getOrThrow()
        assertEquals(3, pages.size)
        assertTrue(pages.first().imageUrl.endsWith("/api/v1/books/book-1/pages/1"))
    }

    @Test
    fun kavitaLanraragiYacreaderAuthAndArchiveFlowsWork() = runTest {
        var lanAuthHeader: String? = null
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val p = request.path.orEmpty()
                return when {
                    p.startsWith("/api/Account/login") || p.startsWith("/api/Plugin/authenticate") ->
                        MockResponse().setBody("""{"token":"jwt-kavita-1"}""")
                    p.startsWith("/api/Library") -> MockResponse().setBody("""[{"id":1,"name":"Main Manga"}]""")
                    p.startsWith("/api/Search/search") -> MockResponse().setBody("""{"series":[{"seriesId":7,"name":"Astrolabe","localizedName":"Astrolabe"}]}""")
                    p.startsWith("/api/Series/volumes") -> MockResponse().setBody("""[{"id":1,"chapters":[{"id":77,"titleName":"Ch. 1","number":"1","pages":2}]}]""")
                    p.startsWith("/api/archives") && p.endsWith("/files") -> MockResponse().setBody("""{"pages":["/api/archives/arc-1/page?page=1","/api/archives/arc-1/page?page=2"]}""")
                    p.startsWith("/api/search") || p.startsWith("/api/archives") -> {
                        lanAuthHeader = request.getHeader("Authorization")
                        MockResponse().setBody("""[{"arcid":"arc-1","title":"LAN Archive","pagecount":2,"tags":"author:K.Mori"}]""")
                    }
                    p.startsWith("/v2/search") -> MockResponse().setBody("""[{"id":"99","title":"YAC Comic"}]""")
                    p.startsWith("/v2/comic/99/pages") -> MockResponse().setBody("""["$baseUrl/p1.jpg","$baseUrl/p2.jpg"]""")
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // Kavita
        manager.saveConfig(ExtensionEcosystem.KAVITA, EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = "k-jwt")).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.KAVITA).getOrThrow().stage)
        val kavitaItems = manager.search(ExtensionEcosystem.KAVITA, "kavita.server", "Astro").getOrThrow()
        assertEquals(1, kavitaItems.size)
        val kavitaUnits = manager.getUnits(ExtensionEcosystem.KAVITA, kavitaItems.first()).getOrThrow()
        assertEquals(2, manager.resolveMangaPages(ExtensionEcosystem.KAVITA, kavitaUnits.first()).getOrThrow().size)
        val kavitaAuth = manager.registry.createAdapter(ExtensionEcosystem.KAVITA)
            .authenticate(EcosystemCredentials(baseUrl, "admin", "secret"))
        assertTrue(kavitaAuth.isSuccess)

        // LANraragi (Base64 Bearer header)
        manager.saveConfig(ExtensionEcosystem.LANRARAGI, EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = "lan-key")).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.LANRARAGI).getOrThrow().stage)
        val lanItems = manager.search(ExtensionEcosystem.LANRARAGI, "lanraragi.server", "LAN").getOrThrow()
        assertEquals("LAN Archive", lanItems.first().title)
        assertTrue(lanAuthHeader?.startsWith("Bearer ") == true)
        val lanUnits = manager.getUnits(ExtensionEcosystem.LANRARAGI, lanItems.first()).getOrThrow()
        assertEquals(2, manager.resolveMangaPages(ExtensionEcosystem.LANRARAGI, lanUnits.first()).getOrThrow().size)

        // YACReaderLibrary
        manager.saveConfig(ExtensionEcosystem.YACREADER, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.YACREADER).getOrThrow().stage)
        val yacItems = manager.search(ExtensionEcosystem.YACREADER, "yacreader.server", "YAC").getOrThrow()
        assertEquals("YAC Comic", yacItems.first().title)
        val yacUnits = manager.getUnits(ExtensionEcosystem.YACREADER, yacItems.first()).getOrThrow()
        assertEquals(2, manager.resolveMangaPages(ExtensionEcosystem.YACREADER, yacUnits.first()).getOrThrow().size)
    }

    @Test
    fun opdsCalibreAndLnReaderNovelTextFlowsWork() = runTest {
        var calibreAuthHeader: String? = null
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val p = request.path.orEmpty()
                if (request.getHeader("Authorization")?.startsWith("Basic ") == true) {
                    calibreAuthHeader = request.getHeader("Authorization")
                }
                return when {
                    p.startsWith("/opds") -> MockResponse().setBody(
                        """
                        <feed xmlns="http://www.w3.org/2005/Atom">
                          <title>OPDS Catalog</title>
                          <entry>
                            <id>novel-1</id>
                            <title>Seaside Bookshop</title>
                            <author><name>Kenji Mori</name></author>
                            <summary>Slice of life novel.</summary>
                            <link rel="http://opds-spec.org/acquisition" type="text/plain" href="$baseUrl/novel/ch1.html"/>
                          </entry>
                        </feed>
                        """.trimIndent(),
                    )
                    p == "/novel/ch1.html" -> MockResponse().setBody(
                        "<html><body><p>The brass bell chimed twice.</p><p>Sea breeze filled the room.</p></body></html>",
                    )
                    p == "/plugins.json" -> MockResponse().setBody(
                        """[{"id":"ln.demo","name":"LN Demo","site":"$baseUrl","lang":"en","version":"2.0.0"}]""",
                    )
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // OPDS
        manager.saveConfig(ExtensionEcosystem.OPDS, EcosystemRuntimeConfig(baseUrl = "$baseUrl/opds")).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.OPDS).getOrThrow().stage)
        val opdsItems = manager.search(ExtensionEcosystem.OPDS, "opds.catalog", "Seaside").getOrThrow()
        assertEquals("Seaside Bookshop", opdsItems.first().title)
        val opdsUnits = manager.getUnits(ExtensionEcosystem.OPDS, opdsItems.first()).getOrThrow()
        val novelText = manager.resolveNovelText(ExtensionEcosystem.OPDS, opdsUnits.first()).getOrThrow()
        assertTrue(novelText.plainText.contains("The brass bell chimed twice."))

        // Calibre with Basic Auth
        manager.saveConfig(ExtensionEcosystem.CALIBRE, EcosystemRuntimeConfig(baseUrl = baseUrl, username = "reader", apiToken = "pass123")).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.CALIBRE).getOrThrow().stage)
        assertTrue(calibreAuthHeader?.startsWith("Basic ") == true)

        // LNReader index + HTML chapter extraction
        manager.saveConfig(ExtensionEcosystem.LNREADER, EcosystemRuntimeConfig(repositoryIndexUrl = "$baseUrl/plugins.json")).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.BRIDGED_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.LNREADER).getOrThrow().stage)
        val lnSources = manager.enumerateSources(ExtensionEcosystem.LNREADER).getOrThrow()
        assertTrue(lnSources.any { it.name == "LN Demo" })
        val lnChapter = manager.resolveNovelText(
            ExtensionEcosystem.LNREADER,
            EcosystemContentUnit("c1", "m1", ExtensionEcosystem.LNREADER, "Ch 1", 1f, "$baseUrl/novel/ch1.html", contentType = ExtensionContentType.LIGHT_NOVEL),
        ).getOrThrow()
        assertTrue(lnChapter.plainText.contains("Sea breeze filled the room."))
    }

    @Test
    fun animeEcosystemsJellyfinStremioSeanimeResolveMedia3Streams() = runTest {
        var embyToken: String? = null
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                request.getHeader("X-Emby-Token")?.let { embyToken = it }
                val p = request.path.orEmpty()
                return when {
                    p.startsWith("/Items") -> MockResponse().setBody(
                        """{"Items":[{"Id":"jf-1","Name":"Sky Astrolabe Anime","Type":"Series","Overview":"Sky adventure"}]}""",
                    )
                    p.startsWith("/Shows/jf-1/Episodes") -> MockResponse().setBody(
                        """{"Items":[{"Id":"ep-1","Name":"Episode 1: Lift Off","IndexNumber":1}]}""",
                    )
                    p.startsWith("/manifest.json") -> MockResponse().setBody(
                        """{"id":"stremio.test","version":"1.0.0","name":"Test Anime Addon","resources":["catalog","meta","stream"],"types":["series"]}""",
                    )
                    p.startsWith("/catalog/series") -> MockResponse().setBody(
                        """{"metas":[{"id":"st-1","name":"Lantern Skies","type":"series","description":"Original anime"}]}""",
                    )
                    p.startsWith("/meta/series/st-1") -> MockResponse().setBody(
                        """{"meta":{"id":"st-1","name":"Lantern Skies","videos":[{"id":"st-1:1","title":"Episode 1","episode":1}]}}""",
                    )
                    p.startsWith("/stream/series") -> MockResponse().setBody(
                        """{"streams":[{"title":"1080p HLS","url":"$baseUrl/hls/master.m3u8","subtitles":[{"url":"$baseUrl/subs/en.vtt","lang":"en"}]}]}""",
                    )
                    p.startsWith("/api/v1/library/collection") -> MockResponse().setBody(
                        """{"items":[{"id":"50","title":"Seanime Show","type":"anime"}]}""",
                    )
                    p.startsWith("/api/v1/media/50/episodes") -> MockResponse().setBody(
                        """[{"id":"ep50-1","title":"Episode 1","streamUrl":"$baseUrl/hls/seanime.m3u8"}]""",
                    )
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // Jellyfin Anime
        manager.saveConfig(ExtensionEcosystem.JELLYFIN, EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = "jf-key")).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.JELLYFIN).getOrThrow().stage)
        assertEquals("jf-key", embyToken)
        val jfItems = manager.search(ExtensionEcosystem.JELLYFIN, "jellyfin.server", "Sky").getOrThrow()
        assertEquals("Sky Astrolabe Anime", jfItems.first().title)
        val jfEps = manager.getUnits(ExtensionEcosystem.JELLYFIN, jfItems.first()).getOrThrow()
        val jfStreams = manager.resolveAnimeStreams(ExtensionEcosystem.JELLYFIN, jfEps.first()).getOrThrow()
        assertTrue(jfStreams.first().streamUrl.contains("/Videos/ep-1/master.m3u8"))

        // Stremio Addon
        manager.saveConfig(ExtensionEcosystem.STREMIO_ADDON, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.STREMIO_ADDON).getOrThrow().stage)
        val stItems = manager.search(ExtensionEcosystem.STREMIO_ADDON, "stremio.test", "").getOrThrow()
        assertEquals("Lantern Skies", stItems.first().title)
        val stEps = manager.getUnits(ExtensionEcosystem.STREMIO_ADDON, stItems.first()).getOrThrow()
        val stStreams = manager.resolveAnimeStreams(ExtensionEcosystem.STREMIO_ADDON, stEps.first()).getOrThrow()
        assertEquals("$baseUrl/hls/master.m3u8", stStreams.first().streamUrl)
        assertEquals("$baseUrl/subs/en.vtt", stStreams.first().subtitleUrl)

        // Seanime
        manager.saveConfig(ExtensionEcosystem.SEANIME, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.SEANIME).getOrThrow().stage)
        val seaItems = manager.search(ExtensionEcosystem.SEANIME, "seanime.server", "Seanime").getOrThrow()
        assertEquals("Seanime Show", seaItems.first().title)
        val seaEps = manager.getUnits(ExtensionEcosystem.SEANIME, seaItems.first()).getOrThrow()
        val seaStream = manager.resolveAnimeStreams(ExtensionEcosystem.SEANIME, seaEps.first()).getOrThrow()
        assertEquals("$baseUrl/hls/seanime.m3u8", seaStream.first().streamUrl)
    }

    @Test
    fun mangaDexSuwayomiMihonBridgeAndErrorRecoveryWork() = runTest {
        var lastMdPath: String? = null
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val p = request.path.orEmpty()
                return when {
                    p.startsWith("/manga?") -> {
                        lastMdPath = p
                        MockResponse().setBody(
                            """{"data":[{"id":"md-1","attributes":{"title":{"en":"Lantern Quest"},"description":{"en":"Mystery manga"},"status":"ongoing"}}]}""",
                        )
                    }
                    p.startsWith("/manga/md-1/feed") -> MockResponse().setBody(
                        """{"data":[{"id":"ch-1","attributes":{"chapter":"1","title":"Awakening"}}]}""",
                    )
                    p.startsWith("/at-home/server/ch-1") -> MockResponse().setBody(
                        """{"baseUrl":"$baseUrl","chapter":{"hash":"abc","data":["p1.jpg","p2.jpg"]}}""",
                    )
                    p.startsWith("/api/v1/source/list") -> MockResponse().setBody(
                        """[{"id":"101","name":"Suwayomi Src","lang":"en"}]""",
                    )
                    p.contains("/search?searchTerm=") -> MockResponse().setBody(
                        """[{"id":101,"title":"Suwayomi Series","author":"M. Sato","status":"ONGOING"}]""",
                    )
                    p == "/mihon/index.min.json" -> MockResponse().setBody(
                        """[{"name":"Mihon Test","pkg":"eu.kanade.mihon.test","lang":"en","version":"1.2.0","sources":[{"id":"9","name":"Mihon Src","lang":"en"}]}]""",
                    )
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // MangaDex API + pagination offset
        manager.saveConfig(ExtensionEcosystem.MANGADEX_API, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.MANGADEX_API).getOrThrow().stage)
        val mdItems = manager.search(ExtensionEcosystem.MANGADEX_API, "mangadex.v5", "Lantern", page = 2).getOrThrow()
        assertTrue(lastMdPath?.contains("offset=20") == true)
        val mdUnits = manager.getUnits(ExtensionEcosystem.MANGADEX_API, mdItems.first()).getOrThrow()
        val mdPages = manager.resolveMangaPages(ExtensionEcosystem.MANGADEX_API, mdUnits.first()).getOrThrow()
        assertEquals(2, mdPages.size)
        assertTrue(mdPages.first().imageUrl.endsWith("/data/abc/p1.jpg"))

        // Suwayomi + Mihon bridge
        manager.saveConfig(ExtensionEcosystem.SUWAYOMI, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.SUWAYOMI).getOrThrow().stage)
        assertEquals("Suwayomi Series", manager.search(ExtensionEcosystem.SUWAYOMI, "suwayomi", "Suwayomi").getOrThrow().first().title)

        manager.saveConfig(ExtensionEcosystem.MIHON, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.NATIVE_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.MIHON).getOrThrow().stage)

        manager.saveConfig(ExtensionEcosystem.TACHIYOMI_SY, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals(EcosystemCompatibilityStage.BRIDGED_FULL, manager.verifyEcosystemContract(ExtensionEcosystem.TACHIYOMI_SY).getOrThrow().stage)

        // Repository Manager enforces HTTPS-only for repository indexes
        val insecureRepo = UniversalRepository(
            manifest = UniversalRepositoryManifest(
                id = "insecure-mihon",
                name = "Insecure Mihon",
                indexUrl = "$baseUrl/mihon/index.min.json",
                ecosystems = setOf(ExtensionEcosystem.MIHON),
            ),
            trust = RepositoryTrust.USER_TRUSTED,
            enabled = true,
        )
        val rejectedRepo = manager.repositoryManager.refreshRepository(insecureRepo) { eco ->
            manager.runtimeManager.getOrCreateAdapter(eco)
        }
        assertTrue(rejectedRepo.isFailure)

        // Repository Manager parses native Mihon index.min.json over HTTPS with SHA-256 verification
        val indexPayload = """[{"name":"Mihon Test","pkg":"eu.kanade.mihon.test","lang":"en","version":"1.2.0","sources":[{"id":"9","name":"Mihon Src","lang":"en"}]}]"""
        val sha256 = java.security.MessageDigest.getInstance("SHA-256")
            .digest(indexPayload.toByteArray())
            .joinToString("") { "%02x".format(it) }
        val mockHttpsClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                okhttp3.Response.Builder()
                    .request(chain.request())
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(okhttp3.ResponseBody.create(null, indexPayload))
                    .build()
            }
            .build()
        val httpsRepoMgr = com.akari.reader.ecosystem.EcosystemRepositoryManager(
            validator = manager.validator,
            httpClient = com.akari.reader.data.network.UniversalRepositoryClient(mockHttpsClient),
        )
        val mihonRepo = UniversalRepository(
            manifest = UniversalRepositoryManifest(
                id = "https-mihon",
                name = "HTTPS Mihon",
                indexUrl = "https://repo.example.org/mihon/index.min.json",
                ecosystems = setOf(ExtensionEcosystem.MIHON),
                signingKeyFingerprint = sha256,
            ),
            trust = RepositoryTrust.USER_TRUSTED,
            enabled = true,
        )
        val refreshed = httpsRepoMgr.refreshRepository(mihonRepo) { eco ->
            manager.runtimeManager.getOrCreateAdapter(eco)
        }.getOrThrow()
        assertEquals(RepositoryTrust.SIGNATURE_VERIFIED, refreshed.trust)
        assertEquals(1, refreshed.extensions.size)
        assertEquals("eu.kanade.mihon.test", refreshed.extensions.first().id)

        // Error recovery: unreachable/404 endpoint transitions to NETWORK_UNAVAILABLE cleanly
        manager.saveConfig(ExtensionEcosystem.WEB_API, EcosystemRuntimeConfig(baseUrl = "$baseUrl/not-found")).getOrThrow()
        val failVerify = manager.verifyEcosystemContract(ExtensionEcosystem.WEB_API)
        assertTrue(failVerify.isFailure)
        val snap = manager.healthMonitor.snapshotsFlow.value[ExtensionEcosystem.WEB_API]!!
        assertEquals(EcosystemCompatibilityStage.NETWORK_UNAVAILABLE, snap.stage)
        assertTrue(snap.recoveryGuidance != null)

        // Authentication test
        val adapter = manager.registry.createAdapter(ExtensionEcosystem.KOMGA)
        assertTrue(adapter.authenticate(EcosystemCredentials(baseUrl, "admin", "secret")).isSuccess)
    }
}
