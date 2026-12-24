package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.util.inLanguage
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Cosas que pesan, para hacerse una idea de un volumen, de la más ligera a la que más. Los kilos son los de un ejemplar corriente, y se dicen. */
enum class HeavyThing(private val es: String, private val en: String, val kilos: Double) {
    Bicycle("Bicicleta", "Bicycle", 14.0),
    Fridge("Nevera", "Fridge", 90.0),
    Lion("León", "Lion", 190.0),
    Motorcycle("Moto deportiva", "Sports bike", 200.0),
    Piano("Piano", "Piano", 450.0),
    RaceCar("Fórmula 1", "Formula 1 car", 768.0),
    Car("Carro", "Car", 1_400.0),
    Pickup("Camioneta", "Pickup truck", 2_100.0),
    Helicopter("Helicóptero", "Helicopter", 5_000.0),
    Elephant("Elefante", "Elephant", 6_000.0),
    Bus("Autobús", "Bus", 12_000.0),
    FireTruck("Camión de bomberos", "Fire engine", 18_000.0),
    Excavator("Excavadora", "Excavator", 22_000.0),
    Whale("Ballena", "Whale", 30_000.0),
    Truck("Camión", "Lorry", 40_000.0),
    Airliner("Boeing 737", "Boeing 737", 41_400.0),
    Tank("Tanque de guerra", "Battle tank", 62_000.0),
    Locomotive("Locomotora", "Locomotive", 87_000.0),
    Plane("Jumbo", "Jumbo jet", 180_000.0),
    Rocket("Cohete Falcon 9", "Falcon 9 rocket", 549_054.0),
    Tower("Torre Eiffel", "Eiffel Tower", 7_300_000.0);

    val label: String get() = inLanguage(es, en)

    fun countIn(kilos: Double): Int = (kilos / this.kilos).toInt()

    companion object {
        /** «Como dos ballenas» dice menos que «como once elefantes»: hacen falta unas cuantas. */
        private const val ENOUGH = 3
        private const val MOST = 999

        /** Con qué comparar [kilos] y cuántas caben enteras; null si no llega ni a una. */
        fun of(kilos: Double): Pair<HeavyThing, Int>? {
            val thing = entries.lastOrNull { kilos / it.kilos >= ENOUGH } ?: entries.first()
            return (thing to thing.countIn(kilos)).takeIf { it.second > 0 }
        }

        /** Lo más pesado que ya se ha superado: «más que un tanque» se imagina antes que «como 11 autobuses». Null si no llega a nada. */
        fun past(kilos: Double): HeavyThing? = entries.lastOrNull { kilos >= it.kilos }

        /** Todo lo que cabe al menos una vez y no tantas que ya no se imagine. */
        fun optionsFor(kilos: Double): List<HeavyThing> = entries.filter { it.countIn(kilos) in 1..MOST }
    }
}

/** Cuántos entrenos se hacen por semana, de media: en las últimas [weeks] o en las que se lleven, si son menos. */
fun workoutsPerWeek(days: List<LocalDate>, today: LocalDate, weeks: Int = 12): Double {
    val first = days.minOrNull() ?: return 0.0
    val span = (ChronoUnit.DAYS.between(first, today) + 1).coerceIn(7L, weeks * 7L)
    return days.count { it > today.minusDays(span) } * 7.0 / span
}
