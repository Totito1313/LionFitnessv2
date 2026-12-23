package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.usecase.GetRoutineLooksUseCase
import com.schwarckstudio.lionfitness.ui.screens.routines.creation.PhaseFocus
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutinesUiState(
    val isLoading: Boolean = true,
    val routines: List<RoutineRow> = emptyList(),
    val weekly: List<WeeklyItem> = emptyList(),
    val programs: List<ProgramItem> = emptyList(),
    /** Lo siguiente que toca del plan que se sigue, y su nombre. */
    val next: Upcoming<RoutineLook>? = null,
    val planName: String? = null,
    /** Si la app hace rutinas recomendadas. */
    val makesRoutines: Boolean = false
)

@HiltViewModel
class RoutinesViewModel @Inject constructor(getLooks: GetRoutineLooksUseCase, private val repository: RoutinesRepository, settings: SettingsRepository) : ViewModel() {

    private class Programs(
        val all: List<ProgramEntity>, val refs: Map<String, List<ProgramWeeklyRoutineCrossRef>>,
        /** La semana en la que se pausó cada uno, y cuándo se completó la última vez. */
        val paused: Map<String, Int>, val finished: Map<String, Long>, val inUse: InUse
    )

    private val programs = combine(
        repository.getAllPrograms(), repository.getAllProgramWeeklyRoutineCrossRefs(), repository.pausedPrograms, repository.finishedPrograms, repository.inUse
    ) { programs, refs, paused, finished, inUse -> Programs(programs.map { it.program }, refs.groupBy { it.programId }, paused, finished, inUse) }

    val uiState: StateFlow<RoutinesUiState> = combine(
        getLooks(), repository.getAllWeeklyRoutines(), repository.getAllWeeklyRoutineCrossRefs(), programs, settings.coachRules
    ) { looks, weekly, refs, programs, rules ->
        val today = LocalDate.now()
        val inUse = programs.inUse
        val refsOf = refs.groupBy { it.weeklyRoutineId }
        val names = weekly.associate { it.weeklyRoutine.id to it.weeklyRoutine.name }
        val days = names.keys.associateWith { daysOf(refsOf[it].orEmpty(), looks.byId) }
        fun weeksOf(program: ProgramEntity) =
            programWeeks(programs.refs[program.id].orEmpty(), names, days, looks.done, program.startDate.toLocalDate().takeIf { program.isActive || program.id in programs.paused })
        val leading = programs.all.find { it.id == inUse.programId }?.let(::weeksOf)
        val next = inUse.planId?.let(days::get)?.let { upcoming(it, leading, inUse, looks.done, today) }
        val inPlan = days[inUse.planId].orEmpty().mapNotNull { it?.id }.toSet()
        RoutinesUiState(
            isLoading = false,
            routines = looks.byId.values.map { RoutineRow(it, it.id in inPlan) },
            weekly = weekly.map { (plan) ->
                val isActive = plan.id == inUse.planId
                WeeklyItem(
                    plan.id, plan.name, plan.isFavorite, plan.isImported, isActive,
                    week = if (isActive) planWeek(days.getValue(plan.id), looks.done, today.weekStart()) else PlanWeek(days.getValue(plan.id)),
                    lead = inUse.programId?.takeIf { isActive && inUse.week > 0 }?.let { PlanLead(it, inUse.programName.orEmpty(), inUse.week, inUse.weeks) },
                    next = next.takeIf { isActive }
                )
            },
            programs = programs.all.map { program ->
                val weeks = weeksOf(program)
                val start = program.startDate.toLocalDate()
                val isInUse = program.id == inUse.programId
                ProgramItem(
                    program.id, program.name, program.isFavorite, program.isImported, program.isActive, weeks,
                    phases = phasesOf(programs.refs[program.id].orEmpty()) { PhaseFocus.from(it)?.label ?: it.ifBlank { null } },
                    currentWeek = if (isInUse) inUse.week else 0, pausedWeek = programs.paused[program.id],
                    startsOn = start.takeIf { isInUse && inUse.week == 0 }, endsOn = endOf(start, weeks.size).takeIf { isInUse },
                    finishedOn = programs.finished[program.id]?.toLocalDate(), next = next.takeIf { isInUse && inUse.week > 0 }
                )
            },
            next = next,
            planName = inUse.programName?.takeIf { inUse.week > 0 } ?: inUse.planName,
            makesRoutines = rules.enabled && rules.routines
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoutinesUiState())

    fun pause(programId: String) = launchOn { pauseProgram(programId) }
    fun resume(programId: String) = launchOn { resumeProgram(programId) }

    private fun launchOn(action: suspend RoutinesRepository.() -> Unit) {
        viewModelScope.launch { repository.action() }
    }
}
