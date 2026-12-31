package com.schwarckstudio.lionfitness.domain.repository

import com.schwarckstudio.lionfitness.data.local.relation.WorkoutSessionWithSets
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    /** La sesión con todas sus series, en una sola transacción. */
    suspend fun saveWorkout(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>)
    /** Corrige un entreno guardado. [others]: las series de otros días que cambian con ello, por los récords. */
    /** Un historial que llega de golpe, entero o nada. [others], las series de aquí que dejan de ser récord. */
    suspend fun saveWorkouts(sessions: List<WorkoutSessionEntity>, sets: List<WorkoutSetEntity>, others: List<WorkoutSetEntity>)
    suspend fun updateWorkout(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>, others: List<WorkoutSetEntity>)
    /** El pulso de un entreno ya guardado, medido por el reloj. */
    suspend fun keepPulse(sessionId: String, average: Int, top: Int, zones: String?, line: String?)
    suspend fun deleteSession(sessionId: String)
    
    fun getSessionWithSets(sessionId: String): Flow<WorkoutSessionWithSets?>
    fun getAllSessionsWithSets(): Flow<List<WorkoutSessionWithSets>>
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>
    
    suspend fun getWorkingSets(exerciseId: String): List<WorkoutSetEntity>
    suspend fun getLastSessionsForExercise(exerciseId: String, count: Int): List<WorkoutSessionWithSets>
    suspend fun getLastSessionForExercise(exerciseId: String, routineId: String? = null): WorkoutSessionWithSets?
}
