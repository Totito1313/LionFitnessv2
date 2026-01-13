package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

/**
 * Data point for volume chart
 */
data class VolumeDataPoint(
    val label: String,
    val value: Float,
    val color: Color = Color(0xFF636366)
)

/**
 * Weekly volume chart card with bar graph
 */
@Composable
fun VolumeChartCard(
    data: List<VolumeDataPoint>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Volumen Semanal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = "Total Kg levantados por grupo",
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(LionTheme.colors.Background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = LionTheme.colors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val maxVal = data.maxOfOrNull { it.value } ?: 1f
                
                data.forEach { point ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .weight(1f, fill = false)
                                .heightIn(min = 4.dp)
                                .fillMaxHeight((point.value / maxVal).coerceIn(0.05f, 1f))
                                .background(point.color, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

// --- PREVIEWS ---

@Preview(showBackground = true)
@Composable
private fun PreviewVolumeChartCard() {
    LionFitnessTheme {
        VolumeChartCard(
            data = listOf(
                VolumeDataPoint("Pecho", 12500f, Color.Black),
                VolumeDataPoint("Espalda", 14500f, Color(0xFF48484A)),
                VolumeDataPoint("Piernas", 16800f, Color(0xFF636366)),
                VolumeDataPoint("Hombros", 9200f, Color(0xFF8E8E93)),
                VolumeDataPoint("Brazos", 7500f, Color(0xFFAEAEB2))
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
