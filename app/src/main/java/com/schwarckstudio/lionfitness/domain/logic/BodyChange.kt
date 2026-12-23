package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.PhotoPose
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import kotlin.math.abs

/** Las fotos que se pueden comparar entre sí: hechas desde el mismo sitio y del mismo músculo, o del cuerpo entero. */
data class PhotoGroup(val pose: PhotoPose, val muscle: Muscle?, val photos: List<ProgressPhotoEntity>) {
    /** Días entre la primera y la última. */
    val span: Long get() = photos.last().day - photos.first().day
}

/** Las que más recorrido tienen, primero. */
fun groupsOf(photos: List<ProgressPhotoEntity>): List<PhotoGroup> =
    photos.sortedBy { it.day }.groupBy { it.pose to it.muscle }.map { (key, same) -> PhotoGroup(key.first, key.second, same) }
        .sortedWith(compareByDescending<PhotoGroup> { it.span }.thenByDescending { it.photos.size }.thenBy { it.pose })

/** Desde dónde se ve un músculo. */
val Muscle.seenFrom: PhotoPose
    get() = when (this) {
        Muscle.TRAPS, Muscle.UPPER_BACK, Muscle.LATS, Muscle.LOWER_BACK, Muscle.TRICEPS, Muscle.GLUTES, Muscle.HAMSTRINGS, Muscle.CALVES -> PhotoPose.BACK
        else -> PhotoPose.FRONT
    }

/** Para enseñar un músculo: sus propias fotos o, si no hay dos, las del cuerpo entero desde donde se ve. */
fun List<PhotoGroup>.forMuscle(muscle: Muscle): PhotoGroup? =
    filter { it.muscle == muscle }.maxByOrNull { it.span }?.takeIf { it.photos.size > 1 } ?: find { it.muscle == null && it.pose == muscle.seenFrom && it.photos.size > 1 }

/** Una medida entonces y ahora. */
data class MetricChange(val metric: BodyMetric, val before: Double, val after: Double) {
    val delta: Double get() = after - before
}

/** Una medida vale para una foto si se tomó por esos días. */
private const val AROUND = 10

private fun List<BodyMeasurementEntity>.around(day: Long): BodyMeasurementEntity? = filter { abs(it.day - day) <= AROUND }.minByOrNull { abs(it.day - day) }

/** Qué cambió de lo medido entre un día y otro. Solo lo que se midió cerca de los dos. */
fun Map<BodyMetric, List<BodyMeasurementEntity>>.changeBetween(from: Long, to: Long, metrics: List<BodyMetric>): List<MetricChange> = metrics.mapNotNull { metric ->
    val all = this[metric].orEmpty()
    val before = all.around(from) ?: return@mapNotNull null
    val after = all.around(to)?.takeIf { it.day != before.day } ?: return@mapNotNull null
    MetricChange(metric, before.value, after.value)
}

/** Un músculo antes y ahora, con todo lo que se sabe de él: lo que levanta, lo que mide, lo que se entrena y cómo se ve. */
data class MuscleThen(
    /** Desde cuándo se compara. */
    val since: LocalDate,
    /** El ejercicio suyo que más se ha hecho, y su máximo estimado. */
    val lift: Pair<String, MetricPair>?,
    val tape: MetricPair?,
    /** Series por semana. */
    val sets: MetricPair?,
    /** Cómo se ve, del 1 al 5. */
    val look: Pair<Int, Int>?
) {
    val isEmpty: Boolean get() = lift == null && tape == null && sets == null && look == null
}

data class MetricPair(val before: Double, val after: Double) {
    val delta: Double get() = after - before
    val percent: Double get() = if (before == 0.0) 0.0 else (after / before - 1) * 100
}

/** Cuántos días se miran a cada lado, y desde cuántos ya se puede hablar de un antes. */
private const val WINDOW = 28L
private const val LEAST_APART = 42L

/** Las primeras cuatro semanas frente a las últimas cuatro, dentro de [days]. Null si no hay seis semanas de datos. */
fun muscleThen(
    muscle: Muscle, reports: List<WorkoutReport>, series: Map<BodyMetric, List<BodyMeasurementEntity>>, entries: List<JournalEntryEntity>, today: LocalDate, days: Long = 180
): MuscleThen? {
    val from = today.minusDays(days)
    val mine = reports.filter { it.startTime.toLocalDate() in from..today && (it.muscleWork.muscles[muscle] ?: 0f) >= 1f }.sortedBy { it.startTime }
    val measured = muscle.measuredBy?.let(series::get).orEmpty().filter { it.day >= from.toEpochDay() }
    val looks = entries.filter { it.muscle == muscle && it.look != null && it.day >= from.toEpochDay() }.sortedBy { it.day }
    val start = listOfNotNull(mine.firstOrNull()?.startTime?.toLocalDate(), measured.firstOrNull()?.day?.let(LocalDate::ofEpochDay), looks.firstOrNull()?.day?.let(LocalDate::ofEpochDay)).minOrNull() ?: return null
    if (start > today.minusDays(LEAST_APART)) return null
    val early = mine.filter { it.startTime.toLocalDate() < start.plusDays(WINDOW) }
    val late = mine.filter { it.startTime.toLocalDate() > today.minusDays(WINDOW) }
    fun maxes(from: List<WorkoutReport>) = from.flatMap { it.exercises }.filter { (it.work.muscles[muscle] ?: 0f) >= 1f }
        .mapNotNull { exercise -> exercise.estimatedMax()?.let { Triple(exercise.exerciseId, exercise.name, it) } }.groupBy { it.first }
    val then = maxes(early)
    val now = maxes(late)
    // El mismo ejercicio en las dos puntas: el que más veces se hizo
    val lift = then.keys.intersect(now.keys).maxByOrNull { then.getValue(it).size + now.getValue(it).size }
        ?.let { id -> now.getValue(id).first().second?.let { name -> name to MetricPair(then.getValue(id).maxOf { it.third }, now.getValue(id).maxOf { it.third }) } }
    fun weekly(of: List<WorkoutReport>) = of.sumOf { (it.muscleWork.muscles[muscle] ?: 0f).toDouble() } / (WINDOW / 7)
    return MuscleThen(
        start, lift,
        tape = measured.takeIf { it.size > 1 }?.let { MetricPair(it.first().value, it.last().value) },
        sets = if (early.isEmpty() || late.isEmpty()) null else MetricPair(weekly(early), weekly(late)),
        look = looks.takeIf { it.size > 1 }?.let { it.first().look!! to it.last().look!! }
    ).takeIf { !it.isEmpty }
}
