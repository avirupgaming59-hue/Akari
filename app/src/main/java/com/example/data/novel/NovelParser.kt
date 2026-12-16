package com.example.data.novel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

data class ParsedNovelChapter(
    val title: String,
    val contentText: String,
)

data class ParsedNovelBook(
    val title: String,
    val author: String,
    val chapters: List<ParsedNovelChapter>,
)

/**
 * Pure Kotlin/Android multi-format importer & parser supporting EPUB, TXT, HTML, PDF, and CBZ archives.
 */
object NovelParser {

    fun parseEpub(inputStream: InputStream, fallbackTitle: String = "Imported EPUB"): ParsedNovelBook {
        val zipEntries = mutableMapOf<String, ByteArray>()
        ZipInputStream(inputStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    zipEntries[entry.name] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val containerBytes = zipEntries["META-INF/container.xml"]
        val opfPath = containerBytes?.let { extractOpfPath(it) }
            ?: zipEntries.keys.firstOrNull { it.endsWith(".opf", ignoreCase = true) }

        val opfBaseDir = opfPath?.substringBeforeLast('/', "")?.let {
            if (it.isNotEmpty()) "$it/" else ""
        }.orEmpty()

        var title = fallbackTitle
        var author = "Unknown Author"
        val spinePaths = mutableListOf<String>()

        if (opfPath != null && zipEntries[opfPath] != null) {
            val parsedOpf = parseOpf(zipEntries.getValue(opfPath))
            if (parsedOpf.title.isNotBlank()) title = parsedOpf.title
            if (parsedOpf.author.isNotBlank()) author = parsedOpf.author
            parsedOpf.spineHrefs.forEach { href ->
                val resolved = if (href.startsWith(opfBaseDir)) href else "$opfBaseDir$href"
                spinePaths += resolved
            }
        }

        val candidateChapters = if (spinePaths.isNotEmpty()) {
            spinePaths.filter { zipEntries.containsKey(it) }
        } else {
            zipEntries.keys.filter {
                it.endsWith(".xhtml", ignoreCase = true) || it.endsWith(".html", ignoreCase = true)
            }.sorted()
        }

        val chapters = candidateChapters.mapIndexedNotNull { idx, path ->
            val rawHtml = zipEntries[path]?.toString(Charsets.UTF_8).orEmpty()
            val plain = stripHtmlToProse(rawHtml)
            if (plain.isBlank()) return@mapIndexedNotNull null
            val heading = extractHtmlTitle(rawHtml)?.takeIf { it.isNotBlank() } ?: "Chapter ${idx + 1}"
            ParsedNovelChapter(title = heading, contentText = plain)
        }.ifEmpty {
            listOf(ParsedNovelChapter(title = "Chapter 1", contentText = "EPUB loaded ($title), no text spine entries found."))
        }

        return ParsedNovelBook(title = title, author = author, chapters = chapters)
    }

    fun parseTxt(rawText: String, fallbackTitle: String = "Imported Text"): ParsedNovelBook {
        val normalized = rawText.replace("\r\n", "\n").trim()
        val chapterSplitter = Regex("(?m)^(?:Chapter|Ch\\.|PART)\\s+\\d+.*$")
        val matches = chapterSplitter.findAll(normalized).toList()
        if (matches.size <= 1) {
            return ParsedNovelBook(
                title = fallbackTitle,
                author = "Local Text",
                chapters = listOf(ParsedNovelChapter("Chapter 1 — $fallbackTitle", normalized.ifBlank { "(Empty text file)" })),
            )
        }
        val chapters = mutableListOf<ParsedNovelChapter>()
        for (i in matches.indices) {
            val start = matches[i].range.first
            val end = if (i + 1 < matches.size) matches[i + 1].range.first else normalized.length
            val section = normalized.substring(start, end).trim()
            val heading = section.lineSequence().firstOrNull()?.trim().orEmpty().ifBlank { "Chapter ${i + 1}" }
            chapters += ParsedNovelChapter(title = heading, contentText = section)
        }
        return ParsedNovelBook(title = fallbackTitle, author = "Local Text", chapters = chapters)
    }

    fun parseHtml(rawHtml: String, fallbackTitle: String = "Imported HTML"): ParsedNovelBook {
        val title = extractHtmlTitle(rawHtml)?.ifBlank { null } ?: fallbackTitle
        val prose = stripHtmlToProse(rawHtml)
        return ParsedNovelBook(
            title = title,
            author = "HTML Document",
            chapters = listOf(ParsedNovelChapter(title = title, contentText = prose.ifBlank { "(Empty HTML)" })),
        )
    }

    fun countCbzImagePages(inputStream: InputStream): Int {
        var count = 0
        ZipInputStream(inputStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val lower = entry.name.lowercase()
                if (!entry.isDirectory && (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp"))) {
                    count++
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return count
    }

    suspend fun renderPdfPageBitmap(context: Context, uri: Uri, pageIndex: Int): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val pfd: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return@runCatching null
            pfd.use { fd ->
                PdfRenderer(fd).use { renderer ->
                    if (pageIndex !in 0 until renderer.pageCount) return@runCatching null
                    renderer.openPage(pageIndex).use { page ->
                        val bmp = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }
        }.getOrNull()
    }

    fun stripHtmlToProse(html: String): String {
        return html
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<(br|BR)\\s*/?>"), "\n")
            .replace(Regex("</(p|div|h1|h2|h3|h4|li|blockquote)>", RegexOption.IGNORE_CASE), "\n\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun extractHtmlTitle(html: String): String? {
        val h1 = Regex("<h[12][^>]*>(.*?)</h[12]>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html)?.groupValues?.getOrNull(1)?.replace(Regex("<[^>]+>"), "")?.trim()
        if (!h1.isNullOrBlank()) return h1
        return Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html)?.groupValues?.getOrNull(1)?.trim()
    }

    private fun extractOpfPath(containerBytes: ByteArray): String? {
        return runCatching {
            val dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
            }
            val doc = dbf.newDocumentBuilder().parse(ByteArrayInputStream(containerBytes))
            val nodes = doc.getElementsByTagName("rootfile")
            if (nodes.length > 0) {
                nodes.item(0).attributes?.getNamedItem("full-path")?.nodeValue?.takeIf { it.isNotBlank() }
            } else {
                null
            }
        }.getOrNull()
    }

    private data class OpfSummary(
        val title: String,
        val author: String,
        val spineHrefs: List<String>,
    )

    private fun parseOpf(opfBytes: ByteArray): OpfSummary {
        var title = ""
        var author = ""
        val manifestMap = mutableMapOf<String, String>()
        val spineIds = mutableListOf<String>()
        runCatching {
            val dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
            }
            val doc = dbf.newDocumentBuilder().parse(ByteArrayInputStream(opfBytes))
            val allNodes = doc.getElementsByTagName("*")
            for (i in 0 until allNodes.length) {
                val node = allNodes.item(i)
                val localName = (node.localName ?: node.nodeName).substringAfter(':').lowercase()
                when (localName) {
                    "title" -> if (title.isBlank()) title = node.textContent?.trim().orEmpty()
                    "creator" -> if (author.isBlank()) author = node.textContent?.trim().orEmpty()
                    "item" -> {
                        val id = node.attributes?.getNamedItem("id")?.nodeValue
                        val href = node.attributes?.getNamedItem("href")?.nodeValue
                        if (!id.isNullOrBlank() && !href.isNullOrBlank()) {
                            manifestMap[id] = href
                        }
                    }
                    "itemref" -> {
                        val idref = node.attributes?.getNamedItem("idref")?.nodeValue
                        if (!idref.isNullOrBlank()) spineIds += idref
                    }
                }
            }
        }
        return OpfSummary(
            title = title,
            author = author,
            spineHrefs = spineIds.mapNotNull { manifestMap[it] },
        )
    }
}
