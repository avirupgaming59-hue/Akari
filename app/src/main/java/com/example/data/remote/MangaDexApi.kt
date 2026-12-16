package com.example.data.remote

import com.example.model.Chapter
import com.example.model.Manga
import com.example.model.MangaStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.time.Instant
import java.util.concurrent.TimeUnit

class MangaDexApi(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    companion object {
        const val SOURCE_ID = "mangadex_en"
        const val SOURCE_NAME = "MangaDex"
    }

    suspend fun fetchMangaList(query: String? = null, limit: Int = 20): Result<List<Manga>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val urlBuilder = "https://api.mangadex.org/manga".toHttpUrl().newBuilder()
                    .addQueryParameter("limit", limit.toString())
                    .addQueryParameter("includes[]", "cover_art")
                    .addQueryParameter("includes[]", "author")
                    .addQueryParameter("includes[]", "artist")
                    .addQueryParameter("contentRating[]", "safe")
                    .addQueryParameter("contentRating[]", "suggestive")
                    .addQueryParameter("availableTranslatedLanguage[]", "en")

                if (!query.isNullOrBlank()) {
                    urlBuilder.addQueryParameter("title", query.trim())
                    urlBuilder.addQueryParameter("order[relevance]", "desc")
                } else {
                    urlBuilder.addQueryParameter("order[followedCount]", "desc")
                }

                val body = executeGet(urlBuilder.build().toString())
                val root = json.parseToJsonElement(body).jsonObject
                val data = root["data"]?.jsonArray ?: return@runCatching emptyList()
                data.mapNotNull { element -> parseManga(element.jsonObject) }
            }
        }

    suspend fun fetchChapters(mangaId: Long, remoteMangaId: String): Result<List<Chapter>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://api.mangadex.org/manga/$remoteMangaId/feed".toHttpUrl().newBuilder()
                    .addQueryParameter("translatedLanguage[]", "en")
                    .addQueryParameter("order[chapter]", "desc")
                    .addQueryParameter("includes[]", "scanlation_group")
                    .addQueryParameter("limit", "40")
                    .build()
                    .toString()

                val body = executeGet(url)
                val root = json.parseToJsonElement(body).jsonObject
                val data = root["data"]?.jsonArray ?: return@runCatching emptyList()
                val now = System.currentTimeMillis()
                data.mapIndexedNotNull { idx, element ->
                    val obj = element.jsonObject
                    val chId = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapIndexedNotNull null
                    val attrs = obj["attributes"]?.jsonObject ?: return@mapIndexedNotNull null
                    val externalUrl = attrs["externalUrl"]?.jsonPrimitive?.contentOrNull
                    val pages = attrs["pages"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
                    if (!externalUrl.isNullOrBlank() || pages <= 0) return@mapIndexedNotNull null

                    val chNumStr = attrs["chapter"]?.jsonPrimitive?.contentOrNull
                    val chNum = chNumStr?.toDoubleOrNull() ?: (data.size - idx).toDouble()
                    val title = attrs["title"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    val displayName = buildString {
                        append("Ch. ")
                        append(chNumStr ?: (data.size - idx).toString())
                        if (title != null) {
                            append(" — ")
                            append(title)
                        }
                    }
                    val scanlator = obj["relationships"]?.jsonArray
                        ?.firstOrNull { it.jsonObject["type"]?.jsonPrimitive?.contentOrNull == "scanlation_group" }
                        ?.jsonObject?.get("attributes")?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
                        ?: "MangaDex"
                    val publishAt = attrs["publishAt"]?.jsonPrimitive?.contentOrNull?.let {
                        runCatching { Instant.parse(it).toEpochMilli() }.getOrNull()
                    } ?: now

                    Chapter(
                        mangaId = mangaId,
                        remoteId = chId,
                        url = "https://mangadex.org/chapter/$chId",
                        name = displayName,
                        chapterNumber = chNum,
                        scanlator = scanlator,
                        uploadedAt = publishAt,
                        fetchedAt = now,
                        totalPages = pages,
                    )
                }
            }
        }

    suspend fun fetchChapterPageUrls(remoteChapterId: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://api.mangadex.org/at-home/server/$remoteChapterId"
                val body = executeGet(url)
                val root = json.parseToJsonElement(body).jsonObject
                val baseUrl = root["baseUrl"]?.jsonPrimitive?.contentOrNull
                    ?: throw IOException("Missing at-home baseUrl")
                val chapterObj = root["chapter"]?.jsonObject
                    ?: throw IOException("Missing chapter payload")
                val hash = chapterObj["hash"]?.jsonPrimitive?.contentOrNull
                    ?: throw IOException("Missing chapter hash")
                val files = chapterObj["dataSaver"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    ?.takeIf { it.isNotEmpty() }
                    ?: chapterObj["data"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    ?: emptyList()
                val folder = if (chapterObj["dataSaver"]?.jsonArray?.isNotEmpty() == true) "data-saver" else "data"
                files.map { file -> "$baseUrl/$folder/$hash/$file" }
            }
        }

    private fun parseManga(obj: JsonObject): Manga? {
        val remoteId = obj["id"]?.jsonPrimitive?.contentOrNull ?: return null
        val attrs = obj["attributes"]?.jsonObject ?: return null
        val titleObj = attrs["title"]?.jsonObject
        val title = titleObj?.get("en")?.jsonPrimitive?.contentOrNull
            ?: titleObj?.values?.firstOrNull()?.jsonPrimitive?.contentOrNull
            ?: "Untitled"
        val descObj = attrs["description"]?.jsonObject
        val description = descObj?.get("en")?.jsonPrimitive?.contentOrNull
            ?: descObj?.values?.firstOrNull()?.jsonPrimitive?.contentOrNull
            ?: ""

        val status = when (attrs["status"]?.jsonPrimitive?.contentOrNull?.lowercase()) {
            "ongoing" -> MangaStatus.ONGOING
            "completed" -> MangaStatus.COMPLETED
            "hiatus" -> MangaStatus.ON_HIATUS
            "cancelled" -> MangaStatus.CANCELLED
            else -> MangaStatus.UNKNOWN
        }

        val genres = attrs["tags"]?.jsonArray?.mapNotNull { tagEl ->
            tagEl.jsonObject["attributes"]?.jsonObject
                ?.get("name")?.jsonObject
                ?.get("en")?.jsonPrimitive?.contentOrNull
        }?.distinct()?.take(8) ?: emptyList()

        val relationships = obj["relationships"]?.jsonArray
        val coverFile = relationships
            ?.firstOrNull { it.jsonObject["type"]?.jsonPrimitive?.contentOrNull == "cover_art" }
            ?.jsonObject?.get("attributes")?.jsonObject?.get("fileName")?.jsonPrimitive?.contentOrNull

        val author = relationships
            ?.firstOrNull { it.jsonObject["type"]?.jsonPrimitive?.contentOrNull == "author" }
            ?.jsonObject?.get("attributes")?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
            ?: "Unknown Author"

        val artist = relationships
            ?.firstOrNull { it.jsonObject["type"]?.jsonPrimitive?.contentOrNull == "artist" }
            ?.jsonObject?.get("attributes")?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
            ?: author

        val coverUrl = if (!coverFile.isNullOrBlank()) {
            "https://uploads.mangadex.org/covers/$remoteId/$coverFile.512.jpg"
        } else {
            ""
        }

        return Manga(
            sourceId = SOURCE_ID,
            sourceName = SOURCE_NAME,
            remoteId = remoteId,
            url = "https://mangadex.org/title/$remoteId",
            title = title,
            author = author,
            artist = artist,
            description = description,
            genres = genres,
            status = status,
            coverUrl = coverUrl,
            lastUpdatedAt = System.currentTimeMillis(),
        )
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "AKARI-Android/1.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("MangaDex returned HTTP ${response.code}")
            }
            return response.body?.string() ?: throw IOException("Empty response from MangaDex")
        }
    }
}
