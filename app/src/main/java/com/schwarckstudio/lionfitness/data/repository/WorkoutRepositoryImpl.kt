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

    override suspend fun insertSession(session: WorkoutSessionEntity) {
        workoutDao.insertSession(session)
    }

    override suspend fun insertSet(set: WorkoutSetEntity) {
        workoutDao.insertSet(set)
    }

    override suspend fun updateSession(session: WorkoutSessionEntity) {
        workoutDao.updateSession(session)
    }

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

    override suspend fun getMaxWeight(exerciseId: String): Double? {
        return workoutDao.getMaxWeight(exerciseId)
    }

    override suspend fun getLastSessionForExercise(exerciseId: String): WorkoutSessionWithSets? {
        return workoutDao.getLastSessionForExercise(exerciseId)
    }
}
