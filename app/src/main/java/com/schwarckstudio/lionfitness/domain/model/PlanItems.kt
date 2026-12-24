package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.domain.logic.TrainedSets
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.domain.logic.DoneWorkout
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.Upcoming
import com.schwarckstudio.lionfitness.domain.logic.completedPlanDays
import com.schwarckstudio.lionfitness.domain.logic.firstProgramWeek
import com.schwarckstudio.lionfitness.domain.logic.nextWorkout
import com.schwarckstudio.lionfitness.domain.logic.programEnd
import com.schwarckstudio.lionfitness.util.weekDayIndex
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import kotlinx.coroutines.flow.firstOrNull

/** Una semana de un plan: la rutina de cada día, de lunes a domingo (null es descanso), y cuáles se hicieron. */
data class PlanWeek(val days: List<RoutineLook?> = List(7) { null }, val done: List<Boolean> = List(7) { false }) {
    val trainingDays: Int get() = days.count { it != null }
    val minutes: Int get() = days.sumOf { it?.minutes ?: 0 }
    val left: Int get() = days.indices.count { days[it] != null && !done[it] }

    /** Las series que pide, cada una en su día. */
    fun sets(): List<TrainedSets> = days.flatMapIndexed { day, routine -> routine?.on(day).orEmpty() }
}

/** El programa que ha puesto un plan esta semana. */
data class PlanLead(val id: String, val name: String, val week: Int, val weeks: Int)

/** Todo lo que se puede seguir, y lo que se sigue. */
data class Plans(
    val routines: List<RoutineRow> = emptyList(),
    val weekly: List<WeeklyItem> = emptyList(),
    val programs: List<ProgramItem> = emptyList(),
    val inUse: InUse = InUse(),
    /** Lo siguiente que toca de lo que se sigue. */
    val next: Upcoming<RoutineLook>? = null,
    val done: List<DoneWorkout> = emptyList()
)

data class RoutineRow(
    val look: RoutineLook,
    /** Está en el plan que se sigue. */
    val isInPlan: Boolean = false
)

data class WeeklyItem(
    val id: String,
    val name: String,
    val isFavorite: Boolean,
    val isImported: Boolean,
    val isActive: Boolean,
    val week: PlanWeek,
    /** Null si se sigue por su cuenta. */
    val lead: PlanLead? = null,
    /** Lo siguiente que toca, si es el que se sigue. */
    val next: Upcoming<RoutineLook>? = null
)

/** Una semana de un programa, desde la 1. */
data class ProgramWeek(val number: Int, val planId: String?, val planName: String?, val week: PlanWeek)

/** [focus] es lo guardado, sin traducir. */
/** [name] va vacío si no se le puso ninguno: entonces la nombra lo que busca. */
data class PhaseSpan(val name: String, val focus: String, val weeks: Int)

data class ProgramItem(
    val id: String,
    val name: String,
    val isFavorite: Boolean,
    val isImported: Boolean,
    val isActive: Boolean,
    val weeks: List<ProgramWeek>,
    val phases: List<PhaseSpan>,
    /** 0 si no se está siguiendo o si aún no ha empezado. */
    val currentWeek: Int,
    /** La semana en la que se quedó en pausa; null si no lo está. */
    val pausedWeek: Int?,
    /** El día que empieza, si está puesto en marcha y aún no ha llegado. */
    val startsOn: LocalDate?,
    val endsOn: LocalDate?,
    /** La última vez que se completó. */
    val finishedOn: LocalDate?,
    val next: Upcoming<RoutineLook>? = null,
    /** El lunes de su primera semana, si se ha puesto en marcha alguna vez. */
    val firstMonday: LocalDate? = null
) {
    /** Del primer día al último: el que tendrá, o en el que se paró o se acabó. Null si nunca se ha empezado. */
    val span: ClosedRange<LocalDate>?
        get() {
            val start = firstMonday ?: return null
            val end = endsOn ?: pausedWeek?.let { start.plusWeeks(it.toLong()).minusDays(1) } ?: finishedOn ?: return null
            return if (end >= start) start..end else null
        }

    /** De qué día a qué día va una semana; null si no se ha empezado. */
    fun datesOf(week: Int): ClosedRange<LocalDate>? = firstMonday?.plusWeeks(week - 1L)?.let { it..it.plusDays(6) }

    /** Las semanas que ya pasaron, para la barra. */
    val passedWeeks: Int get() = ((pausedWeek ?: currentWeek) - 1).coerceAtLeast(0)

    /** Los entrenos que quedan desde la semana en la que va. */
    val left: Int get() = weeks.filter { it.number >= (pausedWeek ?: currentWeek) }.sumOf { it.week.left }
    val kind: RoutineKind get() = programKind(id)
}

