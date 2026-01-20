package com.schwarckstudio.lionfitness.ui.components.workouts

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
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
    val dayOfWeek: String, // Kept for compatibility, though not explicitly in new design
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
    onMoreClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(LionTheme.colors.CardBackground)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left - Icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(workout.accentColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
             Icon(
                imageVector = Icons.Filled.DirectionsRun,
                contentDescription = null,
                tint = workout.accentColor,
                modifier = Modifier.size(24.dp)
            )
        }

        // Center - Info
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = workout.routineName,
                style = LionTypography.titleMedium.copy(fontSize = 16.sp),
                color = LionTheme.colors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Text(
                text = workout.date,
                style = LionTypography.bodySmall,
                color = LionTheme.colors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Stats Container
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(64.dp))
                .background(LionTheme.colors.Background)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = SamsungIcons.TimeOutline,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary, // AccentBlue? No, design usually gray
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${workout.durationMinutes} ${stringResource(R.string.history_card_min_unit)}",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
                
                // Calories
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = LionTheme.colors.AccentOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${workout.caloriesBurned} ${stringResource(R.string.history_card_kcal_unit)}",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
            
             Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        // More Options
         Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(LionTheme.colors.Background)
                .clickable { onMoreClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.content_desc_more_options),
                tint = LionTheme.colors.TextPrimary
            )
        }
    }
}

@Preview
@Composable
private fun PreviewWorkoutHistoryCard() {
    LionFitnessTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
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
