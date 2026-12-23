package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.dto.export.ExportType
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.DoneWorkout
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.kilosOf
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import com.schwarckstudio.lionfitness.domain.usecase.GetPlansUseCase
import com.schwarckstudio.lionfitness.ui.components.routines.detail.WeekKilos
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseFocus
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseSupplement
import com.schwarckstudio.lionfitness.util.inLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/** Una fase con todo lo que se escribió de ella. */
data class ProgramPhaseUi(
    val number: Int,
    val name: String,
    val weeks: IntRange,
    val focus: String,
    val description: String = "",
    val calories: Int? = null,
    val dietType: String? = null,
    val supplements: List<PhaseSupplement> = emptyList()
) {
    /** Si hay algo más que contar que su nombre. */
    val hasMore: Boolean get() = description.isNotBlank() || calories != null || !dietType.isNullOrBlank() || supplements.isNotEmpty()
}

data class ProgramDetailUiState(
    val program: ProgramEntity? = null,
    val item: ProgramItem? = null,
    val phases: List<ProgramPhaseUi> = emptyList(),
    val runs: List<ProgramExecutionEntity> = emptyList(),
    val inUse: InUse = InUse(),
    /** Lo que pide y lo que se movió cada semana. */
    val kilos: List<WeekKilos> = emptyList(),
    /** Los planes que se pueden poner en una de sus semanas. */
    val weekly: List<WeeklyItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgramDetailViewModel @Inject constructor(
    private val repository: RoutinesRepository, private val getPlans: GetPlansUseCase, private val sharing: PlanSharing
) : ViewModel() {

    private val shownId = MutableStateFlow<String?>(null)
    private var leaving = false

    val uiState: StateFlow<ProgramDetailUiState> = shownId.filterNotNull().flatMapLatest { id ->
        combine(repository.getProgramWithWeeklyRoutines(id), repository.getProgramWeeklyRoutineCrossRefs(id), getPlans(), repository.programRuns(id)) { program, refs, plans, runs ->
            val item = plans.programs.find { it.id == id }
            if (program == null || item == null) ProgramDetailUiState(isLoading = false, error = inLanguage("Quizá lo borraste. Mira en la papelera.", "Maybe you deleted it. Check the trash."))
            else ProgramDetailUiState(program.program, item, refs.toPhases(), runs, plans.inUse, item.kilos(plans.done), plans.weekly, isLoading = false)
        }
    }.filter { !leaving }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgramDetailUiState())

    val shareState: StateFlow<ShareState?> = sharing.state

    fun loadProgram(programId: String) {
        shownId.value = programId
    }

    fun shareProgram(programId: String) = sharing.share(viewModelScope, programId, ExportType.PROGRAM)

    fun clearShareState() = sharing.dismiss()

    fun start(programId: String, day: LocalDate) = launchOn { activateProgram(programId, day) }
    fun resume(programId: String) = launchOn { resumeProgram(programId) }
    fun pause(programId: String) = launchOn { pauseProgram(programId) }
    fun changeWeek(programId: String, week: Int, planId: String) = launchOn { changeProgramWeek(programId, week, planId) }
    fun stop(programId: String, reason: String?) = launchOn { stopProgram(programId, reason) }

    fun softDeleteProgram(programId: String, onDeleted: () -> Unit) {
        leaving = true
        viewModelScope.launch {
            repository.softDeleteProgram(programId)
            onDeleted()
        }
    }

    fun toggleFavorite(programId: String) = launchOn { toggleProgramFavorite(programId) }

    private fun launchOn(action: suspend RoutinesRepository.() -> Unit) {
        viewModelScope.launch { repository.action() }
    }
}

/** Las que aún no se han hecho van a cero; sin haber empezado, solo se sabe lo que pide. */
private fun ProgramItem.kilos(done: List<DoneWorkout>): List<WeekKilos> = weeks.map { week ->
    WeekKilos(week.number, datesOf(week.number)?.let { dates -> kilosOf(week.week.days.map { it?.id }, done, dates.start) } ?: 0.0, week.week.days.sumOf { it?.plannedKilos ?: 0.0 })
}

/** Lo guardado de un enfoque, en el idioma de la app; lo que no se reconozca se enseña tal cual. */
fun phaseFocusText(stored: String): String? = PhaseFocus.from(stored)?.label ?: stored.ifBlank { null }

/** Todas las semanas de una fase guardan lo mismo de ella. */
private fun List<ProgramWeeklyRoutineCrossRef>.toPhases(): List<ProgramPhaseUi> = groupBy { it.phaseNumber }.toSortedMap().map { (number, weeks) ->
    val first = weeks.first()
    ProgramPhaseUi(
        number, first.phaseName.ifBlank { "${inLanguage("Fase", "Phase")} $number" }, weeks.minOf { it.weekNumber }..weeks.maxOf { it.weekNumber }, phaseFocusText(first.phaseFocus).orEmpty(),
        first.phaseDescription.orEmpty(), first.phaseCalories, first.phaseDietType,
        first.phaseSupplements?.takeIf { it.isNotBlank() }?.let { runCatching { Json.decodeFromString<List<PhaseSupplement>>(it) }.getOrNull() }.orEmpty()
    )
}
