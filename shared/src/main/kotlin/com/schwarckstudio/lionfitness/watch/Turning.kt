package com.schwarckstudio.lionfitness.watch

import kotlin.math.roundToInt

/**
 * Pasa el giro del bisel o de la corona a pasos enteros. En los que van por muescas ([isNotched]), cada una es un paso, ni más ni menos; en los que giran sin saltos hace falta
 * recorrer [notch], y al cambiar de sentido se empieza de nuevo.
 */
class Turning(private val isNotched: Boolean, private val notch: Float) {
    private var turned = 0f

    fun steps(by: Float): Int {
        if (by == 0f || notch <= 0f) return 0
        if (isNotched) return (by / notch).roundToInt().let { if (it != 0) it else if (by > 0) 1 else -1 }
        if (turned * by < 0) turned = 0f
        turned += by
        return (turned / notch).toInt().also { turned -= it * notch }
    }
}
