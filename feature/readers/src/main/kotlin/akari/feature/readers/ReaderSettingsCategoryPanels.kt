package akari.feature.readers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import akari.core.designsystem.SquareCornerShape
import akari.core.designsystem.SquareShape
import akari.core.media.EInkVisualMode
import akari.core.media.MangaBackgroundPreset
import akari.core.media.MangaCropMode
import akari.core.media.MangaEInkFlashMode
import akari.core.media.MangaMemoryProfile
import akari.core.media.MangaNavigationMethod
import akari.core.media.MangaOrientationLock
import akari.core.media.MangaPageLayout
import akari.core.media.MangaPageTransition
import akari.core.media.MangaReaderCategory
import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReadingMode
import akari.core.media.MangaScaleType
import akari.core.media.MangaTapAction
import akari.core.media.MangaTapZonePreset
import akari.core.media.MangaWideSplitOrder
import akari.core.media.MangaZoomStartPosition
import kotlin.math.roundToInt

typealias SettingsMutator = (
    updateGlobal: (MangaReaderSettings) -> MangaReaderSettings,
    updateOverride: (MangaReaderOverride) -> MangaReaderOverride,
) -> Unit

@Composable
internal fun ReaderSettingsCategoryContent(
    category: MangaReaderCategory,
    settings: MangaReaderSettings,
    einkInfo: EInkHardwareInfo,
    cacheSizeKb: Int,
    cacheBudgetKb: Int,
    onClearCacheNow: () -> Unit,
    onMutate: SettingsMutator,
    diskUsageBytes: Long = 0L,
    diskBudgetBytes: Long = 256L * 1024L * 1024L,
    onClearDiskCache: (() -> Unit)? = null,
    onDiskCacheMbChanged: ((Int) -> Unit)? = null,
    activeVisualMode: EInkVisualMode = EInkVisualMode.STANDARD_OLED,
    onEInkVisualModeChanged: ((EInkVisualMode) -> Unit)? = null,
) {
    when (category) {
        MangaReaderCategory.READING_MODES -> ReadingModesPanel(settings, onMutate)
        MangaReaderCategory.SCALING_SIZING -> ScalingSizingPanel(settings, onMutate)
        MangaReaderCategory.DOUBLE_PAGE -> DoublePagePanel(settings, onMutate)
        MangaReaderCategory.CROPPING_MARGINS -> CroppingMarginsPanel(settings, onMutate)
        MangaReaderCategory.TAP_ZONES -> TapZonesPanel(settings, onMutate)
        MangaReaderCategory.APPEARANCE -> AppearancePanel(settings, onMutate)
        MangaReaderCategory.DISPLAY_SYSTEM -> DisplaySystemPanel(settings, onMutate)
        MangaReaderCategory.CHAPTERS_LOADING -> ChaptersLoadingPanel(settings, onMutate)
        MangaReaderCategory.MEMORY_PERFORMANCE -> MemoryPerformancePanel(
            settings = settings,
            cacheSizeKb = cacheSizeKb,
            cacheBudgetKb = cacheBudgetKb,
            diskUsageBytes = diskUsageBytes,
            diskBudgetBytes = diskBudgetBytes,
            onClearCacheNow = onClearCacheNow,
            onClearDiskCache = onClearDiskCache,
            onDiskCacheMbChanged = onDiskCacheMbChanged,
            onMutate = onMutate,
        )
        MangaReaderCategory.EINK_ACCESSIBILITY -> EInkAccessibilityPanel(
            s = settings,
            einkInfo = einkInfo,
            activeVisualMode = activeVisualMode,
            onEInkVisualModeChanged = onEInkVisualModeChanged,
            onMutate = onMutate,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadingModesPanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    var showAdvanced by remember { mutableStateOf(false) }

    SectionLabel("Reading Mode")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MangaReadingMode.entries.forEach { mode ->
            CompactChoiceChip(
                label = mode.label,
                selected = s.readingMode == mode,
                testTag = "setting_mode_${mode.name}",
                onClick = {
                    onMutate(
                        { it.copy(readingMode = mode) },
                        { it.copy(readingMode = mode) },
                    )
                },
            )
        }
    }

    SectionLabel("Transition")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        MangaPageTransition.entries.forEach { anim ->
            CompactChoiceChip(
                label = anim.label,
                selected = s.pageTransitionAnimation == anim,
                onClick = {
                    onMutate(
                        { it.copy(pageTransitionAnimation = anim) },
                        { it.copy(pageTransitionAnimation = anim) },
                    )
                },
            )
        }
    }

    CompactSwitchRow(
        title = "Double-tap zoom",
        checked = s.doubleTapToZoom,
        info = "Quickly zoom in and out on double tap.",
        testTag = "setting_double_tap_zoom",
        onCheckedChange = { v ->
            onMutate({ it.copy(doubleTapToZoom = v) }, { it.copy(doubleTapToZoom = v) })
        },
    )
    AnimatedVisibility(visible = s.doubleTapToZoom) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CompactSliderRow(
                title = "Zoom scale",
                valueLabel = "${String.format("%.1f", s.doubleTapZoomScale)}x",
                value = s.doubleTapZoomScale,
                range = 1.5f..4.0f,
                onValueChange = { v ->
                    onMutate({ it.copy(doubleTapZoomScale = v) }, { it.copy(doubleTapZoomScale = v) })
                },
            )
            SectionLabel("Zoom start")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MangaZoomStartPosition.entries.forEach { pos ->
                    CompactChoiceChip(
                        label = pos.label,
                        selected = s.zoomStartPosition == pos,
                        onClick = {
                            onMutate({ it.copy(zoomStartPosition = pos) }, { it.copy(zoomStartPosition = pos) })
                        },
                    )
                }
            }
        }
    }

    CompactSwitchRow(
        title = "Volume keys",
        checked = s.volumeKeyNavigation,
        onCheckedChange = { v ->
            onMutate({ it.copy(volumeKeyNavigation = v) }, { it.copy(volumeKeyNavigation = v) })
        },
    )
    AnimatedVisibility(visible = s.volumeKeyNavigation) {
        CompactSwitchRow(
            title = "Invert volume keys",
            checked = s.invertVolumeKeys,
            onCheckedChange = { v ->
                onMutate({ it.copy(invertVolumeKeys = v) }, { it.copy(invertVolumeKeys = v) })
            },
        )
    }

    AdvancedAccordion(expanded = showAdvanced, onToggle = { showAdvanced = !showAdvanced }) {
        CompactSliderRow(
            title = "Preload pages",
            valueLabel = "${s.preloadCount}",
            value = s.preloadCount.toFloat(),
            range = 0f..8f,
            steps = 7,
            onValueChange = { v ->
                val count = v.roundToInt()
                onMutate({ it.copy(preloadCount = count) }, { it.copy(preloadCount = count) })
            },
        )
        CompactSliderRow(
            title = "Swipe sensitivity",
            valueLabel = "${String.format("%.1f", s.swipeSensitivity)}x",
            value = s.swipeSensitivity,
            range = 0.5f..2.0f,
            onValueChange = { v ->
                onMutate({ it.copy(swipeSensitivity = v) }, { it.copy(swipeSensitivity = v) })
            },
        )
        CompactSliderRow(
            title = "Max zoom",
            valueLabel = "${String.format("%.1f", s.maxZoomScale)}x",
            value = s.maxZoomScale,
            range = 2.0f..8.0f,
            onValueChange = { v ->
                onMutate({ it.copy(maxZoomScale = v) }, { it.copy(maxZoomScale = v) })
            },
        )
        SectionLabel("Navigation input")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MangaNavigationMethod.entries.forEach { method ->
                CompactChoiceChip(
                    label = method.label,
                    selected = s.navigationMethod == method,
                    onClick = {
                        onMutate({ it.copy(navigationMethod = method) }, { it.copy(navigationMethod = method) })
                    },
                )
            }
        }
        CompactSwitchRow(
            title = "Zoom buttons overlay",
            checked = s.showZoomControlsOverlay,
            onCheckedChange = { v ->
                onMutate({ it.copy(showZoomControlsOverlay = v) }, { it.copy(showZoomControlsOverlay = v) })
            },
        )
        CompactSwitchRow(
            title = "Zoom % badge",
            checked = s.showZoomPercentageIndicator,
            onCheckedChange = { v ->
                onMutate({ it.copy(showZoomPercentageIndicator = v) }, { it.copy(showZoomPercentageIndicator = v) })
            },
        )
        CompactSwitchRow(
            title = "Keyboard & wheel",
            checked = s.hardwareKeyboardAndWheelNav,
            onCheckedChange = { v ->
                onMutate({ it.copy(hardwareKeyboardAndWheelNav = v) }, { it.copy(hardwareKeyboardAndWheelNav = v) })
            },
        )
        CompactSwitchRow(
            title = "Long-press page sheet",
            checked = s.longTapDialogEnabled,
            onCheckedChange = { v ->
                onMutate({ it.copy(longTapDialogEnabled = v) }, { it.copy(longTapDialogEnabled = v) })
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScalingSizingPanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    SectionLabel("Page fit")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MangaScaleType.entries.forEach { scale ->
            CompactChoiceChip(
                label = scale.label,
                selected = s.scaleType == scale,
                testTag = "setting_scale_${scale.name}",
                onClick = {
                    onMutate({ it.copy(scaleType = scale) }, { it.copy(scaleType = scale) })
                },
            )
        }
    }

    CompactSliderRow(
        title = "Side padding",
        valueLabel = "${s.webtoonHorizontalPaddingDp} dp",
        value = s.webtoonHorizontalPaddingDp.toFloat(),
        range = 0f..48f,
        onValueChange = { v ->
            val dp = v.roundToInt()
            onMutate({ it.copy(webtoonHorizontalPaddingDp = dp) }, { it.copy(webtoonHorizontalPaddingDp = dp) })
        },
    )

    if (s.readingMode == MangaReadingMode.CONTINUOUS_GAPPED || s.readingMode == MangaReadingMode.WATERFALL) {
        CompactSliderRow(
            title = "Page gap",
            valueLabel = "${s.webtoonVerticalGapDp} dp",
            value = s.webtoonVerticalGapDp.toFloat(),
            range = 0f..48f,
            onValueChange = { v ->
                val dp = v.roundToInt()
                onMutate({ it.copy(webtoonVerticalGapDp = dp) }, { it.copy(webtoonVerticalGapDp = dp) })
            },
        )
    }

    CompactSwitchRow(
        title = "Split wide pages",
        checked = s.splitWidePages,
        info = "Divides 2-page wide spreads into single pages.",
        testTag = "setting_split_wide",
        onCheckedChange = { v ->
            onMutate({ it.copy(splitWidePages = v) }, { it.copy(splitWidePages = v) })
        },
    )
    AnimatedVisibility(visible = s.splitWidePages) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MangaWideSplitOrder.entries.forEach { order ->
                CompactChoiceChip(
                    label = order.label,
                    selected = s.widePageSplitOrder == order,
                    onClick = {
                        onMutate({ it.copy(widePageSplitOrder = order) }, { it.copy(widePageSplitOrder = order) })
                    },
                )
            }
        }
    }

    CompactSwitchRow(
        title = "Slice tall images",
        checked = s.sliceTallImages,
        info = "Splits tall webtoon strips to avoid texture limits.",
        onCheckedChange = { v ->
            onMutate({ it.copy(sliceTallImages = v) }, { it.copy(sliceTallImages = v) })
        },
    )
    AnimatedVisibility(visible = s.sliceTallImages) {
        CompactSliderRow(
            title = "Slice height",
            valueLabel = "${s.tallImageSliceHeightPx} px",
            value = s.tallImageSliceHeightPx.toFloat(),
            range = 1600f..4096f,
            onValueChange = { v ->
                val px = (v / 100f).roundToInt() * 100
                onMutate({ it.copy(tallImageSliceHeightPx = px) }, { it.copy(tallImageSliceHeightPx = px) })
            },
        )
    }
}

