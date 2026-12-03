package akari.feature.extensionbuilder

import android.content.Context
import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.database.CachedCatalogItemEntity
import akari.core.database.CatalogCacheRepository
import akari.core.database.ExtensionRepository
import akari.core.database.RuntimeStateEntity
import akari.core.database.RuntimeStateRepository
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.ExtensionManifest
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MediaType
import akari.core.media.RuntimeCapabilityLevel
import akari.core.media.RuntimeDescriptor
import akari.core.media.RuntimeHealthState
import akari.core.media.RuntimeInitState
import akari.core.media.RuntimeInstallState
import akari.core.media.RuntimeLifecycleStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import java.util.concurrent.ConcurrentHashMap

class ExtensionRuntimeFactory(
    private val appContext: Context,
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
    private val cryptoVault: KeystoreCryptoVault? = null,
) {
    private val cache = ConcurrentHashMap<String, ExtensionRuntimeAdapter>()

    fun getAdapter(runtimeId: String): ExtensionRuntimeAdapter = cache.getOrPut(runtimeId) {
        val dom = DeclarativeJsoupRuntimeAdapter(sandbox, permissionManager)
        when (runtimeId) {
            "declarative_jsoup" -> dom
            "quickjs_sandbox" -> QuickJsRuntimeAdapter(sandbox, permissionManager, dom)
            "isolated_webview" -> IsolatedWebViewRuntimeAdapter(appContext, sandbox, permissionManager, dom)
            "wasm_sandbox_bridge" -> WasmSandboxRuntimeAdapter(sandbox)
            "opds_atom_parser" -> OpdsAtomRuntimeAdapter(sandbox, permissionManager)
            "repo_json_adapter" -> RepoJsonRuntimeAdapter(sandbox, permissionManager)
            "companion_server_bridge" -> CompanionServerRuntimeAdapter(sandbox, permissionManager, cryptoVault)
            "apk_metadata_inspector" -> ApkMetadataRuntimeAdapter(appContext)
            else -> throw IllegalArgumentException("Unknown runtimeId '$runtimeId'")
        }
    }

    fun releaseRuntime(runtimeId: String) {
        cache.remove(runtimeId)?.shutdown()
    }

    fun releaseOptionalRuntimes() {
        val optionalIds = ExtensionRuntimeRegistry.runtimes.filter { !it.isRequired }.map { it.id }
        optionalIds.forEach { id -> releaseRuntime(id) }
    }

    fun shutdownAll() {
        cache.values.forEach { runCatching { it.shutdown() } }
        cache.clear()
    }
}

