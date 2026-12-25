package com.schwarckstudio.lionfitness.domain.usecase.sharing

import com.schwarckstudio.lionfitness.data.dto.export.RoutineExportDto
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.MissingExercise
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Guarda la rutina que pasó otra persona, con los ejercicios que falten. Devuelve cuál es. */
class SaveSharedRoutineUseCase @Inject constructor(private val routinesRepository: RoutinesRepository, private val exerciseRepository: ExerciseRepository, private val settings: SettingsRepository) {
    suspend operator fun invoke(dto: RoutineExportDto, newId: String = UUID.randomUUID().toString()): String {
        val entity = RoutineEntity(
            id = newId,
            name = dto.name,
            isAiCreated = false,
            isSynced = false,
            isImported = true,
            executionCount = 0,
            userNotes = dto.notes,
            description = dto.description,
            muscleGroups = dto.muscleGroups,
            equipmentUsed = dto.equipmentUsed,
            lastPerformed = null,
            difficulty = dto.difficulty,
            recordsInRoutine = emptyList(),
            weightVolume = 0.0,
            setVolume = dto.exercises.sumOf { it.sets },
            achievedRecords = emptyList(),
            caloriesBurned = 0,
            userBpm = 0,
            avgRir = 0f,
            activeDuration = 0L,
            userDuration = 0L,
            suggestedDuration = dto.estimatedDurationMs,
            iconKey = dto.iconKey,
            color = dto.color
        )
        exerciseRepository.addMissing(dto.exercises.map { MissingExercise(it.exerciseId, it.exerciseName, it.measure) }, settings.language.first())
        routinesRepository.saveRoutine(
            entity,
            dto.exercises.map {
                RoutineExerciseCrossRef(newId, it.exerciseId, it.orderIndex, it.sets, it.reps, it.supersetGroupId, it.timing)
            },
            dto.exercises.flatMap { exercise ->
                exercise.setsDetails.map { set ->
                    RoutineSetEntity(
                        routineId = newId,
                        exerciseId = exercise.exerciseId,
                        setNumber = set.setNumber,
                        type = set.type,
                        repsType = set.repsType,
                        repsMin = set.repsMin,
                        repsMax = set.repsMax,
                        targetWeight = set.targetWeight,
                        targetRpe = set.targetRpe,
                        restTimeSeconds = set.restTimeSeconds,
                        timeDuration = set.timeDuration,
                        distance = set.distance,
                        percent = set.percent
                    )
                }
            }
        )
        return newId
    }
}
