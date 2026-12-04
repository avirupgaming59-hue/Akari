package com.akari.reader

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.ui.AkariViewModelFactory
import com.akari.reader.ui.components.ActiveModeBanners
import com.akari.reader.ui.components.DraggableAiLauncher
import com.akari.reader.ui.navigation.AboutRoute
import com.akari.reader.ui.navigation.AkariAiWorkspaceRoute
import com.akari.reader.ui.navigation.AnimePlayerRoute
import com.akari.reader.ui.navigation.BrowseRoute
import com.akari.reader.ui.navigation.BrowseSourceRoute
import com.akari.reader.ui.navigation.CategoriesRoute
import com.akari.reader.ui.navigation.DataStorageRoute
import com.akari.reader.ui.navigation.DownloadsRoute
import com.akari.reader.ui.navigation.EcosystemBrowserRoute
import com.akari.reader.ui.navigation.GlobalSearchRoute
import com.akari.reader.ui.navigation.HistoryRoute
import com.akari.reader.ui.navigation.LibraryRoute
import com.akari.reader.ui.navigation.MangaDetailRoute
import com.akari.reader.ui.navigation.MoreRoute
import com.akari.reader.ui.navigation.ReaderRoute
import com.akari.reader.ui.navigation.SettingsDetailRoute
import com.akari.reader.ui.navigation.SettingsRoute
import com.akari.reader.ui.navigation.StatsRoute
import com.akari.reader.ui.navigation.UniversalExtensionsRoute
import com.akari.reader.ui.navigation.UpdatesRoute
import com.akari.reader.ui.screens.anime.AnimePlayerScreen
import com.akari.reader.ui.screens.browse.BrowseScreen
import com.akari.reader.ui.screens.browse.BrowseSourceScreen
import com.akari.reader.ui.screens.browse.BrowseViewModel
import com.akari.reader.ui.screens.browse.EcosystemBrowserScreen
import com.akari.reader.ui.screens.browse.UniversalExtensionsScreen
import com.akari.reader.ui.screens.history.HistoryScreen
import com.akari.reader.ui.screens.library.LibraryScreen
import com.akari.reader.ui.screens.library.LibraryViewModel
import com.akari.reader.ui.screens.manga.MangaDetailScreen
import com.akari.reader.ui.screens.manga.MangaDetailViewModel
import com.akari.reader.ui.screens.more.AboutScreen
import com.akari.reader.ui.screens.more.AkariAiWorkspaceScreen
import com.akari.reader.ui.screens.more.CategoriesScreen
import com.akari.reader.ui.screens.more.DataStorageScreen
import com.akari.reader.ui.screens.more.DownloadQueueScreen
import com.akari.reader.ui.screens.more.MoreScreen
import com.akari.reader.ui.screens.more.MoreViewModel
import com.akari.reader.ui.screens.more.SettingsDetailScreen
import com.akari.reader.ui.screens.more.SettingsMainScreen
import com.akari.reader.ui.screens.more.StatsScreen
import com.akari.reader.ui.screens.reader.ReaderScreen
import com.akari.reader.ui.screens.reader.ReaderViewModel
import com.akari.reader.ui.screens.updates.UpdatesHistoryViewModel
import com.akari.reader.ui.screens.updates.UpdatesScreen
import com.akari.reader.ui.theme.AkariTheme

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AkariApp
        val factory = AkariViewModelFactory(app.repository)

        setContent {
            val settings by app.repository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = com.akari.reader.data.preferences.AkariSettingsSnapshot(),
            )
            var unlocked by rememberSaveable { mutableStateOf(false) }

            AkariTheme(
                appTheme = settings.appTheme,
                themeMode = settings.themeMode,
                amoledDark = settings.amoledDark,
            ) {
                if (settings.appLockEnabled && !unlocked) {
                    AppLockGate(
                        onRequestBiometric = { promptBiometricUnlock { unlocked = true } },
                        onFallbackUnlock = { unlocked = true },
                    )
                } else {
                    AkariRootShell(
                        app = app,
                        factory = factory,
                        downloadedOnly = settings.downloadedOnly,
                        incognitoMode = settings.incognitoMode,
                        aiEnabled = settings.aiConfig.enabled,
                    )
                }
            }
        }
    }

    private fun promptBiometricUnlock(onSuccess: () -> Unit) {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            onSuccess()
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock AKARI")
            .setSubtitle("Authenticate to access your library")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }
}

@Composable
private fun AppLockGate(
    onRequestBiometric: () -> Unit,
    onFallbackUnlock: () -> Unit,
) {
    LaunchedEffect(Unit) { onRequestBiometric() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "Locked",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text("AKARI is locked", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRequestBiometric,
            modifier = Modifier.testTag("app_lock_unlock_button"),
        ) {
            Text("Unlock")
        }
    }
}

private data class TopLevelDestination(
    val label: String,
    val icon: ImageVector,
    val route: Any,
    val testTag: String,
)

