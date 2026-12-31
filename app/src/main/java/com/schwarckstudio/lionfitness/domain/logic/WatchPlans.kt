package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchMeasure
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet

/** «Galaxy Watch9 (AB12)» es «Galaxy Watch9»: el código es para distinguirlo al vincularlo, y aquí ya se sabe cuál es. */
fun watchName(told: String): String = told.replace(Regex("""\s*\([0-9A-Z]{4}\)$"""), "").trim().ifEmpty { told }

/** Cómo se dibuja en el reloj lo que acompaña, sin ir a fondo. */
private const val HELPER = 0.6f

/** Lo que hay que saber de un ejercicio, además de lo que dice la rutina. */
class WatchFacts(val exercise: Exercise?, val figure: String, val lastSets: List<WorkoutSetEntity>, val step: Double, val bar: Double?, val isBack: Boolean = false, val bodyKg: Double? = null, val goal: ExerciseGoal? = null) {
    val load: LoadRule get() = exercise?.load ?: LoadRule()

    /** El ejercicio como lo dibuja y lo cuenta el reloj, sin sus series. */
    fun about(id: String, name: String, measure: Measure, work: BodyWork): WatchExercise {
        val (times, extra) = load.forWatch(bodyKg)
        return WatchExercise(
            id = id, name = name, figure = figure, measure = WatchMeasure.valueOf(measure.name), step = step, bar = bar, counts = exercise?.let(WatchReps::canCount) ?: false, parts = work.forWatch(), isBack = isBack,
            times = times, extra = extra, isEach = load.times > 1, goalWeight = goal?.weight ?: 0.0, goalReps = goal?.reps ?: 0
        )
    }

    /** Suelto, para un entreno sin rutina: tantas series como la última vez y con lo mismo. */
    fun alone(id: String, name: String, measure: Measure, work: BodyWork): WatchExercise = about(id, name, measure, work).copy(
        sets = lastSets.filter { it.type != SetType.WARMUP }.sortedBy { it.setNumber }.take(MOST_ALONE).mapIndexed { index, set ->
            val last = set.mark
            WatchSet(index + 1, weight = last.weight, reps = if (measure.hasReps) last.reps else 0, seconds = last.seconds, meters = last.meters, lastWeight = last.weight, lastReps = last.reps.takeIf { measure.hasReps })
        }
    )
}

/** Series de más en un ejercicio suelto serían un despiste de aquel día. */
private const val MOST_ALONE = 8

/**
 * Una rutina como la necesita el reloj, con cada peso y cada repetición ya resueltos: lo que pide la rutina o, si no pide nada, lo de la última vez.
 * Es la misma cuenta que hace el teléfono al empezar.
 */
fun RoutineLook.forWatch(color: Int, figure: String, isWoman: Boolean, isBack: Boolean, shortNames: Map<String, String>, isReady: Boolean = false, facts: (exerciseId: String) -> WatchFacts): WatchRoutine = WatchRoutine(
    id = id, name = name, color = color, figure = figure, minutes = minutes, lastDay = last?.day?.toEpochDay(), isWoman = isWoman, isBack = isBack,
    parts = shape.forWatch(), lastKilos = last?.kilos ?: 0.0, isFavorite = isFavorite, isReady = isReady,
    exercises = exercises.filter { it.sets.isNotEmpty() }.map { line ->
        val known = facts(line.exerciseId)
        val before = previousFor(line.sets.map { it.type }, known.lastSets)
        known.about(line.exerciseId, shortNames[line.name] ?: line.name, line.measure, line.work).copy(superset = line.supersetId, sets = line.sets.mapIndexed { index, set -> set.forWatch(line.measure, before.getOrNull(index)) })
    }
)

/** Lo que va a fondo, entero; lo que acompaña, a medias. */
internal fun BodyWork.forWatch(): Map<String, Float> = MusclePart.entries.mapNotNull { part -> shade(part).let { if (it >= 1f) part.name to 1f else if (it > 0f) part.name to HELPER else null } }.toMap()

private fun RoutineSetEntity.forWatch(measure: Measure, before: WorkoutSetEntity?): WatchSet {
    val last = before?.mark
    return WatchSet(
        number = setNumber, type = type.name, weight = targetWeight ?: last?.weight ?: 0.0, rest = restTimeSeconds,
        reps = if (!measure.hasReps) 0 else repsMin.takeIf { it > 0 } ?: last?.reps ?: 0,
        seconds = timeDuration ?: last?.seconds, meters = distance ?: last?.meters,
        asked = if (!measure.hasReps || repsMin <= 0) null else if (repsType == RepsTargetType.RANGE && (repsMax ?: 0) > repsMin) "$repsMin-$repsMax" else "$repsMin",
        lastWeight = last?.weight, lastReps = last?.reps.takeIf { measure.hasReps }
    )
}

/** Lo que llega del reloj, listo para el historial. Lo que ya no está en el catálogo se queda fuera: sin ejercicio no se puede guardar. */
fun DoneOnWatch.setsFor(known: Set<String>, records: Set<Int>): List<WorkoutSetEntity> = sets.mapIndexedNotNull { index, set ->
    if (set.exerciseId !in known) null else WorkoutSetEntity(
        sessionId = id, exerciseId = set.exerciseId, setNumber = set.number, type = SetType.entries.find { it.name == set.type } ?: SetType.NORMAL, weight = set.weight, reps = set.reps, rpe = set.rpe,
        timeDuration = set.seconds, distance = set.meters, heartRateAtCompletion = set.pulse, completedAt = set.at, isPersonalRecord = index in records, supersetId = set.superset, countedByWatch = set.counted
    )
}
