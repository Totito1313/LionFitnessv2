package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.tidyKilos
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt
import kotlinx.serialization.Serializable

/** Por qué se propone ese peso. */
enum class LoadReason {
    /** Salieron todas las repeticiones que tocaban: toca más peso. */
    Up,
    /** Aún no salen todas: mismo peso y una repetición más. */
    Reps,
    /** Costó demasiado o no se ha llegado dos veces seguidas: se baja un poco para volver a subir. */
    Down,
    /** Hace mucho que no se hace: se vuelve con menos. */
    Back
}

/** Qué probar la próxima vez en un ejercicio, y de dónde sale: lo que se hizo la última. */
@Serializable
data class NextLoad(
    val reason: LoadReason, val kilos: Double, val reps: Int,
    val lastKilos: Double, val lastReps: List<Int>, val daysAway: Int
)

/** Cuándo se sube y cuánto se baja. Se cambian en Administración. */
@Serializable
data class LoadRules(
    /** Si las series dejaron más de esto en reserva, se sube aunque falte alguna repetición. */
    val easyRpe: Float = 7f,
    /** Desde aquí, de media, costó demasiado para subir. */
    val hardRpe: Float = 9.5f,
    /** Cuánto se sube, en porcentaje: se redondea a lo que se puede cargar. */
    val risePercent: Int = 3,
    val dropPercent: Int = 10,
    /** Días sin hacerlo desde los que se vuelve con menos peso. */
    val awayDays: Int = 21
)

/** Las series de trabajo de un día, de la primera a la última. */
data class LoadDay(val day: LocalDate, val sets: List<WorkoutSetEntity>)

/** De cuánto en cuánto se puede cargar: con barra, dos veces el disco más pequeño; con mancuernas, de dos en dos o, si se marcan en libras ([pounds]), de cinco en cinco. */
fun loadStep(equipment: String, plates: Collection<Double>, pounds: Boolean = Units.isImperial): Double = when {
    "barbell" in equipment.lowercase() -> (plates.minOrNull() ?: if (pounds) 2.5 * Units.POUND else 1.25) * 2
    pounds -> 5 * Units.POUND
    "dumbbell" in equipment.lowercase() || "kettlebell" in equipment.lowercase() -> 2.0
    else -> 2.5
}

/**
 * Doble progresión: primero se ganan repeticiones con el mismo peso y, cuando salen todas, se sube. [days], del más antiguo al
 * más reciente; [asked], las repeticiones que pide la rutina. Null si no hay de qué sacarlo.
 */
fun nextLoad(days: List<LoadDay>, asked: IntRange?, step: Double, today: LocalDate, rules: LoadRules = LoadRules()): NextLoad? {
    val done = days.mapNotNull { day -> day.main()?.let { day.day to it } }
    val (lastDay, last) = done.lastOrNull() ?: return null
    val kilos = last.first().weight
    val reps = last.map { it.reps }
    val away = ChronoUnit.DAYS.between(lastDay, today).toInt()
    val goal = asked?.last ?: goalReps(reps)
    val least = asked?.first ?: goal
    val effort = last.mapNotNull { it.rpe }.takeIf { it.size == last.size }?.average()?.toFloat()
    fun told(reason: LoadReason, kilos: Double, reps: Int) = NextLoad(reason, kilos, reps, last.first().weight, last.map { it.reps }, away)
    // Volver con lo mismo tras semanas sin hacerlo es como más fácil se hace uno daño
    if (away >= rules.awayDays) return told(LoadReason.Back, lowered(kilos, step, rules.dropPercent), least)
    val reached = reps.all { it >= goal } && (effort == null || effort < rules.hardRpe)
    val easy = effort != null && effort <= rules.easyRpe && reps.all { it >= least }
    if (reached || easy) return told(LoadReason.Up, raised(kilos, step, rules.risePercent), least)
    val short = { sets: List<WorkoutSetEntity> -> sets.count { it.reps < least } * 2 > sets.size }
    val before = done.dropLast(1).lastOrNull()?.second
    // Si con el mismo peso salen más repeticiones que la otra vez, va bien: bajar sería cortar lo que está subiendo
    val improving = before != null && before.first().weight == kilos && last.sumOf { it.reps } > before.sumOf { it.reps }
    if (short(last) && before != null && before.first().weight >= kilos && short(before) && !improving) return told(LoadReason.Down, lowered(kilos, step, rules.dropPercent), least)
    return told(LoadReason.Reps, kilos, (reps.min() + 1).coerceAtMost(goal))
}

/** Las series del peso con el que más se trabajó ese día: ni el calentamiento ni las de descarga dicen qué toca. */
private fun LoadDay.main(): List<WorkoutSetEntity>? = sets.filter { it.type == SetType.NORMAL || it.type == SetType.TOP_SET || it.type == SetType.FAILURE }
    .filter { it.weight > 0 && it.reps > 0 }.groupBy { it.weight }.maxWithOrNull(compareBy({ it.value.size }, { it.key }))?.value

/** Sin rutina que lo diga, se busca que todas las series lleguen a donde llegó la mejor. */
private fun goalReps(reps: List<Int>): Int = reps.max().coerceIn(1, MOST_REPS)

private fun raised(kilos: Double, step: Double, percent: Int): Double = (toStep(kilos * (1 + percent / 100.0), step)).coerceAtLeast(kilos + step)

private fun lowered(kilos: Double, step: Double, percent: Int): Double = toStep(kilos * (1 - percent / 100.0), step).coerceIn(minOf(step, kilos), kilos)

private fun toStep(kilos: Double, step: Double): Double = ((kilos / step).roundToInt() * step).tidyKilos()
