package akari.feature.extensionbuilder

import android.content.Context
import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.ExtensionRepository
import akari.core.database.RuntimeStateEntity
import akari.core.database.RuntimeStateRepository
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeCapabilityLevel
import akari.core.media.RuntimeDescriptor
import akari.core.media.RuntimeHealthState
import akari.core.media.RuntimeInitState
import akari.core.media.RuntimeInstallState
import akari.core.media.RuntimeKind
import akari.core.media.RuntimeLifecycleStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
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
            description = "Embedded QuickJS ES2023 runtime with 16MB heap cap, 512KB stack cap, neutralized eval/Function, and read-only Jsoup DOM bridge.",
            capabilityLevel = RuntimeCapabilityLevel.FULL_EXECUTION,
            capabilityNote = "Executes sandboxed akariSource JS scripts; upstream app-specific host APIs (Dart-eval, Puppeteer, Electron) require adaptation.",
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
            description = "Deterministic HTML & CSS selector extraction engine with HTTPS SSRF guards and Legado CSS BookSource rule mapping.",
            capabilityLevel = RuntimeCapabilityLevel.FULL_EXECUTION,
            capabilityNote = "Full deterministic CSS/HTML extraction without JavaScript.",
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
            description = "Hardened ephemeral WebView with CSP, SafeBrowsing, file/content/DOM-storage/cookie isolation, SSL cancel, and onRenderProcessGone recovery.",
            capabilityLevel = RuntimeCapabilityLevel.LIMITED_BRIDGE,
            capabilityNote = "Requires Android system WebView provider; evaluates sandboxed DOM expressions without persistent cookies or file access.",
        ),
        RuntimeDescriptor(
            id = "wasm_sandbox_bridge",
            name = "WASM Package & Header Validator",
            version = "1.0.0",
            kind = RuntimeKind.WASM_SANDBOX_BRIDGE,
            isRequired = false,
            supportedEcosystemIds = listOf("AKARI_WASM", "AIDOKU_WASM"),
            memoryLimitMb = 16,
            timeoutMs = 4_000L,
            description = "Validates WebAssembly binary headers, section tables, and external host import requirements; does not execute WASI or Aidoku Rust ABI in-app.",
            capabilityLevel = RuntimeCapabilityLevel.VALIDATION_ONLY,
            capabilityNote = "Validation-only: no standalone WASI or Aidoku Rust host ABI runtime is bundled. Use Sumidoku companion server for Aidoku execution.",
        ),
        RuntimeDescriptor(
            id = "opds_atom_parser",
            name = "OPDS / Atom XML & JSON Parser",
            version = "1.2.0",
            kind = RuntimeKind.OPDS_ATOM_PARSER,
            isRequired = false,
            supportedEcosystemIds = listOf("OPDS_ATOM", "SUMIDOKU_SERVER"),
            memoryLimitMb = 8,
            timeoutMs = 8_000L,
            description = "XXE-safe streaming XML Atom (OPDS 1.2) and OPDS 2.0 JSON feed parser with OpenSearch query templates and pagination.",
            capabilityLevel = RuntimeCapabilityLevel.FULL_EXECUTION,
            capabilityNote = "Full OPDS 1.2 Atom XML and OPDS 2.0 JSON catalog search, pagination, and acquisition link extraction.",
        ),
        RuntimeDescriptor(
            id = "repo_json_adapter",
            name = "Repository & JSON Index Adapter",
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
            description = "Parses JSON repository indexes, TVBox configs, and multi-ecosystem plugin manifests safely without executing native code.",
            capabilityLevel = RuntimeCapabilityLevel.CATALOG_ONLY,
            capabilityNote = "Catalog metadata indexing only; compiled Kotlin/Lua/.cs3/.jar payloads are never executed.",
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
            description = "Authenticated HTTPS/LAN REST & OPDS client for user-hosted Suwayomi-Server and Sumidoku companion instances.",
            capabilityLevel = RuntimeCapabilityLevel.LIMITED_BRIDGE,
            capabilityNote = "Requires an active user-hosted Suwayomi or Sumidoku server endpoint.",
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
            description = "Read-only ZIP & PackageManager manifest inspection for extension APKs; never loads or executes DEX or native libraries.",
            capabilityLevel = RuntimeCapabilityLevel.CATALOG_ONLY,
            capabilityNote = "Read-only inspection only; DEX/native DCL is strictly blocked by sandbox & Google Play policy.",
        ),
    )

    fun findById(id: String): RuntimeDescriptor? = runtimes.firstOrNull { it.id == id }
}

