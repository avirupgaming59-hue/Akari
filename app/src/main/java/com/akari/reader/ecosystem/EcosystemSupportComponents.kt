package com.akari.reader.ecosystem

import android.util.LruCache
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.UniversalExtensionCataloguePayload
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.model.UniversalRepositoryManifest
import com.akari.reader.data.network.RepoFetchResult
import com.akari.reader.data.network.UniversalRepositoryClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

/**
 * Bounded metadata repository manager handling add/remove/refresh/trust/cache safely.
 * Supports both Akari universal catalogue JSON and ecosystem-native index formats
 * (`index.min.json`, `plugins.min.json`, `versioning.json`, `repo.json`, OPDS Atom).
 */
class EcosystemRepositoryManager(
    private val validator: EcosystemManifestValidator,
    private val httpClient: UniversalRepositoryClient = UniversalRepositoryClient(),
) {
    private val metadataCache = LruCache<String, List<UniversalExtensionManifest>>(64)
    private val json = Json { ignoreUnknownKeys = true }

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
        return when (val res = httpClient.fetchRawDocument(url, repo.manifest.signingKeyFingerprint)) {
            is RepoFetchResult.Failure -> Result.failure(IllegalStateException(res.reason))
            is RepoFetchResult.Success -> {
                val rawText = res.data.decodeToString()
                val primaryEco = repo.manifest.ecosystems.firstOrNull() ?: ExtensionEcosystem.MIHON

                val parsedManifests = runCatching {
                    val akariPayload = json.decodeFromString<UniversalExtensionCataloguePayload>(rawText)
                    if (akariPayload.extensions.isNotEmpty()) akariPayload.extensions else null
                }.getOrNull() ?: run {
                    val adapter = adapterLookup(primaryEco)
                        ?: return Result.failure(IllegalStateException("No adapter available for ${primaryEco.label}"))
                    adapter.validateRepositoryIndex(rawText).getOrElse { err ->
                        return Result.failure(IllegalStateException("Invalid ${primaryEco.label} repository payload: ${err.message}"))
                    }
                }

                val valid = parsedManifests.filter { ext ->
                    val adapter = adapterLookup(ext.ecosystem) ?: adapterLookup(primaryEco)
                    validator.validateExtension(ext).isEmpty() &&
                        (adapter == null || adapter.validatePackageManifest(ext).isEmpty())
                }
                if (parsedManifests.isNotEmpty() && valid.isEmpty()) {
                    return Result.failure(IllegalStateException("All extension manifests in repository failed validation"))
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
 * enable/disable toggling, transactional update rollback, and safe uninstall.
 */
class UniversalExtensionInstaller(
    private val validator: EcosystemManifestValidator,
) {
    private val installedStore = ConcurrentHashMap<String, InstalledExtensionState>()

    fun hydrate(items: List<InstalledExtensionState>) {
        items.forEach { state ->
            installedStore[state.manifest.id] = state
        }
    }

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
        expectedSha256: String? = null,
    ): Result<InstalledExtensionState> {
        val baseIssues = validator.validateExtension(manifest) + adapter.validatePackageManifest(manifest)
        if (baseIssues.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(baseIssues.joinToString("; ")))
        }
        val existing = installedStore[manifest.id]
        if (existing != null && compareSemver(existing.manifest.version, manifest.version) == 0) {
            return Result.failure(IllegalStateException("Duplicate extension '${manifest.id}' v${manifest.version} is already installed"))
        }

        val computedDigest = if (packageBytes != null) {
            validator.computeSha256Hex(packageBytes)
        } else {
            validator.computeManifestDigest(manifest)
        }
        if (!expectedSha256.isNullOrBlank() && !computedDigest.equals(expectedSha256.trim(), ignoreCase = true)) {
            if (existing != null) {
                installedStore[manifest.id] = existing.copy(lastError = "Update aborted & rolled back: SHA-256 mismatch")
            }
            return Result.failure(SecurityException("SHA-256 verification failed for '${manifest.id}' (rolled back cleanly)"))
        }

        val adapterInstall = adapter.installExtension(manifest.copy(installed = true), repositoryId, packageBytes)
        if (adapterInstall.isFailure) {
            if (existing != null) {
                // Transactional rollback: ensure prior working version remains active in both store & adapter
                installedStore[manifest.id] = existing.copy(
                    lastError = "Update to v${manifest.version} failed & rolled back: ${adapterInstall.exceptionOrNull()?.message}",
                )
                runCatching {
                    adapter.installExtension(existing.manifest.copy(installed = true), existing.repositoryId, null)
                    if (!existing.enabled) adapter.disableExtension(existing.manifest.id)
                }
            }
            return adapterInstall
        }

        val state = adapterInstall.getOrThrow().copy(
            sha256Digest = computedDigest,
            installedAtEpochMillis = existing?.installedAtEpochMillis ?: System.currentTimeMillis(),
            updatedAtEpochMillis = System.currentTimeMillis(),
            latestAvailableVersion = null,
            lastError = null,
        )
        installedStore[manifest.id] = state
        return Result.success(state)
    }

    suspend fun setEnabled(
        extensionId: String,
        enabled: Boolean,
        adapter: AkariUniversalEcosystemContract,
    ): Result<InstalledExtensionState> {
        val current = installedStore[extensionId]
            ?: return Result.failure(IllegalStateException("Extension '$extensionId' is not installed"))
        val adapterRes = if (enabled) {
            adapter.enableExtension(extensionId)
        } else {
            adapter.disableExtension(extensionId)
        }
        if (adapterRes.isFailure) return adapterRes
        val updated = current.copy(
            enabled = enabled,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        installedStore[extensionId] = updated
        return Result.success(updated)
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

    fun getInstalled(extensionId: String): InstalledExtensionState? = installedStore[extensionId]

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
 * Tracks live compatibility stage, verification evidence, configuration status,
 * connection state, errors, latency, and actionable recovery guidance per ecosystem.
 */
class EcosystemHealthMonitor(
    private val resolver: EcosystemCompatibilityResolver,
) {
    private val healthMap = MutableStateFlow<Map<ExtensionEcosystem, EcosystemHealthSnapshot>>(emptyMap())
    val snapshotsFlow: StateFlow<Map<ExtensionEcosystem, EcosystemHealthSnapshot>> = healthMap.asStateFlow()

    fun updateSnapshot(
        adapter: AkariUniversalEcosystemContract,
        config: EcosystemRuntimeConfig,
        initialized: Boolean,
        installedCount: Int,
        enabledCount: Int,
        catalogCount: Int,
        updateCount: Int,
        evidence: VerificationEvidence? = null,
        latencyMs: Long? = null,
        error: String? = null,
        recoveryGuidance: String? = null,
    ) {
        healthMap.update { current ->
            val prev = current[adapter.descriptor.ecosystem]
            val activeEvidence = evidence ?: prev?.verificationEvidence
            val isConfigured = if (adapter.descriptor.requiresUserConfiguration) config.hasConfiguredEndpoint else true
            val isLiveConnected = activeEvidence != null &&
                activeEvidence.failedChecks.isEmpty() &&
                error == null &&
                activeEvidence.passedChecks.any { it.startsWith("LIVE_INTEGRATION:") }

            val draft = EcosystemHealthSnapshot(
                ecosystem = adapter.descriptor.ecosystem,
                stage = EcosystemCompatibilityStage.REGISTERED_ONLY,
                initialized = initialized,
                configured = isConfigured,
                connected = isLiveConnected,
                installedCount = installedCount,
                enabledCount = enabledCount,
                catalogCount = catalogCount,
                updateCount = updateCount,
                lastVerifiedEpochMillis = activeEvidence?.lastVerificationTime ?: prev?.lastVerifiedEpochMillis,
                lastLatencyMs = latencyMs ?: prev?.lastLatencyMs,
                lastError = error,
                recoveryGuidance = recoveryGuidance,
                verificationEvidence = activeEvidence,
            )
            val resolvedStage = resolver.resolveStage(adapter, config, draft)
            current + (adapter.descriptor.ecosystem to draft.copy(stage = resolvedStage))
        }
    }

    fun hydratePersistedSnapshot(
        adapter: AkariUniversalEcosystemContract,
        config: EcosystemRuntimeConfig,
        evidence: VerificationEvidence,
        lastError: String?,
        recoveryGuidance: String?,
        lastLatencyMs: Long?,
        installedCount: Int,
        enabledCount: Int,
        catalogCount: Int,
        updateCount: Int,
    ) {
        updateSnapshot(
            adapter = adapter,
            config = config,
            initialized = false,
            installedCount = installedCount,
            enabledCount = enabledCount,
            catalogCount = catalogCount,
            updateCount = updateCount,
            evidence = evidence,
            latencyMs = lastLatencyMs,
            error = lastError,
            recoveryGuidance = recoveryGuidance,
        )
    }
}
