package akari.core.database

import akari.core.media.ExtensionVersionRecord
import akari.core.media.MangaChapterCompletenessReport
import akari.core.media.MangaChapterCompletenessStatus
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MangaDiskCacheEntry
import akari.core.media.MangaPageFetchStatus
import akari.core.media.MediaType
import akari.core.media.SourceMangaLink
import akari.core.media.W2EAnalysisRecord
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val repoJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

private fun SourceMangaLinkEntity.toDomain() = SourceMangaLink(
    id = id,
    canonicalLibraryEntryId = canonicalLibraryEntryId,
    sourceId = sourceId,
    ecosystemId = ecosystemId,
    sourceTitle = sourceTitle,
    sourceUrl = sourceUrl,
    coverUrl = coverUrl,
    language = language,
    isPrimary = isPrimary,
    lastSyncedAt = lastSyncedAt,
)

private fun SourceMangaLink.toEntity() = SourceMangaLinkEntity(
    id = id,
    canonicalLibraryEntryId = canonicalLibraryEntryId,
    sourceId = sourceId,
    ecosystemId = ecosystemId,
    sourceTitle = sourceTitle,
    sourceUrl = sourceUrl,
    coverUrl = coverUrl,
    language = language,
    isPrimary = isPrimary,
    lastSyncedAt = lastSyncedAt,
)

private fun MangaPageSpecEntity.toDomain() = MangaChapterPageSpec(
    id = id,
    chapterId = chapterId,
    libraryEntryId = libraryEntryId,
    pageIndex = pageIndex,
    imageUrl = imageUrl,
    refererUrl = refererUrl,
    localCacheKey = localCacheKey,
    sha256 = sha256,
    widthPx = widthPx,
    heightPx = heightPx,
    byteSize = byteSize,
    status = runCatching { MangaPageFetchStatus.valueOf(status) }.getOrDefault(MangaPageFetchStatus.PENDING),
    retryCount = retryCount,
    errorMessage = errorMessage,
    updatedAt = updatedAt,
)

private fun MangaChapterPageSpec.toEntity() = MangaPageSpecEntity(
    id = id,
    chapterId = chapterId,
    libraryEntryId = libraryEntryId,
    pageIndex = pageIndex,
    imageUrl = imageUrl,
    refererUrl = refererUrl,
    localCacheKey = localCacheKey,
    sha256 = sha256,
    widthPx = widthPx,
    heightPx = heightPx,
    byteSize = byteSize,
    status = status.name,
    retryCount = retryCount,
    errorMessage = errorMessage,
    updatedAt = updatedAt,
)

private fun MangaChapterManifestEntity.toDomain(pages: List<MangaChapterPageSpec> = emptyList()) =
    MangaChapterCompletenessReport(
        chapterId = chapterId,
        libraryEntryId = libraryEntryId,
        sourceId = sourceId,
        status = runCatching { MangaChapterCompletenessStatus.valueOf(status) }
            .getOrDefault(MangaChapterCompletenessStatus.FAILED),
        expectedPageCount = expectedPageCount,
        extractedPageCount = extractedPageCount,
        decodedPageCount = decodedPageCount,
        failedPageCount = failedPageCount,
        missingIndices = missingIndicesCsv.split(",").mapNotNull { it.trim().toIntOrNull() },
        duplicateUrlsRemoved = duplicateUrlsRemoved,
        duplicateSha256Detected = duplicateSha256Detected,
        usedWebViewFallback = usedWebViewFallback,
        statusMessage = statusMessage,
        verifiedAt = verifiedAt,
        pages = pages,
    )

private fun MangaChapterCompletenessReport.toEntity() = MangaChapterManifestEntity(
    chapterId = chapterId,
    libraryEntryId = libraryEntryId,
    sourceId = sourceId,
    status = status.name,
    expectedPageCount = expectedPageCount,
    extractedPageCount = extractedPageCount,
    decodedPageCount = decodedPageCount,
    failedPageCount = failedPageCount,
    missingIndicesCsv = missingIndices.joinToString(","),
    duplicateUrlsRemoved = duplicateUrlsRemoved,
    duplicateSha256Detected = duplicateSha256Detected,
    usedWebViewFallback = usedWebViewFallback,
    statusMessage = statusMessage,
    verifiedAt = verifiedAt,
)

