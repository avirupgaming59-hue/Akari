package com.akari.reader.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.akari.reader.R
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.LocalAkariDesignTokens

@Composable
fun MediaGridCard(
    item: MediaItemEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAkariDesignTokens.current
    Card(
        shape = AkariDesignContract.SquareContainerShape,
        colors = akariCardColors(containerColor = tokens.colors.cardBackground),
        border = BorderStroke(AkariDesignContract.BorderWidthDp, tokens.colors.borderColor),
        elevation = akariFlatElevation(),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("media_card_${item.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .clip(AkariDesignContract.SharpContainerShape)
                    .background(tokens.colors.secondarySurface),
            ) {
                if (item.coverUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.coverUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_library_1795873702819),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.55f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.72f),
                            ),
                        ),
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .align(Alignment.TopCenter),
                ) {
                    Surface(
                        color = tokens.colors.primaryAccent.copy(alpha = 0.94f),
                        shape = AkariDesignContract.BadgeShape,
                        border = BorderStroke(AkariDesignContract.BorderWidthDp, tokens.colors.borderColor),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = when (item.mediaType) {
                                    MediaType.MANGA -> Icons.Filled.AutoStories
                                    MediaType.NOVEL -> Icons.AutoMirrored.Filled.MenuBook
                                    MediaType.ANIME -> Icons.Filled.PlayCircleFilled
                                },
                                contentDescription = null,
                                tint = tokens.colors.onPrimary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = item.mediaType.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.colors.onPrimary,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (item.isFavorite) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.75f),
                                shape = AkariDesignContract.BadgeShape,
                                border = BorderStroke(AkariDesignContract.BorderWidthDp, tokens.colors.borderColor),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Favorite",
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(13.dp),
                                )
                            }
                        }
                        if (item.inLibrary) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.75f),
                                shape = AkariDesignContract.BadgeShape,
                                border = BorderStroke(AkariDesignContract.BorderWidthDp, tokens.colors.borderColor),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdded,
                                    contentDescription = "In Library",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(13.dp),
                                )
                            }
                        }
                    }
                }

                if (item.unreadCount > 0) {
                    Surface(
                        color = tokens.colors.secondaryAccent,
                        shape = AkariDesignContract.BadgeShape,
                        border = BorderStroke(AkariDesignContract.BorderWidthDp, tokens.colors.borderColor),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp),
                    ) {
                        Text(
                            text = item.unreadCount.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.colors.onSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(10.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.colors.textColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.sourceName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
