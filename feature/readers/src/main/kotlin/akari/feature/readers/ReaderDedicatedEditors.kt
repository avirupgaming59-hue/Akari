package akari.feature.readers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import akari.core.media.MangaBackgroundPreset
import akari.core.media.MangaCropMode
import akari.core.media.MangaPageLayout
import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReadingMode
import akari.core.media.MangaTapAction
import akari.core.media.MangaTapZonePreset
import akari.core.media.MangaWideSplitOrder
import akari.core.media.MangaZoomStartPosition
import akari.core.media.catalog.MangaReader19CategoryCatalog
import akari.core.media.catalog.ReaderDedicatedEditorType
import akari.core.media.catalog.ReaderDrawerCategory
import akari.core.media.catalog.ReaderSettingStateAdapter
import kotlin.math.roundToInt

/**
 * Interactive Dedicated Visual Setting Editors with live preview, Apply, Cancel, and Reset actions.
 */
@Composable
internal fun ReaderDedicatedEditorSheet(
    editorType: ReaderDedicatedEditorType,
    initialSettings: MangaReaderSettings,
    onApply: (MangaReaderSettings, MangaReaderOverride?) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember(editorType, initialSettings) { mutableStateOf(initialSettings) }

    BackHandler { onCancel() }

    Surface(
        color = ReaderMonochromePalette.PaperWhite,
        contentColor = ReaderMonochromePalette.InkBlack,
        shape = ReaderMonochromePalette.CornerSharp,
        modifier = modifier
            .fillMaxSize()
            .testTag("dedicated_editor_${editorType.name}"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Editor Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ReaderMonochromePalette.CardSurface)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onCancel, modifier = Modifier.testTag("editor_cancel_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Cancel editor",
                            tint = ReaderMonochromePalette.InkBlack,
                        )
                    }
                    Column {
                        Text(
                            text = editorType.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ReaderMonochromePalette.InkBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Adjust visually then tap Apply",
                            style = MaterialTheme.typography.labelSmall,
                            color = ReaderMonochromePalette.InkMuted,
                        )
                    }
                }
                IconButton(
                    onClick = {
                        draft = resetDraftForEditor(editorType, draft)
                    },
                    modifier = Modifier.testTag("editor_reset_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = "Reset editor",
                        tint = ReaderMonochromePalette.InkBlack,
                    )
                }
            }
            HorizontalDivider(color = ReaderMonochromePalette.StrongBorder, thickness = 1.dp)

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (editorType) {
                    ReaderDedicatedEditorType.TAP_ZONE_GRID -> TapZoneGridEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.GESTURE_MAP -> GestureMappingEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.IMAGE_PROCESSING -> ImageProcessingEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.CROP_MARGIN -> CropMarginEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.DOUBLE_PAGE -> DoublePageSpreadEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.GUIDED_VIEW -> GuidedViewEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.THEME_EDITOR -> ThemeProfileEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.DOWNLOAD_RULES -> DownloadRulesEditorBody(draft) { draft = it }
                    ReaderDedicatedEditorType.OCR_PIPELINE -> OcrPipelineEditorBody(draft) { draft = it }
                }
            }

            HorizontalDivider(color = ReaderMonochromePalette.StrongBorder, thickness = 1.dp)
            // Bottom Action Bar: Cancel | Apply
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ReaderMonochromePalette.CardSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = ReaderMonochromePalette.CornerSharp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReaderMonochromePalette.StrongBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ReaderMonochromePalette.InkBlack),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("editor_cancel_btn"),
                ) {
                    Text("Cancel", fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = {
                        onApply(draft.normalized(), buildOverrideFromDiff(initialSettings, draft.normalized()))
                    },
                    shape = ReaderMonochromePalette.CornerSharp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ReaderMonochromePalette.InkBlack,
                        contentColor = ReaderMonochromePalette.PaperWhite,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("editor_apply_btn"),
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TapZoneGridEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("Preset Layout")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MangaTapZonePreset.entries.forEach { preset ->
            MonoChoiceChip(
                label = preset.label,
                selected = s.tapZonePreset == preset,
                testTag = "editor_tap_preset_${preset.name}",
                onClick = {
                    val grid = MangaReaderSettings.defaultGridForPreset(preset)
                    onChange(s.copy(tapZonePreset = preset, customTapZones = grid))
                },
            )
        }
    }

    EditorSectionHeader("Interactive 3x3 Tap Grid (Tap cell to cycle action)")
    val grid = if (s.customTapZones.size == 9) s.customTapZones else MangaReaderSettings.defaultGridForPreset(s.tapZonePreset)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (r in 0..2) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0..2) {
                    val effR = if (s.invertTapZoneVertical) 2 - r else r
                    val effC = if (s.invertTapZoneHorizontal) 2 - c else c
                    val idx = effR * 3 + effC
                    val action = grid[idx]
                    val isDarkCell = action == MangaTapAction.NEXT_PAGE || action == MangaTapAction.OPEN_SETTINGS
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
                            .background(if (isDarkCell) ReaderMonochromePalette.InkBlack else ReaderMonochromePalette.CardSurface)
                            .clickable {
                                val all = MangaTapAction.entries
                                val nextAction = all[(all.indexOf(action) + 1) % all.size]
                                val updated = grid.toMutableList().apply { set(idx, nextAction) }
                                onChange(s.copy(customTapZones = updated))
                            }
                            .testTag("editor_grid_cell_${r}_$c"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = action.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkCell) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
                            )
                            Text(
                                text = "(${r + 1},${c + 1})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDarkCell) ReaderMonochromePalette.ElevatedSurface else ReaderMonochromePalette.InkMuted,
                            )
                        }
                    }
                }
            }
        }
    }

    MonoToggleRow("Invert Horizontal Tap Columns", s.invertTapZoneHorizontal) {
        onChange(s.copy(invertTapZoneHorizontal = it))
    }
    MonoToggleRow("Invert Vertical Tap Rows", s.invertTapZoneVertical) {
        onChange(s.copy(invertTapZoneVertical = it))
    }
    MonoToggleRow("Show 3x3 Zone Hints Over Pages", s.showTapZoneOverlayHints) {
        onChange(s.copy(showTapZoneOverlayHints = it))
    }
}

