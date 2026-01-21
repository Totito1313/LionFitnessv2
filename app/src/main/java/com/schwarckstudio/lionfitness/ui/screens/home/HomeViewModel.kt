package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.ui.components.home.FigmaRoutineDay
import com.schwarckstudio.lionfitness.ui.components.home.FigmaWeeklyRoutine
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
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // 1. Observe Active Program
    private val activeProgramFlow = routinesRepository.getAllPrograms()
        .map { list -> list.find { it.program.isActive } } // Find active program context

    // 2. Observe Active Weekly Routine (Independent)
    private val activeWeeklyRoutineFlow = routinesRepository.getAllWeeklyRoutines()
        .map { list -> list.find { it.weeklyRoutine.isActive } } // Find active weekly routine

    // 3. Combined Logic to determine WHICH Weekly Routine to show
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeWeeklyRoutine: StateFlow<FigmaWeeklyRoutine?> = combine(
        activeProgramFlow,
        activeWeeklyRoutineFlow
    ) { activeProgram, activeWeekly ->
        // Logic: Program takes precedence
        if (activeProgram != null) {
            // Determine CURRENT WEEK index
            val startDate = Instant.ofEpochMilli(activeProgram.program.startDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val today = LocalDate.now()
            val daysDiff = ChronoUnit.DAYS.between(startDate, today)
            val currentWeekIndex = (daysDiff / 7).toInt().coerceAtLeast(0)
            
            // Get the WeeklyRoutineEntity for this week
            // Since we don't have direct mapping in `ProgramWithWeeklyRoutines` about "which index is which week" reliably without sorting or crossref,
            // we will fetch the CrossRefs for this program to find the correct WeeklyRoutineID.
            Triple(activeProgram.program.id, currentWeekIndex, true)
        } else if (activeWeekly != null) {
            Triple(activeWeekly.weeklyRoutine.id, 0, false)
        } else {
            null
        }
    }.flatMapLatest { target ->
        if (target == null) {
            flowOf(null)
        } else {
            val (parentId, weekIndex, isProgram) = target
            
            if (isProgram) {
                // Fetch Program CrossRefs to find the WeeklyRoutineID for this week
                routinesRepository.getProgramWeeklyRoutineCrossRefs(parentId).flatMapLatest { crossRefs ->
                    // Find the weekly routine ID for the calculated weekIndex (assuming 1-based in DB usually, let's +1)
                    val targetWeekNumber = weekIndex + 1
                    // Fallback to last week if we overshot, or 1st if not found, or strict?
                    // Let's safe-guard:
                    val maxWeek = crossRefs.maxOfOrNull { it.weekNumber } ?: 1
                    val safeWeekNumber = targetWeekNumber.coerceIn(1, maxWeek)
                    
                    val ref = crossRefs.find { it.weekNumber == safeWeekNumber }
                    
                    if (ref != null) {
                        fetchWeeklyRoutineDetails(ref.weeklyRoutineId, isProgram = true, programName = "Programa Activo", weekLabel = "SEMANA $safeWeekNumber")
                    } else {
                        flowOf(null) // Should not happen if data is consistent
                    }
                }
            } else {
                // It is just a weekly routine ID
                fetchWeeklyRoutineDetails(parentId, isProgram = false)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private fun fetchWeeklyRoutineDetails(
        weeklyRoutineId: String, 
        isProgram: Boolean,
        programName: String? = null,
        weekLabel: String? = null
    ): Flow<FigmaWeeklyRoutine?> {
        return combine(
            routinesRepository.getWeeklyRoutineWithRoutines(weeklyRoutineId),
            routinesRepository.getWeeklyRoutineCrossRefs(weeklyRoutineId)
        ) { weeklyWithRoutines, crossRefs ->
            if (weeklyWithRoutines == null) return@combine null
            
            val entity = weeklyWithRoutines.weeklyRoutine
            val routines = weeklyWithRoutines.routines // These are RoutineEntity objects, wait, `WeeklyRoutineWithRoutines` has `routines: List<RoutineEntity>` usually.
            // Check `WeeklyRoutineWithRoutines` definition. It is `val routines: List<RoutineEntity>`.
            // But we might need specialized data like `isCompleted`. 
            // `RoutineEntity` has `lastPerformed`.
            
            buildFigmaModel(entity, routines, crossRefs, isProgram, programName, weekLabel)
        }
    }

    private fun buildFigmaModel(
        weeklyRoutine: WeeklyRoutineEntity,
        routines: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity>,
        crossRefs: List<WeeklyRoutineRoutineCrossRef>,
        isProgram: Boolean,
        programName: String?,
        weekLabel: String?
    ): FigmaWeeklyRoutine {
        val today = LocalDate.now()
        val todayDayOfWeek = today.dayOfWeek.value // 1 (Mon) - 7 (Sun)
        
        // Map integer 1..7 to "L", "M", "X", "J", "V", "S", "D"
        val dayLetters = listOf("L", "M", "X", "J", "V", "S", "D")
        
        // Helper to map DB day string (assuming "L", "M" etc stored?) to index or strict mapping
        // CrossRef `dayOfWeek` is String. Let's assume it stores "L", "M"... or "MONDAY"?
        // Checking `WeeklyRoutineRoutineCrossRef`: `val dayOfWeek: String, // "L", "M", "X", etc.`
        // Okay, it matches.

        // Build list of 7 days
        val uiDays = (1..7).map { dayIndex ->
            val letter = dayLetters[dayIndex - 1]
            val dayNumber = today.minusDays((todayDayOfWeek - dayIndex).toLong()).dayOfMonth // Calculate actual date number for this week view?
            // OR implies generic week view? 
            // Figma card shows dates "20, 21, 22...". It implies a CALENDAR view of the CURRENT week.
            // So we should map the current calendar week to the routine slots.
            
            val isToday = (dayIndex == todayDayOfWeek)
            
            // Find valid routine for this day letter
            val crossRef = crossRefs.find { it.dayOfWeek.equals(letter, ignoreCase = true) }
            val hasWorkout = crossRef != null
            
            var isCompleted = false
            if (hasWorkout) {
                // Find the routine entity to check status
                val routine = routines.find { it.id == crossRef!!.routineId }
                if (routine != null) {
                    // Check completion. 
                    // Heuristic: `lastPerformed` matches TODAY?
                    // Or if it's in the past days of this week?
                    // If LastPerformed >= StartOfThisDay
                    val lastPerf = routine.lastPerformed
                    if (lastPerf != null) {
                         val lastDate = Instant.ofEpochMilli(lastPerf)
                             .atZone(ZoneId.systemDefault())
                             .toLocalDate()
                         // If we executed it TODAY or on the specific date this card represents?
                         // If the card represents "This Week", and today is Wednesday.
                         // Monday's workout (Completed) should have lastPerformed == Monday's Date.
                         
                         // Determine the date of this specific day column
                         val thisDayDate = today.minusDays((todayDayOfWeek - dayIndex).toLong())
                         isCompleted = (lastDate == thisDayDate)
                    }
                }
            }

            FigmaRoutineDay(
                letter = letter,
                dayNumber = dayNumber,
                isWorkoutDay = hasWorkout,
                isCompleted = isCompleted,
                isRest = !hasWorkout && (dayIndex == 7 || dayIndex == 4), // Heuristic for Rest visuals if needed
                isToday = isToday
            )
        }

        val completedCount = uiDays.count { it.isCompleted }
        val totalWorkoutDays = uiDays.count { it.isWorkoutDay }

        return FigmaWeeklyRoutine(
            id = weeklyRoutine.id,
            name = if (isProgram) programName ?: weeklyRoutine.name else weeklyRoutine.name,
            subtitle = if (isProgram) "Programa Activo" else "Rutina Semanal", // Customize subtitle
            weekLabel = weekLabel ?: "SEMANA 1", // Fallback
            completedCount = completedCount,
            totalWorkoutDays = totalWorkoutDays,
            days = uiDays,
            gradientStart = if (isProgram) Color(0xFF66A1F3) else Color(0xFF22C9A6), // Example differentiation
            gradientEnd = if (isProgram) Color(0xFF22C9A6) else Color(0xFF66A1F3)
        )
    }

    init {
        _uiState.value = HomeUiState.Success
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    object Success : HomeUiState() // State is now held in `activeWeeklyRoutine`
    data class Error(val message: String) : HomeUiState()
}

