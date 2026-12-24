package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.SimilarExercise
import com.schwarckstudio.lionfitness.domain.logic.similarTo
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetExerciseDetailUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetExercisesUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetNextLoadUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.screens.training.components.sessionsOf
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [sessions] va de la más reciente a la más antigua; [routines] son las que lo llevan, y [similar], otros que trabajan lo mismo. */
data class ExerciseDetailUiState(
    val exercise: Exercise? = null, val sessions: List<ExerciseSession>? = null, val nextLoad: NextLoad? = null,
    val routines: List<RoutineLook> = emptyList(), val similar: List<SimilarExercise> = emptyList()
)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    getExercise: GetExerciseDetailUseCase,
    workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    getNextLoad: GetNextLoadUseCase,
    getExercises: GetExercisesUseCase,
    settings: SettingsRepository,
    getLooks: GetRoutineLooksUseCase
) : ViewModel() {

    private val exerciseId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ExerciseDetailUiState> = exerciseId.filterNotNull()
        .flatMapLatest { id ->
            // Lo suyo sale enseguida; lo que hay que buscar entre todo lo demás se añade cuando está
            val catalog = settings.language.flatMapLatest { getExercises(it) }
            val around = combine(getExercise(id).filterNotNull(), catalog, getLooks(), workoutRepository.getAllSessionsWithSets()) { exercise, all, looks, sessions ->
                val times = sessions.flatMap { (_, sets) -> sets.map { it.exerciseId }.distinct() }.groupingBy { it }.eachCount()
                looks.byId.values.filter { look -> look.exercises.any { it.exerciseId == id } } to similarTo(exercise, all, times)
            }.flowOn(Dispatchers.Default).onStart { emit(emptyList<RoutineLook>() to emptyList()) }
            combine(getExercise(id), workoutRepository.getAllSessionsWithSets(), around) { exercise, all, (routines, similar) ->
                ExerciseDetailUiState(exercise, all.sessionsOf(id), getNextLoad(id), routines, similar)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseDetailUiState())

    fun toggleFavorite() {
        val exercise = uiState.value.exercise ?: return
        viewModelScope.launch { exerciseRepository.setFavorite(exercise.id, !exercise.isFavorite) }
    }

    fun setExerciseId(id: String) {
        exerciseId.value = id
    }
}
