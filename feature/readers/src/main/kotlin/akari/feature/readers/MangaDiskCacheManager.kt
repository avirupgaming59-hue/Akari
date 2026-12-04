package akari.feature.readers

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.ImageDiskCacheIndexRepository
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MangaDiskCacheEntry
import android.content.Context
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Bounded on-disk manga image cache with SSRF-safe downloads, redirect/Referer sanitization,
 * image bounds decoding verification, SHA-256 verification, atomic writes, and Room-backed LRU eviction.
 */
class MangaDiskCacheManager(
    private val appContext: Context,
    private val indexRepository: ImageDiskCacheIndexRepository? = null,
    private val okHttpClient: OkHttpClient = NetworkSecurityUtils.createOkHttpClient(
        connectTimeoutSec = 15L,
        readTimeoutSec = 30L,
        writeTimeoutSec = 15L,
        allowPrivateLanForSelfHosted = false,
    ),
    private val lanOkHttpClient: OkHttpClient = NetworkSecurityUtils.createOkHttpClient(
        connectTimeoutSec = 15L,
        readTimeoutSec = 30L,
        writeTimeoutSec = 15L,
        allowPrivateLanForSelfHosted = true,
    ),
) {
    private val cacheRootDir: File by lazy {
        File(appContext.cacheDir, "akari_manga_disk_cache").apply { mkdirs() }
    }
    private val budgetMb = AtomicInteger(256)
    private val diskMutex = Mutex()
    private val memoryIndexFallback = ConcurrentHashMap<String, MangaDiskCacheEntry>()

    fun setMaxBudgetMb(mb: Int) {
        budgetMb.set(mb.coerceIn(64, 2048))
    }

    fun getMaxBudgetMb(): Int = budgetMb.get()

    fun currentBudgetBytes(): Long = budgetMb.get().toLong() * 1024L * 1024L

    fun observeUsageBytes(): Flow<Long> =
        indexRepository?.observeTotalBytes() ?: kotlinx.coroutines.flow.flowOf(0L)

    suspend fun currentUsageBytes(): Long =
        indexRepository?.getTotalBytes() ?: memoryIndexFallback.values.sumOf { it.byteSize }

    suspend fun getCachedFile(cacheKey: String): File? = withContext(Dispatchers.IO) {
        val entry = indexRepository?.getByKey(cacheKey) ?: memoryIndexFallback[cacheKey] ?: return@withContext null
        val file = File(entry.filePath)
        if (file.exists() && file.length() > 0L) file else null
    }

    suspend fun getOrFetchPage(
        page: MangaChapterPageSpec,
        allowPrivateLan: Boolean = false,
    ): Result<MangaDiskCacheEntry> = withContext(Dispatchers.IO) {
        val cacheKey = buildCacheKey(page.chapterId, page.imageUrl)
        val existing = indexRepository?.getByKey(cacheKey) ?: memoryIndexFallback[cacheKey]
        if (existing != null) {
            val file = File(existing.filePath)
            if (file.exists() && file.length() > 0L) {
                indexRepository?.touch(cacheKey) ?: run {
                    memoryIndexFallback[cacheKey] = existing.copy(lastAccessedAt = System.currentTimeMillis())
                }
                return@withContext Result.success(existing)
            } else {
                indexRepository?.deleteByKey(cacheKey)
                memoryIndexFallback.remove(cacheKey)
            }
        }

        val check = NetworkSecurityUtils.validatePublicHttpsUrl(
            rawUrl = page.imageUrl,
            allowPrivateLanForSelfHosted = allowPrivateLan,
        )
        val initialUrl = when (check) {
            is UrlValidationResult.Valid -> check.normalizedUrl
            is UrlValidationResult.Rejected -> return@withContext Result.failure(SecurityException(check.reason))
        }

        val downloaded = runCatching {
            downloadImageBytes(
                initialUrl = initialUrl,
                refererUrl = page.refererUrl,
                allowPrivateLan = allowPrivateLan,
            )
        }.getOrElse { err ->
            return@withContext Result.failure(err)
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(downloaded, 0, downloaded.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return@withContext Result.failure(IllegalArgumentException("Decoded image bounds invalid for ${page.imageUrl}."))
        }

        val sha256 = sha256Hex(downloaded)
        val now = System.currentTimeMillis()
        val entry = diskMutex.withLock {
            cacheRootDir.mkdirs()
            val targetFile = File(cacheRootDir, "$cacheKey.img")
            val tmpFile = File(cacheRootDir, "$cacheKey.tmp")
            tmpFile.writeBytes(downloaded)
            if (targetFile.exists()) targetFile.delete()
            if (!tmpFile.renameTo(targetFile)) {
                targetFile.writeBytes(downloaded)
                tmpFile.delete()
            }

            val created = MangaDiskCacheEntry(
                cacheKey = cacheKey,
                imageUrl = initialUrl,
                chapterId = page.chapterId,
                libraryEntryId = page.libraryEntryId,
                filePath = targetFile.absolutePath,
                sha256 = sha256,
                widthPx = bounds.outWidth,
                heightPx = bounds.outHeight,
                byteSize = downloaded.size.toLong(),
                lastAccessedAt = now,
                createdAt = now,
            )
            if (indexRepository != null) {
                indexRepository.upsert(created)
            } else {
                memoryIndexFallback[cacheKey] = created
            }
            evictToBudgetLocked()
            created
        }
        Result.success(entry)
    }

    suspend fun prefetchPages(
        pages: List<MangaChapterPageSpec>,
        allowPrivateLan: Boolean = false,
        maxPages: Int = pages.size,
    ) {
        pages.take(maxPages.coerceAtLeast(0)).forEach { page ->
            runCatching { getOrFetchPage(page, allowPrivateLan = allowPrivateLan) }
        }
    }

    suspend fun trimToBudget() = evictToBudget()

    suspend fun evictToBudget() = withContext(Dispatchers.IO) {
        diskMutex.withLock {
            evictToBudgetLocked()
        }
    }

    suspend fun clearChapter(chapterId: String) = withContext(Dispatchers.IO) {
        diskMutex.withLock {
            val entries = indexRepository?.getForChapter(chapterId)
                ?: memoryIndexFallback.values.filter { it.chapterId == chapterId }
            entries.forEach { entry ->
                runCatching { File(entry.filePath).delete() }
                memoryIndexFallback.remove(entry.cacheKey)
            }
            indexRepository?.deleteForChapter(chapterId)
        }
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        diskMutex.withLock {
            cacheRootDir.listFiles()?.forEach { runCatching { it.delete() } }
            memoryIndexFallback.clear()
            indexRepository?.clearAll()
        }
    }

    private suspend fun evictToBudgetLocked() {
        val budgetBytes = currentBudgetBytes()
        var total = indexRepository?.getTotalBytes() ?: memoryIndexFallback.values.sumOf { it.byteSize }
        if (total <= budgetBytes) return
        val oldest = indexRepository?.getOldestFirst()
            ?: memoryIndexFallback.values.sortedBy { it.lastAccessedAt }
        for (entry in oldest) {
            if (total <= budgetBytes) break
            runCatching { File(entry.filePath).delete() }
            indexRepository?.deleteByKey(entry.cacheKey)
            memoryIndexFallback.remove(entry.cacheKey)
            total = (total - entry.byteSize).coerceAtLeast(0L)
        }
    }

    private fun downloadImageBytes(
        initialUrl: String,
        refererUrl: String?,
        allowPrivateLan: Boolean,
    ): ByteArray {
        val client = if (allowPrivateLan) lanOkHttpClient else okHttpClient
        val initialHost = runCatching { URI(initialUrl).host?.lowercase().orEmpty() }.getOrDefault("")
        var currentUrl = initialUrl
        var includeReferer = refererUrl?.takeIf { ref ->
            val refHost = runCatching { URI(ref).host?.lowercase().orEmpty() }.getOrDefault("")
            refHost.isNotBlank() && refHost == initialHost
        }

        var redirects = 0
        while (true) {
            val currentHost = runCatching { URI(currentUrl).host?.lowercase().orEmpty() }.getOrDefault("")
            NetworkSecurityUtils.validateResolvedAddresses(
                host = currentHost,
                allowPrivateLanForSelfHosted = allowPrivateLan,
                dns = client.dns,
            )

            val reqBuilder = Request.Builder()
                .url(currentUrl)
                .header("User-Agent", "AKARI-Android/1.0")
                .header("Accept", "image/avif,image/webp,image/png,image/jpeg,*/*;q=0.8")
                .get()
            if (!includeReferer.isNullOrBlank()) {
                reqBuilder.header("Referer", includeReferer)
            }

            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.code in REDIRECT_CODES) {
                    if (redirects >= MAX_REDIRECTS) {
                        throw SecurityException("Too many redirects (>$MAX_REDIRECTS) blocked while fetching page.")
                    }
                    val location = resp.header("Location")?.trim()?.takeIf { it.isNotBlank() }
                        ?: throw SecurityException("Redirect missing Location header.")
                    val resolved = runCatching { resp.request.url.toUri().resolve(location).toString() }
                        .getOrNull() ?: throw SecurityException("Malformed redirect URI.")
                    val redirectCheck = NetworkSecurityUtils.validatePublicHttpsUrl(
                        rawUrl = resolved,
                        allowPrivateLanForSelfHosted = allowPrivateLan,
                    )
                    val nextUrl = when (redirectCheck) {
                        is UrlValidationResult.Valid -> redirectCheck.normalizedUrl
                        is UrlValidationResult.Rejected -> throw SecurityException(
                            "Blocked image redirect SSRF target: ${redirectCheck.reason}",
                        )
                    }
                    val nextHost = runCatching { URI(nextUrl).host?.lowercase().orEmpty() }.getOrDefault("")
                    if (nextHost != initialHost) {
                        includeReferer = null
                    }
                    currentUrl = nextUrl
                    redirects++
                    return@use
                }

                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code} downloading image from $currentHost")
                }

                val body = resp.body ?: throw IllegalStateException("Empty image body.")
                val stream = body.byteStream()
                val buf = ByteArray(8192)
                val out = ByteArrayOutputStream()
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_IMAGE_BYTES) {
                        throw SecurityException("Image exceeded ${MAX_IMAGE_BYTES / (1024 * 1024)} MB safety limit.")
                    }
                    out.write(buf, 0, read)
                }
                return out.toByteArray()
            }
        }
    }

    fun buildCacheKey(chapterId: String, imageUrl: String): String =
        sha256Hex("${chapterId.trim()}|${imageUrl.trim()}")

    private fun sha256Hex(input: String): String = sha256Hex(input.toByteArray(Charsets.UTF_8))

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    companion object {
        const val DEFAULT_MAX_BYTES = 256L * 1024L * 1024L
        private const val MAX_REDIRECTS = 3
        private const val MAX_IMAGE_BYTES = 20 * 1024 * 1024
        private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
    }
}
