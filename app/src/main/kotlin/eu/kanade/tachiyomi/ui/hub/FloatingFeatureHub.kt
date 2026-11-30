package eu.kanade.tachiyomi.ui.hub

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.R
import kotlin.math.roundToInt

enum class HubDestinationId {
    UNIVERSAL_BROWSER,
    AI_WORKSPACE,
    MANGA_OCR_STUDIO,
    AI_SETTINGS,
    CLOUD_RUNTIME,
    BACKUP_AND_SYNC,
    EXTENSION_BUILDER,
    HISTORY_BOOKMARKS,
    PRIVACY_DASHBOARD,
}

private data class HubToolItem(
    val id: HubDestinationId,
    val title: String,
    val categoryResId: Int,
    val icon: ImageVector,
    val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FloatingFeatureHub(
    visible: Boolean,
    offsetXFraction: Float,
    offsetYFraction: Float,
    onPositionChanged: (Float, Float) -> Unit,
    onSelectDestination: (HubDestinationId) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    var showSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val density = LocalDensity.current
    val navInsets = WindowInsets.navigationBars.asPaddingValues()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxWPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val maxHPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val bottomInsetPx = with(density) { navInsets.calculateBottomPadding().toPx() }
        val fabPx = with(density) { 52.dp.toPx() }

        var dragX by remember(offsetXFraction, maxWPx) { mutableFloatStateOf((offsetXFraction * maxWPx).coerceIn(16f, (maxWPx - fabPx - 16f).coerceAtLeast(16f))) }
        var dragY by remember(offsetYFraction, maxHPx) { mutableFloatStateOf((offsetYFraction * maxHPx).coerceIn(100f, (maxHPx - fabPx - bottomInsetPx - 88f).coerceAtLeast(100f))) }

        SmallFloatingActionButton(
            onClick = { showSheet = true },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                .size(48.dp)
                .pointerInput(maxWPx, maxHPx) {
                    detectDragGestures(
                        onDragEnd = {
                            onPositionChanged(
                                (dragX / maxWPx).coerceIn(0.05f, 0.92f),
                                (dragY / maxHPx).coerceIn(0.10f, 0.88f),
                            )
                        },
                    ) { change, dragAmount ->
                        change.consume()
                        dragX = (dragX + dragAmount.x).coerceIn(12f, (maxWPx - fabPx - 12f).coerceAtLeast(12f))
                        dragY = (dragY + dragAmount.y).coerceIn(80f, (maxHPx - fabPx - bottomInsetPx - 80f).coerceAtLeast(80f))
                    }
                }
                .testTag("floating_feature_hub_fab"),
        ) {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = stringResource(R.string.hub_title),
            )
        }
    }

    if (showSheet) {
        val tools = remember {
            listOf(
                HubToolItem(HubDestinationId.UNIVERSAL_BROWSER, "Universal Browser & DOM", R.string.hub_cat_browser, Icons.Default.Public, "hub_browser"),
                HubToolItem(HubDestinationId.AI_WORKSPACE, "AI Workspace", R.string.hub_cat_ai, Icons.Default.AutoAwesome, "hub_ai_workspace"),
                HubToolItem(HubDestinationId.MANGA_OCR_STUDIO, "Manga OCR & Glossary", R.string.hub_cat_ai, Icons.Default.Translate, "hub_ocr"),
                HubToolItem(HubDestinationId.AI_SETTINGS, "AI Providers & Models", R.string.hub_cat_ai, Icons.Default.Settings, "hub_ai_settings"),
                HubToolItem(HubDestinationId.CLOUD_RUNTIME, "Cloud Runtime & Workers", R.string.hub_cat_cloud, Icons.Default.CloudQueue, "hub_cloud_runtime"),
                HubToolItem(HubDestinationId.BACKUP_AND_SYNC, "Encrypted Backup & Sync", R.string.hub_cat_data, Icons.Default.Lock, "hub_backup_sync"),
                HubToolItem(HubDestinationId.EXTENSION_BUILDER, "Extension Builder & Sources", R.string.hub_cat_extensions, Icons.Default.Extension, "hub_extensions"),
                HubToolItem(HubDestinationId.HISTORY_BOOKMARKS, "History & Bookmarks", R.string.hub_cat_data, Icons.Default.Bookmark, "hub_history"),
                HubToolItem(HubDestinationId.PRIVACY_DASHBOARD, "Privacy & Security", R.string.hub_cat_data, Icons.Default.Shield, "hub_privacy"),
            )
        }

        val filtered = tools.filter {
            searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true)
        }

        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.hub_title), style = MaterialTheme.typography.titleLarge)
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.hub_search_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("hub_search_input"),
                )

                val grouped = filtered.groupBy { it.categoryResId }
                grouped.forEach { (catResId, items) ->
                    Text(
                        text = stringResource(catResId),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items.forEach { tool ->
                            AssistChip(
                                onClick = {
                                    showSheet = false
                                    onSelectDestination(tool.id)
                                },
                                leadingIcon = { Icon(tool.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                label = { Text(tool.title) },
                                modifier = Modifier.testTag(tool.testTag),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
