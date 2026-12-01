package com.akari.reader

import com.akari.reader.core.media.NovelParser
import com.akari.reader.core.media.SubtitleParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.Charset

class NovelFormatsVerificationTest {

    @Test
    fun `decodeBytesWithBom decodes UTF-8 and UTF-16LE BOM correctly`() {
        val utf16Content = "বাংলা ও ইংরেজি উপন্যাস"
        val body = utf16Content.toByteArray(Charsets.UTF_16LE)
        val withBom = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + body
        assertEquals(utf16Content, NovelParser.decodeBytesWithBom(withBom))

        val utf8WithBom =
            byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + "Hello AKARI".toByteArray(Charsets.UTF_8)
        assertEquals("Hello AKARI", NovelParser.decodeBytesWithBom(utf8WithBom))
    }

    @Test
    fun `epub OPF parser extracts cover path spine order and word count`() {
        val containerXml = """
            <?xml version="1.0"?>
            <container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
              <rootfiles>
                <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
              </rootfiles>
            </container>
        """.trimIndent().toByteArray()

        val opfXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <package xmlns="http://www.idpf.org/2007/opf" version="3.0">
              <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
                <dc:title>Lantern Over Dhaka</dc:title>
                <dc:creator>Nadia Rahman</dc:creator>
                <meta name="cover" content="cover-img"/>
              </metadata>
              <manifest>
                <item id="cover-img" href="images/cover.jpg" media-type="image/jpeg" properties="cover-image"/>
                <item id="ch1" href="text/ch1.xhtml" media-type="application/xhtml+xml"/>
                <item id="ch2" href="text/ch2.xhtml" media-type="application/xhtml+xml"/>
              </manifest>
              <spine>
                <itemref idref="ch1"/>
                <itemref idref="ch2"/>
              </spine>
            </package>
        """.trimIndent().toByteArray()

        val ch1Html = "<html><body><h1>Chapter One</h1><p>${"word ".repeat(60)}</p></body></html>".toByteArray()
        val ch2Html = "<html><body><h1>Chapter Two</h1><p>${"story ".repeat(80)}</p></body></html>".toByteArray()

        val book = NovelParser.parseEpubMetadataAndOrder(
            mapOf(
                "META-INF/container.xml" to containerXml,
                "OEBPS/content.opf" to opfXml,
                "OEBPS/images/cover.jpg" to byteArrayOf(1, 2, 3),
                "OEBPS/text/ch1.xhtml" to ch1Html,
                "OEBPS/text/ch2.xhtml" to ch2Html,
            ),
        )

        assertNotNull(book)
        assertEquals("Lantern Over Dhaka", book!!.title)
        assertEquals("Nadia Rahman", book.author)
        assertEquals("OEBPS/images/cover.jpg", book.coverPath)
        assertEquals(2, book.chapters.size)
        assertTrue(book.wordCount >= 140)
        assertTrue(NovelParser.estimateReadingMinutes(440) == 2)
    }

    @Test
    fun `subtitle parser supports Shift_JIS and Windows-1252 byte decoding`() {
        val sjisSrt = """
            1
            00:00:01,000 --> 00:00:03,000
            明かりが灯る
        """.trimIndent()
        val sjisBytes = sjisSrt.toByteArray(Charset.forName("Shift_JIS"))
        val sjisCues = SubtitleParser.parseBytes(sjisBytes, "Shift_JIS")
        assertEquals(1, sjisCues.size)
        assertEquals("明かりが灯る", sjisCues.first().text)

        val win1252Srt = """
            1
            00:00:02,000 --> 00:00:04,500
            Café & Résumé
        """.trimIndent()
        val winBytes = win1252Srt.toByteArray(Charset.forName("Windows-1252"))
        val winCues = SubtitleParser.parseBytes(winBytes, "Windows-1252")
        assertEquals(1, winCues.size)
        assertEquals("Café & Résumé", winCues.first().text)
    }
}
