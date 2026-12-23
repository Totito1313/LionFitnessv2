package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState

/** Lo que el fondo cuenta del entrenamiento en curso. Sin entrenamiento, [isActive] es falso y lo demás está a cero. */
data class WorkoutPulse(
    val isActive: Boolean = false,
    /** Qué parte de las series está hecha, de 0 a 1. */
    val effort: Float = 0f,
    /** A qué hora del reloj acaba el descanso, y cuántos milisegundos dura entero; 0 si no se descansa. */
    val restEndsAt: Long = 0,
    val restLasts: Long = 0
) {
    val isResting: Boolean get() = restLasts > 0

    /** La parte del descanso que queda: 1 al empezar, 0 al acabar. */
    fun restLeft(now: Long): Float = if (isResting) ((restEndsAt - now) / restLasts.toFloat()).coerceIn(0f, 1f) else 0f
}

val ActiveWorkoutState.pulse: WorkoutPulse
    get() {
        if (!isActive) return WorkoutPulse()
        val all = completedSets + pendingSets
        val resting = isRestTimerRunning && restTimeTotal > 0
        return WorkoutPulse(
            isActive = true, effort = if (all == 0) 0f else completedSets / all.toFloat(),
            restEndsAt = if (resting) restEndsAt else 0, restLasts = if (resting) restTimeTotal * 1000L else 0
        )
    }

/** Lo que acaba de ocurrir, de menos a más importante. */
enum class WorkoutMoment { RestOver, SetDone, AllDone, Record }

/**
 * Mira pasar el entrenamiento y dice qué acaba de ocurrir. Al abrirlo a medias no celebra lo que ya estaba hecho, y cada récord se
 * celebra una vez: al desmarcar una serie, la marca vuelve a la anterior y no es nuevo.
 */
class WorkoutMoments {
    private var last: ActiveWorkoutState? = null
    private val celebrated = mutableSetOf<String>()

    fun next(state: ActiveWorkoutState): WorkoutMoment? {
        val before = last?.takeIf { it.isActive && state.isActive && it.sessionId == state.sessionId }
        last = state
        if (before == null) celebrated.clear()
        val fresh = state.exercises.flatMap { it.sets }.filter { it.isPersonalRecord }.map { celebrated.add(it.id) }.any { it }
        return when {
            before == null -> null
            fresh -> WorkoutMoment.Record
            state.completedSets > before.completedSets -> if (state.pendingSets == 0) WorkoutMoment.AllDone else WorkoutMoment.SetDone
            state.restsFinished > before.restsFinished -> WorkoutMoment.RestOver
            else -> null
        }
    }
}
