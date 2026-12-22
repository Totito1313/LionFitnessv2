package com.schwarckstudio.lionfitness.domain.logic

/** Lo que deja la app lista para usarla a diario, en el orden en que conviene hacerlo. */
enum class FirstStep { Routine, Workout, Week, Weight }

/** Qué pasos ya dio quien empieza y si todavía le hace falta verlos. */
data class FirstSteps(val done: Set<FirstStep>, private val workouts: Int) {
    val next: FirstStep? get() = FirstStep.entries.firstOrNull { it !in done }

    /** Quien ya lleva [ENOUGH] entrenos sabe lo que quiere: lo que no hizo es porque no le interesa. */
    val isNeeded: Boolean get() = next != null && workouts < ENOUGH

    companion object {
        const val ENOUGH = 5

        fun of(routines: Int, workouts: Int, weeklyPlans: Int, weights: Int) = FirstSteps(
            setOfNotNull(
                FirstStep.Routine.takeIf { routines > 0 }, FirstStep.Workout.takeIf { workouts > 0 },
                FirstStep.Week.takeIf { weeklyPlans > 0 }, FirstStep.Weight.takeIf { weights > 0 }
            ), workouts
        )
    }
}
