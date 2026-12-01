package com.akari.reader.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.akari.reader.core.model.MediaType
import com.akari.reader.localization.AkariStrings
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.AkariNavTab
import com.akari.reader.ui.components.AkariNavigationBar
import com.akari.reader.ui.components.AkariNavigationRail
import com.akari.reader.ui.components.ExtensionReviewDialog
import com.akari.reader.ui.components.FloatingAiOrbOverlay
import com.akari.reader.ui.navigation.AkariRoute
import com.akari.reader.ui.screens.AiWorkspaceScreen
import com.akari.reader.ui.screens.AnimePlayerScreen
import com.akari.reader.ui.screens.BackupRestoreScreen
import com.akari.reader.ui.screens.BrowseScreen
import com.akari.reader.ui.screens.CloudLibraryWebViewScreen
import com.akari.reader.ui.screens.CoreSettingsScreen
import com.akari.reader.ui.screens.DownloadsScreen
import com.akari.reader.ui.screens.ExtensionDetailScreen
import com.akari.reader.ui.screens.ExtensionsScreen
import com.akari.reader.ui.screens.GoogleDriveScreen
import com.akari.reader.ui.screens.HistoryScreen
import com.akari.reader.ui.screens.LanguageManagerScreen
import com.akari.reader.ui.screens.LibraryScreen
import com.akari.reader.ui.screens.MangaReaderScreen
import com.akari.reader.ui.screens.MediaDetailScreen
import com.akari.reader.ui.screens.MoreScreen
import com.akari.reader.ui.screens.NovelReaderScreen
import com.akari.reader.ui.screens.StorageManagerScreen
import com.akari.reader.ui.screens.ThemeStudioScreen
import com.akari.reader.ui.screens.UpdatesScreen
import com.akari.reader.ui.theme.AkariTheme
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.MainViewModel
import com.akari.reader.ui.viewmodel.ReaderViewModel

