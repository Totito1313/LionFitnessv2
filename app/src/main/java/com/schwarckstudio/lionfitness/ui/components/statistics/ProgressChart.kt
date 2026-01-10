package com.schwarckstudio.lionfitness.ui.components.statistics

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Progress Chart Component
 * Line chart for tracking progress over time
 */

data class ChartDataPoint(
    val label: String,
    val value: Float
)

@Composable
fun ProgressChart(
    title: String,
    data: List<ChartDataPoint>,
    unit: String = "",
    lineColor: Color = LionTheme.colors.AccentBlue,
    modifier: Modifier = Modifier
) {
    val maxValue = remember(data) { data.maxOfOrNull { it.value } ?: 1f }
    val minValue = remember(data) { data.minOfOrNull { it.value } ?: 0f }
    val range = (maxValue - minValue).coerceAtLeast(1f)
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(Radius.card))
            .padding(Spacing.lg)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = LionTypography.titleMedium,
                color = LionTheme.colors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            if (data.isNotEmpty()) {
                Text(
                    text = "${data.last().value.toInt()}$unit",
                    style = LionTypography.headlineMedium,
                    color = lineColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(Spacing.md))
        
        // Chart
        // Chart
        if (data.size >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val barSpacing = 4.dp.toPx()
                    val chartHeight = size.height
                    
                    val totalSpacing = barSpacing * (data.size - 1)
                    val barWidth = (width - totalSpacing - 40.dp.toPx()) / data.size // Reserve space for Y-axis labels
                    
                    data.forEachIndexed { index, point ->
                        val x = index * (barWidth + barSpacing)
                        val barHeight = ((point.value - minValue) / range) * chartHeight
                        val y = chartHeight - barHeight
                        
                        // Draw Bar
                        drawRoundRect(
                            color = lineColor,
                            topLeft = Offset(x, y),
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                        )
                        
                        // Draw track (optional background for bar, matching "battery" look if needed, 
                        // but simple bar chart for now just renders the active part)
                    }
                }
                
                // Y-axis labels (Right side)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .height(120.dp), // Match chart height roughly
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${maxValue.toInt()}",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                     Text(
                        text = "${(maxValue + minValue).div(2).toInt()}",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                    Text(
                        text = "${minValue.toInt()}",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
            
            // X-axis labels using Row for even distribution
            // We can't perfectly align X-axis with Canvas bars if we use Row with SpaceBetween if bars are dynamic width
            // Better to draw X labels in Canvas or use a custom Layout. 
            // For simplicity/robustness, let's keep specific start/end labels or drawn in canvas.
            // Reference image shows "12 a. m." ........ "12 p. m."
            // Let's just show First and Last label for cleaner look if many points.
             Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 40.dp), // Match Y-axis reservation
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = data.first().label,
                    style = LionTypography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
                if (data.size > 1) {
                    Text(
                        text = data.last().label,
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Datos insuficientes",
                    style = LionTypography.bodyMedium,
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewProgressChart() {
    val sampleData = listOf(
        ChartDataPoint("Sem 1", 65f),
        ChartDataPoint("Sem 2", 67f),
        ChartDataPoint("Sem 3", 66f),
        ChartDataPoint("Sem 4", 68f),
        ChartDataPoint("Sem 5", 70f),
        ChartDataPoint("Sem 6", 72f)
    )
    
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            ProgressChart(
                title = "Peso Corporal",
                data = sampleData,
                unit = " kg",
                lineColor = LionTheme.colors.AccentBlue
            )
        }
    }
}
