package eu.kanade.tachiyomi.ui.main

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import akari.core.database.AkariSettings
import akari.core.designsystem.AkariTheme
import akari.core.media.MediaType
import akari.feature.aicore.configureAppCheck
import akari.feature.aiworkspace.AIWorkspaceScreen
import akari.feature.aiworkspace.AIWorkspaceViewModel
import akari.feature.cloudbackup.BackupAndSyncScreen
import akari.feature.cloudbackup.CloudRuntimeScreen
import akari.feature.extensionbuilder.ExtensionBuilderScreen
import akari.feature.mangaocr.MangaOcrStudioScreen
import akari.feature.readers.AnimePlayerScreen
import akari.feature.readers.MangaReaderScreen
import akari.feature.readers.NovelReaderScreen
import akari.feature.webintelligence.UniversalBrowserScreen
import eu.kanade.tachiyomi.AkariAppGraph
import eu.kanade.tachiyomi.AkariApplication
import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.hub.FloatingFeatureHub
import eu.kanade.tachiyomi.ui.hub.HubDestinationId
import eu.kanade.tachiyomi.ui.screens.AISettingsScreen
import eu.kanade.tachiyomi.ui.screens.HistoryBookmarksScreen
import eu.kanade.tachiyomi.ui.screens.HomeTab
import eu.kanade.tachiyomi.ui.screens.MediaLibraryTab
import eu.kanade.tachiyomi.ui.screens.MoreTab
import eu.kanade.tachiyomi.ui.screens.PrivacyDashboardScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object RouteHome
@Serializable data object RouteManga
@Serializable data object RouteNovels
@Serializable data object RouteAnime
@Serializable data object RouteMore
@Serializable data object RouteAIWorkspace
@Serializable data class RouteBrowser(val initialUrl: String = "https://en.wikipedia.org/wiki/Manga")
@Serializable data class RouteExtensionBuilder(val initialUrl: String = "https://example.org/manga", val selectors: String = "")
@Serializable data object RouteMangaOcr
@Serializable data object RouteBackupSync
@Serializable data object RouteCloudRuntime
@Serializable data object RouteAISettings
@Serializable data object RoutePrivacy
@Serializable data object RouteHistoryBookmarks
@Serializable data class RouteMangaReader(val entryId: String, val chapterId: String)
@Serializable data class RouteNovelReader(val entryId: String, val chapterId: String)
@Serializable data class RouteAnimePlayer(val entryId: String, val episodeId: String)

private enum class PrimaryTab(
    val routeObj: Any,
    val routeClassName: String,
    val labelResId: Int,
    val icon: ImageVector,
    val tag: String,
) {
    HOME(RouteHome, RouteHome::class.qualifiedName.orEmpty(), R.string.nav_home, Icons.Default.Home, "tab_home"),
    MANGA(RouteManga, RouteManga::class.qualifiedName.orEmpty(), R.string.nav_manga, Icons.Default.MenuBook, "tab_manga"),
    NOVELS(RouteNovels, RouteNovels::class.qualifiedName.orEmpty(), R.string.nav_novels, Icons.Default.Book, "tab_novels"),
    ANIME(RouteAnime, RouteAnime::class.qualifiedName.orEmpty(), R.string.nav_anime, Icons.Default.Movie, "tab_anime"),
    MORE(RouteMore, RouteMore::class.qualifiedName.orEmpty(), R.string.nav_more, Icons.Default.MoreHoriz, "tab_more"),
}

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Mandatory: configure Firebase App Check synchronously before Compose UI or Firebase AI Logic calls.
        configureAppCheck(this, intent, BuildConfig.DEBUG)
        enableEdgeToEdge()

        val graph = (application as AkariApplication).graph

        setContent {
            val settings by graph.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AkariSettings())
            var unlocked by remember(settings.biometricLockEnabled) { mutableStateOf(!settings.biometricLockEnabled) }

            LaunchedEffect(settings.biometricLockEnabled) {
                if (settings.biometricLockEnabled && !unlocked) {
                    promptBiometricUnlock(
                        onSuccess = { unlocked = true },
                    )
                }
            }

            AkariTheme(
                themePreset = settings.themePreset,
                themeMode = settings.themeMode,
                isAmoled = settings.isAmoled,
            ) {
                if (!unlocked) {
                    BiometricLockGate(
                        onRetry = { promptBiometricUnlock(onSuccess = { unlocked = true }) },
                    )
                } else {
                    AkariRootShell(graph = graph, settings = settings)
                }
            }
        }
    }

    private fun promptBiometricUnlock(onSuccess: () -> Unit) {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            onSuccess()
            return
        }
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock AKARI")
            .setSubtitle("Verify your identity to access your local library")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }
}

