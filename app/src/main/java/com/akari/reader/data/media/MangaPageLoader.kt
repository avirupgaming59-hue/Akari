package com.akari.reader.data.media

import android.content.Context
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.MediaDiscoveryClient
import com.akari.reader.domain.MangaRepository

class MangaPageLoader(
    private val dao: AkariDao,
    private val discoveryClient: MediaDiscoveryClient,
    private val ecosystemBridge: EcosystemBridgeClient,
) : MangaRepository {

    override suspend fun fetchChapters(media: MediaItemEntity): Result<List<ChapterEntity>> {
        return when {
            media.sourceId == "source_mangadex" -> {
                discoveryClient.fetchMangaDexChapters(media.id).onSuccess { dao.upsertChapters(it) }
            }
            media.id.startsWith("suwayomi_") && media.externalUrl.isNotBlank() -> {
                ecosystemBridge.fetchSuwayomiChapters(media.externalUrl, media.id).onSuccess { dao.upsertChapters(it) }
            }
            else -> Result.success(emptyList())
        }
    }

    override suspend fun getChapterPages(chapter: ChapterEntity): Result<List<String>> {
        val cached = discoveryClient.decodePageUrls(chapter.pageUrlsJson)
        if (cached.isNotEmpty()) return Result.success(cached)

        if (chapter.id.startsWith("suw_ch_") && chapter.contentUrlOrPath.startsWith("http")) {
            return ecosystemBridge.fetchSuwayomiChapterPages(chapter.contentUrlOrPath).onSuccess { pages ->
                dao.upsertChapter(chapter.copy(pageUrlsJson = discoveryClient.encodePageUrls(pages)))
            }
        }

        return discoveryClient.fetchMangaDexPages(chapter.id).onSuccess { pages ->
            dao.upsertChapter(chapter.copy(pageUrlsJson = discoveryClient.encodePageUrls(pages)))
        }
    }

    override suspend fun preloadPages(context: Context, pageUrls: List<String>, currentIndex: Int) {
        ImageCacheManager.preloadPages(context, pageUrls, currentIndex)
    }
}
