package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.MuscleGroup

/** Un entrenamiento terminado, con sus series ya agrupadas por ejercicio. Las cifras salen de las series. */
data class WorkoutReport(val session: WorkoutSessionEntity, val exercises: List<ExerciseReport>) {
    val id: String get() = session.id
    val name: String get() = session.name
    val startTime: Long get() = session.startTime
    val seconds: Long get() = session.durationSeconds
    val volumeKg: Double = exercises.sumOf { it.volumeKg }
    val workingSets: Int = exercises.sumOf { it.workingSets.size }
    val records: List<ExerciseReport> = exercises.filter { it.record != null }

    /** Series de trabajo por músculo, de más a menos. */
    val muscles: Map<MuscleGroup, Int> = exercises.groupBy { it.muscle }
        .mapValues { (_, list) -> list.sumOf { it.workingSets.size } }
        .filterValues { it > 0 }
        .entries.sortedByDescending { it.value }.associate { it.toPair() }
}

data class ExerciseReport(
    val exerciseId: String,
    val name: String?,
    val muscle: MuscleGroup,
    val gifUrl: String?,
    val localMediaPath: String?,
    val sets: List<WorkoutSetEntity>
) {
    /** Las de calentamiento no cuentan para el volumen ni para los récords. */
    val workingSets: List<WorkoutSetEntity> get() = sets.filter { it.type != SetType.WARMUP }
    val volumeKg: Double get() = workingSets.sumOf { it.weight * it.reps }
    val record: WorkoutSetEntity? get() = sets.filter { it.isPersonalRecord }.maxByOrNull { it.weight }
}
