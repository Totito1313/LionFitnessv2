package com.schwarckstudio.lionfitness.ui.navigation

import com.schwarckstudio.lionfitness.domain.model.Exercise

/** Lo que una pantalla deja para la que la abrió. Se entrega una sola vez. */
object NavigationResultManager {
    private var exercises: List<Exercise>? = null
    private var routineId: String? = null
    private var weeklyId: String? = null

    /** Los ejercicios elegidos en el catálogo. */
    fun setResult(exercises: List<Exercise>) {
        this.exercises = exercises
    }

    fun consumeResult(): List<Exercise>? = exercises.also { exercises = null }

    /** La rutina que se acaba de guardar. */
    fun setRoutineResult(routineId: String) {
        this.routineId = routineId
    }

    fun consumeRoutineResult(): String? = routineId.also { routineId = null }

    /** El plan semanal que se acaba de guardar. */
    fun setWeeklyResult(weeklyId: String) {
        this.weeklyId = weeklyId
    }

    fun consumeWeeklyResult(): String? = weeklyId.also { weeklyId = null }
}
