package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.data.mapper.toDomain
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.ui.components.routines.detail.groupMuscles
import javax.inject.Inject

data class RoutineDetailUiState(
    val routine: RoutineEntity? = null,
    val exercises: List<RoutineDetailExerciseUiModel> = emptyList(),
    val usedIn: List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity> = emptyList(),
    val muscleFocus: Map<String, Float> = emptyMap(), // For Radar Chart
    val totalSets: Int = 0,
    val estimatedCalories: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

data class RoutineDetailExerciseUiModel(
    val exercise: com.schwarckstudio.lionfitness.domain.model.Exercise,
    val sets: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>
)

@HiltViewModel
class RoutineDetailViewModel @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    workoutRepository: WorkoutRepository,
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

    private val shownRoutineId = MutableStateFlow<String?>(null)

    /** Las veces que se entrenó esta rutina, de la más reciente a la más antigua. */
    val history: StateFlow<List<WorkoutSessionEntity>> =
        combine(shownRoutineId, workoutRepository.getAllSessions()) { id, sessions ->
            sessions.filter { it.routineId == id && it.endTime != null }.sortedByDescending { it.startTime }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var loading: Job? = null

    fun loadRoutine(routineId: String) {
        shownRoutineId.value = routineId
        loading?.cancel()
        loading = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.routine?.id != routineId, error = null) }
            
            try {
                // Load routine with exercises
                val routineFlow = routinesRepository.getRoutineWithExercises(routineId)
                val exercisesFlow = routinesRepository.getRoutineExercisesDetails(routineId)
                val setsFlow = routinesRepository.getRoutineSets(routineId)

                // Fetch usage (not a flow usually, but suspend function)
                val usedInList = routinesRepository.getWeeklyRoutinesUsingRoutine(routineId)

                combine(routineFlow, exercisesFlow, setsFlow) { routineWithExercises, exercisesDetails, routineSets ->
                    if (routineWithExercises != null) {
                        val exercises = routineWithExercises.exercises
                        // Map to UI Model containing full sets list
                        // Create Map for Robust Lookup (Fix missing GIF)
                        val exercisesMap = exercises.associateBy { it.id }

                        val exercisesUiList = exercisesDetails.map { detail ->
                            val exerciseSets = routineSets.filter { it.exerciseId == detail.exercise.id }.sortedBy { it.setNumber }
                            val entityExercise = exercisesMap[detail.exercise.id] ?: detail.exercise
                            val robustExercise = entityExercise.toDomain()

                            RoutineDetailExerciseUiModel(
                                exercise = robustExercise,
                                sets = exerciseSets
                            )
                        }

                        // Lo que trabaja cada músculo se mide en series, no en ejercicios
                        val muscleFocus = groupMuscles(
                            exercisesUiList.groupBy { it.exercise.target.lowercase() }
                                .mapValues { (_, items) -> items.sumOf { it.sets.size }.toFloat() }
                        )

                        // Calculate total sets
                        val totalSets = exercisesUiList.sumOf { it.sets.size }
                        
                        // Estimate calories (5 cal/min for strength, 8 for cardio)
                        val durationMinutes = (routineWithExercises.routine.suggestedDuration / 60000).toInt()
                        val hasCardio = exercises.any { it.category.lowercase().contains("cardio") }
                        val caloriesPerMin = if (hasCardio) 8 else 5
                        val estimatedCalories = durationMinutes * caloriesPerMin
                        
                        _uiState.update {
                            it.copy(
                                routine = routineWithExercises.routine,
                                exercises = exercisesUiList,
                                usedIn = usedInList,
                                muscleFocus = muscleFocus,
                                totalSets = totalSets,
                                estimatedCalories = estimatedCalories,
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
                        error = "Error al cargar rutina: ${e.message}"
                    )
                }
            }
        }
    }

    fun softDeleteRoutine(routineId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            routinesRepository.softDeleteRoutine(routineId)
            onDeleted()
        }
    }

    fun toggleFavorite(routineId: String) {
        viewModelScope.launch {
            routinesRepository.toggleRoutineFavorite(routineId)
        }
    }
}
