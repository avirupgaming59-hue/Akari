package com.akari.reader.core.ecosystem

import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.data.local.ExtensionRepoEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.EcosystemImportOutcome
import com.akari.reader.data.network.ExtensionValidator

interface SourceAdapter {
    val ecosystemId: String
    val displayName: String
    val supportedMediaTypes: Set<MediaType>
    suspend fun search(source: EcosystemSourceEntity, query: String): Result<List<MediaItemEntity>>
}

interface MangaSourceAdapter : SourceAdapter {
    suspend fun fetchMangaChapters(media: MediaItemEntity): Result<List<ChapterEntity>>
}

interface NovelSourceAdapter : SourceAdapter {
    suspend fun fetchNovelChapters(media: MediaItemEntity): Result<List<ChapterEntity>>
}

interface AnimeSourceAdapter : SourceAdapter {
    suspend fun resolveEpisodeStream(chapter: ChapterEntity): Result<String>
}

interface EcosystemAdapter {
    val descriptor: EcosystemDescriptor
    fun parseCatalog(rawPayload: String, sourceLocation: String): Result<EcosystemImportOutcome>
}

enum class EcosystemVerificationCategory(val label: String) {
    FULLY_IMPLEMENTED("Fully Implemented and Verified"),
    IMPLEMENTED_PARTIAL("Implemented, Partially Verified"),
    PARSER_CATALOG_ONLY("Parser/Catalog Only"),
    REQUIRES_COMPANION_SERVER("Requires Companion Server"),
    BLOCKED_UPSTREAM("Blocked by Upstream Runtime or Access"),
}

data class EcosystemMatrixRow(
    val descriptor: EcosystemDescriptor,
    val verificationCategory: EcosystemVerificationCategory,
    val runtimeCapabilities: List<String>,
    val nonExecutableSecurityReason: String,
)

class DefaultEcosystemAdapter(
    override val descriptor: EcosystemDescriptor,
) : EcosystemAdapter {
    override fun parseCatalog(rawPayload: String, sourceLocation: String): Result<EcosystemImportOutcome> {
        return runCatching {
            EcosystemBridgeClient.parseEcosystemPayload(descriptor.id, rawPayload, sourceLocation)
        }
    }
}

class RepositoryManager(
    private val bridgeClient: EcosystemBridgeClient,
) {
    fun validateRepositoryUrl(url: String, ecosystemId: String): Result<String> = runCatching {
        EcosystemBridgeClient.validateEndpointUrl(
            url = url,
            allowLocalHttp = EcosystemBridgeClient.isLiveServerEcosystem(ecosystemId),
        )
        url.trim().trimEnd('/')
    }

    suspend fun syncRepository(ecosystemId: String, url: String): Result<EcosystemImportOutcome> {
        return bridgeClient.importFromUrl(ecosystemId, url)
    }

    fun formatBookmarkSummary(repos: List<ExtensionRepoEntity>): String {
        return "${repos.size} HTTPS repository bookmark(s) registered"
    }
}

class ExtensionManager {
    private val adaptersById: Map<String, EcosystemAdapter> =
        EcosystemRegistry.all.associate { it.id to DefaultEcosystemAdapter(it) }

    fun getAdapter(ecosystemId: String): EcosystemAdapter? = adaptersById[ecosystemId]

    fun listAllAdapters(): List<EcosystemAdapter> = EcosystemRegistry.all.mapNotNull { adaptersById[it.id] }

    fun inspectUntrustedManifest(rawJson: String) = ExtensionValidator.validateJson(rawJson)

    fun countTrustedInstalled(manifests: List<ExtensionManifestEntity>): Int =
        manifests.count { it.isInstalled && it.isTrustedApproved }
}

data class SourceHealthReport(
    val sourceId: String,
    val ecosystemId: String,
    val status: String,
    val isHttpsOrLoopback: Boolean,
    val diagnostic: String,
)

