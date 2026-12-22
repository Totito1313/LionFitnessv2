package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.model.Measure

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
    val measure: Measure = Measure.WEIGHT
)
