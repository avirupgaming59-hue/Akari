package com.akari.reader

import com.akari.reader.core.ecosystem.EcosystemRegistry
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EcosystemBridgeTest {

    @Test
    fun `registry contains all 33 required ecosystems with unique ranks and ids`() {
        val requiredNames = listOf(
            "Mihon", "Tachiyomi", "Aniyomi", "Aidoku", "Paperback",
            "Mangayomi", "Venera", "VeneraNext", "Kototoro", "Kotatsu",
            "Suwayomi", "Nyora", "Legado", "IReader", "LNReader",
            "Shosetsu", "Sora", "Tsundoku", "CloudStream", "TVBox",
            "HakuNeko", "Komikku", "Cimoc", "Houdoku", "UMA Plugin",
            "Fushi", "Anymex", "Dantotsu", "Dartotsu", "Usagi",
            "Moku", "Manatan", "Sumidoku",
        )
        assertEquals(33, EcosystemRegistry.all.size)
        assertEquals((1..33).toList(), EcosystemRegistry.all.map { it.rank })
        assertEquals(33, EcosystemRegistry.all.map { it.id }.toSet().size)
        requiredNames.forEach { expected ->
            assertTrue("Missing ecosystem: $expected", EcosystemRegistry.all.any { it.name == expected })
        }
    }

    @Test
    fun `parses mihon index min json sources`() {
        val raw = """
            [
              {
                "name": "Sample Pack",
                "pkg": "eu.kanade.tachiyomi.extension.en.sample",
                "version": "1.4.2",
                "lang": "en",
                "sources": [
                  { "name": "MangaOne", "lang": "en", "id": "101", "baseUrl": "https://mangaone.example.org" }
                ]
              }
            ]
        """.trimIndent()
        val outcome = EcosystemBridgeClient.parseEcosystemPayload("mihon", raw)
        assertEquals(1, outcome.sources.size)
        assertEquals("MangaOne (en)", outcome.sources.first().name)
        assertEquals("https://mangaone.example.org", outcome.sources.first().endpointUrl)
    }

    @Test
    fun `parses paperback versioning json and aidoku manifest`() {
        val paperback = """
            {
              "buildTime": "2026-01-01",
              "sources": [
                { "id": "pb_src", "name": "PB Catalog", "version": "2.0.1", "websiteBaseURL": "https://pb.example.org" }
              ]
            }
        """.trimIndent()
        val pbOutcome = EcosystemBridgeClient.parseEcosystemPayload("paperback", paperback)
        assertEquals("PB Catalog (v2.0.1)", pbOutcome.sources.first().name)

        val aidoku = """
            {
              "info": { "id": "en.aidoku.sample", "name": "Aidoku Source", "version": 3, "url": "https://aidoku.example.org" }
            }
        """.trimIndent()
        val aiOutcome = EcosystemBridgeClient.parseEcosystemPayload("aidoku", aidoku)
        assertEquals("Aidoku Source (v3)", aiOutcome.sources.first().name)
    }

    @Test
    fun `parses mangayomi index across manga anime and novel item types`() {
        val raw = """
            [
              { "id": 1, "name": "MyManga", "lang": "en", "baseUrl": "https://m.example.org", "itemType": 0 },
              { "id": 2, "name": "MyAnime", "lang": "en", "baseUrl": "https://a.example.org", "itemType": 1 },
              { "id": 3, "name": "MyNovel", "lang": "bn", "baseUrl": "https://n.example.org", "itemType": 2 }
            ]
        """.trimIndent()
        val outcome = EcosystemBridgeClient.parseEcosystemPayload("mangayomi", raw)
        assertEquals(3, outcome.sources.size)
        assertEquals(MediaType.MANGA.name, outcome.sources[0].mediaTypesCsv)
        assertEquals(MediaType.ANIME.name, outcome.sources[1].mediaTypesCsv)
        assertEquals(MediaType.NOVEL.name, outcome.sources[2].mediaTypesCsv)
    }

    @Test
    fun `parses tvbox box json live channels into playable anime media`() {
        val raw = """
            {
              "sites": [{ "key": "vod1", "name": "Sample VOD", "api": "https://vod.example.org/api" }],
              "lives": [
                {
                  "name": "Anime TV",
                  "channels": [
                    { "name": "HD Channel 1", "urls": ["https://stream.example.org/live.m3u8"] }
                  ]
                }
              ]
            }
        """.trimIndent()
        val outcome = EcosystemBridgeClient.parseEcosystemPayload("tvbox", raw)
        assertEquals(1, outcome.sources.size)
        assertEquals(1, outcome.mediaItems.size)
        assertEquals("https://stream.example.org/live.m3u8", outcome.chapters.first().videoStreamUrl)
    }

    @Test
    fun `parses legado bookSource and resolves search url`() {
        val raw = """
            [{
              "bookSourceName": "Bengali WebNovel",
              "bookSourceUrl": "https://novel.example.org",
              "searchUrl": "/search?q={{key}}&page={{page}}"
            }]
        """.trimIndent()
        val outcome = EcosystemBridgeClient.parseEcosystemPayload("legado", raw)
        assertEquals("HEALTHY", outcome.sources.first().healthStatus)
        val resolved = EcosystemBridgeClient.resolveLegadoSearchUrl(
            "https://novel.example.org",
            "/search?q={{key}}&page={{page}}",
            "akari",
        )
        assertEquals("https://novel.example.org/search?q=akari&page=1", resolved)
    }

    @Test
    fun `parses lnreader shosetsu cloudstream sora and opds xml`() {
        val ln = """[{"id":"ln1","name":"NovelSite","site":"https://ln.example.org","lang":"en","version":"1.2.0"}]"""
        assertEquals(1, EcosystemBridgeClient.parseEcosystemPayload("lnreader", ln).sources.size)

        val shosetsu = """{"scripts":[{"id":42,"name":"ShosetsuLua","lang":"en","ver":"1.0"}]}"""
        assertEquals(1, EcosystemBridgeClient.parseEcosystemPayload("shosetsu", shosetsu).sources.size)

        val csRepo = """{"name":"CS Repo","pluginLists":["https://cs.example.org/plugins.json"]}"""
        assertTrue(EcosystemBridgeClient.isCloudStreamRepoJson(csRepo))
        assertEquals(1, EcosystemBridgeClient.parseEcosystemPayload("cloudstream", csRepo).sources.size)

        val sora = """{"sourceName":"SoraStream","baseUrl":"https://sora.example.org","type":"anime"}"""
        assertEquals(
            MediaType.ANIME.name,
            EcosystemBridgeClient.parseEcosystemPayload("sora", sora).sources.first().mediaTypesCsv,
        )

        val opdsXml = """
            <feed>
              <entry>
                <title>Sumidoku Manga One</title>
                <author><name>Mangaka</name></author>
                <summary>OPDS entry</summary>
                <link rel="http://opds-spec.org/image" href="/cover/1.jpg" />
              </entry>
            </feed>
        """.trimIndent()
        val opds = EcosystemBridgeClient.parseEcosystemPayload("sumidoku", opdsXml, "https://sumi.example.org")
        assertEquals(1, opds.mediaItems.size)
        assertEquals("https://sumi.example.org/cover/1.jpg", opds.mediaItems.first().coverUrl)
    }

    @Test
    fun `exports fushi manatan anki tsv and rejects dex payloads`() {
        val tsv = EcosystemBridgeClient.exportImmersionTsv(
            listOf(GlossaryEntryEntity(sourceTerm = "明かり", targetTerm = "আলো / Lantern", targetLanguage = "bn")),
        )
        assertTrue(tsv.contains("明かり\tআলো / Lantern\tbn"))

        val error = runCatching {
            EcosystemBridgeClient.parseEcosystemPayload("mihon", """{"code":"DexClassLoader"}""")
        }.exceptionOrNull()
        assertTrue(error != null)
    }
}
