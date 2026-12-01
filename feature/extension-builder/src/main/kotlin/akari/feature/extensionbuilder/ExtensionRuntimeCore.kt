package akari.feature.extensionbuilder

import android.content.Context
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.ExtensionRepository
import akari.core.database.RuntimeStateEntity
import akari.core.database.RuntimeStateRepository
import akari.core.media.CatalogChapterItem
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeDescriptor
import akari.core.media.RuntimeKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

object ExtensionRuntimeRegistry {

    val runtimes: List<RuntimeDescriptor> = listOf(
        RuntimeDescriptor(
            id = "quickjs_sandbox",
            name = "QuickJS Sandboxed JS Engine",
            version = "1.0.3",
            kind = RuntimeKind.QUICKJS_SANDBOX,
            isRequired = true,
            supportedEcosystemIds = listOf(
                "AKARI_JS", "PAPERBACK_JS", "MANGAYOMI_JSON", "VENERA_JS",
                "VENERA_NEXT_JS", "LNREADER_PLUGIN", "SORA_MODULE", "TSUNDOKU_EXT",
                "HAKUNEKO_JS", "HOUDOKU_JS", "ANYMEX_EXT", "DARTOTSU_EXT", "USAGI_TSUKI",
            ),
            memoryLimitMb = 16,
            timeoutMs = 5_000L,
            description = "Embedded QuickJS ES2023 runtime with memory/stack limits, timeout cancellation, and no filesystem or reflection globals.",
        ),
        RuntimeDescriptor(
            id = "declarative_jsoup",
            name = "Declarative Jsoup DOM Engine",
            version = "1.18.3",
            kind = RuntimeKind.DECLARATIVE_JSOUP,
            isRequired = true,
            supportedEcosystemIds = listOf("AKARI_DOM", "LEGADO_BOOKSOURCE"),
            memoryLimitMb = 12,
            timeoutMs = 6_000L,
            description = "Zero-script deterministic HTML & CSS selector extraction engine optimized for low-RAM devices and Legado BookSource rules.",
        ),
        RuntimeDescriptor(
            id = "isolated_webview",
            name = "Isolated Android WebView Runtime",
            version = "System-WebView",
            kind = RuntimeKind.ISOLATED_WEBVIEW,
            isRequired = true,
            supportedEcosystemIds = listOf("AKARI_JS", "AKARI_DOM", "HAKUNEKO_JS"),
            memoryLimitMb = 48,
            timeoutMs = 10_000L,
            description = "Hardened WebView container with CSP, SafeBrowsing, file access disabled, and onRenderProcessGone fault isolation.",
        ),
        RuntimeDescriptor(
            id = "wasm_sandbox_bridge",
            name = "Restricted WASM Sandbox Bridge",
            version = "1.0.0",
            kind = RuntimeKind.WASM_SANDBOX_BRIDGE,
            isRequired = false,
            supportedEcosystemIds = listOf("AKARI_WASM", "AIDOKU_WASM"),
            memoryLimitMb = 32,
            timeoutMs = 8_000L,
            description = "Validates WASM binary headers and runs compatible modules inside WebView's sandboxed WebAssembly VM.",
        ),
        RuntimeDescriptor(
            id = "opds_atom_parser",
            name = "OPDS / Atom XML Parser",
            version = "1.2.0",
            kind = RuntimeKind.OPDS_ATOM_PARSER,
            isRequired = false,
            supportedEcosystemIds = listOf("OPDS_ATOM", "SUMIDOKU_SERVER"),
            memoryLimitMb = 8,
            timeoutMs = 8_000L,
            description = "Streaming XML/Atom catalog parser for OPDS 1.2/2.0 ebook and comic feeds.",
        ),
        RuntimeDescriptor(
            id = "repo_json_adapter",
            name = "Repository & JSON API Adapter",
            version = "1.1.0",
            kind = RuntimeKind.REPO_JSON_ADAPTER,
            isRequired = true,
            supportedEcosystemIds = listOf(
                "KOTOTORO_PARSERS", "KOTATSU_PARSERS", "NYORA_SOURCE", "IREADER_SOURCE",
                "SHOSETSU_LUA_JS", "CLOUDSTREAM_REPO", "TVBOX_JSON", "UMA_PLUGIN",
                "FUSHI_SOURCE", "MOKU_EXT", "MANATAN_EXT",
            ),
            memoryLimitMb = 10,
            timeoutMs = 8_000L,
            description = "Parses JSON repository indexes, TVBox configs, and multi-ecosystem plugin manifests safely.",
        ),
        RuntimeDescriptor(
            id = "companion_server_bridge",
            name = "Companion Server Bridge (Suwayomi / Sumidoku)",
            version = "1.0.0",
            kind = RuntimeKind.COMPANION_SERVER_BRIDGE,
            isRequired = false,
            supportedEcosystemIds = listOf("SUWAYOMI_SERVER", "SUMIDOKU_SERVER"),
            memoryLimitMb = 12,
            timeoutMs = 10_000L,
            description = "Connects securely to self-hosted Suwayomi or Sumidoku companion instances with user-configured endpoints.",
        ),
        RuntimeDescriptor(
            id = "apk_metadata_inspector",
            name = "APK Package Metadata Inspector",
            version = "1.0.0",
            kind = RuntimeKind.APK_METADATA_INSPECTOR,
            isRequired = false,
            supportedEcosystemIds = listOf(
                "MIHON_APK", "TACHIYOMI_APK", "ANIYOMI_APK",
                "KOMIKKU_APK", "CIMOC_SOURCE", "DANTOTSU_EXT",
            ),
            memoryLimitMb = 8,
            timeoutMs = 4_000L,
            description = "Read-only PackageManager & ZIP manifest inspection for Android extension APKs; never executes untrusted DEX code.",
        ),
    )

