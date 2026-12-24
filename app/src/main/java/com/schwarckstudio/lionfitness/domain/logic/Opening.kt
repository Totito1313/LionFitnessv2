package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/** Cómo se abre la app: sin más, con un rugido corto o con la presentación entera. */
enum class Opening { None, Short, Long }

/** Cuál toca. [Daily]: la entera una vez y la corta todas las demás. */
enum class OpeningStyle { Daily, Short, Long }

/** [wanted]: no se ha quitado en Ajustes. Quien entra por una notificación o un widget, o tiene un entrenamiento a medias, va a lo suyo: nada se le pone delante. */
fun openingFor(style: OpeningStyle, wanted: Boolean, fromIcon: Boolean, training: Boolean, seen: Boolean, moves: Boolean): Opening = when {
    !wanted || !fromIcon || training || !moves -> Opening.None
    style == OpeningStyle.Daily -> if (seen) Opening.Short else Opening.Long
    style == OpeningStyle.Short -> Opening.Short
    else -> Opening.Long
}

/**
 * Lo que hace el león del ícono al abrir la app: crece, gira la cabeza, ruge y deja ver lo que hay detrás desde su boca. Todo sale de un
 * instante en milisegundos. Los puntos van en las medidas del dibujo ([LION_WIDTH] × [LION_HEIGHT]).
 */
class OpeningPlan private constructor(
    val end: Float,
    /** Cuándo empieza a decir el nombre. Nulo: no lo dice. */
    val name: Float?,
    val roar: Float,
    /** Desde cuándo y hasta cuándo se va descubriendo lo de detrás. */
    val wipeFrom: Float,
    val wipeTo: Float,
    private val head: Track,
    private val jaw: Track,
    private val eye: Track,
    private val size: Track,
    private val rings: FloatArray,
    private val ring: Float
) {
    /** De 0, como lo deja la pantalla de carga, a 1, en su sitio. */
    fun grown(t: Float): Float = 1 - (1 - (t / GROWS).coerceIn(0f, 1f)).pow(2.6f)

    fun size(t: Float): Float = size.at(t)

    /** Cuánto brilla el ojo y cuánto asoman los colmillos. */
    fun glare(t: Float): Float = eye.at(t)
    fun fangs(t: Float): Float = jaw.at(t).let { if (it > 3f) smooth(it / 14f) else 0f }

    /** Cuánto de lo de detrás se ve ya. */
    fun reach(t: Float): Float = smooth((t - wipeFrom) / (wipeTo - wipeFrom)).pow(1.25f)

    /** Por dónde va cada onda del rugido, de 0 a 1; fuera de ahí no se ve. */
    val waves: Int get() = rings.size
    fun wave(index: Int, t: Float): Float = (t - rings[index]) / ring

    /** Lo que tiembla la pantalla con el rugido, de -1 a 1. */
    fun shake(t: Float): Float = sin(t / 17f) * ((t - roar) / 60f).coerceIn(0f, 1f) * ((roar + 380f - t) / 380f).coerceIn(0f, 1f)

    /** Cuánto se ve la letra [index] del nombre, y cuánto le queda al nombre por subir. */
    fun letter(index: Int, t: Float): Float = name?.let { settle((t - it - index * 26f) / 420f) } ?: 0f
    fun drop(t: Float): Float = name?.let { 1 - settle((t - it) / 520f) } ?: 1f

    /**
     * Dobla los puntos de [from] (x, y, x, y…) y los deja en [to]. La cabeza gira por el cuello y la melena la sigue con retraso: cuanto más
     * lejos de la cara, más tarde llega y más se abre. Con [jaw], lo de la mandíbula se abre además por su bisagra.
     */
    fun bend(t: Float, from: FloatArray, to: FloatArray, jaw: Boolean = true) {
        val open = if (jaw) this.jaw.at(t) else 0f
        for (i in from.indices step 2) {
            var x = from[i]
            var y = from[i + 1]
            if (open != 0f && x > 440f && y > 327f - (x - 455f) * 0.233f && y < 402f) {
                val angle = radians(open * smooth((x - 440f) / 50f))
                val u = x - 452f
                val v = y - 338f
                x = 452f + u * cos(angle) - v * sin(angle)
                y = 338f + u * sin(angle) + v * cos(angle)
            }
            val far = (hypot(x - 400f, y - 250f) - 150f).coerceAtLeast(0f)
            val turn = head.at(t - far / 1.6f) * (1 + far / 480f)
            if (turn != 0f) {
                val angle = radians(turn)
                val u = x - 390f
                val v = y - 320f
                x = 390f + u * cos(angle) - v * sin(angle)
                y = 320f + u * sin(angle) + v * cos(angle)
            }
            to[i] = x
            to[i + 1] = y
        }
    }

    companion object {
        const val LION_WIDTH = 561f
        const val LION_HEIGHT = 730f

        /** La boca, de donde salen las ondas y por donde se descubre lo de detrás. */
        const val MOUTH_X = 528f
        const val MOUTH_Y = 312f

        private const val GROWS = 400f

        /** Crece, sacude la melena, dice el nombre, ruge y descubre Inicio. */
        val Long = OpeningPlan(
            end = 2600f, name = 860f, roar = 1840f, wipeFrom = 1960f, wipeTo = 2540f,
            head = Track(300 to 0f, 500 to -13f, 760 to 10f, 1030 to -4f, 1280 to 0f, 1480 to 0f, 1690 to 8f, 1850 to -13f, 2300 to -9f),
            jaw = Track(1690 to 0f, 1840 to 22f, 2150 to 20f, 2400 to 14f), eye = Track(1640 to 0f, 1800 to 1f),
            size = Track(380 to 1f, 1500 to 1f, 1690 to 0.95f, 1850 to 1.08f, 2100 to 1.12f, 2600 to 1.5f),
            rings = floatArrayOf(1800f, 1910f, 2020f), ring = 600f
        )

        /** La de cada día: crece, ruge y descubre Inicio. */
        val Short = OpeningPlan(
            end = 950f, name = null, roar = 500f, wipeFrom = 545f, wipeTo = 920f,
            head = Track(180 to 0f, 350 to 7f, 500 to -13f, 760 to -8f),
            jaw = Track(380 to 0f, 500 to 22f, 760 to 16f), eye = Track(360 to 0f, 480 to 1f),
            size = Track(340 to 1f, 420 to 0.97f, 520 to 1.08f, 900 to 1.45f),
            rings = floatArrayOf(480f, 560f), ring = 380f
        )
    }
}

/** Un valor que va pasando, suave, de una marca de tiempo a la siguiente. */
private class Track(vararg marks: Pair<Int, Float>) {
    private val times = FloatArray(marks.size) { marks[it].first.toFloat() }
    private val values = FloatArray(marks.size) { marks[it].second }

    fun at(t: Float): Float {
        if (t <= times[0]) return values[0]
        for (i in 1 until times.size) if (t < times[i]) return values[i - 1] + (values[i] - values[i - 1]) * smooth((t - times[i - 1]) / (times[i] - times[i - 1]))
        return values.last()
    }
}

private fun smooth(along: Float): Float = along.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }

private fun settle(along: Float): Float = 1 - (1 - along.coerceIn(0f, 1f)).pow(4)

private fun radians(degrees: Float): Float = degrees * (PI / 180).toFloat()