@Composable
private fun DoublePagePanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    SectionLabel("Spread layout")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MangaPageLayout.entries.forEach { layout ->
            CompactChoiceChip(
                label = layout.label,
                selected = s.pageLayout == layout,
                testTag = "setting_layout_${layout.name}",
                onClick = {
                    onMutate({ it.copy(pageLayout = layout) }, { it.copy(pageLayout = layout) })
                },
            )
        }
    }

    CompactSwitchRow(
        title = "Invert spreads",
        checked = s.invertDoublePages,
        info = "Swap left and right order within each double-page pair.",
        onCheckedChange = { v ->
            onMutate({ it.copy(invertDoublePages = v) }, { it.copy(invertDoublePages = v) })
        },
    )
    CompactSwitchRow(
        title = "Shift cover page",
        checked = s.shiftDoublePageOffset,
        info = "Display page 1 alone before pairing subsequent pages.",
        onCheckedChange = { v ->
            onMutate({ it.copy(shiftDoublePageOffset = v) }, { it.copy(shiftDoublePageOffset = v) })
        },
    )
    CompactSwitchRow(
        title = "Isolate chapter boundaries",
        checked = s.isolateChapterBoundaryPages,
        info = "Prevent pairing pages from different chapters.",
        onCheckedChange = { v ->
            onMutate({ it.copy(isolateChapterBoundaryPages = v) }, { it.copy(isolateChapterBoundaryPages = v) })
        },
    )
}

