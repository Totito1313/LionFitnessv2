package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

@Composable
fun PerformanceGraph(
    data: List<Float>,
    accentColor: Color,
    modifier: Modifier = Modifier,
    emptyColor: Color = LionTheme.colors.TextSecondary.copy(alpha = 0.1f)
) {
    if (data.isEmpty()) return

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barWidth = size.width / (data.size * 1.5f + 0.5f)
            val spacing = barWidth * 0.5f
            val maxData = data.maxOrNull() ?: 1f
            val effectiveMax = if (maxData == 0f) 1f else maxData

            // Draw baseline
            drawLine(
                color = emptyColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2.dp.toPx()
            )

            data.forEachIndexed { index, value ->
                val normalizedHeight = (value / effectiveMax) * size.height
                val x = index * (barWidth + spacing)
                val top = size.height - normalizedHeight

                // Draw background bar (optional, makes it look more "filled")
                drawRoundRect(
                    color = emptyColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )

                // Draw data bar
                if (value > 0) {
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(x, top),
                        size = Size(barWidth, normalizedHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPerformanceGraph() {
    LionTheme.colors.run {
        PerformanceGraph(
            data = listOf(100f, 150f, 120f, 200f, 180f, 220f, 190f),
            accentColor = LionTheme.colors.AccentUser,
            modifier = Modifier.fillMaxWidth().height(100.dp)
        )
    }
}
