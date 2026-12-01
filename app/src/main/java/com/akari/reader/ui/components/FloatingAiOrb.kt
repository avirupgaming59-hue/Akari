package com.akari.reader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun FloatingAiOrbOverlay(
    visible: Boolean,
    onOpenAiWorkspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val orbSizePx = with(density) { 56.dp.toPx() }
        val paddingPx = with(density) { 16.dp.toPx() }
        val bottomGuardPx = with(density) { 104.dp.toPx() }
        val maxX = (constraints.maxWidth - orbSizePx - paddingPx).coerceAtLeast(paddingPx)
        val maxY = (constraints.maxHeight - orbSizePx - bottomGuardPx).coerceAtLeast(paddingPx)

        var initialized by remember { mutableStateOf(false) }
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        LaunchedEffect(maxX, maxY) {
            if (!initialized && maxX > paddingPx) {
                offsetX = maxX
                offsetY = maxY
                initialized = true
            } else {
                offsetX = offsetX.coerceIn(paddingPx, maxX)
                offsetY = offsetY.coerceIn(paddingPx, maxY)
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .minimumInteractiveComponentSize()
                .size(56.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                        ),
                    ),
                )
                .border(1.5.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.45f), CircleShape)
                .pointerInput(maxX, maxY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(paddingPx, maxX)
                        offsetY = (offsetY + dragAmount.y).coerceIn(paddingPx, maxY)
                    }
                }
                .clickable(onClick = onOpenAiWorkspace)
                .testTag("floating_ai_orb")
                .semantics { contentDescription = "Open AKARI AI Workspace" },
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "AKARI AI",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