class ExtensionExecutionEngine(
    private val runtimeFactory: ExtensionRuntimeFactory,
    private val compatibilityResolver: ExtensionCompatibilityResolver,
    private val healthMonitor: ExtensionHealthMonitor,
    private val catalogCacheRepository: CatalogCacheRepository,
    private val sandbox: ExtensionSandbox? = null,
    private val ensureRuntimeInitialized: suspend (String) -> Result<String> = { Result.success("Ready") },
) {
    suspend fun searchCatalog(
        manifest: ExtensionManifest,
        query: String,
        mediaType: MediaType,
    ): Result<List<CatalogMediaItem>> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) {
            return Result.failure(IllegalStateException(compat.summary))
        }
        val initRes = ensureRuntimeInitialized(manifest.runtimeId)
        if (initRes.isFailure) {
            val err = initRes.exceptionOrNull() ?: IllegalStateException("Runtime initialization failed")
            healthMonitor.recordFailure(manifest, err)
            return Result.failure(err)
        }
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        return runCatching {
            val items = adapter.search(manifest, query, mediaType)
            healthMonitor.recordSuccess(manifest)
            if (items.isNotEmpty()) {
                catalogCacheRepository.saveItems(
                    items.map {
                        CachedCatalogItemEntity(
                            id = it.id,
                            ecosystemId = it.ecosystemId,
                            extensionId = it.sourceExtensionId,
                            title = it.title,
                            author = it.author,
                            coverUrl = it.coverUrl,
                            detailUrl = it.detailUrl,
                            summary = it.summary,
                            mediaType = it.mediaType.name,
                            language = it.language,
                            popularityScore = it.popularityScore,
                            latestChapterTitle = it.latestChapterTitle,
                            latestChapterNumber = it.latestChapterNumber,
                            updatedAt = it.updatedAt,
                            paginationNextUrl = it.paginationNextUrl,
                        )
                    },
                )
            }
            items
        }.onFailure { err ->
            healthMonitor.recordFailure(manifest, err)
        }
    }

    suspend fun fetchLatestCatalog(
        manifest: ExtensionManifest,
        mediaType: MediaType,
        maxPages: Int = 4,
    ): Result<List<CatalogMediaItem>> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) {
            return Result.failure(IllegalStateException(compat.summary))
        }
        val initRes = ensureRuntimeInitialized(manifest.runtimeId)
        if (initRes.isFailure) {
            val err = initRes.exceptionOrNull() ?: IllegalStateException("Runtime initialization failed")
            healthMonitor.recordFailure(manifest, err)
            return Result.failure(err)
        }
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        return runCatching {
            val items = when (adapter) {
                is DeclarativeJsoupRuntimeAdapter -> adapter.fetchLatest(manifest, mediaType, maxPages)
                else -> adapter.fetchPopular(manifest, mediaType)
            }
            healthMonitor.recordSuccess(manifest)
            if (items.isNotEmpty()) {
                catalogCacheRepository.saveItems(
                    items.map {
                        CachedCatalogItemEntity(
                            id = it.id,
                            ecosystemId = it.ecosystemId,
                            extensionId = it.sourceExtensionId,
                            title = it.title,
                            author = it.author,
                            coverUrl = it.coverUrl,
                            detailUrl = it.detailUrl,
                            summary = it.summary,
                            mediaType = it.mediaType.name,
                            language = it.language,
                            popularityScore = it.popularityScore,
                            latestChapterTitle = it.latestChapterTitle,
                            latestChapterNumber = it.latestChapterNumber,
                            updatedAt = it.updatedAt,
                            paginationNextUrl = it.paginationNextUrl,
                        )
                    },
                )
            }
            items
        }.onFailure { err ->
            healthMonitor.recordFailure(manifest, err)
        }
    }

    suspend fun loadDetails(manifest: ExtensionManifest, item: CatalogMediaItem): Result<CatalogSeriesDetail> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) return Result.failure(IllegalStateException(compat.summary))
        val initRes = ensureRuntimeInitialized(manifest.runtimeId)
        if (initRes.isFailure) {
            val err = initRes.exceptionOrNull() ?: IllegalStateException("Runtime initialization failed")
            healthMonitor.recordFailure(manifest, err)
            return Result.failure(err)
        }
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        return runCatching {
            val detail = adapter.fetchDetails(manifest, item)
            healthMonitor.recordSuccess(manifest)
            detail
        }.onFailure { healthMonitor.recordFailure(manifest, it) }
    }

    suspend fun loadContentPreview(manifest: ExtensionManifest, chapterUrl: String): Result<List<String>> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) return Result.failure(IllegalStateException(compat.summary))
        val initRes = ensureRuntimeInitialized(manifest.runtimeId)
        if (initRes.isFailure) {
            val err = initRes.exceptionOrNull() ?: IllegalStateException("Runtime initialization failed")
            healthMonitor.recordFailure(manifest, err)
            return Result.failure(err)
        }
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        return runCatching {
            val pages = adapter.extractContentPreview(manifest, chapterUrl)
            healthMonitor.recordSuccess(manifest)
            pages
        }.onFailure { healthMonitor.recordFailure(manifest, it) }
    }

    suspend fun loadChapterImages(
        manifest: ExtensionManifest,
        chapterId: String,
        libraryEntryId: String,
        chapterUrl: String,
        htmlOverride: String? = null,
    ): Result<List<MangaChapterPageSpec>> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) return Result.failure(IllegalStateException(compat.summary))
        val initRes = ensureRuntimeInitialized(manifest.runtimeId)
        if (initRes.isFailure) {
            val err = initRes.exceptionOrNull() ?: IllegalStateException("Runtime initialization failed")
            healthMonitor.recordFailure(manifest, err)
            return Result.failure(err)
        }
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        val domAdapter = runtimeFactory.getAdapter("declarative_jsoup") as DeclarativeJsoupRuntimeAdapter
        return runCatching {
            val specs = when {
                adapter is QuickJsRuntimeAdapter -> {
                    val html = htmlOverride ?: runtimeFactory.getAdapter("declarative_jsoup").let {
                        // Fetch through sandbox via DeclarativeJsoup's shared sandbox instance
                        loadHtmlForManifest(manifest, chapterUrl)
                    }
                    adapter.extractChapterImageManifest(manifest, chapterId, libraryEntryId, chapterUrl, html)
                }
                adapter is DeclarativeJsoupRuntimeAdapter -> {
                    val html = htmlOverride ?: loadHtmlForManifest(manifest, chapterUrl)
                    adapter.extractChapterImageManifest(manifest, chapterId, libraryEntryId, chapterUrl, html)
                }
                htmlOverride != null -> {
                    domAdapter.extractChapterImageManifest(manifest, chapterId, libraryEntryId, chapterUrl, htmlOverride)
                }
                else -> {
                    val rawUrls = adapter.extractContentPreview(manifest, chapterUrl)
                    val now = System.currentTimeMillis()
                    rawUrls.filter {
                        NetworkSecurityUtils.validatePublicHttpsUrl(it) is akari.core.common.UrlValidationResult.Valid
                    }.distinct().mapIndexed { idx, imgUrl ->
                        MangaChapterPageSpec(
                            id = "${chapterId}_page_$idx",
                            chapterId = chapterId,
                            libraryEntryId = libraryEntryId,
                            pageIndex = idx,
                            imageUrl = imgUrl,
                            refererUrl = chapterUrl,
                            updatedAt = now,
                        )
                    }
                }
            }
            healthMonitor.recordSuccess(manifest)
            specs
        }.onFailure { healthMonitor.recordFailure(manifest, it) }
    }

    private suspend fun loadHtmlForManifest(manifest: ExtensionManifest, url: String): String {
        val activeSandbox = sandbox ?: throw IllegalStateException("Sandbox unavailable for chapter fetch.")
        return activeSandbox.fetchBoundedText(manifest, url)
    }
}

