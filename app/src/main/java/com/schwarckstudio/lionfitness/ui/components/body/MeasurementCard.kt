package com.schwarckstudio.lionfitness.ui.components.body

import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.LionTextStyles
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Body Measurement Card Component
 */

data class MeasurementData(
    val name: String,
    val value: Float,
    val unit: String,
    val previousValue: Float? = null,
    val lastUpdated: String
)

@Composable
fun MeasurementCard(
    measurement: MeasurementData,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val trend = if (measurement.previousValue != null) {
        measurement.value - measurement.previousValue
    } else null
    
    Box(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(Radius.card),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(Radius.card))
            .clickable { onClick() }
            .padding(Spacing.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = measurement.name,
                    style = LionTypography.bodyMedium,
                    color = LionTheme.colors.TextSecondary
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${measurement.value}",
                        style = LionTextStyles.StatValue,
                        color = LionTheme.colors.TextPrimary
                    )
                    Text(
                        text = measurement.unit,
                        style = LionTypography.bodyMedium,
                        color = LionTheme.colors.TextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Text(
                    text = measurement.lastUpdated,
                    style = LionTypography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            // Trend indicator
            if (trend != null) {
                val (icon, color) = when {
                    trend > 0 -> Icons.Default.TrendingUp to LionTheme.colors.AccentGreen
                    trend < 0 -> Icons.Default.TrendingDown to LionTheme.colors.AccentRed
                    else -> Icons.Default.TrendingFlat to LionTheme.colors.TextSecondary
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "${if (trend > 0) "+" else ""}${String.format("%.1f", trend)}",
                        style = LionTypography.labelMedium,
                        color = color,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun AddMeasurementCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = LionTheme.colors.Primary.copy(alpha = 0.05f),
                shape = RoundedCornerShape(Radius.card)
            )
            .clickable { onClick() }
            .padding(Spacing.lg),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary
            )
            Text(
                text = title,
                style = LionTypography.bodyMedium,
                color = LionTheme.colors.TextSecondary
            )
        }
    }
}

@Preview
@Composable
private fun PreviewMeasurementCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            MeasurementCard(
                measurement = MeasurementData(
                    name = "Peso",
                    value = 70.5f,
                    unit = "kg",
                    previousValue = 71.2f,
                    lastUpdated = "Actualizado hoy"
                )
            )
        }
    }
}

@Preview
@Composable
private fun PreviewAddMeasurementCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            AddMeasurementCard(
                title = "Agregar medida",
                onClick = {}
            )
        }
    }
}
