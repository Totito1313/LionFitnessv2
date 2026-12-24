package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Plans
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate

/** Un día de la semana: lo que se hizo o, si no, lo que toca. Sin nada, se descansa. */
data class GlanceDay(val routine: RoutineLook?, val isDone: Boolean)

/** Lo que se ve de la app sin abrirla, en los widgets del teléfono y al mantener pulsado su ícono. */
data class PhoneGlance(
    val next: Upcoming<RoutineLook>? = null,
    /** De lunes a domingo. */
    val days: List<GlanceDay> = List(7) { GlanceDay(null, false) },
    val today: Int = 0,
    val workouts: Int = 0,
    /** Los que pide el plan; null si no se sigue ninguno. */
    val planned: Int? = null,
    val streak: Int = 0
)

fun glanceOf(plans: Plans, reports: List<WorkoutReport>, today: LocalDate): PhoneGlance {
    val monday = today.weekStart()
    val byDay = reports.groupBy { it.startTime.toLocalDate() }
    val week = plans.weekly.firstOrNull { it.isActive }?.week
    val days = (0..6).map { index ->
        // El día manda lo que se hizo en él; lo del plan que se cumplió otro día ya no falta
        val done = byDay[monday.plusDays(index.toLong())]?.maxByOrNull { it.workingSets }?.toLook()
        val planned = week?.days?.getOrNull(index)?.takeIf { week.done.getOrNull(index) != true }
        GlanceDay(done ?: planned, done != null)
    }
    return PhoneGlance(plans.next, days, today.dayOfWeek.value - 1, days.count { it.isDone }, week?.days?.count { it != null }?.takeIf { it > 0 }, weekStreak(byDay.keys, today))
}
