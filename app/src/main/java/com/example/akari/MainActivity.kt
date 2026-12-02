package com.example.akari

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.akari.core.configureAppCheck
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.ui.navigation.AboutRoute
import com.example.akari.ui.navigation.AiDiagnosticsSelfTestRoute
import com.example.akari.ui.navigation.AiKnowledgeRoute
import com.example.akari.ui.navigation.AiModelsPerformanceRoute
import com.example.akari.ui.navigation.AiSecurityAuditRoute
import com.example.akari.ui.navigation.AiSpecialistSettingsRoute
import com.example.akari.ui.navigation.AiSpecialistsRoute
import com.example.akari.ui.navigation.AiWorkspaceRoute
import com.example.akari.ui.navigation.BrowseRoute
import com.example.akari.ui.navigation.CategoriesRoute
import com.example.akari.ui.navigation.DownloadQueueRoute
import com.example.akari.ui.navigation.GlobalSearchRoute
import com.example.akari.ui.navigation.HistoryRoute
import com.example.akari.ui.navigation.LibraryRoute
import com.example.akari.ui.navigation.MangaDetailRoute
import com.example.akari.ui.navigation.MoreRoute
import com.example.akari.ui.navigation.OnboardingRoute
import com.example.akari.ui.navigation.ReaderRoute
import com.example.akari.ui.navigation.SettingsRoute
import com.example.akari.ui.navigation.SourceBrowseRoute
import com.example.akari.ui.navigation.StatisticsRoute
import com.example.akari.ui.navigation.UpdatesRoute
import com.example.akari.ui.screens.ai.AiDiagnosticsSelfTestScreen
import com.example.akari.ui.screens.ai.AiKnowledgeScreen
import com.example.akari.ui.screens.ai.AiModelsPerformanceScreen
import com.example.akari.ui.screens.ai.AiSecurityAuditScreen
import com.example.akari.ui.screens.ai.AiSpecialistSettingsScreen
import com.example.akari.ui.screens.ai.AiSpecialistsScreen
import com.example.akari.ui.screens.ai.AiViewModel
import com.example.akari.ui.screens.ai.AiWorkspaceScreen
import com.example.akari.ui.screens.browse.BrowseScreen
import com.example.akari.ui.screens.browse.GlobalSearchScreen
import com.example.akari.ui.screens.browse.SourceBrowseScreen
import com.example.akari.ui.screens.detail.MangaDetailScreen
import com.example.akari.ui.screens.history.HistoryScreen
import com.example.akari.ui.screens.history.HistoryViewModel
import com.example.akari.ui.screens.library.LibraryScreen
import com.example.akari.ui.screens.library.LibraryViewModel
import com.example.akari.ui.screens.more.AboutScreen
import com.example.akari.ui.screens.more.CategoriesScreen
import com.example.akari.ui.screens.more.DownloadQueueScreen
import com.example.akari.ui.screens.more.MoreScreen
import com.example.akari.ui.screens.more.SettingsScreen
import com.example.akari.ui.screens.more.StatisticsScreen
import com.example.akari.ui.screens.onboarding.OnboardingScreen
import com.example.akari.ui.screens.reader.ReaderScreen
import com.example.akari.ui.screens.updates.UpdatesScreen
import com.example.akari.ui.screens.updates.UpdatesViewModel
import com.example.akari.ui.theme.AkariTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before setContent / ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        val container = (application as AkariApplication).container

        setContent {
            val appTheme by container.preferences.appTheme.collectAsStateWithLifecycle()
            val themeMode by container.preferences.themeMode.collectAsStateWithLifecycle()
            val amoledDark by container.preferences.amoledDark.collectAsStateWithLifecycle()
            val dynamicColor by container.preferences.dynamicColor.collectAsStateWithLifecycle()
            val onboardingCompleted by container.preferences.onboardingCompleted.collectAsStateWithLifecycle()

            AkariTheme(
                appTheme = appTheme,
                themeMode = themeMode,
                amoledDark = amoledDark,
                dynamicColor = dynamicColor,
            ) {
                AkariRootApp(
                    container = container,
                    onboardingCompleted = onboardingCompleted,
                )
            }
        }
    }
}

private data class TopTab(
    val route: Any,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String,
)