@Composable
private fun CroppingMarginsPanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    SectionLabel("Crop mode")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        MangaCropMode.entries.forEach { mode ->
            CompactChoiceChip(
                label = mode.label,
                selected = s.cropMode == mode,
                testTag = "setting_crop_${mode.name}",
                onClick = {
                    val auto = mode != MangaCropMode.NONE
                    onMutate(
                        { it.copy(cropMode = mode, autoCropBorders = auto) },
                        { it.copy(cropMode = mode, autoCropBorders = auto) },
                    )
                },
            )
        }
    }

    AnimatedVisibility(visible = s.cropMode == MangaCropMode.MANUAL) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CompactSliderRow(
                title = "Left",
                valueLabel = "${(s.manualCropLeftPct * 100).roundToInt()}%",
                value = s.manualCropLeftPct,
                range = 0f..0.25f,
                onValueChange = { v ->
                    onMutate({ it.copy(manualCropLeftPct = v) }, { it.copy(manualCropLeftPct = v) })
                },
            )
            CompactSliderRow(
                title = "Top",
                valueLabel = "${(s.manualCropTopPct * 100).roundToInt()}%",
                value = s.manualCropTopPct,
                range = 0f..0.25f,
                onValueChange = { v ->
                    onMutate({ it.copy(manualCropTopPct = v) }, { it.copy(manualCropTopPct = v) })
                },
            )
            CompactSliderRow(
                title = "Right",
                valueLabel = "${(s.manualCropRightPct * 100).roundToInt()}%",
                value = s.manualCropRightPct,
                range = 0f..0.25f,
                onValueChange = { v ->
                    onMutate({ it.copy(manualCropRightPct = v) }, { it.copy(manualCropRightPct = v) })
                },
            )
            CompactSliderRow(
                title = "Bottom",
                valueLabel = "${(s.manualCropBottomPct * 100).roundToInt()}%",
                value = s.manualCropBottomPct,
                range = 0f..0.25f,
                onValueChange = { v ->
                    onMutate({ it.copy(manualCropBottomPct = v) }, { it.copy(manualCropBottomPct = v) })
                },
            )
        }
    }

    CompactSliderRow(
        title = "Page margin",
        valueLabel = "${s.pageMarginDp} dp",
        value = s.pageMarginDp.toFloat(),
        range = 0f..32f,
        onValueChange = { v ->
            val dp = v.roundToInt()
            onMutate({ it.copy(pageMarginDp = dp) }, { it.copy(pageMarginDp = dp) })
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TapZonesPanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    SectionLabel("Tap preset")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MangaTapZonePreset.entries.forEach { preset ->
            CompactChoiceChip(
                label = preset.label,
                selected = s.tapZonePreset == preset,
                testTag = "setting_tap_${preset.name}",
                onClick = {
                    val grid = MangaReaderSettings.defaultGridForPreset(preset)
                    onMutate(
                        { it.copy(tapZonePreset = preset, customTapZones = grid) },
                        { it.copy(tapZonePreset = preset, customTapZones = grid) },
                    )
                },
            )
        }
    }

    if (s.tapZonePreset != MangaTapZonePreset.DISABLED) {
        SectionLabel("3x3 zone map (tap cell to cycle)")
        val grid = if (s.customTapZones.size == 9) {
            s.customTapZones
        } else {
            MangaReaderSettings.defaultGridForPreset(s.tapZonePreset)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (c in 0..2) {
                        val effectiveRow = if (s.invertTapZoneVertical) 2 - r else r
                        val effectiveCol = if (s.invertTapZoneHorizontal) 2 - c else c
                        val idx = effectiveRow * 3 + effectiveCol
                        val action = grid[idx]
                        val bgColor = when (action) {
                            MangaTapAction.NEXT_PAGE -> MaterialTheme.colorScheme.primaryContainer
                            MangaTapAction.PREV_PAGE -> MaterialTheme.colorScheme.secondaryContainer
                            MangaTapAction.TOGGLE_MENU -> MaterialTheme.colorScheme.tertiaryContainer
                            MangaTapAction.ZOOM -> MaterialTheme.colorScheme.surfaceContainerHighest
                            MangaTapAction.OPEN_SETTINGS -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            MangaTapAction.NONE -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(SquareShape)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), SquareShape)
                                .background(bgColor)
                                .clickable {
                                    val all = MangaTapAction.entries
                                    val nextAction = all[(all.indexOf(action) + 1) % all.size]
                                    val updated = grid.toMutableList().apply { set(idx, nextAction) }
                                    onMutate(
                                        { it.copy(customTapZones = updated) },
                                        { it.copy(customTapZones = updated) },
                                    )
                                }
                                .testTag("tap_cell_${r}_$c"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = action.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        CompactSwitchRow(
            title = "Invert horizontal",
            checked = s.invertTapZoneHorizontal,
            onCheckedChange = { v ->
                onMutate({ it.copy(invertTapZoneHorizontal = v) }, { it.copy(invertTapZoneHorizontal = v) })
            },
        )
        CompactSwitchRow(
            title = "Invert vertical",
            checked = s.invertTapZoneVertical,
            onCheckedChange = { v ->
                onMutate({ it.copy(invertTapZoneVertical = v) }, { it.copy(invertTapZoneVertical = v) })
            },
        )
        CompactSwitchRow(
            title = "Show zone hints",
            checked = s.showTapZoneOverlayHints,
            onCheckedChange = { v ->
                onMutate({ it.copy(showTapZoneOverlayHints = v) }, { it.copy(showTapZoneOverlayHints = v) })
            },
        )
    }
}

@Composable
private fun AppearancePanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    SectionLabel("Background")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        MangaBackgroundPreset.entries.forEach { preset ->
            val swatch = when (preset) {
                MangaBackgroundPreset.BLACK -> Color(0xFF000000)
                MangaBackgroundPreset.DARK_GRAY -> Color(0xFF1F222A)
                MangaBackgroundPreset.WHITE -> Color(0xFFFAFAFA)
                MangaBackgroundPreset.WARM_SEPIA -> Color(0xFFF3EAD8)
                MangaBackgroundPreset.SYSTEM_DYNAMIC -> MaterialTheme.colorScheme.surface
            }
            val selected = s.backgroundPreset == preset
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(SquareShape)
                    .border(
                        width = 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        shape = SquareShape,
                    )
                    .clickable {
                        onMutate({ it.copy(backgroundPreset = preset) }, { it.copy(backgroundPreset = preset) })
                    }
                    .padding(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(SquareCornerShape(1.dp))
                        .background(swatch)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = SquareCornerShape(1.dp),
                        ),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }
    }

    CompactSwitchRow(
        title = "Night dim",
        checked = s.nightDimmingEnabled,
        info = "Applies an in-app dimming scrim without altering system brightness.",
        testTag = "setting_night_dim",
        onCheckedChange = { v ->
            onMutate({ it.copy(nightDimmingEnabled = v) }, { it.copy(nightDimmingEnabled = v) })
        },
    )
    AnimatedVisibility(visible = s.nightDimmingEnabled) {
        CompactSliderRow(
            title = "Dim strength",
            valueLabel = "${(s.nightDimmingStrength * 100).roundToInt()}%",
            value = s.nightDimmingStrength,
            range = 0.05f..0.85f,
            onValueChange = { v ->
                onMutate({ it.copy(nightDimmingStrength = v) }, { it.copy(nightDimmingStrength = v) })
            },
        )
    }

    CompactSwitchRow(
        title = "Custom brightness",
        checked = s.customBrightnessEnabled,
        onCheckedChange = { v ->
            onMutate({ it.copy(customBrightnessEnabled = v) }, { it.copy(customBrightnessEnabled = v) })
        },
    )
    AnimatedVisibility(visible = s.customBrightnessEnabled) {
        CompactSliderRow(
            title = "Level",
            valueLabel = "${(s.customBrightnessLevel * 100).roundToInt()}%",
            value = s.customBrightnessLevel,
            range = 0.05f..1.0f,
            onValueChange = { v ->
                onMutate({ it.copy(customBrightnessLevel = v) }, { it.copy(customBrightnessLevel = v) })
            },
        )
    }

    CompactSwitchRow(
        title = "Grayscale",
        checked = s.grayscaleFilter,
        onCheckedChange = { v ->
            onMutate({ it.copy(grayscaleFilter = v) }, { it.copy(grayscaleFilter = v) })
        },
    )
    CompactSwitchRow(
        title = "Invert colors",
        checked = s.invertPageColors,
        onCheckedChange = { v ->
            onMutate({ it.copy(invertPageColors = v) }, { it.copy(invertPageColors = v) })
        },
    )
}

