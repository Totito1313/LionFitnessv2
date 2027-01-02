package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport

/** De qué va una rutina, por lo que más trabaja. Cada una tiene su color en toda la app: así se reconoce sin leer. */
enum class RoutineKind {
    Push, Pull, Legs, Core, Full,

    /** Ningún músculo que nombrar: solo aeróbico, o aún sin ejercicios. */
    Other
}

/** Los músculos de cada lado. Lo que empuja y lo que tira son los de [BalancePair]; aquí tirar lleva también lo que sujeta. */
private val sides = listOf(
    // En un empate gana la primera: de abdomen se hacen menos series, y si iguala es que la rutina va de eso
    RoutineKind.Core to setOf(Muscle.ABDOMINALS, Muscle.OBLIQUES),
    RoutineKind.Legs to Muscle.entries.filter { it.group == MuscleGroup.LEGS }.toSet(),
    RoutineKind.Pull to BalancePair.PushPull.second + Muscle.LOWER_BACK + Muscle.FOREARMS,
    RoutineKind.Push to BalancePair.PushPull.first
)

/** Los músculos que le dan la cara a una rutina, para saber por qué lado dibujarla: un día de tirón se reconoce por la espalda y no por los bíceps. */
val RoutineKind.face: Set<Muscle>
    get() = when (this) {
        RoutineKind.Pull -> Muscle.entries.filter { it.group == MuscleGroup.BACK }.toSet()
        RoutineKind.Push -> setOf(Muscle.CHEST, Muscle.DELTS)
        else -> sides.find { it.first == this }?.second ?: Muscle.entries.toSet()
    }

val WorkoutReport.kind: RoutineKind get() = kindOf(exercises.map { it.work to it.workingSets.size })

/** De qué lado es un músculo suelto, para darle su color. */
fun kindOf(muscle: Muscle): RoutineKind = sides.find { muscle in it.second }?.first ?: RoutineKind.Other

/** Desde qué parte de las series, sin contar el abdomen, tienen las piernas y el torso su sitio propio en la rutina. */
private const val BOTH_HALVES = 0.28f

/** De qué va una rutina con estos ejercicios, cada uno con sus series. A una serie le cuenta su músculo más trabajado de cada lado. */
fun kindOf(exercises: Iterable<Pair<BodyWork, Int>>): RoutineKind {
    val sets = sides.map { (kind, muscles) -> kind to exercises.sumOf { (work, sets) -> (muscles.maxOf { work.muscles[it] ?: 0f } * sets).toDouble() } }
    val most = sets.maxBy { it.second }
    if (most.second <= 0.0) return RoutineKind.Other
    val (core, legs, pull, push) = sets.map { it.second }
    val upper = push + pull
    val both = (legs + upper) * BOTH_HALVES
    return if (core < legs + upper && legs >= both && upper >= both) RoutineKind.Full else most.first
}
