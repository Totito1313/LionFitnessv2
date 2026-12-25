package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.totalWork

/** Un entrenamiento terminado, con sus series ya agrupadas por ejercicio. Las cifras salen de las series. */
data class WorkoutReport(
    val session: WorkoutSessionEntity, val exercises: List<ExerciseReport>,
    /** El color propio de su rutina, si lo tiene. */
    val ownColor: String? = null
) {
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

    /** Lo mismo músculo a músculo, contando también los que acompañan. */
    val muscleWork: BodyWork get() = exercises.map { it.work to it.workingSets.size }.totalWork()
}

data class ExerciseReport(
    val exerciseId: String,
    val name: String?,
    val muscle: MuscleGroup,
    /** Lo que trabaja en una serie. */
    val work: BodyWork,
    val target: String?,
    val gifUrl: String?,
    val localMediaPath: String?,
    val sets: List<WorkoutSetEntity>,
    val measure: Measure = Measure.WEIGHT,
    val load: LoadRule = LoadRule(),
    /** Lo que pesaba la persona ese día, si se sabe. */
    val bodyKg: Double? = null
) {
    /** Las de calentamiento no cuentan para el volumen ni para los récords. */
    val workingSets: List<WorkoutSetEntity> get() = sets.filter { it.type != SetType.WARMUP }
    /** Los kilos movidos de verdad: dos mancuernas son dos, y en unas dominadas se levanta uno mismo. */
    val volumeKg: Double get() = workingSets.sumOf { load.volume(it.mark, bodyKg) }
    val record: WorkoutSetEntity? get() = sets.filter { it.isPersonalRecord }.minWithOrNull(compareBy(bestFirst) { load.ranked(it.mark) })
    val best: WorkoutSetEntity? get() = workingSets.minWithOrNull(compareBy(bestFirst) { load.ranked(it.mark) })
}
