package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate

/** Un entrenamiento hecho: de qué rutina, qué día y cuánto se movió. */
data class DoneWorkout(val routineId: String?, val date: LocalDate, val kilos: Double = 0.0)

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

/** Lo siguiente que toca: [daysAhead] es 0 si es hoy. */
data class Upcoming<T>(val daysAhead: Int, val what: T)

/**
 * Lo siguiente que toca desde hoy ([today], lunes = 0), mirando también la semana que viene. [following] es la de la semana que viene,
 * que con un programa puede ser otra; vacía si después no hay nada. Lo que ya se hizo no vuelve a tocar.
 */
fun <T : Any> nextWorkout(week: List<T?>, done: List<Boolean>, following: List<T?>, today: Int): Upcoming<T>? {
    val now = (today..6).firstOrNull { week.getOrNull(it) != null && done.getOrNull(it) != true }
    if (now != null) return Upcoming(now - today, week[now]!!)
    val then = following.indexOfFirst { it != null }.takeIf { it >= 0 } ?: return null
    return Upcoming(7 - today + then, following[then]!!)
}

/** Una semana en la que se siguió un plan: cuáles de sus días se hicieron, de lunes a domingo, y los kilos que se movieron con sus rutinas. */
data class WeekDone(val monday: LocalDate, val days: List<Boolean>, val kilos: Double = 0.0) {
    val done: Int get() = days.count { it }
}

/** Los kilos de la semana que empieza el [monday], contando solo las rutinas de [plan]. */
fun kilosOf(plan: List<String?>, done: List<DoneWorkout>, monday: LocalDate): Double =
    done.filter { it.routineId != null && it.routineId in plan && it.date >= monday && it.date < monday.plusWeeks(1) }.sumOf { it.kilos }

/** Las últimas [weeks] semanas en las que se siguió el plan, de la más antigua a la actual. [runs] son las veces que se siguió, de qué día a qué día. */
fun weeksDone(plan: List<String?>, done: List<DoneWorkout>, runs: List<ClosedRange<LocalDate>>, today: LocalDate, weeks: Int): List<WeekDone> =
    (weeks - 1L downTo 0L).map { today.minusDays(today.dayOfWeek.value - 1L).minusWeeks(it) }
        .filter { monday -> runs.any { it.start <= monday.plusDays(6) && it.endInclusive >= monday } }
        .map { monday -> WeekDone(monday, completedPlanDays(plan, done, monday), kilosOf(plan, done, monday)) }
