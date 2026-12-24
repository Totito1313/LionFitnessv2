package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.domain.logic.NextSet
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.LiveWorkoutStats

/**
 * Represents the state of the current active workout.
 */
data class ActiveWorkoutState(
    val isActive: Boolean = false,
    val sessionId: String? = null,
    val routineId: String? = null,
    val routineName: String = "",
    val startTime: Long = 0,
    // Live Stats
    val liveStats: LiveWorkoutStats = LiveWorkoutStats(),
    val exercises: List<ActiveWorkoutExercise> = emptyList(),
    /** El ejercicio que se eligió fuera de orden (la máquina estaba ocupada). Null: el que toca. Al hacerle una serie se vuelve al orden. */
    val openId: String? = null,

    // Timer State
    val isRestTimerRunning: Boolean = false,
    val restTimeRemaining: Int = 0,
    /** Duración completa del descanso en curso, para dibujar su avance. */
    val restTimeTotal: Int = 0,
    /** La hora del reloj a la que termina el descanso en curso. */
    val restEndsAt: Long = 0,
    /** Sube en uno cada vez que un descanso llega a cero por sí solo (no cuando se salta). */
    val restsFinished: Int = 0,
    
    // Status
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    /** Quedó a medias al cerrarse la app y se recuperó. */
    val wasRestored: Boolean = false,
    
    // WearOS Connection
    val isWatchConnected: Boolean = false
) {
    val completedSets: Int get() = exercises.sumOf { it.completedSets }
    val pendingSets: Int get() = exercises.sumOf { it.sets.size - it.completedSets }

    /** La serie que toca: es la misma en la pantalla, en el descanso y en la notificación. */
    val next: NextSet? get() = WorkoutOrder.next(exercises, openId)
}
