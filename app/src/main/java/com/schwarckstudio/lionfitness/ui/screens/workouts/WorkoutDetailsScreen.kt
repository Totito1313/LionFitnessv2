package com.schwarckstudio.lionfitness.ui.screens.workouts


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.workouts.PerformanceGraph
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutExerciseSummary
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.Spacing


@Composable
fun WorkoutDetailsScreen(
    sessionId: String,
    onNavigateBack: () -> Unit,
    hazeState: HazeState? = null,
    isActive: Boolean = true,
    viewModel: WorkoutsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Find the specific workout from the lists
    var workoutData by remember { mutableStateOf<WorkoutHistoryData?>(null) }
    
    LaunchedEffect(uiState, sessionId) {
        val found = uiState.thisWeekWorkouts.find { it.id == sessionId }
            ?: uiState.lastWeekWorkouts.find { it.id == sessionId }
            ?: uiState.olderWorkouts.find { it.id == sessionId }
        
        if (found != null) {
            workoutData = found
        }
    }

    // Configure TopBar - Only when active (prevents race conditions during navigation transitions)
    com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
        variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Detail,
        title = "Detalles",
        subtitle = workoutData?.let { "Entrenamiento: ${it.date}" },
        onBackClick = { onNavigateBack() },
        enabled = isActive
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        if (workoutData != null) {
            val workout = workoutData!!
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                // Spacer for Global TopBar
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }

                // Header Stats with Glass Effect
                item {
                    WorkoutDetailsHeader(workout, hazeState)
                }
                
                // Graph with Card Style
                item {
                    if (workout.performanceGraphData.isNotEmpty()) {
                        PerformanceSection(workout)
                    }
                }

                // Exercises List Section
                item {
                    Text(
                        text = "Ejercicios Realizados",
                        style = LionTypography.titleMedium,
                        color = LionTheme.colors.TextPrimary,
                        modifier = Modifier.padding(bottom = Spacing.sm, top = Spacing.sm)
                    )
                }

                items(workout.exercises) { exercise ->
                    WorkoutDetailsExerciseItem(exercise, workout.accentColor)
                }
                
                // Bottom Spacing
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LionTheme.colors.Primary)
            }
        }
    }
}

@Composable
fun WorkoutDetailsHeader(workout: WorkoutHistoryData, hazeState: HazeState?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .then(
                if (hazeState != null) {
                    // Modifier.hazeChild(state = hazeState, style = HazeStyle(backgroundColor = Color.Black, blurRadius = 20.dp, tint = HazeTint(Color.Black.copy(alpha = 0.2f))))
                    Modifier // Disabled due to native crash (SIGSEGV)
                } else Modifier
            )
            .background(LionTheme.colors.CardBackground.copy(alpha = 0.5f))
            .padding(vertical = Spacing.lg, horizontal = Spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatItem(
                icon = SamsungIcons.TimeOutline,
                value = "${workout.durationMinutes} min",
                label = "Duración",
                tint = LionTheme.colors.AccentBlue
            )
            StatItem(
                icon = Icons.Default.LocalFireDepartment,
                value = "${workout.caloriesBurned}",
                label = "Calorías",
                tint = LionTheme.colors.AccentOrange
            )
            StatItem(
                icon = SamsungIcons.EnergyScore,
                value = workout.volumeKg,
                label = "Volumen",
                tint = LionTheme.colors.AccentPurple
            )
            StatItem(
                icon = SamsungIcons.Star,
                value = "${workout.prCount}",
                label = "Récords",
                tint = LionTheme.colors.AccentUser
            )
        }
    }
}

@Composable
fun StatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = LionTypography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
            color = LionTheme.colors.TextPrimary
        )
        Text(
            text = label,
            style = LionTypography.labelSmall.copy(fontSize = 11.sp),
            color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
fun PerformanceSection(workout: WorkoutHistoryData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LionTheme.colors.CardBackground)
            .padding(Spacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = Spacing.md)
        ) {
            Icon(
                imageVector = SamsungIcons.EnergyScore,
                contentDescription = null,
                tint = LionTheme.colors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Rendimiento (Volumen Estimado)",
                style = LionTypography.labelSmall,
                color = LionTheme.colors.TextSecondary
            )
        }
        
        PerformanceGraph(
            data = workout.performanceGraphData,
            accentColor = workout.accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
    }
}

@Composable
fun WorkoutDetailsExerciseItem(exercise: WorkoutExerciseSummary, accentColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LionTheme.colors.CardBackground)
            .padding(Spacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp, 32.dp)
                    .background(accentColor, RoundedCornerShape(2.dp))
            )
            Column {
                Text(
                    text = exercise.name,
                    style = LionTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = LionTheme.colors.TextPrimary
                )
                if (exercise.maxWeight != null && exercise.maxWeight > 0) {
                     Text(
                        text = "1RM Est: ${exercise.maxWeight.toInt()} kg",
                        style = LionTypography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(Spacing.md))
        
        // Detailed Stats Row
        Row(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(LionTheme.colors.Background)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailStat(
                value = "${exercise.setsCompleted}",
                label = "Series"
            )
            Box(modifier = Modifier.size(1.dp, 20.dp).background(LionTheme.colors.CardBorder))
            DetailStat(
                value = "${exercise.totalReps}",
                label = "Reps"
            )
            Box(modifier = Modifier.size(1.dp, 20.dp).background(LionTheme.colors.CardBorder))
            DetailStat(
                value = "${(exercise.totalReps.toDouble() / exercise.setsCompleted.coerceAtLeast(1)).toInt()}",
                label = "Promedio"
            )
        }
    }
}

@Composable
fun DetailStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = LionTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = LionTheme.colors.TextPrimary
        )
        Text(
            text = label,
            style = LionTypography.labelSmall.copy(fontSize = 10.sp),
            color = LionTheme.colors.TextSecondary
        )
    }
}