@Composable
private fun DisplaySystemPanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    SectionLabel("Orientation")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        MangaOrientationLock.entries.forEach { lock ->
            CompactChoiceChip(
                label = lock.label,
                selected = s.orientationLock == lock,
                onClick = {
                    onMutate({ it.copy(orientationLock = lock) }, { it.copy(orientationLock = lock) })
                },
            )
        }
    }

    CompactSwitchRow(
        title = "Fullscreen",
        checked = s.fullscreenMode,
        onCheckedChange = { v ->
            onMutate({ it.copy(fullscreenMode = v) }, { it.copy(fullscreenMode = v) })
        },
    )
    CompactSwitchRow(
        title = "Use cutout area",
        checked = s.drawInDisplayCutout,
        onCheckedChange = { v ->
            onMutate({ it.copy(drawInDisplayCutout = v) }, { it.copy(drawInDisplayCutout = v) })
        },
    )
    CompactSwitchRow(
        title = "Keep screen on",
        checked = s.keepScreenOn,
        onCheckedChange = { v ->
            onMutate({ it.copy(keepScreenOn = v) }, { it.copy(keepScreenOn = v) })
        },
    )
    CompactSwitchRow(
        title = "Page info bar",
        checked = s.showPageInfoBar,
        onCheckedChange = { v ->
            onMutate({ it.copy(showPageInfoBar = v) }, { it.copy(showPageInfoBar = v) })
        },
    )
    AnimatedVisibility(visible = s.showPageInfoBar) {
        Column {
            CompactSliderRow(
                title = "Info bar opacity",
                valueLabel = "${(s.pageInfoBarTransparency * 100).roundToInt()}%",
                value = s.pageInfoBarTransparency,
                range = 0.15f..1.0f,
                onValueChange = { v ->
                    onMutate({ it.copy(pageInfoBarTransparency = v) }, { it.copy(pageInfoBarTransparency = v) })
                },
            )
            CompactSwitchRow(
                title = "Show clock",
                checked = s.showClockInInfoBar,
                onCheckedChange = { v ->
                    onMutate({ it.copy(showClockInInfoBar = v) }, { it.copy(showClockInInfoBar = v) })
                },
            )
            CompactSwitchRow(
                title = "Show battery",
                checked = s.showBatteryInInfoBar,
                onCheckedChange = { v ->
                    onMutate({ it.copy(showBatteryInInfoBar = v) }, { it.copy(showBatteryInInfoBar = v) })
                },
            )
        }
    }
}

