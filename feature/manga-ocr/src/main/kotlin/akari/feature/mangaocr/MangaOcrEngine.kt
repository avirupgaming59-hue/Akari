package akari.feature.mangaocr

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class OcrScriptMode(val label: String, val langCode: String) {
    JAPANESE("Japanese (Manga)", "ja"),
    LATIN("English / Latin", "en"),
    DEVANAGARI_BENGALI("Indic / Bengali-Fallback", "bn"),
}

data class OcrRegionResult(
    val id: String,
    val originalText: String,
    val translatedText: String,
    val normalizedLeft: Float,
    val normalizedTop: Float,
    val normalizedWidth: Float,
    val normalizedHeight: Float,
    val fromGlossary: Boolean = false,
)

class MangaOcrEngine {

    /**
     * Downscales large manga pages before OCR to remain safe on Android 11 low-RAM devices.
     */
    fun prepareBoundedBitmap(source: Bitmap, maxDimension: Int = 1600): Bitmap {
        val w = source.width
        val h = source.height
        val longest = maxOf(w, h)
        if (longest <= maxDimension) return source
        val scale = maxDimension.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (w * scale).toInt().coerceAtLeast(1),
            (h * scale).toInt().coerceAtLeast(1),
            true,
        )
    }

    suspend fun recognizeRegions(
        bitmap: Bitmap,
        scriptMode: OcrScriptMode,
        rightToLeftReadingOrder: Boolean = true,
    ): List<OcrRegionResult> = suspendCancellableCoroutine { cont ->
        val safeBitmap = prepareBoundedBitmap(bitmap)
        val recognizer = when (scriptMode) {
            OcrScriptMode.JAPANESE -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
            OcrScriptMode.DEVANAGARI_BENGALI -> TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
            OcrScriptMode.LATIN -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        }

        val input = InputImage.fromBitmap(safeBitmap, 0)
        recognizer.process(input)
            .addOnSuccessListener { visionText ->
                val sortedBlocks = visionText.textBlocks.sortedWith { a, b ->
                    val boxA = a.boundingBox ?: Rect()
                    val boxB = b.boundingBox ?: Rect()
                    val rowBandA = boxA.top / 80
                    val rowBandB = boxB.top / 80
                    if (rowBandA != rowBandB) {
                        rowBandA.compareTo(rowBandB)
                    } else if (rightToLeftReadingOrder) {
                        boxB.right.compareTo(boxA.right)
                    } else {
                        boxA.left.compareTo(boxB.left)
                    }
                }

                val bw = safeBitmap.width.toFloat().coerceAtLeast(1f)
                val bh = safeBitmap.height.toFloat().coerceAtLeast(1f)
                val regions = sortedBlocks.mapIndexedNotNull { idx, block ->
                    val cleaned = block.text.trim()
                    if (cleaned.isEmpty()) return@mapIndexedNotNull null
                    val box = block.boundingBox ?: Rect(0, 0, safeBitmap.width / 2, 60)
                    OcrRegionResult(
                        id = "ocr_$idx",
                        originalText = cleaned,
                        translatedText = cleaned,
                        normalizedLeft = (box.left / bw).coerceIn(0f, 1f),
                        normalizedTop = (box.top / bh).coerceIn(0f, 1f),
                        normalizedWidth = (box.width() / bw).coerceIn(0.05f, 1f),
                        normalizedHeight = (box.height() / bh).coerceIn(0.03f, 1f),
                    )
                }
                if (cont.isActive) cont.resume(regions)
            }
            .addOnFailureListener { err ->
                if (cont.isActive) cont.resumeWithException(err)
            }
    }
}
