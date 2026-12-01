package com.akari.reader.data.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.StatFs
import androidx.documentfile.provider.DocumentFile
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.core.model.StorageBackend
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.StorageEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.UUID

data class FolderUsageStat(
    val folderName: String,
    val byteCount: Long,
    val fileCount: Int,
)

data class DuplicateFileGroup(
    val sha256: String,
    val displayName: String,
    val fileLocations: List<String>,
    val wastedBytes: Long,
)

data class StorageInspectionReport(
    val activeBackend: StorageBackend,
    val activeRootLabel: String,
    val safReachable: Boolean,
    val safMissingWarning: Boolean,
    val internalFreeBytes: Long,
    val internalTotalBytes: Long,
    val totalAkariBytes: Long,
    val imageCacheBytes: Long,
    val folderStats: List<FolderUsageStat>,
    val duplicates: List<DuplicateFileGroup>,
)

data class MigrationResult(
    val copiedFiles: Int,
    val copiedBytes: Long,
    val skippedExisting: Int,
    val failedCount: Int,
    val message: String,
)

class AkariStorageManager(
    private val context: Context,
    private val dao: AkariDao? = null,
) {
    companion object {
        const val ROOT_DIR_NAME = "AKARI"
        val MANAGED_SUBFOLDERS = listOf(
            "Manga",
            "Novels",
            "Anime",
            "Downloads",
            "Imports",
            "Backups",
            "Covers",
            "Metadata",
            "Cache",
        )
        private const val MAX_HASH_BYTES = 64L * 1024L * 1024L
    }

    fun internalRoot(): File = File(context.filesDir, ROOT_DIR_NAME)

    fun ensureInternalStructure(): File {
        val root = internalRoot().apply { mkdirs() }
        MANAGED_SUBFOLDERS.forEach { File(root, it).mkdirs() }
        return root
    }

    fun ensureSafStructure(treeUriString: String): DocumentFile? {
        if (treeUriString.isBlank()) return null
        val uri = runCatching { Uri.parse(treeUriString) }.getOrNull() ?: return null
        val tree = runCatching { DocumentFile.fromTreeUri(context, uri) }.getOrNull() ?: return null
        if (!tree.exists() || !tree.canRead() || !tree.canWrite()) return null
        val akariRoot = tree.findFile(ROOT_DIR_NAME) ?: tree.createDirectory(ROOT_DIR_NAME) ?: return null
        MANAGED_SUBFOLDERS.forEach { sub ->
            if (akariRoot.findFile(sub) == null) {
                akariRoot.createDirectory(sub)
            }
        }
        return akariRoot
    }

    fun takeSafTreePermission(treeUri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching {
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
        }
    }

    fun isSafReachable(treeUriString: String): Boolean {
        if (treeUriString.isBlank()) return false
        val uri = runCatching { Uri.parse(treeUriString) }.getOrNull() ?: return false
        val tree = runCatching { DocumentFile.fromTreeUri(context, uri) }.getOrNull() ?: return false
        return tree.exists() && tree.canRead() && tree.canWrite()
    }

    fun internalFreeBytes(): Long {
        val target = ensureInternalStructure()
        val stat = StatFs(target.absolutePath)
        return stat.availableBytes
    }

    fun internalTotalBytes(): Long {
        val target = ensureInternalStructure()
        val stat = StatFs(target.absolutePath)
        return stat.totalBytes
    }

    fun shouldWarnLowSpace(estimatedDownloadBytes: Long, lowSpaceThresholdMb: Int): Boolean {
        val thresholdBytes = lowSpaceThresholdMb.coerceAtLeast(100) * 1024L * 1024L
        return (internalFreeBytes() - estimatedDownloadBytes.coerceAtLeast(0L)) < thresholdBytes
    }

    suspend fun writeBytesToManagedFolder(
        prefs: StoragePreferences,
        subFolder: String,
        relativeSegments: List<String>,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ): String = withContext(Dispatchers.IO) {
        val safeName = sanitizeFileName(fileName)
        if (prefs.activeBackend == StorageBackend.EXTERNAL_SAF && prefs.safTreeUri.isNotBlank()) {
            val safRoot = ensureSafStructure(prefs.safTreeUri)
            if (safRoot != null) {
                var dir = safRoot.findFile(subFolder) ?: safRoot.createDirectory(subFolder)
                relativeSegments.forEach { seg ->
                    val cleanSeg = sanitizeFileName(seg)
                    dir = dir?.let { parent -> parent.findFile(cleanSeg) ?: parent.createDirectory(cleanSeg) }
                }
                if (dir != null) {
                    dir!!.findFile(safeName)?.delete()
                    val doc = dir!!.createFile(mimeType.ifBlank { "application/octet-stream" }, safeName)
                    if (doc != null) {
                        context.contentResolver.openOutputStream(doc.uri)?.use { out ->
                            out.write(bytes)
                        }
                        return@withContext doc.uri.toString()
                    }
                }
            }
        }
        val base = File(ensureInternalStructure(), subFolder)
        val targetDir = relativeSegments.fold(base) { acc, seg -> File(acc, sanitizeFileName(seg)) }.apply { mkdirs() }
        val file = File(targetDir, safeName)
        file.writeBytes(bytes)
        Uri.fromFile(file).toString()
    }

    suspend fun openOutputFileOrStreamTarget(
        prefs: StoragePreferences,
        subFolder: String,
        relativeSegments: List<String>,
        fileName: String,
        mimeType: String,
        streamWriter: (java.io.OutputStream) -> Unit,
    ): String = withContext(Dispatchers.IO) {
        val safeName = sanitizeFileName(fileName)
        if (prefs.activeBackend == StorageBackend.EXTERNAL_SAF && prefs.safTreeUri.isNotBlank()) {
            val safRoot = ensureSafStructure(prefs.safTreeUri)
            if (safRoot != null) {
                var dir = safRoot.findFile(subFolder) ?: safRoot.createDirectory(subFolder)
                relativeSegments.forEach { seg ->
                    val cleanSeg = sanitizeFileName(seg)
                    dir = dir?.let { parent -> parent.findFile(cleanSeg) ?: parent.createDirectory(cleanSeg) }
                }
                if (dir != null) {
                    dir!!.findFile(safeName)?.delete()
                    val doc = dir!!.createFile(mimeType.ifBlank { "application/octet-stream" }, safeName)
                    if (doc != null) {
                        context.contentResolver.openOutputStream(doc.uri)?.use(streamWriter)
                        return@withContext doc.uri.toString()
                    }
                }
            }
        }
        val base = File(ensureInternalStructure(), subFolder)
        val targetDir = relativeSegments.fold(base) { acc, seg -> File(acc, sanitizeFileName(seg)) }.apply { mkdirs() }
        val file = File(targetDir, safeName)
        file.outputStream().use(streamWriter)
        Uri.fromFile(file).toString()
    }

    suspend fun inspectStorage(prefs: StoragePreferences): StorageInspectionReport = withContext(Dispatchers.IO) {
        val internal = ensureInternalStructure()
        val safReachable = isSafReachable(prefs.safTreeUri)
        val safMissingWarning = prefs.activeBackend == StorageBackend.EXTERNAL_SAF && !safReachable
        val entriesForDb = mutableListOf<StorageEntryEntity>()
        val stats = mutableListOf<FolderUsageStat>()

        MANAGED_SUBFOLDERS.forEach { folder ->
            val dir = File(internal, folder)
            var bytes = 0L
            var count = 0
            dir.walkTopDown().filter { it.isFile }.forEach { file ->
                val size = file.length()
                bytes += size
                count++
                val sha = if (size in 1..MAX_HASH_BYTES && folder != "Cache") {
                    runCatching { file.inputStream().use(::sha256Hex) }.getOrDefault("")
                } else {
                    ""
                }
                entriesForDb += StorageEntryEntity(
                    id = "${folder}_${file.absolutePath.hashCode()}",
                    relativePath = file.relativeTo(internal).path,
                    displayName = file.name,
                    category = folder,
                    sizeBytes = size,
                    sha256 = sha,
                )
            }
            stats += FolderUsageStat(folder, bytes, count)
        }

        if (safReachable) {
            ensureSafStructure(prefs.safTreeUri)?.let { safRoot ->
                MANAGED_SUBFOLDERS.forEachIndexed { idx, folder ->
                    val safFolder = safRoot.findFile(folder)
                    if (safFolder != null) {
                        var extraBytes = 0L
                        var extraCount = 0
                        walkSafFiles(safFolder) { doc ->
                            val sz = doc.length()
                            extraBytes += sz
                            extraCount++
                            entriesForDb += StorageEntryEntity(
                                id = "saf_${folder}_${doc.uri.toString().hashCode()}",
                                relativePath = "SAF/$folder/${doc.name ?: "file"}",
                                displayName = doc.name ?: "file",
                                category = folder,
                                sizeBytes = sz,
                                sha256 = "",
                            )
                        }
                        val prev = stats[idx]
                        stats[idx] = prev.copy(
                            byteCount = prev.byteCount + extraBytes,
                            fileCount = prev.fileCount + extraCount,
                        )
                    }
                }
            }
        }

        val imgCacheBytes = ImageCacheManager.getImageCacheSizeBytes(context)
        val totalManaged = stats.sumOf { it.byteCount } + imgCacheBytes

        val duplicates = entriesForDb
            .filter { it.sha256.isNotBlank() }
            .groupBy { it.sha256 }
            .values
            .filter { it.size > 1 }
            .map { group ->
                DuplicateFileGroup(
                    sha256 = group.first().sha256,
                    displayName = group.first().displayName,
                    fileLocations = group.map { it.relativePath },
                    wastedBytes = group.drop(1).sumOf { it.sizeBytes },
                )
            }

        dao?.let {
            it.clearStorageEntries()
            if (entriesForDb.isNotEmpty()) {
                it.upsertStorageEntries(entriesForDb.take(400))
            }
        }

        StorageInspectionReport(
            activeBackend = if (prefs.activeBackend == StorageBackend.EXTERNAL_SAF && safReachable) {
                StorageBackend.EXTERNAL_SAF
            } else {
                StorageBackend.INTERNAL
            },
            activeRootLabel = if (prefs.activeBackend == StorageBackend.EXTERNAL_SAF && safReachable) {
                prefs.safDisplayName.ifBlank { "External SD / SAF (AKARI)" }
            } else {
                internal.absolutePath
            },
            safReachable = safReachable,
            safMissingWarning = safMissingWarning,
            internalFreeBytes = internalFreeBytes(),
            internalTotalBytes = internalTotalBytes(),
            totalAkariBytes = totalManaged,
            imageCacheBytes = imgCacheBytes,
            folderStats = stats,
            duplicates = duplicates,
        )
    }

    suspend fun clearCaches(prefs: StoragePreferences): Long = withContext(Dispatchers.IO) {
        val cacheDir = File(ensureInternalStructure(), "Cache")
        val cacheDirBytes = cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        cacheDir.deleteRecursively()
        cacheDir.mkdirs()
        val coilBytes = ImageCacheManager.clearCaches(context)
        cacheDirBytes + coilBytes
    }

    suspend fun migrateInternalToSaf(treeUriString: String): MigrationResult = withContext(Dispatchers.IO) {
        val safRoot = ensureSafStructure(treeUriString)
            ?: return@withContext MigrationResult(
                copiedFiles = 0,
                copiedBytes = 0L,
                skippedExisting = 0,
                failedCount = 1,
                message = "Target SAF folder is unreachable or not writable.",
            )
        val internal = ensureInternalStructure()
        var copied = 0
        var copiedBytes = 0L
        var skipped = 0
        var failed = 0

        for (folder in MANAGED_SUBFOLDERS) {
            if (folder == "Cache") continue
            val srcFolder = File(internal, folder)
            val dstFolder = safRoot.findFile(folder) ?: safRoot.createDirectory(folder)
            if (dstFolder == null) {
                failed++
                continue
            }
            srcFolder.walkTopDown().filter { it.isFile }.forEach { srcFile ->
                val rel = srcFile.relativeTo(srcFolder).path
                val parentSegs = rel.substringBeforeLast('/', "").split('/').filter { it.isNotBlank() }
                var targetDir: DocumentFile? = dstFolder
                for (seg in parentSegs) {
                    targetDir = targetDir?.let { it.findFile(seg) ?: it.createDirectory(seg) }
                }
                val existing = targetDir?.findFile(srcFile.name)
                if (existing != null && existing.length() == srcFile.length()) {
                    skipped++
                } else {
                    existing?.delete()
                    val created = targetDir?.createFile("application/octet-stream", srcFile.name)
                    if (created == null) {
                        failed++
                    } else {
                        runCatching {
                            srcFile.inputStream().use { input ->
                                context.contentResolver.openOutputStream(created.uri)?.use { out ->
                                    input.copyTo(out)
                                } ?: error("Cannot open destination output stream")
                            }
                            if (created.length() == srcFile.length()) {
                                copied++
                                copiedBytes += srcFile.length()
                            } else {
                                failed++
                            }
                        }.onFailure { failed++ }
                    }
                }
            }
        }

        // Source files are intentionally preserved until the user confirms cleanup.
        MigrationResult(
            copiedFiles = copied,
            copiedBytes = copiedBytes,
            skippedExisting = skipped,
            failedCount = failed,
            message = "Copied $copied file(s) ($skipped already synced, $failed failed). Original internal files were preserved safely.",
        )
    }

    private fun walkSafFiles(root: DocumentFile, onFile: (DocumentFile) -> Unit) {
        root.listFiles().forEach { child ->
            if (child.isDirectory) {
                walkSafFiles(child, onFile)
            } else if (child.isFile) {
                onFile(child)
            }
        }
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        return cleaned.ifBlank { "akari_${UUID.randomUUID().toString().take(8)}" }
    }

    private fun sha256Hex(stream: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        while (true) {
            val read = stream.read(buf)
            if (read <= 0) break
            digest.update(buf, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
