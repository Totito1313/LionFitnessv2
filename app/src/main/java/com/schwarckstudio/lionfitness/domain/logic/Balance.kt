package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import kotlin.math.ceil

/** Dos lados del cuerpo que conviene entrenar parecido. */
enum class BalancePair(val first: Set<Muscle>, val second: Set<Muscle>) {
    PushPull(setOf(Muscle.CHEST, Muscle.DELTS, Muscle.TRICEPS), setOf(Muscle.LATS, Muscle.UPPER_BACK, Muscle.TRAPS, Muscle.BICEPS)),
    QuadsHamstrings(setOf(Muscle.QUADS), setOf(Muscle.HAMSTRINGS))
}

/** Las series de cada lado en las últimas semanas. */
data class Balance(val pair: BalancePair, val first: Float, val second: Float) {
    /** Qué parte del total es del primero, de 0 a 1. */
    val share: Float get() = if (first + second > 0f) first / (first + second) else 0.5f

    /** Con menos series, una sola sesión lo inclina: no se opina. */
    val isKnown: Boolean get() = first + second >= ENOUGH
    val isEven: Boolean get() = share in EVEN_FROM..EVEN_TO
    val isFirstShort: Boolean get() = share < 0.5f

    /** Las series que le faltan al que menos lleva para quedar parejos. */
    val missing: Int get() = if (isEven) 0 else ceil(maxOf(first, second) * EVEN_FROM / EVEN_TO - minOf(first, second) - ROUNDING).toInt()

    companion object {
        const val WEEKS = 4L
        private const val ENOUGH = 8f

        /** Parejos: ninguno por debajo de lo primero ni por encima de lo segundo. */
        const val EVEN_FROM = 0.4f
        const val EVEN_TO = 0.6f
        private const val ROUNDING = 0.01f
    }
}

/** El equilibrio de las últimas [Balance.WEEKS] semanas. A una serie le cuenta lo que a su músculo más trabajado de ese lado: nunca dos veces. */
fun balancesOf(reports: List<WorkoutReport>, today: LocalDate): List<Balance> {
    val recent = reports.filter { it.startTime.toLocalDate() > today.minusWeeks(Balance.WEEKS) }.flatMap { it.exercises }
    fun sets(side: Set<Muscle>): Float = recent.sumOf { exercise -> (side.maxOf { exercise.work.muscles[it] ?: 0f } * exercise.workingSets.size).toDouble() }.toFloat()
    return BalancePair.entries.map { Balance(it, sets(it.first), sets(it.second)) }
}
