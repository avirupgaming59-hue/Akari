package com.akari.reader.data.download

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.akari.reader.core.model.DownloadPreferences
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.DownloadTaskEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.network.MediaDiscoveryClient
import com.akari.reader.data.storage.AkariStorageManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class AkariDownloadManager(
    private val context: Context,
    private val dao: AkariDao,
    private val storageManager: AkariStorageManager,
    private val discoveryClient: MediaDiscoveryClient,
    private val chapterPagesFetcher: suspend (ChapterEntity) -> Result<List<String>>,
    private val downloadPrefsProvider: suspend () -> DownloadPreferences,
    private val storagePrefsProvider: suspend () -> StoragePreferences,
    injectedHttpClient: OkHttpClient? = null,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val queueMutex = Mutex()
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private var activeMaxConcurrent = 2
    private var concurrencySemaphore = Semaphore(activeMaxConcurrent)

    private val httpClient = injectedHttpClient ?: OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun enqueue(
        media: MediaItemEntity,
        chapter: ChapterEntity,
        priority: Int = 0,
    ): Result<DownloadTaskEntity> {
        val dlPrefs = downloadPrefsProvider()
        if (dlPrefs.skipDuplicates) {
            val existing = dao.findActiveOrCompletedDownloadForChapter(chapter.id)
            if (existing != null) {
                if (existing.status == DownloadStatus.COMPLETED && !chapter.isDownloaded) {
                    dao.setChapterDownloaded(chapter.id, true, existing.localDirUri)
                }
                return Result.success(existing)
            }
        }

        val storagePrefs = storagePrefsProvider()
        if (storageManager.shouldWarnLowSpace(estimatedDownloadBytes = 25L * 1024L * 1024L, lowSpaceThresholdMb = storagePrefs.largeDownloadWarningMb)) {
            val task = DownloadTaskEntity(
                id = "dl_${chapter.id}_${UUID.randomUUID().toString().take(6)}",
                mediaId = media.id,
                mediaTitle = media.title,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                mediaType = media.mediaType,
                status = DownloadStatus.FAILED,
                progressPercent = 0,
                priority = priority,
                errorMessage = "Insufficient free space (< ${storagePrefs.largeDownloadWarningMb} MB threshold). Free space in Storage Manager and retry.",
            )
            dao.upsertDownload(task)
            return Result.failure(IllegalStateException(task.errorMessage))
        }

        val task = DownloadTaskEntity(
            id = "dl_${chapter.id}_${UUID.randomUUID().toString().take(6)}",
            mediaId = media.id,
            mediaTitle = media.title,
            chapterId = chapter.id,
            chapterTitle = chapter.title,
            mediaType = media.mediaType,
            status = DownloadStatus.QUEUED,
            progressPercent = 0,
            priority = priority,
        )
        dao.upsertDownload(task)
        scheduleNext()
        return Result.success(task)
    }

    suspend fun pause(taskId: String) {
        activeJobs.remove(taskId)?.cancel()
        val task = dao.getDownloadById(taskId) ?: return
        if (task.status == DownloadStatus.QUEUED || task.status == DownloadStatus.DOWNLOADING) {
            dao.upsertDownload(task.copy(status = DownloadStatus.PAUSED, isPaused = true))
        }
    }

    suspend fun resume(taskId: String) {
        val task = dao.getDownloadById(taskId) ?: return
        if (task.status == DownloadStatus.PAUSED || task.status == DownloadStatus.FAILED || task.status == DownloadStatus.CANCELLED) {
            dao.upsertDownload(
                task.copy(
                    status = DownloadStatus.QUEUED,
                    isPaused = false,
                    errorMessage = null,
                ),
            )
            scheduleNext()
        }
    }

    suspend fun cancel(taskId: String) {
        activeJobs.remove(taskId)?.cancel()
        val task = dao.getDownloadById(taskId) ?: return
        dao.upsertDownload(task.copy(status = DownloadStatus.CANCELLED, isPaused = false, errorMessage = "Cancelled by user"))
    }

    suspend fun retry(taskId: String) {
        val task = dao.getDownloadById(taskId) ?: return
        dao.upsertDownload(
            task.copy(
                status = DownloadStatus.QUEUED,
                progressPercent = 0,
                bytesDownloaded = 0L,
                isPaused = false,
                errorMessage = null,
            ),
        )
        scheduleNext()
    }

    suspend fun setPriority(taskId: String, priority: Int) {
        val task = dao.getDownloadById(taskId) ?: return
        dao.upsertDownload(task.copy(priority = priority))
        scheduleNext()
    }

    suspend fun scheduleNext() {
        val dlPrefs = downloadPrefsProvider()
        val desiredMax = dlPrefs.maxConcurrentDownloads.coerceIn(1, 4)
        queueMutex.withLock {
            if (desiredMax != activeMaxConcurrent) {
                activeMaxConcurrent = desiredMax
                concurrencySemaphore = Semaphore(desiredMax)
            }
            val queued = dao.observeDownloads().first()
                .filter { it.status == DownloadStatus.QUEUED && !it.isPaused }
                .sortedWith(compareByDescending<DownloadTaskEntity> { it.priority }.thenBy { it.createdAt })

            for (task in queued) {
                if (activeJobs.containsKey(task.id)) continue
                val job = scope.launch {
                    concurrencySemaphore.withPermit {
                        executeTask(task.id)
                    }
                    activeJobs.remove(task.id)
                    scheduleNext()
                }
                activeJobs[task.id] = job
            }
        }
    }

    private suspend fun executeTask(taskId: String) = withContext(Dispatchers.IO) {
        val task = dao.getDownloadById(taskId) ?: return@withContext
        if (task.status == DownloadStatus.CANCELLED || task.isPaused) return@withContext

        val dlPrefs = downloadPrefsProvider()
        if (dlPrefs.wifiOnly && !isUnmeteredNetwork()) {
            dao.upsertDownload(
                task.copy(
                    status = DownloadStatus.PAUSED,
                    isPaused = true,
                    errorMessage = "Paused: waiting for Wi-Fi (Wi-Fi only enabled)",
                ),
            )
            return@withContext
        }

        val media = dao.getMediaById(task.mediaId) ?: return@withContext
        val chapter = dao.getChapterById(task.chapterId) ?: return@withContext
        val storagePrefs = storagePrefsProvider()

        dao.upsertDownload(task.copy(status = DownloadStatus.DOWNLOADING, errorMessage = null))

        try {
            when (task.mediaType) {
                MediaType.MANGA -> downloadMangaChapter(task, media, chapter, storagePrefs)
                MediaType.NOVEL -> downloadNovelChapter(task, media, chapter, storagePrefs)
                MediaType.ANIME -> downloadAnimeEpisode(task, media, chapter, storagePrefs)
            }
        } catch (e: CancellationException) {
            val latest = dao.getDownloadById(taskId)
            if (latest != null && latest.status == DownloadStatus.DOWNLOADING) {
                dao.upsertDownload(latest.copy(status = DownloadStatus.PAUSED, isPaused = true))
            }
            throw e
        } catch (e: Exception) {
            dao.upsertDownload(
                task.copy(
                    status = DownloadStatus.FAILED,
                    errorMessage = e.localizedMessage ?: "Download failed.",
                ),
            )
        }
    }

    private suspend fun downloadMangaChapter(
        task: DownloadTaskEntity,
        media: MediaItemEntity,
        chapter: ChapterEntity,
        storagePrefs: StoragePreferences,
    ) {
        val pages = chapterPagesFetcher(chapter).getOrThrow()
        if (pages.isEmpty()) error("Chapter reported zero downloadable pages.")
        val savedUris = mutableListOf<String>()
        var totalBytes = 0L

        pages.forEachIndexed { idx, url ->
            currentCoroutineContext().ensureActive()
            val latest = dao.getDownloadById(task.id)
            if (latest == null || latest.status == DownloadStatus.CANCELLED || latest.isPaused) {
                return
            }

            val bytes = if (url.startsWith("http://") || url.startsWith("https://")) {
                downloadUrlBytes(url)
            } else {
                null
            }
            if (bytes != null) {
                val ext = url.substringAfterLast('.', "jpg").substringBefore('?').take(5).ifBlank { "jpg" }
                val savedUri = storageManager.writeBytesToManagedFolder(
                    prefs = storagePrefs,
                    subFolder = "Downloads",
                    relativeSegments = listOf(media.id, chapter.id),
                    fileName = "page_${idx.toString().padStart(4, '0')}.$ext",
                    mimeType = "image/$ext",
                    bytes = bytes,
                )
                savedUris += savedUri
                totalBytes += bytes.size
            } else {
                savedUris += url
            }

            val pct = (((idx + 1) * 100) / pages.size).coerceIn(1, 99)
            dao.upsertDownload(
                task.copy(
                    status = DownloadStatus.DOWNLOADING,
                    progressPercent = pct,
                    bytesDownloaded = totalBytes,
                    totalBytes = totalBytes,
                ),
            )
        }

        val dirHint = savedUris.firstOrNull()?.substringBeforeLast('/').orEmpty()
        dao.upsertChapter(
            chapter.copy(
                pageUrlsJson = discoveryClient.encodePageUrls(savedUris),
                isDownloaded = true,
                localFilePath = dirHint,
            ),
        )
        dao.upsertDownload(
            task.copy(
                status = DownloadStatus.COMPLETED,
                progressPercent = 100,
                bytesDownloaded = totalBytes,
                totalBytes = totalBytes,
                localDirUri = dirHint,
            ),
        )
    }

    private suspend fun downloadNovelChapter(
        task: DownloadTaskEntity,
        media: MediaItemEntity,
        chapter: ChapterEntity,
        storagePrefs: StoragePreferences,
    ) {
        var resolvedChapter = chapter
        if (resolvedChapter.textContent.isBlank() && media.sourceId == "source_gutendex") {
            val fetched = discoveryClient.fetchGutendexNovelChapters(media).getOrThrow()
            dao.upsertChapters(fetched)
            resolvedChapter = dao.getChapterById(chapter.id) ?: fetched.firstOrNull() ?: chapter
        }
        val text = resolvedChapter.textContent
        if (text.isBlank()) error("No novel chapter text available to save offline.")
        val bytes = text.toByteArray(Charsets.UTF_8)
        val savedUri = storageManager.writeBytesToManagedFolder(
            prefs = storagePrefs,
            subFolder = "Downloads",
            relativeSegments = listOf(media.id),
            fileName = "${chapter.id}.txt",
            mimeType = "text/plain",
            bytes = bytes,
        )
        dao.setChapterDownloaded(chapter.id, true, savedUri)
        dao.upsertDownload(
            task.copy(
                status = DownloadStatus.COMPLETED,
                progressPercent = 100,
                bytesDownloaded = bytes.size.toLong(),
                totalBytes = bytes.size.toLong(),
                localDirUri = savedUri,
            ),
        )
    }

    private suspend fun downloadAnimeEpisode(
        task: DownloadTaskEntity,
        media: MediaItemEntity,
        chapter: ChapterEntity,
        storagePrefs: StoragePreferences,
    ) {
        val streamUrl = chapter.videoStreamUrl.trim()
        if (streamUrl.isBlank()) {
            error("No video stream URL attached to this episode yet.")
        }
        if (streamUrl.contains(".m3u8", ignoreCase = true) || streamUrl.contains(".mpd", ignoreCase = true)) {
            error("Adaptive HLS/DASH manifests (.m3u8/.mpd) support online streaming only; attach a direct MP4/MKV or local file for offline download.")
        }
        if (!streamUrl.startsWith("https://") && !streamUrl.startsWith("http://")) {
            dao.setChapterDownloaded(chapter.id, true, streamUrl)
            dao.upsertDownload(task.copy(status = DownloadStatus.COMPLETED, progressPercent = 100, localDirUri = streamUrl))
            return
        }

        val req = Request.Builder().url(streamUrl).header("User-Agent", "AKARI-Android/1.0").build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Video download HTTP ${resp.code}")
            val body = resp.body ?: error("Empty video response body.")
            val total = body.contentLength()
            var copied = 0L
            var lastReportedPct = 0
            val ext = streamUrl.substringAfterLast('.', "mp4").substringBefore('?').take(5).ifBlank { "mp4" }
            val savedUri = storageManager.openOutputFileOrStreamTarget(
                prefs = storagePrefs,
                subFolder = "Downloads",
                relativeSegments = listOf(media.id),
                fileName = "${chapter.id}.$ext",
                mimeType = "video/$ext",
            ) { out ->
                val buffer = ByteArray(16 * 1024)
                val input = body.byteStream()
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    out.write(buffer, 0, read)
                    copied += read
                    val pct = if (total > 0) ((copied * 100L) / total).toInt().coerceIn(1, 99) else 50
                    if (pct - lastReportedPct >= 5) {
                        lastReportedPct = pct
                        scope.launch {
                            dao.upsertDownload(
                                task.copy(
                                    status = DownloadStatus.DOWNLOADING,
                                    progressPercent = pct,
                                    bytesDownloaded = copied,
                                    totalBytes = total.coerceAtLeast(copied),
                                ),
                            )
                        }
                    }
                }
            }
            dao.upsertChapter(
                chapter.copy(
                    isDownloaded = true,
                    localFilePath = savedUri,
                    videoStreamUrl = savedUri,
                ),
            )
            dao.upsertDownload(
                task.copy(
                    status = DownloadStatus.COMPLETED,
                    progressPercent = 100,
                    bytesDownloaded = copied,
                    totalBytes = total.coerceAtLeast(copied),
                    localDirUri = savedUri,
                ),
            )
        }
    }

    private fun downloadUrlBytes(url: String): ByteArray {
        val req = Request.Builder().url(url).header("User-Agent", "AKARI-Android/1.0").build()
        return httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code} downloading $url")
            resp.body?.bytes() ?: error("Empty response downloading $url")
        }
    }

    fun isUnmeteredNetwork(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
