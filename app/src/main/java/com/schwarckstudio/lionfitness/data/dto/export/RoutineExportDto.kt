package com.schwarckstudio.lionfitness.data.dto.export

import kotlinx.serialization.Serializable
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup

@Serializable
data class RoutineExportDto(
    override val exportType: ExportType = ExportType.ROUTINE,
    override val schemaVersion: Int = 1,
    val id: String, // Original ID, might be regenerated on import
    val name: String,
    val description: String?,
    val muscleGroups: List<MuscleGroup>,
    val equipmentUsed: List<String>,
    val difficulty: Difficulty,
    val exercises: List<RoutineExerciseExportDto>,
    val estimatedDurationMs: Long,
    val notes: String,
    val iconKey: String? = null // Icon key for routine customization
) : ExportDto()

@Serializable
data class RoutineExerciseExportDto(
    val exerciseId: String, // External ID (Catalog)
    val exerciseName: String, // Fallback name
    val orderIndex: Int,
    val sets: Int,
    val reps: String,
    val restTimeSeconds: Int? = null
)
