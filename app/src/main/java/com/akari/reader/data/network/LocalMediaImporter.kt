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
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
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
                        unreadCount = 1
                    )
                    val ep = ChapterEntity(
                        id = "${mediaId}_ep_1",
                        mediaId = mediaId,
                        chapterNumber = 1f,
                        title = displayName.substringBeforeLast('.'),
                        videoStreamUrl = uri.toString(),
                        isDownloaded = true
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
                        unreadCount = parsed.chapters.size
                    )
                    val chapters = parsed.chapters.mapIndexed { idx, ch ->
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true
                        )
                    }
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
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = title ?: displayName.substringBeforeLast('.'),
                        author = "Local Document",
                        synopsis = "Imported local HTML novel (${parsed.size} chapters).",
                        mediaType = MediaType.NOVEL,
                        sourceId = "source_local",
                        sourceName = "Local Device (HTML)",
                        coverUrl = "",
                        inLibrary = true,
                        unreadCount = parsed.size
                    )
                    val chapters = parsed.mapIndexed { idx, ch ->
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true
                        )
                    }
                    LocalImportResult.MediaImported(item, chapters)
                }

                else -> {
                    val text = readTextSafely(uri)
                        ?: return@runCatching LocalImportResult.Failed("Unable to open text file. Ensure UTF-8 encoding and read permission.")
                    if (text.isBlank()) {
                        return@runCatching LocalImportResult.Failed("The selected file is empty.")
                    }
                    val mediaId = "local_novel_${UUID.randomUUID()}"
                    val parsedChapters = NovelParser.splitTxtIntoChapters(text, fallbackPrefix = "Section")
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = displayName.substringBeforeLast('.'),
                        author = "Local Document",
                        synopsis = "Imported local novel (${parsedChapters.size} chapters detected).",
                        mediaType = MediaType.NOVEL,
                        sourceId = "source_local",
                        sourceName = "Local Device",
                        coverUrl = "",
                        inLibrary = true,
                        unreadCount = parsedChapters.size
                    )
                    val chapters = parsedChapters.mapIndexed { idx, ch ->
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            textContent = ch.content,
                            isDownloaded = true
                        )
                    }
                    LocalImportResult.MediaImported(item, chapters)
                }
            }
        }.getOrElse { e ->
            LocalImportResult.Failed(e.localizedMessage ?: "Import failed.")
        }
    }

    private fun readTextSafely(uri: Uri): String? {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }

    private fun importCbz(uri: Uri, displayName: String): LocalImportResult {
        val mediaId = "local_cbz_${UUID.randomUUID()}"
        val outDir = File(context.filesDir, "cbz/$mediaId").apply { mkdirs() }
        val pagePaths = mutableListOf<String>()

        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                val imageExts = setOf("jpg", "jpeg", "png", "webp")
                val entries = mutableListOf<Pair<String, ByteArray>>()
                while (entry != null) {
                    val name = entry.name
                    val ext = name.substringAfterLast('.', "").lowercase()
                    if (!entry.isDirectory && ext in imageExts) {
                        entries.add(name to zip.readBytes())
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                entries.sortedBy { it.first }.forEachIndexed { idx, (_, bytes) ->
                    val outFile = File(outDir, "page_${idx.toString().padStart(4, '0')}.img")
                    outFile.writeBytes(bytes)
                    pagePaths.add(Uri.fromFile(outFile).toString())
                }
            }
        }

        if (pagePaths.isEmpty()) {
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
            unreadCount = 1
        )
        val ch = ChapterEntity(
            id = "${mediaId}_ch_1",
            mediaId = mediaId,
            chapterNumber = 1f,
            title = "Chapter 1 (${pagePaths.size} pages)",
            pageUrlsJson = json.encodeToString(pagePaths),
            isDownloaded = true
        )
        return LocalImportResult.MediaImported(item, listOf(ch))
    }

    private fun importEpub(uri: Uri, displayName: String): LocalImportResult {
        val mediaId = "local_epub_${UUID.randomUUID()}"
        val textEntries = linkedMapOf<String, ByteArray>()
        var coverUri = ""

        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                var totalBytes = 0L
                while (entry != null) {
                    val name = entry.name
                    val ext = name.substringAfterLast('.', "").lowercase()
                    if (!entry.isDirectory && totalBytes < 24_000_000L) {
                        if (ext in setOf("xml", "opf", "ncx", "xhtml", "html", "htm")) {
                            val bytes = zip.readBytes()
                            totalBytes += bytes.size
                            textEntries[name] = bytes
                        } else if (coverUri.isBlank() &&
                            name.contains("cover", ignoreCase = true) &&
                            ext in setOf("jpg", "jpeg", "png", "webp")
                        ) {
                            val coverFile = File(context.filesDir, "epub_covers/$mediaId.$ext").apply {
                                parentFile?.mkdirs()
                            }
                            coverFile.writeBytes(zip.readBytes())
                            coverUri = Uri.fromFile(coverFile).toString()
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        }

        val parsed = NovelParser.parseEpubMetadataAndOrder(textEntries)
            ?: return LocalImportResult.Failed("No readable OPF spine or XHTML sections found inside EPUB.")

        val item = MediaItemEntity(
            id = mediaId,
            title = if (parsed.title == "EPUB Novel") displayName.substringBeforeLast('.') else parsed.title,
            author = parsed.author,
            synopsis = parsed.synopsis,
            mediaType = MediaType.NOVEL,
            sourceId = "source_local",
            sourceName = "Local Device (EPUB)",
            coverUrl = coverUri,
            inLibrary = true,
            unreadCount = parsed.chapters.size
        )
        val chapters = parsed.chapters.mapIndexed { idx, ch ->
            ChapterEntity(
                id = "${mediaId}_ch_${idx + 1}",
                mediaId = mediaId,
                chapterNumber = (idx + 1).toFloat(),
                title = ch.title,
                textContent = ch.content,
                isDownloaded = true
            )
        }
        return LocalImportResult.MediaImported(item, chapters)
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        } ?: uri.lastPathSegment
    }
}
