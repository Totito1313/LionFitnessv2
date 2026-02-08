package com.schwarckstudio.lionfitness.ui.screens.home

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.material3.Icon
import androidx.compose.foundation.border
import com.schwarckstudio.lionfitness.ui.components.home.FigmaHeatMap
import com.schwarckstudio.lionfitness.ui.components.home.FigmaRoutineDay
import com.schwarckstudio.lionfitness.ui.components.home.FigmaWeeklyRoutine
import com.schwarckstudio.lionfitness.ui.components.home.FigmaWeeklyRoutineSection
import com.schwarckstudio.lionfitness.ui.components.home.HeatMapDay
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryCard
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import com.schwarckstudio.lionfitness.ui.components.home.MissedWorkoutCard
import com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem
import com.schwarckstudio.lionfitness.ui.components.home.AIRoutinesGrid
import com.schwarckstudio.lionfitness.ui.components.home.QuickRoutinesGrid
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.LocalDate
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

/**
 * Home Screen - Figma Accurate Version (Complete)
 * Based on Figma node 4:832 "Inicio"
 * Includes: Missed workout, HeatMap, Weekly Routines, Quick Routines, Workout History
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToRoutine: (String) -> Unit = {},
    onStartWorkout: (String) -> Unit = {},
    onNavigateToAllRoutines: () -> Unit = {},
    onNavigateToActiveTraining: () -> Unit = {},
    onNavigateToCreateRoutine: () -> Unit = {},
    onNavigateToCreateWeeklyRoutine: () -> Unit = {},
    onNavigateToCreateProgram: () -> Unit = {},
    onNavigateToCreateAIRoutine: () -> Unit = {},
    onNavigateToWorkouts: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeRoutine by viewModel.activeWeeklyRoutine.collectAsState()
    
    // Collect new StateFlows
    val heatMapData by viewModel.heatMapData.collectAsState()
    val quickRoutines by viewModel.quickRoutines.collectAsState()

    val aiRoutines by viewModel.aiRoutines.collectAsState()
    val workoutHistory by viewModel.workoutHistory.collectAsState()

    // Localized strings
    val routinesLabel = stringResource(R.string.nav_routines)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        if (uiState is HomeUiState.Loading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = LionTheme.colors.Primary
            )
        } else {
            val scrollState = rememberScrollState()
            val topBarState = com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState.current
            var showCreateDialog by remember { androidx.compose.runtime.mutableStateOf(false) }
            
            // Pass scroll offset to TopBar for animation
            androidx.compose.runtime.LaunchedEffect(scrollState.value) {
                topBarState.scrollOffset = scrollState.value.toFloat()
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // TopBar Overlay Spacer
                Spacer(modifier = Modifier.height(Spacing.massive + Spacing.lg))
                Spacer(modifier = Modifier.height(40.dp))
                
                // Missed Workout Card (Placeholder logic for now)
                val hasMissedWorkout = remember { false } // TODO: Connect to VM
                if (hasMissedWorkout) {
                    MissedWorkoutCard(
                        routineName = stringResource(R.string.home_missed_workout),
                        onStartWorkout = { onStartWorkout("missed") },
                        onPostpone = { onNavigateToActiveTraining() },
                        onDismiss = { /* dismiss */ },
                        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
                
                // Heat Map Section
                FigmaHeatMap(
                    data = heatMapData,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Weekly Routine Section
                // Persistent Title
                Text(
                    text = "Próxima rutina",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LionTheme.colors.TextPrimary,
                    modifier = Modifier.padding(start = Spacing.screenHorizontal)
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                if (activeRoutine != null) {
                    FigmaWeeklyRoutineSection(
                        routines = listOf(activeRoutine!!),
                        onRoutineClick = onNavigateToRoutine,
                        onCreateRoutineClick = onNavigateToCreateRoutine,
                        onActivateWeeklyClick = { /* TODO: Implement logic */ }
                    )
                     Spacer(modifier = Modifier.height(24.dp))
                } else {
                     // Empty State (Redesigned)
                     Box(
                         modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.screenHorizontal)
                            .background(
                                color = LionTheme.colors.CardBackground,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
                            )
                            .padding(20.dp),
                         contentAlignment = Alignment.Center
                     ) {
                         Column(
                             horizontalAlignment = Alignment.CenterHorizontally,
                             verticalArrangement = Arrangement.spacedBy(16.dp)
                         ) {
                             // Icon & Text
                             Column(
                                 horizontalAlignment = Alignment.CenterHorizontally,
                                 verticalArrangement = Arrangement.spacedBy(8.dp)
                             ) {
                                 Icon(
                                     imageVector = SamsungIcons.Calendar,
                                     contentDescription = null,
                                     tint = LionTheme.colors.TextSecondary.copy(alpha = 0.5f),
                                     modifier = Modifier.size(32.dp)
                                 )
                                 Text(
                                    text = "Sin rutina semanal activa",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LionTheme.colors.TextSecondary
                                 )
                             }

                             // Action Buttons Row
                             Row(
                                 horizontalArrangement = Arrangement.spacedBy(12.dp),
                                 verticalAlignment = Alignment.CenterVertically
                             ) {
                                 // Crear Rutina Button (Outlined/Secondary Style)
                                 Box(
                                     modifier = Modifier
                                         .weight(1f)
                                         .height(44.dp)
                                         .border(
                                             width = 1.dp, 
                                             color = LionTheme.colors.AccentUser, 
                                             shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                                         )
                                         .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                                         .clickable { onNavigateToCreateRoutine() },
                                     contentAlignment = Alignment.Center
                                 ) {
                                      Text(
                                         text = "Crear",
                                         style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                         color = LionTheme.colors.AccentUser
                                      )
                                 }

                                 // Seleccionar Rutina Button (Filled/Primary Style)
                                 Box(
                                     modifier = Modifier
                                         .weight(1f)
                                         .height(44.dp)
                                         .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                                         .background(LionTheme.colors.AccentUser)
                                         .clickable { onNavigateToAllRoutines() },
                                     contentAlignment = Alignment.Center
                                 ) {
                                      Text(
                                         text = "Seleccionar",
                                         style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                         color = Color.White
                                      )
                                 }
                             }
                         }
                     }
                     Spacer(modifier = Modifier.height(24.dp))
                }
                
                // Quick Routines Section (Favorites)
                QuickRoutinesGrid(
                    items = quickRoutines,
                    title = "Rutinas favoritas",
                    emptyStateText = "No tienes rutinas favoritas",
                    emptyStateButtonText = "Seleccionar",
                    onItemClick = { item ->
                        if (item.id == "all" || item.title == routinesLabel) {
                            onNavigateToAllRoutines()
                        } else {
                            onNavigateToRoutine(item.title) // Keeping title for now if that's what's expected, can switch to id
                        }
                    },
                    onCreateClick = { showCreateDialog = true },
                    onSeeAllClick = onNavigateToAllRoutines,
                    onEmptyStateClick = onNavigateToAllRoutines,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // AI Recommendations Section
                AIRoutinesGrid(
                    items = aiRoutines,
                    title = "Recomendado por IA",
                    emptyStateText = "No tienes rutinas IA",
                    emptyStateButtonText = "Crear rutina IA",
                    onItemClick = { item -> 
                        onNavigateToRoutine(item.title)
                    },
                    onEmptyStateClick = onNavigateToCreateAIRoutine,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Workout History Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                     Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_workout_history),
                            style = MaterialTheme.typography.headlineMedium,
                            color = LionTheme.colors.TextPrimary
                        )
                        
                        Text(
                            text = "Ver más",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = LionTheme.colors.AccentUser,
                            modifier = Modifier.clickable { onNavigateToWorkouts() }
                        )
                    }
                    
                    if (workoutHistory.isEmpty()) {
                        Text(
                            text = "No hay historial reciente",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LionTheme.colors.TextSecondary,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    } else {
                        workoutHistory.forEach { item ->
                            WorkoutHistoryCard(
                                workout = item,
                                onClick = { /* Navigate to details */ }
                            )
                        }
                    }
                }
                
                // Bottom padding for navbar
                Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
            }
            if (showCreateDialog) {
                com.schwarckstudio.lionfitness.ui.components.home.CreateRoutineSelectionDialog(
                    onDismissRequest = { showCreateDialog = false },
                    onCreateRoutine = {
                        showCreateDialog = false
                        onNavigateToCreateRoutine()
                    },
                    onCreateWeeklyRoutine = {
                        showCreateDialog = false
                        onNavigateToCreateWeeklyRoutine()
                    },
                    onCreateProgram = {
                        showCreateDialog = false
                        onNavigateToCreateProgram()
                    },
                    onCreateAIRoutine = {
                        showCreateDialog = false
                        onNavigateToCreateAIRoutine()
                    }
                )
            }
        }
    }
}

