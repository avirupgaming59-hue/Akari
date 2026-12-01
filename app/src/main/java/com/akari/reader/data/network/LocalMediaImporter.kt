package com.akari.reader.data.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.akari.reader.core.media.NovelParser
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID
import java.util.zip.ZipInputStream

sealed interface LocalImportResult {
    data class MediaImported(val item: MediaItemEntity, val chapters: List<ChapterEntity>) : LocalImportResult
    data class TextPayload(val fileName: String, val content: String) : LocalImportResult
    data class Failed(val reason: String) : LocalImportResult
}

class LocalMediaImporter(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun importDocument(uri: Uri): LocalImportResult = withContext(Dispatchers.IO) {
        runCatching {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // Non-persistable URI from some providers still allows immediate stream read.
            }

            val displayName = resolveDisplayName(uri) ?: "Imported File"
            val ext = displayName.substringAfterLast('.', "").lowercase()
            val mime = context.contentResolver.getType(uri).orEmpty().lowercase()

            when {
                ext == "json" || mime.contains("json") -> {
                    val content = readTextSafely(uri)
                        ?: return@runCatching LocalImportResult.Failed("Unable to read JSON file.")
                    LocalImportResult.TextPayload(displayName, content)
                }

                ext in listOf("mp4", "mkv", "webm", "m4v", "ts", "3gp") || mime.startsWith("video/") -> {
                    val mediaId = "local_vid_${UUID.randomUUID()}"
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = displayName.substringBeforeLast('.'),
                        author = "Local Video",
                        synopsis = "Imported via Storage Access Framework for Media3 playback.",
                        mediaType = MediaType.ANIME,
                        sourceId = "source_local",
                        sourceName = "Local Device",
                        coverUrl = "",
                        externalUrl = uri.toString(),
                        inLibrary = true,
                        unreadCount = 1,
                    )
                    val ep = ChapterEntity(
                        id = "${mediaId}_ep_1",
                        mediaId = mediaId,
                        chapterNumber = 1f,
                        title = displayName.substringBeforeLast('.'),
                        videoStreamUrl = uri.toString(),
                        localFilePath = uri.toString(),
                        isDownloaded = true,
                    )
                    LocalImportResult.MediaImported(item, listOf(ep))
                }

                ext == "cbz" || mime.contains("cbz") -> importCbz(uri, displayName)

                ext == "epub" || mime.contains("epub") -> importEpub(uri, displayName)

                ext == "fb2" -> {
                    val xml = readTextSafely(uri)
                        ?: return@runCatching LocalImportResult.Failed("Unable to read FB2 document.")
                    val parsed = NovelParser.parseFb2(xml, displayName.substringBeforeLast('.'))
                    val mediaId = "local_fb2_${UUID.randomUUID()}"
                    val chapters = parsed.chapters.mapIndexed { idx, ch ->
                        val words = NovelParser.countWords(ch.content)
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true,
                            estimatedReadMinutes = NovelParser.estimateReadingMinutes(words),
                        )
                    }
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = parsed.title,
                        author = parsed.author,
                        synopsis = parsed.synopsis,
                        mediaType = MediaType.NOVEL,
                        sourceId = "source_local",
                        sourceName = "Local Device (FB2)",
                        coverUrl = "",
                        inLibrary = true,
                        unreadCount = chapters.size,
                        wordCount = parsed.wordCount,
                    )
                    LocalImportResult.MediaImported(item, chapters)
                }

                ext in listOf("html", "xhtml", "htm") || mime.contains("html") -> {
                    val html = readTextSafely(uri)
                        ?: return@runCatching LocalImportResult.Failed("Unable to read HTML document.")
                    val (title, plain) = NovelParser.stripHtmlToText(html)
                    if (plain.isBlank()) {
                        return@runCatching LocalImportResult.Failed("No readable text content found inside HTML.")
                    }
                    val parsed = NovelParser.splitTxtIntoChapters(plain, fallbackPrefix = "Section")
                    val mediaId = "local_html_${UUID.randomUUID()}"
                    val totalWords = NovelParser.countWords(plain)
                    val chapters = parsed.mapIndexed { idx, ch ->
                        val words = NovelParser.countWords(ch.content)
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true,
                            estimatedReadMinutes = NovelParser.estimateReadingMinutes(words),
                        )
                    }
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = title ?: displayName.substringBeforeLast('.'),
                        author = "Local Document",
                        synopsis = "Imported local HTML novel (${chapters.size} chapters).",
                        mediaType = MediaType.NOVEL,
                        sourceId = "source_local",
                        sourceName = "Local Device (HTML)",
                        coverUrl = "",
                        inLibrary = true,
                        unreadCount = chapters.size,
                        wordCount = totalWords,
                    )
                    LocalImportResult.MediaImported(item, chapters)
                }

                ext == "md" || ext == "markdown" -> {
                    val rawMd = readTextSafely(uri)
                        ?: return@runCatching LocalImportResult.Failed("Unable to read Markdown document.")
                    val cleaned = NovelParser.cleanMarkdownForReader(rawMd)
                    if (cleaned.isBlank()) {
                        return@runCatching LocalImportResult.Failed("The selected Markdown file is empty.")
                    }
                    val mediaId = "local_md_${UUID.randomUUID()}"
                    val parsedChapters = NovelParser.splitTxtIntoChapters(cleaned, fallbackPrefix = "Section")
                    val totalWords = NovelParser.countWords(cleaned)
                    val chapters = parsedChapters.mapIndexed { idx, ch ->
                        val words = NovelParser.countWords(ch.content)
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true,
                            estimatedReadMinutes = NovelParser.estimateReadingMinutes(words),
                        )
                    }
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = displayName.substringBeforeLast('.'),
                        author = "Local Markdown",
                        synopsis = "Imported Markdown novel (${chapters.size} chapters detected).",
                        mediaType = MediaType.NOVEL,
                        sourceId = "source_local",
                        sourceName = "Local Device (Markdown)",
                        coverUrl = "",
                        inLibrary = true,
                        unreadCount = chapters.size,
                        wordCount = totalWords,
                    )
                    LocalImportResult.MediaImported(item, chapters)
                }

                else -> {
                    val text = readTextSafely(uri)
                        ?: return@runCatching LocalImportResult.Failed(
                            "Unable to open text file. Ensure UTF-8/UTF-16 encoding and read permission.",
                        )
                    if (text.isBlank()) {
                        return@runCatching LocalImportResult.Failed("The selected file is empty.")
                    }
                    val mediaId = "local_novel_${UUID.randomUUID()}"
                    val parsedChapters = NovelParser.splitTxtIntoChapters(text, fallbackPrefix = "Section")
                    val totalWords = NovelParser.countWords(text)
                    val chapters = parsedChapters.mapIndexed { idx, ch ->
                        val words = NovelParser.countWords(ch.content)
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true,
                            estimatedReadMinutes = NovelParser.estimateReadingMinutes(words),
                        )
                    }
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = displayName.substringBeforeLast('.'),
                        author = "Local Document",
                        synopsis = "Imported local novel (${chapters.size} chapters detected).",
                        mediaType = MediaType.NOVEL,
                        sourceId = "source_local",
                        sourceName = "Local Device",
                        coverUrl = "",
                        inLibrary = true,
                        unreadCount = chapters.size,
                        wordCount = totalWords,
                    )
                    LocalImportResult.MediaImported(item, chapters)
                }
            }
        }.getOrElse { e ->
            LocalImportResult.Failed(e.localizedMessage ?: "Import failed.")
        }
    }

    private fun readTextSafely(uri: Uri): String? {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            NovelParser.decodeBytesWithBom(input.readBytes())
        }
    }

    private fun importCbz(uri: Uri, displayName: String): LocalImportResult {
        val mediaId = "local_cbz_${UUID.randomUUID()}"
        val outDir = File(context.filesDir, "AKARI/Manga/$mediaId").apply { mkdirs() }
        val pagePaths = mutableListOf<String>()

        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zip ->
                    var entry = zip.nextEntry
                    val imageExts = setOf("jpg", "jpeg", "png", "webp")
                    val entries = mutableListOf<Pair<String, ByteArray>>()
                    var entryCount = 0
                    var totalBytes = 0L
                    while (entry != null) {
                        entryCount++
                        if (entryCount > MAX_ZIP_ENTRIES) {
                            error("CBZ archive exceeds maximum supported entry count ($MAX_ZIP_ENTRIES).")
                        }
                        val rawName = entry.name
                        val safeName = validateArchiveEntryName(rawName)
                        val ext = safeName.substringAfterLast('.', "").lowercase()
                        if (!entry.isDirectory && ext in imageExts) {
                            val bytes = readZipEntryBounded(zip, MAX_SINGLE_ENTRY_BYTES)
                            totalBytes += bytes.size
                            if (totalBytes > MAX_CBZ_TOTAL_BYTES) {
                                error("CBZ extracted image data exceeds safe 120MB limit.")
                            }
                            entries.add(safeName to bytes)
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                    entries.sortedBy { it.first }.forEachIndexed { idx, (_, bytes) ->
                        val fileName = "page_${idx.toString().padStart(4, '0')}.img"
                        val outFile = safeChildFile(outDir, fileName)
                        outFile.writeBytes(bytes)
                        pagePaths.add(Uri.fromFile(outFile).toString())
                    }
                }
            }
        } catch (e: Exception) {
            outDir.deleteRecursively()
            return LocalImportResult.Failed(e.localizedMessage ?: "Failed to read CBZ archive safely.")
        }

        if (pagePaths.isEmpty()) {
            outDir.deleteRecursively()
            return LocalImportResult.Failed("No readable manga images found in CBZ archive.")
        }

        val item = MediaItemEntity(
            id = mediaId,
            title = displayName.substringBeforeLast('.'),
            author = "Local CBZ",
            synopsis = "Imported local CBZ archive (${pagePaths.size} pages).",
            mediaType = MediaType.MANGA,
            sourceId = "source_local",
            sourceName = "Local Device",
            coverUrl = pagePaths.first(),
            inLibrary = true,
            unreadCount = 1,
        )
        val ch = ChapterEntity(
            id = "${mediaId}_ch_1",
            mediaId = mediaId,
            chapterNumber = 1f,
            title = "Chapter 1 (${pagePaths.size} pages)",
            pageUrlsJson = json.encodeToString(pagePaths),
            localFilePath = outDir.absolutePath,
            isDownloaded = true,
        )
        return LocalImportResult.MediaImported(item, listOf(ch))
    }

    private fun importEpub(uri: Uri, displayName: String): LocalImportResult {
        val mediaId = "local_epub_${UUID.randomUUID()}"
        val textEntries = linkedMapOf<String, ByteArray>()
        val imageEntries = linkedMapOf<String, ByteArray>()
        var fallbackCoverUri = ""
        val coversDir = File(context.filesDir, "AKARI/Covers").apply { mkdirs() }

        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zip ->
                    var entry = zip.nextEntry
                    var totalBytes = 0L
                    var entryCount = 0
                    while (entry != null) {
                        entryCount++
                        if (entryCount > MAX_ZIP_ENTRIES) {
                            error("EPUB archive exceeds maximum supported entry count ($MAX_ZIP_ENTRIES).")
                        }
                        val safeName = validateArchiveEntryName(entry.name)
                        val ext = safeName.substringAfterLast('.', "").lowercase()
                        if (!entry.isDirectory && totalBytes < MAX_EPUB_TEXT_BYTES) {
                            if (ext in setOf("xml", "opf", "ncx", "xhtml", "html", "htm")) {
                                val bytes = readZipEntryBounded(zip, MAX_SINGLE_ENTRY_BYTES)
                                totalBytes += bytes.size
                                if (totalBytes > MAX_EPUB_TEXT_BYTES) {
                                    error("EPUB text payload exceeds safe 32MB limit.")
                                }
                                textEntries[safeName] = bytes
                            } else if (ext in setOf("jpg", "jpeg", "png", "webp")) {
                                val imgBytes = readZipEntryBounded(zip, MAX_SINGLE_ENTRY_BYTES)
                                totalBytes += imgBytes.size
                                if (totalBytes <= MAX_EPUB_TEXT_BYTES) {
                                    imageEntries[safeName] = imgBytes
                                }
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }
        } catch (e: Exception) {
            return LocalImportResult.Failed(e.localizedMessage ?: "Failed to read EPUB archive safely.")
        }

        val parsed = NovelParser.parseEpubMetadataAndOrder(textEntries)
            ?: return LocalImportResult.Failed("No readable OPF spine or XHTML sections found inside EPUB.")

        val coverBytesEntry = parsed.coverPath?.let { path ->
            imageEntries[path] ?: imageEntries.entries.firstOrNull { it.key.equals(path, ignoreCase = true) }?.value
        } ?: imageEntries.entries.firstOrNull { it.key.contains("cover", ignoreCase = true) }?.value

        if (coverBytesEntry != null) {
            val coverExt = parsed.coverPath?.substringAfterLast('.', "jpg")?.take(5) ?: "jpg"
            val coverFile = safeChildFile(coversDir, "$mediaId.$coverExt")
            coverFile.writeBytes(coverBytesEntry)
            fallbackCoverUri = Uri.fromFile(coverFile).toString()
        }

        val chapters = parsed.chapters.mapIndexed { idx, ch ->
            val words = NovelParser.countWords(ch.content)
            ChapterEntity(
                id = "${mediaId}_ch_${idx + 1}",
                mediaId = mediaId,
                chapterNumber = (idx + 1).toFloat(),
                title = ch.title,
                textContent = ch.content,
                isDownloaded = true,
                estimatedReadMinutes = NovelParser.estimateReadingMinutes(words),
            )
        }

        val item = MediaItemEntity(
            id = mediaId,
            title = if (parsed.title == "EPUB Novel") displayName.substringBeforeLast('.') else parsed.title,
            author = parsed.author,
            synopsis = parsed.synopsis,
            mediaType = MediaType.NOVEL,
            sourceId = "source_local",
            sourceName = "Local Device (EPUB)",
            coverUrl = fallbackCoverUri,
            inLibrary = true,
            unreadCount = chapters.size,
            wordCount = parsed.wordCount,
        )
        return LocalImportResult.MediaImported(item, chapters)
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        } ?: uri.lastPathSegment
    }

    companion object {
        const val MAX_ZIP_ENTRIES = 2_000
        const val MAX_SINGLE_ENTRY_BYTES = 20_000_000L
        const val MAX_CBZ_TOTAL_BYTES = 120_000_000L
        const val MAX_EPUB_TEXT_BYTES = 32_000_000L

        fun validateArchiveEntryName(entryName: String): String {
            val normalized = entryName.replace('\\', '/').trim()
            if (normalized.isEmpty()) {
                error("Rejected empty archive entry name.")
            }
            if (normalized.startsWith("/") || normalized.contains("\u0000")) {
                error("Rejected unsafe archive path: $entryName")
            }
            val segments = normalized.split('/')
            if (segments.any { it == ".." }) {
                error("Rejected ZIP Slip traversal entry: $entryName")
            }
            return normalized.trimStart('.').trimStart('/')
        }

        fun safeChildFile(baseDir: File, relativeName: String): File {
            val safeName = validateArchiveEntryName(relativeName)
            val target = File(baseDir, safeName)
            val baseCanonical = baseDir.canonicalPath
            val targetCanonical = target.canonicalPath
            if (targetCanonical != baseCanonical && !targetCanonical.startsWith("$baseCanonical${File.separator}")) {
                error("Rejected path escape outside target directory: $relativeName")
            }
            return target
        }

        fun readZipEntryBounded(zip: ZipInputStream, maxBytes: Long): ByteArray {
            val buffer = ByteArray(8192)
            val out = java.io.ByteArrayOutputStream()
            var total = 0L
            while (true) {
                val read = zip.read(buffer)
                if (read <= 0) break
                total += read
                if (total > maxBytes) {
                    error("Archive entry exceeds single-entry safety limit (${maxBytes / (1024 * 1024)}MB).")
                }
                out.write(buffer, 0, read)
            }
            return out.toByteArray()
        }
    }
}