@Composable
private fun AkariRootShell(
    app: AkariApp,
    factory: AkariViewModelFactory,
    downloadedOnly: Boolean,
    incognitoMode: Boolean,
    aiEnabled: Boolean,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    var aiLauncherDismissed by rememberSaveable { mutableStateOf(false) }

    val topLevel = remember {
        listOf(
            TopLevelDestination("Library", Icons.Rounded.CollectionsBookmark, LibraryRoute, "nav_library"),
            TopLevelDestination("Updates", Icons.Rounded.NewReleases, UpdatesRoute, "nav_updates"),
            TopLevelDestination("History", Icons.Rounded.History, HistoryRoute, "nav_history"),
            TopLevelDestination("Browse", Icons.Rounded.Explore, BrowseRoute, "nav_browse"),
            TopLevelDestination("More", Icons.Rounded.MoreHoriz, MoreRoute, "nav_more"),
        )
    }

    val isTopLevel = currentDest?.let { dest ->
        dest.hasRoute(LibraryRoute::class) ||
            dest.hasRoute(UpdatesRoute::class) ||
            dest.hasRoute(HistoryRoute::class) ||
            dest.hasRoute(BrowseRoute::class) ||
            dest.hasRoute(MoreRoute::class)
    } ?: true

    val isInReader = currentDest?.hasRoute(ReaderRoute::class) == true ||
        currentDest?.hasRoute(AnimePlayerRoute::class) == true
    val useRail = LocalConfiguration.current.screenWidthDp >= 600

    val navigateTopLevel: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (isTopLevel && !useRail) {
                NavigationBar {
                    topLevel.forEach { item ->
                        val selected = when (item.route) {
                            LibraryRoute -> currentDest?.hasRoute(LibraryRoute::class) == true
                            UpdatesRoute -> currentDest?.hasRoute(UpdatesRoute::class) == true
                            HistoryRoute -> currentDest?.hasRoute(HistoryRoute::class) == true
                            BrowseRoute -> currentDest?.hasRoute(BrowseRoute::class) == true
                            else -> currentDest?.hasRoute(MoreRoute::class) == true
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.testTag),
                        )
                    }
                }
            }
        },
    ) { outerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding),
        ) {
            if (isTopLevel && useRail) {
                NavigationRail {
                    topLevel.forEach { item ->
                        val selected = when (item.route) {
                            LibraryRoute -> currentDest?.hasRoute(LibraryRoute::class) == true
                            UpdatesRoute -> currentDest?.hasRoute(UpdatesRoute::class) == true
                            HistoryRoute -> currentDest?.hasRoute(HistoryRoute::class) == true
                            BrowseRoute -> currentDest?.hasRoute(BrowseRoute::class) == true
                            else -> currentDest?.hasRoute(MoreRoute::class) == true
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.testTag),
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (!isInReader) {
                        ActiveModeBanners(
                            downloadedOnly = downloadedOnly,
                            incognitoMode = incognitoMode,
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = LibraryRoute,
                        modifier = Modifier.weight(1f),
                    ) {
                        composable<LibraryRoute> {
                            val vm: LibraryViewModel = viewModel(factory = factory)
                            LibraryScreen(
                                viewModel = vm,
                                onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                                onContinueReading = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                                onOpenBrowse = { navigateTopLevel(BrowseRoute) },
                            )
                        }

                        composable<UpdatesRoute> {
                            val vm: UpdatesHistoryViewModel = viewModel(factory = factory)
                            UpdatesScreen(
                                viewModel = vm,
                                onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                                onOpenChapter = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                            )
                        }

                        composable<HistoryRoute> {
                            val vm: UpdatesHistoryViewModel = viewModel(factory = factory)
                            HistoryScreen(
                                viewModel = vm,
                                onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                                onResumeChapter = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                            )
                        }

                        composable<BrowseRoute> {
                            val vm: BrowseViewModel = viewModel(factory = factory)
                            BrowseScreen(
                                viewModel = vm,
                                onOpenSource = { id, name ->
                                    navController.navigate(BrowseSourceRoute(id, name))
                                },
                                onOpenGlobalSearch = { navController.navigate(GlobalSearchRoute()) },
                                onOpenUniversalExtensions = { navController.navigate(UniversalExtensionsRoute) },
                                onOpenEcosystem = { eco ->
                                    navController.navigate(EcosystemBrowserRoute(eco.stableId))
                                },
                            )
                        }

                        composable<MoreRoute> {
                            val vm: MoreViewModel = viewModel(factory = factory)
                            MoreScreen(
                                viewModel = vm,
                                onOpenDownloads = { navController.navigate(DownloadsRoute) },
                                onOpenCategories = { navController.navigate(CategoriesRoute) },
                                onOpenStats = { navController.navigate(StatsRoute) },
                                onOpenDataStorage = { navController.navigate(DataStorageRoute) },
                                onOpenAiWorkspace = { navController.navigate(AkariAiWorkspaceRoute) },
                                onOpenSettings = { navController.navigate(SettingsRoute) },
                                onOpenAbout = { navController.navigate(AboutRoute) },
                            )
                        }

                        composable<MangaDetailRoute> { entry ->
                            val route = entry.toRoute<MangaDetailRoute>()
                            val vm: MangaDetailViewModel = viewModel(factory = factory)
                            MangaDetailScreen(
                                mangaId = route.mangaId,
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                onOpenReader = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                            )
                        }

                        composable<ReaderRoute> { entry ->
                            val route = entry.toRoute<ReaderRoute>()
                            val vm: ReaderViewModel = viewModel(factory = factory)
                            ReaderScreen(
                                mangaId = route.mangaId,
                                chapterId = route.chapterId,
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<BrowseSourceRoute> { entry ->
                            val route = entry.toRoute<BrowseSourceRoute>()
                            val vm: BrowseViewModel = viewModel(factory = factory)
                            BrowseSourceScreen(
                                viewModel = vm,
                                sourceId = route.sourceId,
                                title = route.sourceName,
                                onBack = { navController.popBackStack() },
                                onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            )
                        }

                        composable<GlobalSearchRoute> { entry ->
                            val route = entry.toRoute<GlobalSearchRoute>()
                            val vm: BrowseViewModel = viewModel(factory = factory)
                            BrowseSourceScreen(
                                viewModel = vm,
                                sourceId = null,
                                title = "Global Search",
                                initialQuery = route.initialQuery,
                                onBack = { navController.popBackStack() },
                                onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            )
                        }

                        composable<UniversalExtensionsRoute> {
                            val vm: BrowseViewModel = viewModel(factory = factory)
                            UniversalExtensionsScreen(
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                onOpenEcosystemBrowser = { eco ->
                                    navController.navigate(EcosystemBrowserRoute(eco.stableId))
                                },
                            )
                        }

                        composable<EcosystemBrowserRoute> { entry ->
                            val route = entry.toRoute<EcosystemBrowserRoute>()
                            val ecosystem = ExtensionEcosystem.fromStableId(route.ecosystemId)
                                ?: ExtensionEcosystem.MIHON
                            val vm: BrowseViewModel = viewModel(factory = factory)
                            EcosystemBrowserScreen(
                                ecosystem = ecosystem,
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                onOpenReader = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                                onOpenAnimePlayer = { playerRoute -> navController.navigate(playerRoute) },
                            )
                        }

                        composable<AnimePlayerRoute> { entry ->
                            val route = entry.toRoute<AnimePlayerRoute>()
                            val ecoLabel = ExtensionEcosystem.fromStableId(route.ecosystemId)?.label
                                ?: route.ecosystemId
                            AnimePlayerScreen(
                                ecosystemLabel = ecoLabel,
                                seriesTitle = route.title,
                                episodeTitle = route.episodeTitle,
                                primaryStreamUrl = route.streamUrl,
                                primaryMimeType = route.mimeType,
                                subtitleUrl = route.subtitleUrl,
                                availableStreams = app.repository.lastResolvedAnimeStreams,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<CategoriesRoute> {
                            val vm: MoreViewModel = viewModel(factory = factory)
                            CategoriesScreen(viewModel = vm, onBack = { navController.popBackStack() })
                        }

                        composable<DownloadsRoute> {
                            val vm: MoreViewModel = viewModel(factory = factory)
                            DownloadQueueScreen(viewModel = vm, onBack = { navController.popBackStack() })
                        }

                        composable<StatsRoute> {
                            val vm: MoreViewModel = viewModel(factory = factory)
                            StatsScreen(viewModel = vm, onBack = { navController.popBackStack() })
                        }

                        composable<DataStorageRoute> {
                            val vm: MoreViewModel = viewModel(factory = factory)
                            DataStorageScreen(viewModel = vm, onBack = { navController.popBackStack() })
                        }

                        composable<SettingsRoute> {
                            SettingsMainScreen(
                                onBack = { navController.popBackStack() },
                                onOpenCategory = { cat -> navController.navigate(SettingsDetailRoute(cat)) },
                                onOpenUniversalExtensions = { navController.navigate(UniversalExtensionsRoute) },
                                onOpenAiWorkspace = { navController.navigate(AkariAiWorkspaceRoute) },
                            )
                        }

                        composable<SettingsDetailRoute> { entry ->
                            val route = entry.toRoute<SettingsDetailRoute>()
                            val vm: MoreViewModel = viewModel(factory = factory)
                            SettingsDetailScreen(
                                category = route.category,
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<AkariAiWorkspaceRoute> {
                            val vm: MoreViewModel = viewModel(factory = factory)
                            AkariAiWorkspaceScreen(viewModel = vm, onBack = { navController.popBackStack() })
                        }

                        composable<AboutRoute> {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }

                DraggableAiLauncher(
                    visible = aiEnabled && !aiLauncherDismissed && !isInReader,
                    onOpenWorkspace = { navController.navigate(AkariAiWorkspaceRoute) },
                    onDismiss = { aiLauncherDismissed = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 20.dp),
                )
            }
        }
    }
}
