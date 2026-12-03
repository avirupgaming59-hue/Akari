package akari.feature.readers

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.SafStorageHelper
import akari.core.database.BookmarkRepository
import akari.core.database.GlossaryRepository
import akari.core.database.LibraryRepository
import akari.core.database.MangaPageManifestRepository
import akari.core.database.MangaReaderSettingsRepository
import akari.core.database.MangaScopedSettingsState
import akari.core.database.ReadingProgressRepository
import akari.core.database.SettingsRepository
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.SquareShape
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import akari.core.media.MangaChapterCompletenessReport
import akari.core.media.MangaChapterCompletenessStatus
import akari.core.media.MangaNavigationMethod
import akari.core.media.MangaOrientationLock
import akari.core.media.MangaPageFetchStatus
import akari.core.media.MangaPageTransition
import akari.core.media.MangaReaderCategory
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReaderSettingsScope
import akari.core.media.MangaReadingMode
import akari.core.media.MangaTapAction
import akari.core.media.ReadingDirection
import akari.core.media.RemoteChapterPageResolver
import akari.core.media.isVerticalScrollMode
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import akari.feature.mangaocr.MangaOcrEngine
import akari.feature.mangaocr.OcrRegionResult
import akari.feature.mangaocr.OcrScriptMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaReaderScreen(
    entryId: String,
    chapterId: String,
    libraryRepository: LibraryRepository,
    progressRepository: ReadingProgressRepository,
    bookmarkRepository: BookmarkRepository,
    mangaSettingsRepository: MangaReaderSettingsRepository,
    pageCacheManager: MangaPageCacheManager,
    ocrEngine: MangaOcrEngine,
    aiEngine: AIExecutionEngine,
    glossaryRepository: GlossaryRepository,
    initialDirection: ReadingDirection,
    safLibraryTreeUri: String = "",
    remotePageResolver: RemoteChapterPageResolver? = null,
    diskCacheManager: MangaDiskCacheManager? = null,
    completenessEngine: MangaChapterCompletenessEngine? = null,
    mangaPageManifestRepository: MangaPageManifestRepository? = null,
    settingsRepository: SettingsRepository? = null,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val activeDiskCache = remember(diskCacheManager) { diskCacheManager ?: MangaDiskCacheManager(context.applicationContext) }
    val activeCompleteness = remember(completenessEngine, activeDiskCache, mangaPageManifestRepository) {
        completenessEngine ?: MangaChapterCompletenessEngine(activeDiskCache, mangaPageManifestRepository)
    }

    val scopedState by mangaSettingsRepository.observeEffectiveSettings(entryId)
        .collectAsStateWithLifecycle(initialValue = MangaScopedSettingsState())
    val settings = scopedState.resolved

    var activeChapterId by remember(chapterId) { mutableStateOf(chapterId) }
    var entry by remember { mutableStateOf<LibraryEntry?>(null) }
    var allChapters by remember { mutableStateOf<List<ChapterOrEpisode>>(emptyList()) }
    var chapterBundles by remember { mutableStateOf<List<ChapterLoadBundle>>(emptyList()) }
    var currentPageInChapter by remember { mutableIntStateOf(0) }
    var activeChapterPageCount by remember { mutableIntStateOf(0) }
    var isBookmarked by remember { mutableStateOf(false) }
    var chapterCompletenessReports by remember { mutableStateOf<Map<String, MangaChapterCompletenessReport>>(emptyMap()) }
    var remoteLoadError by remember { mutableStateOf<String?>(null) }
    var forceWebViewChapterIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isRetryingChapter by remember { mutableStateOf(false) }

    var showChrome by remember { mutableStateOf(true) }
    var showSettingsDrawer by remember { mutableStateOf(false) }
    var drawerCategory by remember { mutableStateOf(MangaReaderCategory.READING_MODES) }
    var drawerScope by remember { mutableStateOf(MangaReaderSettingsScope.MANGA) }
    var pageActionBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentVisibleBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingTransitionChapter by remember { mutableStateOf<ChapterOrEpisode?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    var ocrOverlayActive by remember { mutableStateOf(false) }
    var ocrRegions by remember { mutableStateOf<List<OcrRegionResult>>(emptyList()) }
    var ocrStatus by remember { mutableStateOf<String?>(null) }

    val einkInfo = remember { EInkHardwareDetector.detect() }
    val decodePolicy = remember(settings.memoryProfile, settings.preloadCount, settings.useRgb565WhenSafe) {
        AdaptiveMemoryBudget.compute(
            context = context,
            profile = settings.memoryProfile,
            requestedPreload = settings.preloadCount,
            useRgb565WhenSafe = settings.useRgb565WhenSafe,
        )
    }
    LaunchedEffect(decodePolicy, settings.autoClearCacheOnLowMemory) {
        pageCacheManager.updateBudget(decodePolicy.cacheBudgetKb, settings.autoClearCacheOnLowMemory)
    }
    LaunchedEffect(settings.diskCacheSizeMb) {
        activeDiskCache.setMaxBudgetMb(settings.diskCacheSizeMb)
        activeDiskCache.trimToBudget()
    }

    val surfaceArgb = MaterialTheme.colorScheme.surfaceContainerHigh.toArgb()
    val accentArgb = MaterialTheme.colorScheme.primary.toArgb()
    val textArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    // System UI, Keep Screen On, Brightness, Orientation, and Display Cutout side-effects
    val activity = context as? Activity
    DisposableEffect(
        activity,
        settings.keepScreenOn,
        settings.fullscreenMode,
        showChrome,
        settings.drawInDisplayCutout,
        settings.orientationLock,
        settings.customBrightnessEnabled,
        settings.customBrightnessLevel,
    ) {
        val window = activity?.window
        if (window != null) {
            if (settings.keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            val lp = window.attributes
            lp.screenBrightness = if (settings.customBrightnessEnabled) settings.customBrightnessLevel else -1f
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lp.layoutInDisplayCutoutMode = if (settings.drawInDisplayCutout) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                }
            }
            window.attributes = lp

            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (settings.fullscreenMode && !showChrome) {
                insetsController.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        activity?.requestedOrientation = when (settings.orientationLock) {
            MangaOrientationLock.FREE -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            MangaOrientationLock.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            MangaOrientationLock.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            MangaOrientationLock.LOCKED_CURRENT -> ActivityInfo.SCREEN_ORIENTATION_LOCKED
        }
        onDispose {
            val w = activity?.window ?: return@onDispose
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val lp = w.attributes
            lp.screenBrightness = -1f
            w.attributes = lp
            WindowCompat.getInsetsController(w, w.decorView).show(WindowInsetsCompat.Type.systemBars())
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Load library entry + chapter bundles ONLY when entry/chapter/reloadNonce changes — never on settings tweak!
    LaunchedEffect(entryId, activeChapterId, reloadNonce) {
        remoteLoadError = null
        val loadedEntry = libraryRepository.getById(entryId)
        val observedChapters = progressRepository.observeChapters(entryId).firstOrNull().orEmpty()
        val currentCh = progressRepository.getChapter(activeChapterId)
            ?: observedChapters.firstOrNull { it.id == activeChapterId }
        entry = loadedEntry
        allChapters = if (observedChapters.isNotEmpty()) observedChapters else listOfNotNull(currentCh)
        isBookmarked = currentCh?.isBookmarked ?: false
        currentPageInChapter = currentCh?.lastPageIndex?.coerceAtLeast(0) ?: 0

        val eligibleChapters = MangaDisplayLayoutBuilder.filterChaptersForContinuity(
            chapters = allChapters,
            activeChapterId = activeChapterId,
            skipReadChapters = settings.skipReadChapters,
            skipFilteredChapters = settings.skipFilteredChapters,
            skipDuplicateChapters = settings.skipDuplicateChapters,
        )
        val activeIdx = eligibleChapters.indexOfFirst { it.id == activeChapterId }.coerceAtLeast(0)
        // Load active chapter + nearby chapters cleanly for instant continuity & waterfall
        val sliceChapters = eligibleChapters.subList(activeIdx, eligibleChapters.size)
        val newReports = LinkedHashMap<String, MangaChapterCompletenessReport>()
        var activeChapterError: String? = null
        val loadedBundles = withContext(Dispatchers.IO) {
            sliceChapters.mapIndexed { sliceIndex, ch ->
                val localPages = resolveLocalChapterPages(context, loadedEntry, ch)
                val pages = when {
                    localPages != null -> localPages
                    !ch.url.isNullOrBlank() -> {
                        // Hybrid Option C: NEVER fake remote manga chapters with BuiltInPage.
                        if (loadedEntry == null || remotePageResolver == null) {
                            if (sliceIndex == 0) {
                                activeChapterError = "Remote chapter resolver is not configured for '${ch.title}'."
                            }
                            emptyList()
                        } else if (sliceIndex == 0 || settings.readingMode == MangaReadingMode.WATERFALL) {
                            val res = remotePageResolver.resolveChapterPages(
                                libraryEntry = loadedEntry,
                                chapter = ch,
                                forceWebViewFallback = forceWebViewChapterIds.contains(ch.id),
                            )
                            res.fold(
                                onSuccess = { resolved ->
                                    val report = activeCompleteness.verifyAndPrepareChapter(
                                        chapterId = ch.id,
                                        libraryEntryId = loadedEntry.id,
                                        sourceId = resolved.sourceId,
                                        rawSpecs = resolved.pages,
                                        usedWebViewFallback = resolved.usedWebViewFallback,
                                    )
                                    newReports[ch.id] = report
                                    val validSpecs = report.pages.filter {
                                        it.status != MangaPageFetchStatus.DUPLICATE_HASH_SKIPPED
                                    }
                                    if (validSpecs.isEmpty() && sliceIndex == 0) {
                                        activeChapterError = report.statusMessage.ifBlank {
                                            "No valid pages could be loaded for '${ch.title}'."
                                        }
                                    }
                                    validSpecs.map { MangaPageSource.RemotePage(it) }
                                },
                                onFailure = { err ->
                                    if (sliceIndex == 0) {
                                        activeChapterError = err.localizedMessage
                                            ?: "Failed to resolve remote chapter '${ch.title}'."
                                    }
                                    emptyList()
                                },
                            )
                        } else {
                            // Lazy neighbor chapters in non-waterfall modes resolve when activated or prefetched
                            emptyList()
                        }
                    }
                    else -> buildBuiltInFallbackPages(loadedEntry, ch)
                }
                ChapterLoadBundle(chapter = ch, pages = pages)
            }
        }
        chapterCompletenessReports = chapterCompletenessReports + newReports
        remoteLoadError = activeChapterError
        chapterBundles = loadedBundles
        val activeBundle = loadedBundles.firstOrNull { it.chapter.id == activeChapterId } ?: loadedBundles.firstOrNull()
        activeChapterPageCount = activeBundle?.pages?.size ?: 0
        if (currentPageInChapter >= activeChapterPageCount) currentPageInChapter = 0
    }

    val activeChapter by remember(allChapters, activeChapterId) {
        derivedStateOf { allChapters.firstOrNull { it.id == activeChapterId } }
    }

    fun persistProgress(ch: ChapterOrEpisode, pageIdx: Int, totalPages: Int) {
        val e = entry ?: return
        val reachedEnd = totalPages > 0 && pageIdx >= totalPages - 1
        scope.launch {
            progressRepository.saveProgressAndRecordHistory(
                entry = e,
                chapterId = ch.id,
                chapterTitle = ch.title,
                pageIndex = pageIdx,
                isRead = ch.isRead || reachedEnd,
            )
        }
    }

    fun retryMissingPages(targetChapterId: String) {
        val e = entry ?: return
        if (isRetryingChapter) return
        scope.launch {
            isRetryingChapter = true
            val existingReport = chapterCompletenessReports[targetChapterId]
            val updated = if (existingReport != null) {
                activeCompleteness.retryFailedOrMissingPages(
                    chapterId = targetChapterId,
                )
            } else null
            if (updated != null) {
                chapterCompletenessReports = chapterCompletenessReports + (targetChapterId to updated)
                val updatedPages = updated.pages
                    .filter { it.status != MangaPageFetchStatus.DUPLICATE_HASH_SKIPPED }
                    .map { MangaPageSource.RemotePage(it) }
                chapterBundles = chapterBundles.map { bundle ->
                    if (bundle.chapter.id == targetChapterId) bundle.copy(pages = updatedPages) else bundle
                }
                remoteLoadError = if (updatedPages.isEmpty()) updated.statusMessage else null
                snackbarHostState.showSnackbar(updated.statusMessage)
            } else {
                reloadNonce++
            }
            isRetryingChapter = false
        }
    }

    fun retryWithWebView(targetChapterId: String) {
        forceWebViewChapterIds = forceWebViewChapterIds + targetChapterId
        reloadNonce++
    }

    fun trySwitchToChapter(nextChapter: ChapterOrEpisode) {
        if (settings.chapterTransitionPrompt) {
            pendingTransitionChapter = nextChapter
        } else {
            activeChapterId = nextChapter.id
        }
    }

    fun runOcrOnCurrentPage(item: MangaDisplayItem?) {
        val src = when (item) {
            is MangaDisplayItem.SinglePage -> item.item.source
            is MangaDisplayItem.DoublePageSpread -> item.leftItem.source
            else -> null
        } ?: return
        scope.launch {
            ocrStatus = "Running OCR…"
            val bitmaps = loadProcessedBitmapsForPage(
                context = context,
                source = src,
                settings = settings,
                policy = decodePolicy,
                cacheManager = pageCacheManager,
                surfaceArgb = surfaceArgb,
                accentArgb = accentArgb,
                textArgb = textArgb,
                mutedArgb = mutedArgb,
                diskCacheManager = activeDiskCache,
            )
            val bmp = bitmaps.firstOrNull() ?: return@launch
            runCatching {
                val detected = ocrEngine.recognizeRegions(
                    bitmap = bmp,
                    scriptMode = OcrScriptMode.JAPANESE,
                    rightToLeftReadingOrder = settings.readingMode == MangaReadingMode.RTL,
                )
                val enriched = detected.map { r ->
                    val cached = glossaryRepository.lookup(r.originalText, "English")
                    if (cached != null) r.copy(translatedText = cached.translatedText, fromGlossary = true) else r
                }
                ocrRegions = enriched
                ocrStatus = if (enriched.isEmpty()) "No text detected." else "OCR: ${enriched.size} regions"
                if (enriched.isNotEmpty()) {
                    val prompt = "Translate concisely to English:\n" + enriched.joinToString("\n") { "${it.id}: ${it.originalText}" }
                    aiEngine.execute(AIRequest(AITaskType.OCR_TRANSLATION, prompt)).collect { ev ->
                        if (ev is AIStreamEvent.Completed) {
                            val lines = ev.finalText.lines()
                            ocrRegions = ocrRegions.mapIndexed { idx, reg ->
                                val match = lines.firstOrNull { it.startsWith("${reg.id}:") }?.substringAfter(":")?.trim()
                                    ?: lines.getOrNull(idx)?.takeIf { it.isNotBlank() }
                                if (match != null) reg.copy(translatedText = match) else reg
                            }
                        }
                    }
                }
            }.onFailure { ocrStatus = "OCR failed: ${it.localizedMessage}" }
        }
    }

    val bgColor = rememberReaderBackgroundColor(settings.backgroundPreset)
    val pageColorFilter = remember(settings.grayscaleFilter, settings.invertPageColors, settings.highContrastDisplay) {
        MangaImagePipeline.buildPageColorFilter(
            grayscale = settings.grayscaleFilter,
            invertColors = settings.invertPageColors,
            highContrast = settings.highContrastDisplay,
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        val viewportWidthDp = maxWidth.value.roundToInt().coerceAtLeast(320)

        val displayBundles by remember(chapterBundles, settings.readingMode, activeChapterId) {
            derivedStateOf {
                if (settings.readingMode == MangaReadingMode.WATERFALL) {
                    chapterBundles
                } else {
                    chapterBundles.filter { it.chapter.id == activeChapterId }
                        .ifEmpty { chapterBundles.take(1) }
                }
            }
        }

        val displayItems by remember(
            displayBundles,
            settings.readingMode,
            settings.pageLayout,
            settings.invertDoublePages,
            settings.shiftDoublePageOffset,
            settings.isolateChapterBoundaryPages,
            viewportWidthDp,
        ) {
            derivedStateOf {
                MangaDisplayLayoutBuilder.buildDisplayItems(
                    bundles = displayBundles,
                    settings = settings,
                    viewportWidthDp = viewportWidthDp,
                    includeWaterfallDividers = settings.readingMode == MangaReadingMode.WATERFALL,
                )
            }
        }

        // Map currentChapter + currentPageInChapter cleanly to active display item index without resetting progress
        val initialMappedIdx = remember(displayItems.size, activeChapterId, currentPageInChapter) {
            val found = displayItems.indexOfFirst { item ->
                item.primaryChapter.id == activeChapterId && item.primaryPageIndex >= currentPageInChapter
            }
            if (found >= 0) found else 0
        }

        var currentDisplayIndex by remember(displayItems.size) {
            mutableIntStateOf(initialMappedIdx.coerceIn(0, (displayItems.size - 1).coerceAtLeast(0)))
        }

        val pagerState = rememberPagerState(
            initialPage = currentDisplayIndex,
            pageCount = { displayItems.size.coerceAtLeast(1) },
        )
        val verticalListState = rememberLazyListState(initialFirstVisibleItemIndex = currentDisplayIndex)

        LaunchedEffect(currentDisplayIndex) {
            if (!settings.readingMode.isVerticalScrollMode() && displayItems.isNotEmpty()) {
                val safe = currentDisplayIndex.coerceIn(0, displayItems.lastIndex)
                if (pagerState.currentPage != safe) {
                    if (settings.pageTransitionAnimation == MangaPageTransition.NONE || settings.reducedAnimations || settings.staticPageRender) {
                        pagerState.scrollToPage(safe)
                    } else {
                        pagerState.animateScrollToPage(safe)
                    }
                }
            }
        }

        LaunchedEffect(pagerState.currentPage, displayItems) {
            if (!settings.readingMode.isVerticalScrollMode() && displayItems.isNotEmpty()) {
                val item = displayItems.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
                currentDisplayIndex = pagerState.currentPage
                activeChapterId = item.primaryChapter.id
                currentPageInChapter = item.primaryPageIndex
                isBookmarked = item.primaryChapter.isBookmarked
                persistProgress(item.primaryChapter, item.primaryPageIndex, activeChapterPageCount)
                if (ocrOverlayActive) runOcrOnCurrentPage(item)

                // Preload ahead according to adaptive memory policy + bounded disk cache
                val prefetchEnd = (pagerState.currentPage + decodePolicy.effectivePreloadCount).coerceAtMost(displayItems.lastIndex)
                val remotePrefetchSpecs = ArrayList<akari.core.media.MangaChapterPageSpec>()
                for (p in (pagerState.currentPage + 1)..prefetchEnd) {
                    val src = (displayItems.getOrNull(p) as? MangaDisplayItem.SinglePage)?.item?.source ?: continue
                    if (src is MangaPageSource.RemotePage) {
                        remotePrefetchSpecs += src.spec
                    }
                    scope.launch {
                        loadProcessedBitmapsForPage(
                            context, src, settings, decodePolicy, pageCacheManager,
                            surfaceArgb, accentArgb, textArgb, mutedArgb,
                            diskCacheManager = activeDiskCache,
                        )
                    }
                }
                if (remotePrefetchSpecs.isNotEmpty()) {
                    scope.launch {
                        activeDiskCache.prefetchPages(remotePrefetchSpecs, maxPages = decodePolicy.effectivePreloadCount)
                    }
                }
                // Next-chapter prefetch near end of current chapter
                if (pagerState.currentPage >= (displayItems.lastIndex - 1).coerceAtLeast(0)) {
                    val nextCh = allChapters.getOrNull(allChapters.indexOfFirst { it.id == activeChapterId } + 1)
                    val loadedEntry = entry
                    if (nextCh != null && !nextCh.url.isNullOrBlank() && loadedEntry != null && remotePageResolver != null) {
                        scope.launch {
                            remotePageResolver.resolveChapterPages(loadedEntry, nextCh).onSuccess { nextRes ->
                                activeDiskCache.prefetchPages(nextRes.pages, maxPages = 2)
                            }
                        }
                    }
                }
            }
        }

        LaunchedEffect(verticalListState.firstVisibleItemIndex, displayItems) {
            if (settings.readingMode.isVerticalScrollMode() && displayItems.isNotEmpty()) {
                val item = displayItems.getOrNull(verticalListState.firstVisibleItemIndex) ?: return@LaunchedEffect
                currentDisplayIndex = verticalListState.firstVisibleItemIndex
                activeChapterId = item.primaryChapter.id
                currentPageInChapter = item.primaryPageIndex
                isBookmarked = item.primaryChapter.isBookmarked
                persistProgress(item.primaryChapter, item.primaryPageIndex, activeChapterPageCount)

                val prefetchEnd = (verticalListState.firstVisibleItemIndex + decodePolicy.effectivePreloadCount)
                    .coerceAtMost(displayItems.lastIndex)
                val remotePrefetch = ((verticalListState.firstVisibleItemIndex + 1)..prefetchEnd)
                    .mapNotNull { idx ->
                        ((displayItems.getOrNull(idx) as? MangaDisplayItem.SinglePage)?.item?.source as? MangaPageSource.RemotePage)?.spec
                    }
                if (remotePrefetch.isNotEmpty()) {
                    scope.launch {
                        activeDiskCache.prefetchPages(remotePrefetch, maxPages = decodePolicy.effectivePreloadCount)
                    }
                }
            }
        }

        fun stepPage(delta: Int) {
            if (displayItems.isEmpty()) return
            val target = currentDisplayIndex + delta
            if (target in displayItems.indices) {
                currentDisplayIndex = target
                if (settings.readingMode.isVerticalScrollMode()) {
                    scope.launch { verticalListState.animateScrollToItem(target) }
                }
            } else if (delta > 0 && settings.seamlessChapterTransition) {
                val eligible = MangaDisplayLayoutBuilder.filterChaptersForContinuity(
                    allChapters, activeChapterId, settings.skipReadChapters, settings.skipFilteredChapters, settings.skipDuplicateChapters,
                )
                val nextIdx = eligible.indexOfFirst { it.id == activeChapterId } + 1
                eligible.getOrNull(nextIdx)?.let(::trySwitchToChapter)
            } else if (delta < 0 && settings.seamlessChapterTransition) {
                val eligible = MangaDisplayLayoutBuilder.filterChaptersForContinuity(
                    allChapters, activeChapterId, settings.skipReadChapters, settings.skipFilteredChapters, settings.skipDuplicateChapters,
                )
                val prevIdx = eligible.indexOfFirst { it.id == activeChapterId } - 1
                eligible.getOrNull(prevIdx)?.let(::trySwitchToChapter)
            }
        }

        fun handleTap(normX: Float, normY: Float) {
            if (showSettingsDrawer) {
                showSettingsDrawer = false
                return
            }
            when (MangaTapZoneEngine.resolveAction(normX, normY, settings)) {
                MangaTapAction.NEXT_PAGE -> stepPage(1)
                MangaTapAction.PREV_PAGE -> stepPage(-1)
                MangaTapAction.TOGGLE_MENU -> showChrome = !showChrome
                MangaTapAction.OPEN_SETTINGS -> showSettingsDrawer = true
                MangaTapAction.ZOOM, MangaTapAction.NONE -> Unit
            }
        }

        Scaffold(
            containerColor = bgColor,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        MangaHardwareInputHandler.handleKeyDown(
                            keyCode = keyEvent.nativeKeyEvent.keyCode,
                            settings = settings,
                            onNextPage = { stepPage(1) },
                            onPrevPage = { stepPage(-1) },
                            onToggleMenu = { showChrome = !showChrome },
                        )
                    } else false
                },
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (displayItems.isEmpty()) {
                    if (remoteLoadError != null) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                                .clip(SquareShape)
                                .border(1.dp, MaterialTheme.colorScheme.error, SquareShape)
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Remote Chapter Unavailable",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = remoteLoadError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AkariCompactOutlinedButton(
                                    onClick = { reloadNonce++ },
                                    modifier = Modifier.testTag("manga_remote_retry_btn"),
                                ) {
                                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                                }
                                activeChapter?.id?.let { chId ->
                                    AkariCompactOutlinedButton(
                                        onClick = { retryWithWebView(chId) },
                                        modifier = Modifier.testTag("manga_webview_retry_btn"),
                                    ) {
                                        Text("WebView Fallback", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                AkariCompactTextButton(onClick = onNavigateBack) {
                                    Text("Back", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
                    }
                } else {
                    when (settings.readingMode) {
                        MangaReadingMode.WEBTOON,
                        MangaReadingMode.CONTINUOUS_GAPPED,
                        MangaReadingMode.WATERFALL,
                        -> {
                            val gapDp = if (settings.readingMode == MangaReadingMode.WEBTOON) 0.dp else settings.webtoonVerticalGapDp.dp
                            LazyColumn(
                                state = verticalListState,
                                verticalArrangement = Arrangement.spacedBy(gapDp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = settings.webtoonHorizontalPaddingDp.dp),
                            ) {
                                itemsIndexed(displayItems, key = { _, item -> item.key }) { idx, displayItem ->
                                    when (displayItem) {
                                        is MangaDisplayItem.ChapterDivider -> WaterfallChapterDividerRow(displayItem)
                                        is MangaDisplayItem.SinglePage -> {
                                            InteractiveMangaPageHost(
                                                source = displayItem.item.source,
                                                settings = settings,
                                                policy = decodePolicy,
                                                cacheManager = pageCacheManager,
                                                ocrRegions = if (ocrOverlayActive && idx == currentDisplayIndex) ocrRegions else emptyList(),
                                                colorFilter = pageColorFilter,
                                                isScrollMode = true,
                                                reloadNonce = reloadNonce,
                                                onTapNormalized = ::handleTap,
                                                onLongPressBitmap = { pageActionBitmap = it },
                                                onBitmapReady = { if (idx == currentDisplayIndex) currentVisibleBitmap = it },
                                                diskCacheManager = activeDiskCache,
                                                onRetryPage = { activeChapter?.id?.let(::retryMissingPages) },
                                                modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp),
                                            )
                                        }
                                        is MangaDisplayItem.DoublePageSpread -> Unit
                                    }
                                }
                            }
                        }
                        MangaReadingMode.VERTICAL_PAGED -> {
                            VerticalPager(
                                state = pagerState,
                                userScrollEnabled = settings.navigationMethod != MangaNavigationMethod.TAP_ONLY,
                                modifier = Modifier.fillMaxSize(),
                            ) { idx ->
                                RenderPagedItem(
                                    item = displayItems[idx],
                                    settings = settings,
                                    policy = decodePolicy,
                                    cacheManager = pageCacheManager,
                                    ocrRegions = if (ocrOverlayActive && idx == currentDisplayIndex) ocrRegions else emptyList(),
                                    colorFilter = pageColorFilter,
                                    reloadNonce = reloadNonce,
                                    onTapNormalized = ::handleTap,
                                    onLongPressBitmap = { pageActionBitmap = it },
                                    onBitmapReady = { if (idx == currentDisplayIndex) currentVisibleBitmap = it },
                                    diskCacheManager = activeDiskCache,
                                    onRetryPage = { activeChapter?.id?.let(::retryMissingPages) },
                                )
                            }
                        }
                        MangaReadingMode.RTL,
                        MangaReadingMode.LTR,
                        -> {
                            HorizontalPager(
                                state = pagerState,
                                reverseLayout = settings.readingMode == MangaReadingMode.RTL,
                                userScrollEnabled = settings.navigationMethod != MangaNavigationMethod.TAP_ONLY,
                                modifier = Modifier.fillMaxSize(),
                            ) { idx ->
                                RenderPagedItem(
                                    item = displayItems[idx],
                                    settings = settings,
                                    policy = decodePolicy,
                                    cacheManager = pageCacheManager,
                                    ocrRegions = if (ocrOverlayActive && idx == currentDisplayIndex) ocrRegions else emptyList(),
                                    colorFilter = pageColorFilter,
                                    reloadNonce = reloadNonce,
                                    onTapNormalized = ::handleTap,
                                    onLongPressBitmap = { pageActionBitmap = it },
                                    onBitmapReady = { if (idx == currentDisplayIndex) currentVisibleBitmap = it },
                                    diskCacheManager = activeDiskCache,
                                    onRetryPage = { activeChapter?.id?.let(::retryMissingPages) },
                                )
                            }
                        }
                    }
                }

                // In-app Night Dimming overlay (never modifies Android System brightness!)
                if (settings.nightDimmingEnabled && settings.nightDimmingStrength > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A0805).copy(alpha = settings.nightDimmingStrength)),
                    )
                }

                TapZoneHintsOverlay(settings = settings)

                // Floating Page Info Bar
                if (settings.showPageInfoBar && displayItems.isNotEmpty() && !showSettingsDrawer) {
                    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    ReaderPageInfoBar(
                        chapterTitle = activeChapter?.title ?: "Chapter",
                        pageIndex = currentPageInChapter,
                        totalPages = activeChapterPageCount,
                        settings = settings,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (showChrome) navBarBottom + 78.dp else navBarBottom + 8.dp),
                    )
                }

                // Top Chrome Bar
                AnimatedVisibility(
                    visible = showChrome,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter),
                ) {
                    TopAppBar(
                        expandedHeight = AkariCompactUi.TopBarHeight,
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        ),
                        title = {
                            Column {
                                Text(
                                    text = entry?.title ?: "Manga",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${activeChapter?.title ?: ""} · ${currentPageInChapter + 1}/${activeChapterPageCount.coerceAtLeast(1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("manga_reader_back_btn")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    val next = !isBookmarked
                                    isBookmarked = next
                                    activeChapter?.let { ch -> scope.launch { bookmarkRepository.toggleBookmark(ch.id, next) } }
                                },
                                modifier = Modifier.size(40.dp).testTag("manga_bookmark_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    ocrOverlayActive = !ocrOverlayActive
                                    if (ocrOverlayActive) runOcrOnCurrentPage(displayItems.getOrNull(currentDisplayIndex))
                                    else {
                                        ocrRegions = emptyList()
                                        ocrStatus = null
                                    }
                                },
                                modifier = Modifier.size(40.dp).testTag("manga_ocr_toggle_btn"),
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = "OCR Translate", modifier = Modifier.size(19.dp))
                            }
                            IconButton(
                                onClick = { showSettingsDrawer = true },
                                modifier = Modifier.size(40.dp).testTag("manga_reader_settings_btn"),
                            ) {
                                Icon(Icons.Outlined.Tune, contentDescription = "Reader Settings", modifier = Modifier.size(19.dp))
                            }
                        },
                    )
                }

                // Bottom Quick Bar
                AnimatedVisibility(
                    visible = showChrome && !showSettingsDrawer && displayItems.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    Surface(
                        tonalElevation = 4.dp,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 5.dp, bottom = navBottom + 5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    QuickModePill(
                                        label = "RTL",
                                        selected = settings.readingMode == MangaReadingMode.RTL,
                                        testTag = "manga_dir_rtl",
                                        onClick = {
                                            scope.launch {
                                                mangaSettingsRepository.updateInScope(entryId, drawerScope) { s, o ->
                                                    s.copy(readingMode = MangaReadingMode.RTL) to o.copy(readingMode = MangaReadingMode.RTL)
                                                }
                                            }
                                        },
                                    )
                                    QuickModePill(
                                        label = "LTR",
                                        selected = settings.readingMode == MangaReadingMode.LTR,
                                        testTag = "manga_dir_ltr",
                                        onClick = {
                                            scope.launch {
                                                mangaSettingsRepository.updateInScope(entryId, drawerScope) { s, o ->
                                                    s.copy(readingMode = MangaReadingMode.LTR) to o.copy(readingMode = MangaReadingMode.LTR)
                                                }
                                            }
                                        },
                                    )
                                    QuickModePill(
                                        label = "Webtoon",
                                        selected = settings.readingMode == MangaReadingMode.WEBTOON,
                                        testTag = "manga_dir_webtoon",
                                        onClick = {
                                            scope.launch {
                                                mangaSettingsRepository.updateInScope(entryId, drawerScope) { s, o ->
                                                    s.copy(readingMode = MangaReadingMode.WEBTOON) to o.copy(readingMode = MangaReadingMode.WEBTOON)
                                                }
                                            }
                                        },
                                    )
                                }
                                AkariCompactTextButton(
                                    onClick = { showSettingsDrawer = true },
                                    modifier = Modifier.testTag("quick_open_drawer_btn"),
                                ) {
                                    Text("Settings", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            if (displayItems.size > 1) {
                                Slider(
                                    value = currentDisplayIndex.toFloat().coerceIn(0f, displayItems.lastIndex.toFloat()),
                                    onValueChange = {
                                        val next = it.roundToInt().coerceIn(0, displayItems.lastIndex)
                                        currentDisplayIndex = next
                                        if (settings.readingMode.isVerticalScrollMode()) {
                                            scope.launch { verticalListState.scrollToItem(next) }
                                        }
                                    },
                                    valueRange = 0f..displayItems.lastIndex.toFloat(),
                                    modifier = Modifier.height(26.dp),
                                )
                            }
                            ocrStatus?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Chapter Completeness Status Banner (visible when partial/failed or while top chrome is shown for remote chapters)
                val activeReport = chapterCompletenessReports[activeChapterId]
                val showCompletenessBanner = activeReport != null && (
                    activeReport.status == MangaChapterCompletenessStatus.PARTIALLY_AVAILABLE ||
                        activeReport.status == MangaChapterCompletenessStatus.RETRY_REQUIRED ||
                        activeReport.status == MangaChapterCompletenessStatus.FAILED ||
                        showChrome
                    )
                if (showCompletenessBanner && activeReport != null && !showSettingsDrawer) {
                    Surface(
                        shape = SquareShape,
                        color = if (activeReport.status == MangaChapterCompletenessStatus.COMPLETE) {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.94f)
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = AkariCompactUi.TopBarHeight + 6.dp, start = 10.dp, end = 10.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                            .testTag("chapter_completeness_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${activeReport.status.label}: ${activeReport.decodedPageCount}/${activeReport.expectedPageCount} pages" +
                                    if (activeReport.usedWebViewFallback) " (WebView)" else "",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (activeReport.failedPageCount > 0 || activeReport.missingIndices.isNotEmpty()) {
                                AkariCompactTextButton(
                                    onClick = { retryMissingPages(activeChapterId) },
                                    enabled = !isRetryingChapter,
                                    modifier = Modifier.testTag("retry_missing_pages_btn"),
                                ) {
                                    Text(if (isRetryingChapter) "Retrying…" else "Retry Missing", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (activeReport.status != MangaChapterCompletenessStatus.COMPLETE && !activeReport.usedWebViewFallback) {
                                AkariCompactTextButton(
                                    onClick = { retryWithWebView(activeChapterId) },
                                    modifier = Modifier.testTag("retry_webview_banner_btn"),
                                ) {
                                    Text("WebView Retry", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Unified Bottom Reader Settings Drawer
                ReaderSettingsDrawer(
                    visible = showSettingsDrawer,
                    entryId = entryId,
                    mangaTitle = entry?.title ?: "Manga",
                    mangaSettingsRepository = mangaSettingsRepository,
                    pageCacheManager = pageCacheManager,
                    initialCategory = drawerCategory,
                    selectedScope = drawerScope,
                    onSelectScope = { drawerScope = it },
                    onStatusMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    diskCacheManager = activeDiskCache,
                    settingsRepository = settingsRepository,
                    onDismiss = { showSettingsDrawer = false },
                )
            }
        }
    }

    // Chapter Transition Confirmation Dialog when enabled
    pendingTransitionChapter?.let { targetCh ->
        AlertDialog(
            onDismissRequest = { pendingTransitionChapter = null },
            shape = SquareShape,
            title = { Text("Next chapter") },
            text = { Text("Open ${targetCh.title}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingTransitionChapter = null
                        activeChapterId = targetCh.id
                    },
                ) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { pendingTransitionChapter = null }) { Text("Stay") }
            },
        )
    }

    // Long-press Page Actions Sheet
    PageActionsBottomSheet(
        visible = pageActionBitmap != null,
        pageNumber = currentPageInChapter + 1,
        onDismiss = { pageActionBitmap = null },
        onSavePage = {
            val bmp = pageActionBitmap ?: currentVisibleBitmap ?: return@PageActionsBottomSheet
            scope.launch {
                val treeUri = safLibraryTreeUri.takeIf { it.isNotBlank() }?.let(Uri::parse)
                val res = MangaPageActions.savePageToPictures(
                    context = context,
                    bitmap = bmp,
                    mangaTitle = entry?.title ?: "Manga",
                    chapterTitle = activeChapter?.title ?: "Chapter",
                    pageNumber = currentPageInChapter + 1,
                    safTreeUri = treeUri,
                )
                snackbarHostState.showSnackbar(res.getOrElse { it.localizedMessage ?: "Save failed" })
            }
        },
        onSharePage = {
            val bmp = pageActionBitmap ?: currentVisibleBitmap ?: return@PageActionsBottomSheet
            scope.launch {
                MangaPageActions.sharePage(context, bmp, "${entry?.title ?: "Manga"} p.${currentPageInChapter + 1}")
            }
        },
        onCopyPage = {
            val bmp = pageActionBitmap ?: currentVisibleBitmap ?: return@PageActionsBottomSheet
            scope.launch {
                val res = MangaPageActions.copyPageToClipboard(context, bmp, entry?.title ?: "Manga Page")
                snackbarHostState.showSnackbar(res.getOrElse { it.localizedMessage ?: "Copy failed" })
            }
        },
        onSetAsCover = {
            val bmp = pageActionBitmap ?: currentVisibleBitmap ?: return@PageActionsBottomSheet
            val e = entry ?: return@PageActionsBottomSheet
            scope.launch {
                val res = MangaPageActions.setAsCover(context, e, bmp, libraryRepository)
                snackbarHostState.showSnackbar(res.getOrElse { it.localizedMessage ?: "Cover update failed" })
            }
        },
        onRefreshChapter = {
            pageCacheManager.evictAll()
            reloadNonce++
        },
        onOpenSettings = { showSettingsDrawer = true },
    )
}

@Composable
private fun RenderPagedItem(
    item: MangaDisplayItem,
    settings: MangaReaderSettings,
    policy: AdaptiveDecodePolicy,
    cacheManager: MangaPageCacheManager,
    ocrRegions: List<OcrRegionResult>,
    colorFilter: androidx.compose.ui.graphics.ColorFilter?,
    reloadNonce: Int,
    onTapNormalized: (Float, Float) -> Unit,
    onLongPressBitmap: (Bitmap) -> Unit,
    onBitmapReady: (Bitmap) -> Unit,
    diskCacheManager: MangaDiskCacheManager? = null,
    onRetryPage: (() -> Unit)? = null,
) {
    when (item) {
        is MangaDisplayItem.SinglePage -> {
            InteractiveMangaPageHost(
                source = item.item.source,
                settings = settings,
                policy = policy,
                cacheManager = cacheManager,
                ocrRegions = ocrRegions,
                colorFilter = colorFilter,
                isScrollMode = false,
                reloadNonce = reloadNonce,
                onTapNormalized = onTapNormalized,
                onLongPressBitmap = onLongPressBitmap,
                onBitmapReady = onBitmapReady,
                diskCacheManager = diskCacheManager,
                onRetryPage = onRetryPage,
                modifier = Modifier.fillMaxSize(),
            )
        }
        is MangaDisplayItem.DoublePageSpread -> {
            DoublePageSpreadView(
                spread = item,
                settings = settings,
                policy = policy,
                cacheManager = cacheManager,
                colorFilter = colorFilter,
                reloadNonce = reloadNonce,
                onTapNormalized = onTapNormalized,
                onLongPressBitmap = onLongPressBitmap,
                onBitmapReady = onBitmapReady,
                diskCacheManager = diskCacheManager,
                onRetryPage = onRetryPage,
                modifier = Modifier.fillMaxSize(),
            )
        }
        is MangaDisplayItem.ChapterDivider -> Unit
    }
}

@Composable
private fun QuickModePill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = SquareShape,
        modifier = Modifier
            .height(28.dp)
            .clip(SquareShape)
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                shape = SquareShape,
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 9.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

private fun resolveLocalChapterPages(
    context: Context,
    entry: LibraryEntry?,
    chapter: ChapterOrEpisode,
): List<MangaPageSource>? {
    val safUriStr = chapter.localSafUri ?: entry?.localSafUri
    if (!safUriStr.isNullOrBlank()) {
        val uri = Uri.parse(safUriStr)
        val zipEntries = runCatching { SafStorageHelper.listZipImageEntries(context, uri) }.getOrDefault(emptyList())
        if (zipEntries.isNotEmpty()) {
            return zipEntries.map { MangaPageSource.ZipEntry(uri, it) }
        }
        val treeImages = runCatching {
            DocumentFile.fromTreeUri(context, uri)
                ?.listFiles()
                ?.filter { file ->
                    file.isFile && (
                        file.type?.startsWith("image/") == true ||
                            file.name?.lowercase()?.let { n ->
                                n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".webp")
                            } == true
                        )
                }
                ?.sortedBy { it.name.orEmpty().lowercase() }
                ?.map { MangaPageSource.SafImage(it.uri, it.name.orEmpty()) }
                .orEmpty()
        }.getOrDefault(emptyList())
        if (treeImages.isNotEmpty()) return treeImages

        val doc = runCatching { DocumentFile.fromSingleUri(context, uri) }.getOrNull()
        if (doc != null && doc.type?.startsWith("image/") == true) {
            return listOf(MangaPageSource.SafImage(uri, doc.name.orEmpty()))
        }
    }
    return null
}

private fun buildBuiltInFallbackPages(
    entry: LibraryEntry?,
    chapter: ChapterOrEpisode,
): List<MangaPageSource> {
    val total = chapter.totalPages.takeIf { it > 0 } ?: 8
    return (1..total).map { num ->
        MangaPageSource.BuiltInPage(
            chapterId = chapter.id,
            pageNumber = num,
            totalPages = total,
            seriesTitle = entry?.title ?: "Manga",
            chapterTitle = chapter.title,
        )
    }
}
