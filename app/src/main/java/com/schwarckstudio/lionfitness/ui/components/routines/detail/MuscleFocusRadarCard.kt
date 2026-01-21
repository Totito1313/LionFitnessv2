package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Colores por grupo muscular para el Radar Chart
 */
object MuscleGroupColors {
    fun getColor(muscleGroup: MuscleGroup, primary: Color = Color(0xFF6366F1), secondary: Color = Color.Gray): Color {
        return when (muscleGroup) {
            MuscleGroup.CHEST -> Color(0xFFE53935)      // Rojo
            MuscleGroup.BACK -> Color(0xFF1E88E5)       // Azul
            MuscleGroup.LEGS -> Color(0xFF43A047)       // Verde
            MuscleGroup.SHOULDERS -> Color(0xFFFF9800)  // Naranja
            MuscleGroup.BICEPS -> Color(0xFF8E24AA)     // Púrpura
            MuscleGroup.TRICEPS -> Color(0xFFD81B60)    // Rosa
            MuscleGroup.ABS -> Color(0xFF00ACC1)        // Cyan
            MuscleGroup.CARDIO -> Color(0xFFFFB300)     // Ámbar
            MuscleGroup.FULL_BODY -> primary
            MuscleGroup.OTHER -> secondary
        }
    }
}

data class MuscleFocusData(
    val label: String,
    val value: Float, // 0-1 normalized
    val color: Color
)

/**
 * Tarjeta con Radar Chart para visualizar enfoque muscular.
 * Usa nombres reales de targets y colores basados en su grupo muscular padre.
 */
@Composable
fun MuscleFocusRadarCard(
    muscleFocus: Map<String, Float>,
    title: String = "Enfoque Muscular",
    showLegend: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Capture colors outside standard lambda to avoid @Composable invocation issues
    val primaryColor = LionTheme.colors.Primary
    val secondaryColor = LionTheme.colors.TextSecondary

    // Convert map to data points
    val dataPoints = remember(muscleFocus) {
        muscleFocus.mapNotNull { (key, value) ->
            if (value > 0.01f) {
                // Use the key as the label (capitalized)
                val label = key.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
                
                // Try to find parent group for color
                val parentGroup = MuscleGroup.parse(key)
                val color = if (parentGroup != MuscleGroup.OTHER) {
                    MuscleGroupColors.getColor(parentGroup, primaryColor, secondaryColor)
                } else {
                    // Generate a consistent color for 'Other' items based on name hash
                    val hash = key.hashCode()
                    Color(
                        red = (hash and 0xFF) / 255f,
                        green = ((hash shr 8) and 0xFF) / 255f,
                        blue = ((hash shr 16) and 0xFF) / 255f
                    ).copy(alpha = 1f)
                }
                
                MuscleFocusData(label, value, color)
            } else null
        }.sortedByDescending { it.value } // Sort by importance
         .take(6) // Limit to top 6 to avoid overcrowding the radar
    }
    
    if (dataPoints.isEmpty()) return
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LionTheme.colors.CardBackground)
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = LionTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary
            )
            
            // Radar Chart
            RadarChart(
                data = dataPoints,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(8.dp)
            )
            
            // Legend
            if (showLegend) {
                MuscleLegend(data = dataPoints)
            }
        }
    }
}

@Composable
private fun RadarChart(
    data: List<MuscleFocusData>,
    modifier: Modifier = Modifier
) {
    val gridColor = LionTheme.colors.TextSecondary.copy(alpha = 0.2f)
    val labelColor = LionTheme.colors.TextSecondary
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(centerX, centerY) * 0.75f
        val angleStep = (2 * PI / data.size).toFloat()
        
        // Draw grid circles (3 levels)
        for (level in 1..3) {
            val levelRadius = radius * (level / 3f)
            drawCircle(
                color = gridColor,
                radius = levelRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        
        // Draw axis lines
        data.forEachIndexed { index, _ ->
            val angle = -PI.toFloat() / 2 + index * angleStep
            val endX = centerX + radius * cos(angle)
            val endY = centerY + radius * sin(angle)
            
            drawLine(
                color = gridColor,
                start = Offset(centerX, centerY),
                end = Offset(endX, endY),
                strokeWidth = 1.dp.toPx()
            )
        }
        
        // Draw data polygon with color per segment
        val path = Path()
        data.forEachIndexed { index, point ->
            val angle = -PI.toFloat() / 2 + index * angleStep
            val r = radius * point.value.coerceIn(0f, 1f)
            val x = centerX + r * cos(angle)
            val y = centerY + r * sin(angle)
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()
        
        // Fill
        drawPath(
            path = path,
            color = Color(0xFF6366F1).copy(alpha = 0.2f) // Primary fill
        )
        
        // Stroke
        drawPath(
            path = path,
            color = Color(0xFF6366F1),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        
        // Draw colored dots at data points
        data.forEachIndexed { index, point ->
            val angle = -PI.toFloat() / 2 + index * angleStep
            val r = radius * point.value.coerceIn(0f, 1f)
            val x = centerX + r * cos(angle)
            val y = centerY + r * sin(angle)
            
            // Get color for this muscle group
            val dotColor = point.color
            
            // Outer circle (color)
            drawCircle(
                color = dotColor,
                radius = 6.dp.toPx(),
                center = Offset(x, y)
            )
            // Inner circle (white)
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun MuscleLegend(
    data: List<MuscleFocusData>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Show in rows of 2-3
        data.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { item ->
                    LegendItem(
                        label = item.label,
                        percentage = (item.value * 100).toInt(),
                        color = item.color
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    label: String,
    percentage: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = "$label $percentage%",
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}
