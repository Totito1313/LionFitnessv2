package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise

/** De qué va el entrenamiento en curso, y con ello su color. */
val ActiveWorkoutState.kind: RoutineKind get() = kindOf(exercises.map { exercise -> exercise.work to exercise.sets.count { it.type != SetType.WARMUP } })

/** Una serie ya hecha y de qué ejercicio es. */
data class DoneSet(val exercise: ActiveWorkoutExercise, val index: Int)

/** La última que se marcó. */
val ActiveWorkoutState.lastDone: DoneSet?
    get() = exercises.flatMap { exercise -> exercise.sets.mapIndexedNotNull { index, set -> set.completedAt?.takeIf { set.isCompleted }?.let { it to DoneSet(exercise, index) } } }
        .maxByOrNull { it.first }?.second

/** Qué hacer con el peso mientras se descansa. */
sealed interface LoadChange {
    /** El mismo que la última serie. */
    data object Keep : LoadChange

    /** Pasar a [kilos], que son [by] más, o menos, que ahora. */
    data class To(val kilos: Double, val by: Double) : LoadChange
}

/** De la serie que se acaba de hacer a la que viene. Null si cambia de ejercicio o no hay pesos que comparar: entonces no hay nada que decir. */
fun loadChange(last: DoneSet?, next: NextSet?): LoadChange? {
    if (last == null || next == null || last.exercise.exerciseId != next.exercise.exerciseId) return null
    val now = last.exercise.sets[last.index].weightToLog
    val then = next.set.weightToLog
    return if (now <= 0 || then <= 0) null else if (now == then) LoadChange.Keep else LoadChange.To(then, then - now)
}

/** Las respuestas a «¿cuántas más habrías podido hacer?»; la última es «cuatro o más». */
val REPS_LEFT = 0..4

/** Lo que se guarda: en RPE, diez menos las que quedaban. */
fun rpeWith(repsLeft: Int): Float = 10f - repsLeft

/** Las que quedaban, según lo guardado; null si no se dijo. Las medias cuentan como las que seguro quedaban. */
fun repsLeft(rpe: Float?): Int? = rpe?.let { (10f - it).toInt().coerceIn(REPS_LEFT) }
