package com.schwarckstudio.lionfitness.ui.screens.workouts

import android.content.Intent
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.common.EmptyState
import com.schwarckstudio.lionfitness.ui.components.navigation.WorkoutFloatingToolbar
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutExerciseSummary
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryCard
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

/**
 * Workouts Screen
 * Training history with completed workouts
 */
@Composable
fun WorkoutsScreen(
    onNavigateToWorkout: (String) -> Unit = {},
    onStartEmptyWorkout: () -> Unit = {},
    onRepeatWorkout: (String) -> Unit = {},
    onCreateRoutineFromWorkout: (exerciseIds: List<String>) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: WorkoutsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hazeState = remember { HazeState() }
    val context = LocalContext.current
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    
    // Handle ViewModel events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is WorkoutsEvent.NavigateToActiveWorkout -> {
                    if (event.sessionId != null) {
                        onRepeatWorkout(event.sessionId)
                    } else {
                        onStartEmptyWorkout()
                    }
                }
                is WorkoutsEvent.NavigateToCreateRoutine -> {
                    onCreateRoutineFromWorkout(event.exerciseIds)
                }
                is WorkoutsEvent.ShareWorkout -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, event.shareText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Compartir entrenamiento"))
                }
                is WorkoutsEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                // ShowDeleteConfirmation handled by state
            }
        }
    }

        
    val hasAnyWorkouts = uiState.thisWeekWorkouts.isNotEmpty() || 
                         uiState.lastWeekWorkouts.isNotEmpty() || 
                         uiState.olderWorkouts.isNotEmpty()
        
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        androidx.compose.material3.SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 110.dp)
        )
        if (uiState.deleteConfirmationSessionId != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { viewModel.dismissDelete() },
                title = { Text(stringResource(R.string.common_delete), color = LionTheme.colors.TextPrimary) },
                text = { Text("¿Estás seguro de que quieres eliminar este entrenamiento? Esta acción no se puede deshacer.", color = LionTheme.colors.TextSecondary) },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = { viewModel.confirmDelete() }) {
                        Text(stringResource(R.string.common_delete), color = LionTheme.colors.AccentRed)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { viewModel.dismissDelete() }) {
                        Text(stringResource(R.string.common_cancel), color = LionTheme.colors.TextSecondary)
                    }
                },
                containerColor = LionTheme.colors.CardBackground,
                titleContentColor = LionTheme.colors.TextPrimary,
                textContentColor = LionTheme.colors.TextSecondary
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .haze(hazeState)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
        ) {
            // Spacer for TopBar
            Spacer(modifier = Modifier.height(100.dp))
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            if (!hasAnyWorkouts) {
                EmptyState(
                    icon = Icons.Default.FitnessCenter,
                    title = stringResource(R.string.workouts_empty_title),
                    description = stringResource(R.string.workouts_empty_desc)
                )
            } else {
                // This Week Section
                if (uiState.thisWeekWorkouts.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.workouts_this_week),
                        style = MaterialTheme.typography.headlineMedium,
                        color = LionTheme.colors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(Spacing.md))
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        uiState.thisWeekWorkouts.forEach { workout ->
                            WorkoutHistoryCard(
                                workout = workout,
                                onClick = { onNavigateToWorkout(workout.id) },
                                onRepeatClick = { viewModel.repeatWorkout(workout.id) },
                                onEditClick = { /* TODO: Edit functionality */ },
                                onDeleteClick = { viewModel.requestDelete(workout.id) },
                                onShareClick = { viewModel.shareWorkout(workout.id) },
                                onCreateRoutineClick = { viewModel.createRoutineFromWorkout(workout.id) }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(Spacing.sectionGap))
                }
                
                // Last Week Section
                if (uiState.lastWeekWorkouts.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.workouts_last_week),
                        style = MaterialTheme.typography.headlineMedium,
                        color = LionTheme.colors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(Spacing.md))
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        uiState.lastWeekWorkouts.forEach { workout ->
                            WorkoutHistoryCard(
                                workout = workout,
                                onClick = { onNavigateToWorkout(workout.id) },
                                onRepeatClick = { viewModel.repeatWorkout(workout.id) },
                                onEditClick = { /* TODO: Edit functionality */ },
                                onDeleteClick = { viewModel.requestDelete(workout.id) },
                                onShareClick = { viewModel.shareWorkout(workout.id) },
                                onCreateRoutineClick = { viewModel.createRoutineFromWorkout(workout.id) }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(Spacing.sectionGap))
                }
                
                // Older Workouts Section
                if (uiState.olderWorkouts.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.workouts_older),
                        style = MaterialTheme.typography.headlineMedium,
                        color = LionTheme.colors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(Spacing.md))
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        uiState.olderWorkouts.forEach { workout ->
                            WorkoutHistoryCard(
                                workout = workout,
                                onClick = { onNavigateToWorkout(workout.id) },
                                onRepeatClick = { viewModel.repeatWorkout(workout.id) },
                                onEditClick = { /* TODO: Edit functionality */ },
                                onDeleteClick = { viewModel.requestDelete(workout.id) },
                                onShareClick = { viewModel.shareWorkout(workout.id) },
                                onCreateRoutineClick = { viewModel.createRoutineFromWorkout(workout.id) }
                            )
                        }
                    }
                }
            }
            
            // Bottom padding for navbar
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }
        
        // Floating Toolbar - Bottom Left
        WorkoutFloatingToolbar(
            hazeState = hazeState,
            onStartEmptyWorkout = { viewModel.startEmptyWorkout() },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = Spacing.md, bottom = Spacing.massive + Spacing.xxxl)
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PreviewWorkoutsScreen() {
    LionFitnessTheme {
        WorkoutsScreenPreviewContent()
    }
}

@Composable
private fun WorkoutsScreenPreviewContent() {
    val sampleWorkouts = listOf(
        WorkoutHistoryData(
            id = "1",
            routineName = "Push Day",
            date = "4 de Enero, 2026",
            durationMinutes = 58,
            activeMinutes = 45,
            exerciseCount = 6,
            volumeKg = "4.5k",
            caloriesBurned = 320,
            accentColor = Color(0xFF6366F1),
            isPr = true,
            prCount = 2,
            muscleGroups = listOf("Pecho", "Hombro", "Tríceps"),
            exercises = listOf(
                WorkoutExerciseSummary("1", "Press Banca", 4, 32, 80.0),
                WorkoutExerciseSummary("2", "Press Inclinado", 3, 24, 60.0)
            )
        ),
        WorkoutHistoryData(
            id = "2",
            routineName = "Pull Day",
            date = "3 de Enero, 2026",
            durationMinutes = 52,
            activeMinutes = 40,
            exerciseCount = 6,
            volumeKg = "3.8k",
            caloriesBurned = 290,
            accentColor = Color(0xFFEC4899),
            muscleGroups = listOf("Espalda", "Bíceps")
        )
    )
    
    val hazeState = remember { HazeState() }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .haze(hazeState)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
        ) {
            Spacer(modifier = Modifier.height(100.dp))
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            Text(
                text = "Esta Semana",
                style = MaterialTheme.typography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                sampleWorkouts.forEach { workout ->
                    WorkoutHistoryCard(workout = workout)
                }
            }
            
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }
        
        WorkoutFloatingToolbar(
            hazeState = hazeState,
            onStartEmptyWorkout = {},
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = Spacing.md, bottom = Spacing.massive + Spacing.xxxl)
        )
    }
}
