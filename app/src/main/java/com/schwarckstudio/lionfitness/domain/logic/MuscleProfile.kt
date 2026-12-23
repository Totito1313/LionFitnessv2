package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate

/** La medida de cinta que cambia cuando cambia ese músculo; null si ninguna dice nada de él. */
val Muscle.measuredBy: BodyMetric?
    get() = when (this) {
        Muscle.CHEST -> BodyMetric.CHEST
        Muscle.TRAPS -> BodyMetric.NECK
        Muscle.DELTS -> BodyMetric.SHOULDERS
        Muscle.BICEPS, Muscle.TRICEPS -> BodyMetric.ARM
        Muscle.ABDOMINALS, Muscle.OBLIQUES -> BodyMetric.WAIST
        Muscle.GLUTES -> BodyMetric.HIPS
        Muscle.QUADS, Muscle.HAMSTRINGS, Muscle.ADDUCTORS -> BodyMetric.THIGH
        Muscle.CALVES -> BodyMetric.CALF
        Muscle.UPPER_BACK, Muscle.LATS, Muscle.LOWER_BACK, Muscle.FOREARMS, Muscle.ABDUCTORS -> null
    }

/** Los músculos que hay detrás de una medida. */
val BodyMetric.musclesBehind: List<Muscle> get() = Muscle.entries.filter { it.measuredBy == this }

/** Un ejercicio y la serie de la que sale su máximo estimado. */
data class MuscleLift(val exercise: ExerciseReport, val set: WorkoutSetEntity, val max: Double, val givesRank: Boolean)

/** Todo lo que se sabe de un músculo. */
data class MuscleProfile(
    val muscle: Muscle,
    /** Null si todavía no tiene. */
    val rank: MuscleRank?,
    /** Las series de esta semana y su meta. */
    val week: GoalProgress,
    val lastDay: LocalDate?,
    /** Cómo se llamaba ese entreno. */
    val lastWorkout: String?,
    /** Lo medido con cinta, de lo más antiguo a lo más reciente. */
    val measures: List<BodyMeasurementEntity>,
    /** El que da el rango primero y, después, los de más peso. */
    val lifts: List<MuscleLift>,
    /** Las series de esta semana en cada parte; vacío si el músculo no se divide o no se ha tocado. */
    val parts: List<Pair<MusclePart, Float>>
)

fun muscleProfileOf(
    muscle: Muscle, reports: List<WorkoutReport>, goals: Map<Muscle, SetGoal>, series: Map<BodyMetric, List<BodyMeasurementEntity>>, board: RankBoard?, today: LocalDate
): MuscleProfile {
    val week = reports.trainedIn(today.weekStart())
    val last = reports.filter { (it.muscleWork.muscles[muscle] ?: 0f) >= 1f }.maxByOrNull { it.startTime }
    val rank = board?.get(muscle)
    return MuscleProfile(
        muscle, rank,
        week = GoalProgress(muscle, week.setsFor(muscle), goals[muscle] ?: SetGoals.suggested(muscle)),
        lastDay = last?.startTime?.toLocalDate(), lastWorkout = last?.name,
        measures = muscle.measuredBy?.let(series::get).orEmpty(),
        lifts = reports.filter { it.startTime.toLocalDate() > today.minusDays(Ranks.WINDOW_DAYS) }.flatMap { it.exercises }
            .mapNotNull { it.liftFor(muscle, board?.weight, rank?.lift?.exercise?.exerciseId) }
            .groupBy { it.exercise.exerciseId }.values.map { same -> same.maxBy { it.max } }
            .sortedWith(compareByDescending<MuscleLift> { it.givesRank }.thenByDescending { it.max }),
        parts = muscle.parts.map { it to week.setsFor(it) }.takeIf { all -> all.size > 1 && all.any { it.second > 0f } }.orEmpty()
    )
}

/** Null si no trabaja a fondo ese músculo o si no se puede saber lo que se levantó: sin [weight], las dominadas no dicen nada. */
private fun ExerciseReport.liftFor(muscle: Muscle, weight: Double?, ranked: String?): MuscleLift? {
    val standard = Ranks.standards[exerciseId]
    val isItsLift = if (standard != null) standard.muscle == muscle || work.muscles[muscle] == 1f else measure == Measure.WEIGHT && work.muscles[muscle] == 1f
    if (!isItsLift) return null
    val body = if (standard?.addsBody == true) weight ?: return null else 0.0
    val set = strongestSet(body) ?: return null
    return MuscleLift(this, set, estimatedMax(body) ?: return null, exerciseId == ranked)
}
