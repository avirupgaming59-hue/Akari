package akari.feature.readers

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.BatteryManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.SquareCornerShape
import akari.core.designsystem.SquareShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import akari.core.common.SafStorageHelper
import akari.core.media.MangaBackgroundPreset
import akari.core.media.MangaNavigationMethod
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaScaleType
import akari.core.media.MangaTapAction
import akari.core.media.MangaTapZonePreset
import akari.core.media.MangaZoomStartPosition
import akari.feature.mangaocr.OcrRegionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun rememberReaderBackgroundColor(preset: MangaBackgroundPreset): Color = when (preset) {
    MangaBackgroundPreset.BLACK -> Color(0xFF000000)
    MangaBackgroundPreset.DARK_GRAY -> Color(0xFF181A20)
    MangaBackgroundPreset.WHITE -> Color(0xFFFAFAFA)
    MangaBackgroundPreset.WARM_SEPIA -> Color(0xFFF3EAD8)
    MangaBackgroundPreset.SYSTEM_DYNAMIC -> MaterialTheme.colorScheme.surface
}

internal suspend fun loadProcessedBitmapsForPage(
    context: Context,
    source: MangaPageSource,
    settings: MangaReaderSettings,
    policy: AdaptiveDecodePolicy,
    cacheManager: MangaPageCacheManager,
    surfaceArgb: Int,
    accentArgb: Int,
    textArgb: Int,
    mutedArgb: Int,
    diskCacheManager: MangaDiskCacheManager? = null,
): List<Bitmap> = withContext(Dispatchers.IO) {
    val pipelineSig = "${settings.cropMode.name}_${settings.manualCropLeftPct}_${settings.manualCropTopPct}_" +
        "${settings.manualCropRightPct}_${settings.manualCropBottomPct}_${settings.splitWidePages}_" +
        "${settings.widePageSplitOrder.name}_${settings.sliceTallImages}_${settings.tallImageSliceHeightPx}_" +
        "${policy.maxPageDimensionPx}_${policy.preferRgb565}"
    val rawKey = "raw:${source.stableId}:${policy.maxPageDimensionPx}:${policy.preferRgb565}"
    val baseBitmap = cacheManager.get(rawKey) ?: run {
        val decoded = when (source) {
            is MangaPageSource.ZipEntry -> {
                val bytes = SafStorageHelper.readZipEntryBytes(context, source.archiveUri, source.entryName)
                if (bytes != null) MangaImagePipeline.decodeSampledBytes(bytes, policy) else null
            }
            is MangaPageSource.SafImage -> {
                MangaImagePipeline.decodeSampledUri(context, source.imageUri, policy)
            }
            is MangaPageSource.BuiltInPage -> {
                renderBuiltInPreviewBitmap(source, surfaceArgb, accentArgb, textArgb, mutedArgb)
            }
            is MangaPageSource.RemotePage -> {
                val activeDisk = diskCacheManager ?: MangaDiskCacheManager(context.applicationContext)
                val cacheKey = source.spec.localCacheKey
                    ?: activeDisk.buildCacheKey(source.spec.chapterId, source.spec.imageUrl)
                val cachedFile = activeDisk.getCachedFile(cacheKey) ?: run {
                    activeDisk.getOrFetchPage(source.spec).getOrNull()?.let { java.io.File(it.filePath) }
                }
                val bytes = cachedFile?.takeIf { it.exists() }?.runCatching { readBytes() }?.getOrNull()
                if (bytes != null) MangaImagePipeline.decodeSampledBytes(bytes, policy) else null
            }
        }
        if (decoded != null) {
            cacheManager.put(rawKey, decoded)
        }
        decoded
    } ?: return@withContext emptyList()

    val cropped = MangaImagePipeline.applyNonDestructiveCrop(baseBitmap, settings)
    val splitPages = MangaImagePipeline.splitWidePageIfNeeded(
        bitmap = cropped,
        splitWidePages = settings.splitWidePages,
        splitOrder = settings.widePageSplitOrder,
        readingMode = settings.readingMode,
    )
    splitPages.flatMap { part ->
        MangaImagePipeline.sliceTallBitmapIfNeeded(
            bitmap = part,
            sliceTallImages = settings.sliceTallImages,
            maxSliceHeightPx = settings.tallImageSliceHeightPx,
        )
    }.also { result ->
        if (result.size == 1 && result[0] !== baseBitmap) {
            cacheManager.put("proc:${source.stableId}:$pipelineSig", result[0])
        }
    }
}

