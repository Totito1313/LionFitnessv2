package com.schwarckstudio.lionfitness.watch

import kotlin.math.roundToInt
import kotlinx.serialization.Serializable

/** Las cinco zonas de pulso, cada una desde qué parte del máximo de la persona. Por debajo de la primera no hay zona. */
enum class PulseZone(val from: Double) {
    Warm(0.5), Easy(0.6), Steady(0.7), Hard(0.8), Peak(0.9);

    companion object {
        /** Sin saber la edad, el de una persona de 30. */
        const val UsualTop = 187

        /** El máximo que se le supone a una edad (Tanaka y otros, 2001): 208 menos siete décimas por año. */
        fun topFor(age: Int?): Int = if (age == null || age !in 10..100) UsualTop else (208 - 0.7 * age).roundToInt()

        fun of(beats: Int, top: Int): PulseZone? = entries.lastOrNull { beats >= it.from * top }
    }
}

/** El pulso del entreno, sin guardar cada lectura: la media, el más alto y cuánto se estuvo en cada zona. */
@Serializable
data class PulseSoFar(val sum: Long = 0, val count: Int = 0, val top: Int = 0, val zones: List<Long> = emptyList(), val last: Int = 0, val lastAt: Long = 0) {
    val average: Int get() = if (count == 0) 0 else (sum / count).toInt()

    /** Una lectura en [now]; [most] es el pulso máximo de la persona. El rato desde la anterior va a la zona en la que estaba, salvo que se perdiera la señal. */
    fun plus(beats: Int, now: Long = 0, most: Int = PulseZone.UsualTop): PulseSoFar {
        if (beats !in Believable) return this
        val gone = now - lastAt
        val zone = PulseZone.of(last, most)
        val spent = if (zone != null && lastAt > 0 && gone in 1..Lost) List(PulseZone.entries.size) { zones.getOrElse(it) { 0L } + if (it == zone.ordinal) gone else 0L } else zones
        return PulseSoFar(sum + beats, count + 1, maxOf(top, beats), spent, beats, now)
    }

    /** El de ahora, si es de ahora. */
    fun fresh(now: Long): Int = if (now - lastAt <= Lost) last else 0

    companion object {
        /** Fuera de aquí es que el reloj no toca bien la piel. */
        private val Believable = 30..230
        /** Sin lecturas más rato que esto no se sabe qué pasó en medio. */
        private const val Lost = 15_000L
    }
}