private fun ImageDiskCacheIndexEntity.toDomain() = MangaDiskCacheEntry(
    cacheKey = cacheKey,
    imageUrl = imageUrl,
    chapterId = chapterId,
    libraryEntryId = libraryEntryId,
    filePath = filePath,
    sha256 = sha256,
    widthPx = widthPx,
    heightPx = heightPx,
    byteSize = byteSize,
    lastAccessedAt = lastAccessedAt,
    createdAt = createdAt,
)

private fun MangaDiskCacheEntry.toEntity() = ImageDiskCacheIndexEntity(
    cacheKey = cacheKey,
    imageUrl = imageUrl,
    chapterId = chapterId,
    libraryEntryId = libraryEntryId,
    filePath = filePath,
    sha256 = sha256,
    widthPx = widthPx,
    heightPx = heightPx,
    byteSize = byteSize,
    lastAccessedAt = lastAccessedAt,
    createdAt = createdAt,
)

private fun W2EAnalysisHistoryEntity.toDomain() = W2EAnalysisRecord(
    id = id,
    targetUrl = targetUrl,
    domain = domain,
    mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.MANGA),
    detectedLanguage = detectedLanguage,
    structureSummary = structureSummary,
    requiresWebViewFallback = requiresWebViewFallback,
    detectedApiEndpoints = runCatching { repoJson.decodeFromString<List<String>>(detectedApiEndpointsJson) }
        .getOrDefault(emptyList()),
    recommendedSelectorsJson = recommendedSelectorsJson,
    confidenceScore = confidenceScore,
    stagesSummary = stagesSummary,
    generatedExtensionId = generatedExtensionId,
    createdAt = createdAt,
)

private fun W2EAnalysisRecord.toEntity() = W2EAnalysisHistoryEntity(
    id = id,
    targetUrl = targetUrl,
    domain = domain,
    mediaType = mediaType.name,
    detectedLanguage = detectedLanguage,
    structureSummary = structureSummary,
    requiresWebViewFallback = requiresWebViewFallback,
    detectedApiEndpointsJson = repoJson.encodeToString(detectedApiEndpoints),
    recommendedSelectorsJson = recommendedSelectorsJson,
    confidenceScore = confidenceScore,
    stagesSummary = stagesSummary,
    generatedExtensionId = generatedExtensionId,
    createdAt = createdAt,
)

private fun ExtensionVersionEntity.toDomain() = ExtensionVersionRecord(
    id = id,
    extensionId = extensionId,
    version = version,
    checksumSha256 = checksumSha256,
    changelog = changelog,
    manifestJson = manifestJson,
    packageZipPath = packageZipPath,
    createdAt = createdAt,
)

private fun ExtensionVersionRecord.toEntity() = ExtensionVersionEntity(
    id = id,
    extensionId = extensionId,
    version = version,
    checksumSha256 = checksumSha256,
    changelog = changelog,
    manifestJson = manifestJson,
    packageZipPath = packageZipPath,
    createdAt = createdAt,
)

class SourceMangaLinkRepository(private val db: AkariDatabase) {
    private val dao = db.sourceMangaLinkDao()

    fun observeAll(): Flow<List<SourceMangaLink>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeForEntry(entryId: String): Flow<List<SourceMangaLink>> =
        dao.observeForEntry(entryId).map { list -> list.map { it.toDomain() } }

    suspend fun getForEntry(entryId: String): List<SourceMangaLink> = dao.getForEntry(entryId).map { it.toDomain() }

    suspend fun linkSource(link: SourceMangaLink) {
        db.withTransaction {
            val existing = dao.getForEntry(link.canonicalLibraryEntryId)
            val resolved = if (existing.isEmpty() || link.isPrimary) link.copy(isPrimary = true) else link
            dao.upsert(resolved.toEntity())
            if (resolved.isPrimary) {
                dao.setPrimary(resolved.canonicalLibraryEntryId, resolved.id)
            }
        }
    }

