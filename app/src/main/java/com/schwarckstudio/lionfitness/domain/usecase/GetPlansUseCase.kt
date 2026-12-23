package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.domain.logic.firstProgramWeek
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.model.PlanLead
import com.schwarckstudio.lionfitness.domain.model.PlanWeek
import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.RoutineRow
import com.schwarckstudio.lionfitness.domain.model.WeeklyItem
import com.schwarckstudio.lionfitness.domain.model.daysOf
import com.schwarckstudio.lionfitness.domain.model.endOf
import com.schwarckstudio.lionfitness.domain.model.phasesOf
import com.schwarckstudio.lionfitness.domain.model.planWeek
import com.schwarckstudio.lionfitness.domain.model.programWeeks
import com.schwarckstudio.lionfitness.domain.model.upcoming
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import java.time.LocalDate
import javax.inject.Inject

/** Rutinas, planes semanales y programas, con lo hecho de cada uno y lo siguiente que toca. */
class GetPlansUseCase @Inject constructor(private val getLooks: GetRoutineLooksUseCase, private val repository: RoutinesRepository) {

    private class Programs(
        val all: List<ProgramEntity>, val refs: Map<String, List<ProgramWeeklyRoutineCrossRef>>,
        /** La semana en la que se pausó cada uno, y cuándo se completó la última vez. */
        val paused: Map<String, Int>, val finished: Map<String, Long>, val inUse: InUse
    )

    operator fun invoke(): Flow<Plans> {
        val programs = combine(
            repository.getAllPrograms(), repository.getAllProgramWeeklyRoutineCrossRefs(), repository.pausedPrograms, repository.finishedPrograms, repository.inUse
        ) { programs, refs, paused, finished, inUse -> Programs(programs.map { it.program }, refs.groupBy { it.programId }, paused, finished, inUse) }
        return combine(getLooks(), repository.getAllWeeklyRoutines(), repository.getAllWeeklyRoutineCrossRefs(), programs) { looks, weekly, refs, of ->
            val today = LocalDate.now()
            val inUse = of.inUse
            val refsOf = refs.groupBy { it.weeklyRoutineId }
            val names = weekly.associate { it.weeklyRoutine.id to it.weeklyRoutine.name }
            val days = names.keys.associateWith { daysOf(refsOf[it].orEmpty(), looks.byId) }
            fun weeksOf(program: ProgramEntity) =
                programWeeks(of.refs[program.id].orEmpty(), names, days, looks.done, program.startDate.toLocalDate().takeIf { program.isActive || program.id in of.paused })
            val leading = of.all.find { it.id == inUse.programId }?.let(::weeksOf)
            val next = inUse.planId?.let(days::get)?.let { upcoming(it, leading, inUse, looks.done, today) }
            val inPlan = days[inUse.planId].orEmpty().mapNotNull { it?.id }.toSet()
            Plans(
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
                programs = of.all.map { program ->
                    val weeks = weeksOf(program)
                    val start = program.startDate.toLocalDate()
                    val isInUse = program.id == inUse.programId
                    ProgramItem(
                        program.id, program.name, program.isFavorite, program.isImported, program.isActive, weeks, phasesOf(of.refs[program.id].orEmpty()),
                        currentWeek = if (isInUse) inUse.week else 0, pausedWeek = of.paused[program.id],
                        startsOn = start.takeIf { isInUse && inUse.week == 0 }, endsOn = endOf(start, weeks.size).takeIf { isInUse },
                        finishedOn = of.finished[program.id]?.toLocalDate(), next = next.takeIf { isInUse && inUse.week > 0 },
                        firstMonday = firstProgramWeek(start).takeIf { program.isActive || program.id in of.paused || program.id in of.finished }
                    )
                },
                inUse = inUse, next = next, done = looks.done
            )
        }.flowOn(Dispatchers.Default)
    }
}
