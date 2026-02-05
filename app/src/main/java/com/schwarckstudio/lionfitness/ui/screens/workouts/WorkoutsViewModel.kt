package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutExerciseSummary
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutHistoryData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class WorkoutsUiState(
    val thisWeekWorkouts: List<WorkoutHistoryData> = emptyList(),
    val lastWeekWorkouts: List<WorkoutHistoryData> = emptyList(),
    val olderWorkouts: List<WorkoutHistoryData> = emptyList(),
    val isLoading: Boolean = true,
    val deleteConfirmationSessionId: String? = null
)

/**
 * Navigation/UI events emitted by the ViewModel
 */
sealed class WorkoutsEvent {
    data class NavigateToActiveWorkout(val sessionId: String? = null) : WorkoutsEvent()
    data class NavigateToCreateRoutine(val exerciseIds: List<String>) : WorkoutsEvent()
    data class ShareWorkout(val sessionId: String, val shareText: String) : WorkoutsEvent()
    data class Error(val message: String) : WorkoutsEvent()
}

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val routinesRepository: RoutinesRepository,
    private val exerciseRepository: com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
) : ViewModel() {
    
    // Colores de acento rotativos para las tarjetas
    private val accentColors = listOf(
        Color(0xFF6366F1), // Indigo
        Color(0xFFEC4899), // Pink
        Color(0xFF10B981), // Green
        Color(0xFFF59E0B), // Amber
        Color(0xFF3B82F6), // Blue
        Color(0xFF8B5CF6)  // Purple
    )
    
    // Event channel for one-time navigation/UI events
    private val _events = Channel<WorkoutsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    
    // Internal state for delete confirmation
    private val _deleteConfirmation = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    
    val uiState: StateFlow<WorkoutsUiState> = combine(
        workoutRepository.getAllSessionsWithSets(),
        routinesRepository.getAllIndividualRoutines(),
        exerciseRepository.getExercises("es"), // Assuming ES for now, TODO: Get from user prefs
        _deleteConfirmation
    ) { sessionsWithSets, routines, exercises, deleteId ->
        val now = Calendar.getInstance()
        val startOfThisWeek = getStartOfWeek(now)
        val startOfLastWeek = getStartOfLastWeek(now)
        
        // Maps for O(1) lookups
        val routineIconMap = routines.associate { 
            it.routine.id to it.routine.iconKey 
        }
        val exerciseNameMap = exercises.associate { 
            it.id to it.name 
        }
        val exerciseMuscleMap = exercises.associate {
            it.id to it.bodyPart
        }
        
        val mappedWorkouts = sessionsWithSets.map { sessionWithSets -> 
            mapSessionToHistoryData(sessionWithSets, routineIconMap, exerciseNameMap, exerciseMuscleMap) 
        }
        
        WorkoutsUiState(
            thisWeekWorkouts = mappedWorkouts.filter { it.timestamp >= startOfThisWeek },
            lastWeekWorkouts = mappedWorkouts.filter { 
                it.timestamp >= startOfLastWeek && it.timestamp < startOfThisWeek 
            },
            olderWorkouts = mappedWorkouts.filter { it.timestamp < startOfLastWeek },
            isLoading = false,
            deleteConfirmationSessionId = deleteId
        )
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutsUiState()
    )
    
    /**
     * Request delete confirmation
     */
    fun requestDelete(sessionId: String) {
        _deleteConfirmation.value = sessionId
    }
    
    /**
     * Dismiss delete confirmation
     */
    fun dismissDelete() {
        _deleteConfirmation.value = null
    }

    /**
     * Confirm and delete the workout session
     */
    fun confirmDelete() {
        val sessionId = _deleteConfirmation.value ?: return
        deleteWorkoutSession(sessionId)
        dismissDelete()
    }
    
    /**
     * Delete a workout session from history
     */
    private fun deleteWorkoutSession(sessionId: String) {
        viewModelScope.launch {
            try {
                workoutRepository.deleteSession(sessionId)
            } catch (e: Exception) {
                _events.send(WorkoutsEvent.Error("Error al eliminar el entrenamiento"))
            }
        }
    }
    
    /**
     * Start a new workout based on a previous session's exercises
     * This copies the exercises but starts fresh with new sets
     */
    fun repeatWorkout(sessionId: String) {
        viewModelScope.launch {
            try {
                // sessionId is enough for ActiveWorkoutManager to load previous session as template
                // logic handled in ActiveWorkoutManager or we pass it
                // For now, simple navigation
                _events.send(WorkoutsEvent.NavigateToActiveWorkout(sessionId))
            } catch (e: Exception) {
                _events.send(WorkoutsEvent.Error("Error al iniciar entrenamiento"))
            }
        }
    }
    
    /**
     * Create a new routine from a workout session's exercises
     */
    fun createRoutineFromWorkout(sessionId: String) {
        viewModelScope.launch {
            try {
                val sessionWithSets = workoutRepository.getSessionWithSets(sessionId).firstOrNull()
                if (sessionWithSets != null) {
                    val exerciseIds = sessionWithSets.sets
                        .map { it.exerciseId }
                        .distinct()
                    
                    _events.send(WorkoutsEvent.NavigateToCreateRoutine(exerciseIds))
                } else {
                    _events.send(WorkoutsEvent.Error("No se pudo obtener el entrenamiento"))
                }
            } catch (e: Exception) {
                _events.send(WorkoutsEvent.Error("Error al crear rutina"))
            }
        }
    }
    
    /**
     * Share workout summary
     */
    fun shareWorkout(sessionId: String) {
        viewModelScope.launch {
            try {
                val sessionWithSets = workoutRepository.getSessionWithSets(sessionId).firstOrNull()
                if (sessionWithSets != null) {
                    val session = sessionWithSets.session
                    val exerciseCount = sessionWithSets.sets.map { it.exerciseId }.distinct().size
                    val setCount = sessionWithSets.sets.size
                    val durationMin = session.durationSeconds / 60
                    
                    val shareText = """
                        🦁 LionFitness - Entrenamiento Completado
                        
                        💪 ${session.name}
                        ⏱️ $durationMin minutos
                        📋 $exerciseCount ejercicios, $setCount series
                        🔥 ${session.totalCalories} kcal
                        ⚖️ ${session.totalVolumeKg.toInt()} kg de volumen
                    """.trimIndent()
                    
                    _events.send(WorkoutsEvent.ShareWorkout(sessionId, shareText))
                }
            } catch (e: Exception) {
                _events.send(WorkoutsEvent.Error("Error al compartir"))
            }
        }
    }
    
    /**
     * Start an empty workout (no routine)
     */
    fun startEmptyWorkout() {
        viewModelScope.launch {
            _events.send(WorkoutsEvent.NavigateToActiveWorkout(null))
        }
    }
    
    private fun mapSessionToHistoryData(
        sessionWithSets: com.schwarckstudio.lionfitness.data.local.relation.WorkoutSessionWithSets,
        routineIconMap: Map<String, String?>,
        exerciseNameMap: Map<String, String>,
        exerciseMuscleMap: Map<String, String>
    ): WorkoutHistoryDataWithTimestamp {
        val session = sessionWithSets.session
        val sets = sessionWithSets.sets
        
        val dateFormat = SimpleDateFormat("d 'de' MMMM, yyyy", Locale("es", "ES"))
        // dayOfWeek removed from data class
        
        val date = Date(session.startTime)
        val colorIndex = session.name.hashCode().mod(accentColors.size).let { 
            if (it < 0) it + accentColors.size else it 
        }
        
        val iconKey = session.routineId?.let { routineIconMap[it] }
        
        // 1. Calculate Records
        val recordsCount = sets.count { it.isPersonalRecord }
        
        // 2. Map Exercises & Muscle Groups
        // Group by exerciseId
        val setsByExercise = sets.groupBy { it.exerciseId }
        val exercisesList = setsByExercise.map { (exerciseId, exerciseSets) ->
            WorkoutExerciseSummary(
                id = exerciseId,
                name = exerciseNameMap[exerciseId] ?: "Ejercicio",
                setsCompleted = exerciseSets.size,
                totalReps = exerciseSets.sumOf { it.reps },
                maxWeight = exerciseSets.maxOfOrNull { it.weight }
            )
        }

        // Get unique muscle groups from exercises in this workout
        val muscleGroups = sets.mapNotNull { set -> 
            exerciseMuscleMap[set.exerciseId] 
        }.distinct().take(3) // Limit to 3 tags for UI
        
        // 3. Performance Graph Data
        val sortedExercises = setsByExercise.entries.sortedBy { entry ->
            entry.value.minOfOrNull { it.completedAt } ?: 0L
        }
        
        val graphData = sortedExercises.map { (_, sets) ->
            sets.sumOf { it.weight * it.reps }.toFloat()
        }

        val volumeVal = session.totalVolumeKg.toInt()
        val volumeString = if (volumeVal >= 1000) {
           String.format(Locale.US, "%.1fk", volumeVal / 1000f)
        } else {
           "$volumeVal"
        }

        return WorkoutHistoryDataWithTimestamp(
            data = WorkoutHistoryData(
                id = session.id,
                routineName = session.name,
                date = dateFormat.format(date),
                durationMinutes = (session.durationSeconds / 60).toInt(),
                activeMinutes = (session.durationSeconds / 60).toInt(), // Placeholder using total duration
                exerciseCount = exercisesList.size,
                volumeKg = volumeString,
                caloriesBurned = session.totalCalories,
                accentColor = accentColors[colorIndex],
                iconKey = iconKey,
                muscleGroups = muscleGroups,
                isPr = recordsCount > 0,
                prCount = recordsCount,
                exercises = exercisesList,
                performanceGraphData = graphData
            ),
            timestamp = session.startTime
        )
    }
    
    private fun getStartOfWeek(calendar: Calendar): Long {
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
    
    private fun getStartOfLastWeek(calendar: Calendar): Long {
        val cal = calendar.clone() as Calendar
        cal.add(Calendar.WEEK_OF_YEAR, -1)
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}

// Clase auxiliar interna para ordenar y filtrar
private data class WorkoutHistoryDataWithTimestamp(
    val data: WorkoutHistoryData,
    val timestamp: Long
)

// Extensión para permitir filtrar y mantener solo los datos
private fun List<WorkoutHistoryDataWithTimestamp>.filter(predicate: (WorkoutHistoryDataWithTimestamp) -> Boolean): List<WorkoutHistoryData> {
    return this.asSequence()
        .filter(predicate)
        .map { it.data }
        .toList()
}
