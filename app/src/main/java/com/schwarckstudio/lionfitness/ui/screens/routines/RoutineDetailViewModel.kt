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
    val usedIn: List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class RoutineDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val shareContentUseCase: com.schwarckstudio.lionfitness.domain.usecase.sharing.ShareContentUseCase,
    private val qrCodeGenerator: com.schwarckstudio.lionfitness.util.QrCodeGenerator
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RoutineDetailUiState())
    val uiState: StateFlow<RoutineDetailUiState> = _uiState.asStateFlow()
    
    // Sharing State
    private val _shareState = MutableStateFlow<com.schwarckstudio.lionfitness.data.model.Resource<android.graphics.Bitmap>?>(null)
    val shareState: StateFlow<com.schwarckstudio.lionfitness.data.model.Resource<android.graphics.Bitmap>?> = _shareState.asStateFlow()

    fun clearShareState() {
        _shareState.value = null
    }

    fun shareRoutine(routineId: String) {
        viewModelScope.launch {
            _shareState.value = com.schwarckstudio.lionfitness.data.model.Resource.Loading()
            
            val linkResult = shareContentUseCase(routineId, com.schwarckstudio.lionfitness.data.dto.export.ExportType.ROUTINE)
            
            if (linkResult is com.schwarckstudio.lionfitness.data.model.Resource.Success) {
                // Generate QR from Link
                val qrResult = qrCodeGenerator.generateQrCode(linkResult.data!!)
                _shareState.value = qrResult
            } else {
                _shareState.value = com.schwarckstudio.lionfitness.data.model.Resource.Error((linkResult as com.schwarckstudio.lionfitness.data.model.Resource.Error).message ?: "Error generando enlace")
            }
        }
    }

    fun loadRoutine(routineId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Load routine with exercises
                val routineFlow = routinesRepository.getRoutineWithExercises(routineId)
                val exercisesFlow = routinesRepository.getRoutineExercisesDetails(routineId)

                // Fetch usage (not a flow usually, but suspend function)
                val usedInList = routinesRepository.getWeeklyRoutinesUsingRoutine(routineId)

                combine(routineFlow, exercisesFlow) { routineWithExercises, exercisesDetails ->
                    if (routineWithExercises != null) {
                        _uiState.update {
                            it.copy(
                                routine = routineWithExercises.routine,
                                exercises = exercisesDetails,
                                usedIn = usedInList,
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
                // ...
            }
        }
    }
}
