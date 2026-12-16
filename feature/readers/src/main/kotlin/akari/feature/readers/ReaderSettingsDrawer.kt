package akari.feature.readers

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.database.MangaReaderSettingsRepository
import akari.core.database.MangaScopedSettingsState
import akari.core.media.MangaReaderCategory
import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReaderSettingsScope
import akari.core.media.catalog.DeviceHardwareCapabilities
import akari.core.media.catalog.MangaReader19CategoryCatalog
import akari.core.media.catalog.ReaderDedicatedEditorType
import akari.core.media.catalog.ReaderDrawerCategory
import akari.core.media.catalog.ReaderSettingStateAdapter
import kotlinx.coroutines.launch

/**
 * Unified 19-Category Reader Settings Drawer with Global 800-setting Search,
 * Dedicated Visual Editors, and persistent 3-scope resolution (`This Manga > Device > Global`).
 */
@Composable
fun ReaderSettingsDrawer(
    visible: Boolean,
    entryId: String,
    mangaTitle: String,
    mangaSettingsRepository: MangaReaderSettingsRepository,
    pageCacheManager: MangaPageCacheManager,
    modifier: Modifier = Modifier,
    initialCategory: MangaReaderCategory = MangaReaderCategory.READING_MODES,
    selectedScope: MangaReaderSettingsScope = MangaReaderSettingsScope.MANGA,
    onSelectScope: (MangaReaderSettingsScope) -> Unit = {},
    onStatusMessage: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scopedState by mangaSettingsRepository.observeEffectiveSettings(entryId)
        .collectAsStateWithLifecycle(initialValue = MangaScopedSettingsState())
    val capabilities = remember(visible) { DeviceHardwareDetector.detect(context) }

    var activeScope by remember(selectedScope) { mutableStateOf(selectedScope) }

    ReaderSettingsDrawerOverlay(
        visible = visible,
        mangaTitle = mangaTitle,
        scopedState = scopedState,
        selectedScope = activeScope,
        capabilities = capabilities,
        cacheSizeKb = pageCacheManager.currentSizeKb(),
        cacheBudgetKb = pageCacheManager.maxBudgetKb(),
        onSelectScope = {
            activeScope = it
            onSelectScope(it)
        },
        onResetManga = {
            scope.launch {
                mangaSettingsRepository.resetManga(entryId)
                onStatusMessage("Reset overrides for this manga")
            }
        },
        onResetDevice = {
            scope.launch {
                mangaSettingsRepository.resetDeviceOverride()
                onStatusMessage("Cleared device overrides")
            }
        },
        onResetGlobal = {
            scope.launch {
                mangaSettingsRepository.saveGlobal(MangaReaderSettings())
                onStatusMessage("Restored Global defaults")
            }
        },
        onClearCacheNow = {
            pageCacheManager.evictAll()
            onStatusMessage("Trimmed page memory cache")
        },
        onMutate = { updateGlobal, updateOverride ->
            scope.launch {
                mangaSettingsRepository.updateInScope(entryId, activeScope) { global, override ->
                    updateGlobal(global) to updateOverride(override)
                }
            }
        },
        onStatusMessage = onStatusMessage,
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

@Composable
fun ReaderSettingsDrawerOverlay(
    visible: Boolean,
    mangaTitle: String,
    scopedState: MangaScopedSettingsState,
    selectedScope: MangaReaderSettingsScope,
    capabilities: DeviceHardwareCapabilities,
    cacheSizeKb: Int,
    cacheBudgetKb: Int,
    onSelectScope: (MangaReaderSettingsScope) -> Unit,
    onResetManga: () -> Unit,
    onResetDevice: () -> Unit,
    onResetGlobal: () -> Unit,
    onClearCacheNow: () -> Unit,
    onMutate: SettingsMutator,
    onStatusMessage: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedSheet by remember { mutableStateOf(true) }
    var globalQuery by remember { mutableStateOf("") }
    var openCategoryDrawer by remember { mutableStateOf<ReaderDrawerCategory?>(null) }
    var highlightedSettingNum by remember { mutableStateOf<Int?>(null) }
    var activeEditor by remember { mutableStateOf<ReaderDedicatedEditorType?>(null) }

    BackHandler(enabled = visible) {
        when {
            activeEditor != null -> activeEditor = null
            openCategoryDrawer != null -> {
                openCategoryDrawer = null
                highlightedSettingNum = null
            }
            else -> onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxHeightDp = maxHeight
            val isWideDualPane = maxWidth >= 840.dp
            val targetSheetHeight by animateDpAsState(
                targetValue = if (expandedSheet) maxHeightDp * 0.88f else (maxHeightDp * 0.56f).coerceAtLeast(340.dp),
                label = "drawer_height",
            )
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ReaderMonochromePalette.Scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )

            Surface(
                shape = ReaderMonochromePalette.CornerDrawerTop,
                color = ReaderMonochromePalette.PaperWhite,
                contentColor = ReaderMonochromePalette.InkBlack,
                border = BorderStroke(1.5.dp, ReaderMonochromePalette.StrongBorder),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = if (isWideDualPane) 960.dp else 640.dp)
                    .fillMaxWidth()
                    .height(targetSheetHeight)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .testTag("manga_reader_settings_drawer"),
            ) {
                val editableSettings = scopedState.editableSettingsFor(selectedScope)
                val summaries = remember(capabilities) {
                    MangaReader19CategoryCatalog.summarizeCategories(capabilities)
                }

                if (activeEditor != null) {
                    ReaderDedicatedEditorSheet(
                        editorType = activeEditor!!,
                        initialSettings = editableSettings,
                        onApply = { edited, delta ->
                            onMutate(
                                { _ -> edited },
                                { existingOverride ->
                                    if (delta == null) existingOverride
                                    else mergeOverrideDelta(existingOverride, delta)
                                },
                            )
                            onStatusMessage("Applied ${activeEditor!!.title}")
                            activeEditor = null
                        },
                        onCancel = { activeEditor = null },
                        modifier = Modifier.fillMaxSize().padding(bottom = navBarBottom),
                    )
                    return@Surface
                }

                var dragAccumulated by remember { mutableFloatStateOf(0f) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = navBarBottom),
                ) {
                    // Monochrome Top Header Bar + 3-Scope Switcher
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ReaderMonochromePalette.CardSurface)
                            .pointerInput(expandedSheet) {
                                detectVerticalDragGestures(
                                    onDragStart = { dragAccumulated = 0f },
                                    onDragEnd = {
                                        if (dragAccumulated < -60f) expandedSheet = true
                                        else if (dragAccumulated > 90f) {
                                            if (expandedSheet) expandedSheet = false else onDismiss()
                                        }
                                        dragAccumulated = 0f
                                    },
                                    onVerticalDrag = { _, dragAmount -> dragAccumulated += dragAmount },
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(32.dp)
                                .height(3.dp)
                                .background(ReaderMonochromePalette.StrongBorder),
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Reader Settings · 19 Drawers (800)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ReaderMonochromePalette.InkBlack,
                                )
                                Text(
                                    text = "${mangaTitle.ifBlank { "Manga" }} · Profile: ${editableSettings.readerProfileName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ReaderMonochromePalette.InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (selectedScope == MangaReaderSettingsScope.MANGA && scopedState.hasMangaOverride) {
                                    TextButton(
                                        onClick = onResetManga,
                                        modifier = Modifier.testTag("reset_manga_settings_btn"),
                                    ) {
                                        Text("Reset", style = MaterialTheme.typography.labelSmall, color = ReaderMonochromePalette.InkBlack, fontWeight = FontWeight.Bold)
                                    }
                                } else if (selectedScope == MangaReaderSettingsScope.DEVICE && scopedState.hasDeviceOverride) {
                                    TextButton(
                                        onClick = onResetDevice,
                                        modifier = Modifier.testTag("reset_device_settings_btn"),
                                    ) {
                                        Text("Reset", style = MaterialTheme.typography.labelSmall, color = ReaderMonochromePalette.InkBlack, fontWeight = FontWeight.Bold)
                                    }
                                }
                                IconButton(onClick = { expandedSheet = !expandedSheet }) {
                                    Icon(
                                        imageVector = if (expandedSheet) Icons.Outlined.KeyboardArrowDown else Icons.Outlined.KeyboardArrowUp,
                                        contentDescription = if (expandedSheet) "Collapse sheet" else "Expand sheet",
                                        tint = ReaderMonochromePalette.InkBlack,
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("close_reader_settings_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Close drawer",
                                        tint = ReaderMonochromePalette.InkBlack,
                                    )
                                }
                            }
                        }

                        // 3-Scope Switcher: Global | Device | This Manga
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MonoScopeTab(
                                label = "Global",
                                active = selectedScope == MangaReaderSettingsScope.GLOBAL,
                                hasOverrideBadge = false,
                                testTag = "scope_global_btn",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectScope(MangaReaderSettingsScope.GLOBAL) },
                            )
                            MonoScopeTab(
                                label = "Device",
                                active = selectedScope == MangaReaderSettingsScope.DEVICE,
                                hasOverrideBadge = scopedState.hasDeviceOverride,
                                testTag = "scope_device_btn",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectScope(MangaReaderSettingsScope.DEVICE) },
                            )
                            MonoScopeTab(
                                label = "This Manga",
                                active = selectedScope == MangaReaderSettingsScope.MANGA,
                                hasOverrideBadge = scopedState.hasMangaOverride,
                                testTag = "scope_manga_btn",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectScope(MangaReaderSettingsScope.MANGA) },
                            )
                        }
                    }

                    HorizontalDivider(color = ReaderMonochromePalette.StrongBorder, thickness = 1.dp)

                    val specialActionHandler: (String) -> Unit = { key ->
                        when (key) {
                            "trim_cache_now" -> onClearCacheNow()
                            "reset_manga_scope_now" -> onResetManga()
                            "reset_device_scope_now" -> onResetDevice()
                            "reset_global_scope_now" -> onResetGlobal()
                        }
                    }

                    val resetCategoryHandler: (ReaderDrawerCategory) -> Unit = { cat ->
                        val (rGlobal, rOverride) = ReaderSettingStateAdapter.resetCategory(cat)
                        onMutate(rGlobal, rOverride)
                        onStatusMessage("Reset ${cat.exactTitle}")
                    }

                    val applyProfileHandler: (String) -> Unit = { profileName ->
                        val (pGlobal, pOverride) = ReaderSettingStateAdapter.applyProfilePreset(profileName)
                        onMutate(pGlobal, pOverride)
                        onStatusMessage("Applied profile: $profileName")
                    }

                    if (isWideDualPane) {
                        val activeCat = openCategoryDrawer ?: ReaderDrawerCategory.READING_SYSTEM_AND_PAGE_LAYOUT
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            Reader19CategoryHomeView(
                                summaries = summaries,
                                activeProfileName = editableSettings.readerProfileName,
                                globalQuery = globalQuery,
                                onGlobalQueryChange = { globalQuery = it },
                                onSelectCategory = {
                                    openCategoryDrawer = it
                                    highlightedSettingNum = null
                                },
                                onSelectSearchHit = { hit ->
                                    openCategoryDrawer = hit.drawerCategory
                                    highlightedSettingNum = hit.number
                                    globalQuery = ""
                                },
                                onApplyProfile = applyProfileHandler,
                                selectedCategoryHighlight = activeCat,
                                modifier = Modifier.weight(0.44f).fillMaxHeight(),
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(ReaderMonochromePalette.StrongBorder),
                            )
                            CategoryDrawerDetailView(
                                category = activeCat,
                                settings = editableSettings,
                                capabilities = capabilities,
                                cacheSizeKb = cacheSizeKb,
                                cacheBudgetKb = cacheBudgetKb,
                                highlightedSettingNumber = highlightedSettingNum,
                                showBackButton = false,
                                onBackToCategories = { openCategoryDrawer = null },
                                onMutate = onMutate,
                                onResetCategory = resetCategoryHandler,
                                onOpenEditor = { activeEditor = it },
                                onSpecialAction = specialActionHandler,
                                modifier = Modifier.weight(0.56f).fillMaxHeight(),
                            )
                        }
                    } else {
                        if (openCategoryDrawer == null) {
                            Reader19CategoryHomeView(
                                summaries = summaries,
                                activeProfileName = editableSettings.readerProfileName,
                                globalQuery = globalQuery,
                                onGlobalQueryChange = { globalQuery = it },
                                onSelectCategory = {
                                    openCategoryDrawer = it
                                    highlightedSettingNum = null
                                },
                                onSelectSearchHit = { hit ->
                                    openCategoryDrawer = hit.drawerCategory
                                    highlightedSettingNum = hit.number
                                    globalQuery = ""
                                },
                                onApplyProfile = applyProfileHandler,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        } else {
                            CategoryDrawerDetailView(
                                category = openCategoryDrawer!!,
                                settings = editableSettings,
                                capabilities = capabilities,
                                cacheSizeKb = cacheSizeKb,
                                cacheBudgetKb = cacheBudgetKb,
                                highlightedSettingNumber = highlightedSettingNum,
                                showBackButton = true,
                                onBackToCategories = {
                                    openCategoryDrawer = null
                                    highlightedSettingNum = null
                                },
                                onMutate = onMutate,
                                onResetCategory = resetCategoryHandler,
                                onOpenEditor = { activeEditor = it },
                                onSpecialAction = specialActionHandler,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonoScopeTab(
    label: String,
    active: Boolean,
    hasOverrideBadge: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(
                width = 1.dp,
                color = if (active) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
                shape = ReaderMonochromePalette.CornerSharp,
            )
            .background(if (active) ReaderMonochromePalette.InkBlack else ReaderMonochromePalette.PaperWhite)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
            maxLines = 1,
        )
        if (hasOverrideBadge) {
            Spacer(Modifier.width(5.dp))
            Text(
                text = "●",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = if (active) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
            )
        }
    }
}

private fun mergeOverrideDelta(
    existing: MangaReaderOverride,
    delta: MangaReaderOverride,
): MangaReaderOverride {
    val mergedCustom = when {
        existing.customSettingValues.isNullOrEmpty() && delta.customSettingValues.isNullOrEmpty() -> null
        existing.customSettingValues.isNullOrEmpty() -> delta.customSettingValues
        delta.customSettingValues.isNullOrEmpty() -> existing.customSettingValues
        else -> existing.customSettingValues!! + delta.customSettingValues!!
    }
    return existing.copy(
        readingMode = delta.readingMode ?: existing.readingMode,
        pageTransitionAnimation = delta.pageTransitionAnimation ?: existing.pageTransitionAnimation,
        swipeSensitivity = delta.swipeSensitivity ?: existing.swipeSensitivity,
        preloadCount = delta.preloadCount ?: existing.preloadCount,
        doubleTapToZoom = delta.doubleTapToZoom ?: existing.doubleTapToZoom,
        doubleTapZoomScale = delta.doubleTapZoomScale ?: existing.doubleTapZoomScale,
        zoomSensitivity = delta.zoomSensitivity ?: existing.zoomSensitivity,
        maxZoomScale = delta.maxZoomScale ?: existing.maxZoomScale,
        zoomStartPosition = delta.zoomStartPosition ?: existing.zoomStartPosition,
        showZoomControlsOverlay = delta.showZoomControlsOverlay ?: existing.showZoomControlsOverlay,
        showZoomPercentageIndicator = delta.showZoomPercentageIndicator ?: existing.showZoomPercentageIndicator,
        volumeKeyNavigation = delta.volumeKeyNavigation ?: existing.volumeKeyNavigation,
        invertVolumeKeys = delta.invertVolumeKeys ?: existing.invertVolumeKeys,
        hardwareKeyboardAndWheelNav = delta.hardwareKeyboardAndWheelNav ?: existing.hardwareKeyboardAndWheelNav,
        navigationMethod = delta.navigationMethod ?: existing.navigationMethod,
        longTapDialogEnabled = delta.longTapDialogEnabled ?: existing.longTapDialogEnabled,
        scaleType = delta.scaleType ?: existing.scaleType,
        webtoonHorizontalPaddingDp = delta.webtoonHorizontalPaddingDp ?: existing.webtoonHorizontalPaddingDp,
        webtoonVerticalGapDp = delta.webtoonVerticalGapDp ?: existing.webtoonVerticalGapDp,
        splitWidePages = delta.splitWidePages ?: existing.splitWidePages,
        widePageSplitOrder = delta.widePageSplitOrder ?: existing.widePageSplitOrder,
        sliceTallImages = delta.sliceTallImages ?: existing.sliceTallImages,
        tallImageSliceHeightPx = delta.tallImageSliceHeightPx ?: existing.tallImageSliceHeightPx,
        pageLayout = delta.pageLayout ?: existing.pageLayout,
        invertDoublePages = delta.invertDoublePages ?: existing.invertDoublePages,
        shiftDoublePageOffset = delta.shiftDoublePageOffset ?: existing.shiftDoublePageOffset,
        isolateChapterBoundaryPages = delta.isolateChapterBoundaryPages ?: existing.isolateChapterBoundaryPages,
        autoCropBorders = delta.autoCropBorders ?: existing.autoCropBorders,
        cropMode = delta.cropMode ?: existing.cropMode,
        manualCropLeftPct = delta.manualCropLeftPct ?: existing.manualCropLeftPct,
        manualCropTopPct = delta.manualCropTopPct ?: existing.manualCropTopPct,
        manualCropRightPct = delta.manualCropRightPct ?: existing.manualCropRightPct,
        manualCropBottomPct = delta.manualCropBottomPct ?: existing.manualCropBottomPct,
        pageMarginDp = delta.pageMarginDp ?: existing.pageMarginDp,
        tapZonePreset = delta.tapZonePreset ?: existing.tapZonePreset,
        customTapZones = delta.customTapZones ?: existing.customTapZones,
        invertTapZoneHorizontal = delta.invertTapZoneHorizontal ?: existing.invertTapZoneHorizontal,
        invertTapZoneVertical = delta.invertTapZoneVertical ?: existing.invertTapZoneVertical,
        showTapZoneOverlayHints = delta.showTapZoneOverlayHints ?: existing.showTapZoneOverlayHints,
        backgroundPreset = delta.backgroundPreset ?: existing.backgroundPreset,
        nightDimmingEnabled = delta.nightDimmingEnabled ?: existing.nightDimmingEnabled,
        nightDimmingStrength = delta.nightDimmingStrength ?: existing.nightDimmingStrength,
        grayscaleFilter = delta.grayscaleFilter ?: existing.grayscaleFilter,
        invertPageColors = delta.invertPageColors ?: existing.invertPageColors,
        customBrightnessEnabled = delta.customBrightnessEnabled ?: existing.customBrightnessEnabled,
        customBrightnessLevel = delta.customBrightnessLevel ?: existing.customBrightnessLevel,
        fullscreenMode = delta.fullscreenMode ?: existing.fullscreenMode,
        drawInDisplayCutout = delta.drawInDisplayCutout ?: existing.drawInDisplayCutout,
        keepScreenOn = delta.keepScreenOn ?: existing.keepScreenOn,
        orientationLock = delta.orientationLock ?: existing.orientationLock,
        showPageInfoBar = delta.showPageInfoBar ?: existing.showPageInfoBar,
        pageInfoBarTransparency = delta.pageInfoBarTransparency ?: existing.pageInfoBarTransparency,
        showClockInInfoBar = delta.showClockInInfoBar ?: existing.showClockInInfoBar,
        showBatteryInInfoBar = delta.showBatteryInInfoBar ?: existing.showBatteryInInfoBar,
        seamlessChapterTransition = delta.seamlessChapterTransition ?: existing.seamlessChapterTransition,
        chapterTransitionPrompt = delta.chapterTransitionPrompt ?: existing.chapterTransitionPrompt,
        skipReadChapters = delta.skipReadChapters ?: existing.skipReadChapters,
        skipFilteredChapters = delta.skipFilteredChapters ?: existing.skipFilteredChapters,
        skipDuplicateChapters = delta.skipDuplicateChapters ?: existing.skipDuplicateChapters,
        autoRetryFailedPages = delta.autoRetryFailedPages ?: existing.autoRetryFailedPages,
        maxPageRetryAttempts = delta.maxPageRetryAttempts ?: existing.maxPageRetryAttempts,
        memoryProfile = delta.memoryProfile ?: existing.memoryProfile,
        useRgb565WhenSafe = delta.useRgb565WhenSafe ?: existing.useRgb565WhenSafe,
        diskCacheSizeMb = delta.diskCacheSizeMb ?: existing.diskCacheSizeMb,
        autoClearCacheOnLowMemory = delta.autoClearCacheOnLowMemory ?: existing.autoClearCacheOnLowMemory,
        reducedAnimations = delta.reducedAnimations ?: existing.reducedAnimations,
        staticPageRender = delta.staticPageRender ?: existing.staticPageRender,
        highContrastDisplay = delta.highContrastDisplay ?: existing.highContrastDisplay,
        einkRefreshIntervalPages = delta.einkRefreshIntervalPages ?: existing.einkRefreshIntervalPages,
        einkFlashMode = delta.einkFlashMode ?: existing.einkFlashMode,
        readerProfileName = delta.readerProfileName ?: existing.readerProfileName,
        showPageSlider = delta.showPageSlider ?: existing.showPageSlider,
        showChapterTitleInInfoBar = delta.showChapterTitleInInfoBar ?: existing.showChapterTitleInInfoBar,
        pageContrastBoost = delta.pageContrastBoost ?: existing.pageContrastBoost,
        colorTemperatureShift = delta.colorTemperatureShift ?: existing.colorTemperatureShift,
        blueLightFilterStrength = delta.blueLightFilterStrength ?: existing.blueLightFilterStrength,
        guidedViewEnabled = delta.guidedViewEnabled ?: existing.guidedViewEnabled,
        tapHoldDurationMs = delta.tapHoldDurationMs ?: existing.tapHoldDurationMs,
        preloadPrevCount = delta.preloadPrevCount ?: existing.preloadPrevCount,
        volumeButtonStepPages = delta.volumeButtonStepPages ?: existing.volumeButtonStepPages,
        gestureLeftSwipeAction = delta.gestureLeftSwipeAction ?: existing.gestureLeftSwipeAction,
        gestureRightSwipeAction = delta.gestureRightSwipeAction ?: existing.gestureRightSwipeAction,
        gestureTwoFingerTapAction = delta.gestureTwoFingerTapAction ?: existing.gestureTwoFingerTapAction,
        ocrScriptCode = delta.ocrScriptCode ?: existing.ocrScriptCode,
        autoTranslateOcr = delta.autoTranslateOcr ?: existing.autoTranslateOcr,
        exportFormat = delta.exportFormat ?: existing.exportFormat,
        exportQuality = delta.exportQuality ?: existing.exportQuality,
        customSettingValues = mergedCustom,
    )
}
