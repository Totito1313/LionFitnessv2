package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.domain.logic.BarLoad
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Moods
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.RoundNumber
import com.schwarckstudio.lionfitness.domain.logic.TapeChange
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.logic.WorkoutFacts
import com.schwarckstudio.lionfitness.domain.logic.moodsOf
import com.schwarckstudio.lionfitness.domain.logic.roundNumbers
import com.schwarckstudio.lionfitness.domain.logic.tapeChanges
import com.schwarckstudio.lionfitness.domain.logic.workoutFactsOf
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetNextLoadUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Lo próximo que se entrena, con lo que hay que cargar en sus barras. */
data class NextBar(val routine: RoutineLook, val daysAhead: Int, val loads: List<BarLoad>)

/** Un ejercicio que se puede proponer, con lo que trabaja para dibujarlo. */
data class Move(val name: String, val work: BodyWork)

/** Todo lo que cuentan los widgets y no estaba ya en su pantalla. */
data class WidgetFacts(
    val workouts: WorkoutFacts = WorkoutFacts(),
    val bar: NextBar? = null,
    /** El programa en marcha, si ya empezó. */
    val program: ProgramItem? = null,
    val rounds: List<RoundNumber> = emptyList(),
    val tape: List<TapeChange> = emptyList(),
    val ranks: RankBoard? = null,
    val moods: Moods = Moods(),
    /** Con qué se trabaja cada músculo: lo que la persona ya hace, primero. */
    val moves: Map<Muscle, List<Move>> = emptyMap(),
    /** La barra y los discos del gimnasio. */
    val barKilos: Double = PlateCalculator.BARS.first(),
    val discs: List<Double> = PlateCalculator.PLATES
) {
    /** Los discos de cada lado para cargar [kilos]. */
    fun plates(kilos: Double): List<Double> = PlateCalculator.calculatePlates(kilos, barKilos, discs)

    /** Si ese widget tiene algo que enseñar. */
    fun has(block: Block): Boolean = when (block) {
        Block.HomeBar -> bar != null
        Block.HomeVersus, Block.ProgressVersus -> workouts.versus.lastTotal > 0
        Block.HomeSince -> workouts.since.isNotEmpty()
        Block.HomeProgram -> program != null
        Block.HomeHour, Block.ProgressHour -> workouts.hours != null
        Block.HomeRound, Block.ProgressRound -> rounds.isNotEmpty()
        Block.HomeThen, Block.ProgressThen -> workouts.then.isNotEmpty()
        Block.HomeRanks, Block.ProgressRanks -> ranks?.muscles?.isNotEmpty() == true
        Block.HomeTape -> tape.isNotEmpty()
        Block.HomeMood -> moods.last.isNotEmpty()
        else -> true
    }
}

private const val BARS = 3
private const val MOVES = 3
private const val BARBELL = "barbell"

@HiltViewModel
class WidgetsViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase,
    getPlans: GetPlansUseCase,
    getBody: GetBodyUseCase,
    journal: JournalDao,
    exercises: ExerciseRepository,
    private val settings: SettingsRepository,
    private val nextLoad: GetNextLoadUseCase
) : ViewModel() {

    private val gym = combine(settings.barWeight, settings.availablePlates, ::Pair).distinctUntilChanged()

    val facts: StateFlow<WidgetFacts> = combine(
        combine(getReports(), exercises.getAllExercises(), ::Pair), combine(getPlans(), gym, ::Pair), getBody(), journal.getEntries()
    ) { (reports, catalog), (plans, gym), body, entries ->
        val today = LocalDate.now()
        val barbells = catalog.filter { it.isBarbell }.map { it.id }.toSet()
        val done = reports.flatMap { it.exercises }.groupingBy { it.exerciseId }.eachCount()
        WidgetFacts(
            workouts = workoutFactsOf(reports, today),
            bar = plans.next?.let { nextBar(it, barbells, gym.first, gym.second) },
            program = plans.programs.find { it.id == plans.inUse.programId && it.currentWeek > 0 },
            rounds = roundNumbers(reports, barbells, today),
            tape = tapeChanges(body.series.filterKeys { it in BodyMetric.PERIMETERS }, today),
            ranks = Ranks.boardOf(reports, body.form, today, body::weightOn),
            moods = moodsOf(reports, entries),
            moves = Muscle.entries.associateWith { muscle ->
                catalog.filter { it.sameAs == null && !it.isStretch && (it.work.muscles[muscle] ?: 0f) >= 1f }
                    .sortedWith(compareByDescending<Exercise> { done[it.id] ?: 0 }.thenByDescending { it.isFavorite }.thenBy { it.work.muscles.size }.thenBy { it.name }).distinctBy { it.name }.take(MOVES).map { Move(it.name, it.work) }
            },
            barKilos = gym.first,
            discs = gym.second.toList().ifEmpty { PlateCalculator.PLATES }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WidgetFacts())

    private val Exercise.isBarbell: Boolean get() = BARBELL in equipment.lowercase() && measure == Measure.WEIGHT

    /** Los discos de lo que toca: lo que propone la app o, si no propone nada, lo que pide la rutina. Null si ese día no se carga ninguna barra. */
    private suspend fun nextBar(next: Upcoming<RoutineLook>, barbells: Set<String>, bar: Double, plates: Set<Double>): NextBar? {
        val loads = next.what.exercises.filter { it.exerciseId in barbells }.mapNotNull { line ->
            val asked = line.main?.let { set -> (set.repsMin..maxOf(set.repsMin, set.repsMax ?: 0)).takeIf { set.repsMin > 0 } }
            val kilos = nextLoad(line.exerciseId, asked)?.kilos ?: line.main?.targetWeight?.takeIf { it > 0 } ?: return@mapNotNull null
            BarLoad(line, kilos, PlateCalculator.calculatePlates(kilos, bar, plates.toList().ifEmpty { PlateCalculator.PLATES }))
        }.take(BARS)
        return if (loads.isEmpty()) null else NextBar(next.what, next.daysAhead, loads)
    }
}