data class RuntimeStatusSnapshot(
    val descriptor: RuntimeDescriptor,
    val installState: RuntimeInstallState,
    val initState: RuntimeInitState,
    val healthState: RuntimeHealthState,
    val effectiveStatus: RuntimeLifecycleStatus,
    val isEnabled: Boolean,
    val installedVersion: String,
    val lastCheckedAt: Long,
    val lastVerifiedAt: Long,
    val lastError: String?,
    val diagnosticsLog: String,
)

object RuntimeStateMachine {

    fun parseInstallState(entity: RuntimeStateEntity?): RuntimeInstallState {
        if (entity == null) return RuntimeInstallState.NOT_INSTALLED
        return runCatching { RuntimeInstallState.valueOf(entity.installState) }.getOrElse {
            if (entity.isInstalled) RuntimeInstallState.INSTALLED else RuntimeInstallState.NOT_INSTALLED
        }
    }

    fun parseInitState(entity: RuntimeStateEntity?, inProcessInit: RuntimeInitState?): RuntimeInitState {
        if (inProcessInit != null) return inProcessInit
        if (entity == null) return RuntimeInitState.UNINITIALIZED
        return runCatching { RuntimeInitState.valueOf(entity.initState) }.getOrElse {
            if (entity.isInitialized) RuntimeInitState.INITIALIZED else RuntimeInitState.UNINITIALIZED
        }
    }

    fun parseHealthState(entity: RuntimeStateEntity?): RuntimeHealthState {
        if (entity == null) return RuntimeHealthState.UNKNOWN
        return runCatching { RuntimeHealthState.valueOf(entity.healthState) }.getOrElse {
            when (entity.healthStatus) {
                "HEALTHY" -> RuntimeHealthState.HEALTHY
                "DEGRADED" -> RuntimeHealthState.DEGRADED
                "ERROR" -> RuntimeHealthState.ERROR
                "UNSUPPORTED" -> RuntimeHealthState.UNSUPPORTED
                "DISABLED" -> RuntimeHealthState.DISABLED
                else -> RuntimeHealthState.UNKNOWN
            }
        }
    }

    fun resolveEffectiveStatus(
        installState: RuntimeInstallState,
        initState: RuntimeInitState,
        healthState: RuntimeHealthState,
        isEnabled: Boolean,
    ): RuntimeLifecycleStatus = when {
        installState == RuntimeInstallState.UNSUPPORTED -> RuntimeLifecycleStatus.UNSUPPORTED
        installState == RuntimeInstallState.NOT_INSTALLED -> RuntimeLifecycleStatus.NOT_INSTALLED
        !isEnabled -> RuntimeLifecycleStatus.DISABLED
        initState == RuntimeInitState.INITIALIZING -> RuntimeLifecycleStatus.INITIALIZING
        initState == RuntimeInitState.ERROR || healthState == RuntimeHealthState.ERROR -> RuntimeLifecycleStatus.ERROR
        initState == RuntimeInitState.UNINITIALIZED -> RuntimeLifecycleStatus.INSTALLED
        healthState == RuntimeHealthState.DEGRADED -> RuntimeLifecycleStatus.DEGRADED
        healthState == RuntimeHealthState.HEALTHY -> RuntimeLifecycleStatus.HEALTHY
        healthState == RuntimeHealthState.UNSUPPORTED -> RuntimeLifecycleStatus.UNSUPPORTED
        else -> RuntimeLifecycleStatus.INITIALIZED
    }

