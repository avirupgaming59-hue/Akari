package eu.kanade.tachiyomi

import akari.core.common.KeystoreCryptoVault
import akari.core.database.AIConversationRepository
import akari.core.database.AkariDatabase
import akari.core.database.AnimeRepository
import akari.core.database.BookmarkRepository
import akari.core.database.CatalogCacheRepository
import akari.core.database.CloudJobRepository
import akari.core.database.DownloadRepository
import akari.core.database.EcosystemStateRepository
import akari.core.database.ExtensionRepository
import akari.core.database.ExtensionVersionRepository
import akari.core.database.GlossaryRepository
import akari.core.database.HistoryRepository
import akari.core.database.ImageDiskCacheIndexRepository
import akari.core.database.LibraryRepository
import akari.core.database.MangaPageManifestRepository
import akari.core.database.MangaReaderSettingsRepository
import akari.core.database.MangaRepository
import akari.core.database.NovelRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.RuntimeStateRepository
import akari.core.database.SettingsRepository
import akari.core.database.SourceMangaLinkRepository
import akari.core.database.WebsiteAnalysisRepository
import akari.feature.aicore.AIContextManager
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIModelRegistry
import akari.feature.aicore.AIPrivacyManager
import akari.feature.aicore.AIProviderHealthMonitor
import akari.feature.aicore.AIRequestRouter
import akari.feature.aicore.AIUsageTracker
import akari.feature.aicore.FirebaseGeminiAIProvider
import akari.feature.aicore.LocalOnDeviceAIProvider
import akari.feature.aicore.OpenAiCompatibleAIProvider
import akari.feature.cloudbackup.EncryptedBackupEngine
import akari.feature.extensionbuilder.AkariRemoteChapterResolver
import akari.feature.extensionbuilder.ExtensionRuntimeManager
import akari.feature.extensionbuilder.WebsiteToExtensionEngine
import akari.feature.mangaocr.MangaOcrEngine
import akari.feature.readers.MangaChapterCompletenessEngine
import akari.feature.readers.MangaDiskCacheManager
import akari.feature.readers.MangaPageCacheManager
import akari.feature.webintelligence.WebIntelligenceAnalyzer
import akari.feature.webintelligence.WebViewCompatibilityEngine
import android.content.Context
import eu.kanade.tachiyomi.ui.screens.UniversalMangaCatalogRepository

class AkariAppGraph(context: Context) {
    private val appContext = context.applicationContext

    val database: AkariDatabase by lazy { AkariDatabase.create(appContext) }
    val cryptoVault: KeystoreCryptoVault by lazy { KeystoreCryptoVault(appContext) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(appContext) }
    val mangaReaderSettingsRepository: MangaReaderSettingsRepository by lazy {
        MangaReaderSettingsRepository(database, settingsRepository)
    }
    val mangaPageCacheManager: MangaPageCacheManager by lazy { MangaPageCacheManager() }

    val libraryRepository: LibraryRepository by lazy { LibraryRepository(database) }
    val mangaRepository: MangaRepository by lazy { MangaRepository(database) }
    val novelRepository: NovelRepository by lazy { NovelRepository(database) }
    val animeRepository: AnimeRepository by lazy { AnimeRepository(database) }
    val readingProgressRepository: ReadingProgressRepository by lazy { ReadingProgressRepository(database) }
    val historyRepository: HistoryRepository by lazy { HistoryRepository(database) }
    val bookmarkRepository: BookmarkRepository by lazy { BookmarkRepository(database) }
    val downloadRepository: DownloadRepository by lazy { DownloadRepository(database) }
    val extensionRepository: ExtensionRepository by lazy { ExtensionRepository(database) }
    val ecosystemStateRepository: EcosystemStateRepository by lazy { EcosystemStateRepository(database) }
    val runtimeStateRepository: RuntimeStateRepository by lazy { RuntimeStateRepository(database) }
    val catalogCacheRepository: CatalogCacheRepository by lazy { CatalogCacheRepository(database) }
    val sourceMangaLinkRepository: SourceMangaLinkRepository by lazy { SourceMangaLinkRepository(database) }
    val mangaPageManifestRepository: MangaPageManifestRepository by lazy { MangaPageManifestRepository(database) }
    val imageDiskCacheIndexRepository: ImageDiskCacheIndexRepository by lazy {
        ImageDiskCacheIndexRepository(database)
    }
    val websiteAnalysisRepository: WebsiteAnalysisRepository by lazy { WebsiteAnalysisRepository(database) }
    val extensionVersionRepository: ExtensionVersionRepository by lazy { ExtensionVersionRepository(database) }
    val aiConversationRepository: AIConversationRepository by lazy { AIConversationRepository(database) }
    val glossaryRepository: GlossaryRepository by lazy { GlossaryRepository(database) }
    val cloudJobRepository: CloudJobRepository by lazy { CloudJobRepository(database) }

