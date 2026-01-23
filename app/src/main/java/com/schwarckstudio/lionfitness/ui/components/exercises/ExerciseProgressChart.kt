package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun ExerciseProgressChart(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = stringResource(R.string.exercise_load_progress),
                style = LionTypography.bodyLarge,
                color = LionTheme.colors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Mock Chart Drawing
            // Fix: Access color in Composable context, not inside Canvas draw block
            val strokeColor = LionTheme.colors.TextPrimary

            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                
                // Mock points (normalized 0-1)
                val points = listOf(0.4f, 0.45f, 0.45f, 0.45f, 0.5f, 0.5f, 0.5f, 0.55f, 0.55f, 0.55f)
                
                if (points.isEmpty()) return@Canvas

                val path = Path()
                val stepX = width / (points.size - 1)
                
                // Move to start
                path.moveTo(0f, height * (1 - points[0]))
                
                // Draw curve
                points.forEachIndexed { index, point ->
                    if (index == 0) return@forEachIndexed
                    val x = index * stepX
                    val y = height * (1 - point)
                    
                    val prevX = (index - 1) * stepX
                    val prevY = height * (1 - points[index - 1])
                    
                    // Bezier control point for smoothing
                    val controlX1 = prevX + (x - prevX) / 2
                    val controlX2 = prevX + (x - prevX) / 2
                    
                    path.cubicTo(controlX1, prevY, controlX2, y, x, y)
                }

                // Draw Stroke
                drawPath(
                    path = path,
                    color = strokeColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw Gradient Fill
                val fillPath = Path()
                fillPath.addPath(path)
                fillPath.lineTo(width, height)
                fillPath.lineTo(0f, height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            strokeColor.copy(alpha = 0.1f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = height
                    )
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewExerciseChart() {
    LionFitnessTheme {
        Box(Modifier.padding(16.dp)) {
            ExerciseProgressChart()
        }
    }
}
