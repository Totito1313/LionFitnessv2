package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.mapper.toDomain
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.DoneWorkout
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.model.LastTime
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn

/** Las rutinas como se enseñan, por su id, y lo que se ha entrenado de cada una. */
class RoutineLooks(val byId: Map<String, RoutineLook> = emptyMap(), val done: List<DoneWorkout> = emptyList())

/** Todas las rutinas con lo que llevan, lo que trabajan y cómo fue la última vez. Las cifras salen de las series guardadas. */
class GetRoutineLooksUseCase @Inject constructor(private val repository: RoutinesRepository, private val getReports: GetWorkoutReportsUseCase, private val settings: SettingsRepository) {
    operator fun invoke(): Flow<RoutineLooks> = combine(
        repository.getAllIndividualRoutines(), repository.getAllRoutineExerciseCrossRefs(), repository.getAllRoutineSets(), getReports(), settings.availablePlates
    ) { routines, lines, sets, reports, plates ->
        val now = System.currentTimeMillis()
        // Solo hace falta el máximo de lo que va por porcentaje
        val byPercent = sets.mapNotNullTo(mutableSetOf()) { set -> set.exerciseId.takeIf { set.percent != null } }
        val lifted = if (byPercent.isEmpty()) emptyMap() else reports.flatMap { it.exercises }.filter { it.exerciseId in byPercent }.groupBy({ it.exerciseId }, { it.workingSets }).mapValues { it.value.flatten() }
        val bases = { exercise: ExerciseEntity -> LoadBase.of(exercise, lifted[exercise.id].orEmpty(), plates, now) }
        val linesOf = lines.groupBy { it.routineId }
        val setsOf = sets.groupBy { it.routineId }
        val timesOf = reports.groupBy { it.session.routineId }
        RoutineLooks(
            byId = routines.associate { it.routine.id to it.toLook(linesOf[it.routine.id].orEmpty(), setsOf[it.routine.id].orEmpty(), timesOf[it.routine.id].orEmpty(), bases) },
            done = reports.map { DoneWorkout(it.session.routineId, it.startTime.toLocalDate(), it.volumeKg) }
        )
    }.flowOn(Dispatchers.Default)
}

internal fun RoutineWithExercises.toLook(lines: List<RoutineExerciseCrossRef>, sets: List<RoutineSetEntity>, times: List<WorkoutReport>, bases: ((ExerciseEntity) -> LoadBase)? = null): RoutineLook {
    val catalog = exercises.associateBy { it.id }
    val setsOf = sets.groupBy { it.exerciseId }
    return RoutineLook(
        id = routine.id, name = routine.name, iconKey = routine.iconKey, ownColor = routine.color, minutes = (routine.suggestedDuration / 60_000).toInt(),
        isFavorite = routine.isFavorite, isImported = routine.isImported, folder = routine.folder,
        about = routine.description, difficulty = routine.difficulty, isAiMade = routine.isAiCreated, imageUrl = routine.imageUrl,
        exercises = lines.sortedBy { it.orderIndex }.mapNotNull { line ->
            val entity = catalog[line.exerciseId] ?: return@mapNotNull null
            val exercise = entity.toDomain()
            val planned = setsOf[exercise.id].orEmpty().sortedBy { it.setNumber }
            val base = if (bases != null && planned.any { it.percent != null }) bases(entity) else null
            PlannedLine(exercise.id, exercise.name, exercise.work, exercise.measure, if (base != null) planned.map(base::fill) else planned, line.supersetGroupId, Interval.read(line.timing))
        },
        last = times.lastTime()
    )
}

/** La más reciente, comparada con la anterior. */
internal fun List<WorkoutReport>.lastTime(): LastTime? {
    val (last, before) = sortedByDescending { it.startTime }.let { (it.firstOrNull() ?: return null) to it.getOrNull(1) }
    return LastTime(
        sessionId = last.id, day = last.startTime.toLocalDate(), kilos = last.volumeKg,
        meters = last.exercises.sumOf { exercise -> exercise.workingSets.sumOf { it.distance ?: 0.0 } },
        seconds = last.seconds, sets = last.workingSets,
        change = before?.takeIf { it.volumeKg > 0 && last.volumeKg > 0 }?.let { last.volumeKg - it.volumeKg }
    )
}