    fun findById(id: String): RuntimeDescriptor? = runtimes.firstOrNull { it.id == id }
}

data class ExtensionCompatibilityStatus(
    val isRunnable: Boolean,
    val ecosystemLevel: EcosystemCompatibilityLevel,
    val runtimeInstalled: Boolean,
    val summary: String,
)

class ExtensionPermissionManager(
    private val extensionRepository: ExtensionRepository,
) {
    companion object {
        const val PERM_NETWORK_PUBLIC_HTTPS = "NETWORK_PUBLIC_HTTPS"
        const val PERM_DOM_EXTRACT = "DOM_EXTRACT"
        const val PERM_MEDIA_METADATA = "MEDIA_METADATA"
        const val PERM_COMPANION_LAN = "COMPANION_LAN"
        const val PERM_WASM_SANDBOX = "WASM_SANDBOX"

        val ALL_ALLOWED_PERMISSIONS = setOf(
            PERM_NETWORK_PUBLIC_HTTPS,
            PERM_DOM_EXTRACT,
            PERM_MEDIA_METADATA,
            PERM_COMPANION_LAN,
            PERM_WASM_SANDBOX,
        )
    }

    fun requirePermission(manifest: ExtensionManifest, permission: String) {
        if (!manifest.isApprovedByUser) {
            throw SecurityException("Extension '${manifest.name}' is not approved by user.")
        }
        if (permission !in manifest.permissions) {
            throw SecurityException("Extension '${manifest.name}' lacks permission '$permission'.")
        }
    }

    suspend fun revokePermission(extensionId: String, permission: String) {
        val current = extensionRepository.getById(extensionId) ?: return
        val updated = current.permissions.filterNot { it == permission }
        extensionRepository.updatePermissions(extensionId, updated)
    }

    suspend fun grantPermission(extensionId: String, permission: String) {
        if (permission !in ALL_ALLOWED_PERMISSIONS) return
        val current = extensionRepository.getById(extensionId) ?: return
        val updated = (current.permissions + permission).distinct()
        extensionRepository.updatePermissions(extensionId, updated)
    }
}

