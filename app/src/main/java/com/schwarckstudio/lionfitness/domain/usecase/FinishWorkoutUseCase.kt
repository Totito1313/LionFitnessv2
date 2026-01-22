package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import javax.inject.Inject

class FinishWorkoutUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val activeWorkoutManager: ActiveWorkoutManager
) {
    suspend operator fun invoke() {
        val state = activeWorkoutManager.state.value
        if (!state.isActive || state.sessionId == null) return

        // 1. Create Session Entity
        val sessionEntity = WorkoutSessionEntity(
            id = state.sessionId,
            routineId = null, // we could store the original routine ID if we kept it in state
            name = state.routineName,
            startTime = state.startTime,
            endTime = System.currentTimeMillis(),
            durationSeconds = state.durationSeconds,
            totalCalories = state.calories,
            avgHeartRate = state.heartRate, // Should calculate real average if we had samples
            source = com.schwarckstudio.lionfitness.data.local.entity.DeviceSource.PHONE
        )

        // 2. Create Set Entities
        val setEntities = mutableListOf<WorkoutSetEntity>()
        state.exercises.forEach { exercise ->
            exercise.sets.forEach { set ->
                if (set.isCompleted && set.weight != null && set.reps != null) {
                    setEntities.add(
                        WorkoutSetEntity(
                            sessionId = state.sessionId,
                            exerciseId = exercise.exerciseId,
                            setNumber = set.setNumber,
                            type = set.type,
                            weight = set.weight,
                            reps = set.reps,
                            rpe = set.rpe,
                            completedAt = set.completedAt ?: System.currentTimeMillis(),
                            isPersonalRecord = set.isPersonalRecord
                        )
                    )
                }
            }
        }

        // 3. Save to DB
        workoutRepository.insertSession(sessionEntity)
        setEntities.forEach { 
            workoutRepository.insertSet(it)
        }

        // 4. Reset Manager
        activeWorkoutManager.finishWorkout()
    }
}
