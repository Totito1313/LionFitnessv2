package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.dto.export.ExportType
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.ExerciseOption
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.PlanFix
import com.schwarckstudio.lionfitness.domain.logic.PlanReview
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.WeekDone
import com.schwarckstudio.lionfitness.domain.logic.reviewPlan
import com.schwarckstudio.lionfitness.domain.logic.weeksDone
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeeklyDetailUiState(
    val plan: WeeklyRoutineEntity? = null,
    val item: WeeklyItem? = null,
    val review: PlanReview = PlanReview(),
    /** Las últimas semanas en las que se siguió. */
    val weeks: List<WeekDone> = emptyList(),
    val runs: List<WeeklyRoutineExecutionEntity> = emptyList(),
    /** Los programas que lo llevan. */
    val usedIn: List<String> = emptyList(),
    val inUse: InUse = InUse(),
    val isLoading: Boolean = true,
    val error: String? = null
)

private const val WEEKS_SHOWN = 8

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WeeklyRoutineDetailViewModel @Inject constructor(
    private val repository: RoutinesRepository, private val getPlans: GetPlansUseCase, getReports: GetWorkoutReportsUseCase, exercises: ExerciseRepository,
    private val settings: SettingsRepository, private val sharing: PlanSharing
) : ViewModel() {

    private val shownId = MutableStateFlow<String?>(null)
    private var leaving = false

    /** Lo que se puede proponer: nada de estirar ni repetido. */
    private val options: Flow<List<ExerciseOption>> = combine(exercises.getAllExercises(), getReports().map { reports -> reports.flatMap { it.exercises }.groupingBy { it.exerciseId }.eachCount() }) { all, times ->
        all.filter { !it.isStretch && it.sameAs == null }.map { ExerciseOption(it.id, it.name, times[it.id] ?: 0, it.work) }
    }

    val uiState: StateFlow<WeeklyDetailUiState> = shownId.filterNotNull().flatMapLatest { id ->
        combine(repository.getWeeklyRoutineWithRoutines(id), getPlans(), repository.weeklyRuns(id), options, settings.setGoals.map(SetGoals::read)) { plan, plans, runs, options, goals ->
            val item = plans.weekly.find { it.id == id }
            if (plan == null || item == null) return@combine WeeklyDetailUiState(isLoading = false, error = inLanguage("Quizá lo borraste. Mira en la papelera.", "Maybe you deleted it. Check the trash."))
            val today = LocalDate.now()
            WeeklyDetailUiState(
                plan.weeklyRoutine, item,
                review = reviewPlan(item.week.days.flatMapIndexed { day, routine -> routine?.on(day).orEmpty() }, goals, options),
                weeks = weeksDone(item.week.days.map { it?.id }, plans.done, runs.map { it.startDate.toLocalDate()..(it.endDate?.toLocalDate() ?: today) }, today, WEEKS_SHOWN),
                runs = runs, usedIn = plans.programs.filter { program -> program.weeks.any { it.planId == id } }.map { it.name },
                inUse = plans.inUse, isLoading = false
            )
        }
    }.filter { !leaving }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WeeklyDetailUiState())

    val shareState: StateFlow<ShareState?> = sharing.state

    fun loadWeeklyRoutine(weeklyRoutineId: String) {
        shownId.value = weeklyRoutineId
    }

    fun shareWeeklyRoutine(weeklyRoutineId: String) = sharing.share(viewModelScope, weeklyRoutineId, ExportType.WEEKLY_ROUTINE)

    fun clearShareState() = sharing.dismiss()

    fun start(weeklyRoutineId: String) = launchOn { setWeeklyRoutineActive(weeklyRoutineId) }

    /** Si lo lleva un programa, el programa se queda en pausa. */
    fun stop(weeklyRoutineId: String, reason: String?) = launchOn { setWeeklyRoutineInactive(weeklyRoutineId, reason) }

    /** Añade a la rutina de ese día lo que se propone. [onAdded] recibe cómo deshacerlo. */
    fun add(fix: PlanFix, onAdded: (undo: () -> Unit) -> Unit) {
        val routine = uiState.value.item?.week?.days?.get(fix.day) ?: return
        viewModelScope.launch {
            if (repository.addExercise(routine.id, fix.exercise.id, fix.sets)) onAdded { launchOn { removeExercise(routine.id, fix.exercise.id) } }
        }
    }

    fun softDeleteWeeklyRoutine(weeklyRoutineId: String, onDeleted: () -> Unit) {
        leaving = true
        viewModelScope.launch {
            repository.softDeleteWeeklyRoutine(weeklyRoutineId)
            onDeleted()
        }
    }

    fun toggleFavorite(weeklyRoutineId: String) = launchOn { toggleWeeklyRoutineFavorite(weeklyRoutineId) }

    private fun launchOn(action: suspend RoutinesRepository.() -> Unit) {
        viewModelScope.launch { repository.action() }
    }
}
