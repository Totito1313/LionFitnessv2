package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet

/** La serie que toca y de qué ejercicio es. */
data class NextSet(val exercise: ActiveWorkoutExercise, val index: Int) {
    val set: ActiveWorkoutSet get() = exercise.sets[index]
}

/** En qué orden se hace un entrenamiento, superseries incluidas. */
object WorkoutOrder {

    /** Los ejercicios que se alternan con este (él incluido). Sin superserie, solo él. */
    fun group(exercises: List<ActiveWorkoutExercise>, exerciseId: String): List<ActiveWorkoutExercise> {
        val exercise = exercises.find { it.exerciseId == exerciseId } ?: return emptyList()
        val superset = exercise.supersetId ?: return listOf(exercise)
        return exercises.filter { it.supersetId == superset }
    }

    /**
     * Lo que sigue después de una serie de [exerciseId]: la ronda de su superserie, luego lo que viene
     * en la lista y, al final, lo que quedó atrás.
     */
    fun after(exercises: List<ActiveWorkoutExercise>, exerciseId: String): NextSet? {
        nextInGroup(group(exercises, exerciseId))?.let { return it }
        val index = exercises.indexOfFirst { it.exerciseId == exerciseId }
        val order = exercises.drop(index + 1) + exercises.take(index.coerceAtLeast(0))
        val next = order.firstOrNull { it.nextSetIndex != null } ?: return null
        return nextInGroup(group(exercises, next.exerciseId))
    }

    /** Lo que toca ahora, según la última serie que se marcó. */
    fun next(exercises: List<ActiveWorkoutExercise>): NextSet? {
        val last = exercises
            .mapNotNull { exercise -> exercise.sets.mapNotNull { it.completedAt }.maxOrNull()?.let { exercise.exerciseId to it } }
            .maxByOrNull { it.second }?.first
            ?: exercises.firstOrNull()?.exerciseId ?: return null
        return after(exercises, last)
    }

    /** En una superserie no se descansa hasta que todos hicieron su serie de la ronda [setIndex]. */
    fun restsAfter(exercises: List<ActiveWorkoutExercise>, exerciseId: String, setIndex: Int): Boolean {
        if (exercises.all { it.isCompleted }) return false
        val others = group(exercises, exerciseId).filter { it.exerciseId != exerciseId }
        return others.none { other -> other.sets.getOrNull(setIndex)?.isCompleted == false }
    }

    /** Une un ejercicio con el que tiene debajo; si alguno ya estaba en una superserie, se amplía esa. */
    fun link(exercises: List<ActiveWorkoutExercise>, exerciseId: String, newId: () -> String): List<ActiveWorkoutExercise> {
        val index = exercises.indexOfFirst { it.exerciseId == exerciseId }
        val next = exercises.getOrNull(index + 1) ?: return exercises
        val superset = exercises[index].supersetId ?: next.supersetId ?: newId()
        val absorbed = next.supersetId
        return exercises.mapIndexed { i, it ->
            if (i == index || i == index + 1 || (absorbed != null && it.supersetId == absorbed)) it.copy(supersetId = superset) else it
        }
    }

    /** Saca un ejercicio de su superserie. */
    fun unlink(exercises: List<ActiveWorkoutExercise>, exerciseId: String): List<ActiveWorkoutExercise> =
        tidy(exercises.map { if (it.exerciseId == exerciseId) it.copy(supersetId = null) else it })

    /** Una superserie son al menos dos ejercicios seguidos: lo que quede suelto deja de serlo. */
    fun tidy(exercises: List<ActiveWorkoutExercise>): List<ActiveWorkoutExercise> = exercises.mapIndexed { i, it ->
        val superset = it.supersetId ?: return@mapIndexed it
        val linked = exercises.getOrNull(i - 1)?.supersetId == superset || exercises.getOrNull(i + 1)?.supersetId == superset
        if (linked) it else it.copy(supersetId = null)
    }

    /** De una ronda, primero quien lleva menos series; a igualdad, el que está antes en la lista. */
    private fun nextInGroup(group: List<ActiveWorkoutExercise>): NextSet? =
        group.mapNotNull { exercise -> exercise.nextSetIndex?.let { NextSet(exercise, it) } }.minByOrNull { it.index }
}
