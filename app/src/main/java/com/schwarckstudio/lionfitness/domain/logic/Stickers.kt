package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState

/** Lo que se graba en la pegatina de una máquina. */
const val EXERCISE_LINK = "lionfitness://exercise/"

/** El ejercicio de una pegatina leída; null si lo que trae es de otra cosa. */
fun exerciseOf(link: String?): String? = link?.takeIf { it.startsWith(EXERCISE_LINK) }?.removePrefix(EXERCISE_LINK)?.trim('/')?.takeIf { it.isNotEmpty() && it.length <= LONGEST_ID }

/** Qué se hace al acercar el teléfono a una máquina. [Ask]: no se está entrenando, y empezar solo por pasar cerca sería demasiado. */
enum class StickerStep { Open, Add, Ask }

fun stickerStep(workout: ActiveWorkoutState, exerciseId: String): StickerStep = when {
    !workout.isActive -> StickerStep.Ask
    workout.exercises.any { it.exerciseId == exerciseId } -> StickerStep.Open
    else -> StickerStep.Add
}

/**
 * Si una etiqueta se puede reconocer por su número. Los teléfonos y muchas tarjetas dan uno distinto cada vez, que empieza por 08: enlazarlos no serviría de nada.
 */
fun isSteadyTag(uid: ByteArray): Boolean = uid.size > 4 || uid.size == 4 && uid[0] != 0x08.toByte()

private const val LONGEST_ID = 120
