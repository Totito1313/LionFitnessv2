package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.model.SetType
import kotlinx.serialization.Serializable
import java.util.UUID
import com.schwarckstudio.lionfitness.data.model.Measure

/**
 * Represents a set being performed or completed in an active workout.
 */
@Serializable
data class ActiveWorkoutSet(
    val id: String = UUID.randomUUID().toString(),
    val exerciseId: String,
    val setNumber: Int,
    val type: SetType,
    val weight: Double?,
    val reps: Int?,
    val seconds: Int? = null,
    val meters: Double? = null,
    val rpe: Float? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    
    // Planning Data
    val targetWeight: Double? = null,
    /** Si el peso sale de un porcentaje del máximo de entrenamiento, cuál. */
    val percent: Int? = null,
    val targetReps: String? = null, // "8" or "8-12"
    val targetSeconds: Int? = null,
    val targetMeters: Double? = null,
    /** Rest planned after this set; null uses the one in Settings. */
    val restSeconds: Int? = null,
    
    // Achievements
    val isPersonalRecord: Boolean = false,
    
    // History
    val previousWeight: Double? = null,
    val previousReps: Int? = null,
    val previousSeconds: Int? = null,
    val previousMeters: Double? = null,

    /** Lo que se hizo en la serie de antes, hoy: de dónde partir si no hay plan ni última vez. */
    val carried: Mark? = null,

    /** Las repeticiones las contó el reloj y nadie las cambió después. */
    val countedByWatch: Boolean = false,
    /** El pulso al acabarla, si se llevaba el reloj. */
    val pulse: Int? = null
) {
    /** What to log when the set is completed: what the user typed or, failing that, the target, the last time or the set just done. */
    val weightToLog: Double get() = weight ?: targetWeight ?: previousWeight ?: carried?.weight ?: 0.0

    /** For a "8-12" target this is the lower bound. */
    val repsToLog: Int
        get() = reps ?: targetReps?.substringBefore('-')?.trim()?.toIntOrNull() ?: previousReps ?: carried?.reps ?: 0

    /** «8-12» o «8», como intervalo; null si la rutina no pide ninguna. */
    val askedReps: IntRange?
        get() {
            val ends = targetReps?.split('-')?.mapNotNull { it.trim().toIntOrNull() }?.takeIf { it.isNotEmpty() } ?: return null
            return ends.first()..maxOf(ends.first(), ends.last())
        }

    val secondsToLog: Int get() = seconds ?: targetSeconds ?: previousSeconds ?: carried?.seconds ?: 0
    val metersToLog: Double get() = meters ?: targetMeters ?: previousMeters ?: carried?.meters ?: 0.0

    /** Lo que se guarda al darla por hecha, según en qué se mida el ejercicio. */
    fun toLog(measure: Measure): Mark = when (measure) {
        Measure.WEIGHT, Measure.BODYWEIGHT -> Mark(weightToLog, repsToLog)
        Measure.TIME -> Mark(weightToLog, seconds = secondsToLog)
        Measure.DISTANCE -> Mark(seconds = secondsToLog.takeIf { it > 0 }, meters = metersToLog.takeIf { it > 0 })
    }

    /** Lo escrito hasta ahora, para cambiar una cifra sin tocar las demás. */
    val input: SetInput get() = SetInput(weight, reps, seconds, meters, rpe)
}
