package com.akari.reader.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageCacheManager {

    const val MEMORY_CACHE_PERCENT = 0.18
    const val DISK_CACHE_MAX_BYTES = 150L * 1024L * 1024L

    fun createMemorySafeImageLoader(context: Context): ImageLoader {
        val appContext = context.applicationContext
        return ImageLoader.Builder(appContext)
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(MEMORY_CACHE_PERCENT)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(appContext.cacheDir.resolve("akari_image_cache"))
                    .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                    .build()
            }
            .bitmapConfig(Bitmap.Config.RGB_565)
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }

    suspend fun preloadPages(
        context: Context,
        pageUrls: List<String>,
        currentIndex: Int,
        lookaheadCount: Int = 2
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

    suspend fun loadSoftwareBitmapForOcr(context: Context, urlOrUri: String): Bitmap? = withContext(Dispatchers.IO) {
        val loader = Coil.imageLoader(context.applicationContext)
        val request = ImageRequest.Builder(context.applicationContext)
            .data(urlOrUri)
            .allowHardware(false)
            .build()
        val result = loader.execute(request)
        if (result is SuccessResult) {
            (result.drawable as? BitmapDrawable)?.bitmap
        } else {
            null
        }
    }
}
