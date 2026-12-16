package com.example

import com.example.data.novel.NovelParser
import com.example.universal.AkariSettingsValidator
import com.example.universal.AkariUniversalSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class SettingsAndNovelParserTest {

    @Test
    fun universalSettingsMigrationClampsBoundsAndDetectsConflicts() {
        val legacy = AkariUniversalSettings(
            schemaVersion = 1,
            filterAdultContent = false,
            requirePinnedSignatures = true,
            autoUpdateExtensions = true,
            extensionSandboxTimeoutMs = 200L,
            maxCrashThreshold = 99,
        )
        val migrated = AkariSettingsValidator.migrate(legacy)
        assertEquals(2, migrated.schemaVersion)
        assertTrue(migrated.filterAdultContent)
        assertEquals(3_000L, migrated.extensionSandboxTimeoutMs)
        assertEquals(10, migrated.maxCrashThreshold)

        val conflicts = AkariSettingsValidator.validateConflicts(migrated)
        assertTrue(conflicts.isNotEmpty())
    }

    @Test
    fun parseEpubExtractsMetadataAndSpineChapters() {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("META-INF/container.xml"))
            zos.write(
                """
                <?xml version="1.0"?>
                <container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
                  <rootfiles>
                    <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
                  </rootfiles>
                </container>
                """.trimIndent().toByteArray(Charsets.UTF_8),
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("OEBPS/content.opf"))
            zos.write(
                """
                <package xmlns="http://www.idpf.org/2007/opf" version="3.0">
                  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
                    <dc:title>Moonlight Observatory</dc:title>
                    <dc:creator>Aoi Takahashi</dc:creator>
                  </metadata>
                  <manifest>
                    <item id="ch1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
                    <item id="ch2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
                  </manifest>
                  <spine>
                    <itemref idref="ch1"/>
                    <itemref idref="ch2"/>
                  </spine>
                </package>
                """.trimIndent().toByteArray(Charsets.UTF_8),
            )
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("OEBPS/chapter1.xhtml"))
            zos.write("<html><body><h1>Prologue</h1><p>Stars &amp; tides aligned.</p></body></html>".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("OEBPS/chapter2.xhtml"))
            zos.write("<html><body><h1>Dawn</h1><p>Second chapter prose.</p></body></html>".toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        val parsed = NovelParser.parseEpub(ByteArrayInputStream(baos.toByteArray()), fallbackTitle = "Fallback")
        assertEquals("Moonlight Observatory", parsed.title)
        assertEquals("Aoi Takahashi", parsed.author)
        assertEquals(2, parsed.chapters.size)
        assertEquals("Prologue", parsed.chapters[0].title)
        assertTrue(parsed.chapters[0].contentText.contains("Stars & tides aligned."))
        assertEquals("Dawn", parsed.chapters[1].title)
    }

    @Test
    fun parseTxtSplitsMultipleChaptersAndParseHtmlDecodesEntities() {
        val rawTxt = """
            Chapter 1: Departure
            The train departed at noon.

            Chapter 2: Arrival
            Lanterns lit the harbor.
        """.trimIndent()
        val parsedTxt = NovelParser.parseTxt(rawTxt, fallbackTitle = "Station Notes")
        assertEquals(2, parsedTxt.chapters.size)
        assertEquals("Chapter 1: Departure", parsedTxt.chapters[0].title)
        assertTrue(parsedTxt.chapters[1].contentText.contains("Lanterns lit the harbor."))

        val parsedHtml = NovelParser.parseHtml(
            "<html><head><title>Ignored</title><script>alert(1)</script></head><body><h1>Actual Heading</h1><p>Line&nbsp;1 &lt;ok&gt;</p></body></html>",
        )
        assertEquals("Actual Heading", parsedHtml.title)
        assertEquals("Line 1 <ok>", parsedHtml.chapters.first().contentText.lines().last())
    }

    @Test
    fun countCbzImagePagesCountsSupportedImageFormatsOnly() {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            listOf("001.jpg", "002.png", "003.webp", "ComicInfo.xml", "notes.txt").forEach { name ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(byteArrayOf(1, 2, 3))
                zos.closeEntry()
            }
        }
        val count = NovelParser.countCbzImagePages(ByteArrayInputStream(baos.toByteArray()))
        assertEquals(3, count)
    }
}
