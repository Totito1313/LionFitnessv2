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
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineCardData
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Routines Screen
 * List of user's workout routines with tabs for routines and programs
 */
@Composable
fun RoutinesScreen(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onNavigateToRoutine: (String) -> Unit = {},
    onCreateRoutine: () -> Unit = {},
    onCreateWeeklyRoutine: () -> Unit = {},
    onCreateProgram: () -> Unit = {},
    onCreateAiRoutine: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Rutinas", "Semanales", "Programas")
    
    // Sample data
    val sampleRoutines = remember { generateSampleRoutines() }
    val samplePrograms = remember { generateSamplePrograms() }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // TopBar Spacer
            Spacer(modifier = Modifier.height(100.dp))

            Spacer(modifier = Modifier.height(Spacing.lg))
            
            // Tab row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = LionTheme.colors.Background,
                contentColor = LionTheme.colors.TextPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = LionTheme.colors.Primary
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                style = LionTypography.labelLarge,
                                color = if (selectedTab == index) 
                                    LionTheme.colors.TextPrimary 
                                else 
                                    LionTheme.colors.TextSecondary
                            )
                        }
                    )
                }
            }
            
            // Content based on selected tab
            val scrollState = rememberScrollState()
            val topBarState = com.schwarckstudio.lionfitness.ui.components.navigation.LocalTopBarState.current
            
            LaunchedEffect(scrollState.value) {
                topBarState.scrollOffset = scrollState.value.toFloat()
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = Spacing.screenHorizontal)
                    .padding(top = Spacing.lg)
            ) {
                when (selectedTab) {
                    0 -> RoutinesTab(
                        routines = sampleRoutines,
                        onRoutineClick = onNavigateToRoutine,
                        onCreateRoutine = onCreateRoutine
                    )
                    1 -> WeeklyRoutinesTab(
                        // Placeholder for weekly routines data
                        onWeeklyRoutineClick = {},
                        onCreateWeeklyRoutine = onCreateWeeklyRoutine
                    )
                    2 -> ProgramsTab(
                        programs = samplePrograms,
                        onProgramClick = onNavigateToRoutine
                    )
                }
                
                // Bottom padding for navbar
                Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
            }
        }
        
    }
}

@Composable
private fun WeeklyRoutinesTab(
    onWeeklyRoutineClick: (String) -> Unit,
    onCreateWeeklyRoutine: () -> Unit
) {
    EmptyState(
        icon = Icons.Default.FitnessCenter,
        title = "Sin rutinas semanales",
        description = "Organiza tus entrenamientos por días de la semana",
        actionText = "Crear Semanal",
        onAction = onCreateWeeklyRoutine
    )
}

@Composable
private fun RoutinesTab(
    routines: List<RoutineCardData>,
    onRoutineClick: (String) -> Unit,
    onCreateRoutine: () -> Unit
) {
    if (routines.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = "No tienes rutinas",
            description = "Crea tu primera rutina de entrenamiento para comenzar",
            actionText = "Crear Rutina",
            onAction = onCreateRoutine
        )
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            routines.forEach { routine ->
                RoutineCard(
                    routine = routine,
                    onClick = { onRoutineClick(routine.id) }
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
            title = "Sin programas",
            description = "Los programas de entrenamiento son rutinas de varias semanas con progresión planificada"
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

private fun generateSampleRoutines(): List<RoutineCardData> {
    return listOf(
        RoutineCardData(
            id = "1",
            name = "Push Day",
            description = "Pecho, hombros y tríceps",
            exerciseCount = 6,
            estimatedMinutes = 55,
            accentColor = Color(0xFF6366F1),
            isActive = true
        ),
        RoutineCardData(
            id = "2",
            name = "Pull Day",
            description = "Espalda y bíceps",
            exerciseCount = 6,
            estimatedMinutes = 50,
            accentColor = Color(0xFFEC4899)
        ),
        RoutineCardData(
            id = "3",
            name = "Leg Day",
            description = "Cuádriceps, isquios y glúteos",
            exerciseCount = 7,
            estimatedMinutes = 60,
            accentColor = Color(0xFF10B981)
        ),
        RoutineCardData(
            id = "4",
            name = "Full Body",
            description = "Entrenamiento de cuerpo completo",
            exerciseCount = 8,
            estimatedMinutes = 45,
            accentColor = Color(0xFFF59E0B)
        )
    )
}

private fun generateSamplePrograms(): List<ProgramCardData> {
    return listOf(
        ProgramCardData(
            id = "p1",
            name = "Hypertrophy Max",
            description = "Programa avanzado de hipertrofia muscular con periodización",
            weeksDuration = 12,
            daysPerWeek = 5,
            level = "Avanzado",
            accentColor = Color(0xFF6366F1),
            progress = 0.35f,
            isActive = true
        ),
        ProgramCardData(
            id = "p2",
            name = "Fuerza Funcional",
            description = "Mejora tu rendimiento atlético general",
            weeksDuration = 8,
            daysPerWeek = 4,
            level = "Intermedio",
            accentColor = Color(0xFF10B981)
        ),
        ProgramCardData(
            id = "p3",
            name = "Principiante Total",
            description = "Tu primer programa de entrenamiento con progresión guiada",
            weeksDuration = 6,
            daysPerWeek = 3,
            level = "Principiante",
            accentColor = Color(0xFFEC4899)
        )
    )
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
