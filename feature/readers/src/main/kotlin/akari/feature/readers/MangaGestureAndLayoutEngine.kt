package akari.feature.readers

import android.net.Uri
import android.view.KeyEvent
import akari.core.media.ChapterOrEpisode
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MangaNavigationMethod
import akari.core.media.MangaPageLayout
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReadingMode
import akari.core.media.MangaTapAction
import akari.core.media.MangaTapZonePreset

sealed interface MangaPageSource {
    val stableId: String

    data class ZipEntry(
        val archiveUri: Uri,
        val entryName: String,
    ) : MangaPageSource {
        override val stableId: String = "zip:${archiveUri}:${entryName}"
    }

    data class SafImage(
        val imageUri: Uri,
        val displayName: String = "",
    ) : MangaPageSource {
        override val stableId: String = "saf:${imageUri}"
    }

    data class BuiltInPage(
        val chapterId: String,
        val pageNumber: Int,
        val totalPages: Int,
        val seriesTitle: String,
        val chapterTitle: String,
    ) : MangaPageSource {
        override val stableId: String = "builtin:${chapterId}:${pageNumber}"
    }

    data class RemotePage(
        val spec: MangaChapterPageSpec,
    ) : MangaPageSource {
        override val stableId: String = "remote:${spec.chapterId}:${spec.pageIndex}:${spec.imageUrl.hashCode()}"
    }
}

data class ChapterPageItem(
    val chapter: ChapterOrEpisode,
    val pageIndexInChapter: Int,
    val totalPagesInChapter: Int,
    val source: MangaPageSource,
)

sealed interface MangaDisplayItem {
    val key: String
    val primaryChapter: ChapterOrEpisode
    val primaryPageIndex: Int

    data class SinglePage(
        override val key: String,
        val item: ChapterPageItem,
    ) : MangaDisplayItem {
        override val primaryChapter: ChapterOrEpisode get() = item.chapter
        override val primaryPageIndex: Int get() = item.pageIndexInChapter
    }

    data class DoublePageSpread(
        override val key: String,
        val leftItem: ChapterPageItem,
        val rightItem: ChapterPageItem,
    ) : MangaDisplayItem {
        override val primaryChapter: ChapterOrEpisode get() = leftItem.chapter
        override val primaryPageIndex: Int get() = leftItem.pageIndexInChapter
    }

    data class ChapterDivider(
        override val key: String,
        val previousChapter: ChapterOrEpisode?,
        val nextChapter: ChapterOrEpisode,
    ) : MangaDisplayItem {
        override val primaryChapter: ChapterOrEpisode get() = nextChapter
        override val primaryPageIndex: Int get() = 0
    }
}

data class ChapterLoadBundle(
    val chapter: ChapterOrEpisode,
    val pages: List<MangaPageSource>,
)

object MangaTapZoneEngine {

    /**
     * Resolves a normalized tap coordinate [0f..1f, 0f..1f] against the 3x3 tap zone grid
     * with horizontal/vertical inversion support.
     */
    fun resolveAction(
        normalizedX: Float,
        normalizedY: Float,
        settings: MangaReaderSettings,
    ): MangaTapAction {
        if (settings.navigationMethod == MangaNavigationMethod.SWIPE_ONLY) {
            return MangaTapAction.NONE
        }
        if (settings.tapZonePreset == MangaTapZonePreset.DISABLED) {
            return MangaTapAction.NONE
        }

        val x = normalizedX.coerceIn(0f, 0.9999f)
        val y = normalizedY.coerceIn(0f, 0.9999f)

        var col = when {
            x < 1f / 3f -> 0
            x < 2f / 3f -> 1
            else -> 2
        }
        var row = when {
            y < 1f / 3f -> 0
            y < 2f / 3f -> 1
            else -> 2
        }

        if (settings.invertTapZoneHorizontal) {
            col = 2 - col
        }
        if (settings.invertTapZoneVertical) {
            row = 2 - row
        }

        val grid = if (settings.customTapZones.size == 9) {
            settings.customTapZones
        } else {
            MangaReaderSettings.defaultGridForPreset(settings.tapZonePreset)
        }
        val baseAction = grid[row * 3 + col]
        // In RIGHT_AND_LEFT preset, keep edge orientation intuitive when RTL unless explicitly inverted.
        return if (settings.tapZonePreset == MangaTapZonePreset.RIGHT_AND_LEFT &&
            settings.readingMode == MangaReadingMode.RTL &&
            !settings.invertTapZoneHorizontal
        ) {
            when (col) {
                0 -> MangaTapAction.NEXT_PAGE
                2 -> MangaTapAction.PREV_PAGE
                else -> baseAction
            }
        } else {
            baseAction
        }
    }
}

object MangaDisplayLayoutBuilder {

    fun filterChaptersForContinuity(
        chapters: List<ChapterOrEpisode>,
        activeChapterId: String,
        skipReadChapters: Boolean,
        skipFilteredChapters: Boolean,
        skipDuplicateChapters: Boolean,
    ): List<ChapterOrEpisode> {
        val sorted = chapters.sortedBy { it.number }
        val seenNumbers = mutableSetOf<Float>()
        return sorted.filter { ch ->
            if (ch.id == activeChapterId) {
                seenNumbers.add(ch.number)
                return@filter true
            }
            if (skipReadChapters && ch.isRead) return@filter false
            if (skipFilteredChapters && ch.title.contains("[filtered]", ignoreCase = true)) return@filter false
            if (skipDuplicateChapters && !seenNumbers.add(ch.number)) return@filter false
            true
        }
    }

