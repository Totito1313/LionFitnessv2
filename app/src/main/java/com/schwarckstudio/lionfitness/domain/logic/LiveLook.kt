package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise

/** Cómo se cuenta el entreno en la notificación en vivo. El nombre se guarda: no se cambia. */
enum class LiveLook {
    /** Lo justo: qué toca y un reloj. */
    Clock,

    /** Una barra con un tramo por ejercicio, y el músculo de ahora corriendo por ella. */
    Sets,

    /** El descanso como una barra que se llena hasta lo que sigue. */
    Filling,

    /** Tres cifras en grande, con sus relojes. Pide Android 17. */
    Figures,

    /** El músculo que se trabaja, en grande a un lado. */
    Muscle;

    companion object {
        fun read(saved: String?): LiveLook = entries.firstOrNull { it.name == saved } ?: Clock
    }
}

/** Un tramo de la barra: cuántas series tiene ese ejercicio y cuántas van. */
data class LiveStretch(val exerciseId: String, val sets: Int, val done: Int)

/** Los tramos en el orden en que se está haciendo el entreno, y por dónde va: lo hecho suelto más adelante no salta por encima de lo que falta. */
fun liveStretches(exercises: List<ActiveWorkoutExercise>, currentId: String?): Pair<List<LiveStretch>, Int> {
    val stretches = WorkoutOrder.arranged(exercises, currentId).filter { it.sets.isNotEmpty() }.map { LiveStretch(it.exerciseId, it.sets.size, it.completedSets) }
    return stretches to stretches.sumOf { it.done }
}
