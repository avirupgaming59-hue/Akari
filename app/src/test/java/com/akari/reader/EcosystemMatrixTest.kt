package com.akari.reader

import com.akari.reader.core.ecosystem.CompatibilityManager
import com.akari.reader.core.ecosystem.EcosystemRegistry
import com.akari.reader.core.ecosystem.EcosystemVerificationCategory
import com.akari.reader.core.ecosystem.ExtensionHealthMonitor
import com.akari.reader.core.ecosystem.ExtensionManager
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.media.DefaultAnimeStreamResolver
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.domain.ResolvedStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EcosystemMatrixTest {

    @Test
    fun `extension manager exposes adapters for all 33 ecosystems`() {
        val manager = ExtensionManager()
        val adapters = manager.listAllAdapters()
        assertEquals(33, adapters.size)
        EcosystemRegistry.all.forEach { desc ->
            assertNotNull("Missing adapter for ${desc.id}", manager.getAdapter(desc.id))
        }
    }

    @Test
    fun `compatibility verification matrix classifies all 33 ecosystems with non-executable boundaries`() {
        val matrix = CompatibilityManager.buildVerificationMatrix()
        assertEquals(33, matrix.size)
        assertTrue(matrix.all { it.runtimeCapabilities.isNotEmpty() && it.nonExecutableSecurityReason.isNotBlank() })
        val companion = matrix.filter {
            it.verificationCategory ==
                EcosystemVerificationCategory.REQUIRES_COMPANION_SERVER
        }
            .map { it.descriptor.id }
            .toSet()
        assertEquals(setOf("suwayomi", "sumidoku", "moku"), companion)
    }

    @Test
    fun `health monitor enforces https and loopback transport policy`() {
        val monitor = ExtensionHealthMonitor()
        val unsafePublicHttp = EcosystemSourceEntity(
            id = "s1",
            ecosystemId = "mihon",
            name = "Insecure Repo",
            mediaTypesCsv = "MANGA",
            endpointUrl = "http://insecure.example.org/index.min.json",
            healthStatus = "HEALTHY",
        )
        val unsafeReport = monitor.evaluateSource(unsafePublicHttp)
        assertFalse(unsafeReport.isHttpsOrLoopback)
        assertEquals("UNSAFE_TRANSPORT", unsafeReport.status)

        val localSuwayomi = EcosystemSourceEntity(
            id = "s2",
            ecosystemId = "suwayomi",
            name = "Local Suwayomi",
            mediaTypesCsv = "MANGA",
            endpointUrl = "http://127.0.0.1:4567",
            healthStatus = "HEALTHY",
        )
        val localReport = monitor.evaluateSource(localSuwayomi)
        assertTrue(localReport.isHttpsOrLoopback)
        assertEquals("HEALTHY", localReport.status)
    }

    @Test
    fun `opds parser extracts acquisition links and anime stream resolver enforces safe schemes`() {
        val opdsXml = """
            <feed>
              <entry>
                <title>OPDS Sample Novel</title>
                <author><name>Author X</name></author>
                <summary>Book summary</summary>
                <link rel="http://opds-spec.org/image" href="https://opds.example.org/cover.jpg"/>
                <link rel="http://opds-spec.org/acquisition" type="application/epub+zip" href="/books/sample.epub"/>
              </entry>
            </feed>
        """.trimIndent()
        val outcome = EcosystemBridgeClient.parseEcosystemPayload("sumidoku", opdsXml, "https://opds.example.org")
        assertEquals(1, outcome.mediaItems.size)
        assertEquals("https://opds.example.org/books/sample.epub", outcome.mediaItems.first().externalUrl)

        val resolver = DefaultAnimeStreamResolver()
        val httpsStream = resolver.resolveStream("https://cdn.example.org/ep1/master.m3u8")
        assertTrue(httpsStream is ResolvedStream.Ready)
        assertEquals("HLS", (httpsStream as ResolvedStream.Ready).formatHint)

        val localContent = resolver.resolveStream("content://media/external/video/media/42")
        assertTrue(localContent is ResolvedStream.Ready && localContent.isLocal)

        val badHttp = resolver.resolveStream("http://public-insecure.example.org/video.mp4")
        assertTrue(badHttp is ResolvedStream.Invalid)
    }
}