    val extensionRuntimeManager: ExtensionRuntimeManager by lazy {
        ExtensionRuntimeManager(
            appContext = appContext,
            extensionRepository = extensionRepository,
            runtimeStateRepository = runtimeStateRepository,
            catalogCacheRepository = catalogCacheRepository,
            cryptoVault = cryptoVault,
        )
    }

    val aiRegistry: AIModelRegistry by lazy {
        AIModelRegistry(
            listOf(
                LocalOnDeviceAIProvider(),
                FirebaseGeminiAIProvider(),
                OpenAiCompatibleAIProvider(cryptoVault, settingsRepository),
            ),
        )
    }

    val aiPrivacyManager: AIPrivacyManager by lazy { AIPrivacyManager(settingsRepository) }
    val aiUsageTracker: AIUsageTracker by lazy { AIUsageTracker(settingsRepository) }
    val aiContextManager: AIContextManager by lazy { AIContextManager() }
    val aiHealthMonitor: AIProviderHealthMonitor by lazy { AIProviderHealthMonitor(aiRegistry) }
    val aiRouter: AIRequestRouter by lazy { AIRequestRouter(aiRegistry, aiPrivacyManager) }

    val aiExecutionEngine: AIExecutionEngine by lazy {
        AIExecutionEngine(
            registry = aiRegistry,
            router = aiRouter,
            privacyManager = aiPrivacyManager,
            usageTracker = aiUsageTracker,
            contextManager = aiContextManager,
            healthMonitor = aiHealthMonitor,
            settingsRepository = settingsRepository,
        )
    }

    val webIntelligenceAnalyzer: WebIntelligenceAnalyzer by lazy { WebIntelligenceAnalyzer() }
    val webViewCompatibilityEngine: WebViewCompatibilityEngine by lazy {
        WebViewCompatibilityEngine(appContext, webIntelligenceAnalyzer)
    }
    val mangaDiskCacheManager: MangaDiskCacheManager by lazy {
        MangaDiskCacheManager(appContext, imageDiskCacheIndexRepository)
    }
    val mangaChapterCompletenessEngine: MangaChapterCompletenessEngine by lazy {
        MangaChapterCompletenessEngine(mangaDiskCacheManager, mangaPageManifestRepository)
    }
    val remoteChapterResolver: AkariRemoteChapterResolver by lazy {
        AkariRemoteChapterResolver(
            extensionRepository = extensionRepository,
            runtimeManager = extensionRuntimeManager,
            analyzer = webIntelligenceAnalyzer,
            webViewEngine = webViewCompatibilityEngine,
        )
    }
    val websiteToExtensionEngine: WebsiteToExtensionEngine by lazy {
        WebsiteToExtensionEngine(
            runtimeManager = extensionRuntimeManager,
            webAnalyzer = webIntelligenceAnalyzer,
            webViewEngine = webViewCompatibilityEngine,
            aiEngine = aiExecutionEngine,
            websiteAnalysisRepository = websiteAnalysisRepository,
            extensionVersionRepository = extensionVersionRepository,
        )
    }
    val universalMangaCatalogRepository: UniversalMangaCatalogRepository by lazy {
        UniversalMangaCatalogRepository(
            libraryRepository = libraryRepository,
            readingProgressRepository = readingProgressRepository,
            historyRepository = historyRepository,
            bookmarkRepository = bookmarkRepository,
            downloadRepository = downloadRepository,
            catalogCacheRepository = catalogCacheRepository,
            sourceMangaLinkRepository = sourceMangaLinkRepository,
            extensionRepository = extensionRepository,
            runtimeManager = extensionRuntimeManager,
        )
    }
    val mangaOcrEngine: MangaOcrEngine by lazy { MangaOcrEngine() }

    val encryptedBackupEngine: EncryptedBackupEngine by lazy {
        EncryptedBackupEngine(
            db = database,
            libraryRepository = libraryRepository,
            progressRepository = readingProgressRepository,
            historyRepository = historyRepository,
            extensionRepository = extensionRepository,
            settingsRepository = settingsRepository,
        )
    }
}
