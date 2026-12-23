package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.DraftExercise
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import java.util.UUID
import javax.inject.Inject

/** Guarda una rutina propuesta como una más, que se edita y se entrena igual que las otras. [byAi], si la hizo una IA: la que hace la app con sus reglas no lo es. Devuelve cuál es. */
class SaveRoutineDraftUseCase @Inject constructor(private val routines: RoutinesRepository) {
    suspend operator fun invoke(draft: RoutineDraft, byAi: Boolean): String {
        val id = UUID.randomUUID().toString()
        routines.saveRoutine(
            draft.entity(id, byAi),
            draft.exercises.mapIndexed { order, exercise -> RoutineExerciseCrossRef(id, exercise.exercise.id, order, exercise.sets, exercise.repsText) },
            draft.exercises.flatMap { exercise -> (1..exercise.sets).map { exercise.set(id, it) } }
        )
        return id
    }

    private fun RoutineDraft.entity(id: String, byAi: Boolean) = RoutineEntity(
        id = id, name = name.trim(), isAiCreated = byAi, isSynced = false, executionCount = 0,
        // Los porqués no se pierden al guardarla: quedan en sus notas
        userNotes = (listOf(note) + exercises.filter { it.why.isNotBlank() }.map { "${it.exercise.name}: ${it.why}" }).filter { it.isNotBlank() }.joinToString("\n"),
        description = exercises.take(3).joinToString(", ") { it.exercise.name } + if (exercises.size > 3) "..." else "",
        muscleGroups = exercises.map { MuscleGroup.parse(it.exercise.target) }.distinct(), equipmentUsed = exercises.map { it.exercise.equipment }.distinct(),
        lastPerformed = null, difficulty = Difficulty.INTERMEDIATE, recordsInRoutine = emptyList(), weightVolume = 0.0, setVolume = sets, achievedRecords = emptyList(),
        caloriesBurned = 0, userBpm = 0, avgRir = 0f, activeDuration = 0, userDuration = 0, suggestedDuration = minutes * 60_000L
    )

    private fun DraftExercise.set(routine: String, number: Int) = RoutineSetEntity(
        routineId = routine, exerciseId = exercise.id, setNumber = number,
        repsType = if (reps != null && reps.last > reps.first) RepsTargetType.RANGE else RepsTargetType.FIXED,
        repsMin = reps?.first ?: 0, repsMax = reps?.last?.takeIf { it > reps.first }, targetWeight = kilos, targetRpe = rpe, restTimeSeconds = restSeconds,
        timeDuration = seconds, distance = meters
    )
}
