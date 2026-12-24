package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.Highlight
import com.schwarckstudio.lionfitness.domain.logic.Highlights
import com.schwarckstudio.lionfitness.domain.logic.Insights
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.WholeHistory
import com.schwarckstudio.lionfitness.domain.logic.asSeenInWeek
import com.schwarckstudio.lionfitness.domain.logic.badgesOf
import com.schwarckstudio.lionfitness.domain.logic.challengesOf
import com.schwarckstudio.lionfitness.domain.logic.insightsOf
import com.schwarckstudio.lionfitness.domain.logic.liftsOf
import com.schwarckstudio.lionfitness.domain.logic.strengthCurve
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.domain.logic.trainedIn
import com.schwarckstudio.lionfitness.domain.logic.weekStreak
import com.schwarckstudio.lionfitness.domain.logic.wholeHistoryOf
import com.schwarckstudio.lionfitness.domain.logic.workoutsPerWeek
import com.schwarckstudio.lionfitness.domain.logic.yearsToTell
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.bestFirst
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Cuánto se mira hacia atrás y en qué trozos se parte. */
enum class StatsRange(private val buckets: Int, val monthly: Boolean) {
    Month(5, false), Quarter(13, false), Year(12, true),

    /** Desde el primer entreno. */
    All(0, true);

    /** El primer día de cada trozo, del más antiguo al actual. [since], el día en que se empezó a entrenar: solo cuenta para [All]. */
    fun starts(today: LocalDate, since: LocalDate? = null): List<LocalDate> {
        val current = if (monthly) today.withDayOfMonth(1) else today.weekStart()
        val count = if (this != All) buckets else ChronoUnit.MONTHS.between((since ?: today).withDayOfMonth(1), current).toInt().plus(1).coerceIn(2, MOST_MONTHS)
        return (count - 1 downTo 0).map { if (monthly) current.minusMonths(it.toLong()) else current.minusWeeks(it.toLong()) }
    }

    private companion object {
        const val MOST_MONTHS = 60
    }
}

private const val BADGES_SHOWN = 4
private const val LOOKS_SHOWN = 8

enum class StatsMetric { Workouts, Volume, Time, Sets;

    fun of(reports: List<WorkoutReport>): Double = when (this) {
        Workouts -> reports.size.toDouble()
        Volume -> reports.sumOf { it.volumeKg }
        Time -> reports.sumOf { it.seconds } / 60.0
        Sets -> reports.sumOf { it.workingSets }.toDouble()
    }
}

data class StatsBucket(val start: LocalDate, val values: Map<StatsMetric, Double>)

/** Una marca que superó a todas, y a cuál superó. */
data class LiftRecord(val exercise: ExerciseReport, val mark: Mark, val date: Long, val before: Mark? = null)

data class Stats(
    val buckets: List<StatsBucket>,
    val totals: Map<StatsMetric, Double>,
    /** El mismo tiempo, justo antes, para comparar. Null si entonces no se entrenó. */
    val previous: Map<StatsMetric, Double>?,
    val muscles: List<Pair<MuscleGroup, Int>>,
    /** Series de cada músculo, contando media la de los que acompañan. */
    val muscleWork: BodyWork,
    /** Lo mismo del periodo anterior; null si entonces no se entrenó. */
    val workBefore: BodyWork?,
    val records: List<LiftRecord>
)

/** Lo constante que se es, mirando todo lo entrenado y no solo el periodo elegido. */
data class Habit(val setsByDay: Map<LocalDate, Int> = emptyMap(), val streakWeeks: Int = 0, val perWeek: Double = 0.0)

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val hasWorkouts: Boolean = false,
    val range: StatsRange = StatsRange.Month,
    val stats: Stats? = null,
    /** Los ejercicios con peso que se hicieron en el periodo. */
    val lifts: List<Lift> = emptyList(),
    /** Cómo ha ido la fuerza en conjunto. */
    val strength: List<Double> = emptyList(),
    /** De qué fueron los entrenos, lo que más primero. */
    val looks: List<RoutineLook> = emptyList(),
    val highlights: List<Highlight> = emptyList(),
    val habit: Habit = Habit(),
    /** Los retos de este mes y las insignias que más cerca están de subir. */
    val challenges: List<Challenge> = emptyList(),
    val badges: List<Badge> = emptyList()
)

/** Cada periodo ya calculado, para pasar de uno a otro deslizando sin esperar. */
data class ProgressUiState(
    val isLoading: Boolean = true, val byRange: Map<StatsRange, StatisticsUiState> = emptyMap(), val history: WholeHistory? = null,
    /** Las series de esta semana frente a la meta de cada músculo. */
    val sets: List<GoalProgress> = emptyList(),
    /** Los años que dan para contarse, del último al primero. */
    val years: List<Int> = emptyList(),
    val insights: Insights = Insights()
) {
    val hasWorkouts: Boolean get() = history != null
}

