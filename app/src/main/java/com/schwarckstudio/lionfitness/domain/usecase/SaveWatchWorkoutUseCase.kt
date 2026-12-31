package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.DeviceSource
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.logic.saved
import com.schwarckstudio.lionfitness.domain.logic.savedZones
import com.schwarckstudio.lionfitness.domain.logic.setsFor
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.WatchSet
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Guarda en el historial un entreno hecho en el reloj, con sus récords y su sitio en el plan. Si ya estaba, no lo repite. */
class SaveWatchWorkoutUseCase @Inject constructor(
    private val workouts: WorkoutRepository, private val exercises: ExerciseRepository, private val routines: RoutinesRepository, private val completeInPlan: CompleteRoutineInPlanUseCase
) {
    suspend operator fun invoke(done: DoneOnWatch) {
        workouts.getSessionWithSets(done.id).first()?.let { saved ->
            // Lo guardó el teléfono, que quizá no oyó el pulso entero: el reloj es quien lo midió
            val line = done.line.saved(saved.session.startTime)
            if (done.averagePulse > 0 && (saved.session.pulseZones != done.zones.savedZones() || line != null && saved.session.pulseLine != line))
                workouts.keepPulse(done.id, done.averagePulse, done.topPulse, done.zones.savedZones(), line)
            return
        }
        val catalog = exercises.getAllExercises().first().associateBy { it.id }
        val records = done.sets.withIndex().filter { it.value.type != WatchSet.WARMUP }.groupBy { it.value.exerciseId }.mapNotNull { (id, sets) ->
            val exercise = catalog[id] ?: return@mapNotNull null
            val before = workouts.getWorkingSets(id).map { exercise.load.ranked(it.mark) }
            val made = done.setsFor(setOf(id), emptySet()).filter { it.type.name != WatchSet.WARMUP }.map { exercise.load.ranked(it.mark) }
            Records.find(exercise.measure, made, before)?.let { sets[it].index }
        }.toSet()
        val saved = done.setsFor(catalog.keys, records)
        if (saved.isEmpty()) return
        val routineId = done.routineId?.takeIf { routines.getRoutineWithExercises(it).first() != null }
        workouts.saveWorkout(
            WorkoutSessionEntity(
                id = done.id, routineId = routineId, name = done.name, startTime = done.startedAt, endTime = done.endedAt, source = DeviceSource.WATCH_STANDALONE, totalCalories = done.calories,
                avgHeartRate = done.averagePulse, maxHeartRate = done.topPulse, totalVolumeKg = done.kilos, durationSeconds = done.seconds, pulseZones = done.zones.savedZones(), pulseLine = done.line.saved(done.startedAt)
            ), saved
        )
        if (routineId != null) completeInPlan(done.id, routineId)
    }
}
