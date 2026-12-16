package com.example.universal

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class DeclarativeSearchResult(
    val remoteId: String,
    val title: String,
    val coverUrl: String,
    val author: String,
    val sourceId: String,
    val sourceName: String,
)

data class ExtensionSelfTestReport(
    val extensionId: String,
    val passed: Boolean,
    val compatibilityLevel: CompatibilityLevel,
    val issues: List<String>,
    val latencyMs: Long,
)

/**
 * Sandboxed Declarative Extension Runtime & Builder Compiler.
 * Never loads external APK/DEX/JAR/SO executables; executes only validated HTTPS + JSONPath specs
 * with explicit permission checks, dependency validation, and circuit-breaker crash recovery.
 */
class UniversalExtensionEngine(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build(),
) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    fun compileBuilderSpec(
        id: String,
        name: String,
        version: String,
        ecosystem: EcosystemId,
        contentType: ContentType,
        baseUrl: String,
        searchPath: String,
        itemsJsonPath: String,
        titleField: String,
        idField: String,
        coverField: String,
        authorField: String,
        language: String,
        dependenciesRaw: String,
    ): Result<UniversalExtensionManifest> {
        val deps = dependenciesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val manifest = UniversalExtensionManifest(
            schemaVersion = 2,
            id = id.trim(),
            name = name.trim(),
            version = version.trim().ifBlank { "1.0.0" },
            ecosystem = ecosystem,
            contentTypes = listOf(contentType),
            packageFormat = PackageFormat.DECLARATIVE_JSON,
            capabilities = listOf("SEARCH", "CATALOG", "SAFE_HTTPS_ONLY"),
            platformRequirements = listOf(
                PlatformRequirement(HostPlatform.ANDROID, CompatibilityLevel.BRIDGED, "akari-declarative-json-sandbox-v2"),
            ),
            permissions = listOf("INTERNET", "HTTPS_DOMAIN:${extractHost(baseUrl)}"),
            language = language.trim().ifBlank { "en" },
            dependencies = deps,
            parserSpec = DeclarativeParserSpec(
                baseUrl = baseUrl.trim().trimEnd('/'),
                searchPath = searchPath.trim().ifBlank { "/search?q={query}" },
                itemsJsonPath = itemsJsonPath.trim().ifBlank { "data" },
                titleField = titleField.trim().ifBlank { "title" },
                idField = idField.trim().ifBlank { "id" },
                coverField = coverField.trim().ifBlank { "cover" },
                authorField = authorField.trim().ifBlank { "author" },
                language = language.trim().ifBlank { "en" },
            ),
        )
        val issues = AkariSettingsValidator.validateManifest(manifest)
        return if (issues.isEmpty()) {
            Result.success(manifest)
        } else {
            Result.failure(IllegalArgumentException(issues.joinToString("\n")))
        }
    }

    fun exportExtensionJson(manifest: UniversalExtensionManifest): String = json.encodeToString(manifest)

    fun importExtensionJson(raw: String): Result<UniversalExtensionManifest> = runCatching {
        val decoded = json.decodeFromString<UniversalExtensionManifest>(raw)
        val issues = AkariSettingsValidator.validateManifest(decoded)
        require(issues.isEmpty()) { issues.joinToString("; ") }
        decoded
    }

    fun checkDependencies(
        manifest: UniversalExtensionManifest,
        installedIds: Set<String>,
    ): List<String> {
        return manifest.dependencies.filter { it !in installedIds }
    }

    fun detectLanguageFromText(sample: String): String {
        val hasHiraganaKatakana = sample.any { it in '\u3040'..'\u30FF' }
        val hasHangul = sample.any { it in '\uAC00'..'\uD7AF' }
        val hasCjk = sample.any { it in '\u4E00'..'\u9FFF' }
        return when {
            hasHiraganaKatakana -> "ja"
            hasHangul -> "ko"
            hasCjk -> "zh"
            else -> "en"
        }
    }

    fun runCompatibilitySelfTest(
        state: InstalledExtensionState,
        installedIds: Set<String>,
    ): ExtensionSelfTestReport {
        val start = System.currentTimeMillis()
        val issues = mutableListOf<String>()
        issues += AkariSettingsValidator.validateManifest(state.manifest)
        val match = AdapterRegistry.resolve(state.manifest, HostPlatform.ANDROID)
        if (!match.isSupported && state.manifest.parserSpec == null) {
            issues += match.compatibility.reason ?: "No active Android adapter profile"
        }
        val missingDeps = checkDependencies(state.manifest, installedIds)
        if (missingDeps.isNotEmpty()) {
            issues += "Missing dependencies: ${missingDeps.joinToString(", ")}"
        }
        if (state.circuitOpen) {
            issues += "Circuit breaker open after ${state.crashCount} errors; tap Recover."
        }
        if (state.enabled && !state.permissionsApproved && state.manifest.permissions.isNotEmpty()) {
            issues += "Requires permission approval: ${state.manifest.permissions.joinToString(", ")}"
        }
        return ExtensionSelfTestReport(
            extensionId = state.manifest.id,
            passed = issues.isEmpty(),
            compatibilityLevel = match.compatibility.level,
            issues = issues,
            latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(1L),
        )
    }

    fun executeDeclarativeSearch(
        state: InstalledExtensionState,
        query: String,
    ): Result<List<DeclarativeSearchResult>> {
        if (!state.enabled) {
            return Result.failure(IllegalStateException("Extension ${state.manifest.name} is disabled."))
        }
        if (!state.permissionsApproved && state.manifest.permissions.isNotEmpty()) {
            return Result.failure(SecurityException("Approve permissions for ${state.manifest.name} before running."))
        }
        if (state.circuitOpen) {
            return Result.failure(IllegalStateException("Extension circuit breaker is open; recover in Extension Manager."))
        }
        val spec = state.manifest.parserSpec
            ?: return Result.failure(IllegalStateException("Extension has no declarative parser spec."))

        return runCatching {
            val base = (state.customBaseUrl?.takeIf { AkariSettingsValidator.isValidHttpsUrl(it) } ?: spec.baseUrl)
                .trimEnd('/')
            val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
            val fullUrl = base + spec.searchPath.replace("{query}", encodedQuery)
            require(AkariSettingsValidator.isValidHttpsUrl(fullUrl)) { "Blocked non-HTTPS extension URL" }

            val builder = Request.Builder().url(fullUrl)
            (spec.headers + state.customHeaders).forEach { (k, v) ->
                if (k.isNotBlank()) builder.header(k, v)
            }
            if (state.cookies.isNotEmpty()) {
                builder.header("Cookie", state.cookies.entries.joinToString("; ") { "${it.key}=${it.value}" })
            }
            client.newCall(builder.build()).execute().use { response ->
                check(response.isSuccessful) { "HTTP ${response.code} from ${state.manifest.name}" }
                val body = response.body?.string().orEmpty()
                parseDeclarativeJson(body, spec, state.manifest.id, state.manifest.name)
            }
        }
    }

    fun parseDeclarativeJson(
        rawJson: String,
        spec: DeclarativeParserSpec,
        sourceId: String,
        sourceName: String,
    ): List<DeclarativeSearchResult> {
        val root = json.parseToJsonElement(rawJson)
        val arrayElement = resolveJsonPath(root, spec.itemsJsonPath) as? JsonArray
            ?: (root as? JsonArray)
            ?: return emptyList()

        return arrayElement.mapNotNull { entry ->
            val obj = entry as? JsonObject ?: return@mapNotNull null
            val title = extractString(obj, spec.titleField).ifBlank { return@mapNotNull null }
            val id = extractString(obj, spec.idField).ifBlank { title.hashCode().toString() }
            val cover = extractString(obj, spec.coverField)
            val author = extractString(obj, spec.authorField).ifBlank { sourceName }
            DeclarativeSearchResult(
                remoteId = id,
                title = title,
                coverUrl = cover,
                author = author,
                sourceId = sourceId,
                sourceName = sourceName,
            )
        }
    }

    private fun resolveJsonPath(root: JsonElement, path: String): JsonElement? {
        if (path.isBlank() || path == "$") return root
        var cursor: JsonElement? = root
        for (segment in path.split('.').filter { it.isNotBlank() && it != "$" }) {
            cursor = cursor?.jsonObject?.get(segment) ?: return null
        }
        return cursor
    }

    private fun extractString(obj: JsonObject, dotPath: String): String {
        var cursor: JsonElement? = obj
        for (segment in dotPath.split('.').filter { it.isNotBlank() }) {
            cursor = (cursor as? JsonObject)?.get(segment) ?: return ""
        }
        return (cursor as? JsonPrimitive)?.content.orEmpty()
    }

    private fun extractHost(url: String): String = runCatching {
        java.net.URI(url.trim()).host.orEmpty()
    }.getOrDefault("unknown")
}
