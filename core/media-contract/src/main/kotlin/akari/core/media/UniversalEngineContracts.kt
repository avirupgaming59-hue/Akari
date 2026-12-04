package akari.core.media

import kotlinx.serialization.Serializable

@Serializable
enum class EInkVisualMode(val label: String) {
    STANDARD_OLED("Standard"),
    EINK_WHITE("E-Ink White"),
    GRAYSCALE("Grayscale"),
    HIGH_CONTRAST("High Contrast"),
    AMOLED_BLACK("AMOLED Black"),
}

@Serializable
enum class MangaPageFetchStatus {
    PENDING,
    DOWNLOADING,
    DECODED,
    FAILED,
    DUPLICATE_HASH_SKIPPED,
}

@Serializable
enum class MangaChapterCompletenessStatus(val label: String) {
    LOADING("Loading"),
    VERIFYING("Verifying"),
    COMPLETE("Complete"),
    PARTIALLY_AVAILABLE("Partial"),
    RETRY_REQUIRED("Retry Required"),
    FAILED("Failed"),
}

@Serializable
data class MangaChapterPageSpec(
    val id: String,
    val chapterId: String,
    val libraryEntryId: String,
    val pageIndex: Int,
    val imageUrl: String,
    val refererUrl: String? = null,
    val localCacheKey: String? = null,
    val sha256: String? = null,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val byteSize: Long = 0L,
    val status: MangaPageFetchStatus = MangaPageFetchStatus.PENDING,
    val retryCount: Int = 0,
    val errorMessage: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class MangaChapterCompletenessReport(
    val chapterId: String,
    val libraryEntryId: String,
    val sourceId: String,
    val status: MangaChapterCompletenessStatus,
    val expectedPageCount: Int,
    val extractedPageCount: Int,
    val decodedPageCount: Int,
    val failedPageCount: Int,
    val missingIndices: List<Int> = emptyList(),
    val duplicateUrlsRemoved: Int = 0,
    val duplicateSha256Detected: Int = 0,
    val usedWebViewFallback: Boolean = false,
    val statusMessage: String = "",
    val verifiedAt: Long = System.currentTimeMillis(),
    val pages: List<MangaChapterPageSpec> = emptyList(),
)

@Serializable
data class RemoteChapterPageResolution(
    val chapterId: String,
    val sourceId: String,
    val pages: List<MangaChapterPageSpec>,
    val usedWebViewFallback: Boolean = false,
    val diagnosticNote: String = "",
)

interface RemoteChapterPageResolver {
    suspend fun resolveChapterPages(
        libraryEntry: LibraryEntry,
        chapter: ChapterOrEpisode,
        forceWebViewFallback: Boolean = false,
    ): Result<RemoteChapterPageResolution>
}

@Serializable
data class MangaDiskCacheEntry(
    val cacheKey: String,
    val imageUrl: String,
    val chapterId: String,
    val libraryEntryId: String,
    val filePath: String,
    val sha256: String,
    val widthPx: Int,
    val heightPx: Int,
    val byteSize: Long,
    val lastAccessedAt: Long,
    val createdAt: Long,
)

@Serializable
data class SourceMangaLink(
    val id: String,
    val canonicalLibraryEntryId: String,
    val sourceId: String,
    val ecosystemId: String,
    val sourceTitle: String,
    val sourceUrl: String,
    val coverUrl: String? = null,
    val language: String = "en",
    val isPrimary: Boolean = false,
    val lastSyncedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class UniversalMangaSourceOccurrence(
    val sourceId: String,
    val sourceName: String,
    val ecosystemId: String,
    val detailUrl: String,
    val language: String = "en",
    val isPrimary: Boolean = false,
    val isCached: Boolean = false,
    val isInLibrary: Boolean = false,
)

@Serializable
data class UniversalMangaEntry(
    val canonicalId: String,
    val libraryEntryId: String? = null,
    val title: String,
    val normalizedTitleKey: String = "",
    val author: String = "",
    val description: String = "",
    val coverUrl: String? = null,
    val primarySourceId: String = "local",
    val primaryEcosystemId: String = "LOCAL",
    val language: String = "en",
    val popularityScore: Int = 0,
    val tags: List<String> = emptyList(),
    val inLibrary: Boolean = false,
    val isFavorite: Boolean = false,
    val isDownloadedOffline: Boolean = false,
    val hasBookmarks: Boolean = false,
    val chapterCount: Int = 0,
    val unreadCount: Int = 0,
    val latestChapterTitle: String? = null,
    val latestChapterNumber: Float? = null,
    val updatedAt: Long = 0L,
    val linkedSources: List<UniversalMangaSourceOccurrence> = emptyList(),
)

@Serializable
enum class UnifiedCatalogFilter(val label: String) {
    ALL("All"),
    DOWNLOADED("Downloaded"),
    IN_PROGRESS("In Progress"),
    UNREAD("Unread"),
    COMPLETED("Completed"),
    FAVORITES("Favorites"),
    RECENTLY_UPDATED("Recently Updated"),
    POPULAR("Popular"),
    HAS_BOOKMARKS("Bookmarked"),
    LOCAL_OFFLINE("Local / SAF"),
    MULTI_SOURCE("Multi-Source"),
}

@Serializable
enum class UniversalCatalogSort(val label: String) {
    RECENT("Recent"),
    TITLE("Title A-Z"),
    POPULARITY("Popular"),
    UNREAD("Most Unread"),
}

@Serializable
data class UniversalCatalogQuery(
    val searchQuery: String = "",
    val filter: UnifiedCatalogFilter = UnifiedCatalogFilter.ALL,
    val sourceIdFilter: String? = null,
    val languageFilter: String? = null,
    val tagFilter: String? = null,
    val sortBy: UniversalCatalogSort = UniversalCatalogSort.RECENT,
)

@Serializable
enum class W2EStageStatus {
    PENDING,
    RUNNING,
    PASSED,
    FALLBACK,
    SKIPPED,
    FAILED,
}

@Serializable
data class W2EStageResult(
    val stepNumber: Int,
    val name: String,
    val status: W2EStageStatus,
    val detail: String = "",
)

@Serializable
data class W2EAnalysisRecord(
    val id: String,
    val targetUrl: String,
    val domain: String,
    val mediaType: MediaType = MediaType.MANGA,
    val detectedLanguage: String = "en",
    val structureSummary: String = "",
    val requiresWebViewFallback: Boolean = false,
    val detectedApiEndpoints: List<String> = emptyList(),
    val recommendedSelectorsJson: String = "{}",
    val confidenceScore: Float = 0f,
    val stagesSummary: String = "",
    val generatedExtensionId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class ExtensionVersionRecord(
    val id: String,
    val extensionId: String,
    val version: String,
    val checksumSha256: String,
    val changelog: String = "",
    val manifestJson: String = "",
    val packageZipPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