class ExtensionRuntimeManager(
    val appContext: Context,
    val extensionRepository: ExtensionRepository,
    val runtimeStateRepository: RuntimeStateRepository,
    val catalogCacheRepository: CatalogCacheRepository,
    okHttpClient: OkHttpClient? = null,
    val cryptoVault: KeystoreCryptoVault? = null,
) {
    private val inProcessInitStates = ConcurrentHashMap<String, RuntimeInitState>()
    private val runtimeMutexes = ConcurrentHashMap<String, Mutex>()
    private val seedMutex = Mutex()
    @Volatile
    private var startupReconciled = false

    private val publicHttpClient: OkHttpClient = okHttpClient
        ?: NetworkSecurityUtils.createOkHttpClient(10L, 12L, 10L, allowPrivateLanForSelfHosted = false)
    private val lanHttpClient: OkHttpClient = okHttpClient
        ?: NetworkSecurityUtils.createOkHttpClient(10L, 12L, 10L, allowPrivateLanForSelfHosted = true)

    val sandbox = ExtensionSandbox(appContext, publicHttpClient, lanHttpClient)
    val permissionManager = ExtensionPermissionManager(extensionRepository)
    val runtimeFactory = ExtensionRuntimeFactory(appContext, sandbox, permissionManager, cryptoVault)
    val compatibilityResolver = ExtensionCompatibilityResolver(
        runtimeStateRepository = runtimeStateRepository,
        inProcessInitProvider = { id -> inProcessInitStates[id] ?: RuntimeInitState.UNINITIALIZED },
    )
    val healthMonitor = ExtensionHealthMonitor(extensionRepository)
    val lifecycleManager = ExtensionLifecycleManager(extensionRepository, sandbox)
    val executionEngine = ExtensionExecutionEngine(
        runtimeFactory = runtimeFactory,
        compatibilityResolver = compatibilityResolver,
        healthMonitor = healthMonitor,
        catalogCacheRepository = catalogCacheRepository,
        sandbox = sandbox,
        ensureRuntimeInitialized = ::ensureRuntimeInitializedForExecution,
    )

    private fun mutexFor(runtimeId: String): Mutex =
        runtimeMutexes.getOrPut(runtimeId) { Mutex() }

    fun observeRuntimeSnapshots(): Flow<List<RuntimeStatusSnapshot>> =
        runtimeStateRepository.observeAll().map { entities ->
            val byId = entities.associateBy { it.runtimeId }
            ExtensionRuntimeRegistry.runtimes.map { desc ->
                toSnapshot(desc, byId[desc.id])
            }
        }

    fun toSnapshot(desc: RuntimeDescriptor, entity: RuntimeStateEntity?): RuntimeStatusSnapshot {
        val installState = if (entity != null) {
            RuntimeStateMachine.parseInstallState(entity)
        } else if (desc.isRequired) {
            RuntimeInstallState.INSTALLED
        } else {
            RuntimeInstallState.NOT_INSTALLED
        }
        val liveInit = inProcessInitStates[desc.id]
        val initState = if (installState == RuntimeInstallState.INSTALLED) {
            liveInit ?: RuntimeInitState.UNINITIALIZED
        } else {
            RuntimeInitState.UNINITIALIZED
        }
        val healthState = if (initState == RuntimeInitState.UNINITIALIZED &&
            RuntimeStateMachine.parseHealthState(entity) == RuntimeHealthState.HEALTHY
        ) {
            // Never report an uninitialized runtime as currently HEALTHY after restart
            RuntimeHealthState.UNKNOWN
        } else {
            RuntimeStateMachine.parseHealthState(entity)
        }
        val isEnabled = entity?.isEnabled ?: true
        val effective = RuntimeStateMachine.resolveEffectiveStatus(
            installState = installState,
            initState = initState,
            healthState = healthState,
            isEnabled = isEnabled,
        )
        return RuntimeStatusSnapshot(
            descriptor = desc,
            installState = installState,
            initState = initState,
            healthState = healthState,
            effectiveStatus = effective,
            isEnabled = isEnabled,
            installedVersion = entity?.installedVersion ?: desc.version,
            lastCheckedAt = entity?.lastCheckedAt ?: 0L,
            lastVerifiedAt = entity?.lastVerifiedAt ?: 0L,
            lastError = entity?.lastError,
            diagnosticsLog = entity?.diagnosticsLog ?: desc.capabilityNote.ifBlank { desc.description },
        )
    }

    /**
     * Seeds missing runtime descriptors and reconciles volatile in-process initialization flags
     * after a cold start/restart without blindly marking uninitialized runtimes READY or HEALTHY.
     */
    suspend fun seedRequiredRuntimes() = seedMutex.withLock {
        val now = System.currentTimeMillis()
        val existingById = runtimeStateRepository.getAllSnapshot().associateBy { it.runtimeId }
        val toSave = ExtensionRuntimeRegistry.runtimes.map { desc ->
            val current = existingById[desc.id]
            if (current == null) {
                val installState = if (desc.isRequired) RuntimeInstallState.INSTALLED else RuntimeInstallState.NOT_INSTALLED
                val statusLabel = if (desc.isRequired) RuntimeLifecycleStatus.INSTALLED.name else RuntimeLifecycleStatus.NOT_INSTALLED.name
                RuntimeStateEntity(
                    runtimeId = desc.id,
                    isInstalled = desc.isRequired,
                    isInitialized = false,
                    installedVersion = desc.version,
                    healthStatus = statusLabel,
                    lastCheckedAt = now,
                    diagnosticsLog = if (desc.isRequired) {
                        "Bundled core runtime installed; awaiting lazy initialization."
                    } else {
                        "Optional runtime not installed."
                    },
                    installState = installState.name,
                    initState = RuntimeInitState.UNINITIALIZED.name,
                    healthState = RuntimeHealthState.UNKNOWN.name,
                    isEnabled = true,
                    lastVerifiedAt = 0L,
                    lastError = null,
                )
            } else if (!startupReconciled) {
                val installState = RuntimeStateMachine.parseInstallState(current)
                val liveInit = inProcessInitStates[desc.id] ?: RuntimeInitState.UNINITIALIZED
                val healthState = if (liveInit == RuntimeInitState.UNINITIALIZED) {
                    val persistedHealth = RuntimeStateMachine.parseHealthState(current)
                    if (persistedHealth == RuntimeHealthState.HEALTHY) RuntimeHealthState.UNKNOWN else persistedHealth
                } else {
                    RuntimeStateMachine.parseHealthState(current)
                }
                val effective = RuntimeStateMachine.resolveEffectiveStatus(
                    installState = installState,
                    initState = liveInit,
                    healthState = healthState,
                    isEnabled = current.isEnabled,
                )
                current.copy(
                    isInstalled = installState == RuntimeInstallState.INSTALLED,
                    isInitialized = liveInit == RuntimeInitState.INITIALIZED,
                    healthStatus = effective.name,
                    initState = liveInit.name,
                    healthState = healthState.name,
                )
            } else {
                current
            }
        }
        startupReconciled = true
        runtimeStateRepository.upsertAll(toSave)
    }

    suspend fun installOrInitializeRuntime(runtimeId: String): Result<String> = mutexFor(runtimeId).withLock {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId)
            ?: return@withLock Result.failure(IllegalArgumentException("Unknown runtime $runtimeId"))

        seedRequiredRuntimes()
        val current = runtimeStateRepository.getById(runtimeId)
        val currentStatus = toSnapshot(desc, current).effectiveStatus
        if (currentStatus == RuntimeLifecycleStatus.DISABLED) {
            return@withLock Result.failure(IllegalStateException("Runtime '${desc.name}' is disabled. Enable it first."))
        }

        inProcessInitStates[runtimeId] = RuntimeInitState.INITIALIZING
        runtimeStateRepository.transitionState(runtimeId) { prev ->
            (prev ?: RuntimeStateEntity(runtimeId = runtimeId)).copy(
                isInstalled = true,
                isInitialized = false,
                installedVersion = desc.version,
                installState = RuntimeInstallState.INSTALLED.name,
                initState = RuntimeInitState.INITIALIZING.name,
                healthStatus = RuntimeLifecycleStatus.INITIALIZING.name,
                lastCheckedAt = System.currentTimeMillis(),
            )
        }

        val adapter = runtimeFactory.getAdapter(runtimeId)
        val result = runCatching { adapter.initialize() }.getOrElse { Result.failure(it) }
        val now = System.currentTimeMillis()

        val initState: RuntimeInitState
        val healthState: RuntimeHealthState
        val installState: RuntimeInstallState
        val errMsg: String?

        if (result.isSuccess) {
            installState = RuntimeInstallState.INSTALLED
            initState = RuntimeInitState.INITIALIZED
            healthState = if (desc.capabilityLevel == RuntimeCapabilityLevel.VALIDATION_ONLY) {
                RuntimeHealthState.DEGRADED
            } else {
                RuntimeHealthState.UNKNOWN
            }
            errMsg = null
        } else {
            val ex = result.exceptionOrNull()
            if (ex is UnsupportedOperationException || ex is UnsatisfiedLinkError) {
                installState = RuntimeInstallState.UNSUPPORTED
                initState = RuntimeInitState.ERROR
                healthState = RuntimeHealthState.UNSUPPORTED
            } else {
                installState = RuntimeInstallState.INSTALLED
                initState = RuntimeInitState.ERROR
                healthState = RuntimeHealthState.ERROR
            }
            errMsg = KeystoreCryptoVault.redactSensitiveText(ex?.localizedMessage ?: ex?.javaClass?.simpleName ?: "Initialization failed")
        }

        inProcessInitStates[runtimeId] = initState
        val effective = RuntimeStateMachine.resolveEffectiveStatus(
            installState = installState,
            initState = initState,
            healthState = healthState,
            isEnabled = true,
        )

        runtimeStateRepository.transitionState(runtimeId) { prev ->
            (prev ?: RuntimeStateEntity(runtimeId = runtimeId)).copy(
                isInstalled = installState == RuntimeInstallState.INSTALLED,
                isInitialized = initState == RuntimeInitState.INITIALIZED,
                installedVersion = desc.version,
                healthStatus = effective.name,
                lastCheckedAt = now,
                diagnosticsLog = result.getOrElse { errMsg ?: "Initialization failed" },
                installState = installState.name,
                initState = initState.name,
                healthState = healthState.name,
                isEnabled = true,
                lastVerifiedAt = prev?.lastVerifiedAt ?: 0L,
                lastError = errMsg,
            )
        }
        return@withLock result
    }

    /**
     * Verifies runtime health ONLY if already installed and enabled.
     * Never automatically marks a NOT_INSTALLED optional runtime as installed.
     */
    suspend fun verifyRuntimeHealth(runtimeId: String): Result<String> = mutexFor(runtimeId).withLock {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId)
            ?: return@withLock Result.failure(IllegalArgumentException("Unknown runtime $runtimeId"))

        seedRequiredRuntimes()
        val current = runtimeStateRepository.getById(runtimeId)
        val snap = toSnapshot(desc, current)

        if (snap.installState == RuntimeInstallState.NOT_INSTALLED) {
            return@withLock Result.failure(
                IllegalStateException("Runtime '${desc.name}' is NOT_INSTALLED. Install it before running health verification."),
            )
        }
        if (!snap.isEnabled || snap.effectiveStatus == RuntimeLifecycleStatus.DISABLED) {
            return@withLock Result.failure(
                IllegalStateException("Runtime '${desc.name}' is DISABLED. Enable it before verifying."),
            )
        }

        val adapter = runtimeFactory.getAdapter(runtimeId)
        val result = runCatching { adapter.verifyHealth() }.getOrElse { Result.failure(it) }
        val now = System.currentTimeMillis()

        val newInitState: RuntimeInitState
        val newHealthState: RuntimeHealthState
        val newInstallState: RuntimeInstallState
        val errMsg: String?

        if (result.isSuccess) {
            newInstallState = RuntimeInstallState.INSTALLED
            newInitState = RuntimeInitState.INITIALIZED
            newHealthState = RuntimeHealthState.HEALTHY
            errMsg = null
        } else {
            val ex = result.exceptionOrNull()
            newInstallState = if (ex is UnsatisfiedLinkError) RuntimeInstallState.UNSUPPORTED else snap.installState
            newInitState = RuntimeInitState.ERROR
            newHealthState = if (ex is UnsatisfiedLinkError) RuntimeHealthState.UNSUPPORTED else RuntimeHealthState.DEGRADED
            errMsg = KeystoreCryptoVault.redactSensitiveText(ex?.localizedMessage ?: ex?.javaClass?.simpleName ?: "Health check failed")
        }

        inProcessInitStates[runtimeId] = newInitState
        val effective = RuntimeStateMachine.resolveEffectiveStatus(
            installState = newInstallState,
            initState = newInitState,
            healthState = newHealthState,
            isEnabled = snap.isEnabled,
        )

        runtimeStateRepository.transitionState(runtimeId) { prev ->
            (prev ?: RuntimeStateEntity(runtimeId = runtimeId)).copy(
                isInstalled = newInstallState == RuntimeInstallState.INSTALLED,
                isInitialized = newInitState == RuntimeInitState.INITIALIZED,
                installedVersion = desc.version,
                healthStatus = effective.name,
                lastCheckedAt = now,
                diagnosticsLog = result.getOrElse { errMsg ?: "Health check failed" },
                installState = newInstallState.name,
                initState = newInitState.name,
                healthState = newHealthState.name,
                lastVerifiedAt = if (result.isSuccess) now else (prev?.lastVerifiedAt ?: 0L),
                lastError = errMsg,
            )
        }
        return@withLock result
    }

    suspend fun setRuntimeEnabled(runtimeId: String, enabled: Boolean): Boolean = mutexFor(runtimeId).withLock {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId) ?: return@withLock false
        seedRequiredRuntimes()
        val current = runtimeStateRepository.getById(runtimeId) ?: return@withLock false
        val installState = RuntimeStateMachine.parseInstallState(current)
        if (installState == RuntimeInstallState.NOT_INSTALLED) return@withLock false

        if (!enabled) {
            runtimeFactory.releaseRuntime(runtimeId)
            inProcessInitStates[runtimeId] = RuntimeInitState.UNINITIALIZED
        }
        val initState = if (enabled) (inProcessInitStates[runtimeId] ?: RuntimeInitState.UNINITIALIZED) else RuntimeInitState.UNINITIALIZED
        val healthState = if (enabled) RuntimeHealthState.UNKNOWN else RuntimeHealthState.DISABLED
        val effective = RuntimeStateMachine.resolveEffectiveStatus(installState, initState, healthState, enabled)

        runtimeStateRepository.transitionState(runtimeId) { prev ->
            (prev ?: current).copy(
                isEnabled = enabled,
                isInitialized = initState == RuntimeInitState.INITIALIZED,
                initState = initState.name,
                healthState = healthState.name,
                healthStatus = effective.name,
                lastCheckedAt = System.currentTimeMillis(),
                diagnosticsLog = if (enabled) "Runtime ${desc.name} enabled." else "Runtime ${desc.name} disabled by user.",
            )
        }
        true
    }

    suspend fun uninstallOptionalRuntime(runtimeId: String): Boolean = mutexFor(runtimeId).withLock {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId) ?: return@withLock false
        if (desc.isRequired) return@withLock false
        runtimeFactory.releaseRuntime(runtimeId)
        inProcessInitStates.remove(runtimeId)
        runtimeStateRepository.transitionState(runtimeId) { prev ->
            RuntimeStateEntity(
                runtimeId = runtimeId,
                isInstalled = false,
                isInitialized = false,
                installedVersion = desc.version,
                healthStatus = RuntimeLifecycleStatus.NOT_INSTALLED.name,
                lastCheckedAt = System.currentTimeMillis(),
                diagnosticsLog = "Uninstalled optional runtime by user.",
                installState = RuntimeInstallState.NOT_INSTALLED.name,
                initState = RuntimeInitState.UNINITIALIZED.name,
                healthState = RuntimeHealthState.UNKNOWN.name,
                isEnabled = prev?.isEnabled ?: true,
                lastVerifiedAt = 0L,
                lastError = null,
            )
        }
        true
    }

    /**
     * Lazily initializes an already-installed, enabled runtime on demand when an extension executes.
     * Never auto-installs uninstalled optional runtimes.
     */
    suspend fun ensureRuntimeInitializedForExecution(runtimeId: String): Result<String> {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId)
            ?: return Result.failure(IllegalArgumentException("Unknown runtime '$runtimeId'"))
        seedRequiredRuntimes()
        val current = runtimeStateRepository.getById(runtimeId)
        val snap = toSnapshot(desc, current)
        if (snap.installState == RuntimeInstallState.NOT_INSTALLED) {
            return Result.failure(IllegalStateException("Runtime '${desc.name}' is not installed."))
        }
        if (!snap.isEnabled) {
            return Result.failure(IllegalStateException("Runtime '${desc.name}' is disabled."))
        }
        if (snap.installState == RuntimeInstallState.UNSUPPORTED) {
            return Result.failure(UnsupportedOperationException("Runtime '${desc.name}' is unsupported on this device."))
        }
        if (snap.initState == RuntimeInitState.INITIALIZED) {
            return Result.success("Initialized")
        }
        return installOrInitializeRuntime(runtimeId)
    }

    fun shutdownAllRuntimes() {
        runtimeFactory.shutdownAll()
        inProcessInitStates.clear()
    }
}
