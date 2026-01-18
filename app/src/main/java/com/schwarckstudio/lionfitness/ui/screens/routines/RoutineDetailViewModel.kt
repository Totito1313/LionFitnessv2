package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RoutineDetailUiState(
    val routine: RoutineEntity? = null,
    val exercises: List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class RoutineDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RoutineDetailUiState())
    val uiState: StateFlow<RoutineDetailUiState> = _uiState.asStateFlow()
    
    fun loadRoutine(routineId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Load routine with exercises
                val routineFlow = routinesRepository.getRoutineWithExercises(routineId)
                val exercisesFlow = routinesRepository.getRoutineExercisesDetails(routineId)

                combine(routineFlow, exercisesFlow) { routineWithExercises, exercisesDetails ->
                    if (routineWithExercises != null) {
                        _uiState.update {
                            it.copy(
                                routine = routineWithExercises.routine,
                                exercises = exercisesDetails,
                                isLoading = false,
                                error = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Rutina no encontrada"
                            )
                        }
                    }
                }.collect()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }
}
