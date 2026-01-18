package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.NavigationResultManager
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineExerciseList
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineMetricsSelectors
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineNameInput
import com.schwarckstudio.lionfitness.ui.components.statistics.RadarChart
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun CreateRoutineScreen(
    routineId: String? = null,
    isEditMode: Boolean = false,
    viewModel: CreateRoutineViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val topBarState = LocalTopBarState.current
    
    val routineName by viewModel.routineName.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val level by viewModel.level.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val radarData by viewModel.radarData.collectAsState()
    
    // Title must be resolved here (Composable context)
    val screenTitle = if (isEditMode) stringResource(R.string.common_edit) + " " + stringResource(R.string.nav_routines) else stringResource(R.string.create_routine_title)

    // Setup TopBar
    LaunchedEffect(Unit) {
        // Load existing routine if editing or duplicating
        if (routineId != null) {
            viewModel.loadRoutine(routineId, isEditMode)
        }
        
        topBarState.update(
            variant = TopBarVariant.CreateRoutine,
            title = screenTitle,
            onBackClick = { navigator.back() },
            onActionClick = { 
                viewModel.saveRoutine(
                    onSuccess = { navigator.back() }
                )
            },
            isVisible = true
        )
    }

    // LISTENER FOR RETURNS
    LaunchedEffect(navigator.currentScreen) {
        if (navigator.currentScreen is Screen.CreateRoutine) {
            val result = NavigationResultManager.consumeResult()
            if (result != null) {
                viewModel.addExercises(result)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentPadding = PaddingValues(top = 100.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Routine Name Input
        item {
            RoutineNameInput(
                value = routineName,
                onValueChange = viewModel::onRoutineNameChange
            )
        }
        
        // 2. Radar Chart Card
        item {
             Box(
                 modifier = Modifier
                     .fillMaxWidth()
                     .aspectRatio(1.2f)
                     .clip(RoundedCornerShape(24.dp))
                     .background(LionTheme.colors.CardBackground)
                     .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(24.dp))
                     .padding(16.dp),
                 contentAlignment = Alignment.Center
             ) {
                 // Using the RadarChart component we analyzed
                 RadarChart(
                     data = radarData,
                     // We can add ghost data here if we have expected balance
                     modifier = Modifier.fillMaxSize()
                 )
                 
                 // Optional: Score Badge in top right like design
                 Box(
                     modifier = Modifier
                         .align(Alignment.TopEnd)
                         .background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(8.dp))
                         .padding(horizontal = 8.dp, vertical = 4.dp)
                 ) {
                     Text(
                         text = "Puntaje: 85/100", 
                         style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                         color = LionTheme.colors.TextSecondary
                     )
                 }
             }
        }
        
        // 3. Metrics Selectors (Duration, Level)
        item {
            RoutineMetricsSelectors(
                duration = duration,
                level = level,
                onDurationClick = viewModel::onDurationClick,
                onLevelClick = viewModel::onLevelClick
            )
        }
        
        // 4. Exercise List
        item {
            RoutineExerciseList(
                exercises = exercises,
                onAddExercise = { navigator.navigate(Screen.ExerciseSelection) },
                onRemoveExercise = viewModel::removeExercise,
                onUpdateSet = viewModel::updateSet,
                onAddSet = viewModel::addSet,
                onRemoveSet = viewModel::removeSet,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
