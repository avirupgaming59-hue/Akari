package com.akari.reader.core.media

import java.nio.charset.Charset

data class ParsedNovelChapter(
    val title: String,
    val content: String,
    val sourcePath: String = "",
)

data class ParsedNovelBook(
    val title: String,
    val author: String,
    val synopsis: String,
    val coverPath: String? = null,
    val chapters: List<ParsedNovelChapter>,
    val wordCount: Int = 0,
)

object NovelParser {

    private val chapterHeadingRegex = Regex(
        pattern = """^(?:#{1,3}\s+.+|(?:chapter|chap\.|part|book|prologue|epilogue|interlude)\s*[\dIVXLC.:-]*.*|""" +
            """(?:অধ্যায়|পর্ব|পরিচ্ছেদ|ভূমিকা|উপসংহার)\s*[\d০-৯.:-]*.*|第[\d一二三四五六七八九十百千]+[章話節回].*|プロローグ.*|エピローグ.*)$""",
        options = setOf(RegexOption.IGNORE_CASE),
    )

    fun decodeBytesWithBom(bytes: ByteArray): String {
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()
        ) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        }
        val utf8 = String(bytes, Charsets.UTF_8)
        val replacementCount = utf8.count { it == '\uFFFD' }
        return if (replacementCount > (utf8.length / 20).coerceAtLeast(8)) {
            String(bytes, Charset.forName("windows-1252"))
        } else {
            utf8
        }
    }

    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        val spaceWords = trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
        // Handle CJK / unspaced scripts reasonably if word spacing is sparse.
        val cjkChars = trimmed.count { ch ->
            ch in '\u3040'..'\u30FF' || ch in '\u4E00'..'\u9FFF'
        }
        return if (cjkChars > trimmed.length / 2) {
            (cjkChars / 2).coerceAtLeast(1)
        } else {
            spaceWords
        }
    }

    fun estimateReadingMinutes(wordCount: Int, wordsPerMinute: Int = 220): Int {
        if (wordCount <= 0) return 0
        return ((wordCount + wordsPerMinute - 1) / wordsPerMinute).coerceAtLeast(1)
    }

    fun splitTxtIntoChapters(
        rawText: String,
        fallbackPrefix: String = "Section",
        maxCharsPerChapter: Int = 6500,
    ): List<ParsedNovelChapter> {
        val normalized = rawText
            .replace("\uFEFF", "")
            .replace("\r\n", "\n")
            .trim()
        if (normalized.isEmpty()) {
            return listOf(ParsedNovelChapter("$fallbackPrefix 1", "No readable text content found."))
        }

        val lines = normalized.lines()
        val headingIndices = lines.mapIndexedNotNull { idx, line ->
            val trimmed = line.trim()
            if (trimmed.length in 3..90 && chapterHeadingRegex.matches(trimmed)) idx else null
        }

        if (headingIndices.size >= 2) {
            val detected = mutableListOf<ParsedNovelChapter>()
            if (headingIndices.first() > 0) {
                val preface = lines.subList(0, headingIndices.first()).joinToString("\n").trim()
                if (preface.length > 80) {
                    detected.add(ParsedNovelChapter("Front Matter", preface))
                }
            }
            for (i in headingIndices.indices) {
                val start = headingIndices[i]
                val end = if (i + 1 < headingIndices.size) headingIndices[i + 1] else lines.size
                val heading = lines[start].trim().removePrefix("#").removePrefix("#").removePrefix("#").trim()
                val body = lines.subList(start + 1, end).joinToString("\n").trim()
                if (body.isNotEmpty()) {
                    if (body.length <= maxCharsPerChapter * 3) {
                        detected.add(ParsedNovelChapter(heading, body))
                    } else {
                        chunkByLength(body, maxCharsPerChapter).forEachIndexed { subIdx, part ->
                            val partTitle = if (subIdx == 0) heading else "$heading (Part ${subIdx + 1})"
                            detected.add(ParsedNovelChapter(partTitle, part))
                        }
                    }
                }
            }
            if (detected.isNotEmpty()) return detected
        }

        return chunkByLength(normalized, maxCharsPerChapter).mapIndexed { idx, chunk ->
            ParsedNovelChapter("$fallbackPrefix ${idx + 1}", chunk)
        }
    }

    private fun chunkByLength(text: String, maxCharsPerChapter: Int): List<String> {
        val paragraphs = text.split(Regex("\n{2,}"))
        val chunks = mutableListOf<String>()
        val current = StringBuilder()
        for (p in paragraphs) {
            val trimmed = p.trim()
            if (trimmed.isEmpty()) continue
            if (current.length + trimmed.length > maxCharsPerChapter && current.isNotEmpty()) {
                chunks.add(current.toString().trim())
                current.clear()
            }
            current.append(trimmed).append("\n\n")
        }
        if (current.isNotEmpty()) {
            chunks.add(current.toString().trim())
        }
        return if (chunks.isEmpty()) listOf(text.trim()) else chunks
    }

    fun stripHtmlToText(html: String): Pair<String?, String> {
        val titleMatch = Regex("(?is)<title[^>]*>(.*?)</title>").find(html)?.groupValues?.getOrNull(1)
            ?.let(::decodeHtmlEntities)?.trim()?.takeIf { it.isNotBlank() && it.length <= 90 }
        val headingMatch = Regex("(?is)<h[12][^>]*>(.*?)</h[12]>").find(html)?.groupValues?.getOrNull(1)
            ?.replace(Regex("<[^>]+>"), "")
            ?.let(::decodeHtmlEntities)?.trim()?.takeIf { it.isNotBlank() && it.length <= 90 }

        val plain = html
            .replace(Regex("(?is)<head.*?</head>"), " ")
            .replace(Regex("(?is)<style.*?</style>"), " ")
            .replace(Regex("(?is)<script.*?</script>"), " ")
            .replace(Regex("(?i)<(br|p|div|li|blockquote|h[1-6])[^>]*>"), "\n\n")
            .replace(Regex("<[^>]+>"), " ")
            .let(::decodeHtmlEntities)
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex(" *\n *"), "\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
        return (headingMatch ?: titleMatch) to plain
    }

    fun decodeHtmlEntities(input: String): String {
        var out = input
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&hellip;", "…")
        out = Regex("&#(\\d+);").replace(out) { m ->
            val code = m.groupValues[1].toIntOrNull()
            if (code != null && code in 1..0x10FFFF) String(Character.toChars(code)) else ""
        }
        out = Regex("&#x([0-9a-fA-F]+);").replace(out) { m ->
            val code = m.groupValues[1].toIntOrNull(16)
            if (code != null && code in 1..0x10FFFF) String(Character.toChars(code)) else ""
        }
        return out
    }

    fun cleanMarkdownForReader(rawMarkdown: String): String {
        return rawMarkdown
            .replace("\uFEFF", "")
            .replace("\r\n", "\n")
            .replace(Regex("!\\[[^\\]]*\\]\\([^)]+\\)"), "")
            .replace(Regex("\\[([^\\]]+)\\]\\([^)]+\\)"), "$1")
            .replace(Regex("`{1,3}([^`]+)`{1,3}"), "$1")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("__([^_]+)__"), "$1")
            .replace(Regex("(?m)^>\\s?"), "")
            .trim()
    }

    fun parseFb2(xmlContent: String, fallbackTitle: String): ParsedNovelBook {
        val bookTitle = Regex("(?is)<book-title[^>]*>(.*?)</book-title>").find(xmlContent)
            ?.groupValues?.getOrNull(1)?.let(::decodeHtmlEntities)?.trim()
            ?.takeIf { it.isNotBlank() } ?: fallbackTitle
        val firstName = Regex("(?is)<first-name[^>]*>(.*?)</first-name>").find(xmlContent)
            ?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val lastName = Regex("(?is)<last-name[^>]*>(.*?)</last-name>").find(xmlContent)
            ?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val author = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "FB2 Author" }
        val annotation = Regex("(?is)<annotation[^>]*>(.*?)</annotation>").find(xmlContent)
            ?.groupValues?.getOrNull(1)?.replace(Regex("<[^>]+>"), " ")
            ?.let(::decodeHtmlEntities)?.replace(Regex("\\s+"), " ")?.trim()
            ?.take(400).orEmpty()

        val bodyText = Regex("(?is)<body[^>]*>(.*?)</body>").find(xmlContent)?.groupValues?.getOrNull(1) ?: xmlContent
        val sectionMatches = Regex("(?is)<section[^>]*>(.*?)</section>").findAll(bodyText).toList()

        val chapters = if (sectionMatches.isNotEmpty()) {
            sectionMatches.mapIndexedNotNull { idx, match ->
                val sec = match.groupValues[1]
                val secTitle = Regex("(?is)<title[^>]*>(.*?)</title>").find(sec)?.groupValues?.getOrNull(1)
                    ?.replace(Regex("<[^>]+>"), " ")
                    ?.let(::decodeHtmlEntities)?.replace(Regex("\\s+"), " ")?.trim()
                    ?.takeIf { it.isNotBlank() } ?: "Chapter ${idx + 1}"
                val cleanBody = sec
                    .replace(Regex("(?is)<title[^>]*>.*?</title>"), "")
                    .replace(Regex("(?is)</p>|<empty-line\\s*/>"), "\n\n")
                    .replace(Regex("<[^>]+>"), " ")
                    .let(::decodeHtmlEntities)
                    .replace(Regex("[ \\t]+"), " ")
                    .replace(Regex("\n{3,}"), "\n\n")
                    .trim()
                if (cleanBody.isNotEmpty()) ParsedNovelChapter(secTitle, cleanBody) else null
            }
        } else {
            val plain = bodyText
                .replace(Regex("(?is)</p>|<empty-line\\s*/>"), "\n\n")
                .replace(Regex("<[^>]+>"), " ")
                .let(::decodeHtmlEntities)
                .replace(Regex("[ \\t]+"), " ")
                .replace(Regex("\n{3,}"), "\n\n")
                .trim()
            splitTxtIntoChapters(plain, fallbackPrefix = "Chapter")
        }

        val finalChapters = chapters.ifEmpty { listOf(ParsedNovelChapter("Chapter 1", "No readable text found.")) }
        val words = finalChapters.sumOf { countWords(it.content) }
        return ParsedNovelBook(
            title = bookTitle,
            author = author,
            synopsis = annotation.ifBlank { "Imported FB2 novel (${finalChapters.size} chapters)." },
            chapters = finalChapters,
            wordCount = words,
        )
    }

    fun parseEpubMetadataAndOrder(entries: Map<String, ByteArray>): ParsedNovelBook? {
        val containerXml = entries.entries.firstOrNull {
            it.key.equals("META-INF/container.xml", ignoreCase = true)
        }?.value?.let(::decodeBytesWithBom)

        val opfPath = containerXml?.let {
            Regex("""full-path\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                .find(it)?.groupValues?.getOrNull(1)
        } ?: entries.keys.firstOrNull { it.endsWith(".opf", ignoreCase = true) }

        val opfContent = opfPath?.let { path -> entries[path]?.let(::decodeBytesWithBom) }
        val opfDir = opfPath?.substringBeforeLast('/', "")?.takeIf { it != opfPath } ?: ""

        fun resolveZipPath(href: String): String {
            val cleanHref = href.substringBefore("#").trim().removePrefix("./")
            val combined = if (opfDir.isBlank()) cleanHref else "$opfDir/$cleanHref"
            val parts = mutableListOf<String>()
            combined.split('/').forEach { seg ->
                when (seg) {
                    "", "." -> Unit
                    ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                    else -> parts.add(seg)
                }
            }
            return parts.joinToString("/")
        }

        var title = "EPUB Novel"
        var author = "EPUB Author"
        var synopsis = ""
        var coverZipPath: String? = null
        val tocTitlesByPath = mutableMapOf<String, String>()
        val orderedHtmlPaths = mutableListOf<String>()

        if (opfContent != null) {
            Regex("(?is)<dc:title[^>]*>(.*?)</dc:title>").find(opfContent)?.groupValues?.getOrNull(1)?.let {
                val t = decodeHtmlEntities(it).trim()
                if (t.isNotBlank()) title = t
            }
            Regex("(?is)<dc:creator[^>]*>(.*?)</dc:creator>").find(opfContent)?.groupValues?.getOrNull(1)?.let {
                val a = decodeHtmlEntities(it).trim()
                if (a.isNotBlank()) author = a
            }
            Regex("(?is)<dc:description[^>]*>(.*?)</dc:description>").find(opfContent)?.groupValues?.getOrNull(1)?.let {
                synopsis = decodeHtmlEntities(it.replace(Regex("<[^>]+>"), " ")).replace(Regex("\\s+"), " ").trim().take(400)
            }

            // Cover id from <meta name="cover" content="cover-id"/>
            val coverMetaId = Regex("""(?is)<meta\s+[^>]*name\s*=\s*["']cover["'][^>]*content\s*=\s*["']([^"']+)["']""")
                .find(opfContent)?.groupValues?.getOrNull(1)
                ?: Regex("""(?is)<meta\s+[^>]*content\s*=\s*["']([^"']+)["'][^>]*name\s*=\s*["']cover["']""")
                    .find(opfContent)?.groupValues?.getOrNull(1)

            val idToHref = mutableMapOf<String, String>()
            var ncxHref: String? = null
            var navHref: String? = null
            Regex("""(?is)<item\s+([^>]+?)/?>""").findAll(opfContent).forEach { match ->
                val attrs = match.groupValues[1]
                val id = Regex("""id\s*=\s*["']([^"']+)["']""").find(attrs)?.groupValues?.getOrNull(1)
                val href = Regex("""href\s*=\s*["']([^"']+)["']""").find(attrs)?.groupValues?.getOrNull(1)
                val mediaType = Regex("""media-type\s*=\s*["']([^"']+)["']""").find(attrs)?.groupValues?.getOrNull(1).orEmpty()
                val props = Regex("""properties\s*=\s*["']([^"']+)["']""").find(attrs)?.groupValues?.getOrNull(1).orEmpty()
                if (id != null && href != null) {
                    idToHref[id] = href
                    if (mediaType.contains("dtbncx", ignoreCase = true) || href.endsWith(".ncx", ignoreCase = true)) {
                        ncxHref = href
                    }
                    if (props.contains("nav", ignoreCase = true)) {
                        navHref = href
                    }
                    if (coverZipPath == null && (props.contains("cover-image", ignoreCase = true) || id == coverMetaId)) {
                        coverZipPath = resolveZipPath(href)
                    }
                }
            }

            if (coverZipPath == null && coverMetaId != null) {
                idToHref[coverMetaId]?.let { coverZipPath = resolveZipPath(it) }
            }

            // Parse NCX chapter titles
            ncxHref?.let { href ->
                val ncxXml = entries[resolveZipPath(href)]?.let(::decodeBytesWithBom)
                if (ncxXml != null) {
                    Regex(
                        """(?is)<navPoint[^>]*>.*?<navLabel[^>]*>\s*<text[^>]*>(.*?)</text>.*?</navLabel>""" +
                            """.*?<content\s+[^>]*src\s*=\s*["']([^"']+)["']""",
                    ).findAll(ncxXml)
                        .forEach { m ->
                            val label = decodeHtmlEntities(m.groupValues[1]).trim()
                            val src = resolveZipPath(m.groupValues[2])
                            if (label.isNotBlank()) tocTitlesByPath[src] = label
                        }
                }
            }

            // Parse EPUB3 nav.xhtml titles
            navHref?.let { href ->
                val navHtml = entries[resolveZipPath(href)]?.let(::decodeBytesWithBom)
                if (navHtml != null) {
                    Regex("""(?is)<a\s+[^>]*href\s*=\s*["']([^"']+)["'][^>]*>(.*?)</a>""").findAll(navHtml)
                        .forEach { m ->
                            val src = resolveZipPath(m.groupValues[1])
                            val label = decodeHtmlEntities(m.groupValues[2].replace(Regex("<[^>]+>"), "")).trim()
                            if (label.isNotBlank() && !tocTitlesByPath.containsKey(src)) {
                                tocTitlesByPath[src] = label
                            }
                        }
                }
            }

            // Spine reading order
            Regex("""(?is)<itemref\s+[^>]*idref\s*=\s*["']([^"']+)["']""").findAll(opfContent).forEach { m ->
                val idref = m.groupValues[1]
                val href = idToHref[idref] ?: return@forEach
                val resolved = resolveZipPath(href)
                if (entries.containsKey(resolved)) {
                    orderedHtmlPaths.add(resolved)
                }
            }
        }

        val htmlPaths = if (orderedHtmlPaths.isNotEmpty()) {
            orderedHtmlPaths
        } else {
            entries.keys.filter {
                val ext = it.substringAfterLast('.', "").lowercase()
                ext in setOf("xhtml", "html", "htm")
            }.sorted()
        }

        val chapters = htmlPaths.mapIndexedNotNull { idx, path ->
            val raw = entries[path]?.let(::decodeBytesWithBom) ?: return@mapIndexedNotNull null
            val (detectedHeading, plain) = stripHtmlToText(raw)
            if (plain.length < 40) return@mapIndexedNotNull null
            val chTitle = tocTitlesByPath[path] ?: detectedHeading ?: "Chapter ${idx + 1}"
            ParsedNovelChapter(chTitle, plain, sourcePath = path)
        }

        if (chapters.isEmpty()) return null
        val words = chapters.sumOf { countWords(it.content) }
        return ParsedNovelBook(
            title = title,
            author = author,
            synopsis = synopsis.ifBlank { "Imported EPUB (${chapters.size} chapters)." },
            coverPath = coverZipPath,
            chapters = chapters,
            wordCount = words,
        )
    }
}
