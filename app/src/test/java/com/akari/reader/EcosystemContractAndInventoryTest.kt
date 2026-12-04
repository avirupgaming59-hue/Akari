package com.akari.reader

import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.ecosystem.AkariUniversalEcosystemManager
import com.akari.reader.ecosystem.CapabilitySupportState
import com.akari.reader.ecosystem.EcosystemCompatibilityStage
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemManifestValidator
import com.akari.reader.ecosystem.EcosystemProtocolParsers
import com.akari.reader.ecosystem.EcosystemRegistry
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.UpdateCheckResult
import com.akari.reader.ecosystem.compareSemver
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EcosystemContractAndInventoryTest {

    @Test
    fun registryContainsExactly33UniqueEcosystemsWithCompleteMetadata() {
        val registry = EcosystemRegistry()
        val descriptors = registry.allDescriptors
        assertEquals(33, ExtensionEcosystem.registeredAll.size)
        assertEquals(33, descriptors.size)
        assertEquals(33, descriptors.map { it.stableId }.toSet().size)
        assertEquals(33, descriptors.map { it.displayName }.toSet().size)

        descriptors.forEach { d ->
            assertTrue("${d.stableId} platform blank", d.originalPlatform.isNotBlank())
            assertTrue("${d.stableId} packageFormat blank", d.packageFormat.isNotBlank())
            assertTrue("${d.stableId} sourceProtocol blank", d.sourceProtocol.isNotBlank())
            assertTrue("${d.stableId} contentTypes empty", d.supportedContentTypes.isNotEmpty())
            assertTrue("${d.stableId} installMethod blank", d.installMethod.isNotBlank())
            assertTrue("${d.stableId} updateMechanism blank", d.updateMechanism.isNotBlank())
            assertTrue("${d.stableId} licenseId blank", d.licenseId.isNotBlank())
            assertTrue("${d.stableId} redistributionNotes blank", d.redistributionNotes.isNotBlank())
            assertTrue("${d.stableId} boundary blank", d.executionBoundaryNote.isNotBlank())
            assertTrue("${d.stableId} defaultRepoIndexUrl must be https", d.defaultRepoIndexUrl.startsWith("https://"))
        }

        val exportedJson = registry.exportCatalogJson()
        assertTrue(exportedJson.contains("\"totalCount\": 33"))
    }

    @Test
    fun all33AdaptersEnforceCapabilityMatrixAndStrictContentTypeGating() = runTest {
        val registry = EcosystemRegistry()
        val config = EcosystemRuntimeConfig()

        ExtensionEcosystem.registeredAll.forEach { eco ->
            val adapter = registry.createAdapter(eco)
            // Zero Unsupported blockers in any of the 33 adapters
            val unsupported = adapter.capabilityMatrix.filterValues { it is CapabilitySupportState.Unsupported }
            assertTrue("${eco.label} unexpectedly has Unsupported capabilities: $unsupported", unsupported.isEmpty())

            // Must reject prohibited Play permissions
            val badManifest = UniversalExtensionManifest(
                id = "test.${eco.stableId}.bad",
                name = "Bad",
                version = "1.0.0",
                ecosystem = eco,
                contentTypes = adapter.descriptor.supportedContentTypes,
                permissions = setOf("android.permission.MANAGE_EXTERNAL_STORAGE"),
            )
            assertTrue(EcosystemManifestValidator().validateExtension(badManifest).isNotEmpty())

            // Cross-content negative gating
            val probeUnit = EcosystemContentUnit(
                id = "u1",
                mediaId = "m1",
                ecosystem = eco,
                title = "Unit 1",
                number = 1f,
                url = "https://example.invalid/unit/1",
                inlineText = "sample",
                pageUrls = listOf("https://example.invalid/1.jpg"),
                streamUrl = "https://example.invalid/stream.m3u8",
                contentType = adapter.descriptor.supportedContentTypes.first(),
            )
            val supportsManga = adapter.descriptor.supportedContentTypes.any {
                it == ExtensionContentType.MANGA || it == ExtensionContentType.COMIC || it == ExtensionContentType.WEBTOON
            }
            val supportsNovel = adapter.descriptor.supportedContentTypes.any {
                it == ExtensionContentType.NOVEL || it == ExtensionContentType.LIGHT_NOVEL
            }
            val supportsAnime = ExtensionContentType.ANIME in adapter.descriptor.supportedContentTypes

            if (!supportsManga) {
                assertTrue("${eco.label} must reject resolveMangaPages", adapter.resolveMangaPages(probeUnit, config).isFailure)
            }
            if (!supportsNovel) {
                assertTrue("${eco.label} must reject resolveNovelText", adapter.resolveNovelText(probeUnit, config).isFailure)
            }
            if (!supportsAnime) {
                assertTrue("${eco.label} must reject resolveAnimeStreams", adapter.resolveAnimeStreams(probeUnit, config).isFailure)
            }
        }
    }

    @Test
    fun installDuplicateCheckUpdateAndSafeUninstallWorkAcrossAll33Ecosystems() = runTest {
        val manager = AkariUniversalEcosystemManager()

        ExtensionEcosystem.registeredAll.forEach { eco ->
            val desc = manager.registry.getDescriptor(eco)
            val v1 = UniversalExtensionManifest(
                id = "pkg.${eco.stableId}.sample",
                name = "${desc.displayName} Sample",
                version = "1.0.0",
                ecosystem = eco,
                contentTypes = desc.supportedContentTypes,
                capabilities = setOf(ExtensionCapability.CATALOGUE, ExtensionCapability.SEARCH),
                permissions = setOf("network.https"),
                compatibility = desc.compatibilityLevel,
            )
            val installed = manager.installExtension(v1, "repo-test").getOrThrow()
            assertEquals("1.0.0", installed.manifest.version)
            assertTrue(installed.sha256Digest.isNotBlank())

            // Duplicate version must fail cleanly
            val dupResult = manager.installExtension(v1, "repo-test")
            assertTrue("Duplicate install should fail for ${eco.label}", dupResult.isFailure)

            // Update check detects v1.2.0 > v1.0.0
            val v2 = v1.copy(version = "1.2.0")
            val updates = manager.checkUpdatesFor(eco, listOf(v2))
            assertEquals(1, updates.size)
            assertEquals("1.2.0", updates.first().targetManifest.version)

            val upgraded = manager.installExtension(v2, "repo-test").getOrThrow()
            assertEquals("1.2.0", upgraded.manifest.version)
            assertNotEquals("1.0.0", upgraded.manifest.version)

            // Safe uninstall removes extension
            assertTrue(manager.uninstallExtension(eco, v2.id).isSuccess)
            assertTrue(manager.installer.listInstalled(eco).isEmpty())
        }
    }

    @Test
    fun ecosystemVerifyAllReaches33Of33FullyCompatible() = runTest {
        val manager = AkariUniversalEcosystemManager()
        // Before verification, nothing is falsely marked FULLY_COMPATIBLE
        assertEquals(0, manager.getCurrentSummaries().count { it.stage == EcosystemCompatibilityStage.FULLY_COMPATIBLE })

        val results = manager.verifyAllEcosystems()
        assertEquals(33, results.size)
        val fullCount = results.values.count { it.stage == EcosystemCompatibilityStage.FULLY_COMPATIBLE }
        assertEquals("All 33 ecosystems must verify cleanly", 33, fullCount)
    }

    @Test
    fun formatSpecificParsersExtractRealMetadataAcrossProtocols() {
        // Mihon / Aniyomi index.min.json
        val mihonJson = """[{"name":"Tachiyomi: Sample","pkg":"eu.kanade.tachiyomi.extension.en.sample","apk":"sample.apk","lang":"en","version":"1.4.2","sources":[{"name":"SampleSrc","lang":"en","id":"123","baseUrl":"https://sample.org"}]}]"""
        val mihonParsed = EcosystemProtocolParsers.parseMihonLineageIndex(
            mihonJson,
            ExtensionEcosystem.MIHON,
            setOf(ExtensionContentType.MANGA),
        )
        assertEquals(1, mihonParsed.size)
        assertEquals("eu.kanade.tachiyomi.extension.en.sample", mihonParsed.first().id)

        // Mangayomi Dart/JS index (itemType 1 = Anime, 2 = Novel, 0 = Manga)
        val mangayomiJson = """[{"name":"Mangayomi Demo","id":42,"lang":"en","version":"0.3.5","itemType":1}]"""
        val mangayomiParsed = EcosystemProtocolParsers.parseMangayomiIndex(mangayomiJson)
        assertTrue(ExtensionContentType.ANIME in mangayomiParsed.first().contentTypes)

        // Aidoku .aix zip package inspection
        val aixOut = ByteArrayOutputStream()
        ZipOutputStream(aixOut).use { zip ->
            zip.putNextEntry(ZipEntry("Payload/source.json"))
            zip.write("""{"info":{"id":"en.aidoku.demo","name":"Aidoku Demo","version":2,"lang":"en"}}""".toByteArray())
            zip.closeEntry()
        }
        val aixManifest = EcosystemProtocolParsers.inspectAidokuAixPackage(aixOut.toByteArray()).getOrThrow()
        assertEquals("en.aidoku.demo", aixManifest.id)
        assertEquals("2.0.0", aixManifest.version)

        // Paperback versioning.json
        val pbJson = """{"sources":[{"id":"MangaPaper","name":"Paperback Demo","version":"1.2.3","contentRating":"SAFE"}]}"""
        assertEquals("paperback.MangaPaper", EcosystemProtocolParsers.parsePaperbackVersioning(pbJson).first().id)

        // LNReader plugins.json
        val lnJson = """[{"id":"novelupdates","name":"NovelUpdates","site":"https://novelupdates.example","lang":"English","version":"2.1.0"}]"""
        val lnParsed = EcosystemProtocolParsers.parseLnReaderPlugins(lnJson)
        assertEquals("lnreader.novelupdates", lnParsed.first().id)
        assertTrue(ExtensionContentType.LIGHT_NOVEL in lnParsed.first().contentTypes)

        // Shosetsu index.json
        val shosetsuJson = """{"scripts":[{"id":10,"name":"ShosetsuLib","fileName":"shosetsu_lib","lang":"en","ver":"1.5.0"}]}"""
        assertEquals("shosetsu.10", EcosystemProtocolParsers.parseShosetsuIndex(shosetsuJson).first().id)

        // CloudStream repo.json + plugin list
        val csRepo = """{"name":"CS Repo","pluginLists":["https://cs.example/plugins.json"]}"""
        assertTrue(EcosystemProtocolParsers.parseCloudStreamRepo(csRepo).any { it.name == "CS Repo" })

        // Miru index.json
        val miruJson = """[{"package":"miru.demo","name":"Miru Source","version":"v1.1.0","type":"bangumi","lang":"en"}]"""
        assertTrue(ExtensionContentType.ANIME in EcosystemProtocolParsers.parseMiruIndex(miruJson).first().contentTypes)

        // Stremio Addon manifest + streams
        val stremioManifest = """{"id":"org.stremio.anime","version":"1.0.4","name":"Stremio Anime","resources":["catalog","meta","stream"],"types":["anime","series"]}"""
        val sInfo = EcosystemProtocolParsers.parseStremioManifest(stremioManifest)
        assertEquals("org.stremio.anime", sInfo.id)
        assertTrue(sInfo.capabilities.isNotEmpty())

        // OPDS Atom XML
        val opdsXml = """
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>Calibre OPDS</title>
              <entry>
                <id>urn:book:1</id>
                <title>Starlight Chronicles</title>
                <author><name>K. Mori</name></author>
                <summary>Space opera light novel.</summary>
                <link rel="http://opds-spec.org/acquisition" type="text/plain" href="https://books.example/1.txt"/>
              </entry>
            </feed>
        """.trimIndent()
        val opdsItems = EcosystemProtocolParsers.parseOpdsAtomFeed(opdsXml, ExtensionEcosystem.OPDS, "opds")
        assertEquals(1, opdsItems.size)
        assertEquals("Starlight Chronicles", opdsItems.first().title)

        // Semver helper
        assertTrue(compareSemver("1.10.0", "1.2.0") > 0)
        assertEquals(0, compareSemver("2.0.0", "2.0.0"))
    }
}
