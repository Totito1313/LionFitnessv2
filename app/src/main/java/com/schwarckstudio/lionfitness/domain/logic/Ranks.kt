package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate

/** Lo fuerte que es un músculo para lo que se pesa, de menos a más. */
enum class Rank(private val es: String, private val en: String) {
    Iron("Hierro", "Iron"), Bronze("Bronce", "Bronze"), Silver("Plata", "Silver"), Gold("Oro", "Gold"), Diamond("Diamante", "Diamond"), Lion("León", "Lion");

    val label: String get() = inLanguage(es, en)
    val next: Rank? get() = entries.getOrNull(ordinal + 1)
}

/** Un rango y cuánto se lleva hacia el siguiente, de 0 a 1. */
data class RankScore(val rank: Rank, val progress: Float) {
    /** Para ordenar y hacer la media: 2,5 es estar a medio camino de Plata a Oro. */
    val position: Float get() = rank.ordinal + if (rank == Rank.Lion) 0f else progress

    companion object {
        fun at(position: Float): RankScore {
            val rank = Rank.entries[position.toInt().coerceIn(0, Rank.Lion.ordinal)]
            return RankScore(rank, if (rank == Rank.Lion) 1f else position - rank.ordinal)
        }
    }
}

/**
 * Lo que hay que levantar en un ejercicio para cada rango desde Bronce, en veces el propio peso. Con [addsBody] cuenta
 * también lo que se pesa: en una dominada se sube uno entero.
 */
class Standard(val muscle: Muscle, private val men: List<Double>, private val women: List<Double>, val addsBody: Boolean = false) {
    fun steps(form: BodyForm): List<Double> = if (form == BodyForm.Female) women else men

    /** [max] es el máximo estimado y [weight] lo que se pesa. */
    fun score(max: Double, weight: Double, form: BodyForm): RankScore {
        val steps = steps(form)
        val times = max / weight
        val reached = steps.count { times >= it }
        val from = steps.getOrElse(reached - 1) { 0.0 }
        val to = steps.getOrNull(reached) ?: return RankScore(Rank.Lion, 1f)
        return RankScore(Rank.entries[reached], ((times - from) / (to - from)).toFloat())
    }
}

/** Un ejercicio y el rango que da. */
data class RankedLift(
    val exercise: ExerciseReport,
    /** El máximo estimado; en los que se levanta el cuerpo, con él. */
    val max: Double,
    val day: LocalDate,
    val score: RankScore,
    /** Los kilos que faltan para el siguiente; null en León. */
    val toNext: Double?
)

/** El rango de un músculo es el de su mejor ejercicio. [before], el que tenía hace un mes; null si no tenía. */
data class MuscleRank(val muscle: Muscle, val lift: RankedLift, val before: Rank? = null) {
    val score: RankScore get() = lift.score
    val hasRisen: Boolean get() = before != null && score.rank > before
}

data class RankBoard(
    /** Con qué peso y con qué escala se hizo. */
    val weight: Double,
    val form: BodyForm,
    /** La media; null si hay pocos músculos para que diga algo. */
    val overall: RankScore?,
    /** De más a menos. */
    val muscles: List<MuscleRank>,
    /** Los que tendrán rango cuando se haga alguno de sus ejercicios. */
    val waiting: List<Muscle>
) {
    operator fun get(muscle: Muscle): MuscleRank? = muscles.find { it.muscle == muscle }
}

/**
 * La escala de LionFitness. No es la de ninguna federación: reparte en seis rangos el máximo estimado dividido entre lo que
 * se pesa, con una vara para hombres y otra para mujeres. La app la enseña entera, para que cada quien sepa de dónde sale.
 */
object Ranks {
    /** Cuánto de la vara de León pide cada rango, desde Bronce. */
    private val SHARES = listOf(0.30, 0.50, 0.68, 0.85, 1.0)

    /** Lo que se pide a una mujer respecto a un hombre de su mismo peso, arriba y en las piernas. */
    private const val WOMEN_UPPER = 0.6
    private const val WOMEN_LEGS = 0.77

