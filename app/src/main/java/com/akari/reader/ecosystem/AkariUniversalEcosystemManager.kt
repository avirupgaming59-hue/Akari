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
    val isVerifiedFullyCompatible: Boolean get() = stage.isFullyCompatible
}

data class PersistedVerificationRecord(
    val ecosystem: ExtensionEcosystem,
    val evidence: VerificationEvidence,
    val lastError: String?,
    val recoveryGuidance: String?,
    val lastLatencyMs: Long?,
)

/**
 * Central orchestrator for Akari's 33-ecosystem Universal Compatibility architecture.
 * Coordinates registry descriptors, lazy runtime initialization, installation lifecycle,
 * enable/disable state, update rollback, multi-layer compatibility verification, and live browsing.
 */
class AkariUniversalEcosystemManager(
    val httpClient: EcosystemHttpClient = EcosystemHttpClient(),
    repoHttpClient: UniversalRepositoryClient = UniversalRepositoryClient(),
    private val onPersistConfig: (suspend (ExtensionEcosystem, EcosystemRuntimeConfig) -> Unit)? = null,
    private val onPersistExtension: (suspend (InstalledExtensionState) -> Unit)? = null,
    private val onDeleteExtension: (suspend (String) -> Unit)? = null,
    private val onPersistVerification: (suspend (EcosystemHealthSnapshot) -> Unit)? = null,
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
    private val installedRevisionFlow = MutableStateFlow(0L)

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
        installedRevisionFlow,
    ) { healthMap, configs, catalogs, _ ->
        registry.allDescriptors.map { desc ->
            val eco = desc.ecosystem
            val health = healthMap[eco] ?: EcosystemHealthSnapshot(
                ecosystem = eco,
                stage = EcosystemCompatibilityStage.REGISTERED_ONLY,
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
                stage = EcosystemCompatibilityStage.REGISTERED_ONLY,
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

    suspend fun hydratePersistedState(
        extensions: List<InstalledExtensionState>,
        verifications: List<PersistedVerificationRecord>,
    ) {
        installer.hydrate(extensions)
        extensions.forEach { state ->
            val adapter = runtimeManager.getOrCreateAdapter(state.manifest.ecosystem)
            adapter.installExtension(state.manifest.copy(installed = true), state.repositoryId, null)
            if (!state.enabled) {
                adapter.disableExtension(state.manifest.id)
            }
        }
        verifications.forEach { record ->
            val eco = record.ecosystem
            val adapter = runtimeManager.getOrCreateAdapter(eco)
            val installed = installer.listInstalled(eco)
            val catalog = catalogByEcosystemFlow.value[eco].orEmpty()
            healthMonitor.hydratePersistedSnapshot(
                adapter = adapter,
                config = getConfig(eco),
                evidence = record.evidence,
                lastError = record.lastError,
                recoveryGuidance = record.recoveryGuidance,
                lastLatencyMs = record.lastLatencyMs,
                installedCount = installed.size,
                enabledCount = installed.count { it.enabled },
                catalogCount = catalog.size,
                updateCount = installed.count { it.hasUpdate },
            )
        }
        installedRevisionFlow.update { it + 1 }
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
        installedRevisionFlow.update { it + 1 }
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
     * Multi-layer truthful verification:
     * 1. STATIC_CONTRACT: capability matrix & manifest schema checks.
     * 2. RUNTIME_LIFECYCLE: adapter initialization & URL boundary checks.
     * 3. PROTOCOL_PARSING: native index parser fixture + strict cross-content negative gating.
     * 4. LIVE_INTEGRATION: requires configured endpoint (or official public API) and live response.
     * Never promotes unconfigured or unreachable ecosystems to NATIVE_FULL / BRIDGED_FULL.
     */
    suspend fun verifyEcosystemContract(
        ecosystem: ExtensionEcosystem,
        overrideConfig: EcosystemRuntimeConfig? = null,
        verifyLive: Boolean = true,
    ): Result<EcosystemHealthSnapshot> {
        val startedNs = System.nanoTime()
        val config = overrideConfig ?: getConfig(ecosystem)
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val desc = adapter.descriptor
        val passed = mutableListOf<String>()
        val failed = mutableListOf<String>()
        val skipped = mutableListOf<String>()

        suspend fun failWithEvidence(
            layer: VerificationLayer,
            errorMsg: String,
            guidance: String,
            type: VerificationType,
            cause: Throwable,
        ): Result<EcosystemHealthSnapshot> {
            failed += "${layer.name}: $errorMsg"
            val latencyMs = ((System.nanoTime() - startedNs) / 1_000_000L).coerceAtLeast(1L)
            val evidence = VerificationEvidence(
                ecosystemStableId = desc.stableId,
                lastVerificationTime = System.currentTimeMillis(),
                verificationType = type,
                passedChecks = passed.toList(),
                failedChecks = failed.toList(),
                skippedChecks = skipped.toList(),
                requiredConfiguration = desc.requiredConfiguration,
                lastError = errorMsg,
                evidenceSummary = "Failed at ${layer.label}: $errorMsg",
                adapterVersion = desc.adapterVersion,
                protocolVersion = desc.protocolVersion,
            )
            updateHealth(
                ecosystem = ecosystem,
                configOverride = config,
                evidence = evidence,
                latencyMs = latencyMs,
                error = errorMsg,
                guidance = guidance,
            )
            healthMonitor.snapshotsFlow.value[ecosystem]?.let { onPersistVerification?.invoke(it) }
            return Result.failure(cause)
        }

        // Layer 1: Static contract & manifest schema validation
        val blockedOrUnsupported = adapter.capabilityMatrix.filterValues {
            it is CapabilitySupportState.Unsupported || it is CapabilitySupportState.Blocked
        }
        if (blockedOrUnsupported.isNotEmpty()) {
            val msg = "Blocked/Unsupported capabilities: ${blockedOrUnsupported.keys.joinToString { it.label }}"
            return failWithEvidence(
                VerificationLayer.STATIC_CONTRACT,
                msg,
                "Review runtime execution boundary.",
                VerificationType.STATIC_AND_CONTRACT,
                IllegalStateException(msg),
            )
        }

        val probeManifest = UniversalExtensionManifest(
            id = "verify.${ecosystem.stableId}.probe",
            name = "${desc.displayName} Probe",
            version = "1.0.0",
            ecosystem = ecosystem,
            contentTypes = desc.supportedContentTypes,
            capabilities = adapter.declaredCapabilities,
            permissions = setOf("network.https"),
            compatibility = desc.compatibilityLevel,
        )
        val manifestIssues = validator.validateExtension(probeManifest) + adapter.validatePackageManifest(probeManifest)
        if (manifestIssues.isNotEmpty()) {
            val msg = manifestIssues.joinToString("; ")
            return failWithEvidence(
                VerificationLayer.STATIC_CONTRACT,
                msg,
                "Fix manifest schema mismatch.",
                VerificationType.STATIC_AND_CONTRACT,
                IllegalStateException(msg),
            )
        }
        passed += "STATIC_CONTRACT: descriptor, capability matrix, and manifest schema valid"

        // Layer 2: Runtime lifecycle initialization
        val initRes = runtimeManager.ensureInitialized(ecosystem, config)
        if (initRes.isFailure) {
            val err = initRes.exceptionOrNull()!!
            return failWithEvidence(
                VerificationLayer.RUNTIME_LIFECYCLE,
                err.message ?: "Initialization failed",
                "Check server URL and HTTPS/LAN security settings.",
                VerificationType.RUNTIME_AND_PROTOCOL,
                err,
            )
        }
        passed += "RUNTIME_LIFECYCLE: adapter initialized cleanly"

        // Layer 3: Protocol parser fixture & cross-content negative gating (no external domains)
        val fixturePayload = protocolFixtureFor(ecosystem)
        val parsedFixture = adapter.validateRepositoryIndex(fixturePayload)
        if (parsedFixture.isFailure || parsedFixture.getOrNull().isNullOrEmpty()) {
            val msg = parsedFixture.exceptionOrNull()?.message ?: "Repository index fixture failed to parse"
            return failWithEvidence(
                VerificationLayer.PROTOCOL_PARSING,
                msg,
                "Verify ${desc.packageFormat} parser compatibility.",
                VerificationType.RUNTIME_AND_PROTOCOL,
                IllegalStateException(msg),
            )
        }

        val probeUnit = EcosystemContentUnit(
            id = "akari-probe-unit",
            mediaId = "akari-probe-media",
            ecosystem = ecosystem,
            title = "Probe",
            number = 1f,
            url = "akari-probe://unit/1",
            contentType = desc.supportedContentTypes.first(),
        )
        val supportsManga = desc.supportedContentTypes.any {
            it == ExtensionContentType.MANGA || it == ExtensionContentType.COMIC || it == ExtensionContentType.WEBTOON
        }
        val supportsNovel = desc.supportedContentTypes.any {
            it == ExtensionContentType.NOVEL || it == ExtensionContentType.LIGHT_NOVEL
        }
        val supportsAnime = ExtensionContentType.ANIME in desc.supportedContentTypes

        if (!supportsManga && adapter.resolveMangaPages(probeUnit, config).isSuccess) {
            val msg = "${ecosystem.label} failed Manga gating check"
            return failWithEvidence(VerificationLayer.PROTOCOL_PARSING, msg, "Enforce content-type boundary.", VerificationType.RUNTIME_AND_PROTOCOL, IllegalStateException(msg))
        }
        if (!supportsNovel && adapter.resolveNovelText(probeUnit, config).isSuccess) {
            val msg = "${ecosystem.label} failed Novel gating check"
            return failWithEvidence(VerificationLayer.PROTOCOL_PARSING, msg, "Enforce content-type boundary.", VerificationType.RUNTIME_AND_PROTOCOL, IllegalStateException(msg))
        }
        if (!supportsAnime && adapter.resolveAnimeStreams(probeUnit, config).isSuccess) {
            val msg = "${ecosystem.label} failed Anime gating check"
            return failWithEvidence(VerificationLayer.PROTOCOL_PARSING, msg, "Enforce content-type boundary.", VerificationType.RUNTIME_AND_PROTOCOL, IllegalStateException(msg))
        }
        passed += "PROTOCOL_PARSING: ${desc.packageFormat} parsed (${parsedFixture.getOrThrow().size} entry) & gating verified"

        // Layer 4: Live integration check (requires actual endpoint or official public API)
        if (!verifyLive) {
            skipped += "LIVE_INTEGRATION: live endpoint check skipped by caller"
            val latencyMs = ((System.nanoTime() - startedNs) / 1_000_000L).coerceAtLeast(1L)
            val evidence = VerificationEvidence(
                ecosystemStableId = desc.stableId,
                lastVerificationTime = System.currentTimeMillis(),
                verificationType = VerificationType.RUNTIME_AND_PROTOCOL,
                passedChecks = passed,
                failedChecks = failed,
                skippedChecks = skipped,
                requiredConfiguration = desc.requiredConfiguration,
                evidenceSummary = "Protocol verified; live integration not run",
                adapterVersion = desc.adapterVersion,
                protocolVersion = desc.protocolVersion,
            )
            updateHealth(ecosystem, configOverride = config, evidence = evidence, latencyMs = latencyMs)
            val snap = healthMonitor.snapshotsFlow.value.getValue(ecosystem)
            onPersistVerification?.invoke(snap)
            return Result.success(snap)
        }

        if (desc.requiresUserConfiguration && !config.hasConfiguredEndpoint) {
            val missingList = desc.requiredConfiguration.ifEmpty { listOf("Server or Bridge HTTPS URL") }
            skipped += "LIVE_INTEGRATION: requires configuration (${missingList.joinToString()})"
            val latencyMs = ((System.nanoTime() - startedNs) / 1_000_000L).coerceAtLeast(1L)
            val partialNote = if (ecosystem == ExtensionEcosystem.WEB_API) {
                "Local CBZ/ZIP/TXT import works offline; configure remote RSS/Atom/JSON Feed URL for full live sync."
            } else {
                "Configure ${missingList.joinToString()} to enable live verification."
            }
            val evidence = VerificationEvidence(
                ecosystemStableId = desc.stableId,
                lastVerificationTime = System.currentTimeMillis(),
                verificationType = VerificationType.RUNTIME_AND_PROTOCOL,
                passedChecks = passed,
                failedChecks = failed,
                skippedChecks = skipped,
                requiredConfiguration = missingList,
                evidenceSummary = partialNote,
                adapterVersion = desc.adapterVersion,
                protocolVersion = desc.protocolVersion,
            )
            updateHealth(
                ecosystem = ecosystem,
                configOverride = config,
                evidence = evidence,
                latencyMs = latencyMs,
                error = null,
                guidance = partialNote,
            )
            val snap = healthMonitor.snapshotsFlow.value.getValue(ecosystem)
            onPersistVerification?.invoke(snap)
            return Result.success(snap)
        }

        val enumRes = runCatching { adapter.enumerateSources(config) }.getOrElse { Result.failure(it) }
        val latencyMs = ((System.nanoTime() - startedNs) / 1_000_000L).coerceAtLeast(1L)
        if (enumRes.isFailure) {
            val err = enumRes.exceptionOrNull()!!
            return failWithEvidence(
                layer = VerificationLayer.LIVE_INTEGRATION,
                errorMsg = err.message ?: "Live endpoint unreachable",
                guidance = "Verify endpoint URL (${config.redactedSummary()}), credentials, and network connectivity.",
                type = VerificationType.LIVE_ENDPOINT,
                cause = err,
            )
        }

        val sources = enumRes.getOrThrow()
        passed += "LIVE_INTEGRATION: endpoint verified (${sources.size} source(s) enumerated)"
        val evidence = VerificationEvidence(
            ecosystemStableId = desc.stableId,
            lastVerificationTime = System.currentTimeMillis(),
            verificationType = VerificationType.FULL_PIPELINE,
            passedChecks = passed,
            failedChecks = emptyList(),
            skippedChecks = emptyList(),
            requiredConfiguration = desc.requiredConfiguration,
            evidenceSummary = "Verified ${desc.compatibilityLevel.label} integration via ${sources.firstOrNull()?.name ?: desc.displayName}",
            adapterVersion = desc.adapterVersion,
            protocolVersion = desc.protocolVersion,
        )
        updateHealth(
            ecosystem = ecosystem,
            configOverride = config,
            evidence = evidence,
            latencyMs = latencyMs,
            error = null,
            guidance = null,
        )
        val snapshot = healthMonitor.snapshotsFlow.value.getValue(ecosystem)
        onPersistVerification?.invoke(snapshot)
        return Result.success(snapshot)
    }

    suspend fun verifyAllEcosystems(verifyLive: Boolean = true): Map<ExtensionEcosystem, EcosystemHealthSnapshot> = withContext(Dispatchers.Default) {
        val results = linkedMapOf<ExtensionEcosystem, EcosystemHealthSnapshot>()
        ExtensionEcosystem.registeredAll.forEach { eco ->
            verifyEcosystemContract(eco, verifyLive = verifyLive).onSuccess { snap ->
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
            updateHealth(ecosystem, error = err.message, guidance = "Check server configuration or repository URL.")
        }
    }

    suspend fun search(
        ecosystem: ExtensionEcosystem,
        sourceId: String,
        query: String,
        page: Int = 1,
    ): Result<List<EcosystemMediaItem>> {
        val config = getConfig(ecosystem)
        val adapter = runtimeManager.ensureInitialized(ecosystem, config).getOrElse {
            return Result.failure(it)
        }
        return adapter.search(sourceId, query, config, page).onFailure { err ->
            updateHealth(ecosystem, error = err.message, guidance = "Check server connectivity and search parameters.")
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
        expectedSha256: String? = null,
    ): Result<InstalledExtensionState> {
        val adapter = runtimeManager.getOrCreateAdapter(manifest.ecosystem)
        val res = installer.install(manifest, repositoryId, adapter, packageBytes, expectedSha256)
        res.onSuccess { state ->
            onPersistExtension?.invoke(state)
            installedRevisionFlow.update { it + 1 }
            refreshHealthFor(manifest.ecosystem)
        }.onFailure {
            // Ensure any rolled-back error state persists if update failed
            installer.getInstalled(manifest.id)?.let { current ->
                onPersistExtension?.invoke(current)
            }
            installedRevisionFlow.update { it + 1 }
            refreshHealthFor(manifest.ecosystem)
        }
        return res
    }

    suspend fun enableExtension(
        ecosystem: ExtensionEcosystem,
        extensionId: String,
    ): Result<InstalledExtensionState> {
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val res = installer.setEnabled(extensionId, enabled = true, adapter = adapter)
        res.onSuccess { state ->
            onPersistExtension?.invoke(state)
            installedRevisionFlow.update { it + 1 }
            refreshHealthFor(ecosystem)
        }
        return res
    }

    suspend fun disableExtension(
        ecosystem: ExtensionEcosystem,
        extensionId: String,
    ): Result<InstalledExtensionState> {
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val res = installer.setEnabled(extensionId, enabled = false, adapter = adapter)
        res.onSuccess { state ->
            onPersistExtension?.invoke(state)
            installedRevisionFlow.update { it + 1 }
            refreshHealthFor(ecosystem)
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
            onDeleteExtension?.invoke(extensionId)
            installedRevisionFlow.update { it + 1 }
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
        installedRevisionFlow.update { it + 1 }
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
            evidence = prev?.verificationEvidence,
            latencyMs = prev?.lastLatencyMs,
            error = prev?.lastError,
            guidance = prev?.recoveryGuidance,
        )
    }

    private fun updateHealth(
        ecosystem: ExtensionEcosystem,
        configOverride: EcosystemRuntimeConfig? = null,
        evidence: VerificationEvidence? = null,
        latencyMs: Long? = null,
        error: String? = null,
        guidance: String? = null,
    ) {
        val adapter = runtimeManager.getOrCreateAdapter(ecosystem)
        val config = configOverride ?: getConfig(ecosystem)
        val installed = installer.listInstalled(ecosystem)
        val catalog = catalogByEcosystemFlow.value[ecosystem].orEmpty()
        healthMonitor.updateSnapshot(
            adapter = adapter,
            config = config,
            initialized = runtimeManager.isInitialized(ecosystem),
            installedCount = installed.size,
            enabledCount = installed.count { it.enabled },
            catalogCount = catalog.size,
            updateCount = installed.count { it.hasUpdate },
            evidence = evidence,
            latencyMs = latencyMs,
            error = error,
            recoveryGuidance = guidance,
        )
    }

    private fun protocolFixtureFor(ecosystem: ExtensionEcosystem): String = when (ecosystem) {
        ExtensionEcosystem.MIHON,
        ExtensionEcosystem.TACHIYOMI_SY,
        ExtensionEcosystem.TACHIYOMI_J2K,
        ExtensionEcosystem.YOKAI,
        ExtensionEcosystem.KOMIKKU,
        ExtensionEcosystem.TACHIMANGA,
        ExtensionEcosystem.SUWAYOMI,
        ExtensionEcosystem.ANIYOMI,
        ExtensionEcosystem.DANTOTSU,
        -> """[{"pkg":"probe.${ecosystem.stableId}.fixture","name":"Fixture","lang":"en","version":"1.0.0"}]"""

        ExtensionEcosystem.MANGAYOMI ->
            """[{"id":"mangayomi.fixture","name":"Fixture","lang":"en","version":"1.0.0","itemType":0}]"""

        ExtensionEcosystem.AIDOKU ->
            """{"sources":[{"id":"aidoku.fixture","name":"Fixture","lang":"en","version":"1.0.0"}]}"""

        ExtensionEcosystem.PAPERBACK ->
            """{"sources":[{"id":"fixture","name":"Fixture","version":"1.0.0"}]}"""

        ExtensionEcosystem.LNREADER ->
            """[{"id":"fixture","name":"Fixture","lang":"en","version":"1.0.0"}]"""

        ExtensionEcosystem.SHOSETSU ->
            """{"scripts":[{"id":"fixture","name":"Fixture","lang":"en","ver":"1.0.0"}]}"""

        ExtensionEcosystem.CLOUDSTREAM ->
            """[{"internalName":"fixture","name":"Fixture","version":"1.0.0","language":"en"}]"""

        ExtensionEcosystem.MIRU ->
            """[{"package":"miru.fixture","name":"Fixture","version":"1.0.0","type":"manga","lang":"en"}]"""

        ExtensionEcosystem.STREMIO_ADDON ->
            """{"id":"org.stremio.fixture","version":"1.0.0","name":"Fixture","resources":["catalog","meta","stream"],"types":["series"]}"""

        ExtensionEcosystem.OPDS ->
            """<feed xmlns="http://www.w3.org/2005/Atom"><title>OPDS</title><entry><id>urn:fixture:1</id><title>Fixture</title><link rel="http://opds-spec.org/acquisition" href="https://localhost/fixture"/></entry></feed>"""

        ExtensionEcosystem.WEB_API ->
            """{"version":"https://jsonfeed.org/version/1.1","title":"Feed","items":[{"id":"1","title":"Fixture","url":"https://localhost/feed/1"}]}"""

        else ->
            """[{"id":"fixture","name":"Fixture","version":"1.0.0","lang":"en"}]"""
    }
}
