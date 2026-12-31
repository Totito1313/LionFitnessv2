package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.domain.logic.IntervalRun
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.watch.PulseSoFar
import kotlinx.serialization.Serializable

/** Lo que hay que recordar de un entrenamiento para seguirlo si la app se cierra. Las horas son del reloj. */
@Serializable
data class WorkoutDraft(
    val sessionId: String,
    val routineId: String?,
    val routineName: String,
    val startTime: Long,
    val exercises: List<ActiveWorkoutExercise>,
    val durationSeconds: Long,
    val isPaused: Boolean,
    val restEndsAt: Long?,
    val restTotal: Int,
    val savedAt: Long,
    val openId: String? = null,
    val interval: IntervalRun? = null,
    val pulse: PulseSoFar = PulseSoFar()
) {
    /**
     * Cómo queda al volver a [now]. El reloj siguió corriendo con la app cerrada, así que ese rato
     * cuenta; pero si fue muy largo, lo normal es que se olvidara: vuelve en pausa y sin sumarlo.
     */
    fun resumedAt(now: Long): WorkoutDraft {
        val away = (now - savedAt).coerceAtLeast(0) / 1000
        return when {
            isPaused -> copy(restEndsAt = null, savedAt = now, interval = interval?.paused(savedAt))
            away > MAX_AWAY_SECONDS -> copy(isPaused = true, restEndsAt = null, savedAt = now, interval = interval?.paused(savedAt))
            else -> copy(durationSeconds = durationSeconds + away, restEndsAt = restEndsAt?.takeIf { it > now }, savedAt = now)
        }
    }

    companion object {
        const val MAX_AWAY_SECONDS = 90 * 60L
    }
}
