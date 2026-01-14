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
    onCreateRoutine: () -> Unit = {},
    onCreateWeeklyRoutine: () -> Unit = {},
    onCreateProgram: () -> Unit = {},
    onCreateAiRoutine: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Individuales", "Semanales", "Programas")
    
    // Sample data
    val sampleRoutines = remember { generateSampleRoutines() }
    val samplePrograms = remember { generateSamplePrograms() }
    val sampleWeeklyRoutines = remember { generateSampleWeeklyRoutines() }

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
                    routines = sampleRoutines,
                    onRoutineClick = onNavigateToRoutine,
                    onCreateRoutine = onCreateRoutine
                )
                1 -> WeeklyRoutinesTab(
                    routines = sampleWeeklyRoutines,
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
    onCreateWeeklyRoutine: () -> Unit
) {
    if (routines.isEmpty()) {
        EmptyState(
            icon = Icons.Default.FitnessCenter,
            title = "Sin rutinas semanales",
            description = "Organiza tus entrenamientos por días de la semana",
            actionText = "Crear Semanal",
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
                    onActionClick = { /* TODO: Handle start/stop */ }
                )
            }
        }
    }
}

@Composable
private fun RoutinesTab(
    routines: List<Routine>,
    onRoutineClick: (String) -> Unit,
    onCreateRoutine: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
         // Highlighted Routine
         HighlightedCard(
            data = HighlightedCardData(
                id = "featured_1",
                name = "Running Intervalos",
                duration = "30 min",
                level = "Media",
                badge = "POPULAR",
                accentColor = Color(0xFF007AFF) // Example Blue
            ),
            onClick = { onRoutineClick("featured_1") }
        )

        if (routines.isEmpty()) {
            EmptyState(
                icon = Icons.Default.FitnessCenter,
                title = "No tienes rutinas",
                description = "Crea tu primera rutina de entrenamiento para comenzar",
                actionText = "Crear Rutina",
                onAction = onCreateRoutine
            )
        } else {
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

private fun generateSampleRoutines(): List<Routine> {
    return listOf(
        Routine(
            id = "1",
            name = "Push Day",
            description = "Pecho, hombros y tríceps",
            exercisesCount = 6,
            estimatedMinutes = 55,
            accentColor = Color(0xFF6366F1),
            isActive = true,
            imageUrl = ""
        ),
        Routine(
            id = "2",
            name = "Pull Day",
            description = "Espalda y bíceps",
            exercisesCount = 6,
            estimatedMinutes = 50,
            accentColor = Color(0xFFEC4899),
            imageUrl = ""
        ),
        Routine(
            id = "3",
            name = "Leg Day",
            description = "Cuádriceps, isquios y glúteos",
            exercisesCount = 7,
            estimatedMinutes = 60,
            accentColor = Color(0xFF10B981),
            imageUrl = ""
        ),
        Routine(
            id = "4",
            name = "Full Body",
            description = "Entrenamiento de cuerpo completo",
            exercisesCount = 8,
            estimatedMinutes = 45,
            accentColor = Color(0xFFF59E0B),
            imageUrl = ""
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
            isActive = true,
            caloriesBurned = 2400
        ),
        ProgramCardData(
            id = "p2",
            name = "Fuerza Funcional",
            description = "Mejora tu rendimiento atlético general",
            weeksDuration = 8,
            daysPerWeek = 4,
            level = "Intermedio",
            accentColor = Color(0xFF10B981),
            caloriesBurned = 1800
        ),
        ProgramCardData(
            id = "p3",
            name = "Principiante Total",
            description = "Tu primer programa de entrenamiento con progresión guiada",
            weeksDuration = 6,
            daysPerWeek = 3,
            level = "Principiante",
            accentColor = Color(0xFFEC4899),
            caloriesBurned = 1200
        )
    )
}

private fun generateSampleWeeklyRoutines(): List<WeeklyRoutineData> {
    return listOf(
        WeeklyRoutineData(
            id = "w1",
            title = "Mi Rutina de Volumen",
            tag = "EN USO",
            isActive = true,
            daysPerWeek = 5,
            totalWorkouts = 5,
            difficulty = 3.5f,
            quality = 95f,
            workouts = listOf(
                WeeklyRoutineWorkout("1", "L", "Pecho y Bíceps", "Press Banca • Curl Barra • Aperturas"),
                WeeklyRoutineWorkout("2", "M", "Espalda y Tríceps", "Dominadas • Fondos • Remo con Barra"),
                WeeklyRoutineWorkout("3", "X", "Pierna Completa", "Sentadilla Libre • Peso Muerto Rumano • Prensa"),
                WeeklyRoutineWorkout("4", "J", "Hombro y Trapecio", "Press Militar • Elevaciones Laterales • Encogimientos"),
                WeeklyRoutineWorkout("5", "V", "Brazo Completo", "Curl Martillo • Press Francés • Fondos")
            )
        ),
        WeeklyRoutineData(
            id = "w2",
            title = "Definición Verano",
            tag = "Hace 3 meses",
            isActive = false,
            daysPerWeek = 6,
            totalWorkouts = 6,
            difficulty = 4.0f,
            quality = 88f,
            workouts = listOf(
                 WeeklyRoutineWorkout("1", "L", "Full Body A", "Sentadilla • Press Banca • Remo Pendlay"),
                 WeeklyRoutineWorkout("2", "M", "HIIT & Core", "Sprints • Burpees • Plancha Abdominal"),
                 WeeklyRoutineWorkout("3", "X", "Full Body B", "Peso Muerto • Press Militar • Dominadas")
            )
        ),
        WeeklyRoutineData(
            id = "w3",
            title = "Fuerza 5x5",
            tag = "Ayer",
            isActive = false,
            daysPerWeek = 3,
            totalWorkouts = 3,
            difficulty = 2.5f,
            quality = 90f,
            workouts = listOf(
                WeeklyRoutineWorkout("1", "L", "Sesión A", "Sentadilla 5x5 • Banca 5x5 • Remo 5x5"),
                WeeklyRoutineWorkout("2", "X", "Sesión B", "Sentadilla 5x5 • Militar 5x5 • Peso Muerto 1x5"),
                WeeklyRoutineWorkout("3", "V", "Sesión A", "Sentadilla 5x5 • Banca 5x5 • Remo 5x5")
            )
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
