package akari.feature.readers

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.ViewWeek
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import akari.core.database.MangaScopedSettingsState
import akari.core.media.MangaReaderCategory
import akari.core.media.MangaReaderSettingsScope

@Composable
fun ReaderSettingsDrawerOverlay(
    visible: Boolean,
    mangaTitle: String,
    scopedState: MangaScopedSettingsState,
    selectedCategory: MangaReaderCategory,
    selectedScope: MangaReaderSettingsScope,
    einkInfo: EInkHardwareInfo,
    cacheSizeKb: Int,
    cacheBudgetKb: Int,
    onSelectCategory: (MangaReaderCategory) -> Unit,
    onSelectScope: (MangaReaderSettingsScope) -> Unit,
    onResetManga: () -> Unit,
    onResetDevice: () -> Unit,
    onClearCacheNow: () -> Unit,
    onMutate: SettingsMutator,
    onDismiss: () -> Unit,
) {
    var expandedSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = visible) {
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxHeightDp = maxHeight
            val targetSheetHeight by animateDpAsState(
                targetValue = if (expandedSheet) maxHeightDp * 0.86f else (maxHeightDp * 0.48f).coerceAtLeast(310.dp),
                label = "drawer_height",
            )
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            // Tap outside scrim dismisses drawer without triggering page turns
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.36f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )

            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                tonalElevation = 6.dp,
                shadowElevation = 12.dp,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .height(targetSheetHeight)
                    // Isolate touches inside drawer from underlying reader tap/drag layer
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .testTag("manga_reader_settings_drawer"),
            ) {
                var dragAccumulated by remember { mutableFloatStateOf(0f) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = navBarBottom),
                ) {
                    // Drag Handle + Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(expandedSheet) {
                                detectVerticalDragGestures(
                                    onDragStart = { dragAccumulated = 0f },
                                    onDragEnd = {
                                        if (dragAccumulated < -60f) expandedSheet = true
                                        else if (dragAccumulated > 90f) {
                                            if (expandedSheet) expandedSheet = false else onDismiss()
                                        }
                                        dragAccumulated = 0f
                                    },
                                    onVerticalDrag = { _, dragAmount ->
                                        dragAccumulated += dragAmount
                                    },
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Reader Settings",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = mangaTitle.ifBlank { "Manga" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (selectedScope == MangaReaderSettingsScope.MANGA && scopedState.hasMangaOverride) {
                                    TextButton(
                                        onClick = onResetManga,
                                        modifier = Modifier.testTag("reset_manga_settings_btn"),
                                    ) {
                                        Text("Reset", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else if (selectedScope == MangaReaderSettingsScope.DEVICE && scopedState.hasDeviceOverride) {
                                    TextButton(
                                        onClick = onResetDevice,
                                        modifier = Modifier.testTag("reset_device_settings_btn"),
                                    ) {
                                        Text("Reset", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                IconButton(
                                    onClick = { expandedSheet = !expandedSheet },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (expandedSheet) Icons.Outlined.KeyboardArrowDown else Icons.Outlined.KeyboardArrowUp,
                                        contentDescription = if (expandedSheet) "Collapse" else "Expand",
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.size(48.dp).testTag("close_reader_settings_btn"),
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Close")
                                }
                            }
                        }

                        // 3-Scope Switcher: Global Default | Device Override | This Manga
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ScopeChip(
                                label = "Global",
                                active = selectedScope == MangaReaderSettingsScope.GLOBAL,
                                hasOverrideBadge = false,
                                testTag = "scope_global_btn",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectScope(MangaReaderSettingsScope.GLOBAL) },
                            )
                            ScopeChip(
                                label = "Device",
                                active = selectedScope == MangaReaderSettingsScope.DEVICE,
                                hasOverrideBadge = scopedState.hasDeviceOverride,
                                testTag = "scope_device_btn",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectScope(MangaReaderSettingsScope.DEVICE) },
                            )
                            ScopeChip(
                                label = "This Manga",
                                active = selectedScope == MangaReaderSettingsScope.MANGA,
                                hasOverrideBadge = scopedState.hasMangaOverride,
                                testTag = "scope_manga_btn",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectScope(MangaReaderSettingsScope.MANGA) },
                            )
                        }
                    }

                    // 10 Compact Horizontally Scrollable Category Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MangaReaderCategory.entries.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectCategory(cat) }
                                    .testTag("category_tab_${cat.name}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = iconForCategory(cat),
                                        contentDescription = cat.title,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = cat.shortLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    // Active Category Settings Content
                    val editableSettings = scopedState.editableSettingsFor(selectedScope)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ReaderSettingsCategoryContent(
                            category = selectedCategory,
                            settings = editableSettings,
                            einkInfo = einkInfo,
                            cacheSizeKb = cacheSizeKb,
                            cacheBudgetKb = cacheBudgetKb,
                            onClearCacheNow = onClearCacheNow,
                            onMutate = onMutate,
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeChip(
    label: String,
    active: Boolean,
    hasOverrideBadge: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
            )
            if (hasOverrideBadge) {
                Spacer(Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}

private fun iconForCategory(category: MangaReaderCategory): ImageVector = when (category) {
    MangaReaderCategory.READING_MODES -> Icons.Outlined.Book
    MangaReaderCategory.SCALING_SIZING -> Icons.Outlined.FitScreen
    MangaReaderCategory.DOUBLE_PAGE -> Icons.Outlined.ViewWeek
    MangaReaderCategory.CROPPING_MARGINS -> Icons.Outlined.Crop
    MangaReaderCategory.TAP_ZONES -> Icons.Outlined.TouchApp
    MangaReaderCategory.APPEARANCE -> Icons.Outlined.Palette
    MangaReaderCategory.DISPLAY_SYSTEM -> Icons.Outlined.PhoneAndroid
    MangaReaderCategory.CHAPTERS_LOADING -> Icons.Outlined.AutoAwesomeMotion
    MangaReaderCategory.MEMORY_PERFORMANCE -> Icons.Outlined.Memory
    MangaReaderCategory.EINK_ACCESSIBILITY -> Icons.Outlined.Contrast
}
