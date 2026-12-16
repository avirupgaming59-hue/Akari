package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.ai.configureAppCheck
import com.example.data.security.SecurityManager
import com.example.model.MediaType
import com.example.ui.components.AkariSquareButton
import com.example.ui.navigation.AboutRoute
import com.example.ui.navigation.CategoriesRoute
import com.example.ui.navigation.CloudBackupRoute
import com.example.ui.navigation.DownloadQueueRoute
import com.example.ui.navigation.ExtensionManagerRoute
import com.example.ui.navigation.ExtensionStoresRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.MangaDetailRoute
import com.example.ui.navigation.NovelReaderRoute
import com.example.ui.navigation.OnboardingRoute
import com.example.ui.navigation.ReaderRoute
import com.example.ui.navigation.SettingsCategoryRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.StatsRoute
import com.example.ui.navigation.UniversalRepositoriesRoute
import com.example.ui.navigation.UniversalSettingsRoute
import com.example.ui.navigation.UpcomingRoute
import com.example.ui.navigation.VideoPlayerRoute
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CloudBackupScreen
import com.example.ui.screens.DownloadQueueScreen
import com.example.ui.screens.ExtensionManagerScreen
import com.example.ui.screens.ExtensionStoresScreen
import com.example.ui.screens.HomeShell
import com.example.ui.screens.MangaDetailScreen
import com.example.ui.screens.NovelReaderScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SettingsCategoryScreen
import com.example.ui.screens.SettingsGridHubScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.UniversalRepositoriesScreen
import com.example.ui.screens.UniversalSettingsScreen
import com.example.ui.screens.UpcomingScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.AkariTheme
import com.example.ui.viewmodel.BrowseViewModel
import com.example.ui.viewmodel.CloudAndBackupViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MangaDetailViewModel
import com.example.ui.viewmodel.NovelViewModel
import com.example.ui.viewmodel.ReaderViewModel
import com.example.ui.viewmodel.UniversalViewModel
import com.example.ui.viewmodel.VideoPlayerViewModel
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // MUST run immediately after super.onCreate before any UI or Firebase.ai usage
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val app = application as AkariApplication
        val repository = app.repository

        setContent {
            val widthSizeClass = calculateWindowSizeClass(this).widthSizeClass
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.factory(
                    appContext = app,
                    repository = repository,
                    storageManager = app.storageManager,
                    database = app.database,
                ),
            )
            val browseViewModel: BrowseViewModel = viewModel(factory = BrowseViewModel.factory(repository))
            val universalViewModel: UniversalViewModel = viewModel(factory = UniversalViewModel.factory(repository))
            val cloudViewModel: CloudAndBackupViewModel = viewModel(
                factory = CloudAndBackupViewModel.factory(
                    appContext = app,
                    repository = repository,
                    storageManager = app.storageManager,
                    authHelper = app.googleAuthHelper,
                    firestoreRepo = app.firestoreSyncRepository,
                    driveClient = app.googleDriveClient,
                ),
            )

            val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
            val coroutineScope = rememberCoroutineScope()

            // Window & Security Flags (Status Bar, Nav Bar, Orientation, FLAG_SECURE)
            LaunchedEffect(prefs.blockScreenshots) {
                if (prefs.blockScreenshots) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            LaunchedEffect(prefs.showStatusBar, prefs.showNavigationBar) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (prefs.showStatusBar) controller.show(WindowInsetsCompat.Type.statusBars())
                else controller.hide(WindowInsetsCompat.Type.statusBars())
                if (prefs.showNavigationBar) controller.show(WindowInsetsCompat.Type.navigationBars())
                else controller.hide(WindowInsetsCompat.Type.navigationBars())
            }
            LaunchedEffect(prefs.screenOrientation) {
                requestedOrientation = when (prefs.screenOrientation) {
                    "PORTRAIT" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    "LANDSCAPE" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }

            // App Lock Lifecycle Gate
            var isLocked by remember(prefs.appLockEnabled) { mutableStateOf(prefs.appLockEnabled) }
            var lastBackgroundMs by remember { mutableLongStateOf(0L) }
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, prefs.appLockEnabled, prefs.autoLockTimeoutSec) {
                val obs = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> lastBackgroundMs = System.currentTimeMillis()
                        Lifecycle.Event.ON_START -> {
                            if (SecurityManager.shouldAutoLock(
                                    prefs.appLockEnabled,
                                    lastBackgroundMs,
                                    System.currentTimeMillis(),
                                    prefs.autoLockTimeoutSec,
                                )
                            ) {
                                isLocked = true
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(obs)
                onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
            }

            AkariTheme(
                themeMode = prefs.themeMode,
                preset = prefs.themePreset,
                amoledBlack = prefs.amoledBlack,
                dynamicColor = prefs.dynamicColor,
                cornerRadiusDp = prefs.cornerRadiusDp,
                borderThicknessDp = prefs.borderThicknessDp,
                preserveArtworkColor = prefs.preserveArtworkColor,
                fontChoice = prefs.fontChoice,
                fontScale = prefs.fontScale,
                fontWeightBias = prefs.fontWeightBias,
                spacingUnitDp = prefs.spacingUnitDp,
                enableAnimations = prefs.enableAnimations,
                colorOverrides = prefs.toCustomColorOverrides(),
            ) {
                if (isLocked && prefs.appLockEnabled) {
                    AppLockGateScreen(
                        activity = this@MainActivity,
                        biometricEnabled = prefs.biometricLockEnabled,
                        hasPin = !prefs.pinHash.isNullOrBlank(),
                        onVerifyPin = mainViewModel::verifyAppLockPin,
                        onUnlocked = { isLocked = false },
                    )
                } else {
                    val navController = rememberNavController()

                    fun openMediaViewer(mangaId: Long, chapterId: Long) {
                        coroutineScope.launch {
                            val manga = mainViewModel.getMangaById(mangaId)
                            when (manga?.mediaType) {
                                MediaType.NOVEL, MediaType.LIGHT_NOVEL ->
                                    navController.navigate(NovelReaderRoute(mangaId, chapterId))
                                MediaType.ANIME, MediaType.VIDEO ->
                                    navController.navigate(VideoPlayerRoute(mangaId, chapterId))
                                else ->
                                    navController.navigate(ReaderRoute(mangaId, chapterId))
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                    ) {
                        composable<HomeRoute> {
                            HomeShell(
                                widthSizeClass = widthSizeClass,
                                mainViewModel = mainViewModel,
                                browseViewModel = browseViewModel,
                                onOpenManga = { mangaId -> navController.navigate(MangaDetailRoute(mangaId)) },
                                onOpenReader = ::openMediaViewer,
                                onOpenCategories = { navController.navigate(CategoriesRoute) },
                                onOpenDownloadQueue = { navController.navigate(DownloadQueueRoute) },
                                onOpenStats = { navController.navigate(StatsRoute) },
                                onOpenUpcoming = { navController.navigate(UpcomingRoute) },
                                onOpenSettings = { navController.navigate(SettingsRoute) },
                                onOpenCloudBackup = { navController.navigate(CloudBackupRoute) },
                                onOpenExtensionManager = { navController.navigate(ExtensionManagerRoute) },
                                onOpenUniversalRepositories = { navController.navigate(UniversalRepositoriesRoute) },
                                onOpenUniversalSettings = { navController.navigate(UniversalSettingsRoute) },
                                onOpenExtensionStores = { navController.navigate(ExtensionStoresRoute) },
                                onOpenOnboarding = { navController.navigate(OnboardingRoute) },
                                onOpenAbout = { navController.navigate(AboutRoute) },
                            )
                        }

                        composable<MangaDetailRoute> { entry ->
                            val route = entry.toRoute<MangaDetailRoute>()
                            val detailVm: MangaDetailViewModel = viewModel(
                                key = "detail_${route.mangaId}",
                                factory = MangaDetailViewModel.factory(route.mangaId, repository),
                            )
                            MangaDetailScreen(
                                viewModel = detailVm,
                                onBack = { navController.popBackStack() },
                                onOpenReader = ::openMediaViewer,
                            )
                        }

                        composable<ReaderRoute> { entry ->
                            val route = entry.toRoute<ReaderRoute>()
                            val readerVm: ReaderViewModel = viewModel(
                                key = "reader_${route.mangaId}_${route.chapterId}",
                                factory = ReaderViewModel.factory(
                                    mangaId = route.mangaId,
                                    chapterId = route.chapterId,
                                    repository = repository,
                                    aiOcrService = app.aiOcrService,
                                ),
                            )
                            LaunchedEffect(prefs.keepScreenOn) {
                                if (prefs.keepScreenOn) {
                                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                                } else {
                                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                                }
                            }
                            ReaderScreen(
                                readerViewModel = readerVm,
                                mainViewModel = mainViewModel,
                                onBack = {
                                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                                    navController.popBackStack()
                                },
                            )
                        }

                        composable<NovelReaderRoute> { entry ->
                            val route = entry.toRoute<NovelReaderRoute>()
                            val novelVm: NovelViewModel = viewModel(
                                key = "novel_${route.mangaId}_${route.chapterId}",
                                factory = NovelViewModel.factory(
                                    mangaId = route.mangaId,
                                    chapterId = route.chapterId,
                                    repository = repository,
                                    aiOcrService = app.aiOcrService,
                                ),
                            )
                            NovelReaderScreen(
                                novelViewModel = novelVm,
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<VideoPlayerRoute> { entry ->
                            val route = entry.toRoute<VideoPlayerRoute>()
                            val videoVm: VideoPlayerViewModel = viewModel(
                                key = "video_${route.mangaId}_${route.episodeId}",
                                factory = VideoPlayerViewModel.factory(
                                    mangaId = route.mangaId,
                                    episodeId = route.episodeId,
                                    repository = repository,
                                ),
                            )
                            VideoPlayerScreen(
                                videoViewModel = videoVm,
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<CategoriesRoute> {
                            CategoriesScreen(
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<DownloadQueueRoute> {
                            DownloadQueueScreen(
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<StatsRoute> {
                            StatsScreen(
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<UpcomingRoute> {
                            UpcomingScreen(
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenManga = { id -> navController.navigate(MangaDetailRoute(id)) },
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsGridHubScreen(
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenCategory = { key -> navController.navigate(SettingsCategoryRoute(key)) },
                                onOpenCloudBackup = { navController.navigate(CloudBackupRoute) },
                                onOpenExtensionManager = { navController.navigate(ExtensionManagerRoute) },
                                onOpenUniversalRepositories = { navController.navigate(UniversalRepositoriesRoute) },
                            )
                        }

                        composable<SettingsCategoryRoute> { entry ->
                            val route = entry.toRoute<SettingsCategoryRoute>()
                            SettingsCategoryScreen(
                                categoryKey = route.categoryKey,
                                mainViewModel = mainViewModel,
                                universalViewModel = universalViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenCloudBackup = { navController.navigate(CloudBackupRoute) },
                                onOpenExtensionManager = { navController.navigate(ExtensionManagerRoute) },
                                onOpenUniversalRepositories = { navController.navigate(UniversalRepositoriesRoute) },
                            )
                        }

                        composable<CloudBackupRoute> {
                            CloudBackupScreen(
                                cloudVm = cloudViewModel,
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<ExtensionManagerRoute> {
                            ExtensionManagerScreen(
                                universalViewModel = universalViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenRepositories = { navController.navigate(UniversalRepositoriesRoute) },
                            )
                        }

                        composable<UniversalRepositoriesRoute> {
                            UniversalRepositoriesScreen(
                                universalViewModel = universalViewModel,
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenExtensionStores = { navController.navigate(ExtensionStoresRoute) },
                            )
                        }

                        composable<UniversalSettingsRoute> {
                            UniversalSettingsScreen(
                                universalViewModel = universalViewModel,
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenRepositories = { navController.navigate(UniversalRepositoriesRoute) },
                            )
                        }

                        composable<ExtensionStoresRoute> {
                            ExtensionStoresScreen(
                                mainViewModel = mainViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable<OnboardingRoute> {
                            OnboardingScreen(
                                mainViewModel = mainViewModel,
                                onFinish = { navController.popBackStack() },
                            )
                        }

                        composable<AboutRoute> {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLockGateScreen(
    activity: FragmentActivity,
    biometricEnabled: Boolean,
    hasPin: Boolean,
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(biometricEnabled) {
        if (biometricEnabled) {
            SecurityManager.promptBiometricUnlock(
                activity = activity,
                onSuccess = onUnlocked,
                onError = { msg -> errorMsg = msg },
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "AKARI Locked",
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(12.dp))
            Text("AKARI Locked", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            if (hasPin) {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        if (it.length <= 8 && it.all(Char::isDigit)) {
                            pinInput = it
                            errorMsg = null
                        }
                    },
                    label = { Text("Enter Security PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("app_lock_pin_input"),
                )
                Spacer(Modifier.height(10.dp))
                AkariSquareButton(
                    onClick = {
                        if (onVerifyPin(pinInput)) {
                            onUnlocked()
                        } else {
                            errorMsg = "Incorrect PIN"
                            pinInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("app_lock_unlock_button"),
                ) { Text("Unlock with PIN") }
            }
            if (biometricEnabled) {
                Spacer(Modifier.height(10.dp))
                AkariSquareButton(
                    onClick = {
                        SecurityManager.promptBiometricUnlock(
                            activity = activity,
                            onSuccess = onUnlocked,
                            onError = { errorMsg = it },
                        )
                    },
                    outlined = true,
                    modifier = Modifier.fillMaxWidth().testTag("app_lock_biometric_button"),
                ) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Unlock with Biometrics")
                }
            }
            if (!hasPin && !biometricEnabled) {
                Spacer(Modifier.height(10.dp))
                AkariSquareButton(onClick = onUnlocked, modifier = Modifier.fillMaxWidth()) {
                    Text("Continue")
                }
            }
            errorMsg?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
