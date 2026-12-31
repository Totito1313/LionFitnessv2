package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.domain.logic.IntervalRun
import com.schwarckstudio.lionfitness.domain.logic.NextSet
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.LiveWorkoutStats
import com.schwarckstudio.lionfitness.watch.PulseSoFar
import com.schwarckstudio.lionfitness.watch.PulseZone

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

    /** El trabajo por tiempo en marcha, si hay uno, y los segundos que lleva: negativos mientras se prepara. */
    val interval: IntervalRun? = null,
    val intervalSeconds: Int = 0,
    /** Sube en uno cada vez que ese reloj cambia de trozo: a trabajar, a parar o a la vuelta siguiente. */
    val intervalCues: Int = 0,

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
    
    /** El pulso que va mandando el reloj, y el máximo de la persona, para su zona. */
    val heart: PulseSoFar = PulseSoFar(),
    val topPulse: Int = PulseZone.UsualTop,
    /** El reloj ha medido algo de este entreno. */
    val isWatchConnected: Boolean = false
) {
    /** A qué hora se acaba el trabajo por tiempo que está corriendo; null si no hay o está en pausa. */
    val intervalEndsAt: Long? get() = interval?.takeIf { it.pausedAt == null }?.let { run -> exercises.find { it.exerciseId == run.leaderId }?.interval?.let { run.startedAt + it.totalSeconds * 1000L } }

    val completedSets: Int get() = exercises.sumOf { it.completedSets }
    val pendingSets: Int get() = exercises.sumOf { it.sets.size - it.completedSets }

    /** La serie que toca: es la misma en la pantalla, en el descanso y en la notificación. */
    val next: NextSet? get() = WorkoutOrder.next(exercises, openId)
}
