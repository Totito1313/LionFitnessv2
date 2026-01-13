package com.schwarckstudio.lionfitness.ui.components.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons

/**
 * Data class for achievement items
 */
data class AchievementData(
    val title: String,
    val subtitle: String,
    val progress: Float, // 0.0 - 1.0
    val progressColor: Color,
    val icon: ImageVector,
    val iconBgColor: Color
)

/**
 * Weekly achievements list section
 */
@Composable
fun WeeklyAchievementsList(
    achievements: List<AchievementData>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "Logros Semanales",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = "Destacados",
                style = MaterialTheme.typography.bodyMedium,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            achievements.forEach { item ->
                AchievementCard(item)
            }
        }
    }
}

/**
 * Individual achievement card
 */
@Composable
fun AchievementCard(item: AchievementData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(item.iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.progressColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${(item.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Mini Progress
                Canvas(modifier = Modifier.width(40.dp).height(4.dp)) {
                    drawRoundRect(
                        color = Color.LightGray.copy(alpha=0.3f),
                        size = size,
                        cornerRadius = CornerRadius(100f)
                    )
                    drawRoundRect(
                        color = item.progressColor,
                        size = Size(size.width * item.progress, size.height),
                        cornerRadius = CornerRadius(100f)
                    )
                }
            }
        }
    }
}

// --- PREVIEWS ---

@Preview(showBackground = true)
@Composable
private fun PreviewWeeklyAchievementsList() {
    LionFitnessTheme {
        WeeklyAchievementsList(
            achievements = listOf(
                AchievementData(
                    "Calorías Totales",
                    "1,240 kcal quemadas",
                    0.85f,
                    Color(0xFFFF9500),
                    Icons.Rounded.LocalFireDepartment,
                    Color(0xFFFFF3E0)
                ),
                AchievementData(
                    "Tiempo Activo",
                    "4h 30m esta semana",
                    0.60f,
                    Color(0xFF2196F3),
                    SamsungIcons.Time,
                    Color(0xFFE3F2FD)
                ),
                AchievementData(
                    "Intensidad Media",
                    "135 bpm promedio",
                    0.92f,
                    Color(0xFF00BFA5),
                    SamsungIcons.Bolt,
                    Color(0xFFE0F2F1)
                )
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewAchievementCard() {
    LionFitnessTheme {
        AchievementCard(
            item = AchievementData(
                "Calorías Totales",
                "1,240 kcal quemadas",
                0.85f,
                Color(0xFFFF9500),
                Icons.Rounded.LocalFireDepartment,
                Color(0xFFFFF3E0)
            )
        )
    }
}
