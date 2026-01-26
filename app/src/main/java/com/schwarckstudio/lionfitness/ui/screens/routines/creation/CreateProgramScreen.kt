package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.components.dialogs.IconPickerDialog
import com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.components.routines.creation.*
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

@Composable
fun CreateProgramScreen(
    programId: String? = null,
    isEditMode: Boolean = false,
    onBack: () -> Unit,
    viewModel: CreateProgramViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    
    // Load data if editing OR copying (isEditMode differentiates between Update vs Create New)
    LaunchedEffect(programId) {
        if (programId != null) {
            viewModel.loadProgram(programId, forEdit = isEditMode)
        }
    }
    val topBarState = LocalTopBarState.current
    
    val programName by viewModel.programName.collectAsState()
    val phases by viewModel.phases.collectAsState()
    val difficulty by viewModel.selectedDifficulty.collectAsState()
    val totalDuration by viewModel.totalDurationWeeks.collectAsState(initial = 0)
    
    // Dialog state
    var showWeeklyRoutineDialog by remember { mutableStateOf(false) }
    var showIconPicker by remember { mutableStateOf(false) }
    var pendingPhaseId by remember { mutableStateOf<String?>(null) }
    val availableWeeklyRoutines by viewModel.availableWeeklyRoutines.collectAsState()
    val selectedIconKey by viewModel.selectedIconKey.collectAsState()
    
    // Title must be resolved here (Composable context)
    val screenTitle = stringResource(R.string.create_program_title)

    // Setup TopBar
    LaunchedEffect(Unit) {
        topBarState.update(
            variant = TopBarVariant.CreateRoutine,
            title = screenTitle,
            onBackClick = onBack,
            onActionClick = { 
                viewModel.saveProgram {
                    onBack() 
                }
            },
            isVisible = true
        )
    }
    
    // Weekly Routine Selection Dialog
    if (showWeeklyRoutineDialog && pendingPhaseId != null) {
        WeeklyRoutineSelectionDialog(
            routines = availableWeeklyRoutines,
            onDismissRequest = { 
                showWeeklyRoutineDialog = false 
                pendingPhaseId = null
            },
            onRoutineSelected = { weeklyRoutine ->
                viewModel.addWeeklyRoutineToPhase(pendingPhaseId!!, weeklyRoutine)
                showWeeklyRoutineDialog = false
                pendingPhaseId = null
            },
            onCreateNewClick = {
                showWeeklyRoutineDialog = false
                pendingPhaseId = null
                navigator.navigate(Screen.CreateWeeklyRoutine())
            }
        )
    }

    // Icon Picker Dialog
    if (showIconPicker) {
        IconPickerDialog(
            selectedIconKey = selectedIconKey,
            onIconSelected = { viewModel.onIconSelected(it) },
            onDismiss = { showIconPicker = false },
            hazeState = null // TODO: pass hazeState if available
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentPadding = PaddingValues(top = 100.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        
        // 1. Icon + Program Name Input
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
                            painter = androidx.compose.ui.res.painterResource(id = iconResId),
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
                        value = programName,
                        onValueChange = viewModel::onProgramNameChange,
                        placeholder = "Ej: Pierna Hipertrofia"
                    )
                }
            }
        }

        // 2. Stats (Duration, Level)
        item {
            RoutineMetricsSelectors(
                duration = "$totalDuration ${stringResource(R.string.create_program_weeks)}",
                level = difficulty.label,
                onDurationClick = { /* TODO: Open Duration Picker */ },
                onLevelClick = { /* TODO: Open Level Picker */ }
            )
        }

        // 3. Structure Header
        item {
             Row(
                 modifier = Modifier.fillMaxWidth(),
                 horizontalArrangement = Arrangement.SpaceBetween,
                 verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
             ) {
                 Text(
                     text = stringResource(R.string.create_program_structure),
                     style = MaterialTheme.typography.titleMedium,
                     color = LionTheme.colors.TextPrimary
                 )
                 
                 AddPhaseButton(onClick = viewModel::addPhase)
             }
        }
        
        // 4. Phases List
        items(phases, key = { it.id }) { phase ->
            PhaseItem(
                phaseNumber = phases.indexOf(phase) + 1,
                phaseName = phase.name,
                phaseFocus = phase.focus,
                startWeek = phase.startWeek,
                durationWeeks = phase.durationWeeks,
                selectedTab = phase.selectedTab,
                routines = phase.weeklyRoutines,
                // Details Data
                description = phase.description,
                calories = phase.calories,
                dietType = phase.dietType,
                supplements = phase.supplements,

                isExpanded = phase.isExpanded,
                onToggleExpand = { viewModel.togglePhaseExpansion(phase.id) },
                onImportClick = { 
                    pendingPhaseId = phase.id
                    showWeeklyRoutineDialog = true 
                },
                onBuildClick = { 
                    pendingPhaseId = phase.id
                    navigator.navigate(Screen.CreateWeeklyRoutine())
                },
                onFocusChange = { focus -> viewModel.updatePhaseFocus(phase.id, focus) },
                onTabChange = { tab -> viewModel.togglePhaseTab(phase.id, tab) },
                onNameChange = { name -> viewModel.updatePhaseName(phase.id, name) },
                onRemoveRoutine = { routineIndex -> viewModel.removeWeeklyRoutineFromPhase(phase.id, routineIndex) },
                onDuplicate = { viewModel.duplicatePhase(phase.id) },
                onDelete = { viewModel.deletePhase(phase.id) },
                
                // Details Callbacks
                onDescriptionChange = { viewModel.updatePhaseDescription(phase.id, it) },
                onCaloriesChange = { viewModel.updatePhaseCalories(phase.id, it) },
                onDietTypeChange = { viewModel.updatePhaseDietType(phase.id, it) },
                onAddSupplement = { viewModel.addPhaseSupplement(phase.id) },
                onUpdateSupplement = { idx, supp -> viewModel.updatePhaseSupplement(phase.id, idx, supp) },
                onRemoveSupplement = { idx -> viewModel.removePhaseSupplement(phase.id, idx) }
            )
        }
        
        item {
            AddPhaseButton(
                onClick = viewModel::addPhase,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
