package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import javax.inject.Inject

/** Al terminar un entreno: lo apunta en el plan y el programa que se siguen, si la rutina es suya. */
class CompleteRoutineInPlanUseCase @Inject constructor(private val routinesRepository: RoutinesRepository) {
    suspend operator fun invoke(workoutSessionId: String, routineId: String) = routinesRepository.recordInPlan(routineId, workoutSessionId)
}
