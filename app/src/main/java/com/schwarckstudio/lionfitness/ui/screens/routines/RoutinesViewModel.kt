package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCardData
import com.schwarckstudio.lionfitness.ui.components.routines.Routine
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineData
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyRoutineWorkout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutinesViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutinesUiState())
    
    val uiState: StateFlow<RoutinesUiState> = combine(
        routinesRepository.getAllIndividualRoutines(),
        routinesRepository.getAllWeeklyRoutines(),
        routinesRepository.getAllPrograms()
    ) { routines, weeklyRoutines, programs ->
        RoutinesUiState(
            routines = routines.map { it.toUiModel() },
            weeklyRoutines = weeklyRoutines.map { it.toUiModel() },
            programs = programs.map { it.toUiModel() }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoutinesUiState()
    )

    // --- Mappers ---

    private fun RoutineWithExercises.toUiModel(): Routine {
        // Map pseudo-random colors based on ID for visual consistency
        val accentColor = when (routine.id.hashCode() % 4) {
            0 -> Color(0xFF6366F1) // Indigo
            1 -> Color(0xFFEC4899) // Pink
            2 -> Color(0xFF10B981) // Emerald
            else -> Color(0xFFF59E0B) // Amber
        }

        return Routine(
            id = routine.id,
            name = routine.name,
            description = routine.description ?: "Sin descripción",
            imageUrl = "",
            exercisesCount = exercises.size,
            estimatedMinutes = (routine.suggestedDuration / 60000).toInt(), // assuming ms
            accentColor = accentColor,
            isActive = false, // Logic for active state could be checking execution status
            muscleFocus = calculateMuscleFocus(exercises)
        )
    }

    private fun calculateMuscleFocus(exercises: List<com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity>): Map<String, Float> {
        if (exercises.isEmpty()) return emptyMap()
        
        // Count exercises per body part
        val counts = exercises.groupBy { it.bodyPart }
            .mapValues { it.value.size.toFloat() }
        
        // Normalize (divide by total exercises to get percentage/ratio)
        val total = exercises.size.toFloat()
        return counts.mapValues { it.value / total }
    }

    private fun WeeklyRoutineWithRoutines.toUiModel(): WeeklyRoutineData {
        // Map actual routines associated with the weekly routine
        val workoutsList = routines.mapIndexed { index, routine ->
            WeeklyRoutineWorkout(
                id = routine.id,
                letter = "D${index + 1}", // Simple day letter/code
                title = routine.name,
                subtitle = routine.description?.takeIf { it.isNotBlank() } ?: "${routine.suggestedDuration / 60000} min"
            )
        }

        return WeeklyRoutineData(
            id = weeklyRoutine.id,
            title = weeklyRoutine.name,
            tag = if(weeklyRoutine.isActive) "EN USO" else "Inactivo",
            isActive = weeklyRoutine.isActive,
            workouts = workoutsList,
            daysPerWeek = if (workoutsList.isNotEmpty()) workoutsList.size else 0,
            totalWorkouts = if (workoutsList.isNotEmpty()) workoutsList.size else 0,
            difficulty = weeklyRoutine.difficulty.value.toFloat() + 0.5f,
            quality = weeklyRoutine.compositionQuality
        )
    }

    private fun ProgramWithWeeklyRoutines.toUiModel(): ProgramCardData {
        
        // Random color based on ID hash to vary UI
        val color = when (program.id.hashCode() % 3) {
            0 -> Color(0xFF6366F1)
            1 -> Color(0xFF10B981)
            else -> Color(0xFFEC4899)
        }
        
        // Calculate progress roughly
        val totalDurationMillis = program.endDate - program.startDate
        val elapsedMillis = System.currentTimeMillis() - program.startDate
        val calculatedProgress = if (program.isActive && totalDurationMillis > 0) {
            (elapsedMillis.toFloat() / totalDurationMillis).coerceIn(0f, 1f)
        } else {
            0f
        }

        return ProgramCardData(
            id = program.id,
            name = program.name,
            description = program.description ?: "",
            weeksDuration = (totalDurationMillis / (7L * 24 * 60 * 60 * 1000)).toInt().coerceAtLeast(1),
            daysPerWeek = if (weeklyRoutines.isNotEmpty()) weeklyRoutines.size else 4,
            level = program.difficulty.label,
            accentColor = color,
            progress = calculatedProgress,
            isActive = program.isActive,
            caloriesBurned = ((program.executionCount * 300) / 7).coerceAtLeast(0)
        )
    }
    fun onToggleActiveWeeklyRoutine(id: String, isActive: Boolean) {
        viewModelScope.launch {
            if (isActive) {
                routinesRepository.setWeeklyRoutineActive(id)
            } else {
                routinesRepository.setWeeklyRoutineInactive(id)
            }
        }
    }

    fun onDeleteWeeklyRoutine(id: String) {
        viewModelScope.launch {
            routinesRepository.deleteWeeklyRoutine(id)
        }
    }

    fun onDeleteRoutine(id: String) {
        viewModelScope.launch {
            routinesRepository.deleteRoutine(id)
        }
    }
}

data class RoutinesUiState(
    val routines: List<Routine> = emptyList(),
    val weeklyRoutines: List<WeeklyRoutineData> = emptyList(),
    val programs: List<ProgramCardData> = emptyList()
)