    fun canTransition(from: RuntimeLifecycleStatus, to: RuntimeLifecycleStatus): Boolean {
        if (from == to) return true
        return when (from) {
            RuntimeLifecycleStatus.NOT_INSTALLED -> to in setOf(
                RuntimeLifecycleStatus.INSTALLED,
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.UNSUPPORTED,
                RuntimeLifecycleStatus.ERROR,
            )
            RuntimeLifecycleStatus.INSTALLED -> to in setOf(
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.INITIALIZED,
                RuntimeLifecycleStatus.HEALTHY,
                RuntimeLifecycleStatus.DEGRADED,
                RuntimeLifecycleStatus.DISABLED,
                RuntimeLifecycleStatus.NOT_INSTALLED,
                RuntimeLifecycleStatus.UNSUPPORTED,
                RuntimeLifecycleStatus.ERROR,
            )
            RuntimeLifecycleStatus.INITIALIZING -> to in setOf(
                RuntimeLifecycleStatus.INITIALIZED,
                RuntimeLifecycleStatus.HEALTHY,
                RuntimeLifecycleStatus.DEGRADED,
                RuntimeLifecycleStatus.ERROR,
                RuntimeLifecycleStatus.UNSUPPORTED,
                RuntimeLifecycleStatus.INSTALLED,
            )
            RuntimeLifecycleStatus.INITIALIZED -> to in setOf(
                RuntimeLifecycleStatus.HEALTHY,
                RuntimeLifecycleStatus.DEGRADED,
                RuntimeLifecycleStatus.ERROR,
                RuntimeLifecycleStatus.DISABLED,
                RuntimeLifecycleStatus.NOT_INSTALLED,
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.INSTALLED,
            )
            RuntimeLifecycleStatus.HEALTHY -> to in setOf(
                RuntimeLifecycleStatus.DEGRADED,
                RuntimeLifecycleStatus.ERROR,
                RuntimeLifecycleStatus.DISABLED,
                RuntimeLifecycleStatus.NOT_INSTALLED,
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.INSTALLED,
            )
            RuntimeLifecycleStatus.DEGRADED -> to in setOf(
                RuntimeLifecycleStatus.HEALTHY,
                RuntimeLifecycleStatus.ERROR,
                RuntimeLifecycleStatus.DISABLED,
                RuntimeLifecycleStatus.NOT_INSTALLED,
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.INSTALLED,
            )
            RuntimeLifecycleStatus.ERROR -> to in setOf(
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.INITIALIZED,
                RuntimeLifecycleStatus.HEALTHY,
                RuntimeLifecycleStatus.DEGRADED,
                RuntimeLifecycleStatus.DISABLED,
                RuntimeLifecycleStatus.NOT_INSTALLED,
                RuntimeLifecycleStatus.UNSUPPORTED,
                RuntimeLifecycleStatus.INSTALLED,
            )
            RuntimeLifecycleStatus.DISABLED -> to in setOf(
                RuntimeLifecycleStatus.INSTALLED,
                RuntimeLifecycleStatus.INITIALIZING,
                RuntimeLifecycleStatus.NOT_INSTALLED,
            )
            RuntimeLifecycleStatus.UNSUPPORTED -> to in setOf(
                RuntimeLifecycleStatus.NOT_INSTALLED,
                RuntimeLifecycleStatus.INITIALIZING,
            )
        }
    }
}

