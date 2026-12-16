package akari.feature.readers

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.InputDevice
import akari.core.media.catalog.DeviceHardwareCapabilities
import akari.core.media.MangaCropMode
import akari.core.media.MangaMemoryProfile
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReadingMode
import akari.core.media.MangaWideSplitOrder
import java.io.ByteArrayInputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class EInkHardwareInfo(
    val isEInkDisplay: Boolean,
    val reason: String,
    val manufacturer: String,
    val model: String,
)

object EInkHardwareDetector {
    private val knownEInkVendors = setOf(
        "onyx",
        "boox",
        "boyue",
        "meebook",
        "bigme",
        "dasung",
        "hisense",
        "supernote",
        "ratta",
        "pocketbook",
        "kobo",
        "tolino",
        "likebook",
        "hanvon",
        "ireader",
    )

    fun detect(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty(),
        model: String = Build.MODEL.orEmpty(),
        device: String = Build.DEVICE.orEmpty(),
        product: String = Build.PRODUCT.orEmpty(),
        hasEpdProperty: Boolean = checkEpdSystemProperty(),
    ): EInkHardwareInfo {
        val haystack = listOf(manufacturer, brand, model, device, product)
            .joinToString(" ")
            .lowercase()
        val matchedVendor = knownEInkVendors.firstOrNull { haystack.contains(it) }
        val isEInk = hasEpdProperty || matchedVendor != null
        val reason = when {
            hasEpdProperty -> "EPD display controller property detected"
            matchedVendor != null -> "Compatible E-Ink device ($matchedVendor)"
            else -> "E-Ink display not detected"
        }
        return EInkHardwareInfo(
            isEInkDisplay = isEInk,
            reason = reason,
            manufacturer = manufacturer,
            model = model,
        )
    }

    private fun checkEpdSystemProperty(): Boolean {
        val candidates = listOf(
            "ro.product.epd",
            "sys.epd.mode",
            "persist.sys.epd.enable",
            "ro.onyx.epd",
            "ro.boox.epd",
        )
        return runCatching {
            val sysProps = Class.forName("android.os.SystemProperties")
            val getMethod = sysProps.getMethod("get", String::class.java, String::class.java)
            candidates.any { key ->
                val value = (getMethod.invoke(null, key, "") as? String).orEmpty().trim()
                value.isNotEmpty() && value != "0" && value.lowercase() != "false"
            }
        }.getOrDefault(false)
    }
}

object DeviceHardwareDetector {
    fun detect(context: Context): DeviceHardwareCapabilities {
        val eink = EInkHardwareDetector.detect()
        val deviceIds = runCatching { InputDevice.getDeviceIds() }.getOrDefault(intArrayOf())
        var hasStylus = false
        var hasGamepad = false
        for (id in deviceIds) {
            val dev = runCatching { InputDevice.getDevice(id) }.getOrNull() ?: continue
            val src = dev.sources
            if ((src and InputDevice.SOURCE_STYLUS) == InputDevice.SOURCE_STYLUS) {
                hasStylus = true
            }
            if ((src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            ) {
                hasGamepad = true
            }
        }
        val isFoldable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)
            }.getOrDefault(false)
        } else {
            false
        }
        val hasExternalDisplay = runCatching {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            dm?.displays?.any { it.displayId != Display.DEFAULT_DISPLAY } ?: false
        }.getOrDefault(false)

        return DeviceHardwareCapabilities(
            isEInkDisplay = eink.isEInkDisplay,
            einkReason = eink.reason,
            hasStylusInput = hasStylus,
            hasGamepadConnected = hasGamepad,
            isFoldableDevice = isFoldable,
            hasExternalDisplay = hasExternalDisplay,
        )
    }
}

data class AdaptiveDecodePolicy(
    val cacheBudgetKb: Int,
    val maxPageDimensionPx: Int,
    val preferRgb565: Boolean,
    val effectivePreloadCount: Int,
)

