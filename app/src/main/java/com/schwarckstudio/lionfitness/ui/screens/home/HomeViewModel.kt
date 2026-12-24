package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.DoneWorkout
import com.schwarckstudio.lionfitness.domain.logic.FirstSteps
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.HomeTop
import com.schwarckstudio.lionfitness.domain.logic.Insights
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.WeekRecap
import com.schwarckstudio.lionfitness.domain.logic.YearRecap
import com.schwarckstudio.lionfitness.domain.logic.YearShown
import com.schwarckstudio.lionfitness.domain.logic.asSeenInWeek
import com.schwarckstudio.lionfitness.domain.logic.challengesOf
import com.schwarckstudio.lionfitness.domain.logic.completedPlanDays
import com.schwarckstudio.lionfitness.domain.logic.insightsOf
import com.schwarckstudio.lionfitness.domain.logic.liftsOf
import com.schwarckstudio.lionfitness.domain.logic.strengthCurve
import com.schwarckstudio.lionfitness.domain.logic.sumByWeek
import com.schwarckstudio.lionfitness.domain.logic.sumLastWeekSoFar
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.domain.logic.trainedIn
import com.schwarckstudio.lionfitness.domain.logic.weekRecapOf
import com.schwarckstudio.lionfitness.domain.logic.weekStreak
import com.schwarckstudio.lionfitness.domain.logic.yearRecapOf
import com.schwarckstudio.lionfitness.domain.logic.yearToShow
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.ui.screens.statistics.LiftRecord
import com.schwarckstudio.lionfitness.ui.screens.statistics.recordsOf
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekSummary
import com.schwarckstudio.lionfitness.ui.screens.workouts.weekSummary
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekDayIndex
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Lo que manda el plan en uso para hoy. */
data class TodayPlan(
    /** El programa, si el plan es parte de uno; si no, el plan semanal. */
    val planName: String,
    /** La rutina de cada día, de lunes a domingo; null es descanso. */
    val days: List<RoutineLook?>,
    val completed: List<Boolean>,
    val today: Int
) {
    val routine: RoutineLook? get() = days[today]
    val isDone: Boolean get() = completed[today]

    /** El primer día de esta semana que se quedó sin hacer. */
    val missed: Int? get() = (0 until today).firstOrNull { days[it] != null && !completed[it] }

    /** Cuántos días faltan para el próximo entrenamiento, mirando también la semana que viene. */
    val daysToNext: Int? get() = (1..7).firstOrNull { days[(today + it) % 7] != null && (today + it > 6 || !completed[today + it]) }
    /** Los días del plan que faltan por hacer, también los que se pasaron. */
    val leftRoutines: List<RoutineLook> get() = days.filterIndexed { day, _ -> !completed[day] }.filterNotNull()
    val left: Int get() = leftRoutines.size
    fun routineIn(daysAhead: Int): RoutineLook? = days[(today + daysAhead) % 7]
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String? = null,
    val plan: TodayPlan? = null,
    /** Favoritas primero y después las que se hicieron más recientemente. */
    val routines: List<RoutineLook> = emptyList(),
    val week: WeekSummary? = null,
    val recent: List<WorkoutReport> = emptyList(),
    /** Los que lleva en total. */
    val workouts: Int = 0,
    val setsByDay: Map<LocalDate, Int> = emptyMap(),
    val streakWeeks: Int = 0,
    val steps: FirstSteps = FirstSteps.of(0, 0, 0, 0),
    /** Los kilos de las últimas semanas, de la más antigua a la actual, y los de la pasada a estas alturas. */
    val volume: List<Double> = emptyList(),
    val volumeBefore: Double = 0.0,
    /** En cuáles de las últimas semanas se entrenó. */
    val weeksTrained: List<Boolean> = emptyList(),
    /** Los del último mes. */
    val records: List<LiftRecord> = emptyList(),
    val muscles: MuscleWeek? = null,
    val insights: Insights = Insights(),
    val challenges: List<Challenge> = emptyList(),
    /** Las series de esta semana de cada músculo con meta. */
    val sets: List<GoalProgress> = emptyList(),
    /** Los kilos de este mes. */
    val monthKilos: Double = 0.0,
    /** El lunes de cada semana de [volume]. */
    val volumeWeeks: List<LocalDate> = emptyList(),
    /** La fuerza del último mes: cuánto cambió, cómo ha ido y con qué ejercicios. */
    val lifts: List<Lift> = emptyList(),
    val strength: List<Double> = emptyList(),
    /** Lo que se hizo cada día de este mes. */
    val monthDays: Map<LocalDate, RoutineLook> = emptyMap(),
    val weightGoal: Double? = null,
    val weights: List<BodyMeasurementEntity> = emptyList(),
    /** Los siete días de esta semana: lo que se hizo en cada uno. */
    val weekDone: List<GlanceDay> = List(7) { GlanceDay(null, false) },
    /** Cómo fue la semana que se acaba, y el año. Solo cuando toca contarlo. */
    val recap: WeekRecap? = null,
    val year: YearRecap? = null,
    /** Cómo se ve lo de arriba. */
    val top: HomeTop = HomeTop.Slide
)

/** Lo trabajado en los últimos siete días: series por grupo, de más a menos, y músculo a músculo. */
data class MuscleWeek(val groups: List<Pair<MuscleGroup, Int>>, val work: BodyWork)

private const val VOLUME_WEEKS = 6
private const val STREAK_WEEKS = 8
private const val STRENGTH_DAYS = 30L
private const val STRENGTH_STEPS = 6

private class Plans(val plan: PlanDays?, val routines: List<RoutineLook>, val weeklyPlans: Int)
private class PlanDays(val name: String, val days: List<RoutineLook?>)

