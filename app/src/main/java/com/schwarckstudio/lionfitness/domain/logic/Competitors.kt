package com.schwarckstudio.lionfitness.domain.logic

import kotlinx.serialization.Serializable

/** Lo que levanta un grupo de quienes compiten: [kilos] son los puntos en los que se parte, uno por cada parte de [CompetitorTable.shares]. */
@Serializable
data class CompetitorGroup(val people: Int, val kilos: List<Double>)

/** El archivo que hace `scripts/build_competitors.py`. [classes]: hasta cuántos kilos llega cada grupo; el último no tiene tope. */
@Serializable
data class CompetitorTable(val until: String, val shares: List<Int>, val classes: Map<String, List<Int>>, val lifts: Map<String, Map<String, List<CompetitorGroup>>>)

/** Dónde queda uno entre quienes compiten con su sexo y su peso. [beats]: a cuántos de cada cien pasa. [from] y [upTo]: el grupo, en kilos; null, sin tope por ese lado. */
data class CompetitorPlace(val kilos: Double, val beats: Int, val people: Int, val half: Double, val from: Int?, val upTo: Int?, val until: String)

/** Los tres levantamientos de una competición, y con qué ejercicio del catálogo se comparan. */
private val Lifts = mapOf("lf_barbell_squat" to "squat", "lf_barbell_bench_press_medium_grip" to "bench", "lf_barbell_deadlift" to "deadlift", "lf_sumo_deadlift" to "deadlift")

fun competitionLift(exerciseId: String): String? = Lifts[exerciseId]

fun CompetitorTable.place(isFemale: Boolean, bodyKg: Double, lift: String, kilos: Double): CompetitorPlace? {
    if (bodyKg <= 0 || kilos <= 0) return null
    val sex = if (isFemale) "F" else "M"
    val tops = classes[sex] ?: return null
    val at = tops.indexOfFirst { bodyKg <= it }.let { if (it < 0) tops.size else it }
    val group = lifts[sex]?.get(lift)?.getOrNull(at)?.takeIf { it.kilos.size == shares.size } ?: return null
    return CompetitorPlace(kilos, beats(group.kilos, kilos), group.people, group.kilos[shares.indexOf(50)], tops.getOrNull(at - 1), tops.getOrNull(at), until)
}

/** Entre un punto y el siguiente se reparte por igual. Por debajo del primero no se afina: son muy pocos. */
private fun CompetitorTable.beats(points: List<Double>, kilos: Double): Int {
    if (kilos < points.first()) return 0
    val next = points.indexOfFirst { it > kilos }
    if (next < 0) return shares.last()
    val (low, high) = points[next - 1] to points[next]
    return (shares[next - 1] + (kilos - low) / (high - low) * (shares[next] - shares[next - 1])).toInt()
}
