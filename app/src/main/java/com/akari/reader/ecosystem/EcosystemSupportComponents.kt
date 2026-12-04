package com.akari.reader.ecosystem

import android.util.LruCache
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.model.UniversalRepositoryManifest
import com.akari.reader.data.network.RepoFetchResult
import com.akari.reader.data.network.UniversalRepositoryClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap

/**
 * Bounded metadata repository manager handling add/remove/refresh/trust/cache safely.
 */
class EcosystemRepositoryManager(
    private val validator: EcosystemManifestValidator,
    private val httpClient: UniversalRepositoryClient = UniversalRepositoryClient(),
) {
    private val metadataCache = LruCache<String, List<UniversalExtensionManifest>>(64)

    fun validateNewRepository(
        manifest: UniversalRepositoryManifest,
        existing: List<UniversalRepository>,
    ): Result<UniversalRepository> {
        val issues = validator.validateRepository(manifest)
        if (issues.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(issues.joinToString("; ")))
        }
        if (existing.any { it.manifest.indexUrl.equals(manifest.indexUrl, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Repository URL already registered"))
        }
        return Result.success(
            UniversalRepository(
                manifest = manifest,
                trust = RepositoryTrust.UNVERIFIED,
                enabled = false,
            ),
        )
    }

    suspend fun refreshRepository(
        repo: UniversalRepository,
        adapterLookup: (ExtensionEcosystem) -> AkariUniversalEcosystemContract?,
    ): Result<UniversalRepository> {
        if (!repo.isTrustedAndEnabled()) {
            return Result.failure(IllegalStateException("Repository must be trusted and enabled before syncing"))
        }
        val url = repo.manifest.extensionCatalogueUrl ?: repo.manifest.indexUrl
        return when (val res = httpClient.fetchCatalogue(url, repo.manifest.signingKeyFingerprint)) {
            is RepoFetchResult.Failure -> Result.failure(IllegalStateException(res.reason))
            is RepoFetchResult.Success -> {
                val primaryEco = repo.manifest.ecosystems.firstOrNull() ?: ExtensionEcosystem.MIHON
                val valid = res.data.filter { ext ->
                    val adapter = adapterLookup(ext.ecosystem) ?: adapterLookup(primaryEco)
                    validator.validateExtension(ext).isEmpty() &&
                        (adapter == null || adapter.validatePackageManifest(ext).isEmpty())
                }
                metadataCache.put(repo.id, valid)
                Result.success(
                    repo.copy(
                        trust = if (res.signatureVerified) RepositoryTrust.SIGNATURE_VERIFIED else repo.trust,
                        lastSyncedEpochMillis = System.currentTimeMillis(),
                        extensions = valid,
                    ),
                )
            }
        }
    }

    fun getCachedManifests(repoId: String): List<UniversalExtensionManifest>? = metadataCache.get(repoId)

    fun cacheManifests(repoId: String, manifests: List<UniversalExtensionManifest>) {
        metadataCache.put(repoId, manifests)
    }

    fun clearCache() {
        metadataCache.evictAll()
    }
}

/**
 * Handles extension package validation, SHA-256 verification, duplicate detection,
 * update checks, and safe uninstall/reinstall without deleting user reading library data.
 */
class UniversalExtensionInstaller(
    private val validator: EcosystemManifestValidator,
) {
    private val installedStore = ConcurrentHashMap<String, InstalledExtensionState>()

    fun seedFromRepositories(repositories: List<UniversalRepository>) {
        repositories.forEach { repo ->
            repo.extensions.filter { it.installed }.forEach { ext ->
                installedStore.putIfAbsent(
                    ext.id,
                    InstalledExtensionState(
                        manifest = ext,
                        repositoryId = repo.id,
                        enabled = repo.isTrustedAndEnabled(),
                        sha256Digest = validator.computeManifestDigest(ext),
                    ),
                )
            }
        }
    }

    suspend fun install(
        manifest: UniversalExtensionManifest,
        repositoryId: String,
        adapter: AkariUniversalEcosystemContract,
        packageBytes: ByteArray? = null,
    ): Result<InstalledExtensionState> {
        val baseIssues = validator.validateExtension(manifest) + adapter.validatePackageManifest(manifest)
        if (baseIssues.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(baseIssues.joinToString("; ")))
        }
        val existing = installedStore[manifest.id]
        if (existing != null && compareSemver(existing.manifest.version, manifest.version) == 0) {
            return Result.failure(IllegalStateException("Duplicate extension '${manifest.id}' v${manifest.version} is already installed"))
        }
        val adapterInstall = adapter.installExtension(manifest.copy(installed = true), repositoryId, packageBytes)
        if (adapterInstall.isFailure) return adapterInstall

        val digest = if (packageBytes != null) {
            validator.computeSha256Hex(packageBytes)
        } else {
            validator.computeManifestDigest(manifest)
        }
        val state = adapterInstall.getOrThrow().copy(
            sha256Digest = digest,
            installedAtEpochMillis = existing?.installedAtEpochMillis ?: System.currentTimeMillis(),
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        installedStore[manifest.id] = state
        return Result.success(state)
    }

    fun checkUpdates(
        ecosystem: ExtensionEcosystem,
        remoteCatalogue: List<UniversalExtensionManifest>,
        adapter: AkariUniversalEcosystemContract,
    ): List<UpdateCheckResult.UpdateAvailable> {
        return installedStore.values
            .filter { it.manifest.ecosystem == ecosystem }
            .mapNotNull { installed ->
                when (val res = adapter.checkForUpdate(installed, remoteCatalogue)) {
                    is UpdateCheckResult.UpdateAvailable -> {
                        installedStore[installed.manifest.id] = installed.copy(
                            latestAvailableVersion = res.targetManifest.version,
                        )
                        res
                    }
                    else -> null
                }
            }
    }

    suspend fun uninstall(
        extensionId: String,
        adapter: AkariUniversalEcosystemContract,
    ): Result<Unit> {
        if (!installedStore.containsKey(extensionId)) {
            return Result.failure(IllegalStateException("Extension '$extensionId' is not installed"))
        }
        val res = adapter.uninstallExtension(extensionId)
        if (res.isSuccess) {
            installedStore.remove(extensionId)
        }
        return res
    }

    fun setEnabled(extensionId: String, enabled: Boolean): InstalledExtensionState? {
        val current = installedStore[extensionId] ?: return null
        val updated = current.copy(enabled = enabled)
        installedStore[extensionId] = updated
        return updated
    }

    fun listInstalled(ecosystem: ExtensionEcosystem? = null): List<InstalledExtensionState> {
        val all = ArrayList(installedStore.values)
        return if (ecosystem == null) all else all.filter { it.manifest.ecosystem == ecosystem }
    }
}

/**
 * Lazy runtime manager: initializes each ecosystem adapter only on demand,
 * enforces cancellation and isolated error containment, and disposes cleanly.
 */
class UniversalRuntimeManager(
    private val adapterFactory: (ExtensionEcosystem) -> AkariUniversalEcosystemContract,
) {
    private val loadedAdapters = ConcurrentHashMap<ExtensionEcosystem, AkariUniversalEcosystemContract>()
    private val initializedSet = ConcurrentHashMap.newKeySet<ExtensionEcosystem>()

    fun getOrCreateAdapter(ecosystem: ExtensionEcosystem): AkariUniversalEcosystemContract {
        return loadedAdapters.computeIfAbsent(ecosystem) { adapterFactory(it) }
    }

    suspend fun ensureInitialized(
        ecosystem: ExtensionEcosystem,
        config: EcosystemRuntimeConfig = EcosystemRuntimeConfig(),
    ): Result<AkariUniversalEcosystemContract> {
        val adapter = getOrCreateAdapter(ecosystem)
        if (ecosystem !in initializedSet) {
            val initResult = runCatching { adapter.initialize(config) }.getOrElse { Result.failure(it) }
            if (initResult.isFailure) {
                return Result.failure(initResult.exceptionOrNull()!!)
            }
            initializedSet.add(ecosystem)
        }
        return Result.success(adapter)
    }

    fun isInitialized(ecosystem: ExtensionEcosystem): Boolean = ecosystem in initializedSet

    fun disableEcosystem(ecosystem: ExtensionEcosystem) {
        loadedAdapters[ecosystem]?.let { adapter ->
            runCatching {
                adapter.cancelActiveRequests()
                adapter.dispose()
            }
        }
        initializedSet.remove(ecosystem)
    }

    fun disposeAll() {
        loadedAdapters.values.forEach { adapter ->
            runCatching {
                adapter.cancelActiveRequests()
                adapter.dispose()
            }
        }
        initializedSet.clear()
        loadedAdapters.clear()
    }
}

/**
 * Tracks live compatibility stage, errors, latency, and actionable recovery guidance per ecosystem.
 */
class EcosystemHealthMonitor(
    private val resolver: EcosystemCompatibilityResolver,
) {
    private val healthMap = MutableStateFlow<Map<ExtensionEcosystem, EcosystemHealthSnapshot>>(emptyMap())
    val snapshotsFlow: StateFlow<Map<ExtensionEcosystem, EcosystemHealthSnapshot>> = healthMap.asStateFlow()

    fun updateSnapshot(
        adapter: AkariUniversalEcosystemContract,
        initialized: Boolean,
        installedCount: Int,
        catalogCount: Int,
        updateCount: Int,
        verifiedNow: Boolean = false,
        latencyMs: Long? = null,
        error: String? = null,
        recoveryGuidance: String? = null,
    ) {
        healthMap.update { current ->
            val prev = current[adapter.descriptor.ecosystem]
            val draft = EcosystemHealthSnapshot(
                ecosystem = adapter.descriptor.ecosystem,
                stage = EcosystemCompatibilityStage.REGISTERED,
                initialized = initialized,
                installedCount = installedCount,
                catalogCount = catalogCount,
                updateCount = updateCount,
                lastVerifiedEpochMillis = if (verifiedNow && error == null) System.currentTimeMillis() else prev?.lastVerifiedEpochMillis,
                lastLatencyMs = latencyMs ?: prev?.lastLatencyMs,
                lastError = error,
                recoveryGuidance = recoveryGuidance,
            )
            val resolvedStage = resolver.resolveStage(adapter, draft)
            current + (adapter.descriptor.ecosystem to draft.copy(stage = resolvedStage))
        }
    }
}