private data class TopLevelTab(
    val route: AkariRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@Composable
fun AkariApp(
    widthSizeClass: WindowWidthSizeClass,
    isInPictureInPictureMode: Boolean = false,
    onRequestPiP: () -> Boolean = { false },
    mainViewModel: MainViewModel = viewModel(),
    readerViewModel: ReaderViewModel = viewModel(),
    aiViewModel: AiWorkspaceViewModel = viewModel(),
) {
    val themeCustomization by mainViewModel.themeCustomization.collectAsStateWithLifecycle()
    val activeLang by mainViewModel.activeLanguageCode.collectAsStateWithLifecycle()
    val customPacksMap by mainViewModel.customPacksMap.collectAsStateWithLifecycle()
    val customPacks by mainViewModel.customLanguagePacks.collectAsStateWithLifecycle()
    val floatingOrbEnabled by mainViewModel.floatingAiOrbEnabled.collectAsStateWithLifecycle()
    val readerPrefs by mainViewModel.readerPreferences.collectAsStateWithLifecycle()
    val downloadPrefs by mainViewModel.downloadPreferences.collectAsStateWithLifecycle()
    val storagePrefs by mainViewModel.storagePreferences.collectAsStateWithLifecycle()

    val libraryItems by mainViewModel.libraryItems.collectAsStateWithLifecycle()
    val libraryCategories by mainViewModel.libraryCategories.collectAsStateWithLifecycle()
    val libraryUpdates by mainViewModel.libraryUpdates.collectAsStateWithLifecycle()
    val history by mainViewModel.historyEntries.collectAsStateWithLifecycle()
    val downloads by mainViewModel.downloads.collectAsStateWithLifecycle()
    val extensions by mainViewModel.extensions.collectAsStateWithLifecycle()
    val repos by mainViewModel.repos.collectAsStateWithLifecycle()
    val ecosystemSources by mainViewModel.ecosystemSources.collectAsStateWithLifecycle()
    val ecosystemBusy by mainViewModel.ecosystemBusy.collectAsStateWithLifecycle()
    val exportedTsv by mainViewModel.exportedImmersionTsv.collectAsStateWithLifecycle()
    val backupBusy by mainViewModel.backupBusy.collectAsStateWithLifecycle()
    val backupStatus by mainViewModel.backupStatus.collectAsStateWithLifecycle()
    val driveConnected by mainViewModel.driveConnected.collectAsStateWithLifecycle()
    val universalExtensions by mainViewModel.universalExtensions.collectAsStateWithLifecycle()
    val repoFetchBusy by mainViewModel.repoFetchBusy.collectAsStateWithLifecycle()
    val repoInlineStatus by mainViewModel.repoInlineStatus.collectAsStateWithLifecycle()
    val extensionInstallProgress by mainViewModel.extensionInstallProgress.collectAsStateWithLifecycle()
    val browseState by mainViewModel.browseState.collectAsStateWithLifecycle()
    val pendingReview by mainViewModel.pendingExtensionReview.collectAsStateWithLifecycle()
    val statusBanner by mainViewModel.statusBanner.collectAsStateWithLifecycle()

    val localizedStrings = remember(activeLang, customPacksMap) {
        AkariStrings.resolve(activeLang, customPacksMap)
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            mainViewModel.importLocalFile(uri)
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusBanner()
        }
    }

    val topLevelTabs = remember(localizedStrings) {
        listOf(
            TopLevelTab(
                AkariRoute.Library,
                localizedStrings.navLibrary,
                Icons.Filled.CollectionsBookmark,
                Icons.Outlined.CollectionsBookmark,
                "nav_library",
            ),
            TopLevelTab(
                AkariRoute.Updates,
                localizedStrings.navUpdates,
                Icons.Filled.NewReleases,
                Icons.Outlined.NewReleases,
                "nav_updates",
            ),
            TopLevelTab(
                AkariRoute.History,
                localizedStrings.navHistory,
                Icons.Filled.History,
                Icons.Outlined.History,
                "nav_history",
            ),
            TopLevelTab(
                AkariRoute.Browse,
                localizedStrings.navBrowse,
                Icons.Filled.Explore,
                Icons.Outlined.Explore,
                "nav_browse",
            ),
            TopLevelTab(
                AkariRoute.More,
                localizedStrings.navMore,
                Icons.Filled.MoreHoriz,
                Icons.Outlined.MoreHoriz,
                "nav_more",
            ),
        )
    }

    val showPrimaryNav = !isInPictureInPictureMode && (
        currentDest?.let { dest ->
            dest.hasRoute<AkariRoute.Library>() ||
                dest.hasRoute<AkariRoute.Updates>() ||
                dest.hasRoute<AkariRoute.History>() ||
                dest.hasRoute<AkariRoute.Browse>() ||
                dest.hasRoute<AkariRoute.More>()
        } ?: true
        )

    val showFloatingOrb = !isInPictureInPictureMode &&
        floatingOrbEnabled &&
        currentDest?.hasRoute<AkariRoute.AiWorkspace>() != true &&
        currentDest?.hasRoute<AkariRoute.AnimePlayer>() != true &&
        currentDest?.hasRoute<AkariRoute.CloudLibraryWebView>() != true

    val useNavRail = widthSizeClass != WindowWidthSizeClass.Compact

    fun openChapter(mediaId: String, chapterId: String, mediaType: MediaType) {
        when (mediaType) {
            MediaType.MANGA -> navController.navigate(AkariRoute.MangaReader(mediaId, chapterId))
            MediaType.NOVEL -> navController.navigate(AkariRoute.NovelReader(mediaId, chapterId))
            MediaType.ANIME -> navController.navigate(AkariRoute.AnimePlayer(mediaId, chapterId))
        }
    }

    fun launchSafImport() {
        filePickerLauncher.launch(
            arrayOf(
                "text/*",
                "application/epub+zip",
                "application/vnd.comicbook+zip",
                "application/zip",
                "application/json",
                "application/x-fictionbook+xml",
                "application/octet-stream",
                "video/*",
            ),
        )
    }

    CompositionLocalProvider(LocalAkariStrings provides localizedStrings) {
        AkariTheme(customization = themeCustomization) {
            val tokens = LocalAkariDesignTokens.current
            val navTabs = topLevelTabs.map { tab ->
                AkariNavTab(
                    label = tab.label,
                    selectedIcon = tab.selectedIcon,
                    unselectedIcon = tab.unselectedIcon,
                    tag = tab.tag,
                    selected = currentDest?.hasRoute(tab.route::class) == true,
                    onClick = {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = tokens.colors.appBackground,
                    contentColor = tokens.colors.textColor,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showPrimaryNav && !useNavRail) {
                            AkariNavigationBar(tabs = navTabs)
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (showPrimaryNav && useNavRail) {
                            AkariNavigationRail(tabs = navTabs)
                        }

                        NavHost(
                            navController = navController,
                            startDestination = AkariRoute.Library,
                            modifier = Modifier.weight(1f),
                        ) {
                            composable<AkariRoute.Library> {
                                LibraryScreen(
                                    items = libraryItems,
                                    categories = libraryCategories,
                                    onCreateCategory = mainViewModel::createCategory,
                                    onDeleteCategory = mainViewModel::deleteCategory,
                                    onMediaClick = { id -> navController.navigate(AkariRoute.MediaDetail(id)) },
                                    onNavigateBrowse = { navController.navigate(AkariRoute.Browse) },
                                    onImportLocalFile = ::launchSafImport,
                                )
                            }
                            composable<AkariRoute.Updates> {
                                UpdatesScreen(
                                    updates = libraryUpdates,
                                    onOpenMedia = { id -> navController.navigate(AkariRoute.MediaDetail(id)) },
                                )
                            }
                            composable<AkariRoute.History> {
                                HistoryScreen(
                                    history = history,
                                    onResume = ::openChapter,
                                    onDeleteEntry = mainViewModel::deleteHistoryEntry,
                                    onClearAll = mainViewModel::clearHistory,
                                )
                            }
                            composable<AkariRoute.Browse> {
                                BrowseScreen(
                                    state = browseState,
                                    installedExtensions = extensions,
                                    ecosystemSources = ecosystemSources,
                                    onSelectType = mainViewModel::selectBrowseType,
                                    onSelectEcosystemSource = mainViewModel::selectEcosystemSourceForBrowse,
                                    onQueryChange = mainViewModel::updateBrowseQuery,
                                    onSearch = { mainViewModel.searchBrowse() },
                                    onMediaClick = { id -> navController.navigate(AkariRoute.MediaDetail(id)) },
                                    onImportLocalFile = ::launchSafImport,
                                    onOpenExtensions = { navController.navigate(AkariRoute.Extensions) },
                                )
                            }
                            composable<AkariRoute.More> {
                                MoreScreen(
                                    downloadsCount = downloads.size,
                                    extensionsCount = extensions.size + ecosystemSources.size,
                                    activeLanguageCode = activeLang,
                                    driveConnected = driveConnected,
                                    onOpenDownloads = { navController.navigate(AkariRoute.Downloads) },
                                    onOpenExtensions = { navController.navigate(AkariRoute.Extensions) },
                                    onOpenAiWorkspace = { navController.navigate(AkariRoute.AiWorkspace) },
                                    onOpenStorageManager = { navController.navigate(AkariRoute.StorageManager) },
                                    onOpenGoogleDrive = { navController.navigate(AkariRoute.GoogleDrive) },
                                    onOpenCloudWebView = { navController.navigate(AkariRoute.CloudLibraryWebView) },
                                    onOpenThemeStudio = { navController.navigate(AkariRoute.ThemeStudio) },
                                    onOpenLanguageManager = { navController.navigate(AkariRoute.LanguageManager) },
                                    onOpenBackupRestore = { navController.navigate(AkariRoute.BackupRestore) },
                                    onOpenSettings = { navController.navigate(AkariRoute.CoreSettings) },
                                )
                            }
                            composable<AkariRoute.MediaDetail> { backStackEntry ->
                                val route = backStackEntry.toRoute<AkariRoute.MediaDetail>()
                                MediaDetailScreen(
                                    mediaId = route.mediaId,
                                    readerViewModel = readerViewModel,
                                    availableCategories = libraryCategories.map {
                                        it.name
                                    }.ifEmpty { listOf("Default") },
                                    onBack = { navController.popBackStack() },
                                    onToggleLibrary = mainViewModel::toggleLibrary,
                                    onOpenChapter = ::openChapter,
                                )
                            }
                            composable<AkariRoute.MangaReader> { backStackEntry ->
                                val route = backStackEntry.toRoute<AkariRoute.MangaReader>()
                                MangaReaderScreen(
                                    mediaId = route.mediaId,
                                    chapterId = route.chapterId,
                                    readerMode = readerPrefs.mangaReaderMode,
                                    onChangeReaderMode = mainViewModel::setMangaReaderMode,
                                    readerViewModel = readerViewModel,
                                    aiViewModel = aiViewModel,
                                    onBack = { navController.popBackStack() },
                                    onNavigateChapter = { nextId ->
                                        navController.navigate(AkariRoute.MangaReader(route.mediaId, nextId)) {
                                            popUpTo(AkariRoute.MangaReader(route.mediaId, route.chapterId)) {
                                                inclusive = true
                                            }
                                        }
                                    },
                                )
                            }
                            composable<AkariRoute.NovelReader> { backStackEntry ->
                                val route = backStackEntry.toRoute<AkariRoute.NovelReader>()
                                NovelReaderScreen(
                                    mediaId = route.mediaId,
                                    chapterId = route.chapterId,
                                    readerPreferences = readerPrefs,
                                    onUpdateTypography = mainViewModel::setNovelTypography,
                                    onUpdateLayoutAndFont = mainViewModel::setNovelLayoutAndFont,
                                    onUpdateSurface = mainViewModel::setNovelSurfaceTheme,
                                    readerViewModel = readerViewModel,
                                    aiViewModel = aiViewModel,
                                    onBack = { navController.popBackStack() },
                                    onNavigateChapter = { nextId ->
                                        navController.navigate(AkariRoute.NovelReader(route.mediaId, nextId)) {
                                            popUpTo(AkariRoute.NovelReader(route.mediaId, route.chapterId)) {
                                                inclusive = true
                                            }
                                        }
                                    },
                                )
                            }
                            composable<AkariRoute.AnimePlayer> { backStackEntry ->
                                val route = backStackEntry.toRoute<AkariRoute.AnimePlayer>()
                                AnimePlayerScreen(
                                    mediaId = route.mediaId,
                                    chapterId = route.chapterId,
                                    readerViewModel = readerViewModel,
                                    isInPictureInPictureMode = isInPictureInPictureMode,
                                    onRequestPiP = onRequestPiP,
                                    onOpenGoogleDrive = { navController.navigate(AkariRoute.GoogleDrive) },
                                    onBack = { navController.popBackStack() },
                                    onNavigateEpisode = { nextId ->
                                        navController.navigate(AkariRoute.AnimePlayer(route.mediaId, nextId)) {
                                            popUpTo(AkariRoute.AnimePlayer(route.mediaId, route.chapterId)) {
                                                inclusive = true
                                            }
                                        }
                                    },
                                )
                            }
                            composable<AkariRoute.Downloads> {
                                DownloadsScreen(
                                    downloads = downloads,
                                    downloadPreferences = downloadPrefs,
                                    onBack = { navController.popBackStack() },
                                    onPauseTask = mainViewModel::pauseDownload,
                                    onResumeTask = mainViewModel::resumeDownload,
                                    onCancelTask = mainViewModel::cancelDownload,
                                    onRetryTask = mainViewModel::retryDownload,
                                    onBoostPriority = mainViewModel::setDownloadPriority,
                                    onDeleteTask = mainViewModel::deleteDownload,
                                    onClearCompleted = mainViewModel::clearCompletedDownloads,
                                    onUpdateDownloadPrefs = mainViewModel::updateDownloadPreferences,
                                )
                            }
                            composable<AkariRoute.Extensions> {
                                ExtensionsScreen(
                                    extensions = extensions,
                                    repos = repos,
                                    ecosystemSources = ecosystemSources,
                                    universalExtensions = universalExtensions,
                                    repoFetchBusy = repoFetchBusy,
                                    repoInlineStatus = repoInlineStatus,
                                    isBusy = ecosystemBusy,
                                    exportedTsv = exportedTsv,
                                    onBack = { navController.popBackStack() },
                                    onFetchUniversalRepository = mainViewModel::fetchUniversalRepository,
                                    onOpenUniversalExtension = { extId ->
                                        navController.navigate(AkariRoute.ExtensionDetail(extId))
                                    },
                                    onImportJsonFile = ::launchSafImport,
                                    onSubmitManifestJson = mainViewModel::submitExtensionManifestForReview,
                                    onRemoveExtension = mainViewModel::removeExtension,
                                    onAddRepo = mainViewModel::addRepo,
                                    onRemoveRepo = mainViewModel::removeRepo,
                                    onImportEcosystemUrl = mainViewModel::importEcosystemFromUrl,
                                    onImportEcosystemPayload = mainViewModel::importEcosystemPayload,
                                    onDeleteEcosystemSource = mainViewModel::deleteEcosystemSource,
                                    onBrowseEcosystemSource = { src ->
                                        mainViewModel.selectEcosystemSourceForBrowse(src)
                                        navController.navigate(AkariRoute.Browse)
                                    },
                                    onExportImmersionTsv = mainViewModel::exportImmersionTsv,
                                    onDismissExportedTsv = mainViewModel::clearExportedTsv,
                                )
                            }
                            composable<AkariRoute.ExtensionDetail> { backStackEntry ->
                                val route = backStackEntry.toRoute<AkariRoute.ExtensionDetail>()
                                val extFlow = remember(route.extensionId) {
                                    mainViewModel.observeUniversalExtension(route.extensionId)
                                }
                                val depsFlow = remember(route.extensionId) {
                                    mainViewModel.observeExtensionDependencies(route.extensionId)
                                }
                                ExtensionDetailScreen(
                                    extensionId = route.extensionId,
                                    extensionFlow = extFlow,
                                    dependenciesFlow = depsFlow,
                                    installProgress = extensionInstallProgress[route.extensionId],
                                    onBack = { navController.popBackStack() },
                                    onCheckCompatibility = mainViewModel::checkExtensionCompatibility,
                                    onInstallAndVerify = mainViewModel::installAndVerifyExtension,
                                    onTestExecute = mainViewModel::testExecuteUniversalExtension,
                                    onOpenInBrowse = { ext ->
                                        val matchingSource = ecosystemSources.firstOrNull {
                                            it.id == "eco_${ext.id}" || it.ecosystemId == ext.ecosystemId
                                        }
                                        if (matchingSource != null) {
                                            mainViewModel.selectEcosystemSourceForBrowse(matchingSource)
                                        }
                                        navController.navigate(AkariRoute.Browse)
                                    },
                                    onUninstall = mainViewModel::uninstallUniversalExtension,
                                )
                            }
                            composable<AkariRoute.AiWorkspace> {
                                AiWorkspaceScreen(
                                    aiViewModel = aiViewModel,
                                    onSubmitAuthoredExtension = mainViewModel::submitExtensionManifestForReview,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.ThemeStudio> {
                                ThemeStudioScreen(
                                    customization = themeCustomization,
                                    onSetThemeMode = mainViewModel::setThemeMode,
                                    onSelectPreset = mainViewModel::setThemePreset,
                                    onSetColors = mainViewModel::setThemeColors,
                                    onUpdateCustomPalette = mainViewModel::updateCustomColorPalette,
                                    onResetToDefault = mainViewModel::resetThemeToDefault,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.LanguageManager> {
                                LanguageManagerScreen(
                                    activeLanguageCode = activeLang,
                                    customPacks = customPacks,
                                    onSelectLanguage = mainViewModel::setLanguageCode,
                                    onSaveCustomPack = mainViewModel::saveCustomLanguagePack,
                                    onDeleteCustomPack = mainViewModel::deleteCustomLanguagePack,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.CoreSettings> {
                                CoreSettingsScreen(
                                    floatingAiOrbEnabled = floatingOrbEnabled,
                                    readerPreferences = readerPrefs,
                                    storagePreferences = storagePrefs,
                                    onToggleFloatingOrb = mainViewModel::setFloatingAiOrbEnabled,
                                    onSetMangaReaderMode = mainViewModel::setMangaReaderMode,
                                    onUpdateMangaPrefs = mainViewModel::updateMangaPreferences,
                                    onUpdateNovelPrefs = mainViewModel::updateNovelPreferences,
                                    onResetNovelPrefs = mainViewModel::resetNovelPreferences,
                                    onUpdateAnimePrefs = mainViewModel::updateAnimePreferences,
                                    onUpdateDownloadPrefs = mainViewModel::updateDownloadPreferences,
                                    onUpdateStoragePrefs = mainViewModel::updateStoragePreferences,
                                    onSaveCloudUrl = { url -> mainViewModel.setCloudLibrarySettings(url, "") },
                                    onOpenStorageManager = { navController.navigate(AkariRoute.StorageManager) },
                                    onOpenGoogleDrive = { navController.navigate(AkariRoute.GoogleDrive) },
                                    onOpenBackupRestore = { navController.navigate(AkariRoute.BackupRestore) },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.BackupRestore> {
                                BackupRestoreScreen(
                                    isBusy = backupBusy,
                                    lastStatusMessage = backupStatus,
                                    onExportEncryptedBackup = mainViewModel::exportEncryptedBackup,
                                    onRestoreEncryptedBackup = mainViewModel::restoreEncryptedBackup,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.StorageManager> {
                                StorageManagerScreen(
                                    mainViewModel = mainViewModel,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.GoogleDrive> {
                                GoogleDriveScreen(
                                    mainViewModel = mainViewModel,
                                    onStreamDriveVideo = { fileId, title ->
                                        mainViewModel.prepareDriveVideoStream(fileId, title) { mId, cId ->
                                            navController.navigate(AkariRoute.AnimePlayer(mId, cId))
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable<AkariRoute.CloudLibraryWebView> {
                                CloudLibraryWebViewScreen(
                                    mainViewModel = mainViewModel,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }

                FloatingAiOrbOverlay(
                    visible = showFloatingOrb,
                    onOpenAiWorkspace = { navController.navigate(AkariRoute.AiWorkspace) },
                )

                pendingReview?.let { pending ->
                    ExtensionReviewDialog(
                        pending = pending,
                        onApprove = mainViewModel::confirmExtensionInstall,
                        onDismiss = mainViewModel::dismissExtensionReview,
                    )
                }
            }
        }
    }
}
