package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.viewmodel.BrowseViewModel
import com.example.ui.viewmodel.MainViewModel

enum class HomeTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    LIBRARY(R.string.tab_library, Icons.Rounded.CollectionsBookmark, Icons.Outlined.CollectionsBookmark, "tab_library"),
    UPDATES(R.string.tab_updates, Icons.Rounded.NewReleases, Icons.Outlined.NewReleases, "tab_updates"),
    HISTORY(R.string.tab_history, Icons.Rounded.History, Icons.Outlined.History, "tab_history"),
    BROWSE(R.string.tab_browse, Icons.Rounded.Explore, Icons.Outlined.Explore, "tab_browse"),
    MORE(R.string.tab_more, Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz, "tab_more"),
}

@Composable
fun HomeShell(
    widthSizeClass: WindowWidthSizeClass,
    mainViewModel: MainViewModel,
    browseViewModel: BrowseViewModel,
    onOpenManga: (Long) -> Unit,
    onOpenReader: (Long, Long) -> Unit,
    onOpenCategories: () -> Unit,
    onOpenDownloadQueue: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenUpcoming: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCloudBackup: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenUniversalRepositories: () -> Unit,
    onOpenUniversalSettings: () -> Unit,
    onOpenExtensionStores: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var currentTab by rememberSaveable { mutableStateOf(HomeTab.LIBRARY) }
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val libraryState by mainViewModel.libraryState.collectAsStateWithLifecycle()
    val updates by mainViewModel.updateItems.collectAsStateWithLifecycle()
    val downloads by mainViewModel.downloadQueue.collectAsStateWithLifecycle()
    val statusMsg by mainViewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            mainViewModel.clearStatusMessage()
        }
    }

    val unreadUpdateCount = remember(updates) { updates.count { !it.chapter.read } }
    val activeDownloadCount = remember(downloads) {
        downloads.count { it.status.name == "QUEUED" || it.status.name == "DOWNLOADING" }
    }
    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val hideBottomNav = currentTab == HomeTab.LIBRARY && libraryState.selectedMangaIds.isNotEmpty()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!useRail && !hideBottomNav) {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    HomeTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            modifier = Modifier.testTag(tab.testTag),
                            icon = {
                                TabIconWithBadge(
                                    tab = tab,
                                    selected = selected,
                                    unreadUpdates = unreadUpdateCount,
                                    activeDownloads = activeDownloadCount,
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (useRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    HomeTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            modifier = Modifier.testTag(tab.testTag),
                            icon = {
                                TabIconWithBadge(
                                    tab = tab,
                                    selected = selected,
                                    unreadUpdates = unreadUpdateCount,
                                    activeDownloads = activeDownloadCount,
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                        )
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = prefs.downloadedOnlyMode || prefs.incognitoMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (prefs.downloadedOnlyMode) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Text(
                                    text = "Downloaded only",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                        if (prefs.incognitoMode) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Text(
                                    text = "Incognito",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        HomeTab.LIBRARY -> LibraryScreen(
                            mainViewModel = mainViewModel,
                            onOpenManga = onOpenManga,
                            onOpenReader = onOpenReader,
                            onGoToBrowse = { currentTab = HomeTab.BROWSE },
                            onOpenCategories = onOpenCategories,
                        )
                        HomeTab.UPDATES -> UpdatesScreen(
                            mainViewModel = mainViewModel,
                            onOpenManga = onOpenManga,
                            onOpenReader = onOpenReader,
                            onOpenUpcoming = onOpenUpcoming,
                        )
                        HomeTab.HISTORY -> HistoryScreen(
                            mainViewModel = mainViewModel,
                            onOpenManga = onOpenManga,
                            onOpenReader = onOpenReader,
                        )
                        HomeTab.BROWSE -> BrowseScreen(
                            mainViewModel = mainViewModel,
                            browseViewModel = browseViewModel,
                            onOpenManga = onOpenManga,
                            onOpenUniversalRepositories = onOpenUniversalRepositories,
                            onOpenExtensionStores = onOpenExtensionStores,
                            onOpenExtensionManager = onOpenExtensionManager,
                        )
                        HomeTab.MORE -> MoreScreen(
                            mainViewModel = mainViewModel,
                            onOpenDownloadQueue = onOpenDownloadQueue,
                            onOpenCategories = onOpenCategories,
                            onOpenStats = onOpenStats,
                            onOpenSettings = onOpenSettings,
                            onOpenCloudBackup = onOpenCloudBackup,
                            onOpenExtensionManager = onOpenExtensionManager,
                            onOpenUniversalRepositories = onOpenUniversalRepositories,
                            onOpenUniversalSettings = onOpenUniversalSettings,
                            onOpenExtensionStores = onOpenExtensionStores,
                            onOpenOnboarding = onOpenOnboarding,
                            onOpenAbout = onOpenAbout,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: HomeTab,
    selected: Boolean,
    unreadUpdates: Int,
    activeDownloads: Int,
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    val count = when (tab) {
        HomeTab.UPDATES -> unreadUpdates.coerceAtMost(99)
        HomeTab.MORE -> activeDownloads.coerceAtMost(99)
        else -> 0
    }
    if (count > 0) {
        BadgedBox(
            badge = {
                Badge { Text(count.toString()) }
            },
        ) {
            Icon(imageVector = icon, contentDescription = stringResource(tab.labelRes))
        }
    } else {
        Icon(imageVector = icon, contentDescription = stringResource(tab.labelRes))
    }
}
