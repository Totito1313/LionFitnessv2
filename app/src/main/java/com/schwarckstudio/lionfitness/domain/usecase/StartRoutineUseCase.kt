package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.mapper.howMeasured

class StartRoutineUseCase @Inject constructor(
    private val routinesRepository: RoutinesRepository,
    private val activeWorkoutManager: ActiveWorkoutManager
) {
    /** Returns false if the routine no longer exists. */
    suspend operator fun invoke(routineId: String?): Boolean {
        if (routineId == null) {
            // Free Workout
            activeWorkoutManager.startWorkout(inLanguage("Entreno libre", "Free workout"), emptyList<ActiveWorkoutExercise>())
            return true
        }

        // 1. Get Routine Details (Name, etc.)
        val routineWithExercises = routinesRepository.getRoutineWithExercises(routineId).firstOrNull() ?: return false
        val routineName = routineWithExercises.routine.name

        // 2. Get Exercises with Legacy Sets/Reps info (Order, Sets count, Reps string)
        val exerciseDetails = routinesRepository.getRoutineExercisesDetails(routineId).firstOrNull() ?: emptyList()
        
        // 3. Get Detailed Sets (if any)
        val detailedSets = routinesRepository.getRoutineSets(routineId).firstOrNull() ?: emptyList()

        // 4. Map to ActiveWorkoutExercise
        val activeExercises = exerciseDetails.map { detail ->
            val exerciseId = detail.exercise.id
            
            // Try to find detailed sets first
            val specificSets = detailedSets.filter { it.exerciseId == exerciseId }.sortedBy { it.setNumber }
            
            val activeSets = if (specificSets.isNotEmpty()) {
                // Use detailed sets
                specificSets.map { routineSet ->
                    ActiveWorkoutSet(
                        exerciseId = exerciseId,
                        setNumber = routineSet.setNumber,
                        type = routineSet.type,
                        weight = null,
                        reps = null,
                        targetWeight = routineSet.targetWeight,
                        targetReps = when {
                            routineSet.repsType == RepsTargetType.RANGE -> "${routineSet.repsMin}-${routineSet.repsMax ?: "?"}"
                            routineSet.repsMin > 0 -> routineSet.repsMin.toString()
                            else -> null
                        },
                        targetSeconds = routineSet.timeDuration,
                        targetMeters = routineSet.distance,
                        restSeconds = routineSet.restTimeSeconds
                    )
                }
            } else {
                // Fallback to legacy sets
                val setsCount = detail.sets
                val targetReps = detail.reps
                
                (1..setsCount).map { setNum ->
                    ActiveWorkoutSet(
                        exerciseId = exerciseId,
                        setNumber = setNum,
                        type = com.schwarckstudio.lionfitness.data.local.model.SetType.NORMAL,
                        weight = null,
                        reps = null,
                        targetWeight = null, // Legacy doesn't store target weight per set usually
                        targetReps = targetReps.takeIf { it != "0" }
                    )
                }
            }

            ActiveWorkoutExercise(
                exerciseId = detail.exercise.id,
                exerciseName = detail.exercise.name,
                exerciseImageUrl = detail.exercise.gifUrl,
                localMediaPath = detail.exercise.localMediaPath,
                target = detail.exercise.target,
                parts = detail.exercise.parts,
                measure = detail.exercise.howMeasured,
                equipment = detail.exercise.equipment,
                sets = activeSets,
                supersetId = detail.supersetGroupId,
                note = detail.exercise.userNotes
            )
        }

        activeWorkoutManager.startWorkout(routineName, activeExercises, routineId)
        return true
    }
}