@HiltViewModel
class HomeViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase,
    getLooks: GetRoutineLooksUseCase,
    repository: RoutinesRepository,
    private val bodyDao: BodyDao,
    userRepository: UserRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val userName: Flow<String?> = userRepository.profile.map { it.displayName }.onStart { emit(null) }

    private val plans: Flow<Plans> = combine(
        getLooks(),
        repository.getAllWeeklyRoutines(),
        repository.getAllWeeklyRoutineCrossRefs(),
        repository.getAllPrograms(),
        repository.getAllProgramWeeklyRoutineCrossRefs()
    ) { looks, weekly, days, programs, programWeeks ->
        val items = looks.byId
        val active = weekly.find { it.weeklyRoutine.isActive }?.weeklyRoutine
        val program = programs.find { it.program.isActive && programWeeks.any { week -> week.programId == it.program.id && week.weeklyRoutineId == active?.id } }
        val refs = days.filter { it.weeklyRoutineId == active?.id }
        Plans(
            plan = active?.let {
                PlanDays(program?.program?.name ?: it.name, (0..6).map { day ->
                    refs.filter { ref -> weekDayIndex(ref.dayOfWeek) == day }.sortedBy { ref -> ref.orderInDay }.firstNotNullOfOrNull { ref -> items[ref.routineId] }
                })
            },
            routines = items.values.sortedWith(compareByDescending<RoutineLook> { it.isFavorite }.thenByDescending { it.last?.day?.toEpochDay() ?: 0L }),
            weeklyPlans = weekly.size
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        combine(getReports(), settings.yearShown.map(YearShown::read), ::Pair), plans, userName, bodyDao.getAll(), settings.setGoals.map(SetGoals::read)
    ) { (reports, yearShown), plans, name, body, goals ->
        val today = LocalDate.now()
        val setsByDay = reports.groupBy { it.startTime.toLocalDate() }.mapValues { (_, day) -> day.sumOf { it.workingSets } }
        val weights = body.filter { it.metric == BodyMetric.WEIGHT }
        val day = { report: WorkoutReport -> report.startTime.toLocalDate() }
        val lifts = liftsOf(reports, today.minusDays(STRENGTH_DAYS), today)
        HomeUiState(
            isLoading = false,
            userName = name?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() },
            plan = plans.plan?.takeIf { plan -> plan.days.any { it != null } }?.let { plan ->
                val done = reports.map { DoneWorkout(it.session.routineId, it.startTime.toLocalDate()) }
                TodayPlan(plan.name, plan.days, completedPlanDays(plan.days.map { it?.id }, done, today.weekStart()), today.dayOfWeek.value - 1)
            },
            routines = plans.routines.take(8),
            week = weekSummary(reports, today),
            recent = reports.take(3), workouts = reports.size,
            setsByDay = setsByDay,
            streakWeeks = weekStreak(setsByDay.keys, today),
            steps = FirstSteps.of(plans.routines.size, reports.size, plans.weeklyPlans, weights.size),
            volume = reports.sumByWeek(today, VOLUME_WEEKS, day) { it.volumeKg },
            volumeBefore = reports.sumLastWeekSoFar(today, day) { it.volumeKg },
            weeksTrained = reports.sumByWeek(today, STREAK_WEEKS, day) { 1.0 }.map { it > 0 },
            records = recordsOf(reports.filter { day(it) > today.minusDays(30) }, reports),
            volumeWeeks = (VOLUME_WEEKS - 1L downTo 0L).map { today.weekStart().minusWeeks(it) },
            lifts = lifts, strength = strengthCurve(lifts, today.minusDays(STRENGTH_DAYS), today, STRENGTH_STEPS),
            monthDays = reports.filter { YearMonth.from(day(it)) == YearMonth.from(today) }.groupBy(day).mapValues { (_, same) -> same.maxBy { it.workingSets }.toLook() },
            muscles = reports.filter { day(it) > today.minusDays(7) }.muscleWeek(),
            challenges = challengesOf(reports, YearMonth.from(today)), insights = insightsOf(reports, today),
            sets = SetGoals.progress(reports.trainedIn(today.weekStart()), goals).asSeenInWeek(),
            monthKilos = reports.filter { YearMonth.from(day(it)) == YearMonth.from(today) }.sumOf { it.volumeKg },
            weights = weights,
            weekDone = (0L..6L).map { today.weekStart().plusDays(it) }.map { date -> reports.filter { day(it) == date }.maxByOrNull { it.workingSets }.let { GlanceDay(it?.toLook(), it != null) } },
            recap = weekRecapOf(reports, goals, plans.plan?.days?.count { it != null }, today),
            year = yearToShow(yearShown, reports, today)?.let { yearRecapOf(reports, it, today) }
        )
    }.combine(settings.homeTop) { state, top -> state.copy(top = HomeTop.read(top)) }.combine(settings.weightGoal) { state, goal -> state.copy(weightGoal = goal) }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun setTop(top: HomeTop) {
        viewModelScope.launch { settings.setHomeTop(top.name) }
    }

    fun saveWeight(value: Double) {
        viewModelScope.launch { bodyDao.save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, LocalDate.now().toEpochDay(), value))) }
    }

    fun deleteWeight(measurement: BodyMeasurementEntity) {
        viewModelScope.launch { bodyDao.delete(listOf(measurement.metric), measurement.day) }
    }
}

private fun List<WorkoutReport>.muscleWeek(): MuscleWeek? {
    val groups = flatMap { it.muscles.entries }.groupBy({ it.key }, { it.value }).mapValues { it.value.sum() }.toList().sortedByDescending { it.second }
    return if (groups.isEmpty()) null else MuscleWeek(groups, map { it.muscleWork to 1 }.totalWork())
}
