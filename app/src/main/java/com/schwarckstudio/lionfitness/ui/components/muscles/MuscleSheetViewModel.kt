package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.MuscleProfile
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.muscleProfileOf
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MuscleSheetState(
    val profile: MuscleProfile,
    /** Sin peso no hay rango. */
    val knowsWeight: Boolean,
    /** Los ejercicios que le dan rango, por su nombre; vacío si ninguno lo mide bien. */
    val rankedBy: List<String>
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MuscleSheetViewModel @Inject constructor(
    getWorkoutReports: GetWorkoutReportsUseCase,
    getBody: GetBodyUseCase,
    exerciseRepository: ExerciseRepository,
    settings: SettingsRepository
) : ViewModel() {

    private val chosen = MutableStateFlow<Muscle?>(null)
    private val names = settings.language.flatMapLatest(exerciseRepository::getExercises).map { all -> all.associate { it.id to it.name } }

    val uiState: StateFlow<MuscleSheetState?> = combine(
        getWorkoutReports(), getBody(), settings.setGoals.map(SetGoals::read), names, chosen
    ) { reports, body, goals, known, muscle ->
        muscle?.let {
            val today = LocalDate.now()
            val board = Ranks.boardOf(reports, body.form, today, body::weightOn)
            MuscleSheetState(
                muscleProfileOf(it, reports, goals, body.series, board, today), knowsWeight = board != null,
                rankedBy = Ranks.exercisesFor(it).mapNotNull { id -> known[id] }
            )
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun show(muscle: Muscle) { chosen.value = muscle }
}
