package com.akari.reader.core.ecosystem

import android.content.Context
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.PreservedRepoArtifactEntity
import com.akari.reader.data.local.UniversalExtensionEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

data class UniversalRepoImportResult(
    val repoUrl: String,
    val formatKind: RepoFormatKind,
    val detectedEcosystemId: String,
    val schemaId: String? = null,
    val extensions: List<UniversalExtensionEntity>,
    val statusMessage: String,
    val preservedArtifactPath: String? = null,
)

class UniversalExtensionManager(
    private val context: Context,
    private val dao: AkariDao,
    private val dependencyResolver: DependencyResolver,
    private val runtimeManager: UniversalRuntimeManager,
    private val bridgeClient: EcosystemBridgeClient,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    val universalExtensions: Flow<List<UniversalExtensionEntity>> = dao.observeUniversalExtensions()
    val preservedRepoArtifacts: Flow<List<PreservedRepoArtifactEntity>> = dao.observePreservedRepoArtifacts()

    fun observeExtension(id: String): Flow<UniversalExtensionEntity?> = dao.observeUniversalExtensionById(id)
    fun observeDependencies(extensionId: String) = dao.observeDependenciesForExtension(extensionId)

    suspend fun inspectAndImportRepository(
        rawUrl: String,
        preferredEcosystemId: String? = null,
    ): Result<UniversalRepoImportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = rawUrl.trim().trimEnd('/')
            if (cleanUrl.isBlank()) error("Repository URL cannot be empty.")

            val allowLocal = (preferredEcosystemId != null && EcosystemBridgeClient.isLiveServerEcosystem(preferredEcosystemId)) ||
                cleanUrl.lowercase().let {
                    it.startsWith("http://localhost") ||
                        it.startsWith("http://127.0.0.1") ||
                        it.startsWith("http://10.0.2.2")
                }
            EcosystemBridgeClient.validateEndpointUrl(cleanUrl, allowLocalHttp = allowLocal)

            // Special handling for direct Suwayomi GraphQL server URLs
            if (preferredEcosystemId == "suwayomi" || (cleanUrl.endsWith("/api/graphql") || cleanUrl.contains(":4567"))) {
                val suwOutcome = bridgeClient.importFromUrl("suwayomi", cleanUrl)
                if (suwOutcome.isSuccess) {
                    val outcome = suwOutcome.getOrThrow()
                    val entities = outcome.sources.map { src ->
                        UniversalExtensionEntity(
                            id = "uext_${src.id}",
                            name = src.name,
                            ecosystemId = "suwayomi",
                            repoUrl = cleanUrl,
                            version = "1.0.0",
                            availableVersion = "1.0.0",
                            endpointUrl = src.endpointUrl,
                            runtimeKind = RuntimeKind.LIVE_SERVER_BRIDGE.name,
                            formatType = RepoFormatKind.JSON_MANIFEST.name,
                            minSdk = 30,
                            lifecycleState = ExtensionLifecycleState.DISCOVERED.name,
                            verifiedExecutable = false,
                            compatibilityNote = "Live Suwayomi GraphQL server detected.",
                            rawPayloadJson = src.rawConfigJson,
                        )
                    }
                    dao.upsertUniversalExtensions(entities)
                    dao.upsertEcosystemSources(outcome.sources)
                    return@runCatching UniversalRepoImportResult(
                        repoUrl = cleanUrl,
                        formatKind = RepoFormatKind.JSON_MANIFEST,
                        detectedEcosystemId = "suwayomi",
                        extensions = entities,
                        statusMessage = outcome.summary,
                    )
                }
            }

            val req = Request.Builder()
                .url(cleanUrl)
                .header("User-Agent", "AKARI-Android/1.0")
                .build()

            val (bytes, contentType, schemaHeader) = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code} fetching repository.")
                val b = resp.body?.bytes() ?: ByteArray(0)
                val ct = resp.header("Content-Type").orEmpty()
                val sh = resp.header("X-Proto-Schema") ?: resp.header("X-Akari-Schema")
                Triple(b, ct, sh)
            }

            ingestRawRepositoryBytes(
                repoUrl = cleanUrl,
                bytes = bytes,
                contentType = contentType,
                declaredSchemaHeader = schemaHeader,
                preferredEcosystemId = preferredEcosystemId,
            )
        }
    }

    suspend fun ingestRawRepositoryBytes(
        repoUrl: String,
        bytes: ByteArray,
        contentType: String = "",
        declaredSchemaHeader: String? = null,
        preferredEcosystemId: String? = null,
    ): UniversalRepoImportResult = withContext(Dispatchers.IO) {
        val detectedFormat = detectRepositoryFormat(repoUrl, contentType, bytes)

        if (detectedFormat == RepoFormatKind.PROTOBUF_VERIFIED ||
            repoUrl.substringBefore("?").endsWith(".pb", ignoreCase = true) ||
            contentType.contains("protobuf", ignoreCase = true)
        ) {
            val pbResult = ProtobufRepoParser.parseStrict(bytes, declaredSchemaHeader)
            if (!pbResult.isSupported) {
                val rawFile = preserveRawArtifact(repoUrl, bytes, contentType, pbResult.statusBanner)
                return@withContext UniversalRepoImportResult(
                    repoUrl = repoUrl,
                    formatKind = RepoFormatKind.PROTOBUF_SCHEMA_MISSING,
                    detectedEcosystemId = preferredEcosystemId ?: "unknown",
                    extensions = emptyList(),
                    statusMessage = pbResult.statusBanner,
                    preservedArtifactPath = rawFile.absolutePath,
                )
            }

            val entities = pbResult.entries.map { entry ->
                val runtime = inferRuntimeFromProtobufEntry(entry)
                val deps = buildDefaultDependencies(entry.id, entry.ecosystemId, entry.packageUrl, entry.sha256, entry.version)
                UniversalExtensionEntity(
                    id = entry.id,
                    name = entry.name,
                    ecosystemId = entry.ecosystemId,
                    repoUrl = repoUrl,
                    version = entry.version,
                    availableVersion = entry.version,
                    packageUrl = entry.packageUrl,
                    endpointUrl = entry.endpointUrl.ifBlank { entry.packageUrl },
                    runtimeKind = runtime.name,
                    formatType = RepoFormatKind.PROTOBUF_VERIFIED.name,
                    requiredAbisCsv = entry.abis.joinToString(","),
                    minSdk = entry.minSdk.coerceAtLeast(30),
                    lifecycleState = ExtensionLifecycleState.DISCOVERED.name,
                    verifiedExecutable = false,
                    dependenciesJson = json.encodeToString(deps),
                )
            }
            dao.upsertUniversalExtensions(entities)
            return@withContext UniversalRepoImportResult(
                repoUrl = repoUrl,
                formatKind = RepoFormatKind.PROTOBUF_VERIFIED,
                detectedEcosystemId = pbResult.entries.firstOrNull()?.ecosystemId ?: (preferredEcosystemId ?: "mihon"),
                schemaId = pbResult.schemaId,
                extensions = entities,
                statusMessage = pbResult.statusBanner,
            )
        }

        val text = bytes.decodeToString().trim()
        if (text.isBlank()) error("Repository response was empty.")

        if (detectedFormat == RepoFormatKind.UNKNOWN) {
            val rawFile = preserveRawArtifact(repoUrl, bytes, contentType, "Unsupported repository format")
            return@withContext UniversalRepoImportResult(
                repoUrl = repoUrl,
                formatKind = RepoFormatKind.UNKNOWN,
                detectedEcosystemId = preferredEcosystemId ?: "unknown",
                extensions = emptyList(),
                statusMessage = "Unsupported repository format.",
                preservedArtifactPath = rawFile.absolutePath,
            )
        }

        val ecosystemId = preferredEcosystemId ?: detectEcosystemFromPayload(text, repoUrl)
        val entities = when (detectedFormat) {
            RepoFormatKind.OPDS_XML, RepoFormatKind.M3U_PLAYLIST -> {
                val outcome = EcosystemBridgeClient.parseEcosystemPayload(ecosystemId, text, repoUrl)
                outcome.sources.map { src ->
                    UniversalExtensionEntity(
                        id = "uext_${src.id}",
                        name = src.name,
                        ecosystemId = ecosystemId,
                        repoUrl = repoUrl,
                        version = "1.0.0",
                        availableVersion = "1.0.0",
                        endpointUrl = src.endpointUrl,
                        runtimeKind = RuntimeKind.DECLARATIVE_RULE.name,
                        formatType = detectedFormat.name,
                        minSdk = 30,
                        lifecycleState = ExtensionLifecycleState.DISCOVERED.name,
                        verifiedExecutable = false,
                        rawPayloadJson = text,
                    )
                }
            }
            else -> extractExtensionsFromJsonPayload(ecosystemId, text, repoUrl)
        }

        if (entities.isEmpty()) {
            error("No extension entries were found in the repository payload.")
        }

        dao.upsertUniversalExtensions(entities)
        UniversalRepoImportResult(
            repoUrl = repoUrl,
            formatKind = detectedFormat,
            detectedEcosystemId = ecosystemId,
            extensions = entities,
            statusMessage = "Loaded ${entities.size} extension(s) from $ecosystemId repository.",
        )
    }

    fun detectRepositoryFormat(repoUrl: String, contentType: String, bytes: ByteArray): RepoFormatKind {
        val cleanUrl = repoUrl.substringBefore("?").lowercase()
        val lowerCt = contentType.lowercase()

        if (cleanUrl.endsWith(".pb") || lowerCt.contains("protobuf") || lowerCt.contains("x-protobuf")) {
            return RepoFormatKind.PROTOBUF_VERIFIED
        }

        val trimmedHead = bytes.take(128).toByteArray().decodeToString().trimStart()
        return when {
            trimmedHead.startsWith("{") || trimmedHead.startsWith("[") ||
                cleanUrl.endsWith(".json") || lowerCt.contains("json") -> RepoFormatKind.JSON_MANIFEST
            trimmedHead.startsWith("#EXTM3U", ignoreCase = true) ||
                cleanUrl.endsWith(".m3u") || cleanUrl.endsWith(".m3u8") ||
                lowerCt.contains("mpegurl") -> RepoFormatKind.M3U_PLAYLIST
            trimmedHead.startsWith("<feed", ignoreCase = true) ||
                trimmedHead.startsWith("<?xml", ignoreCase = true) ||
                lowerCt.contains("atom+xml") || lowerCt.contains("xml") -> RepoFormatKind.OPDS_XML
            lowerCt.contains("octet-stream") || isLikelyBinary(bytes) -> RepoFormatKind.PROTOBUF_VERIFIED
            else -> RepoFormatKind.UNKNOWN
        }
    }

    fun detectEcosystemFromPayload(payload: String, sourceUrl: String): String {
        val trimmed = payload.trim()
        val lowerUrl = sourceUrl.lowercase()
        if (trimmed.startsWith("#EXTM3U", ignoreCase = true)) return "tvbox"
        if (trimmed.startsWith("<")) {
            return when {
                lowerUrl.contains("moku") || lowerUrl.contains("tsunagu") -> "moku"
                else -> "sumidoku"
            }
        }
        val element = runCatching { json.parseToJsonElement(trimmed) }.getOrNull()
        if (element is JsonObject) {
            val isCloudstreamPluginManifest = element.containsKey("plugins") && lowerUrl.contains("cloudstream")
            val isPaperbackSourceManifest = element.containsKey("sources") && lowerUrl.contains("paperback")
            return when {
                element.containsKey("pluginLists") || isCloudstreamPluginManifest -> "cloudstream"
                element.containsKey("sites") || element.containsKey("lives") -> "tvbox"
                element.containsKey("bookSourceName") || element.containsKey("bookSourceUrl") -> "legado"
                element.containsKey("websiteBaseURL") || isPaperbackSourceManifest -> "paperback"
                element.containsKey("scripts") && element.containsKey("libraries") -> "shosetsu"
                element.containsKey("plugins") -> if (lowerUrl.contains("ireader")) "ireader" else "lnreader"
                element.containsKey("sourceName") -> "sora"
                else -> detectEcosystemFromUrlOrFallback(lowerUrl)
            }
        }
        if (element is JsonArray) {
            val first = element.firstOrNull() as? JsonObject
            if (first != null) {
                return when {
                    first.containsKey("bookSourceName") -> "legado"
                    first.containsKey("itemType") -> when {
                        lowerUrl.contains("anymex") -> "anymex"
                        lowerUrl.contains("dartotsu") -> "dartotsu"
                        else -> "mangayomi"
                    }
                    first.containsKey("apk") -> when {
                        lowerUrl.contains("aniyomi") -> "aniyomi"
                        lowerUrl.contains("komikku") -> "komikku"
                        lowerUrl.contains("tachiyomi") -> "tachiyomi"
                        lowerUrl.contains("dantotsu") -> "dantotsu"
                        else -> "mihon"
                    }
                    first.containsKey("baseURL") || first.containsKey("wasm") -> "aidoku"
                    first.containsKey("internalName") -> "cloudstream"
                    first.containsKey("websiteBaseURL") -> "paperback"
                    first.containsKey("site") && first.containsKey("lang") -> "lnreader"
                    else -> detectEcosystemFromUrlOrFallback(lowerUrl)
                }
            }
        }
        return detectEcosystemFromUrlOrFallback(lowerUrl)
    }

    private fun detectEcosystemFromUrlOrFallback(lowerUrl: String): String {
        return EcosystemRegistry.all.firstOrNull { eco ->
            lowerUrl.contains(eco.id) || lowerUrl.contains(eco.name.lowercase())
        }?.id ?: "mihon"
    }

    private fun extractExtensionsFromJsonPayload(
        ecosystemId: String,
        rawJson: String,
        repoUrl: String,
    ): List<UniversalExtensionEntity> {
        val element = json.parseToJsonElement(rawJson)
        // Resolve CloudStream repo.json pluginLists automatically if reachable
        if (ecosystemId == "cloudstream" && element is JsonObject && element.containsKey("pluginLists")) {
            val urls = element["pluginLists"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty()
            val merged = mutableListOf<UniversalExtensionEntity>()
            urls.filter { EcosystemBridgeClient.isSafeHttpsUrl(it) }.take(3).forEach { listUrl ->
                runCatching {
                    val req = Request.Builder().url(listUrl).header("User-Agent", "AKARI-Android/1.0").build()
                    val subBody = httpClient.newCall(req).execute().use { r ->
                        if (r.isSuccessful) r.body?.string().orEmpty() else ""
                    }
                    if (subBody.isNotBlank()) {
                        merged += extractEntriesFromJsonElement(ecosystemId, json.parseToJsonElement(subBody), listUrl)
                    }
                }
            }
            if (merged.isNotEmpty()) return merged
        }
        return extractEntriesFromJsonElement(ecosystemId, element, repoUrl)
    }

    private fun extractEntriesFromJsonElement(
        ecosystemId: String,
        element: JsonElement,
        repoUrl: String,
    ): List<UniversalExtensionEntity> {
        val list: List<JsonObject> = when (element) {
            is JsonArray -> element.mapNotNull { it as? JsonObject }
            is JsonObject -> {
                val arr = element["sources"] as? JsonArray
                    ?: element["extensions"] as? JsonArray
                    ?: element["plugins"] as? JsonArray
                    ?: element["scripts"] as? JsonArray
                    ?: element["sites"] as? JsonArray
                arr?.mapNotNull { it as? JsonObject } ?: listOf(element)
            }
            else -> emptyList()
        }

        return list.mapIndexed { idx, obj ->
            val name = obj["name"]?.jsonPrimitive?.contentOrNull
                ?: obj["bookSourceName"]?.jsonPrimitive?.contentOrNull
                ?: obj["sourceName"]?.jsonPrimitive?.contentOrNull
                ?: obj["internalName"]?.jsonPrimitive?.contentOrNull
                ?: obj["title"]?.jsonPrimitive?.contentOrNull
                ?: "${ecosystemId.replaceFirstChar { it.uppercase() }} Extension ${idx + 1}"

            val pkgOrId = obj["pkg"]?.jsonPrimitive?.contentOrNull
                ?: obj["id"]?.jsonPrimitive?.contentOrNull
                ?: obj["key"]?.jsonPrimitive?.contentOrNull
                ?: "${name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_$idx"

            val extId = "uext_${ecosystemId}_${pkgOrId.take(48)}"
            val version = obj["version"]?.jsonPrimitive?.contentOrNull
                ?: obj["ver"]?.jsonPrimitive?.contentOrNull
                ?: "1.0.0"

            val packageUrl = obj["apk"]?.jsonPrimitive?.contentOrNull
                ?: obj["downloadUrl"]?.jsonPrimitive?.contentOrNull
                ?: obj["packageUrl"]?.jsonPrimitive?.contentOrNull
                ?: obj["url"]?.jsonPrimitive?.contentOrNull
                ?: ""

            val nestedBase = (obj["sources"] as? JsonArray)
                ?.firstOrNull()?.let { (it as? JsonObject)?.get("baseUrl")?.jsonPrimitive?.contentOrNull }

            val endpointUrl = obj["baseUrl"]?.jsonPrimitive?.contentOrNull
                ?: obj["baseURL"]?.jsonPrimitive?.contentOrNull
                ?: obj["websiteBaseURL"]?.jsonPrimitive?.contentOrNull
                ?: obj["bookSourceUrl"]?.jsonPrimitive?.contentOrNull
                ?: obj["site"]?.jsonPrimitive?.contentOrNull
                ?: obj["apiUrl"]?.jsonPrimitive?.contentOrNull
                ?: nestedBase
                ?: repoUrl

            val sha256 = obj["sha256"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val runtime = detectRuntimeRequirement(ecosystemId, obj, packageUrl)
            val abisRaw = obj["abis"]?.jsonPrimitive?.contentOrNull
                ?: (obj["abis"] as? JsonArray)?.mapNotNull { it.jsonPrimitive.contentOrNull }?.joinToString(",")
                ?: if (runtime == RuntimeKind.NATIVE_BINARY_UNSUPPORTED) "arm64-v8a" else ""
            val minSdk = obj["minSdk"]?.jsonPrimitive?.intOrNull?.coerceAtLeast(30) ?: 30
            val deps = parseDependenciesFromObject(obj, extId, ecosystemId, packageUrl, sha256, version)

            UniversalExtensionEntity(
                id = extId,
                name = name,
                ecosystemId = ecosystemId,
                repoUrl = repoUrl,
                version = version,
                availableVersion = version,
                packageUrl = packageUrl,
                endpointUrl = endpointUrl,
                runtimeKind = runtime.name,
                formatType = RepoFormatKind.JSON_MANIFEST.name,
                requiredAbisCsv = abisRaw,
                minSdk = minSdk,
                lifecycleState = ExtensionLifecycleState.DISCOVERED.name,
                verifiedExecutable = false,
                dependenciesJson = json.encodeToString(deps),
                rawPayloadJson = obj.toString(),
            )
        }
    }

    fun detectRuntimeRequirement(
        ecosystemId: String,
        obj: JsonObject,
        packageUrl: String,
    ): RuntimeKind {
        val explicit = obj["runtime"]?.jsonPrimitive?.contentOrNull
            ?: obj["runtimeType"]?.jsonPrimitive?.contentOrNull
        if (!explicit.isNullOrBlank()) {
            when (explicit.trim().lowercase()) {
                "ts", "typescript" -> return RuntimeKind.TYPESCRIPT
                "js", "javascript" -> return RuntimeKind.JAVASCRIPT
                "wasm", "aix" -> return RuntimeKind.WASM_INSPECTOR_BRIDGE
                "protobuf", "pb" -> return RuntimeKind.PROTOBUF_SCHEMA
                "declarative", "rule" -> return RuntimeKind.DECLARATIVE_RULE
                "server", "opds", "graphql" -> return RuntimeKind.LIVE_SERVER_BRIDGE
                "http", "api" -> return RuntimeKind.HTTP_API_BRIDGE
                "dart", "flutter" -> return RuntimeKind.DART_BRIDGE
                "lua" -> return RuntimeKind.LUA_BRIDGE
                "apk", "dex", "cs3", "native" -> return RuntimeKind.NATIVE_BINARY_UNSUPPORTED
            }
        }
        val scriptCode = obj["script"]?.jsonPrimitive?.contentOrNull.orEmpty()
        if (scriptCode.isNotBlank()) {
            val isTs = scriptCode.contains(": string") || scriptCode.contains(": number") ||
                scriptCode.contains("interface ") || scriptCode.contains(" as ")
            return if (isTs) RuntimeKind.TYPESCRIPT else RuntimeKind.JAVASCRIPT
        }
        val lowerPkg = packageUrl.lowercase()
        return when {
            lowerPkg.endsWith(".ts") -> RuntimeKind.TYPESCRIPT
            lowerPkg.endsWith(".js") -> RuntimeKind.JAVASCRIPT
            lowerPkg.endsWith(".wasm") || lowerPkg.endsWith(".aix") || ecosystemId == "aidoku" -> RuntimeKind.WASM_INSPECTOR_BRIDGE
            lowerPkg.endsWith(".apk") || lowerPkg.endsWith(".dex") || lowerPkg.endsWith(".cs3") -> RuntimeKind.NATIVE_BINARY_UNSUPPORTED
            lowerPkg.endsWith(".lua") || ecosystemId == "shosetsu" -> RuntimeKind.LUA_BRIDGE
            lowerPkg.endsWith(".dart") -> RuntimeKind.DART_BRIDGE
            ecosystemId in setOf("suwayomi", "sumidoku", "moku") -> RuntimeKind.LIVE_SERVER_BRIDGE
            ecosystemId in setOf("legado", "tvbox", "fushi", "manatan") -> RuntimeKind.DECLARATIVE_RULE
            ecosystemId == "cloudstream" && obj.containsKey("internalName") -> RuntimeKind.NATIVE_BINARY_UNSUPPORTED
            ecosystemId in setOf("mihon", "tachiyomi", "aniyomi", "komikku", "dantotsu") && obj.containsKey("apk") ->
                RuntimeKind.NATIVE_BINARY_UNSUPPORTED
            else -> RuntimeKind.HTTP_API_BRIDGE
        }
    }

    suspend fun checkCompatibility(extensionId: String): Result<CompatibilityReport> = withContext(Dispatchers.IO) {
        runCatching {
            val ext = dao.getUniversalExtensionById(extensionId) ?: error("Extension not found.")
            val runtime = runCatching { RuntimeKind.valueOf(ext.runtimeKind) }
                .getOrDefault(RuntimeKind.HTTP_API_BRIDGE)
            val reqAbis = ext.requiredAbisCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            val (platformOk, platformNote) = dependencyResolver.checkPlatformCompatibility(ext.minSdk, reqAbis)

            val runtimeSupported = when (runtime) {
                RuntimeKind.JAVASCRIPT,
                RuntimeKind.TYPESCRIPT,
                RuntimeKind.DECLARATIVE_RULE,
                RuntimeKind.HTTP_API_BRIDGE,
                RuntimeKind.LIVE_SERVER_BRIDGE,
                RuntimeKind.PROTOBUF_SCHEMA,
                -> true
                RuntimeKind.WASM_INSPECTOR_BRIDGE,
                RuntimeKind.DART_BRIDGE,
                RuntimeKind.LUA_BRIDGE,
                RuntimeKind.NATIVE_BINARY_UNSUPPORTED,
                -> false
            }

            val isCompatible = platformOk && runtimeSupported
            val reason = when {
                !platformOk -> platformNote
                !runtimeSupported -> when (runtime) {
                    RuntimeKind.WASM_INSPECTOR_BRIDGE -> "WASM/Aidoku requires Sumidoku bridge server (in-process WASM disabled)."
                    RuntimeKind.NATIVE_BINARY_UNSUPPORTED -> "APK/DEX/CS3 binary cannot run in-process per Android/Play security; use Suwayomi Server bridge."
                    else -> "${runtime.label} is not executed directly in-process."
                }
                else -> "$platformNote • ${runtime.label}"
            }

            val nextState = if (isCompatible) {
                if (ext.lifecycleState == ExtensionLifecycleState.VERIFIED_EXECUTABLE.name) {
                    ExtensionLifecycleState.VERIFIED_EXECUTABLE.name
                } else {
                    ExtensionLifecycleState.COMPATIBILITY_CHECKED.name
                }
            } else {
                ExtensionLifecycleState.UNSUPPORTED.name
            }

            dao.upsertUniversalExtension(
                ext.copy(
                    lifecycleState = nextState,
                    compatibilityNote = reason,
                    verifiedExecutable = if (!isCompatible) false else ext.verifiedExecutable,
                    updatedAt = System.currentTimeMillis(),
                ),
            )

            CompatibilityReport(
                extensionId = ext.id,
                isCompatible = isCompatible,
                runtimeKind = runtime,
                deviceAbis = android.os.Build.SUPPORTED_ABIS?.toList().orEmpty(),
                requiredAbis = reqAbis,
                minSdkRequired = ext.minSdk,
                deviceSdk = android.os.Build.VERSION.SDK_INT.takeIf { it > 0 } ?: 30,
                canExecuteInProcess = runtimeSupported,
                requiresCompanionServer = !runtimeSupported &&
                    (runtime == RuntimeKind.WASM_INSPECTOR_BRIDGE || runtime == RuntimeKind.NATIVE_BINARY_UNSUPPORTED),
                reason = reason,
            )
        }
    }

    suspend fun installAndVerifyExtension(
        extensionId: String,
        onProgress: (InstallProgressUpdate) -> Unit = {},
    ): Result<ExecutionVerificationResult> {
        val compatRes = checkCompatibility(extensionId)
        if (compatRes.isFailure) return Result.failure(compatRes.exceptionOrNull()!!)
        val compat = compatRes.getOrThrow()

        var ext = dao.getUniversalExtensionById(extensionId) ?: return Result.failure(IllegalStateException("Extension not found."))
        if (!compat.isCompatible) {
            dao.upsertUniversalExtension(
                ext.copy(
                    lifecycleState = ExtensionLifecycleState.UNSUPPORTED.name,
                    verifiedExecutable = false,
                    lastError = compat.reason,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
            return Result.failure(IllegalStateException(compat.reason))
        }

        // 1. Resolve & download dependencies from verified official mirrors
        onProgress(InstallProgressUpdate(extensionId, ExtensionLifecycleState.DOWNLOADING, 15, "Resolving official dependencies…"))
        dao.upsertUniversalExtension(ext.copy(lifecycleState = ExtensionLifecycleState.DOWNLOADING.name, lastError = ""))

        val deps = runCatching { json.decodeFromString<List<DependencySpec>>(ext.dependenciesJson) }
            .getOrDefault(emptyList())
        val depResult = dependencyResolver.resolveAndDownload(extensionId, deps) { pct, msg ->
            onProgress(InstallProgressUpdate(extensionId, ExtensionLifecycleState.DOWNLOADING, (15 + (pct * 0.45f)).toInt(), msg))
        }
        if (depResult.isFailure) {
            val msg = depResult.exceptionOrNull()?.localizedMessage ?: "Dependency resolution failed."
            dao.upsertUniversalExtension(
                ext.copy(
                    lifecycleState = ExtensionLifecycleState.ERROR.name,
                    verifiedExecutable = false,
                    lastError = msg,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
            return Result.failure(IllegalStateException(msg))
        }

        // 2. Mark INSTALLED after integrity checks succeed
        onProgress(InstallProgressUpdate(extensionId, ExtensionLifecycleState.INSTALLED, 70, "Integrity verified. Initializing runtime…"))
        ext = ext.copy(
            lifecycleState = ExtensionLifecycleState.INSTALLED.name,
            installedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            lastError = "",
        )
        dao.upsertUniversalExtension(ext)

        // 3. Initialize isolated runtime via UniversalRuntimeManager
        val runtimeKind = runCatching { RuntimeKind.valueOf(ext.runtimeKind) }.getOrDefault(RuntimeKind.HTTP_API_BRIDGE)
        val initRes = runtimeManager.getOrInitializeRuntime(runtimeKind)
        if (initRes.isFailure) {
            val msg = initRes.exceptionOrNull()?.localizedMessage ?: "Failed to load runtime."
            dao.upsertUniversalExtension(ext.copy(lifecycleState = ExtensionLifecycleState.ERROR.name, verifiedExecutable = false, lastError = msg))
            return Result.failure(IllegalStateException(msg))
        }

        ext = ext.copy(lifecycleState = ExtensionLifecycleState.LOADED.name, updatedAt = System.currentTimeMillis())
        dao.upsertUniversalExtension(ext)
        onProgress(InstallProgressUpdate(extensionId, ExtensionLifecycleState.LOADED, 85, "Running sandbox execution verification…"))

        // 4. Verify actual execution before ever reporting executable
        val verification = runtimeManager.verifyExtensionExecution(ext)
        val finalState = if (verification.isVerifiedExecutable) {
            ExtensionLifecycleState.VERIFIED_EXECUTABLE.name
        } else {
            ExtensionLifecycleState.ERROR.name
        }
        dao.upsertUniversalExtension(
            ext.copy(
                lifecycleState = finalState,
                verifiedExecutable = verification.isVerifiedExecutable,
                lastError = verification.error.orEmpty(),
                compatibilityNote = if (verification.isVerifiedExecutable) verification.summary else ext.compatibilityNote,
                updatedAt = System.currentTimeMillis(),
            ),
        )

        // Register safe verified HTTPS / declarative entry into EcosystemSources so Browse can use it
        if (verification.isVerifiedExecutable) {
            val descriptor = EcosystemRegistry.findById(ext.ecosystemId)
            val mediaCsv = descriptor?.mediaTypes?.joinToString(",") { it.name } ?: "MANGA"
            dao.upsertEcosystemSource(
                EcosystemSourceEntity(
                    id = "eco_${ext.id}",
                    ecosystemId = ext.ecosystemId,
                    name = ext.name,
                    mediaTypesCsv = mediaCsv,
                    endpointUrl = ext.endpointUrl.ifBlank { ext.repoUrl },
                    healthStatus = "HEALTHY",
                    lastMessage = verification.summary,
                    rawConfigJson = ext.rawPayloadJson,
                ),
            )
        }

        onProgress(
            InstallProgressUpdate(
                extensionId = extensionId,
                stage = if (verification.isVerifiedExecutable) ExtensionLifecycleState.VERIFIED_EXECUTABLE else ExtensionLifecycleState.ERROR,
                progressPercent = 100,
                message = verification.error ?: verification.summary,
            ),
        )
        return if (verification.isVerifiedExecutable) {
            Result.success(verification)
        } else {
            Result.failure(IllegalStateException(verification.error ?: "Execution verification failed."))
        }
    }

    suspend fun executeExtension(extensionId: String, input: RuntimeExecutionInput): Result<RuntimeExecutionOutput> {
        val ext = dao.getUniversalExtensionById(extensionId)
            ?: return Result.failure(IllegalStateException("Extension not found."))
        return runtimeManager.executeIsolated(ext, input)
    }

    suspend fun uninstallExtension(extensionId: String) {
        dao.deleteDependenciesForExtension(extensionId)
        dao.deleteEcosystemSource("eco_$extensionId")
        val ext = dao.getUniversalExtensionById(extensionId)
        if (ext != null) {
            dao.upsertUniversalExtension(
                ext.copy(
                    lifecycleState = ExtensionLifecycleState.DISCOVERED.name,
                    verifiedExecutable = false,
                    installedAt = 0L,
                    lastError = "",
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
        runtimeManager.evictIdleRuntimes()
    }

    private fun inferRuntimeFromProtobufEntry(entry: ProtoDecodedExtensionEntry): RuntimeKind {
        return runCatching { RuntimeKind.valueOf(entry.runtimeTypeRaw.trim().uppercase()) }
            .getOrElse {
                when {
                    entry.packageUrl.endsWith(".apk", true) || entry.packageUrl.endsWith(".dex", true) ->
                        RuntimeKind.NATIVE_BINARY_UNSUPPORTED
                    entry.packageUrl.endsWith(".js", true) -> RuntimeKind.JAVASCRIPT
                    entry.packageUrl.endsWith(".ts", true) -> RuntimeKind.TYPESCRIPT
                    else -> RuntimeKind.PROTOBUF_SCHEMA
                }
            }
    }

    private fun parseDependenciesFromObject(
        obj: JsonObject,
        extId: String,
        ecosystemId: String,
        packageUrl: String,
        sha256: String,
        version: String,
    ): List<DependencySpec> {
        val depsArr = obj["dependencies"] as? JsonArray
        if (depsArr != null && depsArr.isNotEmpty()) {
            return depsArr.mapIndexedNotNull { idx, el ->
                val dObj = el as? JsonObject ?: return@mapIndexedNotNull null
                val pkg = dObj["package"]?.jsonPrimitive?.contentOrNull
                    ?: dObj["name"]?.jsonPrimitive?.contentOrNull
                    ?: return@mapIndexedNotNull null
                val ver = dObj["version"]?.jsonPrimitive?.contentOrNull ?: "1.0.0"
                val hash = dObj["sha256"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val lic = dObj["license"]?.jsonPrimitive?.contentOrNull ?: "Apache-2.0"
                val mirrors = (dObj["mirrors"] as? JsonArray)?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    ?: listOfNotNull(dObj["url"]?.jsonPrimitive?.contentOrNull)
                DependencySpec(
                    id = "${extId}_dep_$idx",
                    packageName = pkg,
                    minVersion = ver,
                    expectedSha256 = hash,
                    expectedLicense = lic,
                    candidateUrls = mirrors,
                )
            }
        }
        return buildDefaultDependencies(extId, ecosystemId, packageUrl, sha256, version)
    }

    private fun buildDefaultDependencies(
        extId: String,
        ecosystemId: String,
        packageUrl: String,
        sha256: String,
        version: String,
    ): List<DependencySpec> {
        val desc = EcosystemRegistry.findById(ecosystemId)
        val license = desc?.license ?: "Apache-2.0"
        val lower = packageUrl.lowercase()
        val isPackageArtifact = sha256.isNotBlank() ||
            lower.endsWith(".js") ||
            lower.endsWith(".ts") ||
            lower.endsWith(".pb") ||
            lower.endsWith(".zip") ||
            lower.endsWith(".tgz")
        val validUrl = packageUrl.takeIf {
            it.startsWith("https://", ignoreCase = true) && !lower.endsWith(".apk") && isPackageArtifact
        }
        return listOf(
            DependencySpec(
                id = "${extId}_core",
                packageName = "$ecosystemId-adapter-runtime",
                minVersion = version.ifBlank { "1.0.0" },
                expectedSha256 = sha256,
                expectedLicense = license,
                candidateUrls = if (validUrl != null) listOf(validUrl) else emptyList(),
            ),
        )
    }

    private suspend fun preserveRawArtifact(
        repoUrl: String,
        bytes: ByteArray,
        contentType: String,
        statusMessage: String,
    ): File {
        val dir = File(context.cacheDir, "akari_preserved_repos").apply { mkdirs() }
        val file = File(dir, "repo_${System.currentTimeMillis()}.bin")
        file.writeBytes(bytes)
        dao.upsertPreservedRepoArtifact(
            PreservedRepoArtifactEntity(
                id = UUID.randomUUID().toString(),
                repoUrl = repoUrl,
                formatKind = RepoFormatKind.PROTOBUF_SCHEMA_MISSING.name,
                contentType = contentType.ifBlank { "application/octet-stream" },
                rawFilePath = file.absolutePath,
                sizeBytes = bytes.size.toLong(),
                statusMessage = statusMessage,
            ),
        )
        return file
    }

    private fun isLikelyBinary(bytes: ByteArray): Boolean {
        val sample = bytes.take(64)
        if (sample.isEmpty()) return false
        val controlCount = sample.count { b ->
            val u = b.toInt() and 0xFF
            u < 0x09 || (u in 0x0E..0x1F)
        }
        return controlCount > sample.size / 6
    }
}
