package eu.kanade.domain.base

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.extension.MihonNativeExtensionAdapter
import eu.kanade.tachiyomi.extension.UniversalRepositoryIndexClient
import eu.kanade.tachiyomi.network.NetworkHelper
import eu.kanade.tachiyomi.source.universal.AkariSettingsValidator
import eu.kanade.tachiyomi.source.universal.AkariUniversalSettings
import eu.kanade.tachiyomi.source.universal.ExtensionCatalogueResult
import eu.kanade.tachiyomi.source.universal.ExtensionContentType
import eu.kanade.tachiyomi.source.universal.ExtensionEcosystem
import eu.kanade.tachiyomi.source.universal.RepositoryAddResult
import eu.kanade.tachiyomi.source.universal.RepositoryIndexResult
import eu.kanade.tachiyomi.source.universal.RepositoryTrust
import eu.kanade.tachiyomi.source.universal.UniversalExtensionAdapterRegistry
import eu.kanade.tachiyomi.source.universal.UniversalRepository
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryManifest
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import mihon.domain.extension.repository.ExtensionStoreRepository
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

/**
 * Persistent app-facing storage for Akari's universal settings and repository metadata.
 * Repositories are metadata only; trusting a repository does not execute its payloads.
 */
@Inject
@SingleIn(AppScope::class)
class AkariUniversalPreferences(
    preferenceStore: PreferenceStore,
    networkHelper: NetworkHelper,
    private val extensionStoreRepository: ExtensionStoreRepository,
) {
    private val repositoryLock = Any()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val repositoryIndexClient = UniversalRepositoryIndexClient(networkHelper.client)

    val adapterRegistry = UniversalExtensionAdapterRegistry().apply {
        check(register(MihonNativeExtensionAdapter))
    }

    val settings: Preference<AkariUniversalSettings> = preferenceStore.getObjectFromString(
        key = "akari_universal_settings_v1",
        defaultValue = AkariUniversalSettings(),
        serializer = { json.encodeToString(AkariSettingsValidator.normalize(it)) },
        deserializer = {
            runCatching { AkariSettingsValidator.normalize(json.decodeFromString<AkariUniversalSettings>(it)) }
                .getOrDefault(AkariUniversalSettings())
        },
    )

    val repositories: Preference<List<UniversalRepository>> = preferenceStore.getObjectFromString(
        key = "akari_universal_repositories_v1",
        defaultValue = emptyList(),
        serializer = { json.encodeToString(it) },
        deserializer = {
            runCatching {
                json.decodeFromString<List<UniversalRepository>>(it)
                    .filter { repository -> repository.manifest.validate().isEmpty() }
                    .distinctBy { repository -> repository.id }
                    .map { repository ->
                        repository.copy(
                            extensions = repository.extensions.filter { extension -> extension.validate().isEmpty() },
                        )
                    }
                    .take(500)
            }.getOrDefault(emptyList())
        },
    )

    fun addRepository(
        id: String,
        name: String,
        indexUrl: String,
        extensionCatalogueUrl: String? = null,
        signingKeyFingerprint: String? = null,
        mihonStoreIndexUrl: String? = null,
    ): RepositoryAddResult = synchronized(repositoryLock) {
        val manifest = UniversalRepositoryManifest(
            id = id.trim(),
            name = name.trim(),
            indexUrl = indexUrl.trim(),
            ecosystems = setOf(ExtensionEcosystem.MIHON),
            contentTypes = setOf(ExtensionContentType.MANGA),
            signingKeyFingerprint = signingKeyFingerprint?.trim()?.takeIf(String::isNotEmpty),
            extensionCatalogueUrl = extensionCatalogueUrl?.trim()?.takeIf(String::isNotEmpty),
            mihonStoreIndexUrl = mihonStoreIndexUrl?.trim()?.takeIf(String::isNotEmpty),
        )
        val issues = manifest.validate()
        if (issues.isNotEmpty()) return RepositoryAddResult.Invalid(issues)

        val current = repositories.get()
        if (current.any { it.id.equals(manifest.id, ignoreCase = true) }) return RepositoryAddResult.DuplicateId
        if (current.any { it.manifest.indexUrl.equals(manifest.indexUrl, ignoreCase = true) }) {
            return RepositoryAddResult.DuplicateUrl
        }
        if (current.size >= 500) {
            return RepositoryAddResult.Invalid(
                listOf(
                    eu.kanade.tachiyomi.source.universal.RepositoryIssue(
                        "repositories",
                        "Maximum 500 repositories reached",
                    ),
                ),
            )
        }

        val repository = UniversalRepository(
            manifest = manifest,
            trust = RepositoryTrust.UNVERIFIED,
            enabled = false,
            addedAtEpochMillis = System.currentTimeMillis(),
        )
        repositories.set(current + repository)
        RepositoryAddResult.Added(repository)
    }

    /**
     * Fetches a metadata-only index and adds discovered manifests as untrusted entries.
     * No extension payload is downloaded or executed by this operation.
     */
    suspend fun syncRepositoryIndex(id: String): RepositoryIndexSyncResult {
        val source = synchronized(repositoryLock) {
            repositories.get().firstOrNull { it.id.equals(id, ignoreCase = true) }
        } ?: return RepositoryIndexSyncResult.Failed("Repository not found")
        if (!source.isTrustedAndEnabled()) {
            return RepositoryIndexSyncResult.Failed("Trust and enable this repository before syncing")
        }

        return when (
            val result = repositoryIndexClient.fetch(
                source.manifest.indexUrl,
                source.manifest.signingKeyFingerprint,
            )
        ) {
            is RepositoryIndexResult.Invalid ->
                RepositoryIndexSyncResult.Failed(result.issues.joinToString { it.message })
            is RepositoryIndexResult.Valid -> {
                synchronized(repositoryLock) {
                    val current = repositories.get().toMutableList()
                    val sourceIndex = current.indexOfFirst { it.id.equals(id, ignoreCase = true) }
                    val latestSource = current.getOrNull(sourceIndex)
                    if (latestSource == null ||
                        latestSource.manifest.indexUrl != source.manifest.indexUrl ||
                        latestSource.manifest.signingKeyFingerprint != source.manifest.signingKeyFingerprint ||
                        !latestSource.isTrustedAndEnabled()
                    ) {
                        return RepositoryIndexSyncResult.Failed(
                            "Repository was removed, changed, revoked, or disabled during sync",
                        )
                    }

                    var added = 0
                    var skipped = 0
                    result.index.repositories.forEach { manifest ->
                        if (manifest.id.equals(source.id, ignoreCase = true) ||
                            current.any { it.id.equals(manifest.id, ignoreCase = true) } ||
                            current.any { it.manifest.indexUrl.equals(manifest.indexUrl, ignoreCase = true) }
                        ) {
                            skipped++
                        } else if (current.size < MAX_REPOSITORIES) {
                            current += UniversalRepository(
                                manifest = manifest,
                                trust = RepositoryTrust.UNVERIFIED,
                                enabled = false,
                                addedAtEpochMillis = System.currentTimeMillis(),
                            )
                            added++
                        } else {
                            skipped++
                        }
                    }
                    if (result.signatureVerified) {
                        current[sourceIndex] = latestSource.copy(trust = RepositoryTrust.SIGNATURE_VERIFIED)
                    }
                    repositories.set(current)
                    RepositoryIndexSyncResult.Success(added, skipped, result.signatureVerified)
                }
            }
        }
    }

    suspend fun syncRepositoryCatalogue(id: String): RepositoryCatalogueSyncResult {
        val source = synchronized(repositoryLock) {
            repositories.get().firstOrNull { it.id.equals(id, ignoreCase = true) }
        } ?: return RepositoryCatalogueSyncResult.Failed("Repository not found")
        if (!source.isTrustedAndEnabled()) {
            return RepositoryCatalogueSyncResult.Failed("Trust and enable this repository before syncing")
        }
        val catalogueUrl = source.manifest.extensionCatalogueUrl
            ?: return RepositoryCatalogueSyncResult.Failed("Repository does not declare an extension catalogue")

        return when (
            val result = repositoryIndexClient.fetchCatalogue(
                catalogueUrl,
                source.manifest.signingKeyFingerprint,
                source.manifest,
            )
        ) {
            is ExtensionCatalogueResult.Invalid ->
                RepositoryCatalogueSyncResult.Failed(result.issues.joinToString { it.message })
            is ExtensionCatalogueResult.Valid -> synchronized(repositoryLock) {
                val current = repositories.get().toMutableList()
                val sourceIndex = current.indexOfFirst { it.id.equals(id, ignoreCase = true) }
                val latestSource = current.getOrNull(sourceIndex)
                if (latestSource == null ||
                    latestSource.manifest.indexUrl != source.manifest.indexUrl ||
                    latestSource.manifest.extensionCatalogueUrl != catalogueUrl ||
                    latestSource.manifest.signingKeyFingerprint != source.manifest.signingKeyFingerprint ||
                    !latestSource.isTrustedAndEnabled()
                ) {
                    return RepositoryCatalogueSyncResult.Failed(
                        "Repository was removed, changed, revoked, or disabled during sync",
                    )
                }
                current[sourceIndex] = latestSource.copy(
                    trust = if (result.signatureVerified) RepositoryTrust.SIGNATURE_VERIFIED else latestSource.trust,
                    extensions = result.catalogue.extensions,
                )
                repositories.set(current)
                RepositoryCatalogueSyncResult.Success(result.catalogue.extensions.size, result.signatureVerified)
            }
        }
    }

    suspend fun connectMihonStore(id: String): MihonStoreConnectionResult {
        val repository = synchronized(repositoryLock) {
            repositories.get().firstOrNull { it.id.equals(id, ignoreCase = true) }
        } ?: return MihonStoreConnectionResult.Failed("Repository not found")
        if (!repository.isTrustedAndEnabled()) {
            return MihonStoreConnectionResult.Failed(
                "Trust and enable this repository before connecting its Mihon store",
            )
        }
        if (ExtensionEcosystem.MIHON !in repository.manifest.ecosystems ||
            repository.manifest.contentTypes.none {
                it == ExtensionContentType.MANGA || it == ExtensionContentType.COMIC
            }
        ) {
            return MihonStoreConnectionResult.Failed("Repository does not declare compatible Mihon manga content")
        }
        val storeUrl = repository.manifest.mihonStoreIndexUrl
            ?: return MihonStoreConnectionResult.Failed("Repository does not declare a Mihon store index")
        if (extensionStoreRepository.getAll().any { it.indexUrl.equals(storeUrl, ignoreCase = true) }) {
            return MihonStoreConnectionResult.AlreadyConnected
        }
        return extensionStoreRepository.insert(storeUrl)
            .fold(
                onSuccess = { MihonStoreConnectionResult.Connected },
                onFailure = {
                    MihonStoreConnectionResult.Failed(it.message ?: "Could not connect Mihon extension store")
                },
            )
    }

    fun trustRepository(id: String) = updateRepository(id) {
        if (it.trust == RepositoryTrust.REVOKED) it else it.copy(trust = RepositoryTrust.USER_TRUSTED, enabled = true)
    }

    fun setRepositoryEnabled(id: String, enabled: Boolean) = updateRepository(id) {
        it.copy(
            enabled = enabled &&
                (it.trust == RepositoryTrust.USER_TRUSTED || it.trust == RepositoryTrust.SIGNATURE_VERIFIED),
        )
    }

    fun revokeRepository(id: String) = updateRepository(id) {
        it.copy(trust = RepositoryTrust.REVOKED, enabled = false)
    }

    fun removeRepository(id: String) = synchronized(repositoryLock) {
        repositories.set(repositories.get().filterNot { it.id.equals(id, ignoreCase = true) })
    }

    private fun updateRepository(id: String, transform: (UniversalRepository) -> UniversalRepository) =
        synchronized(repositoryLock) {
            repositories.set(
                repositories.get().map {
                    if (it.id.equals(id, ignoreCase = true)) transform(it) else it
                },
            )
        }

    private fun UniversalRepository.isTrustedAndEnabled() =
        enabled && (trust == RepositoryTrust.USER_TRUSTED || trust == RepositoryTrust.SIGNATURE_VERIFIED)

    private companion object {
        const val MAX_REPOSITORIES = 500
    }
}

sealed interface RepositoryIndexSyncResult {
    data class Success(
        val added: Int,
        val skipped: Int,
        val signatureVerified: Boolean = false,
    ) : RepositoryIndexSyncResult
    data class Failed(val reason: String) : RepositoryIndexSyncResult
}

sealed interface RepositoryCatalogueSyncResult {
    data class Success(val discovered: Int, val signatureVerified: Boolean) : RepositoryCatalogueSyncResult
    data class Failed(val reason: String) : RepositoryCatalogueSyncResult
}

sealed interface MihonStoreConnectionResult {
    data object Connected : MihonStoreConnectionResult
    data object AlreadyConnected : MihonStoreConnectionResult
    data class Failed(val reason: String) : MihonStoreConnectionResult
}