    fun buildDisplayItems(
        bundles: List<ChapterLoadBundle>,
        settings: MangaReaderSettings,
        viewportWidthDp: Int,
        includeWaterfallDividers: Boolean = settings.readingMode == MangaReadingMode.WATERFALL,
    ): List<MangaDisplayItem> {
        if (bundles.isEmpty()) return emptyList()

        val useDoublePages = when (settings.pageLayout) {
            MangaPageLayout.DOUBLE_PAGE -> !settings.readingMode.isVerticalScrollMode()
            MangaPageLayout.AUTO_BY_WIDTH -> !settings.readingMode.isVerticalScrollMode() && viewportWidthDp >= 600
            MangaPageLayout.SINGLE_PAGE -> false
        }

        if (!useDoublePages) {
            val out = mutableListOf<MangaDisplayItem>()
            bundles.forEachIndexed { bundleIdx, bundle ->
                if (includeWaterfallDividers && bundleIdx > 0) {
                    out += MangaDisplayItem.ChapterDivider(
                        key = "divider_${bundles[bundleIdx - 1].chapter.id}_${bundle.chapter.id}",
                        previousChapter = bundles[bundleIdx - 1].chapter,
                        nextChapter = bundle.chapter,
                    )
                }
                bundle.pages.forEachIndexed { idx, src ->
                    val pageItem = ChapterPageItem(
                        chapter = bundle.chapter,
                        pageIndexInChapter = idx,
                        totalPagesInChapter = bundle.pages.size,
                        source = src,
                    )
                    out += MangaDisplayItem.SinglePage(
                        key = "single_${bundle.chapter.id}_${idx}_${src.stableId}",
                        item = pageItem,
                    )
                }
            }
            return out
        }

        // Double-page spread mode: strictly respect chapter boundaries when isolateChapterBoundaryPages = true
        val out = mutableListOf<MangaDisplayItem>()
        if (settings.isolateChapterBoundaryPages) {
            bundles.forEachIndexed { bundleIdx, bundle ->
                if (includeWaterfallDividers && bundleIdx > 0) {
                    out += MangaDisplayItem.ChapterDivider(
                        key = "divider_${bundles[bundleIdx - 1].chapter.id}_${bundle.chapter.id}",
                        previousChapter = bundles[bundleIdx - 1].chapter,
                        nextChapter = bundle.chapter,
                    )
                }
                appendChapterSpreads(
                    pages = bundle.pages.mapIndexed { idx, src ->
                        ChapterPageItem(bundle.chapter, idx, bundle.pages.size, src)
                    },
                    settings = settings,
                    out = out,
                )
            }
        } else {
            val flattened = bundles.flatMap { bundle ->
                bundle.pages.mapIndexed { idx, src ->
                    ChapterPageItem(bundle.chapter, idx, bundle.pages.size, src)
                }
            }
            appendChapterSpreads(flattened, settings, out)
        }
        return out
    }

    private fun appendChapterSpreads(
        pages: List<ChapterPageItem>,
        settings: MangaReaderSettings,
        out: MutableList<MangaDisplayItem>,
    ) {
        if (pages.isEmpty()) return
        var cursor = 0
        if (settings.shiftDoublePageOffset && pages.size > 1) {
            val first = pages[0]
            out += MangaDisplayItem.SinglePage(
                key = "spread_cover_${first.chapter.id}_0",
                item = first,
            )
            cursor = 1
        }
        while (cursor < pages.size) {
            val first = pages[cursor]
            val second = pages.getOrNull(cursor + 1)
            if (second == null) {
                out += MangaDisplayItem.SinglePage(
                    key = "spread_tail_${first.chapter.id}_${first.pageIndexInChapter}",
                    item = first,
                )
                cursor += 1
            } else {
                val rtlDefaultOrder = settings.readingMode == MangaReadingMode.RTL
                val swap = rtlDefaultOrder xor settings.invertDoublePages
                val left = if (swap) second else first
                val right = if (swap) first else second
                out += MangaDisplayItem.DoublePageSpread(
                    key = "spread_${first.chapter.id}_${first.pageIndexInChapter}_${second.pageIndexInChapter}",
                    leftItem = left,
                    rightItem = right,
                )
                cursor += 2
            }
        }
    }
}

private fun akari.core.media.MangaReadingMode.isVerticalScrollMode(): Boolean =
    this == MangaReadingMode.WEBTOON ||
        this == MangaReadingMode.CONTINUOUS_GAPPED ||
        this == MangaReadingMode.WATERFALL

object MangaHardwareInputHandler {
    fun handleKeyDown(
        keyCode: Int,
        settings: MangaReaderSettings,
        onNextPage: () -> Unit,
        onPrevPage: () -> Unit,
        onToggleMenu: () -> Unit,
    ): Boolean {
        if (settings.volumeKeyNavigation &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            val isNext = (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) xor settings.invertVolumeKeys
            if (isNext) onNextPage() else onPrevPage()
            return true
        }
        if (settings.hardwareKeyboardAndWheelNav) {
            val rtl = settings.readingMode == MangaReadingMode.RTL
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_PAGE_DOWN, KeyEvent.KEYCODE_SPACE -> {
                    if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT && rtl) onPrevPage() else onNextPage()
                    return true
                }
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_PAGE_UP -> {
                    if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT && rtl) onNextPage() else onPrevPage()
                    return true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    onNextPage()
                    return true
                }
                KeyEvent.KEYCODE_DPAD_UP -> {
                    onPrevPage()
                    return true
                }
                KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_M -> {
                    onToggleMenu()
                    return true
                }
            }
        }
        return false
    }
}
