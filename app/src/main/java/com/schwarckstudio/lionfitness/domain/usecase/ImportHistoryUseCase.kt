package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.MissingExercise
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.ImportedHistory
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.recordsAfterImport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.util.MostKilos
import com.schwarckstudio.lionfitness.util.MostReps
import com.schwarckstudio.lionfitness.util.forSearch
import com.schwarckstudio.lionfitness.util.poundsToKilos
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Lo que entró: cuántos entrenos y cuántos ya estaban de otra vez. */
data class ImportResult(val added: Int, val known: Int)

/** Guarda el historial de otra app como si se hubiera entrenado aquí. Traer dos veces el mismo archivo no lo dobla. */
class ImportHistoryUseCase @Inject constructor(
    private val workouts: WorkoutRepository, private val exercises: ExerciseRepository, private val settings: SettingsRepository, private val getReports: GetWorkoutReportsUseCase
) {
    /** [matches]: qué ejercicio de aquí es cada nombre de allí; los que falten se crean. */
    suspend operator fun invoke(history: ImportedHistory, matches: Map<String, String>, inPounds: Boolean): ImportResult = withContext(Dispatchers.Default) {
        val source = history.source.label.lowercase()
        val ids = history.names.associateWith { matches[it] ?: "imported_${it.forSearch().replace(Regex("[^a-z0-9]+"), "_").trim('_')}" }
        val missing = history.names.filter { it !in matches }.map { name -> MissingExercise(ids.getValue(name), name, history.measureOf(name), gearIn(name)) }
        val reports = getReports().first()
        val here = reports.map { it.id }.toSet()
        val zone = ZoneId.systemDefault()
        val new = history.workouts.map { workout ->
            // El mismo entreno da siempre el mismo id
            UUID.nameUUIDFromBytes("$source|${workout.start}|${workout.name}".toByteArray()).toString() to workout
        }.distinctBy { it.first }.filter { it.first !in here }
        if (new.isEmpty()) return@withContext ImportResult(0, history.workouts.size)

        exercises.addMissing(missing, settings.language.first())
        val catalog = exercises.getAllExercises().first().associateBy { it.id }
        val saved = new.map { (id, workout) ->
            val start = workout.start.atZone(zone).toInstant().toEpochMilli()
            val count = workout.exercises.sumOf { it.sets.size }
            var at = 0
            val sets = workout.exercises.groupBy { ids.getValue(it.name) }.flatMap { (exerciseId, same) ->
                val superset = same.firstNotNullOfOrNull { it.superset }?.let { "$id-$it" }
                same.flatMap { it.sets }.mapIndexed { index, set ->
                    WorkoutSetEntity(
                        sessionId = id, exerciseId = exerciseId, setNumber = index + 1, type = set.type, weight = (if (inPounds) poundsToKilos(set.weight) else set.weight).coerceAtMost(MostKilos), reps = set.reps.coerceAtMost(MostReps),
                        rpe = set.rpe, timeDuration = set.seconds, distance = set.meters, completedAt = start + workout.seconds * 1000 * ++at / count, supersetId = superset
                    )
                }
            }
            val volume = sets.filter { it.type != SetType.WARMUP }.sumOf { (catalog[it.exerciseId]?.load ?: LoadRule()).volume(it.mark, null) }
            WorkoutSessionEntity(id = id, routineId = null, name = workout.name, startTime = start, endTime = start + workout.seconds * 1000, note = workout.note, totalVolumeKg = volume, durationSeconds = workout.seconds) to sets
        }
        val records = recordsAfterImport(saved.map { (session, sets) -> session.startTime to sets }, reports) { id -> catalog[id].let { (it?.measure ?: Measure.WEIGHT) to (it?.load ?: LoadRule()) } }
        workouts.saveWorkouts(saved.map { it.first }, records.sets, records.others)
        ImportResult(saved.size, history.workouts.size - saved.size)
    }

    /** Lo que va entre paréntesis suele decir con qué se hace. */
    private fun gearIn(name: String): String? = name.lowercase().substringAfterLast('(', "").substringBefore(')').let { gear ->
        when {
            "smith" in gear -> "smith machine"
            "machine" in gear -> "leverage machine"
            else -> listOf("barbell", "dumbbell", "cable", "kettlebell", "band").find { it in gear }
        }
    }
}