@Composable
private fun GestureMappingEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("Swipe Left Action")
    MonoChoiceRow(
        options = listOf("Next Page", "Prev Page", "Toggle Menu", "Open OCR", "None"),
        selected = s.gestureLeftSwipeAction,
        onSelect = { onChange(s.copy(gestureLeftSwipeAction = it)) },
    )
    EditorSectionHeader("Swipe Right Action")
    MonoChoiceRow(
        options = listOf("Prev Page", "Next Page", "Toggle Menu", "Open Settings", "None"),
        selected = s.gestureRightSwipeAction,
        onSelect = { onChange(s.copy(gestureRightSwipeAction = it)) },
    )
    EditorSectionHeader("Two-Finger Tap Action")
    MonoChoiceRow(
        options = listOf("Toggle Menu", "Reset Zoom", "Open OCR", "Bookmark", "None"),
        selected = s.gestureTwoFingerTapAction,
        onSelect = { onChange(s.copy(gestureTwoFingerTapAction = it)) },
    )
    MonoSliderRow(
        label = "Swipe Sensitivity",
        valueText = "${String.format("%.1f", s.swipeSensitivity)}x",
        value = s.swipeSensitivity,
        range = 0.5f..2.0f,
        onChange = { onChange(s.copy(swipeSensitivity = it)) },
    )
    MonoSliderRow(
        label = "Long-Press Hold Delay",
        valueText = "${s.tapHoldDurationMs} ms",
        value = s.tapHoldDurationMs.toFloat(),
        range = 250f..1000f,
        onChange = { onChange(s.copy(tapHoldDurationMs = (it / 50f).roundToInt() * 50)) },
    )
    MonoToggleRow("Long-Press Page Action Sheet", s.longTapDialogEnabled) {
        onChange(s.copy(longTapDialogEnabled = it))
    }
}

