package com.example.akari.data.remote

import com.example.akari.data.model.Chapter
import com.example.akari.data.model.Manga
import com.example.akari.data.model.MangaStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.Instant

class MangaDexClient(
    private val httpClient: OkHttpClient,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    suspend fun fetchMangaList(
        query: String? = null,
        sortByLatest: Boolean = false,
        includeNsfw: Boolean = false,
        limit: Int = 20,
    ): Result<List<Manga>> = withContext(Dispatchers.IO) {
        runCatching {
            val urlBuilder = "$BASE_URL/manga".toHttpUrl().newBuilder()
                .addQueryParameter("limit", limit.toString())
                .addQueryParameter("includes[]", "cover_art")
                .addQueryParameter("includes[]", "author")
                .addQueryParameter("includes[]", "artist")
                .addQueryParameter("availableTranslatedLanguage[]", "en")
                .addQueryParameter("contentRating[]", "safe")
                .addQueryParameter("contentRating[]", "suggestive")
            if (includeNsfw) {
                urlBuilder.addQueryParameter("contentRating[]", "erotica")
            }
            if (!query.isNullOrBlank()) {
                urlBuilder.addQueryParameter("title", query.trim())
                urlBuilder.addQueryParameter("order[relevance]", "desc")
            } else if (sortByLatest) {
                urlBuilder.addQueryParameter("order[latestUploadedChapter]", "desc")
            } else {
                urlBuilder.addQueryParameter("order[followedCount]", "desc")
            }

            val request = Request.Builder()
                .url(urlBuilder.build())
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .get()
                .build()

            val body = httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("MangaDex HTTP ${response.code}")
                }
                response.body.string()
            }

            val dto = json.decodeFromString<MangaListResponse>(body)
            dto.data.map { item ->
                val attr = item.attributes
                val title = attr.title["en"]
                    ?: attr.title.values.firstOrNull()
                    ?: "Untitled"
                val desc = attr.description["en"]
                    ?: attr.description.values.firstOrNull()
                    ?: ""
                val coverFile = item.relationships
                    .firstOrNull { it.type == "cover_art" }
                    ?.attributes
                    ?.fileName
                val author = item.relationships
                    .firstOrNull { it.type == "author" }
                    ?.attributes
                    ?.name
                    .orEmpty()
                val artist = item.relationships
                    .firstOrNull { it.type == "artist" }
                    ?.attributes
                    ?.name
                    ?: author
                val genres = attr.tags.mapNotNull { tag ->
                    tag.attributes?.name?.get("en")
                }.distinct().take(8)
                val coverUrl = if (!coverFile.isNullOrBlank()) {
                    "https://uploads.mangadex.org/covers/${item.id}/$coverFile.512.jpg"
                } else {
                    ""
                }
                val statusCode = when (attr.status) {
                    "ongoing" -> MangaStatus.ONGOING.code
                    "completed" -> MangaStatus.COMPLETED.code
                    "hiatus" -> MangaStatus.ON_HIATUS.code
                    "cancelled" -> MangaStatus.CANCELLED.code
                    else -> MangaStatus.UNKNOWN.code
                }
                Manga(
                    sourceId = SOURCE_ID,
                    sourceName = SOURCE_NAME,
                    remoteUrl = item.id,
                    title = title,
                    author = author,
                    artist = artist,
                    description = desc,
                    genres = genres,
                    status = statusCode,
                    thumbnailUrl = coverUrl,
                    lastUpdatedAt = System.currentTimeMillis(),
                )
            }
        }
    }

    suspend fun fetchChapters(mangaId: Long, mangaUuid: String): Result<List<Chapter>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "$BASE_URL/manga/$mangaUuid/feed".toHttpUrl().newBuilder()
                .addQueryParameter("translatedLanguage[]", "en")
                .addQueryParameter("includes[]", "scanlation_group")
                .addQueryParameter("order[chapter]", "desc")
                .addQueryParameter("limit", "60")
                .build()

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .get()
                .build()

            val body = httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("MangaDex chapters HTTP ${response.code}")
                }
                response.body.string()
            }

            val dto = json.decodeFromString<ChapterListResponse>(body)
            dto.data
                .filter { it.attributes.pages > 0 || it.attributes.externalUrl == null }
                .mapIndexed { index, item ->
                    val attr = item.attributes
                    val chNum = attr.chapter?.toFloatOrNull() ?: (dto.data.size - index).toFloat()
                    val formattedTitle = buildString {
                        if (!attr.volume.isNullOrBlank()) append("Vol.${attr.volume} ")
                        append("Ch.${attr.chapter ?: "?"}")
                        if (!attr.title.isNullOrBlank()) append(" - ${attr.title}")
                    }
                    val group = item.relationships
                        .firstOrNull { it.type == "scanlation_group" }
                        ?.attributes
                        ?.name
                        .orEmpty()
                    val uploadedAt = attr.publishAt?.let {
                        runCatching { Instant.parse(it).toEpochMilli() }.getOrNull()
                    } ?: System.currentTimeMillis()
                    Chapter(
                        mangaId = mangaId,
                        remoteUrl = item.id,
                        name = formattedTitle,
                        chapterNumber = chNum,
                        scanlator = group,
                        uploadedAt = uploadedAt,
                        totalPages = attr.pages.coerceAtLeast(1),
                    )
                }
        }
    }

    suspend fun fetchChapterPages(chapterUuid: String): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$BASE_URL/at-home/server/$chapterUuid")
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .get()
                .build()

            val body = httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("MangaDex pages HTTP ${response.code}")
                }
                response.body.string()
            }

            val dto = json.decodeFromString<AtHomeResponse>(body)
            val hash = dto.chapter.hash
            val files = dto.chapter.dataSaver.ifEmpty { dto.chapter.data }
            val quality = if (dto.chapter.dataSaver.isNotEmpty()) "data-saver" else "data"
            files.map { file -> "${dto.baseUrl}/$quality/$hash/$file" }
        }
    }

    @Serializable
    private data class MangaListResponse(
        val data: List<MangaDto> = emptyList(),
    )

    @Serializable
    private data class MangaDto(
        val id: String,
        val attributes: MangaAttributesDto,
        val relationships: List<RelationshipDto> = emptyList(),
    )

    @Serializable
    private data class MangaAttributesDto(
        val title: Map<String, String> = emptyMap(),
        val description: Map<String, String> = emptyMap(),
        val status: String? = null,
        val tags: List<TagDto> = emptyList(),
    )

    @Serializable
    private data class TagDto(
        val attributes: TagAttributesDto? = null,
    )

    @Serializable
    private data class TagAttributesDto(
        val name: Map<String, String> = emptyMap(),
    )

    @Serializable
    private data class RelationshipDto(
        val type: String = "",
        val attributes: RelationshipAttributesDto? = null,
    )

    @Serializable
    private data class RelationshipAttributesDto(
        val fileName: String? = null,
        val name: String? = null,
    )

    @Serializable
    private data class ChapterListResponse(
        val data: List<ChapterDto> = emptyList(),
    )

    @Serializable
    private data class ChapterDto(
        val id: String,
        val attributes: ChapterAttributesDto,
        val relationships: List<RelationshipDto> = emptyList(),
    )

    @Serializable
    private data class ChapterAttributesDto(
        val volume: String? = null,
        val chapter: String? = null,
        val title: String? = null,
        val pages: Int = 0,
        val publishAt: String? = null,
        val externalUrl: String? = null,
    )

    @Serializable
    private data class AtHomeResponse(
        val baseUrl: String,
        val chapter: AtHomeChapterDto,
    )

    @Serializable
    private data class AtHomeChapterDto(
        val hash: String,
        val data: List<String> = emptyList(),
        @SerialName("dataSaver") val dataSaver: List<String> = emptyList(),
    )

    companion object {
        const val SOURCE_ID = "mangadex"
        const val SOURCE_NAME = "MangaDex"
        private const val BASE_URL = "https://api.mangadex.org"
        private const val USER_AGENT = "AKARI/1.0 (Android Manga Reader)"
    }
}
