package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** Cómo está una cifra en un instante: [y], cuánto le falta para el suelo, en alturas de cifra (negativo es arriba); [blur], lo borrosa que va, en lo mismo. */
data class DropPose(val y: Float = 0f, val scaleX: Float = 1f, val scaleY: Float = 1f, val tilt: Float = 0f, val alpha: Float = 1f, val blur: Float = 0f)

/**
 * Una cifra que cae como una pesa: cada dígito, de izquierda a derecha, aparece borroso arriba, acelera y golpea. Todo sale de un instante en
 * milisegundos y se mide en alturas de cifra. Los números se eligieron probándolos en un artefacto.
 *
 * [fall], lo que tarda cada una; [gap], lo que espera a la de su izquierda; [weight], de 0 a 1, cuánto se aplasta y cuánto sacude; [chain], cuánto
 * saltan las que ya habían caído; [tilt], lo torcida que viene, en grados.
 */
data class DropMotion(
    val fall: Float, val gap: Float, val height: Float, val weight: Float, val bounce: Float, val blur: Float, val tilt: Float, val chain: Float, val dust: Float
) {
    /** En una cifra larga se espera menos: que la última no llegue cuando ya se ha leído. */
    fun gapFor(count: Int): Float = if (count < 2) 0f else min(gap, LONGEST_RUN / (count - 1))

    /** Cuándo toca el suelo la que hace el número [order] de [count]. */
    fun landsAt(order: Int, count: Int): Float = order * gapFor(count) + fall

    /** Lo que dura entera, hasta que nada se mueve. */
    fun lasts(count: Int): Float = landsAt(count - 1, count) + max(SETTLES, hops().sumOf { it.first.toDouble() }.toFloat() + 120f)

    /** Cada bote: lo que dura y lo que sube. */
    private fun hops(): List<Pair<Float, Float>> =
        generateSequence(2 * fall * bounce to height * bounce * bounce) { (time, up) -> time * bounce to up * bounce * bounce }.takeWhile { it.second > 0.004f }.toList()

    fun at(millis: Float, order: Int, count: Int): DropPose {
        val own = millis - order * gapFor(count)
        val share = own / fall
        if (share < 0f) return DropPose(y = -height, alpha = 0f)
        val side = if (order % 2 == 0) 1f else -1f
        if (share < 1f) return DropPose(
            y = -(1 - share * share) * height, tilt = side * tilt * (1 - share * 0.35f), alpha = (share / 0.5f).coerceAtMost(1f),
            blur = blur * (0.62f * (1 - share).pow(1.15f) + 0.14f * share)
        )
        val rest = own - fall
        val squash = weight * 0.17f * exp(-rest / 58f) * cos(rest / 36f)
        return DropPose(
            y = hopAt(rest) - shakenAt(millis, order, count), scaleX = 1 + squash * 0.5f, scaleY = 1 - squash, tilt = side * tilt * 0.65f * exp(-rest / 62f) * cos(rest / 40f)
        ).let { if (rest > SETTLES * 2) DropPose() else it }
    }

    private fun hopAt(rest: Float): Float {
        var left = rest
        for ((time, up) in hops()) {
            if (left < time) return -4 * up * (left / time) * (1 - left / time)
            left -= time
        }
        return 0f
    }

    /** Lo que la levantan los golpes de las que caen después. */
    private fun shakenAt(millis: Float, order: Int, count: Int): Float = (order + 1 until count).sumOf { other ->
        val since = millis - landsAt(other, count)
        if (since <= 0f) 0.0 else (chain * weight * 0.075f * exp(-since / 85f) * abs(sin(since / 58f)) / (1 + (other - order) * 0.35f)).toDouble()
    }.toFloat()

    /** Lo que tiembla la cifra entera con cada golpe. */
    fun trembleAt(millis: Float, count: Int): Float = (0 until count).sumOf { order ->
        val since = millis - landsAt(order, count)
        if (since <= 0f || since > 400f) 0.0 else (weight * 0.022f * exp(-since / 62f) * cos(since / 17f)).toDouble()
    }.toFloat()

    /** Al cambiar un dígito que ya se estaba viendo: más corta, desde más cerca y sin polvo, que puede repetirse muchas veces seguidas. */
    val quick: DropMotion get() = copy(fall = fall * 0.72f, gap = gap * 0.4f, height = height * 0.75f, chain = 0f, dust = 0f)

    companion object {
        /** Pesada: no rebota, y el golpe sacude a las que ya estaban. */
        val Iron = DropMotion(fall = 270f, gap = 105f, height = 1.2f, weight = 1f, bounce = 0f, blur = 0.6f, tilt = 0f, chain = 0.9f, dust = 0.8f)

        /** Llega torcida y se asienta al tocar el suelo. */
        val Tilted = DropMotion(fall = 350f, gap = 85f, height = 1.2f, weight = 0.6f, bounce = 0.12f, blur = 0.6f, tilt = 13f, chain = 0.3f, dust = 0.4f)

        private const val LONGEST_RUN = 520f
        private const val SETTLES = 260f

        /** Cuántos dígitos han cambiado ya a la izquierda de cada uno, contando desde la derecha los lugares; null, el que sigue igual. */
        fun turns(before: String, now: String): List<Int?> {
            var turn = 0
            return now.mapIndexed { index, char ->
                val old = before.getOrNull(index - (now.length - before.length))
                if (!char.isDigit() || old == char) null else turn++
            }
        }
    }
}
