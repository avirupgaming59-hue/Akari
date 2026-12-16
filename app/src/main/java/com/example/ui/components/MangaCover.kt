package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.R
import com.example.ui.theme.LocalAkariDesignTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun MangaCoverImage(
    coverUrl: String,
    localCoverKey: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val tokens = LocalAkariDesignTokens.current
    val resolvedShape = shape ?: RoundedCornerShape(tokens.cornerRadius)
    val artworkFilter = if (tokens.preserveArtworkColor) {
        null
    } else {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    val drawableId = when (localCoverKey) {
        "SOLSTICE" -> R.drawable.img_cover_solstice
        "NEON" -> R.drawable.img_cover_neon
        "GARDEN" -> R.drawable.img_cover_garden
        "HERO" -> R.drawable.img_akari_hero
        else -> null
    }

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(
                if (tokens.borderWidth > 0.dp) {
                    Modifier.border(tokens.borderWidth, tokens.borderColor, resolvedShape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (drawableId != null) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                colorFilter = artworkFilter,
            )
        } else if (coverUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = coverUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                colorFilter = artworkFilter,
                error = {
                    CoverFallbackIcon(contentDescription)
                },
                loading = {
                    CoverFallbackIcon(contentDescription)
                },
            )
        } else {
            CoverFallbackIcon(contentDescription)
        }
    }
}

@Composable
private fun CoverFallbackIcon(contentDescription: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
    }
}

fun formatRelativeDate(epochMs: Long): String {
    if (epochMs <= 0L) return "Unknown"
    val diff = System.currentTimeMillis() - epochMs
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${TimeUnit.MILLISECONDS.toMinutes(diff)}m ago"
        hours < 24 -> "${hours}h ago"
        days == 1L -> "Yesterday"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(epochMs))
    }
}

fun formatDateBucket(epochMs: Long): String {
    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - epochMs)
    return when {
        days <= 0L -> "Today"
        days == 1L -> "Yesterday"
        days < 7L -> "This week"
        else -> SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(epochMs))
    }
}
