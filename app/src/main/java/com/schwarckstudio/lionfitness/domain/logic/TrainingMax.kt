package com.schwarckstudio.lionfitness.domain.logic

/**
 * El máximo con el que se echan las cuentas de un plan por porcentajes. No es el de verdad, sino un poco menos: así las semanas duras siguen saliendo. Es lo que
 * usa el 5/3/1 y casi todos los que vinieron después.
 */
const val TRAINING_SHARE = 0.9

/** El que dijo la persona o, si no, nueve décimas de su mejor máximo estimado. Null si aún no se sabe nada. */
fun trainingMax(own: Double?, estimated: Double?): Double? = own?.takeIf { it > 0 } ?: estimated?.takeIf { it > 0 }?.times(TRAINING_SHARE)

/** Lo que pesa esa parte del máximo, en algo que se pueda cargar de [step] en [step]. Null si no hay máximo. */
fun percentLoad(percent: Int, max: Double?, step: Double): Double? = max?.let { loadable(it * percent / 100, step).coerceAtLeast(step) }

/** Cuánto sube el máximo de entrenamiento tras un ciclo en que salió todo: más en pierna que en torso, porque da para más. */
fun nextTrainingMax(max: Double, isLower: Boolean, step: Double): Double = loadable(max + (if (isLower) 2 else 1) * step, step / 2)
