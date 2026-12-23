package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Cuánto lleva un músculo sin trabajar. No dice si está recuperado: eso no se puede saber desde aquí. */
enum class RestState {
    Recent, Some, Idle, Never;

    companion object {
        /** Desde cuántos días. */
        const val SOME_FROM = 3
        const val IDLE_FROM = 7

        fun of(days: Int?): RestState = when {
            days == null -> Never
            days < SOME_FROM -> Recent
            days < IDLE_FROM -> Some
            else -> Idle
        }
    }
}

/** El último día que cada músculo hizo al menos una serie entera; en los que acompañan, cada una cuenta media. */
fun Iterable<WorkoutReport>.lastTrained(): Map<Muscle, LocalDate> {
    val last = mutableMapOf<Muscle, LocalDate>()
    forEach { report ->
        val day = report.startTime.toLocalDate()
        report.muscleWork.muscles.forEach { (muscle, sets) -> if (sets >= 1f && day > (last[muscle] ?: LocalDate.MIN)) last[muscle] = day }
    }
    return last
}

fun Map<Muscle, LocalDate>.daysSince(muscle: Muscle, today: LocalDate): Int? = this[muscle]?.let { ChronoUnit.DAYS.between(it, today).toInt() }

/** Lo mismo de una zona: cuenta el último de sus músculos que se movió. */
fun Map<Muscle, LocalDate>.daysSince(zone: BodyZone, today: LocalDate): Int? = zone.muscles.mapNotNull { daysSince(it, today) }.minOrNull()

/** La zona que más lleva parada, de las que se han entrenado alguna vez. */
fun Map<Muscle, LocalDate>.longestRest(today: LocalDate): Pair<BodyZone, Int>? =
    BodyZone.entries.mapNotNull { zone -> daysSince(zone, today)?.let { zone to it } }.maxByOrNull { it.second }
