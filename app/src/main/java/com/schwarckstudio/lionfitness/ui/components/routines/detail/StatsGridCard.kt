package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography

/**
 * Representa un elemento de estadística individual
 */
data class StatItem(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val trendIndicator: TrendIndicator? = null,
    val accentColor: Color? = null
)

enum class TrendIndicator {
    UP,
    DOWN,
    NEUTRAL
}

/**
 * Grid de estadísticas para pantallas de detalle.
 * Muestra 2-3 columnas dependiendo del número de items.
 */
@Composable
fun StatsGridCard(
    stats: List<StatItem>,
    columns: Int = 3,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LionTheme.colors.CardBackground)
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            stats.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { stat ->
                        StatGridItem(
                            stat = stat,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill empty space if row is not complete
                    repeat(columns - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatGridItem(
    stat: StatItem,
    modifier: Modifier = Modifier
) {
    val accentColor = stat.accentColor ?: LionTheme.colors.Primary
    
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(LionTheme.colors.SurfaceVariant.copy(alpha = 0.5f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Icon
        Icon(
            imageVector = stat.icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        
        // Value
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stat.value,
                style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary
            )
            
            // Trend indicator
            stat.trendIndicator?.let { trend ->
                val trendColor = when (trend) {
                    TrendIndicator.UP -> LionTheme.colors.AccentGreen
                    TrendIndicator.DOWN -> LionTheme.colors.Error
                    TrendIndicator.NEUTRAL -> LionTheme.colors.TextSecondary
                }
                val trendText = when (trend) {
                    TrendIndicator.UP -> "↑"
                    TrendIndicator.DOWN -> "↓"
                    TrendIndicator.NEUTRAL -> "→"
                }
                Text(
                    text = trendText,
                    style = LionTypography.labelSmall,
                    color = trendColor
                )
            }
        }
        
        // Label
        Text(
            text = stat.label,
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}

/**
 * Row simple de estadísticas (para compatibilidad con diseño actual)
 */
@Composable
fun StatsRow(
    stats: List<StatItem>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        stats.forEach { stat ->
            DetailStatCard(
                label = stat.label,
                value = stat.value,
                icon = stat.icon,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
