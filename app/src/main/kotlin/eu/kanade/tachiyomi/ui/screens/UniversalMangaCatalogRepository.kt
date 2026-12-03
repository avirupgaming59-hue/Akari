package eu.kanade.tachiyomi.ui.screens

import akari.core.database.BookmarkRepository
import akari.core.database.CachedCatalogItemEntity
import akari.core.database.CatalogCacheRepository
import akari.core.database.DownloadRepository
import akari.core.database.ExtensionRepository
import akari.core.database.HistoryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.SourceMangaLinkRepository
import akari.core.media.CatalogMediaItem
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import akari.core.media.SourceMangaLink
import akari.core.media.UnifiedCatalogFilter
import akari.core.media.UniversalCatalogQuery
import akari.core.media.UniversalCatalogSort
import akari.core.media.UniversalMangaEntry
import akari.core.media.UniversalMangaSourceOccurrence
import akari.feature.extensionbuilder.ExtensionRuntimeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

data class CrossSourceSearchReport(
    val query: String,
    val totalItemsFound: Int,
    val searchedSourceCount: Int,
    val errors: List<String> = emptyList(),
)

private data class ComputedCatalogEntry(
    val entry: UniversalMangaEntry,
    val inProgress: Boolean,
    val isCompleted: Boolean,
    val isLocalOffline: Boolean,
)

