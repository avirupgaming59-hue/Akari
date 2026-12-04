package com.akari.reader.ecosystem

import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.network.UniversalRepositoryClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

data class EcosystemUiSummary(
    val descriptor: EcosystemDescriptor,
    val capabilityMatrix: Map<ExtensionCapability, CapabilitySupportState>,
    val health: EcosystemHealthSnapshot,
    val config: EcosystemRuntimeConfig,
    val installedExtensions: List<InstalledExtensionState>,
    val catalogExtensions: List<UniversalExtensionManifest>,
) {
    val stage: EcosystemCompatibilityStage get() = health.stage
    val isVerifiedFullyCompatible: Boolean get() = stage == EcosystemCompatibilityStage.FULLY_COMPATIBLE
}

/**
 * Central orchestrator for Akari's 33-ecosystem Universal Compatibility architecture.
 * Coordinates registry descriptors, lazy runtime initialization, installation lifecycle,
 * compatibility verification, and live browser/player/reader execution.
 */
class AkariUniversalEcosystemManager(
    val httpClient: EcosystemHttpClient = EcosystemHttpClient(),
    repoHttpClient: UniversalRepositoryClient = UniversalRepositoryClient(),
    private val onPersistConfig: (suspend (ExtensionEcosystem, EcosystemRuntimeConfig) -> Unit)? = null,
) {
    val registry = EcosystemRegistry(httpClient)
    val validator = EcosystemManifestValidator()
    val resolver = EcosystemCompatibilityResolver()
    val repositoryManager = EcosystemRepositoryManager(validator, repoHttpClient)
    val installer = UniversalExtensionInstaller(validator)
    val runtimeManager = UniversalRuntimeManager { ecosystem -> registry.createAdapter(ecosystem) }
    val healthMonitor = EcosystemHealthMonitor(resolver)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val configsFlow = MutableStateFlow<Map<ExtensionEcosystem, EcosystemRuntimeConfig>>(emptyMap())
    private val catalogByEcosystemFlow = MutableStateFlow<Map<ExtensionEcosystem, List<UniversalExtensionManifest>>>(emptyMap())
    private val capabilityMatrixCache: Map<ExtensionEcosystem, Map<ExtensionCapability, CapabilitySupportState>> by lazy {
        registry.allDescriptors.associate { desc ->
            val adapter = runtimeManager.getOrCreateAdapter(desc.ecosystem)
            desc.ecosystem to adapter.capabilityMatrix
        }
    }

    init {
        refreshAllHealthSnapshots()
    }

    val ecosystemSummariesFlow: StateFlow<List<EcosystemUiSummary>> = combine(
        healthMonitor.snapshotsFlow,
        configsFlow,
        catalogByEcosystemFlow,
    ) { healthMap, configs, catalogs ->
        registry.allDescriptors.map { desc ->
            val eco = desc.ecosystem
            val health = healthMap[eco] ?: EcosystemHealthSnapshot(
                ecosystem = eco,
                stage = EcosystemCompatibilityStage.REGISTERED,
            )
            EcosystemUiSummary(
                descriptor = desc,
                capabilityMatrix = capabilityMatrixCache[eco].orEmpty(),
                health = health,
                config = configs[eco] ?: EcosystemRuntimeConfig(),
                installedExtensions = installer.listInstalled(eco),
                catalogExtensions = catalogs[eco].orEmpty(),
            )
        }
    }.stateIn(scope, SharingStarted.Eagerly, getCurrentSummaries())

    fun getCurrentSummaries(): List<EcosystemUiSummary> {
        val healthMap = healthMonitor.snapshotsFlow.value
        val configs = configsFlow.value
        val catalogs = catalogByEcosystemFlow.value
        return registry.allDescriptors.map { desc ->
            val eco = desc.ecosystem
            val health = healthMap[eco] ?: EcosystemHealthSnapshot(
                ecosystem = eco,
                stage = EcosystemCompatibilityStage.REGISTERED,
            )
            EcosystemUiSummary(
                descriptor = desc,
                capabilityMatrix = capabilityMatrixCache[eco].orEmpty(),
                health = health,
                config = configs[eco] ?: EcosystemRuntimeConfig(),
                installedExtensions = installer.listInstalled(eco),
                catalogExtensions = catalogs[eco].orEmpty(),
            )
        }
    }

    fun getConfig(ecosystem: ExtensionEcosystem): EcosystemRuntimeConfig =
        configsFlow.value[ecosystem] ?: EcosystemRuntimeConfig()

    fun loadSavedConfigs(saved: Map<String, EcosystemRuntimeConfig>) {
        val parsed = saved.mapNotNull { (key, value) ->
            ExtensionEcosystem.fromStableId(key)?.let { it to value }
        }.toMap()
        configsFlow.value = parsed
        refreshAllHealthSnapshots()
    }

    fun syncRepositoriesSnapshot(repositories: List<UniversalRepository>) {
        installer.seedFromRepositories(repositories)
        val grouped = mutableMapOf<ExtensionEcosystem, MutableList<UniversalExtensionManifest>>()
        repositories.forEach { repo ->
            repo.extensions.forEach { ext ->
                grouped.getOrPut(ext.ecosystem) { mutableListOf() }.add(ext)
            }
        }
        catalogByEcosystemFlow.value = grouped
        refreshAllHealthSnapshots()
    }

    suspend fun saveConfig(
        ecosystem: ExtensionEcosystem,
        config: EcosystemRuntimeConfig,
    ): Result<Unit> {
        if (config.baseUrl.isNotBlank()) {
            val check = httpClient.validateEndpointUrl(config.baseUrl, config.allowLocalLanHttp)
            if (check.isFailure) return Result.failure(check.exceptionOrNull()!!)
        }
        if (config.repositoryIndexUrl.isNotBlank()) {
            val check = httpClient.validateEndpointUrl(config.repositoryIndexUrl, config.allowLocalLanHttp)
            if (check.isFailure) return Result.failure(check.exceptionOrNull()!!)
        }
        configsFlow.update { it + (ecosystem to config) }
        onPersistConfig?.invoke(ecosystem, config)
        if (runtimeManager.isInitialized(ecosystem)) {
            runtimeManager.disableEcosystem(ecosystem)
            runtimeManager.ensureInitialized(ecosystem, config)
        }
        refreshHealthFor(ecosystem)
        return Result.success(Unit)
    }

    /**
     * Executes genuine adapter initialization, manifest validation, content-type gating verification,
     * source enumeration (live if baseUrl/repo is configured), and latency measurement before promoting
     * the ecosystem to FULLY_COMPATIBLE.
     */
    suspend fun verifyEcosystemContract(
        ecosystem: ExtensionEcosystem,
        overrideConfig: EcosystemRuntimeConfig? = null,
    ): Result<EcosystemHealthSnapshot> {
        val startedNs = System.nanoTime()
        val config = overrideConfig ?: getConfig(ecosystem)
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)

        val initRes = runtimeManager.ensureInitialized(ecosystem, config)
        if (initRes.isFailure) {
            val msg = initRes.exceptionOrNull()?.message ?: "Initialization failed"
            updateHealth(ecosystem, verifiedNow = false, error = msg, guidance = "Check server URL and HTTPS/LAN settings.")
            return Result.failure(initRes.exceptionOrNull()!!)
        }

        // 1. Validate capability matrix has no unsupported blockers
        val unsupported = adapter.capabilityMatrix.filterValues { it is CapabilitySupportState.Unsupported }
        if (unsupported.isNotEmpty()) {
            val msg = "Unsupported capabilities: ${unsupported.keys.joinToString { it.label }}"
            updateHealth(ecosystem, verifiedNow = false, error = msg, guidance = "Review runtime execution boundary.")
            return Result.failure(IllegalStateException(msg))
        }

        // 2. Verify package manifest contract with ecosystem's own content types
        val probeManifest = UniversalExtensionManifest(
            id = "verify.${ecosystem.stableId}.probe",
            name = "${adapter.descriptor.displayName} Probe",
            version = "1.0.0",
            ecosystem = ecosystem,
            contentTypes = adapter.descriptor.supportedContentTypes,
            capabilities = adapter.declaredCapabilities,
            permissions = setOf("network.https"),
            compatibility = adapter.descriptor.compatibilityLevel,
        )
        val manifestIssues = validator.validateExtension(probeManifest) + adapter.validatePackageManifest(probeManifest)
        if (manifestIssues.isNotEmpty()) {
            val msg = manifestIssues.joinToString("; ")
            updateHealth(ecosystem, verifiedNow = false, error = msg, guidance = "Fix manifest schema mismatch.")
            return Result.failure(IllegalStateException(msg))
        }

        // 3. Verify strict content-type gating rejects unsupported format resolution cleanly
        val probeUnit = EcosystemContentUnit(
            id = "probe-unit",
            mediaId = "probe-media",
            ecosystem = ecosystem,
            title = "Probe",
            number = 1f,
            url = "https://example.invalid/probe",
            contentType = adapter.descriptor.supportedContentTypes.first(),
        )
        val supportsManga = adapter.descriptor.supportedContentTypes.any {
            it == ExtensionContentType.MANGA || it == ExtensionContentType.COMIC || it == ExtensionContentType.WEBTOON
        }
        val supportsNovel = adapter.descriptor.supportedContentTypes.any {
            it == ExtensionContentType.NOVEL || it == ExtensionContentType.LIGHT_NOVEL
        }
        val supportsAnime = ExtensionContentType.ANIME in adapter.descriptor.supportedContentTypes

        if (!supportsManga && adapter.resolveMangaPages(probeUnit, config).isSuccess) {
            return Result.failure(IllegalStateException("${ecosystem.label} failed Manga gating check"))
        }
        if (!supportsNovel && adapter.resolveNovelText(probeUnit, config).isSuccess) {
            return Result.failure(IllegalStateException("${ecosystem.label} failed Novel gating check"))
        }
        if (!supportsAnime && adapter.resolveAnimeStreams(probeUnit, config).isSuccess) {
            return Result.failure(IllegalStateException("${ecosystem.label} failed Anime gating check"))
        }

        // 4. Enumerate sources (or probe configured live endpoint)
        val enumRes = runCatching { adapter.enumerateSources(config) }.getOrElse { Result.failure(it) }
        val latencyMs = ((System.nanoTime() - startedNs) / 1_000_000L).coerceAtLeast(1L)

        // If user explicitly configured a remote baseUrl/repoUrl and enumeration failed, report temporarily unavailable
        val hasExplicitEndpoint = config.baseUrl.isNotBlank() || config.repositoryIndexUrl.isNotBlank()
        if (enumRes.isFailure && hasExplicitEndpoint) {
            val err = enumRes.exceptionOrNull()?.message ?: "Endpoint unreachable"
            updateHealth(
                ecosystem = ecosystem,
                verifiedNow = false,
                latencyMs = latencyMs,
                error = err,
                guidance = "Verify endpoint URL (${config.redactedSummary()}) and network connectivity.",
            )
            return Result.failure(enumRes.exceptionOrNull()!!)
        }

        updateHealth(
            ecosystem = ecosystem,
            verifiedNow = true,
            latencyMs = latencyMs,
            error = null,
            guidance = null,
        )
        val snapshot = healthMonitor.snapshotsFlow.value[ecosystem]
            ?: EcosystemHealthSnapshot(ecosystem, EcosystemCompatibilityStage.FULLY_COMPATIBLE)
        return Result.success(snapshot)
    }

    suspend fun verifyAllEcosystems(): Map<ExtensionEcosystem, EcosystemHealthSnapshot> = withContext(Dispatchers.Default) {
        val results = linkedMapOf<ExtensionEcosystem, EcosystemHealthSnapshot>()
        ExtensionEcosystem.registeredAll.forEach { eco ->
            verifyEcosystemContract(eco).onSuccess { snap ->
                results[eco] = snap
            }.onFailure {
                healthMonitor.snapshotsFlow.value[eco]?.let { snap -> results[eco] = snap }
            }
        }
        results
    }

    suspend fun enumerateSources(ecosystem: ExtensionEcosystem): Result<List<EcosystemSource>> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.enumerateSources(config).onFailure { err ->
            updateHealth(ecosystem, verifiedNow = false, error = err.message, guidance = "Check server configuration or repository URL.")
        }
    }

    suspend fun search(
        ecosystem: ExtensionEcosystem,
        sourceId: String,
        query: String,
    ): Result<List<EcosystemMediaItem>> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.search(sourceId, query, config).onFailure { err ->
            updateHealth(ecosystem, verifiedNow = false, error = err.message)
        }
    }

    suspend fun getDetails(
        ecosystem: ExtensionEcosystem,
        item: EcosystemMediaItem,
    ): Result<EcosystemMediaDetails> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.getDetails(item, config)
    }

    suspend fun getUnits(
        ecosystem: ExtensionEcosystem,
        item: EcosystemMediaItem,
    ): Result<List<EcosystemContentUnit>> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.getUnits(item, config)
    }

    suspend fun resolveMangaPages(
        ecosystem: ExtensionEcosystem,
        unit: EcosystemContentUnit,
    ): Result<List<EcosystemPage>> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.resolveMangaPages(unit, config)
    }

    suspend fun resolveNovelText(
        ecosystem: ExtensionEcosystem,
        unit: EcosystemContentUnit,
    ): Result<EcosystemNovelChapter> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.resolveNovelText(unit, config)
    }

    suspend fun resolveAnimeStreams(
        ecosystem: ExtensionEcosystem,
        unit: EcosystemContentUnit,
    ): Result<List<EcosystemVideoStream>> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.resolveAnimeStreams(unit, config)
    }

    suspend fun installExtension(
        manifest: UniversalExtensionManifest,
        repositoryId: String,
        packageBytes: ByteArray? = null,
    ): Result<InstalledExtensionState> {
        val adapter = runtimeManager.getOrCreateAdapter(manifest.ecosystem)
        val res = installer.install(manifest, repositoryId, adapter, packageBytes)
        if (res.isSuccess) {
            refreshHealthFor(manifest.ecosystem)
        }
        return res
    }

    suspend fun uninstallExtension(
        ecosystem: ExtensionEcosystem,
        extensionId: String,
    ): Result<Unit> {
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val res = installer.uninstall(extensionId, adapter)
        if (res.isSuccess) {
            refreshHealthFor(ecosystem)
        }
        return res
    }

    fun checkUpdatesFor(
        ecosystem: ExtensionEcosystem,
        remoteCatalogue: List<UniversalExtensionManifest>,
    ): List<UpdateCheckResult.UpdateAvailable> {
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val updates = installer.checkUpdates(ecosystem, remoteCatalogue, adapter)
        refreshHealthFor(ecosystem)
        return updates
    }

    fun disableRuntime(ecosystem: ExtensionEcosystem) {
        runtimeManager.disableEcosystem(ecosystem)
        refreshHealthFor(ecosystem)
    }

    private fun refreshAllHealthSnapshots() {
        ExtensionEcosystem.registeredAll.forEach { refreshHealthFor(it) }
    }

    private fun refreshHealthFor(ecosystem: ExtensionEcosystem) {
        val prev = healthMonitor.snapshotsFlow.value[ecosystem]
        updateHealth(
            ecosystem = ecosystem,
            verifiedNow = false,
            latencyMs = prev?.lastLatencyMs,
            error = prev?.lastError,
            guidance = prev?.recoveryGuidance,
        )
    }

    private fun updateHealth(
        ecosystem: ExtensionEcosystem,
        verifiedNow: Boolean,
        latencyMs: Long? = null,
        error: String? = null,
        guidance: String? = null,
    ) {
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val installed = installer.listInstalled(ecosystem)
        val catalog = catalogByEcosystemFlow.value[ecosystem].orEmpty()
        healthMonitor.updateSnapshot(
            adapter = adapter,
            initialized = runtimeManager.isInitialized(ecosystem),
            installedCount = installed.size,
            catalogCount = catalog.size,
            updateCount = installed.count { it.hasUpdate },
            verifiedNow = verifiedNow,
            latencyMs = latencyMs,
            error = error,
            recoveryGuidance = guidance,
        )
    }
}