data class ExtensionCompatibilityStatus(
    val isRunnable: Boolean,
    val ecosystemLevel: EcosystemCompatibilityLevel,
    val runtimeInstalled: Boolean,
    val runtimeStatus: RuntimeLifecycleStatus,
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

    fun requireApproved(manifest: ExtensionManifest) {
        if (!manifest.isApprovedByUser) {
            throw SecurityException("Extension '${manifest.name}' is not approved by user.")
        }
    }

    fun requirePermission(manifest: ExtensionManifest, permission: String) {
        requireApproved(manifest)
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
        allowPrivateLanForSelfHosted = false,
    ),
    private val lanOkHttpClient: OkHttpClient = okHttpClient,
) {
    private val rootDir: File by lazy {
        File(appContext.filesDir, "akari_extensions_sandbox").apply { mkdirs() }
    }

    fun resolvePrivateStorageDir(extensionId: String, version: String): File {
        val safeId = extensionId.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "ext" }
        val safeVersion = version.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "1.0.0" }
        val target = File(File(rootDir, safeId), safeVersion).canonicalFile
        val rootCanonical = rootDir.canonicalFile
        require(target.path.startsWith(rootCanonical.path + File.separator)) {
            "Path traversal blocked outside private extension sandbox."
        }
        return target.apply { mkdirs() }
    }

    fun resolveStagingDir(extensionId: String): File {
        val safeId = extensionId.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "ext" }
        val target = File(File(rootDir, ".staging"), safeId).canonicalFile
        val rootCanonical = rootDir.canonicalFile
        require(target.path.startsWith(rootCanonical.path + File.separator)) {
            "Path traversal blocked outside staging sandbox."
        }
        if (target.exists()) target.deleteRecursively()
        return target.apply { mkdirs() }
    }

    fun deleteExtensionStorage(extensionId: String) {
        val safeId = extensionId.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "ext" }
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
        extraHeaders: Map<String, String> = emptyMap(),
        retries: Int = 1,
    ): String {
        val check = NetworkSecurityUtils.validatePublicHttpsUrl(
            rawUrl = url,
            allowPrivateLanForSelfHosted = allowPrivateLan,
        )
        val initialUrl = when (check) {
            is UrlValidationResult.Valid -> check.normalizedUrl
            is UrlValidationResult.Rejected -> throw SecurityException("Blocked URL: ${check.reason}")
        }
        val initialHost = runCatching { java.net.URI(initialUrl).host?.lowercase().orEmpty() }.getOrDefault("")
        val client = if (allowPrivateLan) lanOkHttpClient else okHttpClient

        return withContext(Dispatchers.IO) {
            var lastError: Throwable? = null
            val attempts = retries.coerceIn(0, 2) + 1
            for (attempt in 1..attempts) {
                try {
                    var currentUrl = initialUrl
                    var currentHeaders = extraHeaders.filterKeys {
                        it.isNotBlank() && !it.contains('\n') && !it.contains('\r')
                    }
                    var redirects = 0
                    while (true) {
                        val currentHost = runCatching { java.net.URI(currentUrl).host?.lowercase().orEmpty() }.getOrDefault("")
                        NetworkSecurityUtils.validateResolvedAddresses(
                            host = currentHost,
                            allowPrivateLanForSelfHosted = allowPrivateLan,
                            dns = client.dns,
                        )

                        val reqBuilder = Request.Builder()
                            .url(currentUrl)
                            .header("User-Agent", "AKARI-Android/1.0")
                            .get()
                        currentHeaders.forEach { (k, v) -> reqBuilder.header(k, v) }

                        client.newCall(reqBuilder.build()).execute().use { resp ->
                            if (resp.code in REDIRECT_CODES) {
                                if (redirects >= MAX_REDIRECTS) {
                                    throw SecurityException("Too many HTTP redirects (>$MAX_REDIRECTS) blocked.")
                                }
                                val location = resp.header("Location")?.trim()
                                    ?.takeIf { it.isNotBlank() }
                                    ?: throw SecurityException("Redirect response missing Location header.")
                                val resolvedNext = runCatching {
                                    resp.request.url.toUri().resolve(location).toString()
                                }.getOrNull() ?: throw SecurityException("Malformed redirect URI.")
                                val redirectCheck = NetworkSecurityUtils.validatePublicHttpsUrl(
                                    rawUrl = resolvedNext,
                                    allowPrivateLanForSelfHosted = allowPrivateLan,
                                )
                                val nextValidUrl = when (redirectCheck) {
                                    is UrlValidationResult.Valid -> redirectCheck.normalizedUrl
                                    is UrlValidationResult.Rejected -> throw SecurityException(
                                        "Blocked redirect SSRF target: ${redirectCheck.reason}",
                                    )
                                }
                                val nextHost = runCatching { java.net.URI(nextValidUrl).host?.lowercase().orEmpty() }.getOrDefault("")
                                if (nextHost != initialHost) {
                                    currentHeaders = currentHeaders.filterKeys { key ->
                                        !key.equals("Authorization", ignoreCase = true) &&
                                            !key.equals("Cookie", ignoreCase = true) &&
                                            !key.equals("Proxy-Authorization", ignoreCase = true)
                                    }
                                }
                                currentUrl = nextValidUrl
                                redirects++
                                return@use
                            }

                            if (resp.code == 401 || resp.code == 403) {
                                throw SecurityException("Authentication failed (HTTP ${resp.code}) for ${manifest.name}.")
                            }
                            if (resp.code >= 500 && attempt < attempts) {
                                throw RetryableHttpException(resp.code)
                            }
                            if (!resp.isSuccessful) {
                                throw IllegalStateException("HTTP ${resp.code} from ${resp.request.url.host}")
                            }

                            val contentType = resp.header("Content-Type")?.lowercase().orEmpty()
                            if (contentType.isNotBlank() && isBinaryPayloadContentType(contentType)) {
                                throw SecurityException("Blocked binary/executable Content-Type '$contentType' for text fetch.")
                            }

                            val body = resp.body ?: return@withContext ""
                            val stream = body.byteStream()
                            val buf = ByteArray(8192)
                            var total = 0
                            val out = ByteArrayOutputStream()
                            while (true) {
                                val read = stream.read(buf)
                                if (read <= 0) break
                                total += read
                                if (total > maxBytes) {
                                    throw SecurityException("Response exceeded ${maxBytes / 1024} KB sandbox limit.")
                                }
                                out.write(buf, 0, read)
                            }
                            val decoded = out.toString(Charsets.UTF_8.name())
                            return@withContext if (decoded.startsWith('\uFEFF')) decoded.substring(1) else decoded
                        }
                    }
                } catch (err: Throwable) {
                    lastError = err
                    val shouldRetry = attempt < attempts && (err is RetryableHttpException || err is java.io.InterruptedIOException)
                    if (!shouldRetry) {
                        val safeMsg = KeystoreCryptoVault.redactSensitiveText(err.localizedMessage ?: err::class.simpleName.orEmpty())
                        if (err is SecurityException) throw SecurityException(safeMsg, err)
                        throw IllegalStateException(safeMsg, err)
                    }
                }
            }
            val safeMsg = KeystoreCryptoVault.redactSensitiveText(lastError?.localizedMessage ?: "Network fetch failed")
            throw IllegalStateException(safeMsg, lastError)
        }
    }

    private fun isBinaryPayloadContentType(contentType: String): Boolean {
        val mime = contentType.substringBefore(';').trim()
        if (mime.startsWith("text/") || mime.contains("json") || mime.contains("xml") || mime.contains("javascript")) {
            return false
        }
        return mime in BLOCKED_BINARY_MIME_TYPES || mime.startsWith("application/vnd.android")
    }

    private class RetryableHttpException(code: Int) : IllegalStateException("HTTP $code")

    companion object {
        private const val MAX_REDIRECTS = 3
        private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        private val BLOCKED_BINARY_MIME_TYPES = setOf(
            "application/octet-stream",
            "application/wasm",
            "application/vnd.android.package-archive",
            "application/x-msdownload",
            "application/java-archive",
            "application/zip",
        )
    }
}

