package com.schwarckstudio.lionfitness.domain.manager

import kotlinx.coroutines.flow.Flow

interface WearableManager {
    fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long)
    fun requestHeartRateUpdates(): Flow<Int>
    fun sendCommand(action: String)
}
