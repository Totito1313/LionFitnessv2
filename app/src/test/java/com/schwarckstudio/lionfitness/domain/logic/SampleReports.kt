package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import java.time.LocalDate
import java.time.ZoneId

/** Entrenos y medidas de mentira para las pruebas de las reglas. */
internal val TODAY: LocalDate = LocalDate.of(2026, 12, 22)

internal fun workoutOn(day: LocalDate, vararg exercises: ExerciseReport) = WorkoutReport(
    WorkoutSessionEntity(routineId = null, name = "Entreno", startTime = day.atTime(19, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), durationSeconds = 3600),
    exercises.toList()
)

/** [sets] series iguales de un ejercicio; con [warmup], otra delante que no debería contar. */
internal fun lifted(
    id: String, weight: Double, reps: Int, sets: Int = 3, parts: String? = null, measure: Measure = Measure.WEIGHT, warmup: Double? = null, record: Boolean = false
) = ExerciseReport(
    id, id, MuscleGroup.CHEST, bodyWork(null, parts = parts), null, null, null,
    listOfNotNull(warmup?.let { set(id, it, 20, SetType.WARMUP, false) }) + List(sets) { set(id, weight, reps, SetType.NORMAL, record && it == 0) },
    measure
)

private fun set(id: String, weight: Double, reps: Int, type: SetType, record: Boolean) =
    WorkoutSetEntity(sessionId = "s", exerciseId = id, setNumber = 1, type = type, weight = weight, reps = reps, isPersonalRecord = record)

internal fun measured(metric: BodyMetric, vararg values: Pair<Long, Double>): List<BodyMeasurementEntity> =
    values.map { (daysAgo, value) -> BodyMeasurementEntity(metric, TODAY.toEpochDay() - daysAgo, value) }