class ExtensionCompatibilityResolver(
    private val runtimeStateRepository: RuntimeStateRepository,
    private val inProcessInitProvider: (String) -> RuntimeInitState = { RuntimeInitState.UNINITIALIZED },
) {
    companion object {
        val DOCUMENTED_RUNTIME_OVERRIDES: Map<String, Set<String>> = mapOf(
            "AKARI_JS" to setOf("quickjs_sandbox", "isolated_webview"),
            "AKARI_DOM" to setOf("declarative_jsoup", "isolated_webview"),
            "HAKUNEKO_JS" to setOf("quickjs_sandbox", "isolated_webview"),
            "SUMIDOKU_SERVER" to setOf("companion_server_bridge", "opds_atom_parser"),
        )

        fun isRuntimeAllowedForEcosystem(
            eco: akari.core.media.EcosystemDefinition,
            runtimeDesc: RuntimeDescriptor,
        ): Boolean {
            if (eco.id !in runtimeDesc.supportedEcosystemIds) return false
            if (runtimeDesc.id == eco.runtimeId) return true
            return runtimeDesc.id in DOCUMENTED_RUNTIME_OVERRIDES[eco.id].orEmpty()
        }
    }

    suspend fun resolve(manifest: ExtensionManifest): ExtensionCompatibilityStatus {
        val eco = EcosystemRegistry.findById(manifest.ecosystem)
            ?: return ExtensionCompatibilityStatus(
                isRunnable = false,
                ecosystemLevel = EcosystemCompatibilityLevel.UNSUPPORTED,
                runtimeInstalled = false,
                runtimeStatus = RuntimeLifecycleStatus.UNSUPPORTED,
                summary = "Unknown ecosystem '${manifest.ecosystem}'.",
            )

        if (manifest.runtimeId.isBlank()) {
            return ExtensionCompatibilityStatus(
                isRunnable = false,
                ecosystemLevel = eco.compatibilityLevel,
                runtimeInstalled = false,
                runtimeStatus = RuntimeLifecycleStatus.UNSUPPORTED,
                summary = "Manifest missing runtimeId mapping.",
            )
        }

        val runtimeDesc = ExtensionRuntimeRegistry.findById(manifest.runtimeId)
            ?: return ExtensionCompatibilityStatus(
                isRunnable = false,
                ecosystemLevel = eco.compatibilityLevel,
                runtimeInstalled = false,
                runtimeStatus = RuntimeLifecycleStatus.UNSUPPORTED,
                summary = "Unknown or unregistered runtime '${manifest.runtimeId}'.",
            )

        val runtimeMatchesEco = isRuntimeAllowedForEcosystem(eco, runtimeDesc)
        val state = runtimeStateRepository.getById(runtimeDesc.id)
        val installState = if (state != null) {
            RuntimeStateMachine.parseInstallState(state)
        } else if (runtimeDesc.isRequired) {
            RuntimeInstallState.INSTALLED
        } else {
            RuntimeInstallState.NOT_INSTALLED
        }
        val initState = RuntimeStateMachine.parseInitState(state, inProcessInitProvider(runtimeDesc.id))
        val healthState = RuntimeStateMachine.parseHealthState(state)
        val isEnabled = state?.isEnabled ?: true
        val effectiveStatus = RuntimeStateMachine.resolveEffectiveStatus(
            installState = installState,
            initState = initState,
            healthState = healthState,
            isEnabled = isEnabled,
        )
        val installed = installState == RuntimeInstallState.INSTALLED

        val formatExecutable = eco.extensionFormat != akari.core.media.ExtensionFormat.APK_MODULE &&
            eco.extensionFormat != akari.core.media.ExtensionFormat.WASM_MODULE

        val runtimeExecutable = runtimeDesc.capabilityLevel == RuntimeCapabilityLevel.FULL_EXECUTION ||
            runtimeDesc.capabilityLevel == RuntimeCapabilityLevel.LIMITED_BRIDGE

        val ecosystemExecutionEligible = eco.compatibilityLevel in setOf(
            EcosystemCompatibilityLevel.RUNTIME_AVAILABLE,
            EcosystemCompatibilityLevel.INSTALLABLE,
            EcosystemCompatibilityLevel.EXECUTION_VERIFIED,
            EcosystemCompatibilityLevel.FULLY_COMPATIBLE,
        )

        val requiredPermissions = when (runtimeDesc.kind) {
            RuntimeKind.QUICKJS_SANDBOX,
            RuntimeKind.DECLARATIVE_JSOUP,
            RuntimeKind.ISOLATED_WEBVIEW -> setOf(
                ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
                ExtensionPermissionManager.PERM_DOM_EXTRACT,
            )
            RuntimeKind.OPDS_ATOM_PARSER,
            RuntimeKind.COMPANION_SERVER_BRIDGE -> setOf(
                ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
            )
            else -> emptySet()
        }
        val hasRequiredPermissions = requiredPermissions.all { it in manifest.permissions }

        val runtimeReadyOrLazy = effectiveStatus in setOf(
            RuntimeLifecycleStatus.INSTALLED,
            RuntimeLifecycleStatus.INITIALIZED,
            RuntimeLifecycleStatus.HEALTHY,
            RuntimeLifecycleStatus.DEGRADED,
        )

        val runnable = runtimeMatchesEco &&
            formatExecutable &&
            runtimeExecutable &&
            ecosystemExecutionEligible &&
            hasRequiredPermissions &&
            installed &&
            isEnabled &&
            manifest.isApprovedByUser &&
            manifest.isEnabled &&
            manifest.healthStatus != "ISOLATED_DISABLED" &&
            manifest.healthStatus != "CATALOG_ONLY" &&
            runtimeReadyOrLazy

        val summary = when {
            !manifest.isApprovedByUser -> "Pending explicit user approval."
            !manifest.isEnabled -> "Extension disabled."
            manifest.healthStatus == "ISOLATED_DISABLED" -> "Extension auto-isolated due to repeated execution failures."
            !runtimeMatchesEco ->
                "Runtime '${runtimeDesc.id}' does not match ecosystem '${eco.name}' mapping '${eco.runtimeId}'."
            eco.extensionFormat == akari.core.media.ExtensionFormat.APK_MODULE ||
                eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR ->
                "APK DEX execution disabled by policy; use Suwayomi-Server or AI Builder."
            eco.extensionFormat == akari.core.media.ExtensionFormat.WASM_MODULE ||
                runtimeDesc.capabilityLevel == RuntimeCapabilityLevel.VALIDATION_ONLY ->
                "WASM runtime is validation-only; in-app WASM/WASI execution unsupported. Use Sumidoku server."
            runtimeDesc.capabilityLevel == RuntimeCapabilityLevel.CATALOG_ONLY ->
                "Runtime '${runtimeDesc.name}' is catalog metadata-only and cannot execute extensions."
            eco.compatibilityLevel == EcosystemCompatibilityLevel.UNSUPPORTED ->
                "Ecosystem '${eco.name}' format is unsupported for direct execution."
            eco.compatibilityLevel == EcosystemCompatibilityLevel.REGISTERED ||
                eco.compatibilityLevel == EcosystemCompatibilityLevel.CATALOG_AVAILABLE ->
                "Ecosystem '${eco.name}' is ${eco.compatibilityLevel.name.lowercase().replace('_', ' ')} only; adapt target site to AKARI_JS/AKARI_DOM to execute."
            !hasRequiredPermissions ->
                "Extension lacks required permissions (${requiredPermissions.joinToString()})."
            !installed -> "Runtime '${runtimeDesc.name}' is not installed."
            !isEnabled -> "Runtime '${runtimeDesc.name}' is disabled."
            effectiveStatus == RuntimeLifecycleStatus.ERROR ->
                "Runtime '${runtimeDesc.name}' reported an error: ${state?.lastError ?: "Check Runtime Manager"}"
            effectiveStatus == RuntimeLifecycleStatus.INSTALLED ->
                "Runtime '${runtimeDesc.name}' installed (lazy init on first use)."
            else -> "Ready via ${runtimeDesc.name} (${effectiveStatus.name})."
        }
        return ExtensionCompatibilityStatus(
            isRunnable = runnable,
            ecosystemLevel = eco.compatibilityLevel,
            runtimeInstalled = installed,
            runtimeStatus = effectiveStatus,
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
            lastError = KeystoreCryptoVault.redactSensitiveText(error.localizedMessage ?: error::class.simpleName.orEmpty()),
            enabled = if (isolate) false else manifest.isEnabled,
        )
    }

    suspend fun repairExtension(manifest: ExtensionManifest) {
        extensionRepository.updateHealth(
            id = manifest.id,
            status = "UNVERIFIED",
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
    private val json = kotlinx.serialization.json.Json { prettyPrint = true }

    suspend fun installOrUpdate(
        manifest: ExtensionManifest,
        packageFiles: Map<String, ByteArray> = emptyMap(),
    ): Result<ExtensionManifest> {
        if (!manifest.isApprovedByUser) {
            return Result.failure(SecurityException("Extension '${manifest.name}' requires explicit user approval before installation."))
        }
        val sec = ExtensionSecurityValidator.validate(manifest)
        if (!sec.isValid) {
            return Result.failure(SecurityException("Validation failed: ${sec.errors.joinToString("; ")}"))
        }

        val previous = extensionRepository.getById(manifest.id)
        val stagingDir = sandbox.resolveStagingDir(manifest.id)
        val targetDir = sandbox.resolvePrivateStorageDir(manifest.id, manifest.version)

        return runCatching {
            withContext(Dispatchers.IO) {
                File(stagingDir, "manifest.json").writeText(
                    json.encodeToString(ExtensionManifest.serializer(), manifest),
                )
                packageFiles.forEach { (relName, bytes) ->
                    val cleanRel = relName.replace('\\', '/').trimStart('/')
                    require(!cleanRel.contains("..") && !cleanRel.contains('\u0000') && cleanRel.isNotBlank()) {
                        "Unsafe path '$relName' blocked during package extraction."
                    }
                    val outFile = File(stagingDir, cleanRel).canonicalFile
                    require(outFile.path.startsWith(stagingDir.canonicalPath + File.separator)) {
                        "Path traversal blocked outside staging sandbox."
                    }
                    outFile.parentFile?.mkdirs()
                    outFile.writeBytes(bytes)
                }

                // Promote staging -> target atomically inside sandbox
                if (targetDir.exists()) {
                    targetDir.listFiles()?.forEach { it.deleteRecursively() }
                }
                stagingDir.copyRecursively(targetDir, overwrite = true)
                stagingDir.deleteRecursively()
            }
            extensionRepository.installApproved(manifest)
            manifest
        }.onFailure {
            runCatching { stagingDir.deleteRecursively() }
            if (previous == null) {
                runCatching { sandbox.deleteExtensionStorage(manifest.id) }
            }
        }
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
