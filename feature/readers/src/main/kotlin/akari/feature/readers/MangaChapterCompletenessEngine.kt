package akari.feature.readers

import akari.core.database.MangaPageManifestRepository
import akari.core.media.MangaChapterCompletenessReport
import akari.core.media.MangaChapterCompletenessStatus
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MangaPageFetchStatus
import akari.core.media.RemoteChapterPageResolution

/**
 * Verifies chapter completeness by downloading/decoding pages into [MangaDiskCacheManager],
 * deduplicating duplicate URLs and SHA-256 hashes, computing missing indices, and supporting
 * targeted retries that preserve already-decoded valid pages.
 */
class MangaChapterCompletenessEngine(
    private val diskCacheManager: MangaDiskCacheManager,
    private val manifestRepository: MangaPageManifestRepository,
) {

    suspend fun verifyAndPrepareChapter(
        resolution: RemoteChapterPageResolution,
        libraryEntryId: String,
        allowPrivateLan: Boolean = false,
        onProgress: ((MangaChapterCompletenessReport) -> Unit)? = null,
    ): MangaChapterCompletenessReport {
        val rawPages = resolution.pages
        val initialLoading = MangaChapterCompletenessReport(
            chapterId = resolution.chapterId,
            libraryEntryId = libraryEntryId,
            sourceId = resolution.sourceId,
            status = MangaChapterCompletenessStatus.LOADING,
            expectedPageCount = rawPages.size,
            extractedPageCount = rawPages.size,
            decodedPageCount = 0,
            failedPageCount = 0,
            usedWebViewFallback = resolution.usedWebViewFallback,
            statusMessage = "Preparing ${rawPages.size} page(s)…",
        )
        manifestRepository.saveVerification(initialLoading)
        onProgress?.invoke(initialLoading)

        val uniqueByUrl = LinkedHashMap<String, MangaChapterPageSpec>()
        var duplicateUrlsRemoved = 0
        rawPages.forEach { spec ->
            val key = spec.imageUrl.trim()
            if (uniqueByUrl.containsKey(key)) {
                duplicateUrlsRemoved++
            } else {
                uniqueByUrl[key] = spec.copy(libraryEntryId = libraryEntryId)
            }
        }
        val normalizedPages = uniqueByUrl.values.mapIndexed { idx, spec ->
            spec.copy(
                id = "${resolution.chapterId}_p_$idx",
                pageIndex = idx,
                status = MangaPageFetchStatus.PENDING,
            )
        }

        val verifying = initialLoading.copy(
            status = MangaChapterCompletenessStatus.VERIFYING,
            expectedPageCount = normalizedPages.size,
            extractedPageCount = normalizedPages.size,
            duplicateUrlsRemoved = duplicateUrlsRemoved,
            statusMessage = "Downloading & verifying ${normalizedPages.size} unique page(s)…",
            pages = normalizedPages,
        )
        manifestRepository.saveVerification(verifying)
        onProgress?.invoke(verifying)

        val seenHashes = hashSetOf<String>()
        var duplicateShaDetected = 0
        val verifiedSpecs = normalizedPages.map { spec ->
            fetchAndVerifySingleSpec(
                spec = spec,
                seenHashes = seenHashes,
                allowPrivateLan = allowPrivateLan,
            ) { duplicateShaDetected++ }
        }

        return finalizeAndPersist(
            chapterId = resolution.chapterId,
            libraryEntryId = libraryEntryId,
            sourceId = resolution.sourceId,
            usedWebViewFallback = resolution.usedWebViewFallback,
            duplicateUrlsRemoved = duplicateUrlsRemoved,
            duplicateSha256Detected = duplicateShaDetected,
            pages = verifiedSpecs,
            onProgress = onProgress,
        )
    }

    suspend fun retryFailedOrMissingPages(
        chapterId: String,
        allowPrivateLan: Boolean = false,
        onProgress: ((MangaChapterCompletenessReport) -> Unit)? = null,
    ): MangaChapterCompletenessReport? {
        val current = manifestRepository.getReport(chapterId) ?: return null
        val seenHashes = hashSetOf<String>()
        val validatedExisting = current.pages.map { spec ->
            if (spec.status == MangaPageFetchStatus.DECODED && !spec.localCacheKey.isNullOrBlank()) {
                val cachedFile = diskCacheManager.getCachedFile(spec.localCacheKey!!)
                if (cachedFile != null) {
                    spec.sha256?.let { seenHashes.add(it) }
                    spec
                } else {
                    spec.copy(status = MangaPageFetchStatus.PENDING, localCacheKey = null)
                }
            } else {
                spec
            }
        }

        var duplicateShaDetected = current.duplicateSha256Detected
        val updatedSpecs = validatedExisting.map { spec ->
            if (spec.status == MangaPageFetchStatus.DECODED ||
                spec.status == MangaPageFetchStatus.DUPLICATE_HASH_SKIPPED
            ) {
                spec
            } else {
                fetchAndVerifySingleSpec(
                    spec = spec,
                    seenHashes = seenHashes,
                    allowPrivateLan = allowPrivateLan,
                ) { duplicateShaDetected++ }
            }
        }

        return finalizeAndPersist(
            chapterId = current.chapterId,
            libraryEntryId = current.libraryEntryId,
            sourceId = current.sourceId,
            usedWebViewFallback = current.usedWebViewFallback,
            duplicateUrlsRemoved = current.duplicateUrlsRemoved,
            duplicateSha256Detected = duplicateShaDetected,
            pages = updatedSpecs,
            onProgress = onProgress,
        )
    }

    private suspend fun fetchAndVerifySingleSpec(
        spec: MangaChapterPageSpec,
        seenHashes: MutableSet<String>,
        allowPrivateLan: Boolean,
        onDuplicateHash: () -> Unit,
    ): MangaChapterPageSpec {
        val fetchRes = diskCacheManager.getOrFetchPage(spec, allowPrivateLan = allowPrivateLan)
        return fetchRes.fold(
            onSuccess = { entry ->
                if (!seenHashes.add(entry.sha256)) {
                    onDuplicateHash()
                    spec.copy(
                        localCacheKey = entry.cacheKey,
                        sha256 = entry.sha256,
                        widthPx = entry.widthPx,
                        heightPx = entry.heightPx,
                        byteSize = entry.byteSize,
                        status = MangaPageFetchStatus.DUPLICATE_HASH_SKIPPED,
                        errorMessage = "Duplicate image SHA-256 detected",
                        updatedAt = System.currentTimeMillis(),
                    )
                } else {
                    spec.copy(
                        localCacheKey = entry.cacheKey,
                        sha256 = entry.sha256,
                        widthPx = entry.widthPx,
                        heightPx = entry.heightPx,
                        byteSize = entry.byteSize,
                        status = MangaPageFetchStatus.DECODED,
                        errorMessage = null,
                        updatedAt = System.currentTimeMillis(),
                    )
                }
            },
            onFailure = { err ->
                spec.copy(
                    status = MangaPageFetchStatus.FAILED,
                    retryCount = spec.retryCount + 1,
                    errorMessage = err.localizedMessage ?: "Download or decode failed",
                    updatedAt = System.currentTimeMillis(),
                )
            },
        )
    }

    private suspend fun finalizeAndPersist(
        chapterId: String,
        libraryEntryId: String,
        sourceId: String,
        usedWebViewFallback: Boolean,
        duplicateUrlsRemoved: Int,
        duplicateSha256Detected: Int,
        pages: List<MangaChapterPageSpec>,
        onProgress: ((MangaChapterCompletenessReport) -> Unit)?,
    ): MangaChapterCompletenessReport {
        val decodedCount = pages.count { it.status == MangaPageFetchStatus.DECODED }
        val failedOrMissing = pages.filter {
            it.status == MangaPageFetchStatus.FAILED || it.status == MangaPageFetchStatus.PENDING
        }
        val missingIndices = failedOrMissing.map { it.pageIndex }
        val status = when {
            pages.isEmpty() -> MangaChapterCompletenessStatus.FAILED
            missingIndices.isEmpty() && decodedCount > 0 -> MangaChapterCompletenessStatus.COMPLETE
            decodedCount > 0 && missingIndices.isNotEmpty() -> MangaChapterCompletenessStatus.PARTIALLY_AVAILABLE
            decodedCount == 0 && missingIndices.isNotEmpty() -> MangaChapterCompletenessStatus.RETRY_REQUIRED
            else -> MangaChapterCompletenessStatus.FAILED
        }
        val msg = when (status) {
            MangaChapterCompletenessStatus.COMPLETE ->
                "Verified $decodedCount/${pages.size} page(s)" + if (usedWebViewFallback) " (WebView DOM)" else ""
            MangaChapterCompletenessStatus.PARTIALLY_AVAILABLE ->
                "$decodedCount/${pages.size} pages decoded; ${missingIndices.size} missing"
            MangaChapterCompletenessStatus.RETRY_REQUIRED ->
                "0/${pages.size} pages decoded; retry required"
            else -> "No valid chapter pages available"
        }

        val report = MangaChapterCompletenessReport(
            chapterId = chapterId,
            libraryEntryId = libraryEntryId,
            sourceId = sourceId,
            status = status,
            expectedPageCount = pages.size,
            extractedPageCount = pages.size,
            decodedPageCount = decodedCount,
            failedPageCount = failedOrMissing.size,
            missingIndices = missingIndices,
            duplicateUrlsRemoved = duplicateUrlsRemoved,
            duplicateSha256Detected = duplicateSha256Detected,
            usedWebViewFallback = usedWebViewFallback,
            statusMessage = msg,
            verifiedAt = System.currentTimeMillis(),
            pages = pages,
        )
        manifestRepository.saveVerification(report)
        onProgress?.invoke(report)
        return report
    }
}
