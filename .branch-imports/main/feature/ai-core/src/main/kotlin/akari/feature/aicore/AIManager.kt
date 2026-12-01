package akari.feature.aicore

import akari.core.database.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.concurrent.atomic.AtomicInteger

class AIModelRegistry(
    private val providers: List<AIProvider>,
) {
    fun allProviders(): List<AIProvider> = providers

    fun allModels(): List<AIModelSpec> = providers.flatMap { it.supportedModels }

    fun findProvider(providerId: String): AIProvider? = providers.firstOrNull { it.providerId == providerId }
}

class AIPrivacyManager(private val settingsRepository: SettingsRepository) {
    suspend fun isCloudAllowed(): Boolean {
        val s = settingsRepository.settings.first()
        return !s.offlineOnlyMode && s.cloudAiConsentGranted
    }

    suspend fun isOfflineOnly(): Boolean = settingsRepository.settings.first().offlineOnlyMode
}

class AIUsageTracker(private val settingsRepository: SettingsRepository) {
    private val sessionRequests = AtomicInteger(0)

    suspend fun canExecuteRequest(): Boolean {
        val limit = settingsRepository.settings.first().aiRequestLimitPerSession
        return sessionRequests.get() < limit
    }

    fun recordRequestStarted(): Int = sessionRequests.incrementAndGet()

    fun currentSessionCount(): Int = sessionRequests.get()

    suspend fun recordTokens(tokens: Int) {
        settingsRepository.addTokenUsage(tokens)
    }
}

class AIContextManager {
    fun trimHistory(history: List<Pair<String, String>>, maxTurns: Int = 6, maxCharsPerTurn: Int = 1500): List<Pair<String, String>> =
        history.takeLast(maxTurns).map { (role, text) -> role to text.take(maxCharsPerTurn) }
}

class AIProviderHealthMonitor(private val registry: AIModelRegistry) {
    suspend fun checkAll(): List<AIProviderHealth> =
        registry.allProviders().map { it.checkHealth() }
}

class AIRequestRouter(
    private val registry: AIModelRegistry,
    private val privacyManager: AIPrivacyManager,
) {
    suspend fun route(requestedProviderId: String?): AIProvider {
        val local = registry.findProvider("local_on_device") ?: registry.allProviders().first()
        if (privacyManager.isOfflineOnly()) return local

        val target = requestedProviderId?.let { registry.findProvider(it) }
        if (target == null) return local

        if (target.requiresInternet && !privacyManager.isCloudAllowed()) {
            return local
        }

        val health = target.checkHealth()
        return if (health.isAvailable) target else local
    }
}

class AIExecutionEngine(
    val registry: AIModelRegistry,
    val router: AIRequestRouter,
    val privacyManager: AIPrivacyManager,
    val usageTracker: AIUsageTracker,
    val contextManager: AIContextManager,
    val healthMonitor: AIProviderHealthMonitor,
    private val settingsRepository: SettingsRepository,
) {
    fun execute(request: AIRequest): Flow<AIStreamEvent> = flow {
        val settings = settingsRepository.settings.first()
        if (!usageTracker.canExecuteRequest()) {
            emit(AIStreamEvent.Failed("Session request limit reached (${settings.aiRequestLimitPerSession}).", "Rate Guard"))
            return@flow
        }

        val desiredProvider = request.preferredProviderId ?: settings.selectedAiProviderId
        val desiredModel = request.preferredModelId ?: settings.selectedAiModelId

        val provider = router.route(desiredProvider)
        if (desiredProvider != provider.providerId && provider.isLocal && desiredProvider != "local_on_device") {
            val reason = if (settings.offlineOnlyMode) {
                "Offline-only mode is enabled."
            } else if (!settings.cloudAiConsentGranted) {
                "Cloud AI privacy consent not granted yet; falling back to On-Device Engine."
            } else {
                "Selected cloud provider unavailable; falling back to On-Device Engine."
            }
            emit(AIStreamEvent.Chunk("$reason\n\n", provider.displayName))
        }

        usageTracker.recordRequestStarted()
        val trimmedRequest = request.copy(
            preferredProviderId = provider.providerId,
            preferredModelId = if (provider.providerId == desiredProvider) desiredModel else provider.supportedModels.first().id,
            historyTurns = contextManager.trimHistory(request.historyTurns),
        )

        provider.streamGenerate(trimmedRequest).collect { event ->
            if (event is AIStreamEvent.Completed) {
                usageTracker.recordTokens(event.estimatedTokens)
            }
            emit(event)
        }
    }
}