class ExtensionSandbox(
    private val appContext: Context,
    private val okHttpClient: OkHttpClient = NetworkSecurityUtils.createOkHttpClient(
        connectTimeoutSec = 10L,
        readTimeoutSec = 12L,
        writeTimeoutSec = 10L,
    ),
) {
    private val rootDir: File by lazy {
        File(appContext.filesDir, "akari_extensions_sandbox").apply { mkdirs() }
    }

    fun resolvePrivateStorageDir(extensionId: String, version: String): File {
        val safeId = extensionId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val safeVersion = version.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val target = File(File(rootDir, safeId), safeVersion).canonicalFile
        val rootCanonical = rootDir.canonicalFile
        require(target.path.startsWith(rootCanonical.path + File.separator)) {
            "Path traversal blocked outside private extension sandbox."
        }
        return target.apply { mkdirs() }
    }

    fun deleteExtensionStorage(extensionId: String) {
        val safeId = extensionId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val target = File(rootDir, safeId).canonicalFile
        if (target.path.startsWith(rootDir.canonicalPath + File.separator) && target.exists()) {
            target.deleteRecursively()
        }
    }

    suspend fun <T> executeBounded(
        timeoutMs: Long = 6_000L,
        block: suspend () -> T,
    ): T = withTimeout(timeoutMs) {
        withContext(Dispatchers.IO) {
            block()
        }
    }

    suspend fun fetchBoundedText(
        manifest: ExtensionManifest,
        url: String,
        allowPrivateLan: Boolean = false,
        maxBytes: Int = 1_500_000,
    ): String {
        val check = NetworkSecurityUtils.validatePublicHttpsUrl(
            rawUrl = url,
            allowPrivateLanForSelfHosted = allowPrivateLan,
        )
        val validUrl = when (check) {
            is UrlValidationResult.Valid -> check.normalizedUrl
            is UrlValidationResult.Rejected -> throw SecurityException("Blocked URL: ${check.reason}")
        }
        return withContext(Dispatchers.IO) {
            val req = Request.Builder()
                .url(validUrl)
                .header("User-Agent", "AKARI-Android/1.0")
                .get()
                .build()
            okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code} from $validUrl")
                }
                val body = resp.body ?: return@use ""
                val stream = body.byteStream()
                val buf = ByteArray(8192)
                var total = 0
                val out = java.io.ByteArrayOutputStream()
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > maxBytes) {
                        throw SecurityException("Response exceeded ${maxBytes / 1024} KB sandbox limit.")
                    }
                    out.write(buf, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            }
        }
    }
}

class ExtensionCompatibilityResolver(
    private val runtimeStateRepository: RuntimeStateRepository,
) {
    suspend fun resolve(manifest: ExtensionManifest): ExtensionCompatibilityStatus {
        val eco = EcosystemRegistry.findById(manifest.ecosystem)
            ?: return ExtensionCompatibilityStatus(
                isRunnable = false,
                ecosystemLevel = EcosystemCompatibilityLevel.REGISTERED,
                runtimeInstalled = false,
                summary = "Unknown ecosystem '${manifest.ecosystem}'.",
            )
        val runtimeDesc = ExtensionRuntimeRegistry.findById(manifest.runtimeId)
            ?: ExtensionRuntimeRegistry.findById(eco.runtimeId)
            ?: return ExtensionCompatibilityStatus(
                isRunnable = false,
                ecosystemLevel = eco.compatibilityLevel,
                runtimeInstalled = false,
                summary = "No runtime registered for ${eco.name}.",
            )

        val state = runtimeStateRepository.getById(runtimeDesc.id)
        val installed = state?.isInstalled ?: runtimeDesc.isRequired
        val runnable = installed &&
            manifest.isApprovedByUser &&
            eco.compatibilityLevel != EcosystemCompatibilityLevel.REGISTERED &&
            eco.runtimeKind != RuntimeKind.APK_METADATA_INSPECTOR

        val summary = when {
            !manifest.isApprovedByUser -> "Pending explicit user approval."
            eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR ->
                "APK DEX execution disabled by policy; connect Suwayomi-Server or convert via AI Builder."
            !installed -> "Required runtime '${runtimeDesc.name}' is not installed."
            else -> "Ready via ${runtimeDesc.name} (${eco.compatibilityLevel.name})."
        }
        return ExtensionCompatibilityStatus(
            isRunnable = runnable,
            ecosystemLevel = eco.compatibilityLevel,
            runtimeInstalled = installed,
            summary = summary,
        )
    }
}

