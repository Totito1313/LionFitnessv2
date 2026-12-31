package com.schwarckstudio.lionfitness.domain.manager

import kotlinx.coroutines.flow.Flow

interface WearableManager {
    /** Mira si hay un reloj con la app al alcance, y se acuerda si alguna vez lo hubo. */
    fun look()
    fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long)
    fun requestHeartRateUpdates(): Flow<Int>
    fun sendCommand(action: String)
}