@Composable
private fun ChaptersLoadingPanel(
    s: MangaReaderSettings,
    onMutate: SettingsMutator,
) {
    CompactSwitchRow(
        title = "Seamless chapters",
        checked = s.seamlessChapterTransition,
        info = "Continue directly to the next chapter at chapter end.",
        onCheckedChange = { v ->
            onMutate({ it.copy(seamlessChapterTransition = v) }, { it.copy(seamlessChapterTransition = v) })
        },
    )
    CompactSwitchRow(
        title = "Confirm transition",
        checked = s.chapterTransitionPrompt,
        onCheckedChange = { v ->
            onMutate({ it.copy(chapterTransitionPrompt = v) }, { it.copy(chapterTransitionPrompt = v) })
        },
    )
    CompactSwitchRow(
        title = "Skip read chapters",
        checked = s.skipReadChapters,
        onCheckedChange = { v ->
            onMutate({ it.copy(skipReadChapters = v) }, { it.copy(skipReadChapters = v) })
        },
    )
    CompactSwitchRow(
        title = "Skip filtered chapters",
        checked = s.skipFilteredChapters,
        onCheckedChange = { v ->
            onMutate({ it.copy(skipFilteredChapters = v) }, { it.copy(skipFilteredChapters = v) })
        },
    )
    CompactSwitchRow(
        title = "Skip duplicates",
        checked = s.skipDuplicateChapters,
        onCheckedChange = { v ->
            onMutate({ it.copy(skipDuplicateChapters = v) }, { it.copy(skipDuplicateChapters = v) })
        },
    )
    CompactSwitchRow(
        title = "Auto-retry failed pages",
        checked = s.autoRetryFailedPages,
        onCheckedChange = { v ->
            onMutate({ it.copy(autoRetryFailedPages = v) }, { it.copy(autoRetryFailedPages = v) })
        },
    )
    AnimatedVisibility(visible = s.autoRetryFailedPages) {
        CompactSliderRow(
            title = "Max retries",
            valueLabel = "${s.maxPageRetryAttempts}",
            value = s.maxPageRetryAttempts.toFloat(),
            range = 0f..5f,
            steps = 4,
            onValueChange = { v ->
                val retries = v.roundToInt()
                onMutate({ it.copy(maxPageRetryAttempts = retries) }, { it.copy(maxPageRetryAttempts = retries) })
            },
        )
    }
}