@Composable
fun AkariRootApp(
    container: AppContainer,
    onboardingCompleted: Boolean,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val aiViewModel: AiViewModel = viewModel(
        factory = AiViewModel.Factory(container.aiCoordinator, container.aiSelfTestRunner),
    )

    val topTabs = listOf(
        TopTab(LibraryRoute, "Library", Icons.Rounded.CollectionsBookmark, "tab_library"),
        TopTab(UpdatesRoute, "Updates", Icons.Rounded.Newspaper, "tab_updates"),
        TopTab(HistoryRoute, "History", Icons.Rounded.History, "tab_history"),
        TopTab(BrowseRoute, "Browse", Icons.Rounded.Explore, "tab_browse"),
        TopTab(MoreRoute, "More", Icons.Rounded.MoreHoriz, "tab_more"),
    )

    val isTopLevel = currentDest != null && (
        currentDest.hasRoute<LibraryRoute>() ||
            currentDest.hasRoute<UpdatesRoute>() ||
            currentDest.hasRoute<HistoryRoute>() ||
            currentDest.hasRoute<BrowseRoute>() ||
            currentDest.hasRoute<MoreRoute>()
        )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevel && !isExpandedScreen) {
                    NavigationBar {
                        topTabs.forEach { tab ->
                            val selected = when (tab.route) {
                                is LibraryRoute -> currentDest?.hasRoute<LibraryRoute>() == true
                                is UpdatesRoute -> currentDest?.hasRoute<UpdatesRoute>() == true
                                is HistoryRoute -> currentDest?.hasRoute<HistoryRoute>() == true
                                is BrowseRoute -> currentDest?.hasRoute<BrowseRoute>() == true
                                else -> currentDest?.hasRoute<MoreRoute>() == true
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (isTopLevel && isExpandedScreen) {
                    NavigationRail {
                        topTabs.forEach { tab ->
                            val selected = when (tab.route) {
                                is LibraryRoute -> currentDest?.hasRoute<LibraryRoute>() == true
                                is UpdatesRoute -> currentDest?.hasRoute<UpdatesRoute>() == true
                                is HistoryRoute -> currentDest?.hasRoute<HistoryRoute>() == true
                                is BrowseRoute -> currentDest?.hasRoute<BrowseRoute>() == true
                                else -> currentDest?.hasRoute<MoreRoute>() == true
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = if (onboardingCompleted) LibraryRoute else OnboardingRoute,
                    modifier = Modifier.weight(1f),
                ) {
                    composable<OnboardingRoute> {
                        val appTheme by container.preferences.appTheme.collectAsStateWithLifecycle()
                        val themeMode by container.preferences.themeMode.collectAsStateWithLifecycle()
                        val amoled by container.preferences.amoledDark.collectAsStateWithLifecycle()
                        OnboardingScreen(
                            selectedTheme = appTheme,
                            themeMode = themeMode,
                            amoledDark = amoled,
                            onSelectTheme = container.preferences::setAppTheme,
                            onSelectThemeMode = container.preferences::setThemeMode,
                            onToggleAmoled = container.preferences::setAmoledDark,
                            onComplete = {
                                container.preferences.setOnboardingCompleted(true)
                                navController.navigate(LibraryRoute) {
                                    popUpTo<OnboardingRoute> { inclusive = true }
                                }
                            },
                        )
                    }

                    composable<LibraryRoute> {
                        val vm: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory(container.repository))
                        LibraryScreen(
                            viewModel = vm,
                            onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            onNavigateBrowse = { navController.navigate(BrowseRoute) },
                            onOpenGlobalSearch = { q -> navController.navigate(GlobalSearchRoute(q)) },
                            isExpandedScreen = isExpandedScreen,
                        )
                    }

                    composable<UpdatesRoute> {
                        val vm: UpdatesViewModel = viewModel(factory = UpdatesViewModel.Factory(container.repository))
                        UpdatesScreen(
                            viewModel = vm,
                            onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            onOpenChapter = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                        )
                    }

                    composable<HistoryRoute> {
                        val vm: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(container.repository))
                        HistoryScreen(
                            viewModel = vm,
                            onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            onResumeChapter = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                        )
                    }

                    composable<BrowseRoute> {
                        BrowseScreen(
                            repository = container.repository,
                            onOpenSource = { sId, sName, latest ->
                                navController.navigate(SourceBrowseRoute(sId, sName, latest = latest))
                            },
                            onOpenGlobalSearch = { q -> navController.navigate(GlobalSearchRoute(q)) },
                            onOpenW2eAi = {
                                navController.navigate(
                                    AiWorkspaceRoute(
                                        initialSpecialistId = AiSpecialistId.W2E.id,
                                        initialPrompt = "Generate an HTTPS W2E CSS selector manifest",
                                    ),
                                )
                            },
                        )
                    }

                    composable<MoreRoute> {
                        MoreScreen(
                            repository = container.repository,
                            onOpenDownloadQueue = { navController.navigate(DownloadQueueRoute) },
                            onOpenCategories = { navController.navigate(CategoriesRoute) },
                            onOpenStatistics = { navController.navigate(StatisticsRoute) },
                            onOpenSettings = { navController.navigate(SettingsRoute()) },
                            onOpenAbout = { navController.navigate(AboutRoute) },
                            onOpenAiWorkspace = { navController.navigate(AiWorkspaceRoute()) },
                            onOpenAiSpecialists = { navController.navigate(AiSpecialistsRoute) },
                            onOpenAiDiagnostics = { navController.navigate(AiDiagnosticsSelfTestRoute) },
                        )
                    }

                    composable<MangaDetailRoute> { entry ->
                        val args = entry.toRoute<MangaDetailRoute>()
                        MangaDetailScreen(
                            repository = container.repository,
                            mangaId = args.mangaId,
                            onBack = { navController.popBackStack() },
                            onOpenReader = { mId, cId -> navController.navigate(ReaderRoute(mId, cId)) },
                            onOpenAiAssist = { specId, mId, prompt ->
                                navController.navigate(AiWorkspaceRoute(specId, mId, prompt))
                            },
                        )
                    }

                    composable<ReaderRoute> { entry ->
                        val args = entry.toRoute<ReaderRoute>()
                        ReaderScreen(
                            repository = container.repository,
                            mangaId = args.mangaId,
                            chapterId = args.chapterId,
                            onBack = { navController.popBackStack() },
                            onNavigateChapter = { nextId ->
                                navController.navigate(ReaderRoute(args.mangaId, nextId)) {
                                    popUpTo<ReaderRoute> { inclusive = true }
                                }
                            },
                            onOpenAiAssist = { specId, mId, prompt ->
                                navController.navigate(AiWorkspaceRoute(specId, mId, prompt))
                            },
                        )
                    }

                    composable<SourceBrowseRoute> { entry ->
                        val args = entry.toRoute<SourceBrowseRoute>()
                        SourceBrowseScreen(
                            repository = container.repository,
                            sourceId = args.sourceId,
                            sourceName = args.sourceName,
                            initialQuery = args.initialQuery,
                            latest = args.latest,
                            onBack = { navController.popBackStack() },
                            onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                        )
                    }

                    composable<GlobalSearchRoute> { entry ->
                        val args = entry.toRoute<GlobalSearchRoute>()
                        GlobalSearchScreen(
                            repository = container.repository,
                            initialQuery = args.initialQuery,
                            onBack = { navController.popBackStack() },
                            onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            onOpenAiSearch = { q ->
                                navController.navigate(
                                    AiWorkspaceRoute(
                                        initialSpecialistId = AiSpecialistId.SEARCH.id,
                                        initialPrompt = q,
                                    ),
                                )
                            },
                        )
                    }

                    composable<DownloadQueueRoute> {
                        DownloadQueueScreen(container.repository, onBack = { navController.popBackStack() })
                    }

                    composable<CategoriesRoute> {
                        CategoriesScreen(container.repository, onBack = { navController.popBackStack() })
                    }

                    composable<StatisticsRoute> {
                        StatisticsScreen(container.repository, onBack = { navController.popBackStack() })
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            repository = container.repository,
                            onBack = { navController.popBackStack() },
                            onOpenAiSettings = { navController.navigate(AiSpecialistSettingsRoute("core")) },
                        )
                    }

                    composable<AboutRoute> {
                        AboutScreen(onBack = { navController.popBackStack() })
                    }

                    // Complete AI System Routes
                    composable<AiWorkspaceRoute> { entry ->
                        val args = entry.toRoute<AiWorkspaceRoute>()
                        AiWorkspaceScreen(
                            viewModel = aiViewModel,
                            initialSpecialistId = args.initialSpecialistId,
                            initialMangaId = args.initialMangaId,
                            initialPrompt = args.initialPrompt,
                            onBack = { navController.popBackStack() },
                            onOpenSpecialists = { navController.navigate(AiSpecialistsRoute) },
                            onOpenSpecialistSettings = { specId -> navController.navigate(AiSpecialistSettingsRoute(specId)) },
                            onOpenModelsPerformance = { navController.navigate(AiModelsPerformanceRoute) },
                            onOpenKnowledge = { navController.navigate(AiKnowledgeRoute) },
                            onOpenSecurityAudit = { navController.navigate(AiSecurityAuditRoute) },
                            onOpenDiagnosticsSelfTest = { navController.navigate(AiDiagnosticsSelfTestRoute) },
                        )
                    }

                    composable<AiSpecialistsRoute> {
                        AiSpecialistsScreen(
                            viewModel = aiViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenSettings = { spec -> navController.navigate(AiSpecialistSettingsRoute(spec.id)) },
                            onLaunchInWorkspace = { spec ->
                                navController.navigate(AiWorkspaceRoute(initialSpecialistId = spec.id))
                            },
                        )
                    }

                    composable<AiSpecialistSettingsRoute> { entry ->
                        val args = entry.toRoute<AiSpecialistSettingsRoute>()
                        AiSpecialistSettingsScreen(
                            viewModel = aiViewModel,
                            specialistId = args.specialistId,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable<AiModelsPerformanceRoute> {
                        AiModelsPerformanceScreen(aiViewModel, onBack = { navController.popBackStack() })
                    }

                    composable<AiKnowledgeRoute> {
                        AiKnowledgeScreen(aiViewModel, onBack = { navController.popBackStack() })
                    }

                    composable<AiSecurityAuditRoute> {
                        AiSecurityAuditScreen(aiViewModel, onBack = { navController.popBackStack() })
                    }

                    composable<AiDiagnosticsSelfTestRoute> {
                        AiDiagnosticsSelfTestScreen(aiViewModel, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