/** Un programa mezcla de todo, así que su color no dice de qué va: solo lo distingue de los demás, y es siempre el mismo. */
fun programKind(id: String): RoutineKind = RoutineKind.entries.filter { it != RoutineKind.Other }.let { it[Math.floorMod(id.hashCode(), it.size)] }

/** La rutina de cada día de un plan. Si un día lleva varias, manda la primera. */
internal fun daysOf(refs: List<WeeklyRoutineRoutineCrossRef>, looks: Map<String, RoutineLook>): List<RoutineLook?> = (0..6).map { day ->
    refs.filter { weekDayIndex(it.dayOfWeek) == day }.sortedBy { it.orderInDay }.firstNotNullOfOrNull { looks[it.routineId] }
}

internal fun planWeek(days: List<RoutineLook?>, done: List<DoneWorkout>, monday: LocalDate) = PlanWeek(days, completedPlanDays(days.map { it?.id }, done, monday))

/** Las semanas de un programa. [start] es el día en que se puso en marcha; sin él, nada está hecho. */
internal fun programWeeks(
    refs: List<ProgramWeeklyRoutineCrossRef>, planNames: Map<String, String>, daysOfPlan: Map<String, List<RoutineLook?>>, done: List<DoneWorkout>, start: LocalDate?
): List<ProgramWeek> {
    val byWeek = refs.groupBy { it.weekNumber }.mapValues { (_, week) -> week.map { it.weeklyRoutineId }.firstOrNull { it in planNames } }
    return (1..(byWeek.keys.maxOrNull() ?: 0)).map { number ->
        val planId = byWeek[number]
        val days = planId?.let(daysOfPlan::get) ?: PlanWeek().days
        val monday = start?.let(::firstProgramWeek)?.plusWeeks(number - 1L)
        ProgramWeek(number, planId, planNames[planId], if (monday == null) PlanWeek(days) else planWeek(days, done, monday))
    }
}

internal fun phasesOf(refs: List<ProgramWeeklyRoutineCrossRef>): List<PhaseSpan> =
    refs.groupBy { it.phaseNumber }.toSortedMap().map { (_, list) ->
        PhaseSpan(list.first().phaseName, list.first().phaseFocus, list.map { it.weekNumber }.distinct().size)
    }

/** Lo siguiente que toca de lo que se sigue. Con un programa, la semana que viene puede llevar otro plan, o no haber ninguna. */
internal fun upcoming(plan: List<RoutineLook?>, program: List<ProgramWeek>?, inUse: InUse, done: List<DoneWorkout>, today: LocalDate): Upcoming<RoutineLook>? {
    val leads = program != null && inUse.week > 0
    val following = if (leads) program.getOrNull(inUse.week)?.week?.days.orEmpty() else plan
    return nextWorkout(plan, completedPlanDays(plan.map { it?.id }, done, today.weekStart()), following, today.dayOfWeek.value - 1)
}

internal fun endOf(start: LocalDate, weeks: Int): LocalDate? = if (weeks > 0) programEnd(start, weeks) else null
