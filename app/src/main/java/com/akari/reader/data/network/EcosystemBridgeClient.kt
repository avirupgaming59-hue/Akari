package com.akari.reader.data.network

import com.akari.reader.core.ecosystem.EcosystemCompatibilityMode
import com.akari.reader.core.ecosystem.EcosystemRegistry
import com.akari.reader.core.media.NovelParser
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.data.local.MediaItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class EcosystemImportOutcome(
    val ecosystemId: String,
    val sources: List<EcosystemSourceEntity>,
    val mediaItems: List<MediaItemEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val importedGlossary: List<GlossaryEntryEntity> = emptyList(),
    val summary: String,
)

class EcosystemBridgeClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun importFromUrl(
        ecosystemId: String,
        rawUrl: String,
    ): Result<EcosystemImportOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = rawUrl.trim().trimEnd('/')
            validateEndpointUrl(cleanUrl, allowLocalHttp = isLiveServerEcosystem(ecosystemId))

            when (ecosystemId) {
                "suwayomi" -> connectSuwayomiServer(cleanUrl)
                "sumidoku", "moku" -> connectOpdsOrJsonServer(ecosystemId, cleanUrl)
                else -> {
                    val body = fetchText(cleanUrl)
                    if (ecosystemId == "cloudstream" && isCloudStreamRepoJson(body)) {
                        val rootObj = json.parseToJsonElement(body).jsonObject
                        val pluginListUrls = rootObj["pluginLists"]?.jsonArray
                            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                            ?.filter { isSafeHttpsUrl(it) }
                            .orEmpty()
                        val mergedSources = mutableListOf<EcosystemSourceEntity>()
                        pluginListUrls.take(5).forEach { listUrl ->
                            val listBody = runCatching { fetchText(listUrl) }.getOrNull()
                            if (listBody != null) {
                                mergedSources += parseEcosystemPayload("cloudstream", listBody, listUrl).sources
                            }
                        }
                        if (mergedSources.isNotEmpty()) {
                            return@runCatching EcosystemImportOutcome(
                                ecosystemId = "cloudstream",
                                sources = mergedSources,
                                summary = "Resolved ${pluginListUrls.size} CloudStream pluginList(s) -> ${mergedSources.size} providers.",
                            )
                        }
                    }
                    parseEcosystemPayload(ecosystemId, body, cleanUrl)
                }
            }
        }
    }

    suspend fun searchEcosystemSource(
        source: EcosystemSourceEntity,
        query: String,
    ): Result<Pair<List<MediaItemEntity>, List<ChapterEntity>>> = withContext(Dispatchers.IO) {
        runCatching {
            when (source.ecosystemId) {
                "suwayomi" -> {
                    val base = source.endpointUrl.trimEnd('/')
                    val gqlQuery = """
                        query {
                          mangas(condition: { inLibrary: true }) {
                            nodes {
                              id
                              title
                              author
                              description
                              thumbnailUrl
                              realUrl
                            }
                          }
                        }
                    """.trimIndent()
                    val bodyJson = """{"query":${Json.encodeToString(kotlinx.serialization.serializer(), gqlQuery)}}"""
                    val req = Request.Builder()
                        .url("$base/api/graphql")
                        .post(bodyJson.toRequestBody("application/json".toMediaType()))
                        .header("User-Agent", "AKARI-Android/1.0")
                        .build()
                    val respText = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) error("Suwayomi GraphQL HTTP ${resp.code}")
                        resp.body?.string().orEmpty()
                    }
                    val nodes = json.parseToJsonElement(respText).jsonObject["data"]
                        ?.jsonObject?.get("mangas")?.jsonObject?.get("nodes")?.jsonArray ?: JsonArray(emptyList())
                    val items = nodes.mapNotNull { el ->
                        val obj = el.jsonObject
                        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: "Suwayomi Manga #$id"
                        if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) return@mapNotNull null
                        val thumb = obj["thumbnailUrl"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        val fullThumb = if (thumb.startsWith("/")) "$base$thumb" else thumb
                        MediaItemEntity(
                            id = "suwayomi_$id",
                            title = title,
                            author = obj["author"]?.jsonPrimitive?.contentOrNull ?: "Suwayomi",
                            synopsis = obj["description"]?.jsonPrimitive?.contentOrNull?.take(400)
                                ?: "Synced from Suwayomi-Server",
                            mediaType = MediaType.MANGA,
                            sourceId = source.id,
                            sourceName = source.name,
                            coverUrl = fullThumb,
                            externalUrl = base,
                        )
                    }
                    items to emptyList()
                }
                "sumidoku", "moku" -> {
                    val url = if (source.endpointUrl.contains("?")) {
                        "${source.endpointUrl}&q=${URLEncoder.encode(query, "UTF-8")}"
                    } else {
                        source.endpointUrl
                    }
                    val xml = fetchText(url)
                    val parsed = parseOpdsFeed(source.ecosystemId, source.id, source.name, xml, source.endpointUrl)
                    parsed to emptyList()
                }
                "legado" -> {
                    val cfg = runCatching { json.parseToJsonElement(source.rawConfigJson).jsonObject }.getOrNull()
                    val searchTemplate = cfg?.get("searchUrl")?.jsonPrimitive?.contentOrNull
                    if (searchTemplate.isNullOrBlank()) {
                        error("This Legado bookSource does not define a declarative searchUrl.")
                    }
                    val resolvedUrl = resolveLegadoSearchUrl(source.endpointUrl, searchTemplate, query)
                    validateEndpointUrl(resolvedUrl, allowLocalHttp = false)
                    val html = fetchText(resolvedUrl)
                    val (heading, plain) = NovelParser.stripHtmlToText(html)
                    val title = heading ?: "${source.name}: ${query.ifBlank { "Search" }}"
                    val mediaId = "legado_${source.id}_${title.hashCode()}"
                    val item = MediaItemEntity(
                        id = mediaId,
                        title = title,
                        author = source.name,
                        synopsis = plain.take(360).ifBlank { "Fetched via Legado BookSource search endpoint." },
                        mediaType = MediaType.NOVEL,
                        sourceId = source.id,
                        sourceName = "Legado • ${source.name}",
                        coverUrl = "",
                        externalUrl = resolvedUrl,
                    )
                    val chapters = NovelParser.splitTxtIntoChapters(plain, fallbackPrefix = "Result").mapIndexed { idx, ch ->
                        ChapterEntity(
                            id = "${mediaId}_ch_${idx + 1}",
                            mediaId = mediaId,
                            chapterNumber = (idx + 1).toFloat(),
                            title = ch.title,
                            contentUrlOrPath = resolvedUrl,
                            textContent = ch.content,
                            isDownloaded = true,
                        )
                    }
                    listOf(item) to chapters
                }
                else -> error(
                    "Selected ecosystem source (${source.ecosystemId}) is cataloged; pick a Live Server, Legado, or TVBox channel source to browse directly.",
                )
            }
        }
    }

    suspend fun fetchSuwayomiChapters(baseUrl: String, mediaId: String): Result<List<ChapterEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase = baseUrl.trimEnd('/')
            val numericId = mediaId.removePrefix("suwayomi_").toIntOrNull()
                ?: error("Invalid Suwayomi manga ID")
            val gql = """
                query {
                  chapters(condition: { mangaId: $numericId }, orderBy: SOURCE_ORDER, orderByType: ASC) {
                    nodes { id name chapterNumber pageCount isRead }
                  }
                }
            """.trimIndent()
            val bodyJson = """{"query":${Json.encodeToString(kotlinx.serialization.serializer(), gql)}}"""
            val req = Request.Builder()
                .url("$cleanBase/api/graphql")
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .header("User-Agent", "AKARI-Android/1.0")
                .build()
            val respText = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Suwayomi chapters HTTP ${resp.code}")
                resp.body?.string().orEmpty()
            }
            val nodes = json.parseToJsonElement(respText).jsonObject["data"]
                ?.jsonObject?.get("chapters")?.jsonObject?.get("nodes")?.jsonArray ?: JsonArray(emptyList())
            nodes.mapIndexed { idx, el ->
                val obj = el.jsonObject
                val chId = obj["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
                val pageCount = obj["pageCount"]?.jsonPrimitive?.intOrNull ?: 0
                val pages = (0 until pageCount).map { p -> "$cleanBase/api/v1/chapter/$chId/page/$p" }
                ChapterEntity(
                    id = "suw_ch_$chId",
                    mediaId = mediaId,
                    chapterNumber = obj["chapterNumber"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                    title = obj["name"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                    contentUrlOrPath = "$cleanBase/api/v1/chapter/$chId",
                    pageUrlsJson = json.encodeToString(kotlinx.serialization.serializer(), pages),
                    isRead = obj["isRead"]?.jsonPrimitive?.contentOrNull == "true",
                )
            }
        }
    }

    suspend fun fetchSuwayomiChapterPages(chapterApiUrl: String): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            validateEndpointUrl(chapterApiUrl, allowLocalHttp = true)
            val body = fetchText(chapterApiUrl)
            val obj = json.parseToJsonElement(body).jsonObject
            val pageCount = obj["pageCount"]?.jsonPrimitive?.intOrNull
                ?: error("Suwayomi chapter reported 0 pages.")
            if (pageCount <= 0) error("Suwayomi chapter reported 0 pages.")
            (0 until pageCount).map { p -> "${chapterApiUrl.trimEnd('/')}/page/$p" }
        }
    }

    suspend fun fetchOpdsItemChapters(media: MediaItemEntity): Result<List<ChapterEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val targetUrl = media.externalUrl.trim()
            validateEndpointUrl(targetUrl, allowLocalHttp = true)
            val raw = fetchText(targetUrl)
            if (raw.trimStart().startsWith("<entry") || raw.trimStart().startsWith("<feed") || raw.contains("<html", ignoreCase = true)) {
                val (heading, plain) = NovelParser.stripHtmlToText(raw)
                val parsed = NovelParser.splitTxtIntoChapters(plain, fallbackPrefix = heading ?: "Chapter")
                parsed.mapIndexed { idx, ch ->
                    ChapterEntity(
                        id = "${media.id}_ch_${idx + 1}",
                        mediaId = media.id,
                        chapterNumber = (idx + 1).toFloat(),
                        title = ch.title,
                        contentUrlOrPath = targetUrl,
                        textContent = ch.content,
                        isDownloaded = true,
                    )
                }
            } else {
                NovelParser.splitTxtIntoChapters(raw, fallbackPrefix = "Chapter").mapIndexed { idx, ch ->
                    ChapterEntity(
                        id = "${media.id}_ch_${idx + 1}",
                        mediaId = media.id,
                        chapterNumber = (idx + 1).toFloat(),
                        title = ch.title,
                        contentUrlOrPath = targetUrl,
                        textContent = ch.content,
                        isDownloaded = true,
                    )
                }
            }
        }
    }

    private fun connectSuwayomiServer(baseUrl: String): EcosystemImportOutcome {
        val aboutQuery = """{"query":"{ aboutServer { name version buildType } }"}"""
        val req = Request.Builder()
            .url("$baseUrl/api/graphql")
            .post(aboutQuery.toRequestBody("application/json".toMediaType()))
            .header("User-Agent", "AKARI-Android/1.0")
            .build()
        val body = client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Suwayomi server returned HTTP ${resp.code}")
            resp.body?.string().orEmpty()
        }
        val about = json.parseToJsonElement(body).jsonObject["data"]
            ?.jsonObject?.get("aboutServer")?.jsonObject
        val serverName = about?.get("name")?.jsonPrimitive?.contentOrNull ?: "Suwayomi-Server"
        val version = about?.get("version")?.jsonPrimitive?.contentOrNull ?: "connected"
        val src = EcosystemSourceEntity(
            id = "eco_suwayomi_${baseUrl.hashCode()}",
            ecosystemId = "suwayomi",
            name = "$serverName ($version)",
            mediaTypesCsv = MediaType.MANGA.name,
            endpointUrl = baseUrl,
            healthStatus = "HEALTHY",
            lastMessage = "Live GraphQL handshake succeeded ($version)",
        )
        return EcosystemImportOutcome(
            ecosystemId = "suwayomi",
            sources = listOf(src),
            summary = "Connected to $serverName ($version).",
        )
    }

    private fun connectOpdsOrJsonServer(ecosystemId: String, endpointUrl: String): EcosystemImportOutcome {
        val text = fetchText(endpointUrl)
        val descriptor = EcosystemRegistry.findById(ecosystemId)
        val mediaTypes = descriptor?.mediaTypes?.joinToString(",") { it.name } ?: MediaType.MANGA.name
        val sourceId = "eco_${ecosystemId}_${endpointUrl.hashCode()}"
        val sourceName = "${descriptor?.name ?: ecosystemId} Server"
        val items = if (text.trimStart().startsWith("<")) {
            parseOpdsFeed(ecosystemId, sourceId, sourceName, text, endpointUrl)
        } else {
            emptyList()
        }
        val src = EcosystemSourceEntity(
            id = sourceId,
            ecosystemId = ecosystemId,
            name = sourceName,
            mediaTypesCsv = mediaTypes,
            endpointUrl = endpointUrl,
            healthStatus = "HEALTHY",
            lastMessage = "Connected (${items.size} catalog items discovered)",
        )
        return EcosystemImportOutcome(
            ecosystemId = ecosystemId,
            sources = listOf(src),
            mediaItems = items,
            summary = "Connected to $sourceName (${items.size} OPDS entries loaded).",
        )
    }

    private fun fetchText(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "AKARI-Android/1.0")
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code} fetching $url")
            resp.body?.string().orEmpty()
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun encodeStreamCandidates(candidates: List<com.akari.reader.core.model.StreamCandidate>): String =
            runCatching { json.encodeToString(kotlinx.serialization.serializer(), candidates) }.getOrDefault("[]")

        fun decodeStreamCandidates(raw: String): List<com.akari.reader.core.model.StreamCandidate> =
            runCatching {
                if (raw.isBlank()) {
                    emptyList()
                } else {
                    json.decodeFromString<List<com.akari.reader.core.model.StreamCandidate>>(raw)
                }
            }.getOrDefault(emptyList())

        private val prohibitedMarkers = listOf(
            "dexclassloader",
            "runtime.getruntime",
            "<script",
            "eval(",
        )

        fun isLiveServerEcosystem(ecosystemId: String): Boolean {
            return ecosystemId in setOf("suwayomi", "sumidoku", "moku")
        }

        fun isSafeHttpsUrl(url: String): Boolean {
            return url.trim().startsWith("https://", ignoreCase = true)
        }

        fun validateEndpointUrl(url: String, allowLocalHttp: Boolean) {
            val clean = url.trim().lowercase()
            if (clean.startsWith("https://")) return
            if (allowLocalHttp && (
                    clean.startsWith("http://localhost") ||
                        clean.startsWith("http://127.0.0.1") ||
                        clean.startsWith("http://10.0.2.2")
                    )
            ) {
                return
            }
            error(
                if (allowLocalHttp) {
                    "URL must start with https:// (or http://localhost / 127.0.0.1 / 10.0.2.2 for self-hosted servers)."
                } else {
                    "URL must use HTTPS transport."
                },
            )
        }

        fun exportImmersionTsv(entries: List<GlossaryEntryEntity>): String {
            val header = "expression\tmeaning\tlanguage\tnotes"
            val rows = entries.map { e ->
                listOf(e.sourceTerm, e.targetTerm, e.targetLanguage, e.notes)
                    .joinToString("\t") { it.replace("\t", " ").replace("\n", " ") }
            }
            return (listOf(header) + rows).joinToString("\n")
        }

        fun isCloudStreamRepoJson(raw: String): Boolean {
            return runCatching {
                val obj = json.parseToJsonElement(raw).jsonObject
                obj.containsKey("pluginLists")
            }.getOrDefault(false)
        }

        fun resolveLegadoSearchUrl(baseUrl: String, searchTemplate: String, query: String): String {
            val encoded = URLEncoder.encode(query.ifBlank { "novel" }, "UTF-8")
            val rawPath = searchTemplate
                .substringBefore(",")
                .replace("{{key}}", encoded)
                .replace("{query}", encoded)
                .replace("{{page}}", "1")
                .trim()
            return if (rawPath.startsWith("http://") || rawPath.startsWith("https://")) {
                rawPath
            } else {
                baseUrl.trimEnd('/') + "/" + rawPath.trimStart('/')
            }
        }

        fun parseEcosystemPayload(
            ecosystemId: String,
            rawPayload: String,
            sourceLocation: String = "https://akari.local/import",
        ): EcosystemImportOutcome {
            val trimmed = rawPayload.trim()
            if (trimmed.isEmpty()) error("Imported ecosystem payload is empty.")
            val lowered = trimmed.lowercase()
            val badMarker = prohibitedMarkers.firstOrNull { lowered.contains(it) }
            if (badMarker != null) {
                error("Rejected untrusted payload containing disallowed marker: $badMarker")
            }

            if (ecosystemId in setOf("fushi", "manatan")) {
                return parseImmersionPayload(ecosystemId, trimmed)
            }

            if (trimmed.startsWith("<")) {
                val descriptor = EcosystemRegistry.findById(ecosystemId)
                val sourceId = "eco_${ecosystemId}_${sourceLocation.hashCode()}"
                val items = parseOpdsFeed(ecosystemId, sourceId, descriptor?.name ?: ecosystemId, trimmed, sourceLocation)
                val src = EcosystemSourceEntity(
                    id = sourceId,
                    ecosystemId = ecosystemId,
                    name = "${descriptor?.name ?: ecosystemId} OPDS",
                    mediaTypesCsv = MediaType.MANGA.name,
                    endpointUrl = sourceLocation,
                    healthStatus = "HEALTHY",
                    lastMessage = "Parsed ${items.size} OPDS catalog entries",
                )
                return EcosystemImportOutcome(
                    ecosystemId = ecosystemId,
                    sources = listOf(src),
                    mediaItems = items,
                    summary = "Parsed ${items.size} OPDS entries.",
                )
            }

            if (trimmed.startsWith("#EXTM3U", ignoreCase = true)) {
                val (items, chapters) = parseM3uPlaylist(ecosystemId, trimmed, sourceLocation)
                val src = EcosystemSourceEntity(
                    id = "eco_${ecosystemId}_m3u_${sourceLocation.hashCode()}",
                    ecosystemId = ecosystemId,
                    name = "TVBox M3U Playlist (${items.size} channels)",
                    mediaTypesCsv = MediaType.ANIME.name,
                    endpointUrl = sourceLocation,
                    healthStatus = "HEALTHY",
                    lastMessage = "${items.size} live streams extracted",
                )
                return EcosystemImportOutcome(
                    ecosystemId = ecosystemId,
                    sources = listOf(src),
                    mediaItems = items,
                    chapters = chapters,
                    summary = "Imported ${items.size} playable video streams.",
                )
            }

            val element = json.parseToJsonElement(trimmed)
            return when (ecosystemId) {
                "mihon", "tachiyomi", "aniyomi", "komikku", "kototoro", "tsundoku", "dantotsu" ->
                    parseMihonIndexJson(ecosystemId, element, sourceLocation)
                "aidoku" -> parseAidokuJson(element, sourceLocation)
                "paperback" -> parsePaperbackVersioningJson(element, sourceLocation)
                "mangayomi", "dartotsu", "anymex" -> parseMangayomiOrUnifiedJson(ecosystemId, element, sourceLocation)
                "lnreader", "ireader" -> parseLnReaderOrIReaderJson(ecosystemId, element, sourceLocation)
                "shosetsu" -> parseShosetsuIndexJson(element, sourceLocation)
                "cloudstream" -> parseCloudStreamJson(element, sourceLocation)
                "tvbox" -> parseTvBoxJson(element, sourceLocation)
                "legado" -> parseLegadoBookSourceJson(element, sourceLocation)
                "sora" -> parseSoraModuleJson(element, sourceLocation)
                "venera", "veneranext", "kotatsu", "nyora", "usagi", "uma_plugin", "hakuneko", "cimoc", "houdoku", "moku", "sumidoku", "suwayomi" ->
                    parseGenericSourceCatalog(ecosystemId, element, sourceLocation)
                else -> parseGenericSourceCatalog(ecosystemId, element, sourceLocation)
            }
        }

        private fun parseMihonIndexJson(
            ecosystemId: String,
            element: JsonElement,
            sourceLocation: String,
        ): EcosystemImportOutcome {
            val array = when (element) {
                is JsonArray -> element
                is JsonObject -> element["sources"]?.jsonArray ?: element["extensions"]?.jsonArray ?: JsonArray(listOf(element))
                else -> JsonArray(emptyList())
            }
            val defaultMedia = if (ecosystemId in setOf("aniyomi", "dantotsu")) {
                listOf(MediaType.ANIME, MediaType.MANGA)
            } else {
                listOf(MediaType.MANGA)
            }
            val parsedSources = mutableListOf<EcosystemSourceEntity>()
            array.forEachIndexed { idx, entry ->
                val obj = entry as? JsonObject ?: return@forEachIndexed
                val pkgName = obj["name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["pkg"]?.jsonPrimitive?.contentOrNull ?: "Source ${idx + 1}"
                val version = obj["version"]?.jsonPrimitive?.contentOrNull ?: "1.0"
                val nested = obj["sources"] as? JsonArray
                if (nested != null && nested.isNotEmpty()) {
                    nested.forEachIndexed { subIdx, subEl ->
                        val sub = subEl as? JsonObject ?: return@forEachIndexed
                        val sName = sub["name"]?.jsonPrimitive?.contentOrNull ?: pkgName
                        val sId = sub["id"]?.jsonPrimitive?.contentOrNull ?: "${pkgName}_$subIdx"
                        val baseUrl = sub["baseUrl"]?.jsonPrimitive?.contentOrNull ?: sourceLocation
                        val lang = sub["lang"]?.jsonPrimitive?.contentOrNull ?: obj["lang"]?.jsonPrimitive?.contentOrNull ?: "all"
                        parsedSources.add(
                            EcosystemSourceEntity(
                                id = "eco_${ecosystemId}_$sId",
                                ecosystemId = ecosystemId,
                                name = "$sName ($lang)",
                                mediaTypesCsv = defaultMedia.joinToString(",") { it.name },
                                endpointUrl = baseUrl,
                                healthStatus = "DECLARATIVE_BRIDGE",
                                lastMessage = "$ecosystemId index.min.json v$version • HTTPS catalog registered",
                                rawConfigJson = sub.toString(),
                            ),
                        )
                    }
                } else {
                    val baseUrl = obj["baseUrl"]?.jsonPrimitive?.contentOrNull ?: sourceLocation
                    parsedSources.add(
                        EcosystemSourceEntity(
                            id = "eco_${ecosystemId}_${pkgName.hashCode()}_$idx",
                            ecosystemId = ecosystemId,
                            name = pkgName,
                            mediaTypesCsv = defaultMedia.joinToString(",") { it.name },
                            endpointUrl = baseUrl,
                            healthStatus = "DECLARATIVE_BRIDGE",
                            lastMessage = "$ecosystemId index.min.json v$version",
                            rawConfigJson = obj.toString(),
                        ),
                    )
                }
            }
            return EcosystemImportOutcome(
                ecosystemId = ecosystemId,
                sources = parsedSources,
                summary = "Parsed ${parsedSources.size} $ecosystemId source(s) from index.",
            )
        }

        private fun parseAidokuJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val sourcesList = when (element) {
                is JsonArray -> element
                is JsonObject -> {
                    if (element.containsKey("info")) {
                        JsonArray(listOf(element["info"]!!))
                    } else {
                        element["sources"]?.jsonArray ?: JsonArray(listOf(element))
                    }
                }
                else -> JsonArray(emptyList())
            }
            val out = sourcesList.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "aidoku_$idx"
                val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: id
                val baseUrl = obj["baseURL"]?.jsonPrimitive?.contentOrNull
                    ?: obj["url"]?.jsonPrimitive?.contentOrNull
                    ?: sourceLocation
                val version = obj["version"]?.jsonPrimitive?.contentOrNull ?: "1"
                EcosystemSourceEntity(
                    id = "eco_aidoku_$id",
                    ecosystemId = "aidoku",
                    name = "$name (v$version)",
                    mediaTypesCsv = MediaType.MANGA.name,
                    endpointUrl = baseUrl,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "Aidoku manifest parsed (bridge WASM via Sumidoku server for full extraction)",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome("aidoku", out, summary = "Parsed ${out.size} Aidoku source(s).")
        }

        private fun parsePaperbackVersioningJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val obj = element as? JsonObject
            val arr = obj?.get("sources") as? JsonArray ?: (element as? JsonArray ?: JsonArray(emptyList()))
            val out = arr.mapIndexedNotNull { idx, el ->
                val src = el as? JsonObject ?: return@mapIndexedNotNull null
                val id = src["id"]?.jsonPrimitive?.contentOrNull ?: "pb_$idx"
                val name = src["name"]?.jsonPrimitive?.contentOrNull ?: id
                val baseUrl = src["websiteBaseURL"]?.jsonPrimitive?.contentOrNull
                    ?: src["baseUrl"]?.jsonPrimitive?.contentOrNull
                    ?: sourceLocation
                val version = src["version"]?.jsonPrimitive?.contentOrNull ?: "1.0"
                EcosystemSourceEntity(
                    id = "eco_paperback_$id",
                    ecosystemId = "paperback",
                    name = "$name (v$version)",
                    mediaTypesCsv = MediaType.MANGA.name,
                    endpointUrl = baseUrl,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "Paperback versioning.json catalog parsed",
                    rawConfigJson = src.toString(),
                )
            }
            return EcosystemImportOutcome("paperback", out, summary = "Parsed ${out.size} Paperback source(s).")
        }

        private fun parseMangayomiOrUnifiedJson(
            ecosystemId: String,
            element: JsonElement,
            sourceLocation: String,
        ): EcosystemImportOutcome {
            val arr = when (element) {
                is JsonArray -> element
                is JsonObject -> element["sources"]?.jsonArray ?: element["extensions"]?.jsonArray ?: JsonArray(listOf(element))
                else -> JsonArray(emptyList())
            }
            val out = arr.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: "Source ${idx + 1}"
                val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "${ecosystemId}_${name.hashCode()}_$idx"
                val itemType = obj["itemType"]?.jsonPrimitive?.intOrNull
                val mediaType = when (itemType) {
                    1 -> MediaType.ANIME
                    2 -> MediaType.NOVEL
                    else -> MediaType.MANGA
                }
                val baseUrl = obj["baseUrl"]?.jsonPrimitive?.contentOrNull
                    ?: obj["apiUrl"]?.jsonPrimitive?.contentOrNull
                    ?: sourceLocation
                val lang = obj["lang"]?.jsonPrimitive?.contentOrNull ?: "all"
                val version = obj["version"]?.jsonPrimitive?.contentOrNull ?: "1.0"
                EcosystemSourceEntity(
                    id = "eco_${ecosystemId}_$id",
                    ecosystemId = ecosystemId,
                    name = "$name ($lang)",
                    mediaTypesCsv = mediaType.name,
                    endpointUrl = baseUrl,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "$ecosystemId index v$version (${mediaType.name})",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome(ecosystemId, out, summary = "Parsed ${out.size} $ecosystemId source(s).")
        }

        private fun parseLnReaderOrIReaderJson(
            ecosystemId: String,
            element: JsonElement,
            sourceLocation: String,
        ): EcosystemImportOutcome {
            val arr = when (element) {
                is JsonArray -> element
                is JsonObject -> element["plugins"]?.jsonArray ?: element["sources"]?.jsonArray ?: JsonArray(listOf(element))
                else -> JsonArray(emptyList())
            }
            val out = arr.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "${ecosystemId}_$idx"
                val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: id
                val site = obj["site"]?.jsonPrimitive?.contentOrNull
                    ?: obj["url"]?.jsonPrimitive?.contentOrNull
                    ?: sourceLocation
                val lang = obj["lang"]?.jsonPrimitive?.contentOrNull ?: "en"
                val version = obj["version"]?.jsonPrimitive?.contentOrNull ?: "1.0"
                EcosystemSourceEntity(
                    id = "eco_${ecosystemId}_$id",
                    ecosystemId = ecosystemId,
                    name = "$name ($lang)",
                    mediaTypesCsv = MediaType.NOVEL.name,
                    endpointUrl = site,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "$ecosystemId plugin index v$version",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome(ecosystemId, out, summary = "Parsed ${out.size} $ecosystemId novel plugin(s).")
        }

        private fun parseShosetsuIndexJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val obj = element as? JsonObject
            val scripts = obj?.get("scripts") as? JsonArray ?: (element as? JsonArray ?: JsonArray(emptyList()))
            val out = scripts.mapIndexedNotNull { idx, el ->
                val sc = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = sc["name"]?.jsonPrimitive?.contentOrNull ?: "Shosetsu Script ${idx + 1}"
                val id = sc["id"]?.jsonPrimitive?.contentOrNull ?: "${name.hashCode()}_$idx"
                val lang = sc["lang"]?.jsonPrimitive?.contentOrNull ?: "en"
                val ver = sc["ver"]?.jsonPrimitive?.contentOrNull ?: sc["version"]?.jsonPrimitive?.contentOrNull ?: "1.0"
                EcosystemSourceEntity(
                    id = "eco_shosetsu_$id",
                    ecosystemId = "shosetsu",
                    name = "$name ($lang)",
                    mediaTypesCsv = MediaType.NOVEL.name,
                    endpointUrl = sourceLocation,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "Shosetsu index.json script v$ver",
                    rawConfigJson = sc.toString(),
                )
            }
            return EcosystemImportOutcome("shosetsu", out, summary = "Parsed ${out.size} Shosetsu script(s).")
        }

        private fun parseCloudStreamJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val arr = when (element) {
                is JsonArray -> element
                is JsonObject -> {
                    val lists = element["pluginLists"]?.jsonArray
                    if (lists != null) {
                        val repoName = element["name"]?.jsonPrimitive?.contentOrNull ?: "CloudStream Repo"
                        return EcosystemImportOutcome(
                            ecosystemId = "cloudstream",
                            sources = listOf(
                                EcosystemSourceEntity(
                                    id = "eco_cloudstream_repo_${sourceLocation.hashCode()}",
                                    ecosystemId = "cloudstream",
                                    name = repoName,
                                    mediaTypesCsv = MediaType.ANIME.name,
                                    endpointUrl = sourceLocation,
                                    healthStatus = "DECLARATIVE_BRIDGE",
                                    lastMessage = "CloudStream repo.json (${lists.size} pluginLists)",
                                    rawConfigJson = element.toString(),
                                ),
                            ),
                            summary = "Parsed CloudStream repo.json ($repoName).",
                        )
                    }
                    element["plugins"]?.jsonArray ?: JsonArray(listOf(element))
                }
                else -> JsonArray(emptyList())
            }
            val out = arr.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = obj["name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["internalName"]?.jsonPrimitive?.contentOrNull
                    ?: "CloudStream Plugin ${idx + 1}"
                val lang = obj["language"]?.jsonPrimitive?.contentOrNull ?: "en"
                val ver = obj["version"]?.jsonPrimitive?.contentOrNull ?: "1"
                val url = obj["url"]?.jsonPrimitive?.contentOrNull ?: sourceLocation
                EcosystemSourceEntity(
                    id = "eco_cloudstream_${name.hashCode()}_$idx",
                    ecosystemId = "cloudstream",
                    name = "$name ($lang)",
                    mediaTypesCsv = MediaType.ANIME.name,
                    endpointUrl = url,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "CloudStream plugins.json v$ver",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome("cloudstream", out, summary = "Parsed ${out.size} CloudStream plugin(s).")
        }

        private fun parseTvBoxJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val obj = element as? JsonObject ?: error("TVBox config must be a JSON object.")
            val sources = mutableListOf<EcosystemSourceEntity>()
            val mediaItems = mutableListOf<MediaItemEntity>()
            val chapters = mutableListOf<ChapterEntity>()

            val sites = obj["sites"] as? JsonArray ?: JsonArray(emptyList())
            sites.forEachIndexed { idx, el ->
                val site = el as? JsonObject ?: return@forEachIndexed
                val name = site["name"]?.jsonPrimitive?.contentOrNull ?: "TVBox Site ${idx + 1}"
                val key = site["key"]?.jsonPrimitive?.contentOrNull ?: "site_$idx"
                val api = site["api"]?.jsonPrimitive?.contentOrNull ?: sourceLocation
                sources.add(
                    EcosystemSourceEntity(
                        id = "eco_tvbox_site_${key.hashCode()}_$idx",
                        ecosystemId = "tvbox",
                        name = "TVBox Site: $name",
                        mediaTypesCsv = MediaType.ANIME.name,
                        endpointUrl = api,
                        healthStatus = "DECLARATIVE_BRIDGE",
                        lastMessage = "TVBox site descriptor ($key)",
                        rawConfigJson = site.toString(),
                    ),
                )
            }

            val lives = obj["lives"] as? JsonArray ?: JsonArray(emptyList())
            lives.forEachIndexed { groupIdx, el ->
                val live = el as? JsonObject ?: return@forEachIndexed
                val groupName = live["name"]?.jsonPrimitive?.contentOrNull ?: "Live Channel Group ${groupIdx + 1}"
                val liveUrl = live["url"]?.jsonPrimitive?.contentOrNull.orEmpty()
                if (liveUrl.startsWith("https://") &&
                    (liveUrl.contains(".m3u8", true) || liveUrl.contains(".mp4", true))
                ) {
                    val mId = "tvbox_live_${groupIdx}_${groupName.hashCode()}"
                    mediaItems.add(
                        MediaItemEntity(
                            id = mId,
                            title = groupName,
                            author = "TVBox Live Stream",
                            synopsis = "Direct stream imported from TVBox box.json lives.",
                            mediaType = MediaType.ANIME,
                            sourceId = "source_tvbox",
                            sourceName = "TVBox",
                            coverUrl = "",
                            externalUrl = liveUrl,
                        ),
                    )
                    chapters.add(
                        ChapterEntity(
                            id = "${mId}_ep_1",
                            mediaId = mId,
                            chapterNumber = 1f,
                            title = "$groupName Stream",
                            videoStreamUrl = liveUrl,
                        ),
                    )
                }
                val channels = live["channels"] as? JsonArray ?: JsonArray(emptyList())
                channels.forEachIndexed { chIdx, chEl ->
                    val chObj = chEl as? JsonObject ?: return@forEachIndexed
                    val chName = chObj["name"]?.jsonPrimitive?.contentOrNull ?: "Channel ${chIdx + 1}"
                    val urlsArr = (chObj["urls"] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull?.trim() }
                        ?.filter { it.startsWith("https://") }
                        .orEmpty()
                    val streamUrl = urlsArr.firstOrNull().orEmpty()
                    if (streamUrl.isNotBlank()) {
                        val candidates = urlsArr.mapIndexed { uIdx, u ->
                            com.akari.reader.core.model.StreamCandidate(
                                label = "Source ${uIdx + 1}",
                                url = u,
                                quality = if (u.contains("1080")) {
                                    "1080p"
                                } else if (u.contains("720")) {
                                    "720p"
                                } else {
                                    "Auto"
                                },
                                isHls = u.contains(".m3u8", ignoreCase = true),
                            )
                        }
                        val mId = "tvbox_ch_${groupIdx}_${chIdx}_${chName.hashCode()}"
                        mediaItems.add(
                            MediaItemEntity(
                                id = mId,
                                title = "$groupName • $chName",
                                author = "TVBox Channel",
                                synopsis = "Playable stream extracted from TVBox lives[].channels[] (${candidates.size} mirror(s)).",
                                mediaType = MediaType.ANIME,
                                sourceId = "source_tvbox",
                                sourceName = "TVBox",
                                coverUrl = "",
                                externalUrl = streamUrl,
                            ),
                        )
                        chapters.add(
                            ChapterEntity(
                                id = "${mId}_ep_1",
                                mediaId = mId,
                                chapterNumber = 1f,
                                title = chName,
                                videoStreamUrl = streamUrl,
                                streamCandidatesJson = encodeStreamCandidates(candidates),
                            ),
                        )
                    }
                }
            }

            if (sources.isEmpty() && mediaItems.isEmpty()) {
                sources.add(
                    EcosystemSourceEntity(
                        id = "eco_tvbox_${sourceLocation.hashCode()}",
                        ecosystemId = "tvbox",
                        name = "TVBox Config",
                        mediaTypesCsv = MediaType.ANIME.name,
                        endpointUrl = sourceLocation,
                        healthStatus = "DECLARATIVE_BRIDGE",
                        lastMessage = "TVBox configuration parsed",
                        rawConfigJson = obj.toString(),
                    ),
                )
            }

            return EcosystemImportOutcome(
                ecosystemId = "tvbox",
                sources = sources,
                mediaItems = mediaItems,
                chapters = chapters,
                summary = "TVBox parsed: ${sources.size} sites, ${mediaItems.size} live channels ready in Media3.",
            )
        }

        private fun parseLegadoBookSourceJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val arr = when (element) {
                is JsonArray -> element
                is JsonObject -> JsonArray(listOf(element))
                else -> JsonArray(emptyList())
            }
            val out = arr.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = obj["bookSourceName"]?.jsonPrimitive?.contentOrNull
                    ?: obj["name"]?.jsonPrimitive?.contentOrNull
                    ?: "Legado Source ${idx + 1}"
                val url = obj["bookSourceUrl"]?.jsonPrimitive?.contentOrNull
                    ?: obj["url"]?.jsonPrimitive?.contentOrNull
                    ?: sourceLocation
                val hasSearch = !obj["searchUrl"]?.jsonPrimitive?.contentOrNull.isNullOrBlank()
                EcosystemSourceEntity(
                    id = "eco_legado_${url.hashCode()}_$idx",
                    ecosystemId = "legado",
                    name = name,
                    mediaTypesCsv = MediaType.NOVEL.name,
                    endpointUrl = url,
                    healthStatus = if (hasSearch && url.startsWith("https://")) "HEALTHY" else "DECLARATIVE_BRIDGE",
                    lastMessage = if (hasSearch) "Legado BookSource ready for live HTTPS search" else "Legado BookSource metadata imported",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome("legado", out, summary = "Parsed ${out.size} Legado BookSource(s).")
        }

        private fun parseSoraModuleJson(element: JsonElement, sourceLocation: String): EcosystemImportOutcome {
            val arr = when (element) {
                is JsonArray -> element
                is JsonObject -> JsonArray(listOf(element))
                else -> JsonArray(emptyList())
            }
            val out = arr.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = obj["sourceName"]?.jsonPrimitive?.contentOrNull
                    ?: obj["name"]?.jsonPrimitive?.contentOrNull
                    ?: "Sora Module ${idx + 1}"
                val url = obj["baseUrl"]?.jsonPrimitive?.contentOrNull
                    ?: obj["searchBaseUrl"]?.jsonPrimitive?.contentOrNull
                    ?: sourceLocation
                val typeStr = obj["type"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                val mediaType = if (typeStr.contains("manga")) MediaType.MANGA else MediaType.ANIME
                EcosystemSourceEntity(
                    id = "eco_sora_${name.hashCode()}_$idx",
                    ecosystemId = "sora",
                    name = name,
                    mediaTypesCsv = mediaType.name,
                    endpointUrl = url,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "Sora module.json imported",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome("sora", out, summary = "Parsed ${out.size} Sora module(s).")
        }

        private fun parseGenericSourceCatalog(
            ecosystemId: String,
            element: JsonElement,
            sourceLocation: String,
        ): EcosystemImportOutcome {
            val descriptor = EcosystemRegistry.findById(ecosystemId)
            val arr = when (element) {
                is JsonArray -> element
                is JsonObject -> element["sources"]?.jsonArray
                    ?: element["plugins"]?.jsonArray
                    ?: element["extensions"]?.jsonArray
                    ?: element["websites"]?.jsonArray
                    ?: element["parsers"]?.jsonArray
                    ?: JsonArray(listOf(element))
                else -> JsonArray(emptyList())
            }
            val out = arr.mapIndexedNotNull { idx, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = obj["name"]?.jsonPrimitive?.contentOrNull
                    ?: obj["title"]?.jsonPrimitive?.contentOrNull
                    ?: obj["label"]?.jsonPrimitive?.contentOrNull
                    ?: obj["id"]?.jsonPrimitive?.contentOrNull
                    ?: "${descriptor?.name ?: ecosystemId} #${idx + 1}"
                val url = obj["baseUrl"]?.jsonPrimitive?.contentOrNull
                    ?: obj["url"]?.jsonPrimitive?.contentOrNull
                    ?: obj["domain"]?.jsonPrimitive?.contentOrNull?.let { if (it.startsWith("http")) it else "https://$it" }
                    ?: sourceLocation
                val mediaCsv = descriptor?.mediaTypes?.joinToString(",") { it.name } ?: MediaType.MANGA.name
                EcosystemSourceEntity(
                    id = "eco_${ecosystemId}_${name.hashCode()}_$idx",
                    ecosystemId = ecosystemId,
                    name = name,
                    mediaTypesCsv = mediaCsv,
                    endpointUrl = url,
                    healthStatus = "DECLARATIVE_BRIDGE",
                    lastMessage = "${descriptor?.name ?: ecosystemId} catalog descriptor imported",
                    rawConfigJson = obj.toString(),
                )
            }
            return EcosystemImportOutcome(ecosystemId, out, summary = "Parsed ${out.size} ${descriptor?.name ?: ecosystemId} descriptor(s).")
        }

        private fun parseImmersionPayload(ecosystemId: String, raw: String): EcosystemImportOutcome {
            val arr = json.parseToJsonElement(raw).let { el ->
                when (el) {
                    is JsonArray -> el
                    is JsonObject -> el["entries"]?.jsonArray ?: el["cards"]?.jsonArray ?: JsonArray(listOf(el))
                    else -> JsonArray(emptyList())
                }
            }
            val glossary = arr.mapNotNull { el ->
                val obj = el as? JsonObject ?: return@mapNotNull null
                val src = obj["expression"]?.jsonPrimitive?.contentOrNull
                    ?: obj["sourceTerm"]?.jsonPrimitive?.contentOrNull
                    ?: obj["term"]?.jsonPrimitive?.contentOrNull
                    ?: return@mapNotNull null
                val dst = obj["meaning"]?.jsonPrimitive?.contentOrNull
                    ?: obj["targetTerm"]?.jsonPrimitive?.contentOrNull
                    ?: obj["reading"]?.jsonPrimitive?.contentOrNull
                    ?: return@mapNotNull null
                GlossaryEntryEntity(
                    sourceTerm = src,
                    targetTerm = dst,
                    targetLanguage = obj["targetLanguage"]?.jsonPrimitive?.contentOrNull ?: "en",
                    notes = obj["notes"]?.jsonPrimitive?.contentOrNull ?: "Imported from $ecosystemId",
                )
            }
            val src = EcosystemSourceEntity(
                id = "eco_${ecosystemId}_immersion",
                ecosystemId = ecosystemId,
                name = "${ecosystemId.replaceFirstChar { it.uppercase() }} Immersion Glossary",
                mediaTypesCsv = "${MediaType.MANGA.name},${MediaType.NOVEL.name}",
                endpointUrl = "https://akari.local/$ecosystemId",
                healthStatus = "HEALTHY",
                lastMessage = "${glossary.size} vocabulary terms imported into AKARI Glossary",
            )
            return EcosystemImportOutcome(
                ecosystemId = ecosystemId,
                sources = listOf(src),
                importedGlossary = glossary,
                summary = "Imported ${glossary.size} immersion terms into AKARI Glossary.",
            )
        }

        private fun parseM3uPlaylist(
            ecosystemId: String,
            content: String,
            sourceLocation: String,
        ): Pair<List<MediaItemEntity>, List<ChapterEntity>> {
            val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val items = mutableListOf<MediaItemEntity>()
            val chapters = mutableListOf<ChapterEntity>()
            var pendingName = "Stream"
            var index = 0
            for (line in lines) {
                if (line.startsWith("#EXTINF", ignoreCase = true)) {
                    pendingName = line.substringAfterLast(",").trim().ifBlank { "Channel ${index + 1}" }
                } else if (!line.startsWith("#") && line.startsWith("https://")) {
                    index++
                    val mId = "${ecosystemId}_m3u_${index}_${pendingName.hashCode()}"
                    items.add(
                        MediaItemEntity(
                            id = mId,
                            title = pendingName,
                            author = "M3U Stream",
                            synopsis = "Imported live stream from $sourceLocation",
                            mediaType = MediaType.ANIME,
                            sourceId = "source_tvbox",
                            sourceName = "TVBox M3U",
                            coverUrl = "",
                            externalUrl = line,
                        ),
                    )
                    chapters.add(
                        ChapterEntity(
                            id = "${mId}_ep_1",
                            mediaId = mId,
                            chapterNumber = 1f,
                            title = pendingName,
                            videoStreamUrl = line,
                        ),
                    )
                }
            }
            return items to chapters
        }

        fun parseOpdsFeed(
            ecosystemId: String,
            sourceId: String,
            sourceName: String,
            xml: String,
            baseUrl: String,
        ): List<MediaItemEntity> {
            val entries = Regex("(?is)<entry>(.*?)</entry>").findAll(xml).toList()
            return entries.mapIndexed { idx, match ->
                val block = match.groupValues[1]
                val title = Regex("(?is)<title[^>]*>(.*?)</title>").find(block)?.groupValues?.getOrNull(1)
                    ?.let(NovelParser::decodeHtmlEntities)?.trim() ?: "OPDS Item ${idx + 1}"
                val author = Regex("(?is)<author[^>]*>.*?<name[^>]*>(.*?)</name>.*?</author>").find(block)
                    ?.groupValues?.getOrNull(1)?.let(NovelParser::decodeHtmlEntities)?.trim() ?: sourceName
                val summary = Regex("(?is)<(?:summary|content)[^>]*>(.*?)</(?:summary|content)>").find(block)
                    ?.groupValues?.getOrNull(1)?.replace(Regex("<[^>]+>"), " ")
                    ?.let(NovelParser::decodeHtmlEntities)?.trim()?.take(360)
                    ?: "Discovered via OPDS ($sourceName)."
                val coverHref = Regex("""(?is)<link[^>]*rel\s*=\s*["']http://opds-spec\.org/image[^"']*["'][^>]*href\s*=\s*["']([^"']+)["']""")
                    .find(block)?.groupValues?.getOrNull(1).orEmpty()
                val acqHref = Regex("""(?is)<link[^>]*rel\s*=\s*["']http://opds-spec\.org/acquisition[^"']*["'][^>]*href\s*=\s*["']([^"']+)["']""")
                    .find(block)?.groupValues?.getOrNull(1).orEmpty()
                val resolvedCover = if (coverHref.startsWith("/")) "${baseUrl.trimEnd('/')}$coverHref" else coverHref
                val resolvedAcq = when {
                    acqHref.startsWith("/") -> "${baseUrl.trimEnd('/')}$acqHref"
                    acqHref.isNotBlank() -> acqHref
                    else -> baseUrl
                }
                val isNovel = block.contains("epub", ignoreCase = true) || block.contains("text/plain", ignoreCase = true) || ecosystemId == "moku"
                MediaItemEntity(
                    id = "${ecosystemId}_opds_${idx}_${title.hashCode()}",
                    title = title,
                    author = author,
                    synopsis = summary,
                    mediaType = if (isNovel) MediaType.NOVEL else MediaType.MANGA,
                    sourceId = sourceId,
                    sourceName = sourceName,
                    coverUrl = resolvedCover,
                    externalUrl = resolvedAcq,
                )
            }
        }
    }
}
