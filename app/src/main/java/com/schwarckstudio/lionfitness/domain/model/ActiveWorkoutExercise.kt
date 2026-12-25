package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.bodyWork
import kotlinx.serialization.Serializable

/**
 * Represents an exercise within an active workout, containing its sets.
 */
@Serializable
data class ActiveWorkoutExercise(
    val exerciseId: String,
    val exerciseName: String,
    val exerciseImageUrl: String? = null,
    val localMediaPath: String? = null,
    /** El músculo principal, como lo nombra el catálogo. */
    val target: String? = null,
    /** Qué partes de cada músculo trabaja, si se sabe. */
    val parts: String? = null,
    val measure: Measure = Measure.WEIGHT,
    val sets: List<ActiveWorkoutSet> = emptyList(),
    val note: String? = null,
    /** Los ejercicios seguidos con el mismo grupo se hacen en superserie: una serie de cada uno y luego el descanso. */
    val supersetId: String? = null,
    /** Qué peso probar hoy, hasta que se usa o se descarta. */
    val nextLoad: NextLoad? = null,
    /** Cuándo fue la vez de la que salen los `previous` de sus series. */
    val previousAt: Long? = null,
    /** Con qué se hace, como lo dice el catálogo. */
    val equipment: String? = null,
    /** Lo que hay que batir para que una serie sea récord. */
    val toBeat: List<RecordLine> = emptyList(),
    val loadRule: String? = null,
    /** Si se hace por tiempo, cómo: ver [Interval]. En una superserie lo lleva el primero. */
    val timing: String? = null
) {
    val interval: Interval? get() = Interval.read(timing)

    val load: LoadRule get() = LoadRule.of(loadRule, exerciseId, exerciseName, equipment.orEmpty(), measure)
    val work: BodyWork get() = bodyWork(target, parts = parts)
    val completedSets: Int get() = sets.count { it.isCompleted }
    val isCompleted: Boolean get() = sets.isNotEmpty() && sets.all { it.isCompleted }
    val nextSetIndex: Int? get() = sets.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
}
