package com.schwarckstudio.lionfitness.data.dto.export

import kotlinx.serialization.Serializable
import com.schwarckstudio.lionfitness.data.model.Difficulty

@Serializable
data class WeeklyRoutineExportDto(
    override val exportType: ExportType = ExportType.WEEKLY_ROUTINE,
    override val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val description: String?,
    val difficulty: Difficulty,
    val muscleFocus: Map<String, Float>,
    // List of routines included in this week
    // We include the FULL routine data here to make it self-contained
    val routines: List<RoutineExportDto>,
    // Mapping of which routine goes to which day/slot
    val schedule: List<WeeklyScheduleItemDto>,
    val iconKey: String? = null // Icon key for weekly routine customization
) : ExportDto()

@Serializable
data class WeeklyScheduleItemDto(
    val routineId: String, // Matches ID in routines list
    val dayOfWeek: String, // "L", "M", etc.
    val orderInDay: Int
)