    /** Cuenta lo de los últimos seis meses: un rango dice cómo se está, no cómo se estuvo. */
    const val WINDOW_DAYS = 180L
    private const val MONTH_DAYS = 30L

    /** Con cuántos músculos hay una media que contar. */
    const val ENOUGH = 3

    private fun lift(muscle: Muscle, lion: Double, women: Double = if (muscle.zone == BodyZone.LEGS) WOMEN_LEGS else WOMEN_UPPER) =
        Standard(muscle, SHARES.map { it * lion }, SHARES.map { it * lion * women })

    private fun pullUp() = Standard(Muscle.LATS, listOf(1.0, 1.15, 1.3, 1.5, 1.75), listOf(1.0, 1.05, 1.15, 1.3, 1.5), addsBody = true)
    private fun dip(muscle: Muscle) = Standard(muscle, listOf(1.0, 1.2, 1.4, 1.65, 1.9), listOf(1.0, 1.1, 1.2, 1.4, 1.6), addsBody = true)

    /** Por el id del catálogo incluido. El primero de cada músculo es el que se propone a quien no tiene rango en él. */
    val standards: Map<String, Standard> = linkedMapOf(
        "lf_barbell_bench_press_medium_grip" to lift(Muscle.CHEST, 1.8),
        "lf_barbell_incline_bench_press_medium_grip" to lift(Muscle.CHEST, 1.5),
        "lf_decline_barbell_bench_press" to lift(Muscle.CHEST, 1.8),
        "lf_dumbbell_bench_press" to lift(Muscle.CHEST, 0.75),
        "lf_incline_dumbbell_press" to lift(Muscle.CHEST, 0.65),
        "lf_dips_chest_version" to dip(Muscle.CHEST),
        "lf_standing_military_press" to lift(Muscle.DELTS, 1.15),
        "lf_seated_barbell_military_press" to lift(Muscle.DELTS, 1.15),
        "lf_dumbbell_shoulder_press" to lift(Muscle.DELTS, 0.48),
        "lf_side_lateral_raise" to lift(Muscle.DELTS, 0.25),
        "lf_barbell_curl" to lift(Muscle.BICEPS, 0.85),
        "lf_ez_bar_curl" to lift(Muscle.BICEPS, 0.85),
        "lf_dumbbell_bicep_curl" to lift(Muscle.BICEPS, 0.38),
        "lf_dumbbell_alternate_bicep_curl" to lift(Muscle.BICEPS, 0.38),
        "lf_hammer_curls" to lift(Muscle.BICEPS, 0.42),
        "lf_triceps_pushdown" to lift(Muscle.TRICEPS, 0.85),
        "lf_triceps_pushdown_rope_attachment" to lift(Muscle.TRICEPS, 0.75),
        "lf_ez_bar_skullcrusher" to lift(Muscle.TRICEPS, 0.75),
        "lf_close_grip_barbell_bench_press" to lift(Muscle.TRICEPS, 1.5),
        "lf_dips_triceps_version" to dip(Muscle.TRICEPS),
        "lf_barbell_shrug" to lift(Muscle.TRAPS, 2.4),
        "lf_bent_over_barbell_row" to lift(Muscle.UPPER_BACK, 1.4),
        "lf_one_arm_dumbbell_row" to lift(Muscle.UPPER_BACK, 0.75),
        "lf_seated_cable_rows" to lift(Muscle.UPPER_BACK, 1.35),
        "lf_wide_grip_lat_pulldown" to lift(Muscle.LATS, 1.35),
        "lf_close_grip_front_lat_pulldown" to lift(Muscle.LATS, 1.35),
        "lf_pullups" to pullUp(),
        "lf_chin_up" to pullUp(),
        "lf_v_bar_pullup" to pullUp(),
        "lf_weighted_pull_ups" to pullUp(),
        // El peso muerto se hace con las piernas: la vara de las mujeres es la de abajo
        "lf_barbell_deadlift" to lift(Muscle.LOWER_BACK, 2.75, WOMEN_LEGS),
        "lf_sumo_deadlift" to lift(Muscle.LOWER_BACK, 2.75, WOMEN_LEGS),
        "lf_barbell_hip_thrust" to lift(Muscle.GLUTES, 3.0),
        "lf_barbell_squat" to lift(Muscle.QUADS, 2.3),
        "lf_front_barbell_squat" to lift(Muscle.QUADS, 1.8),
        "lf_leg_press" to lift(Muscle.QUADS, 4.5),
        "lf_leg_extensions" to lift(Muscle.QUADS, 1.6),
        "lf_romanian_deadlift" to lift(Muscle.HAMSTRINGS, 2.1),
        "lf_lying_leg_curls" to lift(Muscle.HAMSTRINGS, 0.95),
        "lf_seated_leg_curl" to lift(Muscle.HAMSTRINGS, 1.1),
        "lf_standing_calf_raises" to lift(Muscle.CALVES, 2.4),
        "lf_seated_calf_raise" to lift(Muscle.CALVES, 1.8)
    )

