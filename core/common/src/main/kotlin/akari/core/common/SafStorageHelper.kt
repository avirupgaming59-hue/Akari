package akari.core.common

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

data class ImportedSafDocument(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
)

object SafStorageHelper {

    fun persistReadWritePermission(context: Context, uri: Uri, includeWrite: Boolean = true) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
            if (includeWrite) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0
        runCatching {
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
    }

    fun inspectDocument(context: Context, uri: Uri): ImportedSafDocument {
        val resolver = context.contentResolver
        var name = "imported_item"
        var size = -1L
        resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null,
        )
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                    if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                }
            }
        val mime = resolver.getType(uri) ?: guessMimeFromName(name)
        return ImportedSafDocument(uri, name, mime, size)
    }

    fun listTreeChildren(context: Context, treeUri: Uri): List<ImportedSafDocument> {
        val tree = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
        return tree.listFiles().mapNotNull { file ->
            val name = file.name ?: return@mapNotNull null
            ImportedSafDocument(
                uri = file.uri,
                displayName = name,
                mimeType = file.type ?: guessMimeFromName(name),
                sizeBytes = file.length(),
            )
        }.sortedBy { it.displayName.lowercase() }
    }

    /**
     * Streams image entry names from a CBZ/ZIP archive without extracting entire archive into RAM.
     */
    fun listZipImageEntries(context: Context, archiveUri: Uri): List<String> {
        val entries = mutableListOf<String>()
        context.contentResolver.openInputStream(archiveUri)?.use { raw ->
            ZipInputStream(BufferedInputStream(raw)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && isImageExtension(entry.name)) {
                        entries += entry.name
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }
        return entries.sortedWith(naturalFileNameComparator)
    }

    fun readZipEntryBytes(
        context: Context,
        archiveUri: Uri,
        targetEntryName: String,
        maxBytes: Int = 20 * 1024 * 1024,
    ): ByteArray? {
        context.contentResolver.openInputStream(archiveUri)?.use { raw ->
            ZipInputStream(BufferedInputStream(raw)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name == targetEntryName) {
                        val buffer = ByteArrayOutputStream()
                        val chunk = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = zis.read(chunk)
                            if (read <= 0) break
                            total += read
                            if (total > maxBytes) return null
                            buffer.write(chunk, 0, read)
                        }
                        return buffer.toByteArray()
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }
        return null
    }

    fun readTextDocument(context: Context, uri: Uri, maxChars: Int = 500_000): String {
        return context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
            val builder = StringBuilder()
            val buf = CharArray(4096)
            while (builder.length < maxChars) {
                val read = reader.read(buf)
                if (read <= 0) break
                builder.append(buf, 0, read)
            }
            builder.toString()
        } ?: ""
    }

    private fun isImageExtension(name: String): Boolean {
        val lower = name.lowercase()
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".gif")
    }

    private fun guessMimeFromName(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.endsWith(".cbz") -> "application/vnd.comicbook+zip"
            lower.endsWith(".zip") -> "application/zip"
            lower.endsWith(".epub") -> "application/epub+zip"
            lower.endsWith(".txt") -> "text/plain"
            lower.endsWith(".mp4") -> "video/mp4"
            lower.endsWith(".mkv") -> "video/x-matroska"
            lower.endsWith(".akaribk") -> "application/octet-stream"
            else -> "application/octet-stream"
        }
    }

    private val naturalFileNameComparator = Comparator<String> { a, b ->
        val numsA = Regex("""\d+""").findAll(a).map { it.value.toLongOrNull() ?: 0L }.toList()
        val numsB = Regex("""\d+""").findAll(b).map { it.value.toLongOrNull() ?: 0L }.toList()
        if (numsA.isNotEmpty() && numsB.isNotEmpty()) {
            val cmp = numsA.first().compareTo(numsB.first())
            if (cmp != 0) return@Comparator cmp
        }
        a.compareTo(b, ignoreCase = true)
    }
}
