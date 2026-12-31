package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Update
import androidx.room.*
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.relation.WorkoutSessionWithSets
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    /** Todo o nada: un entrenamiento sin sus series, o a medias, es peor que ninguno. */
    @Transaction
    suspend fun saveWorkout(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>) {
        insertSession(session)
        insertSets(sets)
    }

    /** Un historial que llega de golpe: entra entero o no entra. [others], las series de aquí que dejan de ser récord con él. */
    @Transaction
    suspend fun saveWorkouts(sessions: List<WorkoutSessionEntity>, sets: List<WorkoutSetEntity>, others: List<WorkoutSetEntity>) {
        sessions.forEach { insertSession(it) }
        insertSets(sets)
        updateSets(others)
    }

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("UPDATE workout_sessions SET avgHeartRate = :average, maxHeartRate = :top, pulseZones = :zones, pulseLine = COALESCE(:line, pulseLine) WHERE id = :id")
    suspend fun keepPulse(id: String, average: Int, top: Int, zones: String?, line: String?)

    @Update
    suspend fun updateSets(sets: List<WorkoutSetEntity>)

    @Query("DELETE FROM workout_sets WHERE sessionId = :sessionId")
    suspend fun deleteSets(sessionId: String)

    /** Corrige un entrenamiento guardado: sus series pasan a ser [sets], y las de otros días que dejan de ser récord, o empiezan a serlo, son [others]. */
    @Transaction
    suspend fun updateWorkout(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>, others: List<WorkoutSetEntity>) {
        updateSession(session)
        deleteSets(session.id)
        insertSets(sets)
        updateSets(others)
    }

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    fun getSessionWithSets(sessionId: String): Flow<WorkoutSessionWithSets?>

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
    fun getAllSessionsWithSets(): Flow<List<WorkoutSessionWithSets>>

    @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    /** Todas las series que cuentan de un ejercicio: con ellas se decide qué es un récord. */
    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId AND type != 'WARMUP'")
    suspend fun getWorkingSets(exerciseId: String): List<WorkoutSetEntity>

    /** Los [count] últimos entrenamientos con ese ejercicio, del más reciente al más antiguo. */
    @Transaction
    @Query("""
        SELECT * FROM workout_sessions
        WHERE endTime IS NOT NULL AND id IN (SELECT sessionId FROM workout_sets WHERE exerciseId = :exerciseId)
        ORDER BY startTime DESC LIMIT :count
    """)
    suspend fun getLastSessionsForExercise(exerciseId: String, count: Int): List<WorkoutSessionWithSets>

    /** El último entrenamiento con ese ejercicio; con [routineId], solo entre los de esa rutina. */
    @Transaction
    @Query("""
        SELECT * FROM workout_sessions 
        WHERE id IN (
            SELECT sessionId FROM workout_sets WHERE exerciseId = :exerciseId
        ) AND endTime IS NOT NULL AND (:routineId IS NULL OR routineId = :routineId)
        ORDER BY endTime DESC
        LIMIT 1
    """)
    suspend fun getLastSessionForExercise(exerciseId: String, routineId: String? = null): WorkoutSessionWithSets?
}
