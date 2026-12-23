package com.schwarckstudio.lionfitness.domain.logic

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Cosas que pesan, para hacerse una idea de un volumen. Los kilos son los de un ejemplar corriente, y se dicen. */
enum class HeavyThing(val kilos: Double) {
    Lion(190.0), Car(1_400.0), Elephant(6_000.0), Whale(30_000.0), Plane(180_000.0), Tower(7_300_000.0);

    companion object {
        /** «Como dos ballenas» dice menos que «como once elefantes»: hacen falta unas cuantas. */
        private const val ENOUGH = 3

        /** Con qué comparar [kilos] y cuántas caben enteras; null si no llega ni a una. */
        fun of(kilos: Double): Pair<HeavyThing, Int>? {
            val thing = entries.lastOrNull { kilos / it.kilos >= ENOUGH } ?: Lion
            return (thing to (kilos / thing.kilos).toInt()).takeIf { it.second > 0 }
        }
    }
}

/** Cuántos entrenos se hacen por semana, de media: en las últimas [weeks] o en las que se lleven, si son menos. */
fun workoutsPerWeek(days: List<LocalDate>, today: LocalDate, weeks: Int = 12): Double {
    val first = days.minOrNull() ?: return 0.0
    val span = (ChronoUnit.DAYS.between(first, today) + 1).coerceIn(7L, weeks * 7L)
    return days.count { it > today.minusDays(span) } * 7.0 / span
}
