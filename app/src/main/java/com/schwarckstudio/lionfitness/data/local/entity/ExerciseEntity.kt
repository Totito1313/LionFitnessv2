package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter
import com.schwarckstudio.lionfitness.data.model.Measure

@Entity(tableName = "exercises")
@TypeConverters(StringListConverter::class)
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bodyPart: String,
    val equipment: String,
    val target: String,
    val gifUrl: String?,
    val secondaryMuscles: List<String>,
    val instructions: List<String>,
    val category: String,
    val description: String?,
    val difficulty: String,
    val language: String, // "en" or "es"
    val isCustom: Boolean = false,
    val userId: String? = null,
    val localMediaPath: String? = null,
    @androidx.room.ColumnInfo(name = "user_notes") val userNotes: String? = null,
    /** En qué se miden sus series. Null en el catálogo del servidor: se deduce con [Measure.of]. */
    val measure: Measure? = null,
    /** Qué partes de cada músculo trabaja, como lo escribe [com.schwarckstudio.lionfitness.domain.logic.writeParts]. Null si no se sabe. */
    val parts: String? = null
)
