package com.schwarckstudio.lionfitness.ui.screens.workouts

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.common.EmptyState
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryCard
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Workouts Screen
 * Training history with completed workouts
 */
@Composable
fun WorkoutsScreen(
    onNavigateToWorkout: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sampleWorkouts = remember { generateSampleWorkouts() }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
        ) {

            
            // Spacer for TopBar
            Spacer(modifier = Modifier.height(100.dp))

            Spacer(modifier = Modifier.height(Spacing.lg))
            
            if (sampleWorkouts.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.FitnessCenter,
                    title = stringResource(R.string.workouts_empty_title),
                    description = stringResource(R.string.workouts_empty_desc)
                )
            } else {
                // Group workouts by month/week
                Text(
                    text = stringResource(R.string.workouts_this_week),
                    style = MaterialTheme.typography.headlineMedium,
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    sampleWorkouts.take(3).forEach { workout ->
                        WorkoutHistoryCard(
                            workout = workout,
                            onClick = { onNavigateToWorkout(workout.id) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(Spacing.sectionGap))
                
                Text(
                    text = stringResource(R.string.workouts_last_week),
                    style = MaterialTheme.typography.headlineMedium,
                    color = LionTheme.colors.TextPrimary
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    sampleWorkouts.drop(3).forEach { workout ->
                        WorkoutHistoryCard(
                            workout = workout,
                            onClick = { onNavigateToWorkout(workout.id) }
                        )
                    }
                }
            }
            
            // Bottom padding for navbar
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }
    }
}

private fun generateSampleWorkouts(): List<WorkoutHistoryData> {
    return listOf(
        WorkoutHistoryData(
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
        ),
        WorkoutHistoryData(
            id = "2",
            routineName = "Pull Day",
            date = "3 de Enero, 2026",
            dayOfWeek = "Vie",
            durationMinutes = 52,
            exerciseCount = 6,
            setCount = 22,
            volumeKg = 3800,
            caloriesBurned = 290,
            accentColor = Color(0xFFEC4899)
        ),
        WorkoutHistoryData(
            id = "3",
            routineName = "Leg Day",
            date = "1 de Enero, 2026",
            dayOfWeek = "Mié",
            durationMinutes = 65,
            exerciseCount = 7,
            setCount = 28,
            volumeKg = 5200,
            caloriesBurned = 380,
            accentColor = Color(0xFF10B981)
        ),
        WorkoutHistoryData(
            id = "4",
            routineName = "Push Day",
            date = "30 de Diciembre, 2025",
            dayOfWeek = "Lun",
            durationMinutes = 55,
            exerciseCount = 6,
            setCount = 24,
            volumeKg = 4400,
            caloriesBurned = 310,
            accentColor = Color(0xFF6366F1)
        ),
        WorkoutHistoryData(
            id = "5",
            routineName = "Pull Day",
            date = "28 de Diciembre, 2025",
            dayOfWeek = "Sáb",
            durationMinutes = 50,
            exerciseCount = 6,
            setCount = 22,
            volumeKg = 3700,
            caloriesBurned = 280,
            accentColor = Color(0xFFEC4899)
        )
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PreviewWorkoutsScreen() {
    LionFitnessTheme {
        WorkoutsScreen()
    }
}