@Composable
private fun ImageProcessingEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("Live Color Matrix Preview")
    val previewBaseBg = if (s.invertPageColors) Color(0xFF1A1A1A) else Color(0xFFFFFFFF)
    val previewInk = if (s.invertPageColors) Color(0xFFEDEDED) else Color(0xFF111111)
    val warmTintAlpha = (s.blueLightFilterStrength * 0.45f).coerceIn(0f, 0.35f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
            .background(previewBaseBg)
            .padding(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "PREVIEW · Contrast ${String.format("%.2f", s.pageContrastBoost)}x · Temp ${String.format("%.1f", s.colorTemperatureShift)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = previewInk,
            )
            Text(
                text = "Grayscale: ${if (s.grayscaleFilter) "ON" else "OFF"} · Invert: ${if (s.invertPageColors) "ON" else "OFF"} · HighContrast: ${if (s.highContrastDisplay) "ON" else "OFF"}",
                style = MaterialTheme.typography.bodySmall,
                color = previewInk.copy(alpha = 0.85f),
            )
        }
        if (s.nightDimmingEnabled && s.nightDimmingStrength > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = s.nightDimmingStrength)))
        }
        if (warmTintAlpha > 0.01f) {
            Box(Modifier.fillMaxSize().background(Color(0xFFFFA726).copy(alpha = warmTintAlpha)))
        }
    }

    MonoToggleRow("Grayscale Monochrome Filter", s.grayscaleFilter) { onChange(s.copy(grayscaleFilter = it)) }
    MonoToggleRow("Invert Page Colors", s.invertPageColors) { onChange(s.copy(invertPageColors = it)) }
    MonoToggleRow("High Contrast Ink Boost", s.highContrastDisplay) { onChange(s.copy(highContrastDisplay = it)) }
    MonoSliderRow(
        label = "Contrast Boost",
        valueText = "${String.format("%.2f", s.pageContrastBoost)}x",
        value = s.pageContrastBoost,
        range = 0.8f..1.6f,
        onChange = { onChange(s.copy(pageContrastBoost = it)) },
    )
    MonoSliderRow(
        label = "Color Temperature (Cool <-> Warm)",
        valueText = String.format("%.1f", s.colorTemperatureShift),
        value = s.colorTemperatureShift,
        range = -1.0f..1.0f,
        onChange = { onChange(s.copy(colorTemperatureShift = it)) },
    )
    MonoSliderRow(
        label = "Blue Light Amber Comfort Filter",
        valueText = "${(s.blueLightFilterStrength * 100).roundToInt()}%",
        value = s.blueLightFilterStrength,
        range = 0f..0.6f,
        onChange = { onChange(s.copy(blueLightFilterStrength = it)) },
    )
    MonoToggleRow("Night Dimming Scrim", s.nightDimmingEnabled) { onChange(s.copy(nightDimmingEnabled = it)) }
    if (s.nightDimmingEnabled) {
        MonoSliderRow(
            label = "Night Dimming Strength",
            valueText = "${(s.nightDimmingStrength * 100).roundToInt()}%",
            value = s.nightDimmingStrength,
            range = 0.05f..0.85f,
            onChange = { onChange(s.copy(nightDimmingStrength = it)) },
        )
    }
}

@Composable
private fun CropMarginEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("Non-Destructive Crop Mode")
    MonoChoiceRow(
        options = MangaCropMode.entries.map { it.label },
        selected = s.cropMode.label,
        onSelect = { chosen ->
            val mode = MangaCropMode.entries.first { it.label == chosen }
            onChange(s.copy(cropMode = mode, autoCropBorders = mode != MangaCropMode.NONE))
        },
    )

    // Live Visual Crop Preview Box
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
            .background(ReaderMonochromePalette.CardSurface)
            .padding(s.pageMarginDp.coerceAtMost(24).dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val leftPx = if (s.cropMode == MangaCropMode.MANUAL) size.width * s.manualCropLeftPct else if (s.cropMode != MangaCropMode.NONE) size.width * 0.06f else 0f
            val topPx = if (s.cropMode == MangaCropMode.MANUAL) size.height * s.manualCropTopPct else if (s.cropMode != MangaCropMode.NONE) size.height * 0.06f else 0f
            val rightPx = if (s.cropMode == MangaCropMode.MANUAL) size.width * s.manualCropRightPct else if (s.cropMode != MangaCropMode.NONE) size.width * 0.06f else 0f
            val bottomPx = if (s.cropMode == MangaCropMode.MANUAL) size.height * s.manualCropBottomPct else if (s.cropMode != MangaCropMode.NONE) size.height * 0.06f else 0f
            drawRect(color = Color.LightGray.copy(alpha = 0.4f))
            val cropW = (size.width - leftPx - rightPx).coerceAtLeast(12f)
            val cropH = (size.height - topPx - bottomPx).coerceAtLeast(12f)
            drawRect(
                color = Color(0xFF111111),
                topLeft = Offset(leftPx, topPx),
                size = Size(cropW, cropH),
                style = Stroke(width = 4f),
            )
        }
        Text(
            text = "Visible Area (${s.cropMode.label}) · Margin ${s.pageMarginDp}dp",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = ReaderMonochromePalette.InkBlack,
        )
    }

    if (s.cropMode == MangaCropMode.MANUAL) {
        MonoSliderRow("Left Crop", "${(s.manualCropLeftPct * 100).roundToInt()}%", s.manualCropLeftPct, 0f..0.25f) {
            onChange(s.copy(manualCropLeftPct = it))
        }
        MonoSliderRow("Top Crop", "${(s.manualCropTopPct * 100).roundToInt()}%", s.manualCropTopPct, 0f..0.25f) {
            onChange(s.copy(manualCropTopPct = it))
        }
        MonoSliderRow("Right Crop", "${(s.manualCropRightPct * 100).roundToInt()}%", s.manualCropRightPct, 0f..0.25f) {
            onChange(s.copy(manualCropRightPct = it))
        }
        MonoSliderRow("Bottom Crop", "${(s.manualCropBottomPct * 100).roundToInt()}%", s.manualCropBottomPct, 0f..0.25f) {
            onChange(s.copy(manualCropBottomPct = it))
        }
    }
    MonoSliderRow("Outer Page Margin", "${s.pageMarginDp} dp", s.pageMarginDp.toFloat(), 0f..32f) {
        onChange(s.copy(pageMarginDp = it.roundToInt()))
    }
}