private fun renderBuiltInPreviewBitmap(
    source: MangaPageSource.BuiltInPage,
    surfaceArgb: Int,
    accentArgb: Int,
    textArgb: Int,
    mutedArgb: Int,
): Bitmap {
    val bmp = Bitmap.createBitmap(900, 1300, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(surfaceArgb)
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentArgb
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }
    canvas.drawRoundRect(RectF(36f, 36f, 864f, 1264f), 28f, 28f, borderPaint)
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textArgb
        textSize = 40f
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedArgb
        textSize = 28f
    }
    canvas.drawText(source.seriesTitle.take(28), 72f, 140f, titlePaint)
    canvas.drawText("${source.chapterTitle} · Page ${source.pageNumber}/${source.totalPages}", 72f, 198f, bodyPaint)
    canvas.drawRoundRect(RectF(84f, 260f, 816f, 640f), 18f, 18f, borderPaint)
    canvas.drawRoundRect(RectF(84f, 680f, 440f, 1180f), 18f, 18f, borderPaint)
    canvas.drawRoundRect(RectF(470f, 680f, 816f, 1180f), 18f, 18f, borderPaint)
    canvas.drawText("Panel ${source.pageNumber}.1", 114f, 450f, bodyPaint)
    canvas.drawText("Import .CBZ / folder", 110f, 920f, bodyPaint)
    canvas.drawText("for comic images", 495f, 920f, bodyPaint)
    return bmp
}

