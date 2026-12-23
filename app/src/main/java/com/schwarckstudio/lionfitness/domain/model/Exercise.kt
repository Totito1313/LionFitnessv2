package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.bodyWork

data class Exercise(
    val id: String,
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
    val language: String,
    val isCustom: Boolean = false,
    val userNotes: String? = null,
    val localMediaPath: String? = null,
    val measure: Measure = Measure.WEIGHT,
    /** Qué partes de cada músculo trabaja; null si no se sabe. */
    val parts: String? = null
) {
    /** Lo que trabaja en una serie. */
    val work: BodyWork get() = bodyWork(target, bodyPart, secondaryMuscles, parts)
}
