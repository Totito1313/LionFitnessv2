package com.schwarckstudio.lionfitness.domain.logic

/** Sin nada en reserva hace falta más; con cuatro o más, menos. */
private const val TO_THE_LIMIT = 10f
private const val EASY = 6f
private const val EXTRA = 30

/** Menos de esto no es descansar. */
private const val LEAST = 30

/** Cuántos segundos se suman o se quitan a un descanso por lo que costó la serie. 0 si no se dijo. */
fun extraRest(rpe: Float?): Int = when {
    rpe == null -> 0
    rpe >= TO_THE_LIMIT -> EXTRA
    rpe <= EASY -> -EXTRA
    else -> 0
}

/** El descanso que pedía la serie, ajustado. Uno que ya era corto no se acorta más. */
fun adaptedRest(planned: Int, rpe: Float?): Int = (planned + extraRest(rpe)).coerceAtLeast(minOf(planned, LEAST))