object AdaptiveMemoryBudget {
    fun compute(
        context: Context,
        profile: MangaMemoryProfile,
        requestedPreload: Int,
        useRgb565WhenSafe: Boolean,
    ): AdaptiveDecodePolicy {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val isLowRam = am?.isLowRamDevice ?: false
        val totalMb = if (memInfo.totalMem > 0L) (memInfo.totalMem / (1024L * 1024L)).toInt() else 4096
        val appMemClassMb = (am?.memoryClass ?: 256).coerceAtLeast(128)
        val maxRuntimeKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt().coerceAtLeast(64 * 1024)

        val resolvedProfile = when (profile) {
            MangaMemoryProfile.ADAPTIVE -> when {
                isLowRam || totalMb <= 3072 -> MangaMemoryProfile.LOW
                totalMb >= 6144 && appMemClassMb >= 384 -> MangaMemoryProfile.HIGH_QUALITY
                else -> MangaMemoryProfile.BALANCED
            }
            else -> profile
        }

        val (fractionDivisor, maxDim, preloadCap, forceRgb565) = when (resolvedProfile) {
            MangaMemoryProfile.LOW -> Quadruple(14, 1440, min(requestedPreload, 1), true)
            MangaMemoryProfile.BALANCED -> Quadruple(10, 2048, min(requestedPreload, 3), useRgb565WhenSafe)
            MangaMemoryProfile.HIGH_QUALITY -> Quadruple(7, 3072, requestedPreload.coerceIn(0, 6), false)
            MangaMemoryProfile.ADAPTIVE -> Quadruple(10, 2048, min(requestedPreload, 3), useRgb565WhenSafe)
        }
        val budgetKb = (maxRuntimeKb / fractionDivisor).coerceIn(12 * 1024, 96 * 1024)
        return AdaptiveDecodePolicy(
            cacheBudgetKb = budgetKb,
            maxPageDimensionPx = maxDim,
            preferRgb565 = forceRgb565 && useRgb565WhenSafe,
            effectivePreloadCount = preloadCap,
        )
    }

    private data class Quadruple(val a: Int, val b: Int, val c: Int, val d: Boolean)
}

