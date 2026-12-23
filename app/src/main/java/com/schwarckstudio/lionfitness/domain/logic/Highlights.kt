package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Algo que ha pasado y merece decirse con una frase. La frase la escribe la pantalla. */
sealed interface Highlight {
    data class Rising(val lift: Lift) : Highlight
    data class Stalled(val lift: Lift) : Highlight

    /** Lo que cambió el peso, en kg, y la fuerza, en porcentaje, en el mismo tiempo. */
    data class WeightAndStrength(val weight: Double, val strength: Double) : Highlight
    data class Resting(val zone: BodyZone, val days: Int) : Highlight

    /** Lleva estos días sin entrenar nada. */
    data class Away(val days: Int) : Highlight
    data class Records(val count: Int, val last: ExerciseReport) : Highlight
}

object Highlights {
    private const val MOST = 4

    /** Los días sin entrenar una zona, o nada, que ya se dicen. */
    private const val RESTING_DAYS = 8

    /** Una zona que nunca se entrena no es un descuido: solo se avisa de las que se venían trabajando. */
    private const val HABIT_DAYS = 60

    /** Lo que tiene que haber entre dos pesos para cruzarlos con la fuerza. */
    private const val WEIGHT_DAYS = 14

    /** Lo que ha pasado desde [from], de lo que más importa a lo que menos. [weights], del más antiguo al más reciente. */
    fun of(reports: List<WorkoutReport>, lifts: List<Lift>, weights: List<BodyMeasurementEntity>, from: LocalDate, today: LocalDate): List<Highlight> =
        listOfNotNull<Highlight>(
            lifts.filter { it.state == LiftState.Rising }.maxByOrNull { it.change ?: 0.0 }?.let { Highlight.Rising(it) },
            crossed(lifts, weights, from),
            lifts.filter { it.state == LiftState.Stalled }.maxByOrNull { it.points.size }?.let { Highlight.Stalled(it) },
            resting(reports, today),
            records(reports, from)
        ).take(MOST)

    private fun crossed(lifts: List<Lift>, weights: List<BodyMeasurementEntity>, from: LocalDate): Highlight? {
        val strength = lifts.strengthChange() ?: return null
        val inside = weights.filter { it.day >= from.toEpochDay() }
        if (inside.size < 2 || inside.last().day - inside.first().day < WEIGHT_DAYS) return null
        return Highlight.WeightAndStrength(inside.last().value - inside.first().value, strength)
    }

    private fun resting(reports: List<WorkoutReport>, today: LocalDate): Highlight? {
        val latest = reports.maxOfOrNull { it.startTime.toLocalDate() } ?: return null
        val away = ChronoUnit.DAYS.between(latest, today).toInt()
        if (away >= RESTING_DAYS) return Highlight.Away(away)
        val last = reports.lastTrained()
        return BodyZone.entries.mapNotNull { zone -> last.daysSince(zone, today)?.let { zone to it } }
            .filter { it.second in RESTING_DAYS..HABIT_DAYS }.maxByOrNull { it.second }?.let { (zone, days) -> Highlight.Resting(zone, days) }
    }

    private fun records(reports: List<WorkoutReport>, from: LocalDate): Highlight? {
        val records = reports.filter { it.startTime.toLocalDate() >= from }.sortedByDescending { it.startTime }.flatMap { it.records }.distinctBy { it.exerciseId }
        return records.firstOrNull()?.let { Highlight.Records(records.size, it) }
    }
}
