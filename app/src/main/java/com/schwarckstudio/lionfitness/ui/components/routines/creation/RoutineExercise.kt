package com.schwarckstudio.lionfitness.ui.components.routines.creation

import com.schwarckstudio.lionfitness.ui.components.routines.PlannedExercise
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedSet

/** Un ejercicio dentro de la rutina que se está creando. [id] es de la fila; [exerciseId], del catálogo. */
data class RoutineExercise(
    val id: String,
    val exerciseId: String,
    val name: String,
    val difficulty: String,
    val muscleGroup: String,
    val secondaryMuscles: List<String> = emptyList(),
    val sets: List<PlannedSet> = List(3) { PlannedSet(number = it + 1) },
    val gifUrl: String? = null,
    val localMediaPath: String? = null,
    val supersetId: String? = null
) {
    fun toPlanned() = PlannedExercise(name, muscleGroup, gifUrl, localMediaPath, sets)
}
