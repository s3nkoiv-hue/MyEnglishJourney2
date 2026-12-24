package com.myenglishjourney.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myenglishjourney.app.core.designsystem.LocalAnimationsEnabled
import com.myenglishjourney.app.core.designsystem.Spacing
import java.lang.Float.min
import kotlin.math.min as minFloat

/** One slice of the donut chart. */
data class DonutSegment(val color: Color, val value: Float)

private fun chartProgress(animationsEnabled: Boolean): Float = if (animationsEnabled) 0f else 1f

/**
 * Lightweight bar chart drawn on Canvas. No chart library, no allocation in
 * the draw pass, one reveal animation on first appearance.
 */
@Composable
fun MEJBarChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    labels: List<String> = emptyList(),
    highlightIndex: Int = -1,
    chartHeight: Dp = 120.dp
) {
    if (values.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val muted = primary.copy(alpha = 0.30f)
    val progress = remember { Animatable(chartProgress(LocalAnimationsEnabled.current)) }
    LaunchedEffect(values) {
        if (progress.value < 1f) {
            progress.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
        }
    }
    val maxValue = values.max()

    Column(modifier = modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(chartHeight)
        ) {
            if (maxValue <= 0f) return@Canvas
            val gap = 8.dp.toPx()
            val barCount = values.size
            val barWidth = (size.width - gap * (barCount - 1)) / barCount
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            values.forEachIndexed { index, value ->
                val barHeight = (value / maxValue) * size.height * progress.value
                val x = index * (barWidth + gap)
                drawRoundRect(
                    color = if (index == highlightIndex) primary else muted,
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )
            }
        }
        if (labels.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.xs))
            Row(Modifier.fillMaxWidth()) {
                labels.forEach { label ->
                    Text(
                        label,
                        Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Donut chart with an optional composable center (for totals). Segments are
 * drawn as arcs with a small gap and a single sweep reveal animation.
 */
@Composable
fun MEJDonutChart(
    segments: List<DonutSegment>,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 14.dp,
    centerContent: @Composable BoxScope.() -> Unit = {}
) {
    val total = segments.fold(0f) { acc, segment -> acc + segment.value }
    val progress = remember { Animatable(chartProgress(LocalAnimationsEnabled.current)) }
    LaunchedEffect(segments) {
        if (progress.value < 1f) {
            progress.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            if (total <= 0f) return@Canvas
            val strokePx = strokeWidth.toPx()
            val diameter = minFloat(size.width, size.height) - strokePx
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val gapDegrees = 3f
            var startAngle = -90f
            segments.forEach { segment ->
                val sweep = (segment.value / total) * 360f * progress.value
                drawArc(
                    color = segment.color,
                    startAngle = startAngle + gapDegrees / 2f,
                    sweepAngle = (sweep - gapDegrees).coerceAtLeast(1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                startAngle += sweep
            }
        }
        centerContent()
    }
}
