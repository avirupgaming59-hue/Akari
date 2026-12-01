package com.akari.reader

import com.akari.reader.core.media.NovelParser
import com.akari.reader.core.media.SubtitleParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleAndNovelParserTest {

    @Test
    fun `parses srt vtt and ass subtitles and applies sync offset`() {
        val srt = """
            1
            00:00:01,000 --> 00:00:03,000
            <i>Hello AKARI</i>

            2
            00:00:05,000 --> 00:00:07,000
            স্বাগতম
        """.trimIndent()
        val srtCues = SubtitleParser.parse(srt)
        assertEquals(2, srtCues.size)
        assertEquals("Hello AKARI", SubtitleParser.findActiveCueText(srtCues, 2000L, offsetMs = 0L))
        assertEquals("", SubtitleParser.findActiveCueText(srtCues, 2000L, offsetMs = 1500L))
        assertEquals("Hello AKARI", SubtitleParser.findActiveCueText(srtCues, 3500L, offsetMs = 1500L))

        val vtt = """
            WEBVTT

            00:02.500 --> 00:04.500
            WebVTT line
        """.trimIndent()
        assertEquals("WebVTT line", SubtitleParser.parse(vtt).first().text)

        val ass = """
            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:10.00,0:00:12.50,Default,,0,0,0,,{\an8}First\NSecond
        """.trimIndent()
        val assCues = SubtitleParser.parse(ass)
        assertEquals(1, assCues.size)
        assertEquals("First\nSecond", assCues.first().text)
        assertEquals(10_000L, assCues.first().startMs)
    }

    @Test
    fun `detects english and bengali chapters cleanly`() {
        val sample = """
            অধ্যায় ১: আলোর সন্ধানে
            এই গল্প শুরু হয় এক শান্ত রাতে। অনেক দূরের শহরে আলো জ্বলে উঠেছিল।

            অধ্যায় ২: নতুন পথ
            সকালবেলায় নতুন যাত্রা শুরু হলো।
        """.trimIndent()
        val chapters = NovelParser.splitTxtIntoChapters(sample)
        assertEquals(2, chapters.size)
        assertTrue(chapters[0].title.contains("অধ্যায় ১"))
        assertTrue(chapters[1].title.contains("অধ্যায় ২"))
    }

    @Test
    fun `parses fb2 sections and epub opf spine order with ncx titles`() {
        val fb2 = """
            <FictionBook>
              <description><title-info><book-title>Moonlight Novel</book-title><author><first-name>A.</first-name><last-name>Sen</last-name></author></title-info></description>
              <body>
                <section><title><p>Prologue</p></title><p>Opening paragraph with plenty of text.</p></section>
                <section><title><p>Chapter 1</p></title><p>Main story paragraph.</p></section>
              </body>
            </FictionBook>
        """.trimIndent()
        val parsedFb2 = NovelParser.parseFb2(fb2, "Fallback")
        assertEquals("Moonlight Novel", parsedFb2.title)
        assertEquals("A. Sen", parsedFb2.author)
        assertEquals(2, parsedFb2.chapters.size)
        assertEquals("Prologue", parsedFb2.chapters[0].title)

        val epubEntries = mapOf(
            "META-INF/container.xml" to """<container><rootfiles><rootfile full-path="OEBPS/content.opf"/></rootfiles></container>""".toByteArray(),
            "OEBPS/content.opf" to """
                <package>
                  <metadata><dc:title>Akari Tales</dc:title><dc:creator>Author B</dc:creator></metadata>
                  <manifest>
                    <item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>
                    <item id="c2" href="ch2.xhtml" media-type="application/xhtml+xml"/>
                    <item id="c1" href="ch1.xhtml" media-type="application/xhtml+xml"/>
                  </manifest>
                  <spine toc="ncx">
                    <itemref idref="c1"/>
                    <itemref idref="c2"/>
                  </spine>
                </package>
            """.toByteArray(),
            "OEBPS/toc.ncx" to """
                <ncx><navMap>
                  <navPoint><navLabel><text>First Chapter</text></navLabel><content src="ch1.xhtml"/></navPoint>
                  <navPoint><navLabel><text>Second Chapter</text></navLabel><content src="ch2.xhtml"/></navPoint>
                </navMap></ncx>
            """.toByteArray(),
            "OEBPS/ch1.xhtml" to "<html><body><p>${"Chapter one text ".repeat(5)}</p></body></html>".toByteArray(),
            "OEBPS/ch2.xhtml" to "<html><body><p>${"Chapter two text ".repeat(5)}</p></body></html>".toByteArray(),
        )
        val parsedEpub = NovelParser.parseEpubMetadataAndOrder(epubEntries)
        assertNotNull(parsedEpub)
        assertEquals("Akari Tales", parsedEpub!!.title)
        assertEquals("First Chapter", parsedEpub.chapters[0].title)
        assertEquals("Second Chapter", parsedEpub.chapters[1].title)
    }
}
