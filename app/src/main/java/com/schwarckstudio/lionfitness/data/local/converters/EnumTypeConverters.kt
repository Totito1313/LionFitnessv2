package com.schwarckstudio.lionfitness.data.local.converters

import androidx.room.TypeConverter
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup

class EnumTypeConverters {

    // Difficulty
    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty): Int {
        return difficulty.value
    }

    @TypeConverter
    fun toDifficulty(value: Int): Difficulty {
        return Difficulty.fromValue(value)
    }

    // MuscleGroup
    @TypeConverter
    fun fromMuscleGroup(muscleGroup: MuscleGroup): String {
        return muscleGroup.id
    }

    @TypeConverter
    fun toMuscleGroup(value: String): MuscleGroup {
        return MuscleGroup.fromId(value)
    }

    // List<MuscleGroup> (stored as comma-separated string)
    @TypeConverter
    fun fromMuscleGroupList(muscleGroups: List<MuscleGroup>): String {
        return muscleGroups.joinToString(",") { it.id }
    }

    @TypeConverter
    fun toMuscleGroupList(value: String): List<MuscleGroup> {
        if (value.isBlank()) return emptyList()
        return value.split(",").map { MuscleGroup.fromId(it) }
    }
}
