package com.example.akari

import android.app.Application
import com.example.akari.data.ai.AiCoordinator
import com.example.akari.data.ai.AiPreferencesStore
import com.example.akari.data.ai.AiSecurityManager
import com.example.akari.data.ai.AiSelfTestRunner
import com.example.akari.data.ai.GeminiAiGateway
import com.example.akari.data.ai.KnowledgeRagEngine
import com.example.akari.data.ai.LowRamAiRuntime
import com.example.akari.data.local.AkariDatabase
import com.example.akari.data.local.AppPreferences
import com.example.akari.data.remote.MangaDexClient
import com.example.akari.data.remote.UniversalRepositoryClient
import com.example.akari.data.repository.AkariRepository
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AkariApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    val preferences = AppPreferences(application)
    val database = AkariDatabase.getInstance(application)
    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
    val mangaDexClient = MangaDexClient(httpClient)
    val universalRepositoryClient = UniversalRepositoryClient(httpClient)
    val repository = AkariRepository(
        dao = database.dao(),
        preferences = preferences,
        mangaDexClient = mangaDexClient,
        universalRepoClient = universalRepositoryClient,
    )

    val aiPreferencesStore = AiPreferencesStore(application)
    val lowRamAiRuntime = LowRamAiRuntime(application, aiPreferencesStore)
    val aiSecurityManager = AiSecurityManager(aiPreferencesStore)
    val knowledgeRagEngine = KnowledgeRagEngine(database.dao(), repository, aiPreferencesStore)
    val geminiAiGateway = GeminiAiGateway()
    val aiCoordinator = AiCoordinator(
        context = application,
        dao = database.dao(),
        repository = repository,
        store = aiPreferencesStore,
        runtime = lowRamAiRuntime,
        security = aiSecurityManager,
        knowledge = knowledgeRagEngine,
        geminiGateway = geminiAiGateway,
    )
    val aiSelfTestRunner = AiSelfTestRunner(aiCoordinator)
}