    /** Los músculos que pueden tener rango, en el orden del cuerpo. */
    val muscles: List<Muscle> = Muscle.entries.filter { muscle -> standards.values.any { it.muscle == muscle } }

    /** Los ejercicios que dan rango a [muscle], por su id. */
    fun exercisesFor(muscle: Muscle): List<String> = standards.filterValues { it.muscle == muscle }.keys.toList()

    /** [weightOn] dice lo que se pesaba un día. Null si no se sabe: sin peso no hay rango. */
    fun boardOf(reports: List<WorkoutReport>, form: BodyForm, today: LocalDate, weightOn: (LocalDate) -> Double?): RankBoard? {
        val weight = weightOn(today)?.takeIf { it > 0 } ?: return null
        val now = bestOn(today, reports, form, weight)
        val monthAgo = today.minusDays(MONTH_DAYS)
        val before = weightOn(monthAgo)?.takeIf { it > 0 }?.let { bestOn(monthAgo, reports, form, it) }.orEmpty()
        val ranked = now.map { (muscle, lift) -> MuscleRank(muscle, lift, before[muscle]?.score?.rank) }.sortedByDescending { it.score.position }
        val overall = if (ranked.size >= ENOUGH) RankScore.at(ranked.map { it.score.position }.average().toFloat()) else null
        return RankBoard(weight, form, overall, ranked, muscles - now.keys)
    }

    /** El mejor ejercicio de cada músculo, mirando los seis meses hasta [day]. */
    private fun bestOn(day: LocalDate, reports: List<WorkoutReport>, form: BodyForm, weight: Double): Map<Muscle, RankedLift> =
        reports.map { it.startTime.toLocalDate() to it }.filter { (date, _) -> date > day.minusDays(WINDOW_DAYS) && date <= day }
            .flatMap { (date, report) -> report.exercises.mapNotNull { rank(it, date, form, weight) } }
            .groupBy({ it.first }, { it.second }).mapValues { (_, lifts) -> lifts.maxBy { it.score.position } }

    private fun rank(exercise: ExerciseReport, day: LocalDate, form: BodyForm, weight: Double): Pair<Muscle, RankedLift>? {
        val standard = standards[exercise.exerciseId] ?: return null
        val max = exercise.estimatedMax(if (standard.addsBody) weight else 0.0) ?: return null
        val score = standard.score(max, weight, form)
        return standard.muscle to RankedLift(exercise, max, day, score, standard.steps(form).getOrNull(score.rank.ordinal)?.let { it * weight - max })
    }
}

/** Lo que se pesaba ese día: lo último que se midió hasta entonces o, si aún no se había medido, lo primero. */
fun List<BodyMeasurementEntity>.weightOn(day: LocalDate): Double? = (lastOrNull { it.day <= day.toEpochDay() } ?: firstOrNull())?.value
