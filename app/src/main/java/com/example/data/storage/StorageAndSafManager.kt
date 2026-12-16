package com.example.data.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

data class StorageCategoryStat(
    val key: String,
    val label: String,
    val sizeBytes: Long,
    val fileCount: Int,
)

data class StorageOverview(
    val totalDeviceBytes: Long,
    val availableDeviceBytes: Long,
    val isLowStorage: Boolean,
    val hasSdCardVolume: Boolean,
    val vaultRootPath: String,
    val categories: List<StorageCategoryStat>,
) {
    val akariUsedBytes: Long get() = categories.sumOf { it.sizeBytes }
}

/**
 * Storage, SD Card & Android 11+ Scoped Storage (SAF) Manager.
 * Zero broad legacy storage permissions used; relies exclusively on app-scoped storage and DocumentFile SAF URIs.
 */
class StorageAndSafManager(private val context: Context) {

    fun getDownloadsRoot(preferSdCard: Boolean): File {
        val externalDirs = context.getExternalFilesDirs(null).filterNotNull()
        val chosenBase = if (preferSdCard && externalDirs.size > 1) {
            externalDirs[1]
        } else {
            externalDirs.firstOrNull() ?: context.filesDir
        }
        return File(chosenBase, "akari_vault").apply { mkdirs() }
    }

    fun getCategoryDir(category: String, preferSdCard: Boolean = false): File {
        return File(getDownloadsRoot(preferSdCard), category).apply { mkdirs() }
    }

    fun persistSafPermission(uri: Uri): String {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        val doc = DocumentFile.fromTreeUri(context, uri)
        return doc?.name ?: uri.lastPathSegment ?: "Selected SAF Folder"
    }

    suspend fun writeFileToSafOrInternal(
        safTreeUri: String?,
        subFolder: String,
        fileName: String,
        bytes: ByteArray,
        preferSdCard: Boolean = false,
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val checksum = sha256Hex(bytes)
            if (!safTreeUri.isNullOrBlank()) {
                val treeUri = Uri.parse(safTreeUri)
                val rootDoc = DocumentFile.fromTreeUri(context, treeUri)
                if (rootDoc != null && rootDoc.canWrite()) {
                    val folderDoc = rootDoc.findFile(subFolder)?.takeIf { it.isDirectory }
                        ?: rootDoc.createDirectory(subFolder)
                    val targetParent = folderDoc ?: rootDoc
                    targetParent.findFile(fileName)?.delete()
                    val created = targetParent.createFile("application/octet-stream", fileName)
                        ?: error("Could not create SAF file $fileName")
                    context.contentResolver.openOutputStream(created.uri)?.use { out ->
                        out.write(bytes)
                    } ?: error("Cannot open SAF output stream")
                    return@runCatching created.uri.toString() to checksum
                }
            }
            val dir = getCategoryDir(subFolder, preferSdCard)
            val file = File(dir, fileName)
            file.writeBytes(bytes)
            file.absolutePath to checksum
        }
    }

    suspend fun readSafDocumentText(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Unable to read selected file")
        }
    }

    suspend fun listSafDocuments(safTreeUri: String): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            val root = DocumentFile.fromTreeUri(context, Uri.parse(safTreeUri)) ?: return@runCatching emptyList()
            root.listFiles().mapNotNull { it.name }
        }.getOrDefault(emptyList())
    }

    suspend fun inspectStorage(preferSdCard: Boolean): StorageOverview = withContext(Dispatchers.IO) {
        val root = getDownloadsRoot(preferSdCard)
        val stat = runCatching { StatFs(root.absolutePath) }.getOrNull()
        val total = stat?.totalBytes ?: Environment.getDataDirectory().totalSpace
        val avail = stat?.availableBytes ?: Environment.getDataDirectory().usableSpace
        val low = avail < 250L * 1024L * 1024L

        val externalDirs = context.getExternalFilesDirs(null).filterNotNull()
        val hasSdCard = externalDirs.size > 1

        val imageCacheDir = File(context.cacheDir, "image_cache")
        val thumbCacheDir = File(context.cacheDir, "thumb_cache")
        val tempDir = File(context.cacheDir, "temp")

        val categories = listOf(
            measureDir("manga", "Manga Downloads", File(root, "manga")),
            measureDir("comic", "Comic Archives", File(root, "comic")),
            measureDir("novel", "Novels & EPUB/PDF", File(root, "novel")),
            measureDir("anime", "Anime Episodes", File(root, "anime")),
            measureDir("video", "Local Videos", File(root, "video")),
            measureDir("extensions", "Extension Specs", File(root, "extensions")),
            measureDir("backups", "Local Backups", File(root, "backups")),
            measureDir("image_cache", "Image Cache", imageCacheDir),
            measureDir("thumb_cache", "Thumbnail Cache", thumbCacheDir),
            measureDir("temp", "Temp Cache", tempDir),
        )

        StorageOverview(
            totalDeviceBytes = total,
            availableDeviceBytes = avail,
            isLowStorage = low,
            hasSdCardVolume = hasSdCard,
            vaultRootPath = root.absolutePath,
            categories = categories,
        )
    }

    suspend fun clearImageAndTempCache(): Long = withContext(Dispatchers.IO) {
        var reclaimed = 0L
        listOf("image_cache", "thumb_cache", "temp").forEach { folder ->
            val dir = File(context.cacheDir, folder)
            reclaimed += computeFolderBytes(dir).first
            dir.deleteRecursively()
            dir.mkdirs()
        }
        reclaimed
    }

    suspend fun clearAllDownloads(): Long = withContext(Dispatchers.IO) {
        val root = getDownloadsRoot(false)
        val reclaimed = computeFolderBytes(root).first
        root.deleteRecursively()
        root.mkdirs()
        reclaimed
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyFileChecksum(pathOrUri: String, expectedHex: String): Boolean {
        return runCatching {
            val bytes = if (pathOrUri.startsWith("content://")) {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.use { it.readBytes() }
            } else {
                File(pathOrUri).takeIf { it.exists() }?.readBytes()
            } ?: return false
            sha256Hex(bytes).equals(expectedHex, ignoreCase = true)
        }.getOrDefault(false)
    }

    private fun measureDir(key: String, label: String, dir: File): StorageCategoryStat {
        val (bytes, count) = computeFolderBytes(dir)
        return StorageCategoryStat(key, label, bytes, count)
    }

    private fun computeFolderBytes(dir: File): Pair<Long, Int> {
        if (!dir.exists()) return 0L to 0
        var total = 0L
        var count = 0
        dir.walkTopDown().forEach { f ->
            if (f.isFile) {
                total += f.length()
                count++
            }
        }
        return total to count
    }

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes < 1024) return "$bytes B"
            val kb = bytes / 1024.0
            if (kb < 1024) return "%.1f KB".format(kb)
            val mb = kb / 1024.0
            if (mb < 1024) return "%.1f MB".format(mb)
            val gb = mb / 1024.0
            return "%.2f GB".format(gb)
        }
    }
}
