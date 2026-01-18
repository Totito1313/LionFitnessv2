package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.unit.sp

data class RadarDataPoint(
    val label: String,
    val value: Float // 0.0 - 1.0 (Normalized relative to max scale)
)

/**
 * Reusable Radar Chart Component.
 * Supports an optional "Ghost" dataset (expected values) derived from an active routine.
 */
@Composable
fun RadarChart(
    data: List<RadarDataPoint>,
    ghostData: List<RadarDataPoint>? = null,
    modifier: Modifier = Modifier
) {
    val gridColor = LionTheme.colors.TextSecondary.copy(alpha = 0.3f)
    val labelColor = LionTheme.colors.TextSecondary

    // Actual Data Colors (Striking)
    val actualFillColor = LionTheme.colors.Primary.copy(alpha = 0.3f)
    val actualStrokeColor = LionTheme.colors.Primary

    // Ghost Data Colors (Subtle/Dashed)
    val ghostStrokeColor = LionTheme.colors.TextSecondary.copy(alpha = 0.5f)
    // No fill for ghost, or very subtle
    // val ghostFillColor = LionTheme.colors.TextSecondary.copy(alpha = 0.05f) 

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            // Internal padding to leave room for labels
            val chartPadding = 48.dp.toPx() 
            val center = Offset(size.width / 2, size.height / 2)
            // Radius is constrained by the smallest dimension minus padding
            val radius = (size.minDimension - chartPadding * 2) / 2
            val angleStep = (2 * PI / data.size).toFloat()

            // 1. Draw grid circles
            for (level in 1..4) {
                val r = radius * level / 4
                drawCircle(
                    color = gridColor,
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 2. Draw axis lines
            data.forEachIndexed { index, _ ->
                val angle = -PI.toFloat() / 2 + index * angleStep
                val endX = center.x + radius * cos(angle)
                val endY = center.y + radius * sin(angle)
                drawLine(
                    color = gridColor,
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Helper to create path from points
            fun createPath(points: List<RadarDataPoint>): Path {
                val path = Path()
                points.forEachIndexed { index, point ->
                    val angle = -PI.toFloat() / 2 + index * angleStep
                    val r = radius * point.value.coerceIn(0f, 1f) // Ensure bounds
                    val x = center.x + r * cos(angle)
                    val y = center.y + r * sin(angle)
                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }
                path.close()
                return path
            }

            // 3. Draw Ghost Data (Background Layer)
            if (ghostData != null && ghostData.size == data.size) {
                val ghostPath = createPath(ghostData)
                
                // Dashed Stroke for ghost
                drawPath(
                    path = ghostPath,
                    color = ghostStrokeColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                )
            }

            // 4. Draw Actual Data (Foreground Layer)
            val actualPath = createPath(data)
            
            // Fill
            drawPath(
                path = actualPath,
                color = actualFillColor
            )

            // Stroke
            drawPath(
                path = actualPath,
                color = actualStrokeColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            
            // 5. Draw Labels (Canvas Text)
            val textPaint = Paint().apply {
                color = labelColor.toArgb()
                textSize = 9.sp.toPx()
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                typeface = Typeface.DEFAULT
            }
            
            val fontMetrics = textPaint.fontMetrics
            val textYOffset = -(fontMetrics.ascent + fontMetrics.descent) / 2
            
            // Push labels out slightly from the grid
            val labelRadius = radius + 15.dp.toPx()

            drawIntoCanvas { canvas ->
                data.forEachIndexed { index, point ->
                    val angle = -PI.toFloat() / 2 + index * angleStep
                    val x = center.x + labelRadius * cos(angle)
                    val y = center.y + labelRadius * sin(angle)
                    
                    canvas.nativeCanvas.drawText(
                        point.label,
                        x,
                        y + textYOffset,
                        textPaint
                    )
                }
            }
        }
    }
}
