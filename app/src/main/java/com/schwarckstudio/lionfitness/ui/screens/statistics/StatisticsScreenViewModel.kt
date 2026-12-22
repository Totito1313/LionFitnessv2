package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.bestFirst

/** Cuánto se mira hacia atrás y en qué trozos se parte. */
enum class StatsRange(val buckets: Int, val monthly: Boolean) {
    Month(5, false), Quarter(13, false), Year(12, true);

    /** El primer día de cada trozo, del más antiguo al actual. */
    fun starts(today: LocalDate): List<LocalDate> {
        val current = if (monthly) today.withDayOfMonth(1) else today.weekStart()
        return (buckets - 1 downTo 0).map { if (monthly) current.minusMonths(it.toLong()) else current.minusWeeks(it.toLong()) }
    }
}

enum class StatsMetric { Workouts, Volume, Time, Sets;

    fun of(reports: List<WorkoutReport>): Double = when (this) {
        Workouts -> reports.size.toDouble()
        Volume -> reports.sumOf { it.volumeKg }
        Time -> reports.sumOf { it.seconds } / 60.0
        Sets -> reports.sumOf { it.workingSets }.toDouble()
    }
}

data class StatsBucket(val start: LocalDate, val values: Map<StatsMetric, Double>)

data class LiftRecord(val exercise: ExerciseReport, val mark: Mark, val date: Long)

data class Stats(
    val buckets: List<StatsBucket>,
    val totals: Map<StatsMetric, Double>,
    /** El mismo tiempo, justo antes, para comparar. Null si entonces no se entrenó. */
    val previous: Map<StatsMetric, Double>?,
    val muscles: List<Pair<MuscleGroup, Int>>,
    /** Series de cada músculo, contando media la de los que acompañan. */
    val muscleWork: Map<Muscle, Float>,
    val records: List<LiftRecord>
)

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val hasWorkouts: Boolean = false,
    val range: StatsRange = StatsRange.Month,
    val stats: Stats? = null
)

@HiltViewModel
class StatisticsScreenViewModel @Inject constructor(getReports: GetWorkoutReportsUseCase) : ViewModel() {

    private val range = MutableStateFlow(StatsRange.Month)

    val uiState: StateFlow<StatisticsUiState> = combine(getReports(), range) { reports, range ->
        StatisticsUiState(isLoading = false, hasWorkouts = reports.isNotEmpty(), range = range, stats = statsOf(reports, range, LocalDate.now()))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatisticsUiState())

    fun setRange(range: StatsRange) {
        this.range.value = range
    }
}

/** Los grupos que conviene no dejar de lado: si uno falta, se dice. */
val MAIN_MUSCLES = listOf(
    MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.LEGS, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.ABS
)

fun statsOf(reports: List<WorkoutReport>, range: StatsRange, today: LocalDate): Stats {
    val starts = range.starts(today)
    val first = starts.first()
    val dated = reports.map { it.startTime.toLocalDate() to it }
    val current = dated.filter { (date, _) -> date >= first }
    // El periodo actual va por la mitad: se compara con los mismos días del anterior, no con el anterior entero
    val previousFirst = if (range.monthly) first.minusMonths(range.buckets.toLong()) else first.minusWeeks(range.buckets.toLong())
    val previousLast = if (range.monthly) today.minusMonths(range.buckets.toLong()) else today.minusWeeks(range.buckets.toLong())
    val previous = dated.filter { (date, _) -> date in previousFirst..previousLast }.map { it.second }
    val inRange = current.map { it.second }
    return Stats(
        buckets = starts.mapIndexed { index, start ->
            val end = starts.getOrNull(index + 1) ?: today.plusDays(1)
            StatsBucket(start, StatsMetric.entries.associateWith { metric -> metric.of(current.filter { (date, _) -> date >= start && date < end }.map { it.second }) })
        },
        totals = StatsMetric.entries.associateWith { it.of(inRange) },
        previous = StatsMetric.entries.associateWith { it.of(previous) }.takeIf { previous.isNotEmpty() },
        muscles = inRange.flatMap { it.muscles.entries }.groupBy({ it.key }, { it.value }).mapValues { it.value.sum() }.toList().sortedByDescending { it.second },
        muscleWork = inRange.map { it.muscleWork to 1 }.totalWork(),
        records = recordsOf(inRange)
    )
}

/** La mejor marca de cada ejercicio que fue récord en [reports], la más reciente primero. */
fun recordsOf(reports: List<WorkoutReport>): List<LiftRecord> =
    reports.flatMap { report -> report.records.mapNotNull { exercise -> exercise.record?.let { LiftRecord(exercise, it.mark, report.startTime) } } }
        .groupBy { it.exercise.exerciseId }.map { (_, list) -> list.minWith(compareBy(bestFirst) { it.mark }) }.sortedByDescending { it.date }
