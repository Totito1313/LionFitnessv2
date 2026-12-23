package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.MuscleProfile
import com.schwarckstudio.lionfitness.domain.logic.MuscleThen
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.muscleProfileOf
import com.schwarckstudio.lionfitness.domain.logic.muscleThen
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
import kotlinx.coroutines.launch

data class MuscleSheetState(
    val profile: MuscleProfile,
    /** Sin peso no hay rango. */
    val knowsWeight: Boolean,
    /** Los ejercicios que le dan rango, por su nombre; vacío si ninguno lo mide bien. */
    val rankedBy: List<String>,
    /** Las primeras semanas frente a las últimas; null si aún no hay un antes. */
    val then: MuscleThen? = null,
    /** Cómo dijo la persona que lo ve, la última vez. */
    val look: JournalEntryEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MuscleSheetViewModel @Inject constructor(
    getWorkoutReports: GetWorkoutReportsUseCase,
    getBody: GetBodyUseCase,
    exerciseRepository: ExerciseRepository,
    settings: SettingsRepository,
    private val journal: JournalDao
) : ViewModel() {

    private val chosen = MutableStateFlow<Muscle?>(null)
    private val names = settings.language.flatMapLatest(exerciseRepository::getExercises).map { all -> all.associate { it.id to it.name } }

    private val looked = combine(getBody(), journal.getEntries()) { body, entries -> body to entries.filter { it.look != null } }

    val uiState: StateFlow<MuscleSheetState?> = combine(
        getWorkoutReports(), looked, settings.setGoals.map(SetGoals::read), names, chosen
    ) { reports, (body, looks), goals, known, muscle ->
        muscle?.let {
            val today = LocalDate.now()
            val board = Ranks.boardOf(reports, body.form, today, body::weightOn)
            MuscleSheetState(
                muscleProfileOf(it, reports, goals, body.series, board, today), knowsWeight = board != null,
                rankedBy = Ranks.exercisesFor(it).mapNotNull { id -> known[id] },
                then = muscleThen(it, reports, body.series, looks, today), look = looks.firstOrNull { entry -> entry.muscle == it }
            )
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun show(muscle: Muscle) { chosen.value = muscle }

    /** Una vez al día: cambiar de idea el mismo día lo corrige. */
    fun look(muscle: Muscle, level: Int) {
        val today = LocalDate.now().toEpochDay()
        viewModelScope.launch { journal.saveEntries(listOf(JournalEntryEntity("look:$muscle:$today", today, System.currentTimeMillis(), muscle = muscle, look = level))) }
    }
}
