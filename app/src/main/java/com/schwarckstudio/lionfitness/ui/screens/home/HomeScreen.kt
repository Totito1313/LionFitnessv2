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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.components.home.FigmaHeatMap
import com.schwarckstudio.lionfitness.ui.components.home.FigmaRoutineDay
import com.schwarckstudio.lionfitness.ui.components.home.FigmaWeeklyRoutine
import com.schwarckstudio.lionfitness.ui.components.home.FigmaWeeklyRoutineSection
import com.schwarckstudio.lionfitness.ui.components.home.HeatMapDay
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryCard
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import com.schwarckstudio.lionfitness.ui.components.home.MissedWorkoutCard
import com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem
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
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeRoutine by viewModel.activeWeeklyRoutine.collectAsState()
    
    val heatMapData = remember { generateHeatMapData() }
    val routines = if (activeRoutine != null) listOf(activeRoutine!!) else emptyList()

    // Localized strings for quick routines
    val legs = stringResource(R.string.body_part_legs)
    val arms = stringResource(R.string.body_part_arms)
    val upper = stringResource(R.string.body_part_upper_body)
    val abs = stringResource(R.string.body_part_abs)
    val cardio = stringResource(R.string.body_part_cardio)
    val routinesStr = stringResource(R.string.nav_routines)

    val quickRoutines = remember(legs, arms, upper, abs, cardio, routinesStr) { 
        generateQuickRoutines(legs, arms, upper, abs, cardio, routinesStr) 
    }
    val history = remember { generateHistory() }
    val hasMissedWorkout = remember { true }
    
    // String resources resolved in Composable context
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
            
            // Pass scroll offset to TopBar for animation
            androidx.compose.runtime.LaunchedEffect(scrollState.value) {
                topBarState.scrollOffset = scrollState.value.toFloat()
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
            // TopBar

    
            // Spacer for TopBar (overlay)
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.lg))
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Missed Workout Card (conditional)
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
            if (routines.isNotEmpty()) {
                FigmaWeeklyRoutineSection(
                    routines = routines,
                    onRoutineClick = onNavigateToRoutine
                )
                 Spacer(modifier = Modifier.height(24.dp))
            } else {
                 // Empty State (Implicitly just don't show the section, or show a placeholder?)
                 // Request said: "si no hay ni programas ni rutinas semanales activas usaremos un empty state"
                 // For now, if empty list, we effectively hide it or show an empty box?
                 // The easiest "Empty State" is a card saying "No Active Routine".
                 // Let's integrate a placeholder card if needed, or just hide.
                 // The prompt specifically asks for an Empty State.
                 // I will add a simple placeholder Card if list is empty.
                 Box(
                     modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.screenHorizontal)
                        .height(180.dp) // Approx card height
                        .background(LionTheme.colors.Surface, androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                        .padding(16.dp),
                     contentAlignment = Alignment.Center
                 ) {
                     Text(
                        text = "Sin rutina activa",
                        style = MaterialTheme.typography.titleMedium,
                        color = LionTheme.colors.TextSecondary
                     )
                 }
                 Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Quick Routines Section
            QuickRoutinesGrid(
                items = quickRoutines,
                onItemClick = { title ->
                    if (title == routinesLabel) {
                        onNavigateToAllRoutines()
                    } else {
                        // Handle other quick routines
                    }
                },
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
                Text(
                    text = stringResource(R.string.home_workout_history),
                    style = MaterialTheme.typography.headlineMedium,
                    color = LionTheme.colors.TextPrimary
                )
                
                history.forEach { item ->
                    WorkoutHistoryCard(
                        workout = item,
                        onClick = { /* Detail */ }
                    )
                }
            }
            
            // Bottom padding for navbar
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }
    }
}
}

private fun generateHeatMapData(): List<HeatMapDay> {
    val today = LocalDate.now()
    return buildList {
        repeat(105) { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val dayOfWeek = date.dayOfWeek.value
            val intensity = when {
                dayOfWeek == 7 -> 0
                daysAgo % 7 == 0 -> (0..1).random()
                daysAgo % 3 == 0 -> (2..4).random()
                daysAgo % 2 == 0 -> (1..3).random()
                else -> (0..2).random()
            }
            add(HeatMapDay(date, intensity))
        }
    }
}

// generateRoutines() removed as it is no longer used by the main screen logic, 
// strictly speaking we should remove the function definition to clean up, 
// but let's just leave it out of the replacement scope or replace it with empty if I want to delete it.
// I will replace the function body with a comment or remove it.

private fun generateQuickRoutines(
    legs: String,
    arms: String,
    upperBody: String,
    abs: String,
    cardio: String,
    routines: String
): List<QuickRoutineItem> {
    // Note: Colors are just placeholders/defaults for now, adapting existing logic
    return listOf(
        QuickRoutineItem(legs, iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.Running),
        QuickRoutineItem(arms, iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore),
        QuickRoutineItem(upperBody, iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore),
        QuickRoutineItem(abs, iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore),
        QuickRoutineItem(cardio, iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.Running),
        QuickRoutineItem(routines, iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.FolderRoot, count = 1)
    )
}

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
