package com.mvldev.assignment.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Sliding white highlight used while Set A / Set B wait on geocode + AQI.
 *
 * @param enabled when false, returns [this] unchanged
 */
@Composable
fun Modifier.shimmer(enabled: Boolean): Modifier {
    if (!enabled) return this
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )
    return drawWithContent {
        drawContent()
        val bandWidth = size.width * SHIMMER_BAND_FRACTION
        val x = progress * (size.width + bandWidth) - bandWidth
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = SHIMMER_HIGHLIGHT_ALPHA),
                    Color.Transparent
                ),
                start = Offset(x, 0f),
                end = Offset(x + bandWidth, 0f)
            )
        )
    }
}

private const val SHIMMER_DURATION_MS = 1_200
private const val SHIMMER_BAND_FRACTION = 0.45f
private const val SHIMMER_HIGHLIGHT_ALPHA = 0.4f
