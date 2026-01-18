package com.schwarckstudio.lionfitness.ui.screens.routines

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf // Keeping some just in case, but HazeState and RoutineFloatingToolbar should go if not used elsewhere
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.common.EmptyState
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCard
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCardData
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.HighlightedCard
import com.schwarckstudio.lionfitness.ui.components.routines.HighlightedCardData
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineData
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineWorkout
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutinesViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.HazeStyle

/**
 * Routines Screen
 * List of user's workout routines with tabs for routines and programs
 */
@Composable
fun RoutinesScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onNavigateToRoutine: (String) -> Unit = {},
    onNavigateToWeeklyRoutine: (String) -> Unit = {},
    onNavigateToProgram: (String) -> Unit = {},
    onCreateRoutine: () -> Unit = {},
    onCreateWeeklyRoutine: () -> Unit = {},
    onCreateProgram: () -> Unit = {},
    onCreateAiRoutine: () -> Unit = {},
    onCopyRoutine: (String) -> Unit = {},
    onEditRoutine: (String) -> Unit = {},
    viewModel: RoutinesViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val tabs = listOf(stringResource(R.string.routines_individual_tab), stringResource(R.string.routines_weekly_tab), stringResource(R.string.routines_programs_tab))
    
    val uiState by viewModel.uiState.collectAsState()
    
    // Sample data replaced by uiState
    val routines = uiState.routines
    val programs = uiState.programs
    val weeklyRoutines = uiState.weeklyRoutines

    val hazeState = remember { HazeState() }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        // Content Layer (Scrollable background)
        val scrollState = rememberScrollState()
        val topBarState = com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState.current
        
        LaunchedEffect(scrollState.value) {
            topBarState.scrollOffset = scrollState.value.toFloat()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.screenHorizontal)
        ) {
            // Spacer for TopBar + Tabs + Spacing
            // TopBar (100.dp) + Spacing.lg + Tabs (50.dp) + Spacing.lg
            Spacer(modifier = Modifier.height(100.dp + Spacing.lg + 50.dp + Spacing.lg))

            when (selectedTab) {
                0 -> RoutinesTab(
                    routines = routines,
                    onRoutineClick = onNavigateToRoutine,
                    onCreateRoutine = onCreateRoutine,
                    onDeleteRoutine = { id -> viewModel.onDeleteRoutine(id) },
                    onCopyRoutine = onCopyRoutine,
                    onEditRoutine = onEditRoutine
                )
                1 -> WeeklyRoutinesTab(
                    routines = weeklyRoutines,
                    onWeeklyRoutineClick = onNavigateToWeeklyRoutine,
                    onCreateWeeklyRoutine = onCreateWeeklyRoutine,
                    onToggleActive = { id, isActive -> viewModel.onToggleActiveWeeklyRoutine(id, isActive) },
                    onDelete = { id -> viewModel.onDeleteWeeklyRoutine(id) },
                    onEdit = { id -> /* TODO: Navigate to Edit (CreateWeeklyRoutine with ID) */ } 
                )
                2 -> ProgramsTab(
                    programs = programs,
                    onProgramClick = onNavigateToProgram
                )
            }
            
            // Bottom padding for navbar
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }

        // Floating Tabs Layer
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 100.dp + Spacing.lg)
                .fillMaxWidth()
        ) {
            val isBlurEnabled = LionTheme.blurEnabled
            val bgAlpha = if (isBlurEnabled) 0.5f else 1f

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent, // Color handled by background modifier for blur support
                contentColor = LionTheme.colors.TextPrimary,
                divider = {},
                indicator = { tabPositions ->
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .fillMaxSize()
                            .padding(5.dp)
                            .background(Color.Black, CircleShape)
                            .zIndex(0f)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = Spacing.screenHorizontal)
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.1f)
                    )
                    .clip(CircleShape)
                    .then(
                        if (isBlurEnabled) {
                            Modifier.hazeChild(
                                state = hazeState,
                                style = HazeStyle(
                                    backgroundColor = LionTheme.colors.fondoMenus,
                                    blurRadius = 50.dp,
                                    tint = null
                                )
                            )
                        } else Modifier
                    )
                    .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Tab(
                        selected = isSelected,
                        onClick = { onTabSelected(index) },
                        modifier = Modifier
                            .zIndex(1f)
                            .clip(CircleShape),
                        text = {
                            Text(
                                text = title,
                                style = LionTypography.labelLarge,
                                color = if (isSelected) Color.White else Color.Gray
                            )
                        }
                    )
                }
            }
        }
        
    }
}

@Composable
private fun WeeklyRoutinesTab(
    routines: List<WeeklyRoutineData>,
    onWeeklyRoutineClick: (String) -> Unit,
    onCreateWeeklyRoutine: () -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    onEdit: (String) -> Unit
) {
    if (routines.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = stringResource(R.string.routines_no_weekly),
            description = stringResource(R.string.empty_coming_soon),
            actionText = stringResource(R.string.common_create),
            onAction = onCreateWeeklyRoutine
        )
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            routines.forEach { routine ->
                WeeklyRutineCard(
                    data = routine,
                    onDetailsClick = { onWeeklyRoutineClick(routine.id) },
                    onActionClick = { 
                        // Toggle logic
                        onToggleActive(routine.id, !routine.isActive) 
                    },
                    onEditClick = { onEdit(routine.id) },
                    onDeleteClick = { onDelete(routine.id) }
                )
            }
        }
    }
}

@Composable
private fun RoutinesTab(
    routines: List<Routine>,
    onRoutineClick: (String) -> Unit,
    onCreateRoutine: () -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onCopyRoutine: (String) -> Unit,
    onEditRoutine: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {


        if (routines.isEmpty()) {
            EmptyState(
                icon = Icons.Default.FitnessCenter,
                title = stringResource(R.string.routines_no_individual),
                description = stringResource(R.string.routines_create_first),
                actionText = stringResource(R.string.create_routine_title),
                onAction = onCreateRoutine
            )
        } else {
            routines.forEach { routine ->
                RoutineCard(
                    routine = routine,
                    onClick = { onRoutineClick(routine.id) },
                    onCopyClick = { onCopyRoutine(routine.id) },
                    onEditClick = { onEditRoutine(routine.id) },
                    onDeleteClick = { onDeleteRoutine(routine.id) }
                )
            }
        }
    }
}

@Composable
private fun ProgramsTab(
    programs: List<ProgramCardData>,
    onProgramClick: (String) -> Unit
) {
    if (programs.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = stringResource(R.string.routines_no_programs),
            description = stringResource(R.string.empty_coming_soon)
        )
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            programs.forEach { program ->
                ProgramCard(
                    program = program,
                    onClick = { onProgramClick(program.id) }
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PreviewRoutinesScreen() {
    LionFitnessTheme {
        RoutinesScreen(
            selectedTab = 0,
            onTabSelected = {}
        )
    }
}
