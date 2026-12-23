package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Balance
import com.schwarckstudio.lionfitness.domain.logic.ExerciseNumbers
import com.schwarckstudio.lionfitness.domain.logic.ExerciseOption
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.domain.logic.balancesOf
import com.schwarckstudio.lionfitness.domain.logic.bestPair
import com.schwarckstudio.lionfitness.domain.logic.lastTrained
import com.schwarckstudio.lionfitness.domain.logic.numbersOf
import com.schwarckstudio.lionfitness.domain.logic.trainedIn
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusclesUiState(
    val isLoading: Boolean = true,
    /** El lunes de la semana que se mira. */
    val monday: LocalDate = LocalDate.now().weekStart(),
    /** Qué día es hoy, de 0 a 6; null si se mira una semana que ya pasó. */
    val today: Int? = null,
    val hasOlder: Boolean = false,
    val sets: List<TrainedSets> = emptyList(),
    /** Las de la semana anterior a esa. */
    val setsBefore: List<TrainedSets> = emptyList(),
    /** Los entrenos de cada día, por su nombre. */
    val workouts: List<List<String>> = List(7) { emptyList() },
    val goals: Map<Muscle, SetGoal> = SetGoals.read(null),
    val progress: List<GoalProgress> = emptyList(),
    /** Los ejercicios que se pueden proponer para llegar a una meta. */
    val options: List<ExerciseOption> = emptyList(),
    /** Los rangos; null si no se sabe cuánto pesa. */
    val board: RankBoard? = null,
    /** El último día que se entrenó cada músculo. */
    val trained: Map<Muscle, LocalDate> = emptyMap(),
    val balances: List<Balance> = emptyList(),
    /** Los dos ejercicios que más sentido tiene comparar; null si aún no los hay. */
    val pair: Pair<ExerciseNumbers, ExerciseNumbers>? = null
) {
    fun nameOf(exerciseId: String): String? = options.find { it.id == exerciseId }?.name?.replaceFirstChar { it.uppercase() }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MusclesViewModel @Inject constructor(
    getWorkoutReports: GetWorkoutReportsUseCase,
    getBody: GetBodyUseCase,
    exerciseRepository: ExerciseRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val weeksBack = MutableStateFlow(0)
    private val catalog = settings.language.flatMapLatest(exerciseRepository::getExercises)

    val uiState: StateFlow<MusclesUiState> = combine(
        getWorkoutReports(), getBody(), catalog, settings.setGoals.map(SetGoals::read), weeksBack
    ) { reports, body, exercises, goals, back ->
        val today = LocalDate.now()
        val times = reports.flatMap { report -> report.exercises.map { it.exerciseId } }.groupingBy { it }.eachCount()
        weekOf(reports, today, back, goals).copy(
            options = exercises.map { ExerciseOption(it.id, it.name, times[it.id] ?: 0, it.work) },
            board = Ranks.boardOf(reports, body.form, today, body::weightOn), trained = reports.lastTrained(), balances = balancesOf(reports, today),
            pair = bestPair(reports)?.let { (a, b) -> numbersOf(a.exerciseId, reports, emptyList())!! to numbersOf(b.exerciseId, reports, emptyList())!! }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MusclesUiState())

    fun olderWeek() = weeksBack.update { if (uiState.value.hasOlder) it + 1 else it }

    fun thisWeek() { weeksBack.value = 0 }

    fun newerWeek() = weeksBack.update { (it - 1).coerceAtLeast(0) }

    /** Null vuelve a la meta sugerida. */
    fun setGoal(muscle: Muscle, goal: SetGoal?) {
        viewModelScope.launch {
            val goals = SetGoals.read(settings.setGoals.first())
            settings.setSetGoals(SetGoals.write(goals + (muscle to (goal ?: SetGoals.suggested(muscle)))))
        }
    }
}

/** La semana de hace [back] semanas; lo que no depende de ella se añade después. */
internal fun weekOf(reports: List<WorkoutReport>, today: LocalDate, back: Int, goals: Map<Muscle, SetGoal>): MusclesUiState {
    val monday = today.weekStart().minusWeeks(back.toLong())
    val sets = reports.trainedIn(monday)
    return MusclesUiState(
        isLoading = false,
        monday = monday,
        today = if (back == 0) today.dayOfWeek.value - 1 else null,
        hasOlder = reports.any { it.startTime.toLocalDate() < monday },
        sets = sets,
        setsBefore = reports.trainedIn(monday.minusWeeks(1)),
        workouts = List(7) { day -> reports.filter { it.startTime.toLocalDate() == monday.plusDays(day.toLong()) }.sortedBy { it.startTime }.map { it.name } },
        goals = goals,
        progress = SetGoals.progress(sets, goals)
    )
}
