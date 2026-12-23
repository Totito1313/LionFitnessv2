package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetExerciseDetailUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetNextLoadUseCase
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.screens.training.components.sessionsOf
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [sessions] va de la más reciente a la más antigua. */
data class ExerciseDetailUiState(val exercise: Exercise? = null, val sessions: List<ExerciseSession>? = null, val nextLoad: NextLoad? = null)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    getExercise: GetExerciseDetailUseCase,
    workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    getNextLoad: GetNextLoadUseCase
) : ViewModel() {

    private val exerciseId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ExerciseDetailUiState> = exerciseId.filterNotNull()
        .flatMapLatest { id -> combine(getExercise(id), workoutRepository.getAllSessionsWithSets()) { exercise, all -> ExerciseDetailUiState(exercise, all.sessionsOf(id), getNextLoad(id)) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseDetailUiState())

    fun toggleFavorite() {
        val exercise = uiState.value.exercise ?: return
        viewModelScope.launch { exerciseRepository.setFavorite(exercise.id, !exercise.isFavorite) }
    }

    fun setExerciseId(id: String) {
        exerciseId.value = id
    }
}