@Composable
internal fun InteractiveMangaPageHost(
    source: MangaPageSource,
    settings: MangaReaderSettings,
    policy: AdaptiveDecodePolicy,
    cacheManager: MangaPageCacheManager,
    ocrRegions: List<OcrRegionResult>,
    colorFilter: ColorFilter?,
    isScrollMode: Boolean,
    reloadNonce: Int,
    onTapNormalized: (Float, Float) -> Unit,
    onLongPressBitmap: (Bitmap) -> Unit,
    onBitmapReady: (Bitmap) -> Unit,
    modifier: Modifier = Modifier,
    diskCacheManager: MangaDiskCacheManager? = null,
    onRetryPage: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val surfaceArgb = MaterialTheme.colorScheme.surfaceContainerHigh.toArgb()
    val accentArgb = MaterialTheme.colorScheme.primary.toArgb()
    val textArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    var slices by remember(source.stableId) { mutableStateOf<List<Bitmap>>(emptyList()) }
    var loadFailed by remember(source.stableId) { mutableStateOf(false) }
    var retryNonce by remember { mutableIntStateOf(0) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    val zoomAnim = remember(source.stableId) { Animatable(1f) }
    var panOffset by remember(source.stableId) { mutableStateOf(Offset.Zero) }

    LaunchedEffect(
        source.stableId,
        settings.cropMode,
        settings.manualCropLeftPct,
        settings.manualCropTopPct,
        settings.manualCropRightPct,
        settings.manualCropBottomPct,
        settings.splitWidePages,
        settings.widePageSplitOrder,
        settings.sliceTallImages,
        settings.tallImageSliceHeightPx,
        settings.memoryProfile,
        settings.useRgb565WhenSafe,
        retryNonce,
        reloadNonce,
    ) {
        var attempt = 0
        val maxAttempts = if (settings.autoRetryFailedPages) settings.maxPageRetryAttempts else 0
        var loaded: List<Bitmap> = emptyList()
        while (attempt <= maxAttempts) {
            loaded = loadProcessedBitmapsForPage(
                context = context,
                source = source,
                settings = settings,
                policy = policy,
                cacheManager = cacheManager,
                surfaceArgb = surfaceArgb,
                accentArgb = accentArgb,
                textArgb = textArgb,
                mutedArgb = mutedArgb,
                diskCacheManager = diskCacheManager,
            )
            if (loaded.isNotEmpty()) break
            attempt++
            if (attempt <= maxAttempts) delay(350L)
        }
        slices = loaded
        loadFailed = loaded.isEmpty()
        loaded.firstOrNull()?.let(onBitmapReady)
    }

    fun applyZoom(targetScale: Float, focus: Offset = Offset.Zero) {
        scope.launch {
            val clamped = targetScale.coerceIn(1f, settings.maxZoomScale)
            if (settings.reducedAnimations || settings.staticPageRender) {
                zoomAnim.snapTo(clamped)
            } else {
                zoomAnim.animateTo(clamped, animationSpec = tween(180))
            }
            if (clamped <= 1.01f) {
                panOffset = Offset.Zero
            } else if (focus != Offset.Zero && boxSize.width > 0) {
                val anchorX = when (settings.zoomStartPosition) {
                    MangaZoomStartPosition.LEFT -> boxSize.width * 0.25f
                    MangaZoomStartPosition.RIGHT -> boxSize.width * 0.75f
                    MangaZoomStartPosition.CENTER -> boxSize.width * 0.5f
                    MangaZoomStartPosition.AUTO -> focus.x
                }
                val dx = (boxSize.width * 0.5f - anchorX) * (clamped - 1f) * 0.45f
                val dy = (boxSize.height * 0.5f - focus.y) * (clamped - 1f) * 0.45f
                val maxX = boxSize.width * (clamped - 1f) * 0.5f
                val maxY = boxSize.height * (clamped - 1f) * 0.5f
                panOffset = Offset(dx.coerceIn(-maxX, maxX), dy.coerceIn(-maxY, maxY))
            }
        }
    }

    val scaleType = when (settings.scaleType) {
        MangaScaleType.FIT_SCREEN -> ContentScale.Fit
        MangaScaleType.FIT_WIDTH -> ContentScale.FillWidth
        MangaScaleType.FIT_HEIGHT -> ContentScale.FillHeight
        MangaScaleType.ORIGINAL_SIZE -> ContentScale.None
        MangaScaleType.STRETCH -> ContentScale.FillBounds
        MangaScaleType.SMART_FIT -> {
            val first = slices.firstOrNull()
            if (first != null && first.width > first.height) ContentScale.Fit else ContentScale.FillWidth
        }
    }

    Box(
        modifier = modifier
            .padding(settings.pageMarginDp.dp)
            .onSizeChanged { boxSize = it }
            .pointerInput(settings.doubleTapToZoom, settings.maxZoomScale, settings.zoomSensitivity, settings.navigationMethod) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom != 1f || zoomAnim.value > 1.02f) {
                        val deltaZoom = 1f + (zoom - 1f) * settings.zoomSensitivity
                        val nextScale = (zoomAnim.value * deltaZoom).coerceIn(1f, settings.maxZoomScale)
                        scope.launch { zoomAnim.snapTo(nextScale) }
                        if (nextScale > 1.02f) {
                            val maxX = boxSize.width * (nextScale - 1f) * 0.55f
                            val maxY = boxSize.height * (nextScale - 1f) * 0.55f
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxX, maxX),
                                y = (panOffset.y + pan.y).coerceIn(-maxY, maxY),
                            )
                        } else {
                            panOffset = Offset.Zero
                        }
                    }
                }
            }
            .pointerInput(
                source.stableId,
                settings.doubleTapToZoom,
                settings.doubleTapZoomScale,
                settings.longTapDialogEnabled,
                settings.tapZonePreset,
                settings.navigationMethod,
                settings.invertTapZoneHorizontal,
                settings.invertTapZoneVertical,
                slices,
            ) {
                detectTapGestures(
                    onTap = { pos ->
                        if (boxSize.width > 0 && boxSize.height > 0) {
                            onTapNormalized(pos.x / boxSize.width.toFloat(), pos.y / boxSize.height.toFloat())
                        }
                    },
                    onDoubleTap = if (settings.doubleTapToZoom) {
                        { pos ->
                            if (zoomAnim.value > 1.15f) {
                                applyZoom(1f)
                            } else {
                                applyZoom(settings.doubleTapZoomScale, pos)
                            }
                        }
                    } else null,
                    onLongPress = if (settings.longTapDialogEnabled) {
                        {
                            slices.firstOrNull()?.let(onLongPressBitmap)
                        }
                    } else null,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (loadFailed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Text(
                    text = "Unable to decode page",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.error,
                )
                AkariCompactButton(onClick = {
                    retryNonce++
                    onRetryPage?.invoke()
                }) {
                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                }
            }
        } else if (slices.isNotEmpty()) {
            val scale = zoomAnim.value
            val imageModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = panOffset.x
                    translationY = panOffset.y
                }

            if (isScrollMode && slices.size > 1) {
                Column(modifier = imageModifier) {
                    slices.forEach { slice ->
                        Image(
                            bitmap = slice.asImageBitmap(),
                            contentDescription = "Manga Page Slice",
                            contentScale = ContentScale.FillWidth,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else if (isScrollMode) {
                Image(
                    bitmap = slices.first().asImageBitmap(),
                    contentDescription = "Manga Page",
                    contentScale = ContentScale.FillWidth,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxWidth().graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = panOffset.x
                        translationY = panOffset.y
                    },
                )
            } else {
                Image(
                    bitmap = slices.first().asImageBitmap(),
                    contentDescription = "Manga Page",
                    contentScale = scaleType,
                    colorFilter = colorFilter,
                    modifier = imageModifier,
                )
            }

            if (ocrRegions.isNotEmpty() && boxSize.width > 0) {
                ocrRegions.forEach { reg ->
                    val x = (reg.normalizedLeft * boxSize.width).roundToInt()
                    val y = (reg.normalizedTop * boxSize.height).roundToInt()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset { IntOffset(x, y) }
                            .widthIn(max = with(density) { (boxSize.width * 0.5f).toDp() })
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f),
                                SquareCornerShape(1.dp),
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareCornerShape(1.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = reg.translatedText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            if (settings.showZoomPercentageIndicator && scale > 1.05f) {
                Surface(
                    shape = SquareShape,
                    color = Color.Black.copy(alpha = 0.72f),
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Text(
                        text = "${(scale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            if (settings.showZoomControlsOverlay) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(SquareShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, SquareShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { applyZoom(scale - 0.5f) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Outlined.ZoomOut, contentDescription = "Zoom out", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { applyZoom(scale + 0.5f) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom in", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun DoublePageSpreadView(
    spread: MangaDisplayItem.DoublePageSpread,
    settings: MangaReaderSettings,
    policy: AdaptiveDecodePolicy,
    cacheManager: MangaPageCacheManager,
    colorFilter: ColorFilter?,
    reloadNonce: Int,
    onTapNormalized: (Float, Float) -> Unit,
    onLongPressBitmap: (Bitmap) -> Unit,
    onBitmapReady: (Bitmap) -> Unit,
    modifier: Modifier = Modifier,
    diskCacheManager: MangaDiskCacheManager? = null,
    onRetryPage: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = settings.pageMarginDp.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InteractiveMangaPageHost(
            source = spread.leftItem.source,
            settings = settings.copy(scaleType = MangaScaleType.FIT_SCREEN),
            policy = policy,
            cacheManager = cacheManager,
            ocrRegions = emptyList(),
            colorFilter = colorFilter,
            isScrollMode = false,
            reloadNonce = reloadNonce,
            onTapNormalized = { lx, ly -> onTapNormalized(lx * 0.5f, ly) },
            onLongPressBitmap = onLongPressBitmap,
            onBitmapReady = onBitmapReady,
            diskCacheManager = diskCacheManager,
            onRetryPage = onRetryPage,
            modifier = Modifier.weight(1f).fillMaxSize(),
        )
        InteractiveMangaPageHost(
            source = spread.rightItem.source,
            settings = settings.copy(scaleType = MangaScaleType.FIT_SCREEN),
            policy = policy,
            cacheManager = cacheManager,
            ocrRegions = emptyList(),
            colorFilter = colorFilter,
            isScrollMode = false,
            reloadNonce = reloadNonce,
            onTapNormalized = { rx, ry -> onTapNormalized(0.5f + rx * 0.5f, ry) },
            onLongPressBitmap = onLongPressBitmap,
            onBitmapReady = {},
            diskCacheManager = diskCacheManager,
            onRetryPage = onRetryPage,
            modifier = Modifier.weight(1f).fillMaxSize(),
        )
    }
}

@Composable
internal fun WaterfallChapterDividerRow(
    divider: MangaDisplayItem.ChapterDivider,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        divider.previousChapter?.let { prev ->
            Text(
                text = "Finished: ${prev.title}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = "Next: ${divider.nextChapter.title}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    }
}

@Composable
internal fun ReaderPageInfoBar(
    chapterTitle: String,
    pageIndex: Int,
    totalPages: Int,
    settings: MangaReaderSettings,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var clockText by remember { mutableStateOf("") }
    var batteryPct by remember { mutableIntStateOf(-1) }

    LaunchedEffect(settings.showClockInInfoBar, settings.showBatteryInInfoBar) {
        while (true) {
            clockText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val batIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
            delay(30_000L)
        }
    }

    val text = buildList {
        add(chapterTitle.take(22))
        add("${pageIndex + 1}/${totalPages.coerceAtLeast(1)}")
        if (settings.showClockInInfoBar && clockText.isNotEmpty()) add(clockText)
        if (settings.showBatteryInInfoBar && batteryPct >= 0) add("${batteryPct}%")
    }.joinToString(" · ")

    Surface(
        shape = SquareShape,
        color = Color.Black.copy(alpha = (0.72f * settings.pageInfoBarTransparency).coerceIn(0.2f, 0.9f)),
        contentColor = Color.White.copy(alpha = settings.pageInfoBarTransparency),
        modifier = modifier.testTag("reader_page_info_bar"),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@Composable
internal fun TapZoneHintsOverlay(
    settings: MangaReaderSettings,
) {
    if (!settings.showTapZoneOverlayHints ||
        settings.tapZonePreset == MangaTapZonePreset.DISABLED ||
        settings.navigationMethod == MangaNavigationMethod.SWIPE_ONLY
    ) {
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        for (r in 0..2) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                for (c in 0..2) {
                    val action = MangaTapZoneEngine.resolveAction(
                        normalizedX = (c + 0.5f) / 3f,
                        normalizedY = (r + 0.5f) / 3f,
                        settings = settings,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .border(0.5.dp, Color.White.copy(alpha = 0.25f))
                            .background(Color.Black.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = action.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PageActionsBottomSheet(
    visible: Boolean,
    pageNumber: Int,
    onDismiss: () -> Unit,
    onSavePage: () -> Unit,
    onSharePage: () -> Unit,
    onCopyPage: () -> Unit,
    onSetAsCover: () -> Unit,
    onRefreshChapter: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (!visible) return
    ModalBottomSheet(onDismissRequest = onDismiss, shape = SquareShape) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = "Page $pageNumber Actions",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
            ListItem(
                headlineContent = { Text("Save page", style = MaterialTheme.typography.bodyMedium) },
                supportingContent = { Text("Export PNG without overwriting existing files", style = MaterialTheme.typography.bodySmall) },
                leadingContent = { Icon(Icons.Outlined.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.clickable { onSavePage(); onDismiss() }.testTag("action_save_page"),
            )
            ListItem(
                headlineContent = { Text("Share page", style = MaterialTheme.typography.bodyMedium) },
                leadingContent = { Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.clickable { onSharePage(); onDismiss() }.testTag("action_share_page"),
            )
            ListItem(
                headlineContent = { Text("Copy page", style = MaterialTheme.typography.bodyMedium) },
                leadingContent = { Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.clickable { onCopyPage(); onDismiss() }.testTag("action_copy_page"),
            )
            ListItem(
                headlineContent = { Text("Set as cover", style = MaterialTheme.typography.bodyMedium) },
                leadingContent = { Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.clickable { onSetAsCover(); onDismiss() }.testTag("action_set_cover"),
            )
            ListItem(
                headlineContent = { Text("Refresh chapter", style = MaterialTheme.typography.bodyMedium) },
                leadingContent = { Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.clickable { onRefreshChapter(); onDismiss() },
            )
            ListItem(
                headlineContent = { Text("Reader settings", style = MaterialTheme.typography.bodyMedium) },
                leadingContent = { Icon(Icons.Outlined.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.clickable { onDismiss(); onOpenSettings() },
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}
