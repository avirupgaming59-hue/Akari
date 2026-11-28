package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.Serializable
import java.net.URI

/**
 * A repository is a catalogue of extension metadata, not executable code.
 *
 * Akari must never load an APK, DEX, JavaScript, WASM, or other third-party payload
 * merely because a repository manifest references it. A reviewed runtime adapter
 * is required before an extension can be executed.
 */
@Serializable
data class UniversalRepositoryManifest(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val id: String,
    val name: String,
    val indexUrl: String,
    val ecosystems: Set<ExtensionEcosystem> = emptySet(),
    val contentTypes: Set<ExtensionContentType> = emptySet(),
    val websiteUrl: String? = null,
    val signingKeyFingerprint: String? = null,
    val extensionCatalogueUrl: String? = null,
    val mihonStoreIndexUrl: String? = null,
) {
    fun validate(): List<RepositoryIssue> = buildList {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            add(RepositoryIssue("schemaVersion", "Unsupported repository schema: $schemaVersion"))
        }
        if (!ID_PATTERN.matches(id)) {
            add(RepositoryIssue("id", "ID must be 2-128 characters using letters, digits, '.', '_' or '-'"))
        }
        if (name.isBlank() || name.length > MAX_NAME_LENGTH) {
            add(RepositoryIssue("name", "Repository name must contain 1-160 characters"))
        }
        if (!isHttpsUrl(indexUrl)) {
            add(RepositoryIssue("indexUrl", "Repository index must use a valid HTTPS URL"))
        }
        if (websiteUrl != null && !isHttpsUrl(websiteUrl)) {
            add(RepositoryIssue("websiteUrl", "Website must use a valid HTTPS URL"))
        }
        if (extensionCatalogueUrl != null && !isHttpsUrl(extensionCatalogueUrl)) {
            add(RepositoryIssue("extensionCatalogueUrl", "Extension catalogue must use a valid HTTPS URL"))
        }
        if (mihonStoreIndexUrl != null && !isHttpsUrl(mihonStoreIndexUrl)) {
            add(RepositoryIssue("mihonStoreIndexUrl", "Mihon store index must use a valid HTTPS URL"))
        }
        if (ecosystems.isEmpty()) {
            add(RepositoryIssue("ecosystems", "At least one extension ecosystem must be declared"))
        }
        if (contentTypes.isEmpty()) {
            add(RepositoryIssue("contentTypes", "At least one content type must be declared"))
        }
        if (signingKeyFingerprint != null && !FINGERPRINT_PATTERN.matches(signingKeyFingerprint)) {
            add(RepositoryIssue("signingKeyFingerprint", "Fingerprint must be a SHA-256 hex digest"))
        }
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        private val ID_PATTERN = Regex("[a-zA-Z0-9][a-zA-Z0-9._-]{1,127}")
        private val FINGERPRINT_PATTERN = Regex("(?i)[a-f0-9]{64}")
        const val MAX_NAME_LENGTH = 160

        private fun isHttpsUrl(value: String): Boolean = runCatching {
            val uri = URI(value)
            uri.scheme.equals("https", ignoreCase = true) &&
                !uri.host.isNullOrBlank() &&
                uri.userInfo == null
        }.getOrDefault(false)
    }
}

@Serializable
data class RepositoryIssue(val field: String, val message: String)

@Serializable
enum class RepositoryTrust {
    UNVERIFIED,
    USER_TRUSTED,
    SIGNATURE_VERIFIED,
    REVOKED,
}

@Serializable
data class UniversalRepository(
    val manifest: UniversalRepositoryManifest,
    val trust: RepositoryTrust = RepositoryTrust.UNVERIFIED,
    val enabled: Boolean = true,
    val addedAtEpochMillis: Long = 0L,
    val extensions: List<UniversalExtensionManifest> = emptyList(),
) {
    val id: String get() = manifest.id
}

/**
 * Compatibility is metadata-only. BRIDGED means a separately implemented,
 * reviewed adapter exists; it does not mean arbitrary foreign APKs are loadable.
 */
data class RepositoryCompatibility(
    val supportedEcosystems: Set<ExtensionEcosystem>,
    val supportedContentTypes: Set<ExtensionContentType>,
) {
    fun supports(repository: UniversalRepositoryManifest): Boolean =
        repository.ecosystems.any { it in supportedEcosystems } &&
            repository.contentTypes.any { it in supportedContentTypes }
}

sealed interface RepositoryAddResult {
    data class Added(val repository: UniversalRepository) : RepositoryAddResult
    data class Invalid(val issues: List<RepositoryIssue>) : RepositoryAddResult
    data object DuplicateId : RepositoryAddResult
    data object DuplicateUrl : RepositoryAddResult
}

/**
 * Thread-safe in-memory registry. Persistence belongs in the app data layer;
 * this class deliberately does not silently write preferences or files.
 */
class UniversalRepositoryRegistry {
    private val repositories = linkedMapOf<String, UniversalRepository>()

    @Synchronized
    fun add(manifest: UniversalRepositoryManifest, nowEpochMillis: Long): RepositoryAddResult {
        val issues = manifest.validate()
        if (issues.isNotEmpty()) return RepositoryAddResult.Invalid(issues)
        if (repositories.containsKey(manifest.id)) return RepositoryAddResult.DuplicateId
        if (repositories.values.any { it.manifest.indexUrl.equals(manifest.indexUrl, ignoreCase = true) }) {
            return RepositoryAddResult.DuplicateUrl
        }

        val repository = UniversalRepository(
            manifest = manifest,
            trust = RepositoryTrust.UNVERIFIED,
            enabled = false,
            addedAtEpochMillis = nowEpochMillis,
        )
        repositories[manifest.id] = repository
        return RepositoryAddResult.Added(repository)
    }

    @Synchronized
    fun getAll(): List<UniversalRepository> = repositories.values.toList()

    @Synchronized
    fun get(id: String): UniversalRepository? = repositories[id]

    /** Trust is always an explicit user action. */
    @Synchronized
    fun trustByUser(id: String): Boolean = update(id) {
        if (it.trust == RepositoryTrust.REVOKED) it else it.copy(trust = RepositoryTrust.USER_TRUSTED, enabled = true)
    }

    @Synchronized
    fun setEnabled(id: String, enabled: Boolean): Boolean = update(id) {
        it.copy(
            enabled =
            enabled && (it.trust == RepositoryTrust.USER_TRUSTED || it.trust == RepositoryTrust.SIGNATURE_VERIFIED),
        )
    }

    @Synchronized
    fun revoke(id: String): Boolean = update(id) {
        it.copy(trust = RepositoryTrust.REVOKED, enabled = false)
    }

    @Synchronized
    fun remove(id: String): Boolean = repositories.remove(id) != null

    @Synchronized
    private fun update(id: String, transform: (UniversalRepository) -> UniversalRepository): Boolean {
        val current = repositories[id] ?: return false
        repositories[id] = transform(current)
        return true
    }
}
