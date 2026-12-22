package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.DoneWorkout
import com.schwarckstudio.lionfitness.domain.logic.completedPlanDays
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.ui.components.workouts.weekStreak
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineItem
import com.schwarckstudio.lionfitness.ui.screens.routines.toItem
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekSummary
import com.schwarckstudio.lionfitness.ui.screens.workouts.weekSummary
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekDayIndex
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

/** Lo que manda el plan en uso para hoy. */
data class TodayPlan(
    /** El programa, si el plan es parte de uno; si no, el plan semanal. */
    val planName: String,
    /** La rutina de cada día, de lunes a domingo; null es descanso. */
    val days: List<RoutineItem?>,
    val completed: List<Boolean>,
    val today: Int
) {
    val routine: RoutineItem? get() = days[today]
    val isDone: Boolean get() = completed[today]

    /** El primer día de esta semana que se quedó sin hacer. */
    val missed: Int? get() = (0 until today).firstOrNull { days[it] != null && !completed[it] }

    /** Cuántos días faltan para el próximo entrenamiento, mirando también la semana que viene. */
    val daysToNext: Int? get() = (1..7).firstOrNull { days[(today + it) % 7] != null && (today + it > 6 || !completed[today + it]) }
    fun routineIn(daysAhead: Int): RoutineItem? = days[(today + daysAhead) % 7]
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String? = null,
    val plan: TodayPlan? = null,
    /** Favoritas primero y después las que se hicieron más recientemente. */
    val routines: List<RoutineItem> = emptyList(),
    val week: WeekSummary? = null,
    val recent: List<WorkoutReport> = emptyList(),
    val setsByDay: Map<LocalDate, Int> = emptyMap(),
    val streakWeeks: Int = 0
)

private class Plans(val plan: PlanDays?, val routines: List<RoutineItem>)
private class PlanDays(val name: String, val days: List<RoutineItem?>)

@HiltViewModel
class HomeViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase,
    repository: RoutinesRepository,
    userRepository: UserRepository
) : ViewModel() {

    private val userName: Flow<String?> = userRepository.profile.map { it.displayName }.onStart { emit(null) }

    private val plans: Flow<Plans> = combine(
        repository.getAllIndividualRoutines(),
        repository.getAllWeeklyRoutines(),
        repository.getAllWeeklyRoutineCrossRefs(),
        repository.getAllPrograms(),
        repository.getAllProgramWeeklyRoutineCrossRefs()
    ) { routines, weekly, days, programs, programWeeks ->
        val items = routines.associate { it.routine.id to it.toItem() }
        val active = weekly.find { it.weeklyRoutine.isActive }?.weeklyRoutine
        val program = programs.find { it.program.isActive && programWeeks.any { week -> week.programId == it.program.id && week.weeklyRoutineId == active?.id } }
        val refs = days.filter { it.weeklyRoutineId == active?.id }
        Plans(
            plan = active?.let {
                PlanDays(program?.program?.name ?: it.name, (0..6).map { day ->
                    refs.filter { ref -> weekDayIndex(ref.dayOfWeek) == day }.sortedBy { ref -> ref.orderInDay }.firstNotNullOfOrNull { ref -> items[ref.routineId] }
                })
            },
            routines = routines.sortedWith(compareByDescending<RoutineWithExercises> { it.routine.isFavorite }
                .thenByDescending { it.routine.lastPerformed ?: 0L }).mapNotNull { items[it.routine.id] }
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(getReports(), plans, userName) { reports, plans, name ->
        val today = LocalDate.now()
        val setsByDay = reports.groupBy { it.startTime.toLocalDate() }.mapValues { (_, day) -> day.sumOf { it.workingSets } }
        HomeUiState(
            isLoading = false,
            userName = name?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() },
            plan = plans.plan?.takeIf { plan -> plan.days.any { it != null } }?.let { plan ->
                val done = reports.map { DoneWorkout(it.session.routineId, it.startTime.toLocalDate()) }
                TodayPlan(plan.name, plan.days, completedPlanDays(plan.days.map { it?.id }, done, today.weekStart()), today.dayOfWeek.value - 1)
            },
            routines = plans.routines.take(8),
            week = weekSummary(reports, today),
            recent = reports.take(3),
            setsByDay = setsByDay,
            streakWeeks = weekStreak(setsByDay.keys, today)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
