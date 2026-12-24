package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise

/** Una forma de contar el entreno en la notificación en vivo. El nombre se guarda: no se cambia. */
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
    Muscle
}

/** Los momentos de un entreno que piden contar cosas distintas, y las formas que valen en cada uno. La primera es la de fábrica. */
enum class LiveMoment(val looks: List<LiveLook>) {
    /** Hay una serie por hacer: importa cuál es y qué trabaja. */
    Working(listOf(LiveLook.Muscle, LiveLook.Figures, LiveLook.Sets, LiveLook.Clock)),

    /** Se descansa: importa cuánto falta. */
    Resting(listOf(LiveLook.Filling, LiveLook.Figures, LiveLook.Muscle, LiveLook.Clock));

    companion object {
        /** En pausa no corre ningún descanso: se enseña la serie que espera. */
        fun of(isResting: Boolean, isPaused: Boolean): LiveMoment = if (isResting && !isPaused) Resting else Working
    }
}

/** Qué forma se eligió para cada momento. */
data class LivePlan(val working: LiveLook = LiveMoment.Working.looks.first(), val resting: LiveLook = LiveMoment.Resting.looks.first()) {
    operator fun get(moment: LiveMoment): LiveLook = when (moment) { LiveMoment.Working -> working; LiveMoment.Resting -> resting }

    fun with(moment: LiveMoment, look: LiveLook): LivePlan = when (moment) { LiveMoment.Working -> copy(working = look); LiveMoment.Resting -> copy(resting = look) }

    /** Como se guarda: una forma por momento, en el orden de [LiveMoment]. */
    val saved: String get() = LiveMoment.entries.joinToString(",") { this[it].name }

    companion object {
        /** Lo que no se entienda, o no valga para ese momento, se queda en la de fábrica. */
        fun read(saved: String?): LivePlan {
            val names = saved.orEmpty().split(',')
            return LiveMoment.entries.fold(LivePlan()) { plan, moment -> moment.looks.firstOrNull { it.name == names.getOrNull(moment.ordinal) }?.let { plan.with(moment, it) } ?: plan }
        }
    }
}

/** Qué falta para que salga arriba y en la pantalla de bloqueo, y no solo al bajar la barra. */
enum class LiveDoor {
    Open,

    /** El permiso de Android, que se da por app. */
    Permission,

    /** Samsung solo enseña ahí las apps de su lista. Lo abre un interruptor suyo, en las opciones para desarrolladores. */
    SamsungSwitch,

    /** Lo mismo, y además esas opciones están escondidas. */
    SamsungHidden
}

/** [forAllApps] es el interruptor de Samsung: null si el teléfono no lo tiene. Con él encendido, lo que conteste Android da igual. */
fun liveDoor(forAllApps: Int?, hasDeveloperOptions: Boolean, canPromote: Boolean): LiveDoor = when {
    forAllApps == 1 && hasDeveloperOptions || canPromote -> LiveDoor.Open
    forAllApps == null -> LiveDoor.Permission
    hasDeveloperOptions -> LiveDoor.SamsungSwitch
    else -> LiveDoor.SamsungHidden
}

/** Un tramo de la barra: cuántas series tiene ese ejercicio y cuántas van. */
data class LiveStretch(val exerciseId: String, val sets: Int, val done: Int)

/** Los tramos en el orden en que se está haciendo el entreno, y por dónde va: lo hecho suelto más adelante no salta por encima de lo que falta. */
fun liveStretches(exercises: List<ActiveWorkoutExercise>, currentId: String?): Pair<List<LiveStretch>, Int> {
    val stretches = WorkoutOrder.arranged(exercises, currentId).filter { it.sets.isNotEmpty() }.map { LiveStretch(it.exerciseId, it.sets.size, it.completedSets) }
    return stretches to stretches.sumOf { it.done }
}