class UniversalMangaCatalogRepository(
    private val libraryRepository: LibraryRepository,
    private val readingProgressRepository: ReadingProgressRepository,
    private val historyRepository: HistoryRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val downloadRepository: DownloadRepository,
    private val catalogCacheRepository: CatalogCacheRepository,
    private val sourceMangaLinkRepository: SourceMangaLinkRepository,
    private val extensionRepository: ExtensionRepository,
    private val runtimeManager: ExtensionRuntimeManager? = null,
) {

    fun observeCatalog(query: UniversalCatalogQuery = UniversalCatalogQuery()): Flow<List<UniversalMangaEntry>> {
        val baseFlow = combine(
            libraryRepository.observeByType(MediaType.MANGA),
            catalogCacheRepository.observeByMediaType(MediaType.MANGA),
            historyRepository.observeRecent(),
            bookmarkRepository.observeBookmarks(),
            downloadRepository.observeOfflineDownloads(),
        ) { libEntries, cachedItems, history, bookmarks, downloads ->
            CatalogSnapshotInputs(libEntries, cachedItems, history.map { it.libraryEntryId }.toSet(), bookmarks, downloads)
        }

        return combine(
            baseFlow,
            sourceMangaLinkRepository.observeAll(),
            extensionRepository.observeAll(),
        ) { inputs, links, extensions ->
            val allChapters = withContext(Dispatchers.IO) {
                readingProgressRepository.snapshotChapters()
            }
            val extNames = extensions.associate { it.id to it.name }
            val chaptersByEntry = allChapters.groupBy { it.libraryEntryId }
            val linksByEntry = links.groupBy { it.canonicalLibraryEntryId }
            val bookmarkedEntryIds = inputs.bookmarks.map { it.libraryEntryId }.toSet()
            val downloadedEntryIds = inputs.downloads.map { it.libraryEntryId }.toSet()

            val computedByKey = LinkedHashMap<String, ComputedCatalogEntry>()

            // 1. In-Library Manga Entries (primary canonical records)
            for (lib in inputs.libEntries) {
                val key = normalizeTitleKey(lib.title).ifBlank { "id_${lib.id}" }
                val entryChapters = chaptersByEntry[lib.id].orEmpty()
                val chapterCount = entryChapters.size
                val readCount = entryChapters.count { it.isRead }
                val startedCount = entryChapters.count { it.isRead || it.lastPageIndex > 0 }
                val unreadCount = (chapterCount - readCount).coerceAtLeast(0)
                val isCompleted = chapterCount > 0 && readCount == chapterCount
                val inProgress = !isCompleted && (startedCount > 0 || (lib.id in inputs.historyEntryIds && unreadCount > 0))
                val isDownloaded = !lib.localSafUri.isNullOrBlank() ||
                    lib.id in downloadedEntryIds ||
                    entryChapters.any { it.isDownloadedOffline || !it.localSafUri.isNullOrBlank() }
                val hasBookmarks = lib.id in bookmarkedEntryIds || entryChapters.any { it.isBookmarked }
                val isLocal = !lib.localSafUri.isNullOrBlank() || lib.sourceId == "local"

                val occurrences = LinkedHashMap<String, UniversalMangaSourceOccurrence>()
                val primaryLink = linksByEntry[lib.id]?.firstOrNull { it.isPrimary }
                val resolvedPrimarySourceId = primaryLink?.sourceId ?: lib.sourceId
                val resolvedPrimaryEcosystem = primaryLink?.ecosystemId
                    ?: extensions.firstOrNull { it.id == resolvedPrimarySourceId }?.ecosystem
                    ?: if (isLocal) "LOCAL" else "CUSTOM"

                occurrences["$resolvedPrimarySourceId|${lib.sourceUrl}"] = UniversalMangaSourceOccurrence(
                    sourceId = resolvedPrimarySourceId,
                    ecosystemId = resolvedPrimaryEcosystem,
                    sourceName = extNames[resolvedPrimarySourceId]
                        ?: if (resolvedPrimarySourceId == "local") "Local Shelf" else resolvedPrimarySourceId,
                    detailUrl = primaryLink?.sourceUrl?.ifBlank { lib.sourceUrl } ?: lib.sourceUrl,
                    language = primaryLink?.language ?: "en",
                    isPrimary = true,
                    isCached = false,
                    isInLibrary = true,
                )

                linksByEntry[lib.id].orEmpty().forEach { link ->
                    val occKey = "${link.sourceId}|${link.sourceUrl}"
                    occurrences[occKey] = UniversalMangaSourceOccurrence(
                        sourceId = link.sourceId,
                        ecosystemId = link.ecosystemId,
                        sourceName = extNames[link.sourceId] ?: link.sourceId,
                        detailUrl = link.sourceUrl,
                        language = link.language,
                        isPrimary = link.isPrimary || link.sourceId == resolvedPrimarySourceId,
                        isCached = false,
                        isInLibrary = true,
                    )
                }

                val latestCh = entryChapters.maxByOrNull { it.number }
                val unified = UniversalMangaEntry(
                    canonicalId = lib.id,
                    title = lib.title,
                    author = lib.author,
                    description = lib.description,
                    coverUrl = lib.coverUri,
                    primarySourceId = resolvedPrimarySourceId,
                    primaryEcosystemId = resolvedPrimaryEcosystem,
                    language = primaryLink?.language ?: "en",
                    popularityScore = if (lib.isFavorite) 10 else 0,
                    latestChapterTitle = latestCh?.title,
                    latestChapterNumber = latestCh?.number,
                    updatedAt = lib.updatedAt,
                    chapterCount = chapterCount,
                    unreadCount = unreadCount,
                    isFavorite = lib.isFavorite,
                    isDownloadedOffline = isDownloaded,
                    hasBookmarks = hasBookmarks,
                    inLibrary = true,
                    libraryEntryId = lib.id,
                    linkedSources = occurrences.values.distinctBy { it.sourceId },
                    tags = lib.tags,
                )
                computedByKey[key] = ComputedCatalogEntry(
                    entry = unified,
                    inProgress = inProgress,
                    isCompleted = isCompleted,
                    isLocalOffline = isLocal,
                )
            }

            // 2. Cached Catalog Items (merged into existing canonical title or added as discoverable entries)
            for (cached in inputs.cachedItems) {
                val key = normalizeTitleKey(cached.title).ifBlank { "cached_${cached.id}" }
                val cachedOcc = UniversalMangaSourceOccurrence(
                    sourceId = cached.extensionId,
                    ecosystemId = cached.ecosystemId,
                    sourceName = extNames[cached.extensionId] ?: cached.extensionId,
                    detailUrl = cached.detailUrl,
                    language = cached.language,
                    isPrimary = false,
                    isCached = true,
                    isInLibrary = false,
                )

                val existing = computedByKey[key]
                if (existing != null) {
                    val mergedSources = (existing.entry.linkedSources + cachedOcc).distinctBy { it.sourceId }
                    computedByKey[key] = existing.copy(
                        entry = existing.entry.copy(
                            coverUrl = existing.entry.coverUrl ?: cached.coverUrl,
                            description = existing.entry.description.ifBlank { cached.summary },
                            popularityScore = maxOf(existing.entry.popularityScore, cached.popularityScore),
                            latestChapterTitle = existing.entry.latestChapterTitle ?: cached.latestChapterTitle,
                            latestChapterNumber = existing.entry.latestChapterNumber ?: cached.latestChapterNumber,
                            updatedAt = maxOf(existing.entry.updatedAt, cached.updatedAt, cached.cachedAt),
                            linkedSources = mergedSources,
                        ),
                    )
                } else {
                    val unified = UniversalMangaEntry(
                        canonicalId = "cat_$key",
                        title = cached.title,
                        author = cached.author,
                        description = cached.summary,
                        coverUrl = cached.coverUrl,
                        primarySourceId = cached.extensionId,
                        primaryEcosystemId = cached.ecosystemId,
                        language = cached.language,
                        popularityScore = cached.popularityScore,
                        latestChapterTitle = cached.latestChapterTitle,
                        latestChapterNumber = cached.latestChapterNumber,
                        updatedAt = maxOf(cached.updatedAt, cached.cachedAt),
                        chapterCount = 0,
                        unreadCount = 0,
                        isFavorite = false,
                        isDownloadedOffline = false,
                        hasBookmarks = false,
                        inLibrary = false,
                        libraryEntryId = null,
                        linkedSources = listOf(cachedOcc.copy(isPrimary = true)),
                        tags = listOf(cached.ecosystemId),
                    )
                    computedByKey[key] = ComputedCatalogEntry(
                        entry = unified,
                        inProgress = false,
                        isCompleted = false,
                        isLocalOffline = false,
                    )
                }
            }

            applyQuery(computedByKey.values.toList(), query)
        }
    }

    private fun applyQuery(
        items: List<ComputedCatalogEntry>,
        query: UniversalCatalogQuery,
    ): List<UniversalMangaEntry> {
        val searchTrim = query.searchQuery.trim()
        val filtered = items.filter { comp ->
            val e = comp.entry
            val matchesFilter = when (query.filter) {
                UnifiedCatalogFilter.ALL -> true
                UnifiedCatalogFilter.DOWNLOADED -> e.isDownloadedOffline
                UnifiedCatalogFilter.IN_PROGRESS -> comp.inProgress
                UnifiedCatalogFilter.UNREAD -> e.unreadCount > 0 && !comp.inProgress && !comp.isCompleted
                UnifiedCatalogFilter.COMPLETED -> comp.isCompleted
                UnifiedCatalogFilter.FAVORITES -> e.isFavorite
                UnifiedCatalogFilter.RECENTLY_UPDATED -> e.updatedAt > 0L
                UnifiedCatalogFilter.POPULAR -> e.popularityScore > 0
                UnifiedCatalogFilter.HAS_BOOKMARKS -> e.hasBookmarks
                UnifiedCatalogFilter.LOCAL_OFFLINE -> comp.isLocalOffline
                UnifiedCatalogFilter.MULTI_SOURCE -> e.linkedSources.size > 1
            }
            if (!matchesFilter) return@filter false

            if (searchTrim.isNotBlank()) {
                val hit = e.title.contains(searchTrim, ignoreCase = true) ||
                    e.author.contains(searchTrim, ignoreCase = true) ||
                    e.linkedSources.any { it.sourceName.contains(searchTrim, ignoreCase = true) }
                if (!hit) return@filter false
            }

            if (!query.sourceIdFilter.isNullOrBlank()) {
                val sid = query.sourceIdFilter!!
                val hasSource = e.primarySourceId == sid || e.linkedSources.any { it.sourceId == sid }
                if (!hasSource) return@filter false
            }

            if (!query.languageFilter.isNullOrBlank()) {
                if (!e.language.equals(query.languageFilter, ignoreCase = true)) return@filter false
            }

            if (!query.tagFilter.isNullOrBlank()) {
                val tag = query.tagFilter!!
                val hasTag = e.tags.any { it.equals(tag, ignoreCase = true) } ||
                    e.primaryEcosystemId.equals(tag, ignoreCase = true)
                if (!hasTag) return@filter false
            }

            true
        }.map { it.entry }

        val effectiveSort = when (query.filter) {
            UnifiedCatalogFilter.RECENTLY_UPDATED -> UniversalCatalogSort.RECENT
            UnifiedCatalogFilter.POPULAR -> UniversalCatalogSort.POPULARITY
            else -> query.sortBy
        }

        return when (effectiveSort) {
            UniversalCatalogSort.RECENT -> filtered.sortedByDescending { it.updatedAt }
            UniversalCatalogSort.TITLE -> filtered.sortedBy { it.title.lowercase(Locale.US) }
            UniversalCatalogSort.POPULARITY -> filtered.sortedWith(
                compareByDescending<UniversalMangaEntry> { it.popularityScore }.thenByDescending { it.updatedAt },
            )
            UniversalCatalogSort.UNREAD -> filtered.sortedWith(
                compareByDescending<UniversalMangaEntry> { it.unreadCount }.thenBy { it.title.lowercase(Locale.US) },
            )
        }
    }

    suspend fun linkSourceToEntry(
        canonicalLibraryEntryId: String,
        sourceId: String,
        ecosystemId: String,
        sourceTitle: String,
        sourceUrl: String,
        coverUrl: String? = null,
        language: String = "en",
        makePrimary: Boolean = false,
    ): SourceMangaLink {
        val id = "${canonicalLibraryEntryId}_${sourceId}_${normalizeTitleKey(sourceUrl).take(12)}"
        val link = SourceMangaLink(
            id = id,
            canonicalLibraryEntryId = canonicalLibraryEntryId,
            sourceId = sourceId,
            ecosystemId = ecosystemId,
            sourceTitle = sourceTitle,
            sourceUrl = sourceUrl,
            coverUrl = coverUrl,
            language = language,
            isPrimary = makePrimary,
            lastSyncedAt = System.currentTimeMillis(),
        )
        sourceMangaLinkRepository.linkSource(link)
        if (makePrimary) {
            updateEntryPrimarySource(canonicalLibraryEntryId, sourceId, sourceUrl, coverUrl)
        }
        return link
    }

    suspend fun switchPrimarySource(
        canonicalLibraryEntryId: String,
        targetSourceId: String,
    ): Boolean {
        val links = sourceMangaLinkRepository.getForEntry(canonicalLibraryEntryId)
        val target = links.firstOrNull { it.sourceId == targetSourceId } ?: return false
        sourceMangaLinkRepository.setPrimary(canonicalLibraryEntryId, target.id)
        updateEntryPrimarySource(canonicalLibraryEntryId, target.sourceId, target.sourceUrl, target.coverUrl)
        return true
    }

    private suspend fun updateEntryPrimarySource(
        entryId: String,
        sourceId: String,
        sourceUrl: String,
        coverUrl: String?,
    ) {
        val existing = libraryRepository.getById(entryId) ?: return
        libraryRepository.upsertDeduped(
            existing.copy(
                sourceId = sourceId,
                sourceUrl = sourceUrl.ifBlank { existing.sourceUrl },
                coverUri = existing.coverUri ?: coverUrl,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun searchAllSources(query: String): CrossSourceSearchReport {
        val manager = runtimeManager ?: return CrossSourceSearchReport(query, 0, 0, listOf("Runtime manager unavailable"))
        val enabledMangaExts = extensionRepository.snapshot().filter { ext ->
            ext.isEnabled &&
                MediaType.MANGA in ext.mediaTypes &&
                manager.compatibilityResolver.resolve(ext).isRunnable
        }
        val libByKey = libraryRepository.snapshotEntries()
            .filter { it.mediaType == MediaType.MANGA }
            .associateBy { normalizeTitleKey(it.title) }

        var totalFound = 0
        val errors = mutableListOf<String>()

        for (ext in enabledMangaExts) {
            val res = manager.executionEngine.searchCatalog(ext, query, MediaType.MANGA)
            res.onSuccess { items ->
                totalFound += items.size
                items.forEach { item ->
                    val key = normalizeTitleKey(item.title)
                    val matchedLib = libByKey[key]
                    if (matchedLib != null) {
                        linkSourceToEntry(
                            canonicalLibraryEntryId = matchedLib.id,
                            sourceId = ext.id,
                            ecosystemId = ext.ecosystem,
                            sourceTitle = item.title,
                            sourceUrl = item.detailUrl,
                            coverUrl = item.coverUrl,
                            language = item.language,
                            makePrimary = false,
                        )
                    }
                }
            }.onFailure { err ->
                errors += "${ext.name}: ${err.localizedMessage ?: "Search error"}"
            }
        }

        return CrossSourceSearchReport(
            query = query,
            totalItemsFound = totalFound,
            searchedSourceCount = enabledMangaExts.size,
            errors = errors,
        )
    }

    suspend fun ensureLibraryEntryAndFirstChapter(
        unified: UniversalMangaEntry,
    ): Result<Pair<LibraryEntry, ChapterOrEpisode?>> {
        val existingId = unified.libraryEntryId
        if (existingId != null) {
            val lib = libraryRepository.getById(existingId)
            val chapters = readingProgressRepository.snapshotChapters()
                .filter { it.libraryEntryId == existingId }
                .sortedBy { it.number }
            if (lib != null && chapters.isNotEmpty()) {
                return Result.success(lib to chapters.first())
            }
        }

        val primaryOcc = unified.linkedSources.firstOrNull { it.isPrimary } ?: unified.linkedSources.firstOrNull()
        val manager = runtimeManager
        val ext = if (primaryOcc != null) extensionRepository.getById(primaryOcc.sourceId) else null

        val newEntryId = existingId ?: UUID.randomUUID().toString()
        val detail = if (ext != null && primaryOcc != null && manager != null && primaryOcc.detailUrl.isNotBlank()) {
            manager.executionEngine.loadDetails(
                ext,
                CatalogMediaItem(
                    id = "${ext.id}_${normalizeTitleKey(unified.title)}",
                    title = unified.title,
                    author = unified.author,
                    coverUrl = unified.coverUrl,
                    detailUrl = primaryOcc.detailUrl,
                    summary = unified.description,
                    mediaType = MediaType.MANGA,
                    sourceExtensionId = ext.id,
                    ecosystemId = ext.ecosystem,
                    language = unified.language,
                    popularityScore = unified.popularityScore,
                ),
            ).getOrNull()
        } else null

        val entry = LibraryEntry(
            id = newEntryId,
            mediaType = MediaType.MANGA,
            title = unified.title,
            author = unified.author.ifBlank { primaryOcc?.sourceName ?: "Source" },
            description = detail?.description?.ifBlank { unified.description } ?: unified.description,
            coverUri = unified.coverUrl,
            sourceId = primaryOcc?.sourceId ?: unified.primarySourceId,
            sourceUrl = primaryOcc?.detailUrl.orEmpty(),
            tags = unified.tags,
        )
        val chapters = detail?.chapters.orEmpty().map { ch ->
            ChapterOrEpisode(
                id = UUID.randomUUID().toString(),
                libraryEntryId = newEntryId,
                title = ch.title,
                number = ch.number,
                url = ch.url,
            )
        }
        val saved = libraryRepository.upsertDeduped(entry, chapters)
        unified.linkedSources.forEach { occ ->
            linkSourceToEntry(
                canonicalLibraryEntryId = saved.id,
                sourceId = occ.sourceId,
                ecosystemId = occ.ecosystemId,
                sourceTitle = unified.title,
                sourceUrl = occ.detailUrl,
                coverUrl = unified.coverUrl,
                language = occ.language,
                makePrimary = occ.sourceId == saved.sourceId,
            )
        }
        val savedChapters = readingProgressRepository.snapshotChapters()
            .filter { it.libraryEntryId == saved.id }
            .sortedBy { it.number }
        return Result.success(saved to savedChapters.firstOrNull())
    }

    private data class CatalogSnapshotInputs(
        val libEntries: List<LibraryEntry>,
        val cachedItems: List<CachedCatalogItemEntity>,
        val historyEntryIds: Set<String>,
        val bookmarks: List<ChapterOrEpisode>,
        val downloads: List<ChapterOrEpisode>,
    )

    companion object {
        fun normalizeTitleKey(raw: String): String =
            raw.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
    }
}