    suspend fun setPrimary(entryId: String, linkId: String) = dao.setPrimary(entryId, linkId)

    suspend fun remove(id: String) = dao.deleteById(id)
}

class MangaPageManifestRepository(private val db: AkariDatabase) {
    private val dao = db.mangaPageManifestDao()

    fun observeAllManifests(): Flow<List<MangaChapterCompletenessReport>> =
        dao.observeAllManifests().map { list -> list.map { it.toDomain() } }

    fun observeReport(chapterId: String): Flow<MangaChapterCompletenessReport?> =
        combine(dao.observeManifest(chapterId), dao.observePages(chapterId)) { manifest, pages ->
            manifest?.toDomain(pages.map { it.toDomain() })
        }

    suspend fun getReport(chapterId: String): MangaChapterCompletenessReport? {
        val manifest = dao.getManifest(chapterId) ?: return null
        val pages = dao.getPages(chapterId).map { it.toDomain() }
        return manifest.toDomain(pages)
    }

    suspend fun saveVerification(report: MangaChapterCompletenessReport) {
        db.withTransaction {
            dao.upsertManifest(report.toEntity())
            dao.deletePagesForChapter(report.chapterId)
            if (report.pages.isNotEmpty()) {
                dao.upsertPages(report.pages.map { it.toEntity() })
            }
        }
    }

    suspend fun deleteForChapter(chapterId: String) {
        db.withTransaction {
            dao.deletePagesForChapter(chapterId)
            dao.deleteManifest(chapterId)
        }
    }
}

class ImageDiskCacheIndexRepository(private val db: AkariDatabase) {
    private val dao = db.imageDiskCacheIndexDao()

    fun observeTotalBytes(): Flow<Long> = dao.observeTotalBytes()
    fun observeCount(): Flow<Int> = dao.observeCount()
    suspend fun getTotalBytes(): Long = dao.getTotalBytes()
    suspend fun getByKey(cacheKey: String): MangaDiskCacheEntry? = dao.getByKey(cacheKey)?.toDomain()
    suspend fun getOldestFirst(): List<MangaDiskCacheEntry> = dao.getOldestFirst().map { it.toDomain() }
    suspend fun getForChapter(chapterId: String): List<MangaDiskCacheEntry> = dao.getForChapter(chapterId).map { it.toDomain() }
    suspend fun upsert(entry: MangaDiskCacheEntry) = dao.upsert(entry.toEntity())
    suspend fun touch(cacheKey: String, now: Long = System.currentTimeMillis()) = dao.touch(cacheKey, now)
    suspend fun deleteByKey(cacheKey: String) = dao.deleteByKey(cacheKey)
    suspend fun deleteForChapter(chapterId: String) = dao.deleteForChapter(chapterId)
    suspend fun clearAll() = dao.clearAll()
}

class WebsiteAnalysisRepository(private val db: AkariDatabase) {
    private val dao = db.w2eAnalysisHistoryDao()

    fun observeRecent(): Flow<List<W2EAnalysisRecord>> = dao.observeRecent().map { list -> list.map { it.toDomain() } }
    suspend fun getLatestForDomain(domain: String): W2EAnalysisRecord? = dao.getLatestForDomain(domain)?.toDomain()
    suspend fun save(record: W2EAnalysisRecord) = dao.upsert(record.toEntity())
    suspend fun deleteById(id: String) = dao.deleteById(id)
}

class ExtensionVersionRepository(private val db: AkariDatabase) {
    private val dao = db.extensionVersionDao()

    fun observeForExtension(extensionId: String): Flow<List<ExtensionVersionRecord>> =
        dao.observeForExtension(extensionId).map { list -> list.map { it.toDomain() } }

    suspend fun recordVersion(record: ExtensionVersionRecord) = dao.upsert(record.toEntity())
    suspend fun deleteForExtension(extensionId: String) = dao.deleteForExtension(extensionId)
}
