package com.schwarckstudio.lionfitness.domain.logic

/**
 * Salir deslizando de una pantalla que tiene dentro algo que también se desliza pide hacerlo dos veces: la primera se
 * queda en un tirón que avisa, y la segunda, si llega mientras dura el aviso, sale. Solo cuenta como primera la que tira
 * al menos [enough] y no venía de mover lo de dentro: llegar al tope de un tirón no es querer salir.
 */
class SwipeTwice(private val enough: Float) {
    /** Lo que se ha tirado en el gesto de ahora sin salir. */
    var pull = 0f
        private set

    /** El siguiente deslizamiento sale. */
    var isArmed = false
        private set
    private var movedInside = false
    private var leaving = false

    /** Un trozo del gesto: [inside] es lo que movió dentro y [left] lo que sobra hacia la salida. Devuelve lo que no deja pasar. */
    fun drag(inside: Float, left: Float): Float {
        if (inside != 0f) movedInside = true
        if (left <= 0f || leaving) return 0f
        if (pull == 0f && !movedInside && isArmed) {
            leaving = true
            return 0f
        }
        pull += left
        return left
    }

    /** Se levantó el dedo. Devuelve si con este gesto queda avisado. Bajar por la lista entre un tirón y otro no gasta el aviso. */
    fun release(): Boolean {
        val warned = !leaving && !movedInside && pull >= enough
        if (warned) isArmed = true else if (leaving) isArmed = false
        pull = 0f
        movedInside = false
        leaving = false
        return warned
    }

    /** Pasó el tiempo del aviso. Un gesto que ya estaba saliendo sigue. */
    fun forget() {
        isArmed = false
    }
}