@Composable
private fun DoublePageSpreadEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("Spread Pairing Mode")
    MonoChoiceRow(
        options = MangaPageLayout.entries.map { it.label },
        selected = s.pageLayout.label,
        onSelect = { lbl ->
            val p = MangaPageLayout.entries.first { it.label == lbl }
            onChange(s.copy(pageLayout = p))
        },
    )

    val rtlSwap = (s.readingMode == MangaReadingMode.RTL) xor s.invertDoublePages
    val leftLabel = if (s.shiftDoublePageOffset) (if (rtlSwap) "Page 3" else "Page 2") else (if (rtlSwap) "Page 2" else "Page 1")
    val rightLabel = if (s.shiftDoublePageOffset) (if (rtlSwap) "Page 2" else "Page 3") else (if (rtlSwap) "Page 1" else "Page 2")

    EditorSectionHeader("Live Spread Preview (${s.readingMode.label})")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .border(1.dp, ReaderMonochromePalette.StrongBorder, ReaderMonochromePalette.CornerSharp)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (s.shiftDoublePageOffset) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .border(1.dp, ReaderMonochromePalette.StrongBorder)
                    .background(ReaderMonochromePalette.CardSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text("Cover\nP.1", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
        if (s.pageLayout == MangaPageLayout.SINGLE_PAGE) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, ReaderMonochromePalette.StrongBorder)
                    .background(ReaderMonochromePalette.CardSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text("Single Page View", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, ReaderMonochromePalette.StrongBorder)
                    .background(ReaderMonochromePalette.CardSurface),
                contentAlignment = Alignment.Center,
            ) { Text(leftLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, ReaderMonochromePalette.StrongBorder)
                    .background(ReaderMonochromePalette.CardSurface),
                contentAlignment = Alignment.Center,
            ) { Text(rightLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) }
        }
    }

    MonoToggleRow("Invert Double-Page Order", s.invertDoublePages) { onChange(s.copy(invertDoublePages = it)) }
    MonoToggleRow("Isolate Cover Page (Offset +1)", s.shiftDoublePageOffset) { onChange(s.copy(shiftDoublePageOffset = it)) }
    MonoToggleRow("Isolate Chapter Boundaries", s.isolateChapterBoundaryPages) { onChange(s.copy(isolateChapterBoundaryPages = it)) }
    MonoToggleRow("Split Wide 2-Page Scans", s.splitWidePages) { onChange(s.copy(splitWidePages = it)) }
    if (s.splitWidePages) {
        EditorSectionHeader("Wide Page Split Order")
        MonoChoiceRow(
            options = MangaWideSplitOrder.entries.map { it.label },
            selected = s.widePageSplitOrder.label,
            onSelect = { lbl ->
                onChange(s.copy(widePageSplitOrder = MangaWideSplitOrder.entries.first { it.label == lbl }))
            },
        )
    }
}

@Composable
private fun GuidedViewEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    MonoToggleRow("Enable Guided Panel View Mode", s.guidedViewEnabled) { onChange(s.copy(guidedViewEnabled = it)) }
    MonoToggleRow("Double-Tap to Zoom", s.doubleTapToZoom) { onChange(s.copy(doubleTapToZoom = it)) }
    MonoSliderRow("Double-Tap Target Zoom", "${String.format("%.1f", s.doubleTapZoomScale)}x", s.doubleTapZoomScale, 1.5f..4.0f) {
        onChange(s.copy(doubleTapZoomScale = it))
    }
    MonoSliderRow("Pinch Zoom Sensitivity", "${String.format("%.1f", s.zoomSensitivity)}x", s.zoomSensitivity, 0.5f..2.0f) {
        onChange(s.copy(zoomSensitivity = it))
    }
    MonoSliderRow("Max Magnification Limit", "${String.format("%.1f", s.maxZoomScale)}x", s.maxZoomScale, 2.0f..8.0f) {
        onChange(s.copy(maxZoomScale = it))
    }
    EditorSectionHeader("Zoom Start Anchor")
    MonoChoiceRow(
        options = MangaZoomStartPosition.entries.map { it.label },
        selected = s.zoomStartPosition.label,
        onSelect = { lbl ->
            onChange(s.copy(zoomStartPosition = MangaZoomStartPosition.entries.first { it.label == lbl }))
        },
    )
    MonoToggleRow("Show Zoom Controls Overlay (+/-)", s.showZoomControlsOverlay) { onChange(s.copy(showZoomControlsOverlay = it)) }
    MonoToggleRow("Show Zoom % Indicator Badge", s.showZoomPercentageIndicator) { onChange(s.copy(showZoomPercentageIndicator = it)) }
}