@HiltViewModel
class StatisticsScreenViewModel @Inject constructor(getReports: GetWorkoutReportsUseCase, bodyDao: BodyDao, settings: SettingsRepository) : ViewModel() {
    val uiState: StateFlow<ProgressUiState> = combine(getReports(), bodyDao.getAll(), settings.setGoals.map(SetGoals::read)) { reports, measures, goals ->
        val today = LocalDate.now()
        val weights = measures.filter { it.metric == BodyMetric.WEIGHT }
        ProgressUiState(false, StatsRange.entries.associateWith { progressOf(reports, weights, it, today) }, wholeHistoryOf(reports, today), SetGoals.progress(reports.trainedIn(today.weekStart()), goals).asSeenInWeek(), yearsToTell(reports), insightsOf(reports, today))
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())
}

/** Una marca por semana o por mes: con más, la curva va a escalones. */
private const val MONTH_STEPS = 6
private const val MOST_STEPS = 12

/** Los grupos que conviene no dejar de lado: si uno falta, se dice. */
val MAIN_MUSCLES = listOf(
    MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.LEGS, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.ABS
)

/** [weights], del más antiguo al más reciente. */
internal fun progressOf(reports: List<WorkoutReport>, weights: List<BodyMeasurementEntity>, range: StatsRange, today: LocalDate): StatisticsUiState {
    val since = reports.minOfOrNull { it.startTime.toLocalDate() }
    val from = range.starts(today, since).first()
    val lifts = liftsOf(reports, from, today)
    val days = reports.map { it.startTime.toLocalDate() }
    return StatisticsUiState(
        isLoading = false,
        hasWorkouts = reports.isNotEmpty(),
        range = range,
        stats = statsOf(reports, range, today),
        lifts = lifts, strength = strengthCurve(lifts, maxOf(from, since ?: from), today, if (range == StatsRange.Month) MONTH_STEPS else MOST_STEPS),
        looks = reports.filter { it.startTime.toLocalDate() >= from }.groupBy { it.name }.values.sortedByDescending { it.size }.map { it.first().toLook() }.take(LOOKS_SHOWN),
        highlights = Highlights.of(reports, lifts, weights, from, today),
        habit = Habit(
            reports.groupBy { it.startTime.toLocalDate() }.mapValues { (_, day) -> day.sumOf { it.workingSets } }, weekStreak(days.toSet(), today),
            workoutsPerWeek(days, today)
        ),
        challenges = challengesOf(reports, YearMonth.from(today)),
        badges = badgesOf(reports).sortedWith(compareBy<Badge> { it.next == null }.thenByDescending { it.progress }).take(BADGES_SHOWN)
    )
}

fun statsOf(reports: List<WorkoutReport>, range: StatsRange, today: LocalDate): Stats {
    val starts = range.starts(today, reports.minOfOrNull { it.startTime.toLocalDate() })
    val first = starts.first()
    val dated = reports.map { it.startTime.toLocalDate() to it }
    val current = dated.filter { (date, _) -> date >= first }
    // El periodo actual va por la mitad: se compara con los mismos días del anterior, no con el anterior entero
    val length = starts.size.toLong()
    val previousFirst = if (range.monthly) first.minusMonths(length) else first.minusWeeks(length)
    val previousLast = if (range.monthly) today.minusMonths(length) else today.minusWeeks(length)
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
        workBefore = previous.takeIf { it.isNotEmpty() }?.map { it.muscleWork to 1 }?.totalWork(),
        records = recordsOf(inRange, reports)
    )
}

/** La mejor marca de cada ejercicio que fue récord en [reports], la más reciente primero. Con [all], todo lo entrenado, dice también qué marca había antes. */
fun recordsOf(reports: List<WorkoutReport>, all: List<WorkoutReport> = emptyList()): List<LiftRecord> =
    reports.flatMap { report -> report.records.mapNotNull { exercise -> exercise.record?.let { LiftRecord(exercise, it.mark, report.startTime) } } }
        .groupBy { it.exercise.exerciseId }.map { (_, list) -> list.minWith(compareBy(bestFirst) { it.mark }) }.sortedByDescending { it.date }
        .map { record ->
            val earlier = all.filter { it.startTime < record.date }.flatMap { report -> report.exercises.filter { it.exerciseId == record.exercise.exerciseId }.flatMap { it.workingSets } }
            record.copy(before = earlier.map { it.mark }.minWithOrNull(bestFirst))
        }