class MangaPageCacheManager(
    initialBudgetKb: Int = 32 * 1024,
) : ComponentCallbacks2 {

    private var cache: LruCache<String, Bitmap> = createCache(initialBudgetKb)
    private var autoTrimEnabled: Boolean = true

    private fun createCache(budgetKb: Int): LruCache<String, Bitmap> {
        val safeKb = budgetKb.coerceIn(8 * 1024, 128 * 1024)
        return object : LruCache<String, Bitmap>(safeKb) {
            override fun sizeOf(key: String, value: Bitmap): Int =
                (value.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    @Synchronized
    fun updateBudget(budgetKb: Int, autoTrim: Boolean) {
        autoTrimEnabled = autoTrim
        val clamped = budgetKb.coerceIn(8 * 1024, 128 * 1024)
        if (cache.maxSize() != clamped) {
            cache.resize(clamped)
        }
    }

    fun get(key: String): Bitmap? = cache.get(key)?.takeIf { !it.isRecycled }

    fun put(key: String, bitmap: Bitmap) {
        if (!bitmap.isRecycled) {
            cache.put(key, bitmap)
        }
    }

    fun currentSizeKb(): Int = cache.size()

    fun maxBudgetKb(): Int = cache.maxSize()

    fun evictAll() {
        cache.evictAll()
    }

    override fun onTrimMemory(level: Int) {
        if (!autoTrimEnabled) return
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE -> cache.evictAll()
            level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> cache.trimToSize(cache.maxSize() / 3)
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> cache.trimToSize(cache.maxSize() / 2)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) = Unit

    @Deprecated("Deprecated in Java")
    override fun onLowMemory() {
        if (autoTrimEnabled) {
            cache.evictAll()
        }
    }
}

object MangaImagePipeline {

    fun decodeSampledBytes(
        bytes: ByteArray,
        policy: AdaptiveDecodePolicy,
        applyExifOrientation: Boolean = true,
    ): Bitmap? {
        if (bytes.isEmpty()) return null
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

        val sampleSize = computeInSampleSize(
            width = boundsOpts.outWidth,
            height = boundsOpts.outHeight,
            maxDim = policy.maxPageDimensionPx,
        )
        val hasAlpha = boundsOpts.outMimeType?.lowercase()?.contains("png") == true ||
            boundsOpts.outMimeType?.lowercase()?.contains("webp") == true
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = if (policy.preferRgb565 && !hasAlpha) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
        return if (applyExifOrientation) normalizeExifOrientation(bytes, decoded) else decoded
    }

    fun decodeSampledUri(
        context: Context,
        uri: Uri,
        policy: AdaptiveDecodePolicy,
    ): Bitmap? {
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull() ?: return null
        return decodeSampledBytes(bytes, policy, applyExifOrientation = true)
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        var w = width
        var h = height
        while (w > maxDim || h > maxDim) {
            inSampleSize *= 2
            w /= 2
            h /= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun normalizeExifOrientation(bytes: ByteArray, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            ExifInterface(ByteArrayInputStream(bytes))
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    /**
     * Computes non-destructive crop bounds in bitmap coordinates without altering source bytes.
     */
    fun computeNonDestructiveCropRect(
        bitmap: Bitmap,
        settings: MangaReaderSettings,
    ): Rect {
        val w = bitmap.width
        val h = bitmap.height
        val full = Rect(0, 0, w, h)
        if (w < 8 || h < 8) return full

        val mode = if (settings.autoCropBorders && settings.cropMode == MangaCropMode.NONE) {
            MangaCropMode.AUTO_LIGHT
        } else {
            settings.cropMode
        }

        return when (mode) {
            MangaCropMode.NONE -> full
            MangaCropMode.MANUAL -> {
                val left = (w * settings.manualCropLeftPct).roundToInt().coerceIn(0, w / 3)
                val top = (h * settings.manualCropTopPct).roundToInt().coerceIn(0, h / 3)
                val right = (w - (w * settings.manualCropRightPct).roundToInt()).coerceIn(left + 4, w)
                val bottom = (h - (h * settings.manualCropBottomPct).roundToInt()).coerceIn(top + 4, h)
                Rect(left, top, right, bottom)
            }
            MangaCropMode.AUTO_LIGHT, MangaCropMode.AUTO_AGGRESSIVE -> {
                val tolerance = if (mode == MangaCropMode.AUTO_AGGRESSIVE) 28 else 14
                detectUniformBorderRect(bitmap, tolerance)
            }
        }
    }

    private fun detectUniformBorderRect(bitmap: Bitmap, tolerance: Int): Rect {
        val w = bitmap.width
        val h = bitmap.height
        val corner = bitmap.getPixel(0, 0)
        val stepX = max(1, w / 48)
        val stepY = max(1, h / 48)

        fun isBorderPixel(px: Int): Boolean {
            val dr = kotlin.math.abs(Color.red(px) - Color.red(corner))
            val dg = kotlin.math.abs(Color.green(px) - Color.green(corner))
            val db = kotlin.math.abs(Color.blue(px) - Color.blue(corner))
            return dr <= tolerance && dg <= tolerance && db <= tolerance
        }

        var top = 0
        while (top < h / 4) {
            var allBorder = true
            var x = 0
            while (x < w) {
                if (!isBorderPixel(bitmap.getPixel(x, top))) {
                    allBorder = false
                    break
                }
                x += stepX
            }
            if (!allBorder) break
            top += stepY
        }

        var bottom = h - 1
        while (bottom > (h * 3) / 4 && bottom > top + 8) {
            var allBorder = true
            var x = 0
            while (x < w) {
                if (!isBorderPixel(bitmap.getPixel(x, bottom))) {
                    allBorder = false
                    break
                }
                x += stepX
            }
            if (!allBorder) break
            bottom -= stepY
        }

        var left = 0
        while (left < w / 4) {
            var allBorder = true
            var y = top
            while (y <= bottom) {
                if (!isBorderPixel(bitmap.getPixel(left, y))) {
                    allBorder = false
                    break
                }
                y += stepY
            }
            if (!allBorder) break
            left += stepX
        }

        var right = w - 1
        while (right > (w * 3) / 4 && right > left + 8) {
            var allBorder = true
            var y = top
            while (y <= bottom) {
                if (!isBorderPixel(bitmap.getPixel(right, y))) {
                    allBorder = false
                    break
                }
                y += stepY
            }
            if (!allBorder) break
            right -= stepX
        }

        return if (right - left >= w / 3 && bottom - top >= h / 3) {
            Rect(left.coerceAtLeast(0), top.coerceAtLeast(0), (right + 1).coerceAtMost(w), (bottom + 1).coerceAtMost(h))
        } else {
            Rect(0, 0, w, h)
        }
    }

    fun applyNonDestructiveCrop(bitmap: Bitmap, settings: MangaReaderSettings): Bitmap {
        val rect = computeNonDestructiveCropRect(bitmap, settings)
        if (rect.left == 0 && rect.top == 0 && rect.right == bitmap.width && rect.bottom == bitmap.height) {
            return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, rect.left, rect.top, rect.width(), rect.height())
        }.getOrDefault(bitmap)
    }

    /**
     * Splits wide double-page scans into two half bitmaps in the proper reading order.
     */
    fun splitWidePageIfNeeded(
        bitmap: Bitmap,
        splitWidePages: Boolean,
        splitOrder: MangaWideSplitOrder,
        readingMode: MangaReadingMode,
    ): List<Bitmap> {
        if (!splitWidePages || bitmap.width <= bitmap.height * 1.15f || bitmap.width < 16) {
            return listOf(bitmap)
        }
        val mid = bitmap.width / 2
        val leftHalf = Bitmap.createBitmap(bitmap, 0, 0, mid, bitmap.height)
        val rightHalf = Bitmap.createBitmap(bitmap, mid, 0, bitmap.width - mid, bitmap.height)
        val rightFirst = when (splitOrder) {
            MangaWideSplitOrder.RTL_RIGHT_FIRST -> true
            MangaWideSplitOrder.LTR_LEFT_FIRST -> false
            MangaWideSplitOrder.FOLLOW_DIRECTION -> readingMode == MangaReadingMode.RTL
        }
        return if (rightFirst) listOf(rightHalf, leftHalf) else listOf(leftHalf, rightHalf)
    }

    /**
     * Slices ultra-tall webtoon images into bounded segments to prevent GPU texture upload limits.
     */
    fun sliceTallBitmapIfNeeded(
        bitmap: Bitmap,
        sliceTallImages: Boolean,
        maxSliceHeightPx: Int,
    ): List<Bitmap> {
        val threshold = maxSliceHeightPx.coerceIn(1200, 4096)
        if (!sliceTallImages || bitmap.height <= threshold) {
            return listOf(bitmap)
        }
        val slices = mutableListOf<Bitmap>()
        var y = 0
        while (y < bitmap.height) {
            val h = min(threshold, bitmap.height - y)
            if (h > 0) {
                slices += Bitmap.createBitmap(bitmap, 0, y, bitmap.width, h)
            }
            y += threshold
        }
        return slices
    }

    fun buildPageColorFilter(
        grayscale: Boolean,
        invertColors: Boolean,
        highContrast: Boolean,
        pageContrastBoost: Float = 1.0f,
        colorTemperatureShift: Float = 0f,
    ): ColorFilter? {
        val contrastDiffers = kotlin.math.abs(pageContrastBoost - 1.0f) > 0.02f
        val tempDiffers = kotlin.math.abs(colorTemperatureShift) > 0.02f
        if (!grayscale && !invertColors && !highContrast && !contrastDiffers && !tempDiffers) return null

        val matrix = ColorMatrix()
        if (grayscale) {
            matrix.setToSaturation(0f)
        }
        val combinedContrast = (if (highContrast) 1.28f else 1.0f) * pageContrastBoost.coerceIn(0.8f, 1.6f)
        if (kotlin.math.abs(combinedContrast - 1.0f) > 0.02f) {
            val t = (-0.5f * combinedContrast + 0.5f) * 255f
            val contrastMatrix = ColorMatrix(
                floatArrayOf(
                    combinedContrast, 0f, 0f, 0f, t,
                    0f, combinedContrast, 0f, 0f, t,
                    0f, 0f, combinedContrast, 0f, t,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            matrix.timesAssign(contrastMatrix)
        }
        if (tempDiffers) {
            val s = colorTemperatureShift.coerceIn(-1f, 1f)
            val rScale = (1f + s * 0.14f).coerceIn(0.82f, 1.18f)
            val bScale = (1f - s * 0.18f).coerceIn(0.76f, 1.18f)
            val tempMatrix = ColorMatrix(
                floatArrayOf(
                    rScale, 0f, 0f, 0f, 0f,
                    0f, 1f, 0f, 0f, 0f,
                    0f, 0f, bScale, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            matrix.timesAssign(tempMatrix)
        }
        if (invertColors) {
            val invertMatrix = ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            matrix.timesAssign(invertMatrix)
        }
        return ColorFilter.colorMatrix(matrix)
    }
}
