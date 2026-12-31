package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.WorkoutDao
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.relation.WorkoutSessionWithSets
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepositoryImpl @Inject constructor(
    private val workoutDao: WorkoutDao
) : WorkoutRepository {

    override suspend fun saveWorkout(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>) = workoutDao.saveWorkout(session, sets)

    override suspend fun saveWorkouts(sessions: List<WorkoutSessionEntity>, sets: List<WorkoutSetEntity>, others: List<WorkoutSetEntity>) = workoutDao.saveWorkouts(sessions, sets, others)

    override suspend fun updateWorkout(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>, others: List<WorkoutSetEntity>) = workoutDao.updateWorkout(session, sets, others)

    override suspend fun keepPulse(sessionId: String, average: Int, top: Int, zones: String?, line: String?) = workoutDao.keepPulse(sessionId, average, top, zones, line)

    override suspend fun deleteSession(sessionId: String) {
        workoutDao.deleteSession(sessionId)
    }

    override fun getSessionWithSets(sessionId: String): Flow<WorkoutSessionWithSets?> {
        return workoutDao.getSessionWithSets(sessionId)
    }

    override fun getAllSessions(): Flow<List<WorkoutSessionEntity>> {
        return workoutDao.getAllSessions()
    }

    override fun getAllSessionsWithSets(): Flow<List<WorkoutSessionWithSets>> {
        return workoutDao.getAllSessionsWithSets()
    }

    override suspend fun getWorkingSets(exerciseId: String) = workoutDao.getWorkingSets(exerciseId)

    override suspend fun getLastSessionsForExercise(exerciseId: String, count: Int) = workoutDao.getLastSessionsForExercise(exerciseId, count)

    override suspend fun getLastSessionForExercise(exerciseId: String, routineId: String?): WorkoutSessionWithSets? {
        return workoutDao.getLastSessionForExercise(exerciseId, routineId)
    }
}