@Composable
private fun ThemeProfileEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("One-Tap Reader Profiles")
    val profiles = listOf("Default", "Night OLED", "Webtoon Flow", "E-Ink Crisp", "Tablet Spread")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        profiles.forEach { p ->
            val selected = s.readerProfileName == p
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
                        shape = ReaderMonochromePalette.CornerSharp,
                    )
                    .background(if (selected) ReaderMonochromePalette.InkBlack else ReaderMonochromePalette.CardSurface)
                    .clickable {
                        val (mutator, _) = ReaderSettingStateAdapter.applyProfilePreset(p)
                        onChange(mutator(s))
                    }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = p,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
                )
                Text(
                    text = if (selected) "Active" else "Select",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkMuted,
                )
            }
        }
    }

    EditorSectionHeader("Canvas Background")
    MonoChoiceRow(
        options = MangaBackgroundPreset.entries.map { it.label },
        selected = s.backgroundPreset.label,
        onSelect = { lbl ->
            onChange(s.copy(backgroundPreset = MangaBackgroundPreset.entries.first { it.label == lbl }))
        },
    )
}

@Composable
private fun DownloadRulesEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    val customEntry: (Int, String) -> Unit = { num, valStr ->
        val entry = MangaReader19CategoryCatalog.findByNumber(num)
        if (entry != null) {
            val (fn, _) = ReaderSettingStateAdapter.applyValue(entry, valStr)
            onChange(fn(s))
        }
    }
    val readNum: (Int) -> String = { num ->
        MangaReader19CategoryCatalog.findByNumber(num)?.let { ReaderSettingStateAdapter.readValueString(it, s) }.orEmpty()
    }

    EditorSectionHeader("Key Download Automation & Network Rules (Saved to Config Map)")
    val wifiOnly = readNum(530).equals("true", true)
    MonoToggleRow("Download Only on Unmetered Wi-Fi (SET-530)", wifiOnly) {
        customEntry(530, it.toString())
    }
    val saveCbz = readNum(548).equals("true", true)
    MonoToggleRow("Package Chapters as CBZ Archive (SET-548)", saveCbz) {
        customEntry(548, it.toString())
    }
    val comicInfo = readNum(549).equals("true", true)
    MonoToggleRow("Generate ComicInfo.xml Inside CBZ (SET-549)", comicInfo) {
        customEntry(549, it.toString())
    }
    val autoDelete = readNum(584).equals("true", true)
    MonoToggleRow("Auto-Delete Chapter After Reading (SET-584)", autoDelete) {
        customEntry(584, it.toString())
    }
    val aheadVal = readNum(568).ifBlank { "Disabled" }
    EditorSectionHeader("Download Ahead While Reading (SET-568)")
    MonoChoiceRow(
        options = listOf("Disabled", "Next 1 Chapter", "Next 2 Chapters", "Next 3 Chapters", "Next 5 Chapters"),
        selected = aheadVal,
        onSelect = { customEntry(568, it) },
    )
}

@Composable
private fun OcrPipelineEditorBody(
    s: MangaReaderSettings,
    onChange: (MangaReaderSettings) -> Unit,
) {
    EditorSectionHeader("ML Kit Recognition Script")
    MonoChoiceRow(
        options = listOf("JAPANESE", "KOREAN", "CHINESE", "LATIN"),
        selected = s.ocrScriptCode,
        onSelect = { onChange(s.copy(ocrScriptCode = it)) },
    )
    MonoToggleRow("Auto-Translate OCR Bubbles via AI / Glossary", s.autoTranslateOcr) {
        onChange(s.copy(autoTranslateOcr = it))
    }
    val targetLang = MangaReader19CategoryCatalog.findByNumber(704)?.let {
        ReaderSettingStateAdapter.readValueString(it, s)
    }.orEmpty().ifBlank { "English" }
    EditorSectionHeader("Preferred Target Language (SET-704)")
    MonoChoiceRow(
        options = listOf("English", "Bengali", "Spanish", "Indonesian", "French"),
        selected = targetLang,
        onSelect = { lang ->
            val e704 = MangaReader19CategoryCatalog.findByNumber(704)
            if (e704 != null) {
                onChange(ReaderSettingStateAdapter.applyValue(e704, lang).first(s))
            }
        },
    )
}

