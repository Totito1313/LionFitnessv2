package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.ui.components.dialogs.IconPickerDialog
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineNameInput
import com.schwarckstudio.lionfitness.ui.components.routines.creation.WeeklyPlanItem
import com.schwarckstudio.lionfitness.ui.components.routines.creation.RoutineSelectionDialog
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource

@Composable
fun CreateWeeklyRoutineScreen(
    weeklyRoutineId: String? = null,
    isEditMode: Boolean = false,
    viewModel: CreateWeeklyRoutineViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val topBarState = LocalTopBarState.current
    
    val routineName by viewModel.routineName.collectAsState()
    val weeklySchedule by viewModel.weeklySchedule.collectAsState()
    val isRestDay by viewModel.isRestDay.collectAsState()
    val totalDurationMinutes by viewModel.totalDurationMinutes.collectAsState()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsState()
    val selectedIconKey by viewModel.selectedIconKey.collectAsState()

    val pendingDaySelection by viewModel.pendingDaySelection.collectAsState()
    
    // Title must be resolved here (Composable context)
    val screenTitle = if (isEditMode) 
        stringResource(R.string.edit_weekly_routine_title) 
    else 
        stringResource(R.string.create_weekly_routine_title)

    // Load data if editing OR copying (isEditMode differentiates between Update vs Create New)
    LaunchedEffect(weeklyRoutineId) {
        if (weeklyRoutineId != null) {
            viewModel.loadWeeklyRoutine(weeklyRoutineId, forEdit = isEditMode)
        }
    }

    // Setup TopBar
    LaunchedEffect(Unit, isEditMode) {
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

    // State for Dialog
    var showSelectionDialog by remember { mutableStateOf(false) }
    val availableRoutines by viewModel.availableRoutines.collectAsState()
    
    // Manage expanded state locally to allow accordion effect
    var expandedDayIndex by remember { mutableStateOf<Int?>(0) } // Default Monday expanded
    
    // State for Icon Picker
    var showIconPicker by remember { mutableStateOf(false) }
    
    // Day names resolved in Composable context
    val dayNames = listOf(
        stringResource(R.string.day_monday),
        stringResource(R.string.day_tuesday),
        stringResource(R.string.day_wednesday),
        stringResource(R.string.day_thursday),
        stringResource(R.string.day_friday),
        stringResource(R.string.day_saturday),
        stringResource(R.string.day_sunday)
    )
    val weeklyPlanningTitle = stringResource(R.string.create_weekly_routine_planning)

    if (showSelectionDialog) {
        RoutineSelectionDialog(
            routines = availableRoutines,
            onDismissRequest = { 
                showSelectionDialog = false 
                viewModel.setPendingDaySelection(null)
            },
            onRoutineSelected = { routine ->
                if (pendingDaySelection != null) {
                    // Use addRoutineToDay to support multiple blocks
                    viewModel.addRoutineToDay(pendingDaySelection!!, routine)
                }
                viewModel.setPendingDaySelection(null)
                showSelectionDialog = false
            },
            onCreateNewRoutineClick = {
                showSelectionDialog = false
                navigator.navigate(Screen.CreateRoutine())
            }
        )
    }
    
    // Icon Picker Dialog
    if (showIconPicker) {
        IconPickerDialog(
            selectedIconKey = selectedIconKey,
            onIconSelected = { viewModel.onIconSelected(it) },
            onDismiss = { showIconPicker = false },
            hazeState = null
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentPadding = PaddingValues(top = 100.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Icon + Routine Name Input
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Icon Button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LionTheme.colors.CardBackground)
                        .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(16.dp))
                        .clickable { showIconPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    val iconResId = selectedIconKey?.let { LionIcons.getDrawableResId(it) }
                    if (iconResId != null) {
                        Icon(
                            painter = painterResource(id = iconResId),
                            contentDescription = "Seleccionar icono",
                            tint = LionTheme.colors.AccentUser,
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Icon(
                            imageVector = SamsungIcons.Workout,
                            contentDescription = "Seleccionar icono",
                            tint = LionTheme.colors.AccentUser,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                // Name Input (takes remaining space)
                Box(modifier = Modifier.weight(1f)) {
                    RoutineNameInput(
                        value = routineName,
                        onValueChange = viewModel::onRoutineNameChange,
                        placeholder = "Ej: Push Pull Legs"
                    )
                }
            }
        }
        
        // 2. Info Cards (Duration & Level)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Duration Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LionTheme.colors.CardBackground)
                        .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                   contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                           Icon(
                               imageVector = SamsungIcons.TimeOutline,
                               contentDescription = null,
                               tint = LionTheme.colors.TextSecondary,
                               modifier = Modifier.size(16.dp)
                           )
                           Spacer(modifier = Modifier.width(8.dp))
                           Text(
                               text = stringResource(R.string.program_duration_label).uppercase(), 
                               style = LionTypography.labelSmall,
                               color = LionTheme.colors.TextSecondary
                           )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // Format minutes to hours/min or just minutes
                        // Assuming total weekly time for now based on assigned routines
                        val hours = totalDurationMinutes / 60
                        val mins = totalDurationMinutes % 60
                        val timeText = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
                        
                        Text(
                            text = if (totalDurationMinutes > 0) timeText else "--", // Placeholder
                            style = LionTypography.titleMedium,
                            color = LionTheme.colors.TextPrimary
                        )
                    }
                }

                // Level Card
                // TODO: Make this clickable to change level
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LionTheme.colors.CardBackground)
                        .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                           Icon(
                               imageVector = SamsungIcons.BodyComposition, 
                               contentDescription = null,
                               tint = LionTheme.colors.TextSecondary,
                               modifier = Modifier.size(16.dp)
                           )
                           Spacer(modifier = Modifier.width(8.dp))
                           Text(
                               text = stringResource(R.string.routine_level_label).uppercase(), 
                               style = LionTypography.labelSmall,
                               color = LionTheme.colors.TextSecondary
                           )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = selectedDifficulty.label, // e.g. "Intermedio"
                            style = LionTypography.titleMedium,
                            color = LionTheme.colors.TextPrimary
                        )
                    }
                }
            }
        }
        
        // 3. Header
        item {
            Text(
                text = weeklyPlanningTitle,
                style = LionTypography.titleMedium,
                color = LionTheme.colors.TextPrimary,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
        }

        items(7) { index ->
            // Index 0 = Monday
            val dayName = dayNames[index]
            val assignedRoutines = weeklySchedule[index] ?: emptyList() // List of Blocks
            val isRest = isRestDay[index] == true
            val isExpanded = expandedDayIndex == index

            WeeklyPlanItem(
                dayName = dayName,
                assignedRoutines = assignedRoutines, // Pass list
                isRestDay = isRest,
                isExpanded = isExpanded,
                onToggleExpand = {
                    expandedDayIndex = if (isExpanded) null else index
                },
                onToggleRest = { isRestSelected ->
                    viewModel.setRestDay(index, isRestSelected)
                },
                onImportClick = {
                    viewModel.setPendingDaySelection(index)
                    showSelectionDialog = true
                },
                onBuildClick = {
                    viewModel.setPendingDaySelection(index) 
                    navigator.navigate(Screen.CreateRoutine())
                },
                onRemoveClick = { routineIndex ->
                    if (routineIndex in assignedRoutines.indices) {
                        viewModel.removeRoutineFromDay(index, assignedRoutines[routineIndex].id)
                    }
                }
            )
        }
    }
}
