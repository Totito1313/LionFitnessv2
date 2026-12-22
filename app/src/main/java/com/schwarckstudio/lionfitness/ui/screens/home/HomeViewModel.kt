package com.schwarckstudio.lionfitness.ui.screens.home

import com.schwarckstudio.lionfitness.util.weekDayIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.ui.components.home.FigmaRoutineDay
import com.schwarckstudio.lionfitness.ui.components.home.FigmaWeeklyRoutine
import com.schwarckstudio.lionfitness.ui.components.home.HeatMapDay
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import androidx.compose.ui.graphics.Color

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val routinesRepository: RoutinesRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // 1. Weekly Routine Logic (Active Program or Weekly Routine)
    val activeWeeklyRoutine: StateFlow<FigmaWeeklyRoutine?> = combine(
        routinesRepository.getAllWeeklyRoutines(),
        routinesRepository.getAllPrograms()
    ) { weeklyRoutines, programs ->
        val activeWeekly = weeklyRoutines.find { it.weeklyRoutine.isActive }
        Pair(activeWeekly, programs)
    }.flatMapLatest { (activeWeekly, programs) ->
        if (activeWeekly != null) {
            val entity = activeWeekly.weeklyRoutine
            if (entity.isProgramExecution) {
                val program = programs.find { p -> p.weeklyRoutines.any { it.id == entity.id } }
                fetchWeeklyRoutineDetails(entity.id, isProgram = true, programName = program?.program?.name)
            } else {
                fetchWeeklyRoutineDetails(entity.id, isProgram = false)
            }
        } else {
            flowOf(null)
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    // Helper for Icon Mapping
    private fun getRoutineIcon(name: String, key: String?): String {
        // If key exists and maps to a known Samsung Icon, use it
        // Otherwise, use name-based mapping as fallback
        if (key != null) {
            // Check if key corresponds to known icons in SamsungQuickRoutineIcons?
            // Since we don't have a direct map, we can infer or just return generic if not found.
            // For now, let's map common keys or names.
        }

        val lowerName = name.lowercase()
        return when {
            lowerName.contains("pierna") || lowerName.contains("leg") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.Running // Approx for legs
            lowerName.contains("brazo") || lowerName.contains("arm") || lowerName.contains("biceps") || lowerName.contains("triceps") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore // Flexed arm approx
            lowerName.contains("pecho") || lowerName.contains("chest") || lowerName.contains("push") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore
            lowerName.contains("espalda") || lowerName.contains("back") || lowerName.contains("pull") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore
            lowerName.contains("hombr") || lowerName.contains("shoulder") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore
            lowerName.contains("abs") || lowerName.contains("abdomen") || lowerName.contains("core") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.EnergyScore
            lowerName.contains("cardio") || lowerName.contains("run") -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.Running
            else -> com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.Running // Default fallback
        }
    }

    // 2. Workout History (Last 5 sessions)
    val workoutHistory: StateFlow<List<WorkoutHistoryData>> = workoutRepository.getAllSessionsWithSets()
        .map { sessions ->
            sessions.take(5).map { mapToWorkoutHistoryData(it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4. Fetch Quick Routines (Favorites + "All" Folder)
    val quickRoutines: StateFlow<List<com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem>> = routinesRepository.getAllIndividualRoutines()
        .map { routines ->
            val favorites = routines.filter { it.routine.isFavorite }

            val quickItems = favorites.take(5).map { routineWithExercises ->
                com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem(
                    id = routineWithExercises.routine.id,
                    title = routineWithExercises.routine.name,
                    iconKey = routineWithExercises.routine.iconKey,
                    // Fallback to path if key is missing/invalid, or just use key logic in UI
                    iconPath = if (routineWithExercises.routine.iconKey == null) getRoutineIcon(routineWithExercises.routine.name, null) else null,
                    color = Color(0xFF30A198)
                )
            }.toMutableList()

            // Always add "All Routines" folder if there are routines
            if (routines.isNotEmpty()) {
                 quickItems.add(
                     com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem(
                        id = "all",
                        title = "Ver todas",
                        iconPath = com.schwarckstudio.lionfitness.ui.components.home.SamsungQuickRoutineIcons.FolderRoot,
                        count = routines.size,
                        color = Color(0xFF30A198)
                    )
                 )
            }
            quickItems
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 5. AI Recommendations (Random user routines for now)
    val aiRoutines: StateFlow<List<com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem>> = routinesRepository.getAllIndividualRoutines()
        .map { routines ->
            if (routines.isEmpty()) {
                emptyList()
            } else {
                // Randomly select 3 routines
                routines.shuffled().take(3).map { routineWithExercises ->
                    com.schwarckstudio.lionfitness.ui.components.home.QuickRoutineItem(
                        id = routineWithExercises.routine.id,
                        title = routineWithExercises.routine.name,
                        iconKey = routineWithExercises.routine.iconKey,
                        iconPath = if (routineWithExercises.routine.iconKey == null) getRoutineIcon(routineWithExercises.routine.name, null) else null,
                        color = Color(0xFF30A198),
                        isRecommendation = true
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. HeatMap Data (Mock for now)
    val heatMapData: StateFlow<List<HeatMapDay>> = flow {
        emit(generateHeatMapData())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    // 5. Fetch Active Weekly Routine Details
    private fun fetchWeeklyRoutineDetails(
        weeklyRoutineId: String,
        isProgram: Boolean,
        programName: String? = null
    ): Flow<FigmaWeeklyRoutine?> {
        return routinesRepository.getWeeklyRoutineWithRoutines(weeklyRoutineId)
            .flatMapLatest { weeklyWithRoutines ->
                if (weeklyWithRoutines == null) {
                    flowOf(null)
                } else {
                    val weeklyEntity = weeklyWithRoutines.weeklyRoutine
                    
                    // Fetch CrossRefs to know the DAY for each routine
                    routinesRepository.getWeeklyRoutineCrossRefs(weeklyRoutineId)
                        .map { crossRefs ->
                            val today = LocalDate.now()
                            // Calculate start of the current week of the routine
                            // If it's a program, we align with program week? 
                            // For simplicity, let's assume Monday of current week logic or use startDate
                            // If it's active, we want to show the current week's schedule.
                            
                            // Map days (0..6 -> Mon..Sun)
                            val days = (0..6).map { dayIndex ->
                                val dayName = when(dayIndex) {
                                    0 -> "L"
                                    1 -> "M"
                                    2 -> "X"
                                    3 -> "J"
                                    4 -> "V"
                                    5 -> "S"
                                    6 -> "D"
                                    else -> "?"
                                }
                                
                                val date = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).plusDays(dayIndex.toLong())
                                val dayNum = date.dayOfMonth
                                val isToday = date == today
                                
                                // Find routine for this day
                                // The crossRef defines which routine is on which day ("L", "M", etc.)
                                val routineForDayRef = crossRefs.find { weekDayIndex(it.dayOfWeek) == dayIndex }
                                val isRest = routineForDayRef == null
                                val isCompleted = false // TODO: Check execution history for this specific date
                                
                                FigmaRoutineDay(
                                    letter = dayName,
                                    dayNumber = dayNum,
                                    isWorkoutDay = !isRest,
                                    isToday = isToday,
                                    isRest = isRest,
                                    isCompleted = isCompleted
                                )
                            }
                            
                            val completedCount = days.count { it.isCompleted }
                            val totalWorkoutDays = crossRefs.size
                            
                            FigmaWeeklyRoutine(
                                id = weeklyEntity.id,
                                name = programName ?: weeklyEntity.name, // Use Program Name if part of program
                                subtitle = if (isProgram) "${weeklyEntity.name} • 45 min" else "Semana Actual", // TODO: Real duration
                                weekLabel = "SEMANA 1", // TODO: Calculate current week number
                                completedCount = completedCount,
                                totalWorkoutDays = totalWorkoutDays,
                                days = days,
                                isActive = weeklyEntity.isActive,
                                gradientStart = Color(0xFF00C6FF), // TODO: Dynamic colors
                                gradientEnd = Color(0xFF0072FF)
                            )
                        }
                }
            }
    }

    // Mapper for History Data
    private fun mapToWorkoutHistoryData(sessionWithSets: com.schwarckstudio.lionfitness.data.local.relation.WorkoutSessionWithSets): WorkoutHistoryData {
        val session = sessionWithSets.session
        val sets = sessionWithSets.sets
        
        // Date Formatting: "6 de Febrero, 2026"
        val dateObj = Instant.ofEpochMilli(session.startTime).atZone(ZoneId.systemDefault()).toLocalDate()
        val formatter = java.time.format.DateTimeFormatter.ofPattern("d 'de' MMMM, yyyy", java.util.Locale("es", "ES"))
        val date = dateObj.format(formatter).replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }

        // Volume logic
        val volume = sets.sumOf { (it.weight ?: 0.0) * (it.reps ?: 0) }
        val volString = if (volume >= 1000) String.format("%.1fk", volume / 1000) else volume.toInt().toString()
        
        // Icon Logic
        val iconKey = getRoutineIcon(session.name, null) // Pass null key if we don't store it on session yet, or infer from name

        return WorkoutHistoryData(
            id = session.id,
            routineName = session.name,
            date = date, 
            durationMinutes = (session.durationSeconds / 60).toInt(),
            activeMinutes = (session.durationSeconds / 60).toInt(), // Approximation
            exerciseCount = sets.mapNotNull { it.exerciseId }.distinct().size,
            volumeKg = volString,
            caloriesBurned = session.totalCalories,
            accentColor = Color(0xFF00B0FF), // Dynamic color logic?
            iconKey = iconKey, // Use mapped icon path
            muscleGroups = emptyList(), // TODO: Fetch muscle groups
            exercises = emptyList() // TODO: Populate summary
        )
    }

    init {
        _uiState.value = HomeUiState.Success
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    object Success : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
