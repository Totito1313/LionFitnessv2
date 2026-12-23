package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Lo entrenado en una semana. [days] va de lunes a domingo. */
data class WeekSummary(val days: List<Boolean>, val today: Int, val workouts: Int, val volumeKg: Double, val seconds: Long, val lastWeekVolumeKg: Double)

sealed interface HistoryPeriod {
    data object ThisWeek : HistoryPeriod
    data object LastWeek : HistoryPeriod
    data class Month(val month: YearMonth) : HistoryPeriod
}

data class WorkoutsUiState(
    val isLoading: Boolean = true,
    val week: WeekSummary? = null,
    val history: List<Pair<HistoryPeriod, List<WorkoutReport>>> = emptyList(),
    val reports: List<WorkoutReport> = emptyList(),
    /** Las series por semana que se quieren de cada músculo. */
    val goals: Map<Muscle, SetGoal> = emptyMap()
)

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase,
    settings: SettingsRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    val uiState: StateFlow<WorkoutsUiState> = combine(getReports(), settings.setGoals.map(SetGoals::read)) { reports, goals ->
        val today = LocalDate.now()
        WorkoutsUiState(isLoading = false, week = weekSummary(reports, today), history = groupHistory(reports, today), reports = reports, goals = goals)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkoutsUiState())

    fun delete(workoutId: String) {
        viewModelScope.launch { workoutRepository.deleteSession(workoutId) }
    }
}

fun weekSummary(reports: List<WorkoutReport>, today: LocalDate): WeekSummary {
    val monday = today.weekStart()
    val byWeek = reports.groupBy { it.startTime.toLocalDate().weekStart() }
    val current = byWeek[monday].orEmpty()
    val trained = current.map { it.startTime.toLocalDate() }.toSet()
    return WeekSummary(
        days = (0L..6L).map { monday.plusDays(it) in trained },
        today = today.dayOfWeek.value - 1,
        workouts = current.size,
        volumeKg = current.sumOf { it.volumeKg },
        seconds = current.sumOf { it.seconds },
        lastWeekVolumeKg = byWeek[monday.minusWeeks(1)].orEmpty().sumOf { it.volumeKg }
    )
}

fun groupHistory(reports: List<WorkoutReport>, today: LocalDate): List<Pair<HistoryPeriod, List<WorkoutReport>>> {
    val monday = today.weekStart()
    return reports.groupBy { report ->
        val date = report.startTime.toLocalDate()
        when {
            date >= monday -> HistoryPeriod.ThisWeek
            date >= monday.minusWeeks(1) -> HistoryPeriod.LastWeek
            else -> HistoryPeriod.Month(YearMonth.from(date))
        }
    }.toList()
}