@Composable
private fun BiometricLockGate(onRetry: () -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.primary)
            Text("AKARI is Locked", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 12.dp))
            Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp).testTag("unlock_biometric_btn")) {
                Text("Unlock")
            }
        }
    }
}

@Composable
private fun AkariRootShell(
    graph: AkariAppGraph,
    settings: AkariSettings,
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()

    val isPrimaryDestination = PrimaryTab.entries.any { currentRoute.startsWith(it.routeClassName) }
    val isImmersiveReader = currentRoute.contains("RouteMangaReader") ||
        currentRoute.contains("RouteNovelReader") ||
        currentRoute.contains("RouteAnimePlayer")

    val aiWorkspaceVm = remember {
        AIWorkspaceViewModel(
            aiEngine = graph.aiExecutionEngine,
            conversationRepo = graph.aiConversationRepository,
            libraryRepository = graph.libraryRepository,
            settingsRepository = graph.settingsRepository,
        )
    }

    fun openMediaViewer(entryId: String, chapterId: String, type: MediaType) {
        when (type) {
            MediaType.MANGA -> navController.navigate(RouteMangaReader(entryId, chapterId))
            MediaType.NOVEL -> navController.navigate(RouteNovelReader(entryId, chapterId))
            MediaType.ANIME -> navController.navigate(RouteAnimePlayer(entryId, chapterId))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val navContent: @Composable () -> Unit = {
            NavHost(
                navController = navController,
                startDestination = RouteHome,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable<RouteHome> {
                    HomeTab(
                        libraryRepository = graph.libraryRepository,
                        historyRepository = graph.historyRepository,
                        bookmarkRepository = graph.bookmarkRepository,
                        settingsRepository = graph.settingsRepository,
                        onOpenReader = ::openMediaViewer,
                        onOpenBrowser = { navController.navigate(RouteBrowser()) },
                        onOpenAiWorkspace = { navController.navigate(RouteAIWorkspace) },
                        onOpenBackup = { navController.navigate(RouteBackupSync) },
                    )
                }
                composable<RouteManga> {
                    MediaLibraryTab(
                        mediaType = MediaType.MANGA,
                        libraryRepository = graph.mangaRepository,
                        progressRepository = graph.readingProgressRepository,
                        onOpenReader = ::openMediaViewer,
                    )
                }
                composable<RouteNovels> {
                    MediaLibraryTab(
                        mediaType = MediaType.NOVEL,
                        libraryRepository = graph.novelRepository,
                        progressRepository = graph.readingProgressRepository,
                        onOpenReader = ::openMediaViewer,
                    )
                }
                composable<RouteAnime> {
                    MediaLibraryTab(
                        mediaType = MediaType.ANIME,
                        libraryRepository = graph.animeRepository,
                        progressRepository = graph.readingProgressRepository,
                        onOpenReader = ::openMediaViewer,
                    )
                }
                composable<RouteMore> {
                    MoreTab(
                        settingsRepository = graph.settingsRepository,
                        onOpenBrowser = { navController.navigate(RouteBrowser()) },
                        onOpenAiWorkspace = { navController.navigate(RouteAIWorkspace) },
                        onOpenAiSettings = { navController.navigate(RouteAISettings) },
                        onOpenOcrStudio = { navController.navigate(RouteMangaOcr) },
                        onOpenExtensionBuilder = { navController.navigate(RouteExtensionBuilder()) },
                        onOpenBackupAndSync = { navController.navigate(RouteBackupSync) },
                        onOpenCloudRuntime = { navController.navigate(RouteCloudRuntime) },
                        onOpenPrivacyDashboard = { navController.navigate(RoutePrivacy) },
                        onOpenHistoryBookmarks = { navController.navigate(RouteHistoryBookmarks) },
                    )
                }
                composable<RouteAIWorkspace> {
                    AIWorkspaceScreen(
                        viewModel = aiWorkspaceVm,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenAiSettings = { navController.navigate(RouteAISettings) },
                    )
                }
                composable<RouteBrowser> { entry ->
                    val args = entry.toRoute<RouteBrowser>()
                    UniversalBrowserScreen(
                        analyzer = graph.webIntelligenceAnalyzer,
                        aiEngine = graph.aiExecutionEngine,
                        initialUrl = args.initialUrl,
                        onNavigateBack = { navController.popBackStack() },
                        onSendToExtensionBuilder = { url, summary ->
                            navController.navigate(RouteExtensionBuilder(url, summary))
                        },
                    )
                }
                composable<RouteExtensionBuilder> { entry ->
                    val args = entry.toRoute<RouteExtensionBuilder>()
                    ExtensionBuilderScreen(
                        aiEngine = graph.aiExecutionEngine,
                        extensionRepository = graph.extensionRepository,
                        initialUrl = args.initialUrl,
                        initialSelectors = args.selectors,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteMangaOcr> {
                    MangaOcrStudioScreen(
                        ocrEngine = graph.mangaOcrEngine,
                        aiEngine = graph.aiExecutionEngine,
                        glossaryRepository = graph.glossaryRepository,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteBackupSync> {
                    BackupAndSyncScreen(
                        backupEngine = graph.encryptedBackupEngine,
                        settingsRepository = graph.settingsRepository,
                        cloudJobRepository = graph.cloudJobRepository,
                        cryptoVault = graph.cryptoVault,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteCloudRuntime> {
                    CloudRuntimeScreen(
                        settingsRepository = graph.settingsRepository,
                        cloudJobRepository = graph.cloudJobRepository,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteAISettings> {
                    AISettingsScreen(
                        aiEngine = graph.aiExecutionEngine,
                        settingsRepository = graph.settingsRepository,
                        cryptoVault = graph.cryptoVault,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RoutePrivacy> {
                    PrivacyDashboardScreen(
                        settingsRepository = graph.settingsRepository,
                        cryptoVault = graph.cryptoVault,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteHistoryBookmarks> {
                    HistoryBookmarksScreen(
                        libraryRepository = graph.libraryRepository,
                        historyRepository = graph.historyRepository,
                        bookmarkRepository = graph.bookmarkRepository,
                        onOpenReader = ::openMediaViewer,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteMangaReader> { entry ->
                    val args = entry.toRoute<RouteMangaReader>()
                    MangaReaderScreen(
                        entryId = args.entryId,
                        chapterId = args.chapterId,
                        libraryRepository = graph.libraryRepository,
                        progressRepository = graph.readingProgressRepository,
                        bookmarkRepository = graph.bookmarkRepository,
                        ocrEngine = graph.mangaOcrEngine,
                        aiEngine = graph.aiExecutionEngine,
                        glossaryRepository = graph.glossaryRepository,
                        initialDirection = settings.defaultMangaDirection,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteNovelReader> { entry ->
                    val args = entry.toRoute<RouteNovelReader>()
                    NovelReaderScreen(
                        entryId = args.entryId,
                        chapterId = args.chapterId,
                        libraryRepository = graph.libraryRepository,
                        progressRepository = graph.readingProgressRepository,
                        bookmarkRepository = graph.bookmarkRepository,
                        settingsRepository = graph.settingsRepository,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
                composable<RouteAnimePlayer> { entry ->
                    val args = entry.toRoute<RouteAnimePlayer>()
                    AnimePlayerScreen(
                        entryId = args.entryId,
                        episodeId = args.episodeId,
                        libraryRepository = graph.libraryRepository,
                        progressRepository = graph.readingProgressRepository,
                        bookmarkRepository = graph.bookmarkRepository,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
            }
        }

        val layoutType = if (isPrimaryDestination) {
            NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo())
        } else {
            NavigationSuiteType.None
        }
        NavigationSuiteScaffold(
            layoutType = layoutType,
            navigationSuiteItems = {
                PrimaryTab.entries.forEach { tab ->
                    val selected = currentRoute.startsWith(tab.routeClassName)
                    item(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.routeObj) {
                                popUpTo(RouteHome) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelResId)) },
                        label = { Text(stringResource(tab.labelResId)) },
                        modifier = Modifier.testTag(tab.tag),
                    )
                }
            },
        ) {
            if (isPrimaryDestination) {
                Scaffold { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        navContent()
                    }
                }
            } else {
                navContent()
            }
        }

        FloatingFeatureHub(
            visible = settings.floatingHubVisible && !isImmersiveReader,
            offsetXFraction = settings.hubOffsetX,
            offsetYFraction = settings.hubOffsetY,
            onPositionChanged = { x, y ->
                scope.launch { graph.settingsRepository.updateHubPosition(x, y) }
            },
            onSelectDestination = { dest ->
                when (dest) {
                    HubDestinationId.UNIVERSAL_BROWSER -> navController.navigate(RouteBrowser())
                    HubDestinationId.AI_WORKSPACE -> navController.navigate(RouteAIWorkspace)
                    HubDestinationId.MANGA_OCR_STUDIO -> navController.navigate(RouteMangaOcr)
                    HubDestinationId.AI_SETTINGS -> navController.navigate(RouteAISettings)
                    HubDestinationId.CLOUD_RUNTIME -> navController.navigate(RouteCloudRuntime)
                    HubDestinationId.BACKUP_AND_SYNC -> navController.navigate(RouteBackupSync)
                    HubDestinationId.EXTENSION_BUILDER -> navController.navigate(RouteExtensionBuilder())
                    HubDestinationId.HISTORY_BOOKMARKS -> navController.navigate(RouteHistoryBookmarks)
                    HubDestinationId.PRIVACY_DASHBOARD -> navController.navigate(RoutePrivacy)
                }
            },
        )
    }
}
