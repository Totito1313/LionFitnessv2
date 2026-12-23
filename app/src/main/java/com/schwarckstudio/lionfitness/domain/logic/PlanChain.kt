package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.weekStart
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Lo que se sigue ahora mismo, de arriba abajo: el programa manda en el plan de la semana y el plan en la rutina de cada día.
 * Cualquiera de los dos puede faltar: se puede llevar un plan sin programa, o entrenar sin seguir nada.
 */
data class InUse(
    val programId: String? = null,
    val programName: String? = null,
    /** La semana del programa; 0 si no hay o si aún no ha empezado. */
    val week: Int = 0,
    val weeks: Int = 0,
    val planId: String? = null,
    val planName: String? = null
)

/** Dónde va un programa que se ha puesto en marcha. */
sealed interface ProgramStage {
    /** Todavía no es su primer día. */
    data object Waiting : ProgramStage

    /** [planId] es null en una semana sin plan, o si su plan se borró: esa semana no toca nada. */
    data class InWeek(val week: Int, val planId: String?) : ProgramStage

    data object Over : ProgramStage
}

/**
 * El lunes con el que cuentan las semanas de un programa que empieza el día [start]. Los planes van de lunes a domingo; si se empieza
 * de viernes en adelante, esos días van con la semana siguiente: una primera semana de dos días no sería una semana.
 */
fun firstProgramWeek(start: LocalDate): LocalDate =
    start.weekStart().let { if (start.dayOfWeek > DayOfWeek.THURSDAY) it.plusWeeks(1) else it }

/** En qué semana está [today] un programa que empezó el día [start]. [weeks] es el plan de cada semana, desde la 1. */
fun programStage(start: LocalDate, weeks: Map<Int, String?>, today: LocalDate): ProgramStage {
    if (today < start) return ProgramStage.Waiting
    val week = (ChronoUnit.WEEKS.between(firstProgramWeek(start), today.weekStart()).toInt() + 1).coerceAtLeast(1)
    return if (week > (weeks.keys.maxOrNull() ?: 0)) ProgramStage.Over else ProgramStage.InWeek(week, weeks[week])
}

/** Qué día habría que haber empezado para estar hoy en la semana [week]: así se retoma un programa por donde iba. */
fun startToBeIn(week: Int, today: LocalDate): LocalDate = today.weekStart().minusWeeks(week.coerceAtLeast(1) - 1L)

/** El último día del programa. */
fun programEnd(start: LocalDate, weeks: Int): LocalDate = firstProgramWeek(start).plusWeeks(weeks.toLong()).minusDays(1)

/** Si ya se hizo todo lo que pedía la semana. Una sin nada que hacer no se da por hecha: se espera a que pase. */
fun isWeekDone(plan: List<String?>, done: List<DoneWorkout>, monday: LocalDate): Boolean =
    plan.any { it != null } && completedPlanDays(plan, done, monday).filterIndexed { day, _ -> plan[day] != null }.all { it }
