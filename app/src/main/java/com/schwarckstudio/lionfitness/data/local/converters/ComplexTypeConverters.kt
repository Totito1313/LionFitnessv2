package com.schwarckstudio.lionfitness.data.local.converters

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ComplexTypeConverters {
    private val json = Json { ignoreUnknownKeys = true }

    // Map<String, List<String>> for Weekly Schedule (Day -> List<RoutineID>)
    @TypeConverter
    fun fromStringListMap(value: String): Map<String, List<String>> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    @TypeConverter
    fun toStringListMap(map: Map<String, List<String>>): String {
        return json.encodeToString(map)
    }

    // Map<String, Float> for Muscle Focus Stats / Radar
    @TypeConverter
    fun fromFloatMap(value: String): Map<String, Float> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    @TypeConverter
    fun toFloatMap(map: Map<String, Float>): String {
        return json.encodeToString(map)
    }

    // Map<String, Int> for Calories / BPM per day/week
    @TypeConverter
    fun fromIntMap(value: String): Map<String, Int> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    @TypeConverter
    fun toIntMap(map: Map<String, Int>): String {
        return json.encodeToString(map)
    }
}
