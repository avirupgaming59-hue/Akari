package com.akari.reader.data.network

import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class MediaDiscoveryClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun searchMangaDex(query: String): Result<List<MediaItemEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.ifBlank { "adventure" }, "UTF-8")
            val url = "https://api.mangadex.org/manga?title=$encoded&limit=15&includes[]=cover_art&contentRating[]=safe&contentRating[]=suggestive&order[followedCount]=desc"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("MangaDex HTTP ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
                buildList {
                    for (i in 0 until data.length()) {
                        val item = data.getJSONObject(i)
                        val id = item.getString("id")
                        val attrs = item.getJSONObject("attributes")
                        val titles = attrs.optJSONObject("title")
                        val title = titles?.optString("en")?.takeIf { it.isNotBlank() }
                            ?: titles?.keys()?.asSequence()?.firstOrNull()?.let { titles.optString(it) }
                            ?: "Untitled Manga"
                        val descObj = attrs.optJSONObject("description")
                        val synopsis = descObj?.optString("en")?.takeIf { it.isNotBlank() }
                            ?: "Discovered via MangaDex catalog."
                        var coverFile = ""
                        val rels = item.optJSONArray("relationships") ?: JSONArray()
                        for (j in 0 until rels.length()) {
                            val rel = rels.getJSONObject(j)
                            if (rel.optString("type") == "cover_art") {
                                coverFile = rel.optJSONObject("attributes")?.optString("fileName").orEmpty()
                            }
                        }
                        val coverUrl = if (coverFile.isNotBlank()) {
                            "https://uploads.mangadex.org/covers/$id/$coverFile.256.jpg"
                        } else ""
                        add(
                            MediaItemEntity(
                                id = "mangadex_$id",
                                title = title,
                                author = "MangaDex",
                                synopsis = synopsis.take(400),
                                mediaType = MediaType.MANGA,
                                sourceId = "source_mangadex",
                                sourceName = "MangaDex",
                                coverUrl = coverUrl,
                                externalUrl = "https://mangadex.org/title/$id"
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchMangaDexChapters(mangaDexId: String): Result<List<ChapterEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanId = mangaDexId.removePrefix("mangadex_")
            val url = "https://api.mangadex.org/manga/$cleanId/feed?translatedLanguage[]=en&order[chapter]=asc&limit=30"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("MangaDex chapters HTTP ${resp.code}")
                val data = JSONObject(resp.body?.string().orEmpty()).optJSONArray("data") ?: JSONArray()
                buildList {
                    for (i in 0 until data.length()) {
                        val ch = data.getJSONObject(i)
                        val chId = ch.getString("id")
                        val attrs = ch.getJSONObject("attributes")
                        val numStr = attrs.optString("chapter", "${i + 1}")
                        val chNum = numStr.toFloatOrNull() ?: (i + 1).toFloat()
                        val chTitle = attrs.optString("title").takeIf { it.isNotBlank() }
                            ?: "Chapter $numStr"
                        add(
                            ChapterEntity(
                                id = "md_ch_$chId",
                                mediaId = "mangadex_$cleanId",
                                chapterNumber = chNum,
                                title = chTitle,
                                contentUrlOrPath = chId
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchMangaDexPages(chapterId: String): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanId = chapterId.removePrefix("md_ch_")
            val url = "https://api.mangadex.org/at-home/server/$cleanId"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("MangaDex pages HTTP ${resp.code}")
                val obj = JSONObject(resp.body?.string().orEmpty())
                val baseUrl = obj.getString("baseUrl")
                val chapterObj = obj.getJSONObject("chapter")
                val hash = chapterObj.getString("hash")
                val dataSaver = chapterObj.optJSONArray("dataSaver") ?: chapterObj.getJSONArray("data")
                val mode = if (chapterObj.has("dataSaver")) "data-saver" else "data"
                buildList {
                    for (i in 0 until dataSaver.length()) {
                        add("$baseUrl/$mode/$hash/${dataSaver.getString(i)}")
                    }
                }
            }
        }
    }

    suspend fun searchGutendexNovels(query: String): Result<List<MediaItemEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.ifBlank { "japanese" }, "UTF-8")
            val url = "https://gutendex.com/books/?search=$encoded"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Gutendex HTTP ${resp.code}")
                val results = JSONObject(resp.body?.string().orEmpty()).optJSONArray("results") ?: JSONArray()
                buildList {
                    for (i in 0 until minOf(results.length(), 15)) {
                        val book = results.getJSONObject(i)
                        val id = book.getInt("id")
                        val title = book.optString("title", "Untitled Novel")
                        val authorsArr = book.optJSONArray("authors") ?: JSONArray()
                        val author = if (authorsArr.length() > 0) {
                            authorsArr.getJSONObject(0).optString("name", "Unknown")
                        } else "Public Domain"
                        val formats = book.optJSONObject("formats")
                        val coverUrl = formats?.optString("image/jpeg").orEmpty()
                        val textUrl = formats?.optString("text/plain; charset=utf-8")
                            ?.takeIf { it.isNotBlank() }
                            ?: formats?.optString("text/plain; charset=us-ascii")?.takeIf { it.isNotBlank() }
                            ?: formats?.optString("text/plain").orEmpty()
                        val subjects = book.optJSONArray("subjects")?.let { arr ->
                            (0 until minOf(arr.length(), 3)).joinToString(", ") { arr.optString(it) }
                        }.orEmpty()
                        if (textUrl.isNotBlank()) {
                            add(
                                MediaItemEntity(
                                    id = "gutendex_$id",
                                    title = title,
                                    author = author,
                                    synopsis = subjects.ifBlank { "Public domain novel from Project Gutenberg (Gutendex)." },
                                    mediaType = MediaType.NOVEL,
                                    sourceId = "source_gutendex",
                                    sourceName = "Gutendex",
                                    coverUrl = coverUrl,
                                    externalUrl = textUrl
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    suspend fun fetchGutendexNovelChapters(media: MediaItemEntity): Result<List<ChapterEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val textUrl = media.externalUrl
            if (textUrl.isBlank()) error("No readable text URL for ${media.title}")
            val req = Request.Builder()
                .url(textUrl)
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Novel download HTTP ${resp.code}")
                val fullText = resp.body?.string().orEmpty()
                    .replace("\r\n", "\n")
                    .take(160_000) // Keep memory light on Android 11+
                val chunks = splitNovelIntoChapters(fullText)
                chunks.mapIndexed { idx, chunk ->
                    ChapterEntity(
                        id = "${media.id}_ch_${idx + 1}",
                        mediaId = media.id,
                        chapterNumber = (idx + 1).toFloat(),
                        title = "Section ${idx + 1}",
                        contentUrlOrPath = textUrl,
                        textContent = chunk,
                        isDownloaded = true
                    )
                }
            }
        }
    }

    suspend fun searchAniListAnime(query: String): Result<List<MediaItemEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val gql = """
                query (${'$'}search: String) {
                  Page(page: 1, perPage: 15) {
                    media(search: ${'$'}search, type: ANIME, isAdult: false, sort: POPULARITY_DESC) {
                      id
                      title { romaji english }
                      description(asHtml: false)
                      episodes
                      coverImage { large }
                      siteUrl
                      studios(isMain: true) { nodes { name } }
                    }
                  }
                }
            """.trimIndent()
            val payload = JSONObject().apply {
                put("query", gql)
                put("variables", JSONObject().apply {
                    put("search", query.ifBlank { "anime" })
                })
            }
            val req = Request.Builder()
                .url("https://graphql.anilist.co")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("AniList HTTP ${resp.code}")
                val mediaArr = JSONObject(resp.body?.string().orEmpty())
                    .getJSONObject("data")
                    .getJSONObject("Page")
                    .getJSONArray("media")
                buildList {
                    for (i in 0 until mediaArr.length()) {
                        val m = mediaArr.getJSONObject(i)
                        val id = m.getInt("id")
                        val tObj = m.getJSONObject("title")
                        val title = tObj.optString("english").takeIf { it.isNotBlank() && it != "null" }
                            ?: tObj.optString("romaji", "Untitled Anime")
                        val studioNodes = m.optJSONObject("studios")?.optJSONArray("nodes")
                        val studio = if (studioNodes != null && studioNodes.length() > 0) {
                            studioNodes.getJSONObject(0).optString("name", "AniList")
                        } else "AniList"
                        val desc = m.optString("description", "")
                            .replace(Regex("<[^>]*>"), "")
                            .take(400)
                        val cover = m.optJSONObject("coverImage")?.optString("large").orEmpty()
                        add(
                            MediaItemEntity(
                                id = "anilist_$id",
                                title = title,
                                author = studio,
                                synopsis = desc.ifBlank { "Anime catalog entry from AniList." },
                                mediaType = MediaType.ANIME,
                                sourceId = "source_anilist",
                                sourceName = "AniList",
                                coverUrl = cover,
                                externalUrl = m.optString("siteUrl", ""),
                                unreadCount = m.optInt("episodes", 1).coerceAtLeast(1)
                            )
                        )
                    }
                }
            }
        }
    }

    fun encodePageUrls(urls: List<String>): String = json.encodeToString(urls)

    fun decodePageUrls(raw: String): List<String> = runCatching {
        json.decodeFromString<List<String>>(raw)
    }.getOrDefault(emptyList())

    companion object {
        fun splitNovelIntoChapters(text: String, maxCharsPerChapter: Int = 6500): List<String> {
            val cleaned = text.trim()
            if (cleaned.isEmpty()) return listOf("No readable text content found.")
            val paragraphs = cleaned.split(Regex("\n{2,}"))
            val chapters = mutableListOf<String>()
            val current = StringBuilder()
            for (p in paragraphs) {
                if (current.length + p.length > maxCharsPerChapter && current.isNotEmpty()) {
                    chapters.add(current.toString().trim())
                    current.clear()
                }
                current.append(p.trim()).append("\n\n")
            }
            if (current.isNotEmpty()) {
                chapters.add(current.toString().trim())
            }
            return chapters
        }
    }
}