@Composable
private fun EditorSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        color = ReaderMonochromePalette.InkMuted,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun MonoChoiceChip(
    label: String,
    selected: Boolean,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier = (if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .border(
                width = 1.dp,
                color = if (selected) ReaderMonochromePalette.StrongBorder else ReaderMonochromePalette.HairlineBorder,
                shape = ReaderMonochromePalette.CornerSharp,
            )
            .background(if (selected) ReaderMonochromePalette.InkBlack else ReaderMonochromePalette.PaperWhite)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) ReaderMonochromePalette.PaperWhite else ReaderMonochromePalette.InkBlack,
            maxLines = 1,
        )
    }
}

@Composable
private fun MonoChoiceRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { opt ->
            MonoChoiceChip(label = opt, selected = selected.equals(opt, ignoreCase = true)) {
                onSelect(opt)
            }
        }
    }
}

@Composable
private fun MonoToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .border(1.dp, ReaderMonochromePalette.HairlineBorder, ReaderMonochromePalette.CornerSharp)
            .background(ReaderMonochromePalette.CardSurface)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = ReaderMonochromePalette.InkBlack,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ReaderMonochromePalette.PaperWhite,
                checkedTrackColor = ReaderMonochromePalette.InkBlack,
                uncheckedThumbColor = ReaderMonochromePalette.InkBlack,
                uncheckedTrackColor = ReaderMonochromePalette.PaperWhite,
                uncheckedBorderColor = ReaderMonochromePalette.StrongBorder,
            ),
        )
    }
}

@Composable
private fun MonoSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ReaderMonochromePalette.HairlineBorder, ReaderMonochromePalette.CornerSharp)
            .background(ReaderMonochromePalette.CardSurface)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = ReaderMonochromePalette.InkBlack)
            Text(valueText, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ReaderMonochromePalette.InkBlack,
                activeTrackColor = ReaderMonochromePalette.InkBlack,
                inactiveTrackColor = ReaderMonochromePalette.HairlineBorder,
            ),
        )
    }
}

private fun resetDraftForEditor(editorType: ReaderDedicatedEditorType, current: MangaReaderSettings): MangaReaderSettings {
    val def = MangaReaderSettings()
    return when (editorType) {
        ReaderDedicatedEditorType.TAP_ZONE_GRID -> current.copy(
            tapZonePreset = def.tapZonePreset,
            customTapZones = def.customTapZones,
            invertTapZoneHorizontal = def.invertTapZoneHorizontal,
            invertTapZoneVertical = def.invertTapZoneVertical,
            showTapZoneOverlayHints = def.showTapZoneOverlayHints,
        )
        ReaderDedicatedEditorType.GESTURE_MAP -> current.copy(
            gestureLeftSwipeAction = def.gestureLeftSwipeAction,
            gestureRightSwipeAction = def.gestureRightSwipeAction,
            gestureTwoFingerTapAction = def.gestureTwoFingerTapAction,
            swipeSensitivity = def.swipeSensitivity,
            tapHoldDurationMs = def.tapHoldDurationMs,
            longTapDialogEnabled = def.longTapDialogEnabled,
        )
        ReaderDedicatedEditorType.IMAGE_PROCESSING -> current.copy(
            grayscaleFilter = def.grayscaleFilter,
            invertPageColors = def.invertPageColors,
            highContrastDisplay = def.highContrastDisplay,
            pageContrastBoost = def.pageContrastBoost,
            colorTemperatureShift = def.colorTemperatureShift,
            blueLightFilterStrength = def.blueLightFilterStrength,
            nightDimmingEnabled = def.nightDimmingEnabled,
            nightDimmingStrength = def.nightDimmingStrength,
        )
        ReaderDedicatedEditorType.CROP_MARGIN -> current.copy(
            cropMode = def.cropMode,
            autoCropBorders = def.autoCropBorders,
            manualCropLeftPct = def.manualCropLeftPct,
            manualCropTopPct = def.manualCropTopPct,
            manualCropRightPct = def.manualCropRightPct,
            manualCropBottomPct = def.manualCropBottomPct,
            pageMarginDp = def.pageMarginDp,
        )
        ReaderDedicatedEditorType.DOUBLE_PAGE -> current.copy(
            pageLayout = def.pageLayout,
            invertDoublePages = def.invertDoublePages,
            shiftDoublePageOffset = def.shiftDoublePageOffset,
            isolateChapterBoundaryPages = def.isolateChapterBoundaryPages,
            splitWidePages = def.splitWidePages,
            widePageSplitOrder = def.widePageSplitOrder,
        )
        ReaderDedicatedEditorType.GUIDED_VIEW -> current.copy(
            guidedViewEnabled = def.guidedViewEnabled,
            doubleTapToZoom = def.doubleTapToZoom,
            doubleTapZoomScale = def.doubleTapZoomScale,
            zoomSensitivity = def.zoomSensitivity,
            maxZoomScale = def.maxZoomScale,
            zoomStartPosition = def.zoomStartPosition,
            showZoomControlsOverlay = def.showZoomControlsOverlay,
            showZoomPercentageIndicator = def.showZoomPercentageIndicator,
        )
        ReaderDedicatedEditorType.THEME_EDITOR -> current.copy(
            readerProfileName = def.readerProfileName,
            backgroundPreset = def.backgroundPreset,
        )
        ReaderDedicatedEditorType.DOWNLOAD_RULES -> ReaderSettingStateAdapter.resetCategory(ReaderDrawerCategory.DOWNLOADS).first(current)
        ReaderDedicatedEditorType.OCR_PIPELINE -> current.copy(
            ocrScriptCode = def.ocrScriptCode,
            autoTranslateOcr = def.autoTranslateOcr,
        )
    }
}

