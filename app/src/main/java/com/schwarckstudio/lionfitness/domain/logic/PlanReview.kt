package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import kotlin.math.abs
import kotlin.math.ceil
import kotlinx.coroutines.flow.firstOrNull

/** Algo de una semana que conviene mirar. No impide nada: lo decide quien entrena. */
sealed interface PlanWarning {
    /** Muchas series de una zona grande, y todas el mismo día. */
    data class OneDay(val zone: BodyZone, val day: Int, val sets: Int) : PlanWarning

    /** El mismo músculo a fondo dos días seguidos; [day] es el primero. */
    data class NoRest(val muscle: Muscle, val day: Int) : PlanWarning

    /** Bastante más de un lado que del otro. */
    data class Uneven(val balance: Balance) : PlanWarning

    /** Más series de las que se quería hacer. */
    data class TooMuch(val progress: GoalProgress) : PlanWarning
}

/** Un ejercicio que acercaría un músculo a su meta, y el día en el que mejor encaja. */
data class PlanFix(val progress: GoalProgress, val day: Int, val exercise: ExerciseOption, val sets: Int) {
    val after: Float get() = progress.sets + sets
}

/** Cómo está compuesta una semana frente a las metas de quien la hace. */
data class PlanReview(
    /** Los músculos que se siguen, los que más lejos quedan primero. */
    val muscles: List<GoalProgress> = emptyList(),
    val balance: Balance = Balance(BalancePair.PushPull, 0f, 0f),
    val fixes: List<PlanFix> = emptyList(),
    val warnings: List<PlanWarning> = emptyList()
) {
    val short: Int get() = muscles.count { it.state == GoalState.Short }

    /** Ningún músculo va a fondo dos días seguidos. */
    val restsWell: Boolean get() = muscles.isNotEmpty() && warnings.none { it is PlanWarning.NoRest }
}

/** Los músculos que una semana deja por debajo de la meta, del que más lejos queda al que menos. */
fun shortOf(week: List<TrainedSets>, goals: Map<Muscle, SetGoal>): List<Muscle> = SetGoals.progress(week, goals).filter { it.state == GoalState.Short }.sortedByDescending { it.away }.map { it.muscle }

/** Con menos, que caigan el mismo día no importa. */
private const val MANY_SETS = 12
private const val HARD_SETS = 6
private const val FIXES = 3
private const val FIX_SETS = 3
private const val REST_DAYS = 2

/** [week]: las series que pide la semana. [options]: los ejercicios que se pueden proponer. */
fun reviewPlan(week: List<TrainedSets>, goals: Map<Muscle, SetGoal>, options: List<ExerciseOption>): PlanReview {
    if (week.isEmpty()) return PlanReview()
    val muscles = SetGoals.progress(week, goals)
    fun side(of: Set<Muscle>): Float = week.sumOf { line -> (of.maxOf { line.work.muscles[it] ?: 0f } * line.sets).toDouble() }.toFloat()
    val balance = BalancePair.PushPull.let { Balance(it, side(it.first), side(it.second)) }
    return PlanReview(muscles, balance, fixesFor(week, muscles, options), warningsFor(week, muscles, balance))
}

private fun fixesFor(week: List<TrainedSets>, muscles: List<GoalProgress>, options: List<ExerciseOption>): List<PlanFix> {
    val days = week.map { it.day }.distinct()
    val used = mutableSetOf<String>()
    // Lo que más series le faltan, primero: cuatro de pecho importan más que dos de aductores
    return muscles.filter { it.state == GoalState.Short }.sortedByDescending { it.away }.mapNotNull { progress ->
        val day = dayFor(progress.muscle, week, days)
        val there = week.filter { it.day == day }.map { it.exerciseId }
        val fits = options.filter { it.id !in there && it.id !in used }
        // Antes uno que la semana no lleve ya; repetir, solo si no hay otro
        val exercise = listOf(fits.filter { option -> week.none { it.exerciseId == option.id } }, fits)
            .firstNotNullOfOrNull { adviceFor(progress.muscle, week, it, count = 1).exercises.firstOrNull() } ?: return@mapNotNull null
        used += exercise.id
        PlanFix(progress, day, exercise, ceil(progress.away).toInt().coerceIn(2, FIX_SETS))
    }.take(FIXES)
}

/** El día con menos series de los que dejan descansar al músculo; si ninguno le deja, el que ya lo trabaja. */
private fun dayFor(muscle: Muscle, week: List<TrainedSets>, days: List<Int>): Int {
    val load = { day: Int -> week.filter { it.day == day }.sumOf { it.sets } }
    val trained = days.filter { day -> week.any { it.day == day && it.share(muscle) >= 1f } }
    return days.filter { day -> trained.none { gap(it, day) < REST_DAYS } }.minByOrNull(load) ?: trained.minBy(load)
}

/** Los días que hay entre dos de la semana, que vuelve a empezar al acabar. */
private fun gap(a: Int, b: Int): Int = abs(a - b).let { minOf(it, 7 - it) }

private fun warningsFor(week: List<TrainedSets>, muscles: List<GoalProgress>, balance: Balance): List<PlanWarning> = buildList {
    fun full(day: Int, muscle: Muscle) = week.filter { it.day == day && it.share(muscle) >= 1f }.sumOf { it.sets }
    listOf(BodyZone.LEGS, BodyZone.BACK, BodyZone.CHEST).forEach { zone ->
        val byDay = week.filter { it.share(zone) >= 1f }.groupBy { it.day }.mapValues { (_, lines) -> lines.sumOf { it.sets } }
        byDay.entries.singleOrNull()?.takeIf { it.value >= MANY_SETS }?.let { (day, sets) -> add(PlanWarning.OneDay(zone, day, sets)) }
    }
    muscles.map { it.muscle }.sorted().firstNotNullOfOrNull { muscle ->
        (0..6).firstOrNull { full(it, muscle) >= HARD_SETS && full((it + 1) % 7, muscle) >= HARD_SETS }?.let { PlanWarning.NoRest(muscle, it) }
    }?.let(::add)
    if (balance.isKnown && !balance.isEven) add(PlanWarning.Uneven(balance))
    muscles.filter { it.state == GoalState.Over }.maxByOrNull { it.away }?.let { add(PlanWarning.TooMuch(it)) }
}
