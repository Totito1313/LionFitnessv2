package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.min

/** Lo que ocupa el relleno de un botón que se mantiene pulsado. */
data class HoldFill(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

/**
 * El relleno nace en el dedo ([x], [y]) y va hacia los dos lados de un botón de [width] × [height], a la velocidad que haga falta
 * para tocar los dos a la vez cuando [progress] llega a 1. Mientras es más estrecho que el botón, es un círculo.
 */
fun holdFill(x: Float, y: Float, width: Float, height: Float, progress: Float): HoldFill {
    val p = progress.coerceIn(0f, 1f)
    val from = x.coerceIn(0f, width)
    val left = from * (1f - p)
    val right = from + (width - from) * p
    val tall = min(height, right - left)
    // Donde está el dedo al empezar, y centrado cuando ya llena el alto
    val middle = y.coerceIn(tall / 2, height - tall / 2)
    return HoldFill(left, middle - tall / 2, right, middle + tall / 2)
}

/** Cuántas vibraciones van con [progress]: cada vez más seguidas, hasta [total]. */
fun holdTicks(progress: Float, total: Int): Int = (progress.coerceIn(0f, 1f).let { it * it * (3f - it) / 2f } * total).toInt()