@Composable
private fun MemoryPerformancePanel(
    settings: MangaReaderSettings,
    cacheSizeKb: Int,
    cacheBudgetKb: Int,
    diskUsageBytes: Long,
    diskBudgetBytes: Long,
    onClearCacheNow: () -> Unit,
    onClearDiskCache: (() -> Unit)?,
    onDiskCacheMbChanged: ((Int) -> Unit)?,
    onMutate: SettingsMutator,
) {
    SectionLabel("Memory profile")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        MangaMemoryProfile.entries.forEach { profile ->
            CompactChoiceChip(
                label = profile.label,
                selected = settings.memoryProfile == profile,
                testTag = "setting_mem_${profile.name}",
                onClick = {
                    onMutate({ it.copy(memoryProfile = profile) }, { it.copy(memoryProfile = profile) })
                },
            )
        }
    }

    CompactSwitchRow(
        title = "RGB_565 decode",
        checked = settings.useRgb565WhenSafe,
        info = "Cuts memory in half for opaque pages without alpha channels.",
        onCheckedChange = { v ->
            onMutate({ it.copy(useRgb565WhenSafe = v) }, { it.copy(useRgb565WhenSafe = v) })
        },
    )
    CompactSwitchRow(
        title = "Trim on low RAM",
        checked = settings.autoClearCacheOnLowMemory,
        onCheckedChange = { v ->
            onMutate({ it.copy(autoClearCacheOnLowMemory = v) }, { it.copy(autoClearCacheOnLowMemory = v) })
        },
    )
    SectionLabel("Disk cache limit")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        listOf(128, 256, 512, 1024).forEach { presetMb ->
            CompactChoiceChip(
                label = "$presetMb MB",
                selected = settings.diskCacheSizeMb == presetMb,
                testTag = "setting_disk_cache_$presetMb",
                onClick = {
                    onMutate({ it.copy(diskCacheSizeMb = presetMb) }, { it.copy(diskCacheSizeMb = presetMb) })
                    onDiskCacheMbChanged?.invoke(presetMb)
                },
            )
        }
    }
    CompactSliderRow(
        title = "Custom disk cache",
        valueLabel = "${settings.diskCacheSizeMb} MB",
        value = settings.diskCacheSizeMb.toFloat(),
        range = 64f..1024f,
        onValueChange = { v ->
            val mb = (v / 32f).roundToInt() * 32
            onMutate({ it.copy(diskCacheSizeMb = mb) }, { it.copy(diskCacheSizeMb = mb) })
            onDiskCacheMbChanged?.invoke(mb)
        },
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Page cache: ${cacheSizeKb / 1024} / ${cacheBudgetKb / 1024} MB",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = SquareShape,
            modifier = Modifier
                .clip(SquareShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                .clickable(onClick = onClearCacheNow)
                .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
            Text(
                text = "Trim cache",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
    val usedMb = diskUsageBytes / (1024.0 * 1024.0)
    val budgetMb = (diskBudgetBytes / (1024L * 1024L)).coerceAtLeast(1L)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Disk usage: ${String.format("%.1f", usedMb)} / $budgetMb MB",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (onClearDiskCache != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = SquareShape,
                modifier = Modifier
                    .clip(SquareShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                    .clickable(onClick = onClearDiskCache)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("clear_disk_cache_btn"),
            ) {
                Text(
                    text = "Clear Disk",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}

@Composable
private fun EInkAccessibilityPanel(
    s: MangaReaderSettings,
    einkInfo: EInkHardwareInfo,
    activeVisualMode: EInkVisualMode,
    onEInkVisualModeChanged: ((EInkVisualMode) -> Unit)?,
    onMutate: SettingsMutator,
) {
    SectionLabel("Visual theme mode")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        EInkVisualMode.entries.forEach { mode ->
            CompactChoiceChip(
                label = mode.label,
                selected = activeVisualMode == mode,
                testTag = "setting_eink_visual_${mode.name}",
                onClick = {
                    val autoHighContrast = mode == EInkVisualMode.HIGH_CONTRAST
                    val autoGrayscale = mode == EInkVisualMode.GRAYSCALE
                    onMutate(
                        {
                            it.copy(
                                highContrastDisplay = if (autoHighContrast) true else it.highContrastDisplay,
                                grayscaleFilter = if (autoGrayscale) true else it.grayscaleFilter,
                            )
                        },
                        {
                            it.copy(
                                highContrastDisplay = if (autoHighContrast) true else it.highContrastDisplay,
                                grayscaleFilter = if (autoGrayscale) true else it.grayscaleFilter,
                            )
                        },
                    )
                    onEInkVisualModeChanged?.invoke(mode)
                },
            )
        }
    }

    CompactSwitchRow(
        title = "Reduced animations",
        checked = s.reducedAnimations,
        onCheckedChange = { v ->
            onMutate({ it.copy(reducedAnimations = v) }, { it.copy(reducedAnimations = v) })
        },
    )
    CompactSwitchRow(
        title = "Static page render",
        checked = s.staticPageRender,
        onCheckedChange = { v ->
            onMutate({ it.copy(staticPageRender = v) }, { it.copy(staticPageRender = v) })
        },
    )
    CompactSwitchRow(
        title = "High contrast",
        checked = s.highContrastDisplay,
        onCheckedChange = { v ->
            onMutate({ it.copy(highContrastDisplay = v) }, { it.copy(highContrastDisplay = v) })
        },
    )

    HorizontalDivider(
        modifier = Modifier.padding(vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
    )

    if (!einkInfo.isEInkDisplay) {
        Text(
            text = "E-Ink display not detected",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("eink_not_detected_notice"),
        )
    } else {
        SectionLabel("E-Ink hardware")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MangaEInkFlashMode.entries.forEach { flash ->
                CompactChoiceChip(
                    label = flash.label,
                    selected = s.einkFlashMode == flash,
                    onClick = {
                        onMutate({ it.copy(einkFlashMode = flash) }, { it.copy(einkFlashMode = flash) })
                    },
                )
            }
        }
        CompactSliderRow(
            title = "Refresh interval",
            valueLabel = "${s.einkRefreshIntervalPages} pages",
            value = s.einkRefreshIntervalPages.toFloat(),
            range = 1f..20f,
            onValueChange = { v ->
                val p = v.roundToInt()
                onMutate({ it.copy(einkRefreshIntervalPages = p) }, { it.copy(einkRefreshIntervalPages = p) })
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp, bottom = 1.dp),
    )
}

@Composable
private fun CompactChoiceChip(
    label: String,
    selected: Boolean,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = SquareShape,
        modifier = (if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .height(28.dp)
            .clip(SquareShape)
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                shape = SquareShape,
            )
            .clickable(onClick = onClick),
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
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactSwitchRow(
    title: String,
    checked: Boolean,
    info: String? = null,
    testTag: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    var showInfo by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clickable { onCheckedChange(!checked) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (info != null) {
                    IconButton(
                        onClick = { showInfo = !showInfo },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Info: $title",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = (if (testTag != null) Modifier.testTag(testTag) else Modifier).scale(0.78f),
            )
        }
        AnimatedVisibility(visible = showInfo && info != null) {
            Text(
                text = info.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun CompactSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Normal,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            modifier = Modifier.height(26.dp),
        )
    }
}

@Composable
private fun AdvancedAccordion(
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 3.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Advanced",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Collapse Advanced" else "Expand Advanced",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                content()
            }
        }
    }
}
