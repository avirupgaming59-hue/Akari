package eu.kanade.domain.base

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.source.universal.AkariSettingsValidator
import eu.kanade.tachiyomi.source.universal.AkariUniversalSettings
import eu.kanade.tachiyomi.source.universal.ExtensionContentType
import eu.kanade.tachiyomi.source.universal.ExtensionEcosystem
import eu.kanade.tachiyomi.source.universal.RepositoryAddResult
import eu.kanade.tachiyomi.source.universal.RepositoryIndexResult
import eu.kanade.tachiyomi.source.universal.RepositoryTrust
import eu.kanade.tachiyomi.source.universal.UniversalRepository
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryManifest
import eu.kanade.tachiyomi.source.universal.UniversalExtensionAdapterRegistry
import eu.kanade.tachiyomi.extension.MihonNativeExtensionAdapter
import eu.kanade.tachiyomi.extension.UniversalRepositoryIndexClient
import okhttp3.OkHttpClient
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val repositoryIndexClient = UniversalRepositoryIndexClient(OkHttpClient())

    val adapterRegistry = UniversalExtensionAdapterRegistry().apply {
        register(MihonNativeExtensionAdapter)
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
                    .take(500)
            }.getOrDefault(emptyList())
        },
    )

    fun addRepository(id: String, name: String, indexUrl: String): RepositoryAddResult {
        val manifest = UniversalRepositoryManifest(
            id = id.trim(),
            name = name.trim(),
            indexUrl = indexUrl.trim(),
            ecosystems = setOf(ExtensionEcosystem.MIHON),
            contentTypes = setOf(ExtensionContentType.MANGA),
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
                listOf(eu.kanade.tachiyomi.source.universal.RepositoryIssue("repositories", "Maximum 500 repositories reached")),
            )
        }

        val repository = UniversalRepository(
            manifest = manifest,
            trust = RepositoryTrust.UNVERIFIED,
            enabled = false,
            addedAtEpochMillis = System.currentTimeMillis(),
        )
        repositories.set(current + repository)
        return RepositoryAddResult.Added(repository)
    }

    /**
     * Fetches a metadata-only index and adds discovered manifests as untrusted entries.
     * No extension payload is downloaded or executed by this operation.
     */
    suspend fun syncRepositoryIndex(id: String): RepositoryIndexSyncResult {
        val source = repositories.get().firstOrNull { it.id.equals(id, ignoreCase = true) }
            ?: return RepositoryIndexSyncResult.Failed("Repository not found")
        if (source.trust == RepositoryTrust.REVOKED || !source.enabled) {
            return RepositoryIndexSyncResult.Failed("Trust and enable this repository before syncing")
        }

        return when (val result = repositoryIndexClient.fetch(source.manifest.indexUrl)) {
            is RepositoryIndexResult.Invalid ->
                RepositoryIndexSyncResult.Failed(result.issues.joinToString { it.message })
            is RepositoryIndexResult.Valid -> {
                // Re-check trust after the network request: the user may revoke or remove
                // the repository while the request is in flight.
                val latestSource = repositories.get().firstOrNull { it.id.equals(id, ignoreCase = true) }
                if (latestSource == null || latestSource.trust == RepositoryTrust.REVOKED || !latestSource.enabled) {
                    return RepositoryIndexSyncResult.Failed("Repository was removed, revoked, or disabled during sync")
                }

                val current = repositories.get().toMutableList()
                var added = 0
                var skipped = 0
                result.index.repositories.forEach { manifest ->
                    if (manifest.id.equals(source.id, ignoreCase = true) ||
                        current.any { it.id.equals(manifest.id, ignoreCase = true) } ||
                        current.any { it.manifest.indexUrl.equals(manifest.indexUrl, ignoreCase = true) }
                    ) {
                        skipped++
                    } else if (current.size < 500) {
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
                repositories.set(current)
                RepositoryIndexSyncResult.Success(added, skipped)
            }
        }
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

    fun removeRepository(id: String) {
        repositories.set(repositories.get().filterNot { it.id.equals(id, ignoreCase = true) })
    }

    private fun updateRepository(id: String, transform: (UniversalRepository) -> UniversalRepository) {
        repositories.set(repositories.get().map {
            if (it.id.equals(id, ignoreCase = true)) transform(it) else it
        })
    }
}

sealed interface RepositoryIndexSyncResult {
    data class Success(val added: Int, val skipped: Int) : RepositoryIndexSyncResult
    data class Failed(val reason: String) : RepositoryIndexSyncResult
}
