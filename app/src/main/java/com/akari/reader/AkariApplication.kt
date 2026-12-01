package com.akari.reader

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.ai.AiProviderRouter
import com.akari.reader.data.backup.BackupManager
import com.akari.reader.data.cloud.GoogleDriveManager
import com.akari.reader.data.download.AkariDownloadManager
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.AkariRepository
import com.akari.reader.data.local.PreferencesRepository
import com.akari.reader.data.media.DefaultAnimeStreamResolver
import com.akari.reader.data.media.MangaPageLoader
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.MediaDiscoveryClient
import com.akari.reader.data.storage.AkariStorageManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class AkariApplication : Application(), ImageLoaderFactory {

    val database: AkariDatabase by lazy { AkariDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val secureCredentialStore: SecureCredentialStore by lazy { SecureCredentialStore(this) }
    val discoveryClient: MediaDiscoveryClient by lazy { MediaDiscoveryClient() }
    val ecosystemBridgeClient: EcosystemBridgeClient by lazy { EcosystemBridgeClient() }
    val animeStreamResolver: DefaultAnimeStreamResolver by lazy { DefaultAnimeStreamResolver() }
    val storageManager: AkariStorageManager by lazy {
        AkariStorageManager(
            context = this,
            dao = database.akariDao(),
        )
    }
    val googleDriveManager: GoogleDriveManager by lazy {
        GoogleDriveManager(
            context = this,
            credentialStore = secureCredentialStore,
            storageManager = storageManager,
        )
    }
    val mangaPageLoader: MangaPageLoader by lazy {
        MangaPageLoader(
            dao = database.akariDao(),
            discoveryClient = discoveryClient,
            ecosystemBridge = ecosystemBridgeClient,
        )
    }
    val downloadManager: AkariDownloadManager by lazy {
        AkariDownloadManager(
            context = this,
            dao = database.akariDao(),
            storageManager = storageManager,
            discoveryClient = discoveryClient,
            chapterPagesFetcher = { chapter -> mangaPageLoader.getChapterPages(chapter) },
            downloadPrefsProvider = { preferencesRepository.downloadPreferences.first() },
            storagePrefsProvider = { preferencesRepository.storagePreferences.first() },
        )
    }
    val repository: AkariRepository by lazy {
        AkariRepository(
            dao = database.akariDao(),
            discoveryClient = discoveryClient,
            ecosystemBridge = ecosystemBridgeClient,
            downloadManager = downloadManager,
        )
    }
    val backupManager: BackupManager by lazy {
        BackupManager(
            context = this,
            database = database,
            preferencesRepository = preferencesRepository,
        )
    }
    val aiRouter: AiProviderRouter by lazy {
        AiProviderRouter(
            dao = database.akariDao(),
            credentialStore = secureCredentialStore,
        )
    }
    val dependencyResolver: com.akari.reader.core.ecosystem.DependencyResolver by lazy {
        com.akari.reader.core.ecosystem.DependencyResolver(
            context = this,
            dao = database.akariDao(),
        )
    }
    val universalRuntimeManager: com.akari.reader.core.ecosystem.UniversalRuntimeManager by lazy {
        com.akari.reader.core.ecosystem.UniversalRuntimeManager(
            bridgeClient = ecosystemBridgeClient,
        )
    }
    val universalExtensionManager: com.akari.reader.core.ecosystem.UniversalExtensionManager by lazy {
        com.akari.reader.core.ecosystem.UniversalExtensionManager(
            context = this,
            dao = database.akariDao(),
            dependencyResolver = dependencyResolver,
            runtimeManager = universalRuntimeManager,
            bridgeClient = ecosystemBridgeClient,
        )
    }

    override fun newImageLoader(): ImageLoader {
        val capMb = runCatching {
            runBlocking { preferencesRepository.storagePreferences.first().cacheCapMb }
        }.getOrDefault(ImageCacheManager.DEFAULT_DISK_CACHE_MB)
        return ImageCacheManager.createMemorySafeImageLoader(this, diskCacheLimitMb = capMb)
    }

    override fun onCreate() {
        super.onCreate()
        storageManager.ensureInternalStructure()
    }
}
