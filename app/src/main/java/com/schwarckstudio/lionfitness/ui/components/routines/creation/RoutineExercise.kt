package com.schwarckstudio.lionfitness.ui.components.routines.creation

import com.schwarckstudio.lionfitness.ui.components.routines.PlannedExercise
import com.schwarckstudio.lionfitness.ui.components.routines.PlannedSet
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork

/** Un ejercicio dentro de la rutina que se está creando. [id] es de la fila; [exerciseId], del catálogo. */
data class RoutineExercise(
    val id: String,
    val exerciseId: String,
    val name: String,
    val difficulty: String,
    val muscleGroup: String,
    val work: BodyWork = BodyWork(),
    val measure: Measure = Measure.WEIGHT,
    val sets: List<PlannedSet> = List(measure.usualSets) { PlannedSet(number = it + 1) },
    val gifUrl: String? = null,
    val localMediaPath: String? = null,
    val supersetId: String? = null
) {
    fun toPlanned() = PlannedExercise(name, muscleGroup, gifUrl, localMediaPath, measure, sets, work)
}
