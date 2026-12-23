package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.round
import kotlin.math.sign

/** Cómo se va hacia la meta de peso. */
enum class PaceState { Reached, Unknown, Away, Slow, Good, Fast }

/** De lo que se pesa a lo que se quiere pesar, y a qué ritmo se va. Todo en kg; el ritmo, por semana. */
data class WeightPlan(
    val goal: Double,
    val current: Double,
    /** Con un decimal, como se enseña. Negativo si se está bajando. Null si no hay medidas para saberlo. */
    val pace: Double?,
    /** El ritmo que se suele recomendar, sin signo. */
    val advised: ClosedFloatingPointRange<Double>,
    val state: PaceState,
    /** Cuándo se llegaría siguiendo igual. */
    val arrival: LocalDate?
) {
    /** Lo que falta; negativo si hay que bajar. */
    val left: Double get() = goal - current

    /** Lo rápido que se va hacia la meta; negativo si se aleja. */
    val speed: Double? get() = pace?.let { it * left.sign }
}

object WeightGoal {
    /** Los días que se miran para el ritmo, y los que tiene que haber entre la primera medida y la última. */
    private const val PACE_DAYS = 28L
    private const val ENOUGH_DAYS = 7

    /** A menos de esto ya se llegó: es lo que baila una báscula de un día a otro. */
    private const val CLOSE = 0.3

    /** Más lejos que esto, una fecha ya no dice nada. */
    private const val FAR_DAYS = 730

    /** Cuántos kilos por semana cambia el peso: la pendiente de las últimas medidas, para que un día suelto no la tuerza. */
    fun pace(weights: List<BodyMeasurementEntity>, today: LocalDate): Double? {
        val recent = weights.filter { it.day > today.toEpochDay() - PACE_DAYS }
        if (recent.size < 2 || recent.last().day - recent.first().day < ENOUGH_DAYS) return null
        val day = recent.map { it.day.toDouble() }.average()
        val value = recent.map { it.value }.average()
        return recent.sumOf { (it.day - day) * (it.value - value) } / recent.sumOf { (it.day - day) * (it.day - day) } * 7
    }

    /** Subir despacio, para que no sea grasa; bajar algo más deprisa, pero sin perder músculo. */
    private fun advised(current: Double, goal: Double): ClosedFloatingPointRange<Double> =
        if (goal > current) (current * 0.0025).toTenth()..(current * 0.005).toTenth() else (current * 0.005).toTenth()..(current * 0.01).toTenth()

    /** Se juzga con lo mismo que se lee: «0,8, muy deprisa» al lado de «entre 0,4 y 0,8» no lo entiende nadie. */
    private fun Double.toTenth(): Double = round(this * 10) / 10

    /** [weights], del más antiguo al más reciente. Null si no hay ninguno. */
    fun planOf(goal: Double, weights: List<BodyMeasurementEntity>, today: LocalDate): WeightPlan? {
        val current = weights.lastOrNull()?.value ?: return null
        val pace = pace(weights, today)
        val advised = advised(current, goal)
        val left = goal - current
        val speed = pace?.let { it.toTenth() * left.sign }
        val state = when {
            abs(left) < CLOSE -> PaceState.Reached
            speed == null -> PaceState.Unknown
            // Medio mínimo hacia el otro lado ya es alejarse; menos que eso es estar quieto
            speed <= -advised.start / 2 -> PaceState.Away
            speed < advised.start -> PaceState.Slow
            speed <= advised.endInclusive -> PaceState.Good
            else -> PaceState.Fast
        }
        // La fecha sale del ritmo entero: con el redondeado bailaría semanas
        val days = pace?.let { it * left.sign }?.takeIf { it > 0 && state != PaceState.Reached }?.let { ceil(abs(left) / it * 7) }?.takeIf { it <= FAR_DAYS }
        return WeightPlan(goal, current, pace?.toTenth(), advised, state, days?.let { today.plusDays(it.toLong()) })
    }
}