class ExtensionHealthMonitor(
    private val extensionRepository: ExtensionRepository,
) {
    companion object {
        private const val AUTO_ISOLATE_THRESHOLD = 3
    }

    suspend fun recordSuccess(manifest: ExtensionManifest) {
        extensionRepository.updateHealth(
            id = manifest.id,
            status = "HEALTHY",
            errorCount = 0,
            lastError = null,
            enabled = manifest.isEnabled,
        )
    }

    suspend fun recordFailure(manifest: ExtensionManifest, error: Throwable) {
        val nextCount = manifest.errorCount + 1
        val isolate = nextCount >= AUTO_ISOLATE_THRESHOLD
        val status = if (isolate) "ISOLATED_DISABLED" else "DEGRADED"
        extensionRepository.updateHealth(
            id = manifest.id,
            status = status,
            errorCount = nextCount,
            lastError = error.localizedMessage ?: error::class.simpleName,
            enabled = if (isolate) false else manifest.isEnabled,
        )
    }

    suspend fun repairExtension(manifest: ExtensionManifest) {
        extensionRepository.updateHealth(
            id = manifest.id,
            status = "HEALTHY",
            errorCount = 0,
            lastError = null,
            enabled = true,
        )
    }
}

class ExtensionLifecycleManager(
    private val extensionRepository: ExtensionRepository,
    private val sandbox: ExtensionSandbox,
) {
    suspend fun installOrUpdate(
        manifest: ExtensionManifest,
        packageFiles: Map<String, ByteArray> = emptyMap(),
    ) {
        val dir = sandbox.resolvePrivateStorageDir(manifest.id, manifest.version)
        withContext(Dispatchers.IO) {
            File(dir, "manifest.json").writeText(
                kotlinx.serialization.json.Json { prettyPrint = true }
                    .encodeToString(ExtensionManifest.serializer(), manifest),
            )
            packageFiles.forEach { (relName, bytes) ->
                val cleanRel = relName.replace('\\', '/').trimStart('/')
                if (!cleanRel.contains("..") && cleanRel.isNotBlank()) {
                    val outFile = File(dir, cleanRel).canonicalFile
                    if (outFile.path.startsWith(dir.canonicalPath + File.separator)) {
                        outFile.parentFile?.mkdirs()
                        outFile.writeBytes(bytes)
                    }
                }
            }
        }
        extensionRepository.installApproved(manifest)
    }

    suspend fun setEnabled(extensionId: String, enabled: Boolean) {
        extensionRepository.setEnabled(extensionId, enabled)
    }

    suspend fun uninstall(extensionId: String) {
        sandbox.deleteExtensionStorage(extensionId)
        extensionRepository.remove(extensionId)
    }
}

interface ExtensionRuntimeAdapter {
    val runtimeId: String
    val kind: RuntimeKind

    suspend fun initialize(): Result<String>
    suspend fun verifyHealth(): Result<String>
    suspend fun search(manifest: ExtensionManifest, query: String, preferredMediaType: MediaType): List<CatalogMediaItem>
    suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem>
    suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail
    suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String>
    fun shutdown() {}
}