private fun buildOverrideFromDiff(base: MangaReaderSettings, edited: MangaReaderSettings): MangaReaderOverride? {
    var delta = MangaReaderOverride()
    if (edited.tapZonePreset != base.tapZonePreset) delta = delta.copy(tapZonePreset = edited.tapZonePreset)
    if (edited.customTapZones != base.customTapZones) delta = delta.copy(customTapZones = edited.customTapZones)
    if (edited.invertTapZoneHorizontal != base.invertTapZoneHorizontal) delta = delta.copy(invertTapZoneHorizontal = edited.invertTapZoneHorizontal)
    if (edited.invertTapZoneVertical != base.invertTapZoneVertical) delta = delta.copy(invertTapZoneVertical = edited.invertTapZoneVertical)
    if (edited.showTapZoneOverlayHints != base.showTapZoneOverlayHints) delta = delta.copy(showTapZoneOverlayHints = edited.showTapZoneOverlayHints)
    if (edited.gestureLeftSwipeAction != base.gestureLeftSwipeAction) delta = delta.copy(gestureLeftSwipeAction = edited.gestureLeftSwipeAction)
    if (edited.gestureRightSwipeAction != base.gestureRightSwipeAction) delta = delta.copy(gestureRightSwipeAction = edited.gestureRightSwipeAction)
    if (edited.gestureTwoFingerTapAction != base.gestureTwoFingerTapAction) delta = delta.copy(gestureTwoFingerTapAction = edited.gestureTwoFingerTapAction)
    if (edited.swipeSensitivity != base.swipeSensitivity) delta = delta.copy(swipeSensitivity = edited.swipeSensitivity)
    if (edited.tapHoldDurationMs != base.tapHoldDurationMs) delta = delta.copy(tapHoldDurationMs = edited.tapHoldDurationMs)
    if (edited.longTapDialogEnabled != base.longTapDialogEnabled) delta = delta.copy(longTapDialogEnabled = edited.longTapDialogEnabled)
    if (edited.grayscaleFilter != base.grayscaleFilter) delta = delta.copy(grayscaleFilter = edited.grayscaleFilter)
    if (edited.invertPageColors != base.invertPageColors) delta = delta.copy(invertPageColors = edited.invertPageColors)
    if (edited.highContrastDisplay != base.highContrastDisplay) delta = delta.copy(highContrastDisplay = edited.highContrastDisplay)
    if (edited.pageContrastBoost != base.pageContrastBoost) delta = delta.copy(pageContrastBoost = edited.pageContrastBoost)
    if (edited.colorTemperatureShift != base.colorTemperatureShift) delta = delta.copy(colorTemperatureShift = edited.colorTemperatureShift)
    if (edited.blueLightFilterStrength != base.blueLightFilterStrength) delta = delta.copy(blueLightFilterStrength = edited.blueLightFilterStrength)
    if (edited.nightDimmingEnabled != base.nightDimmingEnabled) delta = delta.copy(nightDimmingEnabled = edited.nightDimmingEnabled)
    if (edited.nightDimmingStrength != base.nightDimmingStrength) delta = delta.copy(nightDimmingStrength = edited.nightDimmingStrength)
    if (edited.cropMode != base.cropMode) delta = delta.copy(cropMode = edited.cropMode)
    if (edited.autoCropBorders != base.autoCropBorders) delta = delta.copy(autoCropBorders = edited.autoCropBorders)
    if (edited.manualCropLeftPct != base.manualCropLeftPct) delta = delta.copy(manualCropLeftPct = edited.manualCropLeftPct)
    if (edited.manualCropTopPct != base.manualCropTopPct) delta = delta.copy(manualCropTopPct = edited.manualCropTopPct)
    if (edited.manualCropRightPct != base.manualCropRightPct) delta = delta.copy(manualCropRightPct = edited.manualCropRightPct)
    if (edited.manualCropBottomPct != base.manualCropBottomPct) delta = delta.copy(manualCropBottomPct = edited.manualCropBottomPct)
    if (edited.pageMarginDp != base.pageMarginDp) delta = delta.copy(pageMarginDp = edited.pageMarginDp)
    if (edited.pageLayout != base.pageLayout) delta = delta.copy(pageLayout = edited.pageLayout)
    if (edited.invertDoublePages != base.invertDoublePages) delta = delta.copy(invertDoublePages = edited.invertDoublePages)
    if (edited.shiftDoublePageOffset != base.shiftDoublePageOffset) delta = delta.copy(shiftDoublePageOffset = edited.shiftDoublePageOffset)
    if (edited.isolateChapterBoundaryPages != base.isolateChapterBoundaryPages) delta = delta.copy(isolateChapterBoundaryPages = edited.isolateChapterBoundaryPages)
    if (edited.splitWidePages != base.splitWidePages) delta = delta.copy(splitWidePages = edited.splitWidePages)
    if (edited.widePageSplitOrder != base.widePageSplitOrder) delta = delta.copy(widePageSplitOrder = edited.widePageSplitOrder)
    if (edited.guidedViewEnabled != base.guidedViewEnabled) delta = delta.copy(guidedViewEnabled = edited.guidedViewEnabled)
    if (edited.doubleTapToZoom != base.doubleTapToZoom) delta = delta.copy(doubleTapToZoom = edited.doubleTapToZoom)
    if (edited.doubleTapZoomScale != base.doubleTapZoomScale) delta = delta.copy(doubleTapZoomScale = edited.doubleTapZoomScale)
    if (edited.zoomSensitivity != base.zoomSensitivity) delta = delta.copy(zoomSensitivity = edited.zoomSensitivity)
    if (edited.maxZoomScale != base.maxZoomScale) delta = delta.copy(maxZoomScale = edited.maxZoomScale)
    if (edited.zoomStartPosition != base.zoomStartPosition) delta = delta.copy(zoomStartPosition = edited.zoomStartPosition)
    if (edited.showZoomControlsOverlay != base.showZoomControlsOverlay) delta = delta.copy(showZoomControlsOverlay = edited.showZoomControlsOverlay)
    if (edited.showZoomPercentageIndicator != base.showZoomPercentageIndicator) delta = delta.copy(showZoomPercentageIndicator = edited.showZoomPercentageIndicator)
    if (edited.readerProfileName != base.readerProfileName) delta = delta.copy(readerProfileName = edited.readerProfileName)
    if (edited.backgroundPreset != base.backgroundPreset) delta = delta.copy(backgroundPreset = edited.backgroundPreset)
    if (edited.readingMode != base.readingMode) delta = delta.copy(readingMode = edited.readingMode)
    if (edited.scaleType != base.scaleType) delta = delta.copy(scaleType = edited.scaleType)
    if (edited.webtoonHorizontalPaddingDp != base.webtoonHorizontalPaddingDp) delta = delta.copy(webtoonHorizontalPaddingDp = edited.webtoonHorizontalPaddingDp)
    if (edited.sliceTallImages != base.sliceTallImages) delta = delta.copy(sliceTallImages = edited.sliceTallImages)
    if (edited.pageTransitionAnimation != base.pageTransitionAnimation) delta = delta.copy(pageTransitionAnimation = edited.pageTransitionAnimation)
    if (edited.reducedAnimations != base.reducedAnimations) delta = delta.copy(reducedAnimations = edited.reducedAnimations)
    if (edited.staticPageRender != base.staticPageRender) delta = delta.copy(staticPageRender = edited.staticPageRender)
    if (edited.einkFlashMode != base.einkFlashMode) delta = delta.copy(einkFlashMode = edited.einkFlashMode)
    if (edited.ocrScriptCode != base.ocrScriptCode) delta = delta.copy(ocrScriptCode = edited.ocrScriptCode)
    if (edited.autoTranslateOcr != base.autoTranslateOcr) delta = delta.copy(autoTranslateOcr = edited.autoTranslateOcr)
    if (edited.customSettingValues != base.customSettingValues) delta = delta.copy(customSettingValues = edited.customSettingValues)
    return if (delta.isEmpty()) null else delta
}
