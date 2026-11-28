package com.akari.reader

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.ai.AiProviderRouter
import com.akari.reader.data.backup.BackupManager
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.AkariRepository
import com.akari.reader.data.local.PreferencesRepository
import com.akari.reader.data.media.DefaultAnimeStreamResolver
import com.akari.reader.data.media.MangaPageLoader
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.MediaDiscoveryClient

class AkariApplication : Application(), ImageLoaderFactory {

    val database: AkariDatabase by lazy { AkariDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val secureCredentialStore: SecureCredentialStore by lazy { SecureCredentialStore(this) }
    val discoveryClient: MediaDiscoveryClient by lazy { MediaDiscoveryClient() }
    val ecosystemBridgeClient: EcosystemBridgeClient by lazy { EcosystemBridgeClient() }
    val animeStreamResolver: DefaultAnimeStreamResolver by lazy { DefaultAnimeStreamResolver() }
    val mangaPageLoader: MangaPageLoader by lazy {
        MangaPageLoader(
            dao = database.akariDao(),
            discoveryClient = discoveryClient,
            ecosystemBridge = ecosystemBridgeClient
        )
    }
    val repository: AkariRepository by lazy {
        AkariRepository(
            dao = database.akariDao(),
            discoveryClient = discoveryClient,
            ecosystemBridge = ecosystemBridgeClient
        )
    }
    val backupManager: BackupManager by lazy {
        BackupManager(
            context = this,
            database = database,
            preferencesRepository = preferencesRepository
        )
    }
    val aiRouter: AiProviderRouter by lazy {
        AiProviderRouter(
            dao = database.akariDao(),
            credentialStore = secureCredentialStore
        )
    }

    override fun newImageLoader(): ImageLoader {
        return ImageCacheManager.createMemorySafeImageLoader(this)
    }

    override fun onCreate() {
        super.onCreate()
        // NOTE: App Check is intentionally configured in MainActivity.onCreate()
        // with the launch Intent so debug tokens are preserved.
    }
}