class ExtensionHealthMonitor {
    fun evaluateSource(source: EcosystemSourceEntity): SourceHealthReport {
        val clean = source.endpointUrl.trim().lowercase()
        val isHttps = clean.startsWith("https://")
        val isLoopback = clean.startsWith("http://localhost") ||
            clean.startsWith("http://127.0.0.1") ||
            clean.startsWith("http://10.0.2.2")
        val transportSafe = isHttps || (isLoopback && EcosystemBridgeClient.isLiveServerEcosystem(source.ecosystemId))
        val status = when {
            !transportSafe -> "UNSAFE_TRANSPORT"
            source.healthStatus == "HEALTHY" -> "HEALTHY"
            else -> source.healthStatus
        }
        val diagnostic = when {
            !transportSafe -> "Requires HTTPS (or loopback for self-hosted server)"
            source.lastMessage.isNotBlank() -> source.lastMessage
            else -> "Catalog registered safely without executable code"
        }
        return SourceHealthReport(
            sourceId = source.id,
            ecosystemId = source.ecosystemId,
            status = status,
            isHttpsOrLoopback = transportSafe,
            diagnostic = diagnostic,
        )
    }
}

object CompatibilityManager {

    fun buildVerificationMatrix(): List<EcosystemMatrixRow> {
        return EcosystemRegistry.all.map { desc ->
            val category = when (desc.id) {
                "fushi", "manatan", "tvbox", "legado" -> EcosystemVerificationCategory.IMPLEMENTED_PARTIAL
                "suwayomi", "sumidoku", "moku" -> EcosystemVerificationCategory.REQUIRES_COMPANION_SERVER
                else -> EcosystemVerificationCategory.PARSER_CATALOG_ONLY
            }

            val capabilities = buildList {
                add("Index/Manifest Parser (${desc.protocolFamily})")
                add("Zero-DCL Policy Gate")
                when (desc.compatibilityMode) {
                    EcosystemCompatibilityMode.LIVE_SERVER_CLIENT -> {
                        add("Live GraphQL/OPDS Client")
                        add("Live Search & Chapter Sync")
                    }
                    EcosystemCompatibilityMode.DECLARATIVE_RULE_RUNNER -> {
                        add("Direct HTTPS Search / Stream Extraction")
                        add("Media3 / Novel Reader Dispatch")
                    }
                    EcosystemCompatibilityMode.IMMERSION_BRIDGE -> {
                        add("Glossary JSON Import")
                        add("Anki TSV Export")
                    }
                    EcosystemCompatibilityMode.REPO_INDEX_PARSER -> {
                        add("HTTPS Endpoint Registration")
                        add("Source Health & Diagnostics")
                    }
                }
            }

            val boundary = when (desc.id) {
                "mihon", "tachiyomi", "aniyomi", "komikku", "kototoro", "tsundoku", "dantotsu" ->
                    "Android APK/DEX extensions are blocked by Play Policy DCL rules; route full scraping via Suwayomi Server."
                "aidoku" ->
                    ".aix WASM modules cannot run untrusted natively on Play-compliant Android; bridge via Sumidoku Server."
                "paperback" ->
                    "iOS JavaScript runtime bundles are not executed on Android; metadata & websiteBaseURL parsed."
                "cloudstream" ->
                    ".cs3 DEX plugin binaries are blocked by Play Policy; repo.json/pluginLists/plugins.json metadata resolved."
                "shosetsu" ->
                    "Lua extension scripts are not executed on-device; index.json scripts & library metadata parsed."
                "lnreader", "ireader", "venera", "veneranext" ->
                    "Arbitrary remote JS plugin bundles are not executed; plugin metadata & site URLs safely registered."
                "suwayomi", "sumidoku", "moku" ->
                    "Full live client verified against protocol payloads; live remote execution requires user's companion server."
                "tvbox", "legado" ->
                    "Declarative streams/search executed natively; arbitrary custom Rhino JS rules in external configs are ignored."
                else ->
                    "Declarative metadata & catalog bridge active; untrusted native/script execution disabled."
            }

            EcosystemMatrixRow(
                descriptor = desc,
                verificationCategory = category,
                runtimeCapabilities = capabilities,
                nonExecutableSecurityReason = boundary,
            )
        }
    }
}
