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

/**
 * La curva del pulso: la media de cada tramo de [step] milisegundos desde [from], y 0 donde no se midió. Nunca pasa de [Most] tramos: al
 * llenarse se juntan de dos en dos, y así un entreno de dos horas ocupa lo mismo que uno de veinte minutos. [sum] y [count] son los del
 * tramo que está a medias.
 */
@Serializable
data class PulseLine(val from: Long = 0, val step: Long = FirstStep, val beats: List<Int> = emptyList(), val sum: Int = 0, val count: Int = 0) {
    /** Con un punto no hay curva. */
    val isDrawn: Boolean get() = beats.count { it > 0 } > 1

    /** Hasta dónde llega. */
    val until: Long get() = from + step * beats.size

    /** Entre qué pulsos se dibuja: decenas redondas, y nunca menos de veinte latidos, que en reposo parecerían una montaña rusa. */
    val range: IntRange
        get() {
            val read = beats.filter { it > 0 }
            if (read.isEmpty()) return 60..80
            val low = read.min() / 10 * 10
            val high = (read.max() + 9) / 10 * 10
            return if (high - low >= 20) low..high else low - 10..maxOf(high, low + 10)
        }

    /** Desde que empezó el entreno, en vez de desde 1970. */
    fun since(start: Long): PulseLine = copy(from = (from - start).coerceAtLeast(0))

    /** En qué punto cae un tramo: de 0 a 1 a lo ancho, desde el principio del entreno, y de abajo arriba. Solo tras [since]. */
    fun at(index: Int): Pair<Float, Float> = (from + step * (index + 0.5f)) / until to (beats[index] - range.first) / (range.last - range.first).toFloat()

    /** Los tramos que se unen con una línea. Una pausa o un buen rato sin señal dejan un hueco: lo de en medio no se sabe. */
    fun pieces(): List<List<Int>> = beats.indices.filter { beats[it] > 0 }.fold(mutableListOf<MutableList<Int>>()) { pieces, index ->
        val last = pieces.lastOrNull()
        if (last != null && (index - last.last() - 1) * step <= Bridge) last += index else pieces += mutableListOf(index)
        pieces
    }

    fun plus(read: Int, now: Long): PulseLine {
        if (beats.isEmpty()) return copy(from = now, beats = listOf(read), sum = read, count = 1)
        val at = (now - from) / step
        return when {
            at >= Most -> halved().plus(read, now)
            at < beats.size -> copy(beats = beats.dropLast(1) + (sum + read) / (count + 1), sum = sum + read, count = count + 1)
            else -> copy(beats = beats + List(at.toInt() - beats.size) { 0 } + read, sum = read, count = 1)
        }
    }

    private fun halved(): PulseLine {
        val pairs = beats.chunked(2) { pair -> pair.filter { it > 0 }.let { if (it.isEmpty()) 0 else it.sum() / it.size } }
        return copy(step = step * 2, beats = pairs, sum = pairs.last(), count = 1)
    }

    /** Cómo se dobla la línea entre cada dos puntos de un trozo ya puestos en su sitio, sin hacer escalones: los dos apoyos y a dónde llega. */
    fun bends(points: List<Pair<Float, Float>>): List<FloatArray> = points.zipWithNext().mapIndexed { index, (from, to) ->
        val before = points.getOrElse(index - 1) { from }
        val after = points.getOrElse(index + 2) { to }
        floatArrayOf(from.first + (to.first - before.first) / 6, from.second + (to.second - before.second) / 6, to.first - (after.first - from.first) / 6, to.second - (after.second - from.second) / 6, to.first, to.second)
    }

    companion object {
        const val FirstStep = 5_000L
        const val Most = 120
        private const val Bridge = 30_000L
    }
}

/** El pulso del entreno, sin guardar cada lectura: la media, el más alto, cuánto se estuvo en cada zona y su curva. */
@Serializable
data class PulseSoFar(val sum: Long = 0, val count: Int = 0, val top: Int = 0, val zones: List<Long> = emptyList(), val last: Int = 0, val lastAt: Long = 0, val line: PulseLine = PulseLine()) {
    val average: Int get() = if (count == 0) 0 else (sum / count).toInt()

    /** Una lectura en [now]; [most] es el pulso máximo de la persona. El rato desde la anterior va a la zona en la que estaba, salvo que se perdiera la señal. */
    fun plus(beats: Int, now: Long = 0, most: Int = PulseZone.UsualTop): PulseSoFar {
        if (beats !in Believable) return this
        val gone = now - lastAt
        val zone = PulseZone.of(last, most)
        val spent = if (zone != null && lastAt > 0 && gone in 1..Lost) List(PulseZone.entries.size) { zones.getOrElse(it) { 0L } + if (it == zone.ordinal) gone else 0L } else zones
        return PulseSoFar(sum + beats, count + 1, maxOf(top, beats), spent, beats, now, line.plus(beats, now))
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
