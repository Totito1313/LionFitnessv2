package com.schwarckstudio.lionfitness.domain.logic

import kotlin.math.PI
import kotlin.math.sin

/** Lo que dura cada trozo del rugido, en milisegundos. */
const val ROAR_STEP = 25L
private const val STEPS = 44

/** En qué punto del rugido va más fuerte, de 0 a 1: sube deprisa y se apaga despacio. */
private const val PEAK = 0.32f

/** Cuántas veces ronca mientras dura. */
private const val GROWLS = 9

/** El rugido de un récord, en fuerza de vibración de 0 a 255 por trozo: crece, tiembla como una garganta y se va apagando. */
fun roarWave(): IntArray = IntArray(STEPS) { step ->
    val along = step / (STEPS - 1f)
    val swell = if (along < PEAK) along / PEAK else 1f - (along - PEAK) / (1f - PEAK)
    val growl = 0.72f + 0.28f * sin(along * GROWLS * 2 * PI).toFloat()
    (255 * swell * growl).toInt().coerceIn(0, 255)
}
