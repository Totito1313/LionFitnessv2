package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import javax.inject.Inject

class FinishWorkoutUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val activeWorkoutManager: ActiveWorkoutManager,
    private val routinesRepository: RoutinesRepository,
    private val completeRoutineInPlanUseCase: CompleteRoutineInPlanUseCase
) {
    suspend operator fun invoke() {
        val state = activeWorkoutManager.state.value
        if (!state.isActive || state.sessionId == null) return

        // 1. Create Session Entity
        val sessionEntity = WorkoutSessionEntity(
            id = state.sessionId,
            routineId = state.routineId,
            name = state.routineName,
            startTime = state.startTime,
            endTime = System.currentTimeMillis(),
            durationSeconds = state.liveStats.durationSeconds,
            totalCalories = state.liveStats.calories,
            totalVolumeKg = state.liveStats.totalVolumeKg,
            avgHeartRate = state.liveStats.heartRate, // Should calculate real average if we had samples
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
                            timeDuration = set.seconds,
                            distance = set.meters,
                            completedAt = set.completedAt ?: System.currentTimeMillis(),
                            isPersonalRecord = set.isPersonalRecord
                        )
                    )
                }
            }
        }

        // 3. Save to DB
        workoutRepository.saveWorkout(sessionEntity, setEntities)

        // 4. Update plan progress if routine belongs to an active plan
        if (state.routineId != null) {
            val activeExecution = routinesRepository.findActiveExecutionForRoutine(state.routineId)
            if (activeExecution != null) {
                completeRoutineInPlanUseCase(
                    workoutSessionId = state.sessionId,
                    routineId = state.routineId,
                    weeklyExecutionId = activeExecution.weeklyExecutionId,
                    programExecutionId = activeExecution.programExecutionId
                )
            }
        }

        // 5. Reset Manager
        activeWorkoutManager.finishWorkout()
    }
}
