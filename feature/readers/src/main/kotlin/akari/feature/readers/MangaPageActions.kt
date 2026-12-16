package akari.feature.readers

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import akari.core.database.LibraryRepository
import akari.core.media.LibraryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object MangaPageActions {

    fun sanitizeFileSegment(raw: String, fallback: String = "manga"): String {
        val cleaned = raw.replace(Regex("""[^A-Za-z0-9._-]+"""), "_").trim('_')
        return cleaned.ifBlank { fallback }.take(64)
    }

    /**
     * Generates a collision-safe filename that never silently overwrites an existing file name.
     */
    fun buildUniqueFileName(
        baseName: String,
        extension: String = "png",
        existingNames: Set<String>,
    ): String {
        val cleanBase = sanitizeFileSegment(baseName, "page")
        val cleanExt = extension.trimStart('.').ifBlank { "png" }
        val primary = "$cleanBase.$cleanExt"
        if (primary !in existingNames) return primary
        var counter = 1
        while (counter < 10_000) {
            val candidate = "${cleanBase}_${counter}.$cleanExt"
            if (candidate !in existingNames) return candidate
            counter++
        }
        return "${cleanBase}_${System.currentTimeMillis()}.$cleanExt"
    }

    suspend fun savePageToPictures(
        context: Context,
        bitmap: Bitmap,
        mangaTitle: String,
        chapterTitle: String,
        pageNumber: Int,
        safTreeUri: Uri? = null,
        exportFormat: String = "PNG",
        exportQuality: Int = 95,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeQuality = exportQuality.coerceIn(70, 100)
            val (ext, mime, format) = when (exportFormat.uppercase()) {
                "JPEG", "JPG" -> Triple("jpg", "image/jpeg", Bitmap.CompressFormat.JPEG)
                "WEBP" -> Triple("webp", "image/webp", Bitmap.CompressFormat.WEBP_LOSSY)
                else -> Triple("png", "image/png", Bitmap.CompressFormat.PNG)
            }
            val baseName = "${sanitizeFileSegment(chapterTitle, "ch")}_p${pageNumber.toString().padStart(3, '0')}"
            if (safTreeUri != null) {
                val rootDoc = DocumentFile.fromTreeUri(context, safTreeUri)
                    ?: error("Selected folder is no longer accessible.")
                val folderName = sanitizeFileSegment(mangaTitle, "AKARI_Manga")
                val targetDir = rootDoc.findFile(folderName)?.takeIf { it.isDirectory }
                    ?: rootDoc.createDirectory(folderName)
                    ?: rootDoc
                val existing = targetDir.listFiles().mapNotNull { it.name }.toSet()
                val fileName = buildUniqueFileName(baseName, ext, existing)
                val outFile = targetDir.createFile(mime, fileName)
                    ?: error("Unable to create image file in SAF folder.")
                context.contentResolver.openOutputStream(outFile.uri)?.use { stream ->
                    check(bitmap.compress(format, safeQuality, stream)) {
                        "Failed to encode $ext."
                    }
                } ?: error("Unable to open output stream.")
                return@runCatching "Saved $folderName/$fileName"
            }

            val folderSegment = "${Environment.DIRECTORY_PICTURES}/AKARI/${sanitizeFileSegment(mangaTitle, "Manga")}"
            val existingNames = queryExistingMediaStoreNames(context, folderSegment)
            val uniqueName = buildUniqueFileName(baseName, ext, existingNames)
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, uniqueName)
                put(MediaStore.Images.Media.MIME_TYPE, mime)
                put(MediaStore.Images.Media.RELATIVE_PATH, folderSegment)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create MediaStore entry.")
            try {
                resolver.openOutputStream(uri)?.use { stream ->
                    check(bitmap.compress(format, safeQuality, stream)) {
                        "Failed to encode $ext."
                    }
                } ?: error("Failed to open MediaStore stream.")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (t: Throwable) {
                resolver.delete(uri, null, null)
                throw t
            }
            "Saved to Pictures/AKARI/${sanitizeFileSegment(mangaTitle)}/$uniqueName"
        }
    }

    private fun queryExistingMediaStoreNames(context: Context, relativePathPrefix: String): Set<String> {
        val names = mutableSetOf<String>()
        val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        val selection = "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"
        val args = arrayOf("$relativePathPrefix%")
        runCatching {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                args,
                null,
            )?.use { cursor ->
                val idx = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                while (idx >= 0 && cursor.moveToNext()) {
                    cursor.getString(idx)?.let(names::add)
                }
            }
        }
        return names
    }

    suspend fun copyPageToClipboard(
        context: Context,
        bitmap: Bitmap,
        label: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val uri = writeTempShareImage(context, bitmap, "akari_clip_${System.currentTimeMillis()}.png")
            val clip = ClipData.newUri(context.contentResolver, label, uri)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            withContext(Dispatchers.Main) {
                clipboard.setPrimaryClip(clip)
            }
            "Page copied to clipboard"
        }
    }

    suspend fun sharePage(
        context: Context,
        bitmap: Bitmap,
        shareTitle: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val uri = writeTempShareImage(context, bitmap, "akari_share_${System.currentTimeMillis()}.png")
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, shareTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, shareTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            withContext(Dispatchers.Main) {
                context.startActivity(chooser)
            }
        }
    }

    suspend fun setAsCover(
        context: Context,
        entry: LibraryEntry,
        bitmap: Bitmap,
        libraryRepository: LibraryRepository,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val coversDir = File(context.filesDir, "covers").apply { mkdirs() }
            val coverFile = File(coversDir, "${sanitizeFileSegment(entry.id, "cover")}.png")
            FileOutputStream(coverFile).use { fos ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)) {
                    "Unable to save cover image."
                }
            }
            val coverUri = Uri.fromFile(coverFile).toString()
            libraryRepository.upsertDeduped(entry.copy(coverUri = coverUri, updatedAt = System.currentTimeMillis()))
            "Updated series cover"
        }
    }

    private fun writeTempShareImage(context: Context, bitmap: Bitmap, fileName: String): Uri {
        val shareDir = File(context.cacheDir, "shared_pages").apply { mkdirs() }
        // Keep cache clean (retain last 8 shared images)
        shareDir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(8)?.forEach { it.delete() }
        val file = File(shareDir, fileName)
        FileOutputStream(file).use { fos ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)) {
                "Failed to prepare PNG for sharing."
            }
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }
}
