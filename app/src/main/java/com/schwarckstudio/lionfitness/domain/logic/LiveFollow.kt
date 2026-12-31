package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.watch.LiveClock
import com.schwarckstudio.lionfitness.watch.LiveOpen
import com.schwarckstudio.lionfitness.watch.LiveRest
import com.schwarckstudio.lionfitness.watch.LiveSet
import com.schwarckstudio.lionfitness.watch.LiveShape
import com.schwarckstudio.lionfitness.watch.LiveWorkout
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchSet

// El entreno del teléfono, contado como lo entiende el reloj, y al revés. Son las mismas cuentas que hace la pantalla: lo que se manda es lo que se ve.

private fun ActiveWorkoutSet.told(measure: Measure): LiveSet {
    val mark = toLog(measure)
    return LiveSet(
        exerciseId, setNumber, isCompleted, mark.weight, mark.reps, mark.seconds, mark.meters, rpe.takeIf { isCompleted }, if (isCompleted) completedAt ?: 0 else 0, countedByWatch && isCompleted, pulse.takeIf { isCompleted }
    )
}

/** Lo que hay ahora en el teléfono. De [shapes] sale cómo se dibuja cada ejercicio en el reloj; el que falte, no se cuenta todavía. */
fun ActiveWorkoutState.toLive(now: Long, color: Int, isWoman: Boolean, shapes: Map<String, WatchExercise>): LiveWorkout {
    val known = exercises.filter { it.exerciseId in shapes }
    return LiveWorkout(
        id = sessionId.orEmpty(), routineId = routineId, name = routineName, color = color, startedAt = startTime, isWoman = isWoman,
        shape = LiveShape(known.map { exercise ->
            shapes.getValue(exercise.exerciseId).copy(superset = exercise.supersetId, sets = exercise.sets.map { WatchSet(it.setNumber, it.type.name, rest = it.restSeconds, asked = it.targetReps, lastWeight = it.previousWeight, lastReps = it.previousReps) })
        }),
        sets = known.flatMap { exercise -> exercise.sets.map { it.told(exercise.measure) } },
        rest = if (isRestTimerRunning) LiveRest(restEndsAt, restTimeTotal) else LiveRest(),
        clock = if (isPaused) LiveClock(null, liveStats.durationSeconds) else LiveClock(now - liveStats.durationSeconds * 1000),
        open = LiveOpen(next?.exercise?.exerciseId)
    )
}

/** Cómo quedan los ejercicios de aquí con lo que dice [live], y en cuáles cambió algo que ya cuenta para el volumen y los récords. */
fun List<ActiveWorkoutExercise>.following(live: LiveWorkout): Pair<List<ActiveWorkoutExercise>, Set<String>> {
    val told = live.sets.associateBy { it.key }
    val touched = mutableSetOf<String>()
    val exercises = map { exercise ->
        var isNew = false
        val sets = exercise.sets.map { set ->
            val theirs = told[exercise.exerciseId to set.setNumber] ?: return@map set
            if (theirs.copy(stamp = 0, undone = 0) == set.told(exercise.measure)) return@map set
            isNew = true
            if (theirs.isDone || set.isCompleted) touched += exercise.exerciseId
            set.copy(
                isCompleted = theirs.isDone, completedAt = theirs.at.takeIf { theirs.isDone }, weight = theirs.weight, reps = theirs.reps.takeIf { theirs.isDone || exercise.measure.hasReps },
                seconds = theirs.seconds, meters = theirs.meters, rpe = theirs.rpe ?: set.rpe.takeIf { !theirs.isDone }, countedByWatch = theirs.counted, pulse = theirs.pulse, isPersonalRecord = set.isPersonalRecord && theirs.isDone
            )
        }
        if (isNew) exercise.copy(sets = sets) else exercise
    }
    return exercises to touched
}

/**
 * Lo que se añadió en el reloj a mitad del entreno: las series de más y los ejercicios de [fresh] que aquí no estaban. Lo que ya había se queda como estaba, y los números los pone después [following].
 */
fun List<ActiveWorkoutExercise>.growing(live: LiveWorkout, fresh: List<ActiveWorkoutExercise>): List<ActiveWorkoutExercise> {
    val told = live.shape.exercises.associateBy { it.id }
    return map { exercise ->
        val known = exercise.sets.map { it.setNumber }.toSet()
        val more = told[exercise.exerciseId]?.sets.orEmpty().filter { it.number !in known }
        if (more.isEmpty()) exercise else exercise.copy(sets = exercise.sets + more.map { it.toActive(exercise.exerciseId, null) })
    } + fresh.filter { one -> none { it.exerciseId == one.exerciseId } }
}

private fun WatchSet.toActive(exerciseId: String, ask: LiveSet?) = ActiveWorkoutSet(
    exerciseId = exerciseId, setNumber = number, type = SetType.entries.find { it.name == type } ?: SetType.NORMAL, weight = null, reps = null,
    targetWeight = ask?.weight?.takeIf { it > 0 }, targetReps = asked, targetSeconds = ask?.seconds, targetMeters = ask?.meters, restSeconds = rest
)

/** Un ejercicio que empezó en el reloj, con lo que el teléfono sabe de él. Lo que pide la rutina va de objetivo; lo hecho lo pone después [following]. */
fun WatchExercise.toActive(exercise: Exercise, sets: List<LiveSet>): ActiveWorkoutExercise {
    val planned = sets.associateBy { it.number }
    return ActiveWorkoutExercise(
        exerciseId = exercise.id, exerciseName = exercise.name, exerciseImageUrl = exercise.gifUrl, localMediaPath = exercise.localMediaPath, target = exercise.target, parts = exercise.parts, measure = exercise.measure,
        equipment = exercise.equipment, loadRule = exercise.loadRule, note = exercise.userNotes, supersetId = superset,
        sets = this.sets.map { it.toActive(exercise.id, planned[it.number]) }
    )
}