// generateHeatMapData moved to ViewModel

// generateRoutines() removed as it is no longer used by the main screen logic, 
// strictly speaking we should remove the function definition to clean up, 
// but let's just leave it out of the replacement scope or replace it with empty if I want to delete it.
// I will replace the function body with a comment or remove it.



private fun generateHistory(): List<WorkoutHistoryData> {
    return listOf(
        WorkoutHistoryData(
            id = "1", routineName = "Nombre de Rutina", date = "Fecha",
            durationMinutes = 60, activeMinutes = 45, exerciseCount = 5, volumeKg = "1.0k", caloriesBurned = 320,
            accentColor = Color(0xFF6366F1), muscleGroups = listOf("Pecho", "Tríceps")
        ),
        WorkoutHistoryData(
            id = "2", routineName = "Pierna", date = "Ayer",
            durationMinutes = 45, activeMinutes = 30, exerciseCount = 6, volumeKg = "2.0k", caloriesBurned = 280,
            accentColor = Color(0xFF22C9A6), muscleGroups = listOf("Cuádriceps", "Femoral")
        ),
        WorkoutHistoryData(
            id = "3", routineName = "Full Body", date = "Hace 2 días",
            durationMinutes = 70, activeMinutes = 60, exerciseCount = 8, volumeKg = "3.0k", caloriesBurned = 450,
            accentColor = Color(0xFFF59E0B), isPr = true, prCount = 3, muscleGroups = listOf("Todo el cuerpo")
        )
    )
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun PreviewHomeScreen() {
    LionFitnessTheme {
        HomeScreen()
    }
}
