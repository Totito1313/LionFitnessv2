package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark

/** La serie que toca y de qué ejercicio es. */
data class NextSet(val exercise: ActiveWorkoutExercise, val index: Int) {
    val set: ActiveWorkoutSet get() = exercise.sets[index]
    /** Lo que se guardaría si se diera por hecha ahora. */
    val mark: Mark get() = set.toLog(exercise.measure)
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

    /** Lo que toca ahora: lo del ejercicio que se abrió, [openId], y si no se eligió ninguno o ya está hecho, lo que sigue a la última serie que se marcó. */
    fun next(exercises: List<ActiveWorkoutExercise>, openId: String? = null): NextSet? {
        val open = exercises.find { it.exerciseId == openId }
        open?.nextSetIndex?.let { return NextSet(open, it) }
        val last = lastDone(exercises) ?: exercises.firstOrNull() ?: return null
        return after(exercises, last.exerciseId)
    }

    /** El ejercicio que se está viendo: el que se abrió, el que toca o, con todo hecho, el último que se hizo. */
    fun current(exercises: List<ActiveWorkoutExercise>, openId: String?): ActiveWorkoutExercise? =
        exercises.find { it.exerciseId == openId } ?: next(exercises)?.exercise ?: lastDone(exercises) ?: exercises.lastOrNull()

    /** Por cuál se sigue al dejar [exerciseId] para el final: el primero sin acabar de los que venían detrás. */
    fun insteadOf(exercises: List<ActiveWorkoutExercise>, exerciseId: String): ActiveWorkoutExercise? {
        val group = group(exercises, exerciseId)
        val at = exercises.indexOf(group.lastOrNull()) + 1
        return (exercises.drop(at) + exercises.take(at)).firstOrNull { !it.isCompleted && it !in group }
    }

    private fun lastDone(exercises: List<ActiveWorkoutExercise>): ActiveWorkoutExercise? =
        exercises.filter { exercise -> exercise.sets.any { it.completedAt != null } }.maxByOrNull { exercise -> exercise.sets.maxOf { it.completedAt ?: 0 } }

    /** En una superserie no se descansa hasta que todos hicieron su serie de la ronda [setIndex]. */
    fun restsAfter(exercises: List<ActiveWorkoutExercise>, exerciseId: String, setIndex: Int): Boolean {
        if (exercises.all { it.isCompleted }) return false
        val others = group(exercises, exerciseId).filter { it.exerciseId != exerciseId }
        return others.none { other -> other.sets.getOrNull(setIndex)?.isCompleted == false }
    }

    /** Lleva un ejercicio al sitio de otro. Una superserie se mueve entera, y ninguna se parte por la mitad; dentro de la suya, solo cambia de turno. */
    fun move(exercises: List<ActiveWorkoutExercise>, exerciseId: String, toId: String): List<ActiveWorkoutExercise> {
        val from = exercises.indexOfFirst { it.exerciseId == exerciseId }
        val to = exercises.indexOfFirst { it.exerciseId == toId }
        if (from < 0 || to < 0 || from == to) return exercises
        val moving = group(exercises, exerciseId)
        val target = group(exercises, toId)
        if (moving.any { it.exerciseId == toId }) return exercises.toMutableList().apply { add(to, removeAt(from)) }
        val rest = exercises - moving.toSet()
        val at = if (from < to) rest.indexOf(target.last()) + 1 else rest.indexOf(target.first())
        return rest.take(at) + moving + rest.drop(at)
    }

    /**
     * El entreno en el orden en que se va a hacer si se sigue por [currentId]: lo ya hecho, lo de ahora con su superserie, lo que viene detrás y,
     * al final, lo que quedó atrás. Es como se enseña, y sobre lo que se mueve: mover uno en otro orden lo dejaría donde no se soltó.
     */
    fun arranged(exercises: List<ActiveWorkoutExercise>, currentId: String?): List<ActiveWorkoutExercise> {
        val now = currentId?.let { group(exercises, it) }.orEmpty()
        // Volver a mirar uno ya hecho no cambia lo que sigue
        if (now.all { it.isCompleted }) return exercises
        val at = exercises.indexOf(now.first())
        val others = (exercises.drop(at) + exercises.take(at)) - now.toSet()
        val (done, left) = others.partition { one -> group(exercises, one.exerciseId).all { it.isCompleted } }
        return done.sortedBy { exercises.indexOf(it) } + now + left
    }

    /** Une un ejercicio con el que tiene debajo. */
    fun link(exercises: List<ActiveWorkoutExercise>, exerciseId: String, newId: () -> String): List<ActiveWorkoutExercise> =
        exercises.withSupersets(Supersets.link(exercises.map { it.supersetId }, exercises.indexOfFirst { it.exerciseId == exerciseId }, newId))

    /** Saca un ejercicio de su superserie. */
    fun unlink(exercises: List<ActiveWorkoutExercise>, exerciseId: String): List<ActiveWorkoutExercise> =
        exercises.withSupersets(Supersets.unlink(exercises.map { it.supersetId }, exercises.indexOfFirst { it.exerciseId == exerciseId }))

    /** Deshace las superseries que se quedaron con un solo ejercicio. */
    fun tidy(exercises: List<ActiveWorkoutExercise>): List<ActiveWorkoutExercise> =
        exercises.withSupersets(Supersets.tidy(exercises.map { it.supersetId }))

    private fun List<ActiveWorkoutExercise>.withSupersets(ids: List<String?>) =
        mapIndexed { i, it -> if (it.supersetId == ids[i]) it else it.copy(supersetId = ids[i]) }

    /** De una ronda, primero quien lleva menos series; a igualdad, el que está antes en la lista. */
    private fun nextInGroup(group: List<ActiveWorkoutExercise>): NextSet? =
        group.mapNotNull { exercise -> exercise.nextSetIndex?.let { NextSet(exercise, it) } }.minByOrNull { it.index }
}
