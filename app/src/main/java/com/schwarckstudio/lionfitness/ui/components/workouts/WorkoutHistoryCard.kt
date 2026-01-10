package com.schwarckstudio.lionfitness.ui.components.workouts

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Workout History Card Component
 * Displays a completed workout with stats
 */

data class WorkoutHistoryData(
    val id: String,
    val routineName: String,
    val date: String,
    val dayOfWeek: String,
    val durationMinutes: Int,
    val exerciseCount: Int,
    val setCount: Int,
    val volumeKg: Int,
    val caloriesBurned: Int,
    val accentColor: Color
)

@Composable
fun WorkoutHistoryCard(
    workout: WorkoutHistoryData,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(Radius.card),
                spotColor = LionTheme.colors.ShadowColorLight
            )
            .background(LionTheme.colors.CardBackground, RoundedCornerShape(Radius.card))
            .clip(RoundedCornerShape(Radius.card))
            .clickable { onClick() }
            .padding(Spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left side - Date indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(50.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    workout.accentColor.copy(alpha = 0.2f),
                                    workout.accentColor.copy(alpha = 0.1f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = workout.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = workout.dayOfWeek,
                    style = LionTypography.labelSmall,
                    color = LionTheme.colors.TextSecondary
                )
            }
            
            Spacer(modifier = Modifier.width(Spacing.md))
            
            // Center - Workout info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = workout.routineName,
                    style = LionTypography.titleMedium,
                    color = LionTheme.colors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = workout.date,
                    style = LionTypography.bodySmall,
                    color = LionTheme.colors.TextSecondary
                )
                
                Spacer(modifier = Modifier.height(Spacing.xs))
                
                // Stats row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg)
                ) {
                    WorkoutStat(
                        icon = Icons.Default.Timer,
                        value = "${workout.durationMinutes}min"
                    )
                    WorkoutStat(
                        icon = Icons.Default.FitnessCenter,
                        value = "${workout.setCount} sets"
                    )
                    WorkoutStat(
                        icon = Icons.Default.LocalFireDepartment,
                        value = "${workout.caloriesBurned}"
                    )
                }
            }
            
            // Right side - Arrow
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.padding(top = Spacing.sm)
            )
        }
    }
}

@Composable
private fun WorkoutStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = LionTheme.colors.TextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = value,
            style = LionTypography.labelSmall,
            color = LionTheme.colors.TextSecondary
        )
    }
}

@Preview
@Composable
private fun PreviewWorkoutHistoryCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LionTheme.colors.Background)
                .padding(16.dp)
        ) {
            WorkoutHistoryCard(
                workout = WorkoutHistoryData(
                    id = "1",
                    routineName = "Push Day",
                    date = "4 de Enero, 2026",
                    dayOfWeek = "Sáb",
                    durationMinutes = 58,
                    exerciseCount = 6,
                    setCount = 24,
                    volumeKg = 4500,
                    caloriesBurned = 320,
                    accentColor = Color(0xFF6366F1)
                )
            )
        }
    }
}
