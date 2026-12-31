package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.repository.ProgressPhotos
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.HeatBy
import com.schwarckstudio.lionfitness.domain.logic.SetGoal
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Lo entrenado en una semana. [days] va de lunes a domingo. */
data class WeekSummary(val days: List<Boolean>, val today: Int, val workouts: Int, val volumeKg: Double, val seconds: Long, val lastWeekVolumeKg: Double, val sets: Int = 0)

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
    val goals: Map<Muscle, SetGoal> = emptyMap(),
    /** Los días de esta semana que el plan reserva, y cuáles faltan. */
    val planDays: Int = 0,
    val planned: Map<LocalDate, RoutineLook> = emptyMap(),
    /** Cómo se sintió cada entreno. */
    val moods: Map<String, JournalEntryEntity> = emptyMap(),
    val photos: Map<LocalDate, List<ProgressPhotoEntity>> = emptyMap(),
    val heatBy: HeatBy = HeatBy.Volume
)

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    getReports: GetWorkoutReportsUseCase,
    getPlans: GetPlansUseCase,
    journal: JournalDao,
    private val progressPhotos: ProgressPhotos,
    private val settings: SettingsRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {
    private class Around(val plans: Plans?, val moods: Map<String, JournalEntryEntity>, val photos: Map<LocalDate, List<ProgressPhotoEntity>>, val heatBy: HeatBy)

    // El historial no espera a lo que lo acompaña
    private val around = combine(getPlans().map<_, Plans?> { it }.onStart { emit(null) }, journal.getEntries().onStart { emit(emptyList()) }, progressPhotos.all.onStart { emit(emptyList()) }, settings.heatBy) { plans, entries, photos, by ->
        Around(plans, entries.filter { it.sessionId != null && it.exerciseId == null }.associateBy { it.sessionId!! }, photos.groupBy { LocalDate.ofEpochDay(it.day) }, by)
    }

    val uiState: StateFlow<WorkoutsUiState> = combine(getReports(), settings.setGoals.map(SetGoals::read), around) { reports, goals, around ->
        val today = LocalDate.now()
        val monday = today.weekStart()
        val week = around.plans?.weekly?.find { it.isActive }?.week
        val planned = week?.days.orEmpty().mapIndexedNotNull { day, routine -> monday.plusDays(day.toLong()).takeIf { routine != null && it >= today && week?.done?.getOrNull(day) != true }?.let { it to routine!! } }.toMap()
        WorkoutsUiState(
            isLoading = false, week = weekSummary(reports, today), history = groupHistory(reports, today), reports = reports, goals = goals, planDays = week?.trainingDays ?: 0, planned = planned, moods = around.moods, photos = around.photos,
            heatBy = around.heatBy
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkoutsUiState())

    fun delete(vararg workoutIds: String) {
        viewModelScope.launch { workoutIds.forEach { workoutRepository.deleteSession(it) } }
    }

    fun setHeatBy(by: HeatBy) {
        viewModelScope.launch { settings.setHeatBy(by) }
    }

    fun fileOf(photo: ProgressPhotoEntity): File = progressPhotos.fileOf(photo)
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
        lastWeekVolumeKg = byWeek[monday.minusWeeks(1)].orEmpty().sumOf { it.volumeKg },
        sets = current.sumOf { it.workingSets }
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
