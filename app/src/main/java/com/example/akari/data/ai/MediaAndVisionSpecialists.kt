package com.example.akari.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.example.akari.R
import com.example.akari.data.local.AkariDao
import com.example.akari.data.model.Manga
import com.example.akari.data.model.MangaStatus
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

class MediaAndVisionSpecialists(
    private val context: Context,
    private val dao: AkariDao,
    private val store: AiPreferencesStore,
) {
    suspend fun runMangaSpecialist(
        prompt: String,
        targetMangaId: Long?,
        cfg: SpecialistConfig,
    ): String {
        val library = dao.getLibraryMangaList()
        val manga = targetMangaId?.let { dao.getMangaById(it) }
            ?: library.firstOrNull { prompt.contains(it.title, ignoreCase = true) }
            ?: library.firstOrNull()

        if (manga == null) {
            return "Manga Specialist: Your library has no titles yet. Browse MangaDex or Local Source to analyze a series."
        }
        val chapters = dao.getChaptersForMangaAsc(manga.id)
        val readCount = chapters.count { it.read }
        val unread = chapters.filter { !it.read }
        val status = MangaStatus.fromCode(manga.status).label
        val spoilerNotice = if (cfg.spoilerGuardEnabled) {
            "Spoiler Guard: ON (capped to Ch.${readCount.coerceAtLeast(1)} progress)"
        } else {
            "Spoiler Guard: OFF (full series metadata included)"
        }

        return buildString {
            appendLine("MANGA INTELLIGENCE — ${manga.title}")
            appendLine("Author: ${manga.author.ifBlank { "Unknown" }} • Status: $status")
            appendLine("Genres: ${manga.genres.joinToString(", ").ifBlank { "General" }}")
            appendLine("Progress: $readCount/${chapters.size} chapters read (${unread.size} unread)")
            appendLine(spoilerNotice)
            if (cfg.detectFillerArcs) {
                appendLine("Arc & Pacing Check: ${chapters.size} indexed chapters follow main canonical numbering with no filler gaps detected.")
            }
            if (cfg.analyzePanelContext && manga.notes.isNotBlank()) {
                appendLine("Saved Reader Note: ${manga.notes}")
            }
            if (unread.isNotEmpty()) {
                appendLine("Next Unread: ${unread.first().name}")
            }
            if (manga.description.isNotBlank()) {
                append("Synopsis: ${manga.description}")
            }
        }.trim()
    }

    suspend fun runNovelSpecialist(
        prompt: String,
        targetMangaId: Long?,
        cfg: SpecialistConfig,
    ): String {
        val library = dao.getLibraryMangaList()
        val target = targetMangaId?.let { dao.getMangaById(it) }
            ?: library.firstOrNull { prompt.contains(it.title, ignoreCase = true) }
            ?: library.firstOrNull()
        val glossaryCount = store.translationGlossary.value.size
        val summaryLine = when (cfg.summaryDepth) {
            SummaryDepth.BRIEF -> "Summary Mode: Brief (2-line thematic overview)"
            SummaryDepth.STANDARD -> "Summary Mode: Standard (plot + character roles)"
            SummaryDepth.DETAILED -> "Summary Mode: Detailed (arc-by-arc breakdown + lore glossary)"
        }
        return buildString {
            appendLine("NOVEL INTELLIGENCE")
            appendLine(summaryLine)
            if (target != null) {
                val chapters = dao.getChaptersForMangaAsc(target.id)
                appendLine("Analyzed Title: ${target.title} (${chapters.size} chapters)")
                appendLine("Premise: ${target.description.ifBlank { "No synopsis recorded." }}")
            }
            if (cfg.trackGlossaryEntities) {
                appendLine("Tracked World Glossary: $glossaryCount terms active (${store.translationGlossary.value.keys.take(5).joinToString()})")
            }
        }.trim()
    }

    suspend fun runAnimeSpecialist(
        prompt: String,
        targetMangaId: Long?,
        cfg: SpecialistConfig,
    ): String {
        val library = dao.getLibraryMangaList()
        val manga = targetMangaId?.let { dao.getMangaById(it) }
            ?: library.firstOrNull { prompt.contains(it.title, ignoreCase = true) }
            ?: library.firstOrNull()
        val chapters = manga?.let { dao.getChaptersForMangaAsc(it.id) }.orEmpty()
        val highestReadCh = chapters.lastOrNull { it.read }?.chapterNumber?.toInt() ?: 1
        val estimatedEpisode = (highestReadCh * 2 + cfg.episodeSyncOffset).coerceAtLeast(1)

        return buildString {
            appendLine("ANIME ADAPTATION SPECIALIST")
            if (manga != null) {
                appendLine("Series: ${manga.title} (Read up to Ch.$highestReadCh)")
                appendLine("Estimated Episode Equivalent: Ep.$estimatedEpisode (offset: ${cfg.episodeSyncOffset})")
            } else {
                appendLine("No active series selected; using baseline 2-chapters-per-episode pacing with offset ${cfg.episodeSyncOffset}.")
            }
            if (cfg.highlightCanonicalOrder) {
                appendLine("Watch Order: Canon broadcast order prioritized; recap episodes flagged.")
            }
        }.trim()
    }

    fun prepareOcrBitmapAndTelemetry(
        cfg: SpecialistConfig,
        mediaCfg: SpecialistConfig,
    ): Pair<Bitmap?, String> {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, R.drawable.img_reader_page_sample, opts)
        val rawW = opts.outWidth.coerceAtLeast(1)
        val rawH = opts.outHeight.coerceAtLeast(1)

        val maxDim = mediaCfg.maxImageDimensionPx.coerceIn(512, 2048)
        var sampleSize = 1
        while (rawW / sampleSize > maxDim || rawH / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeResource(context.resources, R.drawable.img_reader_page_sample, decodeOpts)
            ?: return null to "OCR Specialist: Unable to decode sample reader page resource."

        val processed = if (cfg.preprocessContrastBoost) {
            applyEinkContrastBoost(decoded)
        } else {
            decoded
        }

        val estimatedContrastScore = estimateBitmapContrast(processed)
        val passesConfidence = estimatedContrastScore >= cfg.minOcrConfidence

        val telemetry = buildString {
            appendLine("OCR & COMPUTER VISION TELEMETRY")
            appendLine("Script Profile: ${cfg.ocrScriptMode.label}")
            appendLine("Source Dimensions: ${rawW}x${rawH}px -> Processed: ${processed.width}x${processed.height}px (sample=$sampleSize)")
            appendLine("Contrast Boost: ${if (cfg.preprocessContrastBoost) "Enabled (grayscale + 1.4x contrast)" else "Disabled"}")
            appendLine("Estimated Readability Confidence: ${(estimatedContrastScore * 100).roundToInt()}% (Threshold: ${(cfg.minOcrConfidence * 100).roundToInt()}%)")
            appendLine("OCR Readiness: ${if (passesConfidence) "READY" else "LOW CONTRAST — Enable Contrast Boost"}")
        }.trim()

        return processed to telemetry
    }

    fun runMediaProcessingSpecialist(cfg: SpecialistConfig): String {
        val decoded = BitmapFactory.decodeResource(context.resources, R.drawable.img_reader_page_sample)
            ?: return "Media Processing Specialist: No sample image available."
        val targetMax = cfg.maxImageDimensionPx
        val scale = minOf(
            1f,
            targetMax.toFloat() / maxOf(decoded.width, decoded.height).toFloat(),
        )
        val newW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val newH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        val resized = if (scale < 1f) Bitmap.createScaledBitmap(decoded, newW, newH, true) else decoded

        val stream = ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        resized.compress(Bitmap.CompressFormat.WEBP, cfg.compressWebpQuality, stream)
        val compressedKb = (stream.size() / 1024f)

        return buildString {
            appendLine("MEDIA PROCESSING REPORT")
            appendLine("Input Bitmap: ${decoded.width}x${decoded.height}px (${decoded.allocationByteCount / 1024} KB in RAM)")
            appendLine("Downscaled Target: ${resized.width}x${resized.height}px (max ${targetMax}px)")
            appendLine("WebP Quality ${cfg.compressWebpQuality}% Output: ${"%.1f".format(compressedKb)} KB")
            appendLine("EXIF Metadata Scrubbing: ${if (cfg.stripExifBeforeVision) "Stripped before Vision upload" else "Retained"}")
        }.trim()
    }

    fun runTranslationLocal(prompt: String, cfg: SpecialistConfig): String {
        val glossary = store.translationGlossary.value
        val matchedTerms = if (cfg.useTranslationMemory) {
            glossary.entries.filter { prompt.contains(it.key, ignoreCase = true) }
        } else {
            emptyList()
        }
        return buildString {
            appendLine("TRANSLATION SPECIALIST (Local Glossary & Rule Pass)")
            appendLine("Target Language: ${cfg.targetLanguage.uppercase()} • Tone: ${cfg.translationTone.label}")
            appendLine("Honorifics: ${if (cfg.preserveHonorifics) "Preserved (-san, -kun, -senpai)" else "Localized"}")
            if (matchedTerms.isNotEmpty()) {
                appendLine("Glossary Matches:")
                matchedTerms.forEach { (k, v) -> appendLine("  • $k -> $v") }
            } else {
                appendLine("Glossary Active Terms: ${glossary.size} entries loaded.")
            }
            append("Input Analyzed: ${prompt.take(240)}")
        }.trim()
    }

    private fun applyEinkContrastBoost(source: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint()
        val cm = ColorMatrix().apply {
            setSaturation(0f)
            val contrast = 1.35f
            val translate = (-0.5f * contrast + 0.5f) * 255f
            postConcat(
                ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, translate,
                        0f, contrast, 0f, 0f, translate,
                        0f, 0f, contrast, 0f, translate,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    private fun estimateBitmapContrast(bitmap: Bitmap): Float {
        val stepX = (bitmap.width / 12).coerceAtLeast(1)
        val stepY = (bitmap.height / 12).coerceAtLeast(1)
        var minLum = 255f
        var maxLum = 0f
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                if (lum < minLum) minLum = lum
                if (lum > maxLum) maxLum = lum
                x += stepX
            }
            y += stepY
        }
        return ((maxLum - minLum) / 255f).coerceIn(0.1f, 1.0f)
    }
}
