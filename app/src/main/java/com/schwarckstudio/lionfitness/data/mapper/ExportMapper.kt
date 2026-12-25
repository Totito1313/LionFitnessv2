package com.schwarckstudio.lionfitness.data.mapper

import com.schwarckstudio.lionfitness.data.dto.export.*
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef

object ExportMapper {

    fun mapToExportDto(
        routine: RoutineWithExercises,
        details: List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails>,
        setsDetails: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>
    ): RoutineExportDto {
        return RoutineExportDto(
            id = routine.routine.id,
            name = routine.routine.name,
            description = routine.routine.description,
            muscleGroups = routine.routine.muscleGroups,
            equipmentUsed = routine.routine.equipmentUsed,
            difficulty = routine.routine.difficulty,
            exercises = details.sortedBy { it.orderIndex }.map { detail ->
                RoutineExerciseExportDto(
                    exerciseId = detail.exercise.id,
                    exerciseName = detail.exercise.name,
                    orderIndex = detail.orderIndex,
                    sets = detail.sets,
                    reps = detail.reps,
                    supersetGroupId = detail.supersetGroupId,
                    measure = detail.exercise.howMeasured,
                    timing = detail.timing,
                    setsDetails = setsDetails
                        .filter { it.exerciseId == detail.exercise.id }
                        .sortedBy { it.setNumber }
                        .map { setEntity ->
                            RoutineSetExportDto(
                                setNumber = setEntity.setNumber,
                                type = setEntity.type,
                                repsType = setEntity.repsType,
                                repsMin = setEntity.repsMin,
                                repsMax = setEntity.repsMax,
                                targetWeight = setEntity.targetWeight,
                                restTimeSeconds = setEntity.restTimeSeconds,
                                targetRpe = setEntity.targetRpe,
                                timeDuration = setEntity.timeDuration,
                                distance = setEntity.distance,
                                percent = setEntity.percent
                            )
                        }
                )
            },
            estimatedDurationMs = routine.routine.suggestedDuration,
            notes = "", // We typically don't share user private notes
            iconKey = routine.routine.iconKey,
            color = routine.routine.color
        )
    }

    fun mapToExportDto(
        weeklyRoutine: WeeklyRoutineWithRoutines,
        crossRefs: List<WeeklyRoutineRoutineCrossRef>,
        routineDetailsMap: Map<String, List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails>>,
        routineSetsMap: Map<String, List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>>
    ): WeeklyRoutineExportDto {
        
        val uniqueRoutines = weeklyRoutine.routines.distinctBy { it.id }.map { routine ->
            val details = routineDetailsMap[routine.id] ?: emptyList()
            // Reuse the existing single routine mapper
            mapToExportDto(
                com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises(routine, emptyList()),
                details,
                routineSetsMap[routine.id] ?: emptyList()
            )
        }
        
        val schedule = crossRefs.map { ref ->
            WeeklyScheduleItemDto(
                routineId = ref.routineId,
                dayOfWeek = ref.dayOfWeek,
                orderInDay = ref.orderInDay
            )
        }

        return WeeklyRoutineExportDto(
            id = weeklyRoutine.weeklyRoutine.id,
            name = weeklyRoutine.weeklyRoutine.name,
            description = weeklyRoutine.weeklyRoutine.description,
            difficulty = weeklyRoutine.weeklyRoutine.difficulty,
            muscleFocus = weeklyRoutine.weeklyRoutine.muscleFocusStats,
            routines = uniqueRoutines, 
            schedule = schedule,
            iconKey = weeklyRoutine.weeklyRoutine.iconKey
        )
    }

    fun mapToExportDto(
        program: ProgramWithWeeklyRoutines,
        weeklyRoutinesData: List<WeeklyRoutineExportDto>, // Already mapped weekly routines
        crossRefs: List<ProgramWeeklyRoutineCrossRef>
    ): ProgramExportDto {
        
        val schedule = crossRefs.map { ref ->
            ProgramScheduleItemDto(
                weeklyRoutineId = ref.weeklyRoutineId,
                weekNumber = ref.weekNumber,
                phaseNumber = ref.phaseNumber,
                phaseName = ref.phaseName,
                phaseFocus = ref.phaseFocus,
                phaseDescription = ref.phaseDescription,
                phaseCalories = ref.phaseCalories,
                phaseDietType = ref.phaseDietType,
                phaseSupplements = ref.phaseSupplements
            )
        }

        return ProgramExportDto(
            id = program.program.id,
            name = program.program.name,
            description = program.program.description,
            difficulty = program.program.difficulty,
            durationWeeks = (program.program.endDate - program.program.startDate).toInt(), // Approximation or just rely on schedule max week
            weeklyRoutines = weeklyRoutinesData,
            schedule = schedule,
            iconKey = program.program.iconKey
        )
    }
}
