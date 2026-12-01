package com.akari.reader.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import coil.Coil
import coil.ImageLoader
import coil.annotation.ExperimentalCoilApi
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size
import coil.transform.Transformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

object ImageCacheManager {

    const val MEMORY_CACHE_PERCENT = 0.18
    const val DEFAULT_DISK_CACHE_MB = 150

    fun createMemorySafeImageLoader(
        context: Context,
        diskCacheLimitMb: Int = DEFAULT_DISK_CACHE_MB,
    ): ImageLoader {
        val appContext = context.applicationContext
        val clampedMb = diskCacheLimitMb.coerceIn(50, 2048).toLong()
        return ImageLoader.Builder(appContext)
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(MEMORY_CACHE_PERCENT)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDirectory(appContext))
                    .maxSizeBytes(clampedMb * 1024L * 1024L)
                    .build()
            }
            .bitmapConfig(Bitmap.Config.RGB_565)
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }

    fun cacheDirectory(context: Context): File =
        context.applicationContext.cacheDir.resolve("akari_image_cache")

    suspend fun getImageCacheSizeBytes(context: Context): Long = withContext(Dispatchers.IO) {
        val dir = cacheDirectory(context)
        if (!dir.exists()) return@withContext 0L
        dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    @OptIn(ExperimentalCoilApi::class)
    suspend fun clearCaches(context: Context): Long = withContext(Dispatchers.IO) {
        val before = getImageCacheSizeBytes(context)
        val loader = Coil.imageLoader(context.applicationContext)
        loader.memoryCache?.clear()
        loader.diskCache?.clear()
        val dir = cacheDirectory(context)
        if (dir.exists()) {
            dir.deleteRecursively()
        }
        before
    }

    suspend fun preloadPages(
        context: Context,
        pageUrls: List<String>,
        currentIndex: Int,
        lookaheadCount: Int = 2,
    ) = withContext(Dispatchers.IO) {
        if (pageUrls.isEmpty()) return@withContext
        val loader = Coil.imageLoader(context.applicationContext)
        val start = (currentIndex + 1).coerceAtLeast(0)
        val end = (currentIndex + lookaheadCount).coerceAtMost(pageUrls.lastIndex)
        for (i in start..end) {
            val url = pageUrls[i]
            if (url.isNotBlank()) {
                val req = ImageRequest.Builder(context.applicationContext)
                    .data(url)
                    .build()
                loader.enqueue(req)
            }
        }
    }

    suspend fun loadSoftwareBitmapForOcr(
        context: Context,
        urlOrUri: String,
        maxDimensionPx: Int = 1600,
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (urlOrUri.isBlank()) return@withContext null
        val loader = Coil.imageLoader(context.applicationContext)
        val request = ImageRequest.Builder(context.applicationContext)
            .data(urlOrUri)
            .allowHardware(false)
            .bitmapConfig(Bitmap.Config.ARGB_8888)
            .build()
        val result = runCatching { loader.execute(request) }.getOrNull() ?: return@withContext null
        val raw = (result as? SuccessResult)?.drawable?.let { it as? BitmapDrawable }?.bitmap
            ?: return@withContext null
        downscaleBitmapIfNeeded(raw, maxDimensionPx)
    }

    fun downscaleBitmapIfNeeded(bitmap: Bitmap, maxDimensionPx: Int = 1600): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val maxSide = maxOf(w, h)
        if (maxSide <= maxDimensionPx || maxDimensionPx <= 0) {
            return if (bitmap.config == Bitmap.Config.ARGB_8888) bitmap else bitmap.copy(Bitmap.Config.ARGB_8888, false)
        }
        val ratio = maxDimensionPx.toFloat() / maxSide.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}

class BorderCropTransformation : Transformation {
    override val cacheKey: String = "akari_border_crop_v1"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val w = input.width
        val h = input.height
        if (w < 64 || h < 64) return input

        val topLeft = input.getPixel(0, 0)
        val bottomRight = input.getPixel(w - 1, h - 1)
        val refColor = if (isMarginColor(topLeft)) {
            topLeft
        } else if (isMarginColor(bottomRight)) {
            bottomRight
        } else {
            return input
        }

        val stepX = (w / 32).coerceAtLeast(2)
        val stepY = (h / 32).coerceAtLeast(2)

        var left = 0
        while (left < (w * 0.15f).toInt() && isUniformColumn(input, left, h, stepY, refColor)) left++

        var right = w - 1
        while (right > (w * 0.85f).toInt() && isUniformColumn(input, right, h, stepY, refColor)) right--

        var top = 0
        while (top < (h * 0.15f).toInt() && isUniformRow(input, top, w, stepX, refColor)) top++

        var bottom = h - 1
        while (bottom > (h * 0.85f).toInt() && isUniformRow(input, bottom, w, stepX, refColor)) bottom--

        val newW = right - left + 1
        val newH = bottom - top + 1
        if (newW < (w * 0.65f).toInt() || newH < (h * 0.65f).toInt()) return input
        if (left == 0 && top == 0 && newW == w && newH == h) return input

        return Bitmap.createBitmap(input, left, top, newW, newH)
    }

    private fun isMarginColor(color: Int): Boolean {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        val brightness = (r + g + b) / 3
        val spread = maxOf(r, g, b) - minOf(r, g, b)
        return spread < 18 && (brightness > 232 || brightness < 24)
    }

    private fun isSimilar(a: Int, b: Int): Boolean {
        return abs(Color.red(a) - Color.red(b)) < 18 &&
            abs(Color.green(a) - Color.green(b)) < 18 &&
            abs(Color.blue(a) - Color.blue(b)) < 18
    }

    private fun isUniformRow(bitmap: Bitmap, y: Int, w: Int, stepX: Int, ref: Int): Boolean {
        var x = 0
        while (x < w) {
            if (!isSimilar(bitmap.getPixel(x, y), ref)) return false
            x += stepX
        }
        return true
    }

    private fun isUniformColumn(bitmap: Bitmap, x: Int, h: Int, stepY: Int, ref: Int): Boolean {
        var y = 0
        while (y < h) {
            if (!isSimilar(bitmap.getPixel(x, y), ref)) return false
            y += stepY
        }
        return true
    }
}
