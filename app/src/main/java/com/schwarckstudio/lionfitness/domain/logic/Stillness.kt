package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.sqrt

/** Lo que tiene que cambiar la aceleración para que sea un movimiento: más que el ruido del sensor y menos que levantar el teléfono. */
private const val A_MOVE = 0.55f

/**
 * Sabe si el teléfono lleva un rato sin moverse, como cuando se deja en el banco. Se le van dando las lecturas del acelerómetro. Compara
 * con la última postura, no con la lectura anterior: levantarlo muy despacio también cuenta.
 */
class Stillness(private val quietMillis: Long = 3_500) {
    private var posture: FloatArray? = null
    private var since = 0L

    fun next(x: Float, y: Float, z: Float, now: Long): Boolean {
        val before = posture
        if (before == null || distance(before, x, y, z) > A_MOVE) {
            posture = floatArrayOf(x, y, z)
            since = now
        }
        return now - since >= quietMillis
    }

    private fun distance(from: FloatArray, x: Float, y: Float, z: Float): Float = sqrt((from[0] - x) * (from[0] - x) + (from[1] - y) * (from[1] - y) + (from[2] - z) * (from[2] - z))
}
