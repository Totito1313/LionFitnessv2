package com.schwarckstudio.lionfitness.data.local.converters


import androidx.room.TypeConverter
import com.schwarckstudio.lionfitness.data.local.entity.DeviceSource
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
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

    // SetType
    @TypeConverter
    fun fromSetType(type: SetType): String {
        return type.name
    }

    @TypeConverter
    fun toSetType(value: String): SetType {
        return try {
            SetType.valueOf(value)
        } catch (e: Exception) {
            SetType.NORMAL
        }
    }

    // RepsTargetType
    @TypeConverter
    fun fromRepsTargetType(type: RepsTargetType): String {
        return type.name
    }

    @TypeConverter
    fun toRepsTargetType(value: String): RepsTargetType {
        return try {
            RepsTargetType.valueOf(value)
        } catch (e: Exception) {
            RepsTargetType.FIXED
        }
    }
    
    // DeviceSource
    @TypeConverter
    fun fromDeviceSource(source: DeviceSource): String {
        return source.name
    }

    @TypeConverter
    fun toDeviceSource(value: String): DeviceSource {
        return try {
            DeviceSource.valueOf(value)
        } catch (e: Exception) {
            DeviceSource.PHONE
        }
    }

}
