package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.util.tidyKilos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/** La otra fórmula conocida del máximo (Brzycki): con pocas repeticiones da casi lo mismo que Epley, y con muchas, menos. */
fun brzyckiMax(weight: Double, reps: Int): Double = if (reps <= 1) weight else weight * 36 / (37 - reps.coerceAtMost(MOST_REPS))

/** Cuántas repeticiones se suelen poder hacer con esa parte del máximo, de 0 a 1. Es la cuenta de [estimatedOneRepMax] al revés. */
fun repsAt(share: Double): Int = if (share >= 1) 1 else (30 * (1 / share - 1)).roundToInt().coerceAtLeast(1)

/** Con qué parte del máximo salen [reps] repeticiones a ese RPE: cada punto por debajo de 10 es una que quedaba por hacer. */
fun shareAt(reps: Int, rpe: Float): Double {
    val possible = reps + (10 - rpe)
    return if (possible <= 1) 1.0 else 1 / (1 + possible / 30.0)
}

/** El peso que de verdad se puede poner, de [step] en [step]. */
fun loadable(kilos: Double, step: Double): Double = ((kilos / step).roundToInt() * step).tidyKilos()

/** Los puntos comparan el total de sentadilla, banca y peso muerto entre personas de distinto peso. */
data class StrengthPoints(val total: Double, val dots: Double, val wilks: Double, val gl: Double)

/** [equipped]: con traje y mono de competición; en el gimnasio, casi nadie. Null si falta algo. */
fun strengthPoints(form: BodyForm, weight: Double, squat: Double, bench: Double, deadlift: Double, equipped: Boolean = false): StrengthPoints? {
    if (weight < 30 || squat <= 0 || bench <= 0 || deadlift <= 0) return null
    val total = squat + bench + deadlift
    return StrengthPoints(total, total * dots(form, weight), total * wilks(form, weight), total * goodlift(form, weight, equipped))
}

private fun polynomial(x: Double, vararg fromLowest: Double): Double = fromLowest.foldIndexed(0.0) { power, sum, coefficient -> sum + coefficient * x.pow(power) }

/** Tim Konertz, de la federación alemana. */
private fun dots(form: BodyForm, weight: Double): Double = 500 / if (form == BodyForm.Female) {
    polynomial(weight.coerceIn(40.0, 150.0), -57.96288, 13.6175032, -0.1126655495, 0.0005158568, -0.0000010706)
} else polynomial(weight.coerceIn(40.0, 210.0), -307.75076, 24.0900756, -0.1918759221, 0.0007391293, -0.0000010930)

/** La de siempre, de 1994. */
private fun wilks(form: BodyForm, weight: Double): Double = 500 / if (form == BodyForm.Female) {
    polynomial(weight.coerceIn(26.51, 154.53), 594.31747775582, -27.23842536447, 0.82112226871, -0.00930733913, 0.00004731582, -0.00000009054)
} else polynomial(weight.coerceIn(40.0, 201.9), -216.0475144, 16.2606339, -0.002388645, -0.00113732, 7.01863E-06, -1.291E-08)

/** IPF GL, la que usa la federación internacional desde 2020. */
private fun goodlift(form: BodyForm, weight: Double, equipped: Boolean): Double {
    val (a, b, c) = when {
        form == BodyForm.Female && equipped -> Triple(758.63878, 949.31382, 0.02435)
        form == BodyForm.Female -> Triple(610.32796, 1045.59282, 0.03048)
        equipped -> Triple(1236.25115, 1449.21864, 0.01644)
        else -> Triple(1199.72839, 1025.18162, 0.00921)
    }
    return (100 / (a - b * exp(-c * weight.coerceAtLeast(35.0)))).coerceAtLeast(0.0)
}

/** Lo que no es grasa, repartido por la altura; [adjusted], como si se midiera 1,80 m, para comparar a altos y bajos. */
data class LeanIndex(val value: Double, val adjusted: Double)

fun leanIndex(weight: Double?, height: Double?, fat: Double?): LeanIndex? {
    if (weight == null || height == null || fat == null || height < 50 || fat !in 1.0..75.0) return null
    val meters = height / 100
    val value = weight * (1 - fat / 100) / (meters * meters)
    return LeanIndex(value, value + 6.3 * (1.8 - meters))
}

/** Los tramos con los que la Organización Mundial de la Salud habla del IMC en adultos. */
enum class BmiRange(val from: Double) { Under(0.0), Normal(18.5), Over(25.0), Obese(30.0);
    companion object { fun of(bmi: Double): BmiRange = entries.last { bmi >= it.from } }
}

/** Un ritmo, en segundos por kilómetro. */
@JvmInline
value class Pace(val secondsPerKm: Double) {
    val kmPerHour: Double get() = 3600 / secondsPerKm
    fun secondsFor(meters: Double): Int = (secondsPerKm * meters / 1000).roundToInt()
    fun metersIn(seconds: Int): Double = seconds / secondsPerKm * 1000

    companion object {
        /** Null si no cuadra con nadie que se mueva: más de un kilómetro por minuto o más de una hora por kilómetro. */
        fun of(seconds: Int, meters: Double): Pace? = if (seconds <= 0 || meters <= 0) null else Pace(seconds / meters * 1000).takeIf { it.secondsPerKm in 60.0..3600.0 }

        /** Las distancias que se suelen correr. */
        val RACES = listOf(1_000.0, 5_000.0, 10_000.0, 21_097.5, 42_195.0)
    }
}
