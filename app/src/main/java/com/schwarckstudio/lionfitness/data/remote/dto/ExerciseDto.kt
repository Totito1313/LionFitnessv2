package com.schwarckstudio.lionfitness.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseDto(
    val id: String,
    val name: String?,
    val bodyPart: String?,
    val equipment: String?,
    val target: String?,
    val gifUrl: String?,
    val secondaryMuscles: List<String>?,
    val instructions: List<String>?,
    val category: String?,
    val description: String?,
    val difficulty: String?
)
