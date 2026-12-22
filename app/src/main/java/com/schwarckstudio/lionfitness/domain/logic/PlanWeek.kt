package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate

/** Un entrenamiento hecho: de qué rutina y qué día. */
data class DoneWorkout(val routineId: String?, val date: LocalDate)

/**
 * Qué días de un plan semanal ya se cumplieron. [plan] es la rutina de cada día, de lunes a domingo
 * (null es descanso), y [done] lo entrenado. Vale hacer una rutina otro día de la misma semana: primero
 * se emparejan las hechas en su día y las que sobran cubren, en orden, los días que faltan.
 */
fun completedPlanDays(plan: List<String?>, done: List<DoneWorkout>, monday: LocalDate): List<Boolean> {
    val pending = done.filter { it.routineId != null && it.date >= monday && it.date < monday.plusWeeks(1) }.sortedBy { it.date }.toMutableList()
    val completed = plan.mapIndexed { day, routine ->
        val match = pending.find { it.routineId == routine && it.date == monday.plusDays(day.toLong()) }
        match != null && pending.remove(match)
    }
    return completed.mapIndexed { day, isDone ->
        isDone || plan[day]?.let { routine -> pending.find { it.routineId == routine }?.let(pending::remove) } == true
    }
}
