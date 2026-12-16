package akari.feature.readers

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * High-contrast monochrome E-Ink design tokens strictly scoped to the 19-category
 * Reader Settings drawer, global 800-setting search, and dedicated visual editors.
 * Global AKARI themes and manga artwork remain untouched outside the settings drawer.
 */
internal object ReaderMonochromePalette {
    val PaperWhite = Color(0xFFFFFFFF)
    val CardSurface = Color(0xFFF7F7F7)
    val ElevatedSurface = Color(0xFFEDEDED)
    val InkBlack = Color(0xFF111111)
    val InkSecondary = Color(0xFF4A4A4A)
    val InkMuted = Color(0xFF6B6B6B)
    val HairlineBorder = Color(0xFFC8C8C8)
    val StrongBorder = Color(0xFF111111)
    val Scrim = Color(0x70000000)

    val CornerSharp = RoundedCornerShape(3.dp)
    val CornerPill = RoundedCornerShape(4.dp)
    val CornerDrawerTop = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
}
