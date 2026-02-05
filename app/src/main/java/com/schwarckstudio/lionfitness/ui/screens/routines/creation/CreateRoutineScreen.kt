package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import com.schwarckstudio.lionfitness.ui.components.routines.creation.routineExerciseListItems
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineMetricsSelectors
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineNameInput
import com.schwarckstudio.lionfitness.ui.components.statistics.RadarChart
import com.schwarckstudio.lionfitness.ui.components.dialogs.IconPickerDialog
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun CreateRoutineScreen(
    routineId: String? = null,
    isEditMode: Boolean = false,
    preloadedExerciseIds: List<String> = emptyList(),
    viewModel: CreateRoutineViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val topBarState = LocalTopBarState.current
    
    val routineName by viewModel.routineName.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val level by viewModel.level.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val radarData by viewModel.radarData.collectAsState()
    val selectedIconKey by viewModel.selectedIconKey.collectAsState()
    
    // Icon Picker Dialog State
    var showIconPicker by remember { mutableStateOf(false) }
    
    // Title must be resolved here (Composable context)
    val screenTitle = if (isEditMode || routineId != null) stringResource(R.string.common_edit) + " " + stringResource(R.string.nav_routines) else stringResource(R.string.create_routine_title)

    // Setup TopBar
    LaunchedEffect(Unit) {
        // Load existing routine if editing or duplicating
        if (routineId != null) {
            viewModel.loadRoutine(routineId, isEditMode)
        } else if (preloadedExerciseIds.isNotEmpty()) {
            // Load preloaded exercises from workout history
            viewModel.preloadExercises(preloadedExerciseIds)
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

    // Icon Picker Dialog
    if (showIconPicker) {
        IconPickerDialog(
            selectedIconKey = selectedIconKey,
            onIconSelected = { key -> viewModel.onIconSelected(key) },
            onDismiss = { showIconPicker = false }
        )
    }

    // LazyGrid State for Drag and Drop
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    val reorderableState = sh.calvin.reorderable.rememberReorderableLazyGridState(gridState) { from, to ->
        // Adjust indices because exercises start at index 4 (Name, Radar, Metrics, List Header)
        val exerciseStartIndex = 4
        val adjustedFrom = from.index - exerciseStartIndex
        val adjustedTo = to.index - exerciseStartIndex
        
        viewModel.moveExercise(adjustedFrom, adjustedTo)
        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
    }

    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(1),
        state = gridState,
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentPadding = PaddingValues(top = 100.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Icon Selector + Routine Name Input
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LionTheme.spacing.md)
            ) {
                // Icon Button
                Box(
                    modifier = Modifier
                        .size(56.dp) // Standard component height
                        .clip(RoundedCornerShape(LionTheme.radius.lg))
                        .background(LionTheme.colors.CardBackground)
                        .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(LionTheme.radius.lg))
                        .clickable { showIconPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    val iconResId = selectedIconKey?.let { LionIcons.getDrawableResId(it) }
                    // Using standard icon size 32.dp (IconSize.lg)
                    val iconModifier = Modifier.size(32.dp)

                    if (iconResId != null) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = iconResId),
                            contentDescription = "Seleccionar icono",
                            tint = LionTheme.colors.AccentUser,
                            modifier = iconModifier
                        )
                    } else {
                        Icon(
                            imageVector = SamsungIcons.Workout,
                            contentDescription = "Seleccionar icono",
                            tint = LionTheme.colors.AccentUser,
                            modifier = iconModifier
                        )
                    }
                }
                
                // Name Input (takes remaining space)
                Box(modifier = Modifier.weight(1f)) {
                    RoutineNameInput(
                        value = routineName,
                        onValueChange = viewModel::onRoutineNameChange
                    )
                }
            }
        }
        
        // 2. Radar Chart Card
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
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
        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
            RoutineMetricsSelectors(
                duration = duration,
                level = level,
                onDurationClick = viewModel::onDurationClick,
                onLevelClick = viewModel::onLevelClick
            )
        }
        
        // 4. Exercise List (Reorderable Extension)
        routineExerciseListItems(
            exercises = exercises,
            reorderableState = reorderableState,
            onAddExercise = { navigator.navigate(Screen.ExerciseSelection) },
            onRemoveExercise = viewModel::removeExercise,
            onUpdateSet = viewModel::updateSet,
            onAddSet = viewModel::addSet,
            onRemoveSet = viewModel::removeSet
        )
    }
}
