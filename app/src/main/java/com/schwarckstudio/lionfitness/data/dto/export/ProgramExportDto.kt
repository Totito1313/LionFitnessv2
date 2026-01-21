package com.schwarckstudio.lionfitness.data.dto.export

import kotlinx.serialization.Serializable
import com.schwarckstudio.lionfitness.data.model.Difficulty

@Serializable
data class ProgramExportDto(
    override val exportType: ExportType = ExportType.PROGRAM,
    override val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val description: String?,
    val difficulty: Difficulty,
    val durationWeeks: Int,
    // Full contained data
    val weeklyRoutines: List<WeeklyRoutineExportDto>, 
    // Structure
    val schedule: List<ProgramScheduleItemDto>
) : ExportDto()

@Serializable
data class ProgramScheduleItemDto(
    val weeklyRoutineId: String,
    val weekNumber: Int,
    val phaseNumber: Int,
    val phaseName: String,
    val phaseFocus: String,
    val phaseDescription: String? = null,
    val phaseCalories: Int? = null,
    val phaseDietType: String? = null,
    val phaseSupplements: String? = null
)
