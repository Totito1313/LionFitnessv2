package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.Exercise

/** Una rutina propuesta, por la app o por una IA, antes de guardarla. */
data class RoutineDraft(val name: String, val exercises: List<DraftExercise>, val note: String = "") {
    val sets: Int get() = exercises.sumOf { it.sets }

    /** Lo que suele llevar: el descanso de cada serie y lo que se tarda en hacerla. */
    val minutes: Int get() = (exercises.sumOf { it.sets * (it.restSeconds + (it.seconds ?: WORK_SECONDS)) } / 60).coerceAtLeast(1)

    private companion object {
        const val WORK_SECONDS = 45
    }
}

data class DraftExercise(
    val exercise: Exercise,
    val sets: Int,
    /** Null si se mide en tiempo o en distancia. */
    val reps: IntRange?,
    val kilos: Double? = null,
    val rpe: Float? = null,
    val restSeconds: Int = USUAL_REST,
    val seconds: Int? = null,
    val meters: Double? = null,
    /** Por qué está en la rutina. */
    val why: String = ""
) {
    /** «8-12» o «8»; «0» si no se cuentan. */
    val repsText: String get() = if (reps == null) "0" else if (reps.last > reps.first) "${reps.first}-${reps.last}" else "${reps.first}"

    companion object {
        const val USUAL_REST = 90
        const val MOST_SETS = 12
        const val MOST_REPS_ASKED = 100

        /** Lo que se le pide a un ejercicio cuando nadie ha dicho nada. */
        fun usualReps(measure: Measure): IntRange? = if (measure.hasReps) 8..12 else null
    }
}
