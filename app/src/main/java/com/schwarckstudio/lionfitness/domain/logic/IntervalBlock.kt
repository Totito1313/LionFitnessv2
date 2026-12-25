package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import java.util.UUID
import kotlinx.serialization.Serializable

/** Un trabajo por tiempo en marcha. Va con la hora del reloj: si Android cierra la app, al volver sigue por donde toca. */
@Serializable
data class IntervalRun(
    /** El primero del bloque: el que lleva escrito cómo se hace. */
    val leaderId: String,
    /** Cuándo empieza la primera vuelta. Antes de esa hora se cuenta atrás. */
    val startedAt: Long,
    val pausedAt: Long? = null,
    /** Las vueltas que ha contado la persona contra el reloj. */
    val laps: Int = 0
) {
    /** Los segundos que lleva; negativos mientras se prepara. */
    fun elapsed(now: Long): Int = Math.floorDiv((pausedAt ?: now) - startedAt, 1000L).toInt()

    fun paused(now: Long): IntervalRun = copy(pausedAt = pausedAt ?: now)

    fun resumed(now: Long): IntervalRun = pausedAt?.let { copy(startedAt = startedAt + (now - it), pausedAt = null) } ?: this
}

/** Los ejercicios que se hacen juntos con un mismo reloj, en su orden. */
data class IntervalBlock(val members: List<ActiveWorkoutExercise>, val interval: Interval) {
    val leader: ActiveWorkoutExercise get() = members.first()

    /** Ya no queda ninguna serie por hacer. */
    val isDone: Boolean get() = members.all { it.isCompleted }

    /** De quién es una vuelta. */
    fun memberOf(round: Int): ActiveWorkoutExercise = members[interval.memberOf(round, members.size)]

    /** [exercises] con las primeras [rounds] vueltas dadas por hechas, cada una en la serie de quien le tocó. Las que ya lo estaban no se tocan. */
    fun finish(exercises: List<ActiveWorkoutExercise>, rounds: Int, now: Long): List<ActiveWorkoutExercise> {
        val done = (0 until rounds).groupBy({ memberOf(it).exerciseId }, { it / members.size })
        return exercises.map { exercise ->
            val turns = done[exercise.exerciseId] ?: return@map exercise
            val working = exercise.sets.indices.filter { exercise.sets[it].type != SetType.WARMUP }
            val marked = turns.mapNotNull(working::getOrNull).toSet()
            exercise.copy(sets = exercise.sets.mapIndexed { index, set -> if (index in marked && !set.isCompleted) set.finished(exercise.measure, now + index) else set })
        }
    }

    /** Contra el reloj, cada vuelta es una serie de cada ejercicio. Sin ninguna se queda como estaba: no se apunta lo que no se hizo. */
    fun finishLaps(exercises: List<ActiveWorkoutExercise>, laps: Int, now: Long): List<ActiveWorkoutExercise> {
        val ids = members.map { it.exerciseId }.toSet()
        if (laps <= 0) return exercises
        return exercises.map { exercise ->
            if (exercise.exerciseId !in ids) return@map exercise
            val (warmup, working) = exercise.sets.partition { it.type == SetType.WARMUP }
            val model = working.firstOrNull { !it.isCompleted } ?: working.firstOrNull() ?: return@map exercise
            val laps = List(laps) { model.copy(id = UUID.randomUUID().toString()).finished(exercise.measure, now + it) }
            exercise.copy(sets = (warmup + laps).mapIndexed { index, set -> set.copy(setNumber = index + 1) })
        }
    }

    /** Si no se sabe cuántas repeticiones se hacen, lo que queda es el rato que se trabajó. */
    private fun ActiveWorkoutSet.finished(measure: Measure, at: Long): ActiveWorkoutSet {
        val mark = toLog(measure)
        val seconds = if (interval.kind == IntervalKind.Amrap) null else interval.workSeconds
        return copy(
            isCompleted = true, completedAt = at, weight = mark.weight, reps = mark.reps, meters = mark.meters,
            seconds = if (measure == Measure.TIME && interval.kind == IntervalKind.Tabata) seconds else mark.seconds ?: seconds.takeIf { mark.isEmpty }
        )
    }

    companion object {
        /** El bloque del que es un ejercicio; null si no va por tiempo. */
        fun of(exercises: List<ActiveWorkoutExercise>, exerciseId: String?): IntervalBlock? {
            val members = WorkoutOrder.group(exercises, exerciseId ?: return null)
            return members.firstNotNullOfOrNull { it.interval }?.let { IntervalBlock(members, it) }
        }

        /** Le pone, le cambia o le quita el reloj a un ejercicio y a los que van con él en superserie, con las series que le tocan a cada uno. */
        fun timed(exercises: List<ActiveWorkoutExercise>, exerciseId: String, interval: Interval?): List<ActiveWorkoutExercise> {
            val members = WorkoutOrder.group(exercises, exerciseId).map { it.exerciseId }
            return exercises.map { exercise ->
                val member = members.indexOf(exercise.exerciseId).takeIf { it >= 0 } ?: return@map exercise
                exercise.copy(timing = interval?.write().takeIf { member == 0 }, sets = if (interval == null) exercise.sets else resized(exercise.sets, interval.setsOf(member, members.size)))
            }
        }

        /** Las mismas series, hasta ser [count] de trabajo. Las hechas no se quitan. */
        private fun resized(sets: List<ActiveWorkoutSet>, count: Int): List<ActiveWorkoutSet> {
            val (warmup, working) = sets.partition { it.type == SetType.WARMUP }
            val model = working.lastOrNull() ?: return sets
            val done = working.count { it.isCompleted }
            val kept = working.take(maxOf(count, done))
            val added = List((count - kept.size).coerceAtLeast(0)) { model.copy(id = UUID.randomUUID().toString(), isCompleted = false, completedAt = null, isPersonalRecord = false) }
            return (warmup + kept + added).mapIndexed { index, set -> set.copy(setNumber = index + 1) }
        }
    }
}
