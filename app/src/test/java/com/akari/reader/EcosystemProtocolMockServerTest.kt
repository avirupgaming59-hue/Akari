package com.akari.reader

import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.ecosystem.AkariUniversalEcosystemManager
import com.akari.reader.ecosystem.EcosystemCompatibilityStage
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemCredentials
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun httpClientRejectsInsecureExternalUrlsAndEmbeddedCredentialsAndRedactsTokens() = runTest {
        val insecure = manager.httpClient.validateEndpointUrl("http://external-site.org/api", allowLocalLanHttp = false)
        assertTrue(insecure.isFailure)

        val embedded = manager.httpClient.validateEndpointUrl("https://user:secretpass@example.org/api", allowLocalLanHttp = true)
        assertTrue(embedded.isFailure)

        val secretToken = "super_secret_token_9911"
        val cfg = EcosystemRuntimeConfig(baseUrl = "$baseUrl/missing", apiToken = secretToken)
        assertFalse(cfg.redactedSummary().contains(secretToken))

        server.enqueue(MockResponse().setResponseCode(500).setBody("Internal Error $secretToken"))
        val res = manager.httpClient.getString(ExtensionEcosystem.KOMGA, "$baseUrl/fail", cfg)
        assertTrue(res.isFailure)
        assertFalse(res.exceptionOrNull()?.message.orEmpty().contains(secretToken))
    }

    @Test
    fun komgaRestApiEndToEndSearchChaptersAndPagesWork() = runTest {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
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
        assertEquals(EcosystemCompatibilityStage.FULLY_COMPATIBLE, snap.stage)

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
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val p = request.path.orEmpty()
                return when {
                    p.startsWith("/api/Search/search") -> MockResponse().setBody("""{"series":[{"seriesId":7,"name":"Astrolabe","localizedName":"Astrolabe"}]}""")
                    p.startsWith("/api/Series/volumes") -> MockResponse().setBody("""[{"id":1,"chapters":[{"id":77,"titleName":"Ch. 1","number":"1","pages":2}]}]""")
                    p.startsWith("/api/archives") && p.endsWith("/files") -> MockResponse().setBody("""{"pages":["/api/archives/arc-1/page?page=1","/api/archives/arc-1/page?page=2"]}""")
                    p.startsWith("/api/search") || p.startsWith("/api/archives") -> MockResponse().setBody("""[{"arcid":"arc-1","title":"LAN Archive","pagecount":2,"tags":"author:K.Mori"}]""")
                    p.startsWith("/v2/search") -> MockResponse().setBody("""[{"id":"99","title":"YAC Comic"}]""")
                    p.startsWith("/v2/comic/99/pages") -> MockResponse().setBody("""["$baseUrl/p1.jpg","$baseUrl/p2.jpg"]""")
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // Kavita
        manager.saveConfig(ExtensionEcosystem.KAVITA, EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = "k-jwt")).getOrThrow()
        val kavitaItems = manager.search(ExtensionEcosystem.KAVITA, "kavita.server", "Astro").getOrThrow()
        assertEquals(1, kavitaItems.size)
        val kavitaUnits = manager.getUnits(ExtensionEcosystem.KAVITA, kavitaItems.first()).getOrThrow()
        assertEquals(2, manager.resolveMangaPages(ExtensionEcosystem.KAVITA, kavitaUnits.first()).getOrThrow().size)

        // LANraragi
        manager.saveConfig(ExtensionEcosystem.LANRARAGI, EcosystemRuntimeConfig(baseUrl = baseUrl, apiToken = "lan-key")).getOrThrow()
        val lanItems = manager.search(ExtensionEcosystem.LANRARAGI, "lanraragi.server", "LAN").getOrThrow()
        assertEquals("LAN Archive", lanItems.first().title)
        val lanUnits = manager.getUnits(ExtensionEcosystem.LANRARAGI, lanItems.first()).getOrThrow()
        assertEquals(2, manager.resolveMangaPages(ExtensionEcosystem.LANRARAGI, lanUnits.first()).getOrThrow().size)

        // YACReaderLibrary
        manager.saveConfig(ExtensionEcosystem.YACREADER, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        val yacItems = manager.search(ExtensionEcosystem.YACREADER, "yacreader.server", "YAC").getOrThrow()
        assertEquals("YAC Comic", yacItems.first().title)
        val yacUnits = manager.getUnits(ExtensionEcosystem.YACREADER, yacItems.first()).getOrThrow()
        assertEquals(2, manager.resolveMangaPages(ExtensionEcosystem.YACREADER, yacUnits.first()).getOrThrow().size)
    }

    @Test
    fun opdsCalibreAndLnReaderNovelTextFlowsWork() = runTest {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val p = request.path.orEmpty()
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
        val opdsItems = manager.search(ExtensionEcosystem.OPDS, "opds.catalog", "Seaside").getOrThrow()
        assertEquals("Seaside Bookshop", opdsItems.first().title)
        val opdsUnits = manager.getUnits(ExtensionEcosystem.OPDS, opdsItems.first()).getOrThrow()
        val novelText = manager.resolveNovelText(ExtensionEcosystem.OPDS, opdsUnits.first()).getOrThrow()
        assertTrue(novelText.plainText.contains("The brass bell chimed twice."))

        // LNReader index + HTML chapter extraction
        manager.saveConfig(ExtensionEcosystem.LNREADER, EcosystemRuntimeConfig(repositoryIndexUrl = "$baseUrl/plugins.json")).getOrThrow()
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
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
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
        val jfItems = manager.search(ExtensionEcosystem.JELLYFIN, "jellyfin.server", "Sky").getOrThrow()
        assertEquals("Sky Astrolabe Anime", jfItems.first().title)
        val jfEps = manager.getUnits(ExtensionEcosystem.JELLYFIN, jfItems.first()).getOrThrow()
        val jfStreams = manager.resolveAnimeStreams(ExtensionEcosystem.JELLYFIN, jfEps.first()).getOrThrow()
        assertTrue(jfStreams.first().streamUrl.contains("/Videos/ep-1/master.m3u8"))

        // Stremio Addon
        manager.saveConfig(ExtensionEcosystem.STREMIO_ADDON, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        val stItems = manager.search(ExtensionEcosystem.STREMIO_ADDON, "stremio.test", "").getOrThrow()
        assertEquals("Lantern Skies", stItems.first().title)
        val stEps = manager.getUnits(ExtensionEcosystem.STREMIO_ADDON, stItems.first()).getOrThrow()
        val stStreams = manager.resolveAnimeStreams(ExtensionEcosystem.STREMIO_ADDON, stEps.first()).getOrThrow()
        assertEquals("$baseUrl/hls/master.m3u8", stStreams.first().streamUrl)
        assertEquals("$baseUrl/subs/en.vtt", stStreams.first().subtitleUrl)

        // Seanime
        manager.saveConfig(ExtensionEcosystem.SEANIME, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        val seaItems = manager.search(ExtensionEcosystem.SEANIME, "seanime.server", "Seanime").getOrThrow()
        assertEquals("Seanime Show", seaItems.first().title)
        val seaEps = manager.getUnits(ExtensionEcosystem.SEANIME, seaItems.first()).getOrThrow()
        val seaStream = manager.resolveAnimeStreams(ExtensionEcosystem.SEANIME, seaEps.first()).getOrThrow()
        assertEquals("$baseUrl/hls/seanime.m3u8", seaStream.first().streamUrl)
    }

    @Test
    fun mangaDexAndSuwayomiAndHttpErrorRecoveryWork() = runTest {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val p = request.path.orEmpty()
                return when {
                    p.startsWith("/manga?") -> MockResponse().setBody(
                        """{"data":[{"id":"md-1","attributes":{"title":{"en":"Lantern Quest"},"description":{"en":"Mystery manga"},"status":"ongoing"}}]}""",
                    )
                    p.startsWith("/manga/md-1/feed") -> MockResponse().setBody(
                        """{"data":[{"id":"ch-1","attributes":{"chapter":"1","title":"Awakening"}}]}""",
                    )
                    p.startsWith("/at-home/server/ch-1") -> MockResponse().setBody(
                        """{"baseUrl":"$baseUrl","chapter":{"hash":"abc","data":["p1.jpg","p2.jpg"]}}""",
                    )
                    p.contains("/search?searchTerm=") -> MockResponse().setBody(
                        """[{"id":101,"title":"Suwayomi Series","author":"M. Sato","status":"ONGOING"}]""",
                    )
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }

        // MangaDex API
        manager.saveConfig(ExtensionEcosystem.MANGADEX_API, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        val mdItems = manager.search(ExtensionEcosystem.MANGADEX_API, "mangadex.v5", "Lantern").getOrThrow()
        val mdUnits = manager.getUnits(ExtensionEcosystem.MANGADEX_API, mdItems.first()).getOrThrow()
        val mdPages = manager.resolveMangaPages(ExtensionEcosystem.MANGADEX_API, mdUnits.first()).getOrThrow()
        assertEquals(2, mdPages.size)
        assertTrue(mdPages.first().imageUrl.endsWith("/data/abc/p1.jpg"))

        // Suwayomi
        manager.saveConfig(ExtensionEcosystem.SUWAYOMI, EcosystemRuntimeConfig(baseUrl = baseUrl)).getOrThrow()
        assertEquals("Suwayomi Series", manager.search(ExtensionEcosystem.SUWAYOMI, "suwayomi", "Suwayomi").getOrThrow().first().title)

        // Error recovery: unreachable/404 endpoint transitions to TEMPORARILY_UNAVAILABLE cleanly
        manager.saveConfig(ExtensionEcosystem.WEB_API, EcosystemRuntimeConfig(baseUrl = "$baseUrl/not-found")).getOrThrow()
        val failVerify = manager.verifyEcosystemContract(ExtensionEcosystem.WEB_API)
        assertTrue(failVerify.isFailure)
        val snap = manager.healthMonitor.snapshotsFlow.value[ExtensionEcosystem.WEB_API]!!
        assertEquals(EcosystemCompatibilityStage.TEMPORARILY_UNAVAILABLE, snap.stage)
        assertTrue(snap.recoveryGuidance != null)

        // Authentication test
        val adapter = manager.registry.createAdapter(ExtensionEcosystem.KOMGA)
        assertTrue(adapter.authenticate(EcosystemCredentials(baseUrl, "admin", "secret")).isSuccess)
    }
}
