package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.Measure
import kotlinx.serialization.Serializable

/** Lo que se hizo en una serie. Según el ejercicio cuentan unas cifras u otras; las demás quedan vacías. */
@Serializable
data class Mark(val weight: Double = 0.0, val reps: Int = 0, val seconds: Int? = null, val meters: Double? = null) {
    /** No hay nada que guardar: faltan las repeticiones, el tiempo o la distancia. */
    val isEmpty: Boolean get() = reps <= 0 && (seconds ?: 0) <= 0 && (meters ?: 0.0) <= 0
}

/** Lo que la persona ha escrito en una serie. Null es que no ha tocado esa cifra. */
data class SetInput(val weight: Double? = null, val reps: Int? = null, val seconds: Int? = null, val meters: Double? = null, val rpe: Float? = null)

val WorkoutSetEntity.mark: Mark get() = Mark(weight, reps, timeDuration, distance)

/** La mejor de varias series del mismo ejercicio: más lejos, más peso, más tiempo o más repeticiones, en ese orden. */
val bestFirst: Comparator<Mark> = compareByDescending<Mark> { it.meters ?: 0.0 }
    .thenByDescending { it.weight }.thenByDescending { it.seconds ?: 0 }.thenByDescending { it.reps }

/** Cuándo una serie es un récord. */
object Records {
    /**
     * Qué serie de [sets] supera todo lo de [before], o null si ninguna. Como mucho una por ejercicio, y
     * ninguna la primera vez que se hace: no hay nada que batir.
     */
    fun find(measure: Measure, sets: List<Mark>, before: List<Mark>): Int? {
        if (before.isEmpty()) return null
        return sets.indices.filter { !sets[it].isEmpty && beats(measure, sets[it], before) }.minWithOrNull(compareBy(bestFirst) { sets[it] })
    }

    private fun beats(measure: Measure, mark: Mark, before: List<Mark>): Boolean = when (measure) {
        // Más kilos que nunca o, con esos mismos kilos, más repeticiones
        Measure.WEIGHT -> before.none { it.weight > mark.weight || (it.weight == mark.weight && it.reps >= mark.reps) }
        // Con el mismo lastre o más, nunca se habían hecho tantas (o aguantado tanto)
        Measure.BODYWEIGHT -> before.none { it.weight >= mark.weight && it.reps >= mark.reps }
        Measure.TIME -> before.none { it.weight >= mark.weight && (it.seconds ?: 0) >= (mark.seconds ?: 0) }
        // Más lejos que nunca. Sin distancia apuntada, más tiempo que nunca
        Measure.DISTANCE -> {
            val distances = before.mapNotNull { it.meters }.filter { it > 0 }
            if ((mark.meters ?: 0.0) > 0 && distances.isNotEmpty()) mark.meters!! > distances.max()
            else (mark.seconds ?: 0) > (before.maxOfOrNull { it.seconds ?: 0 } ?: 0)
        }
    }

    /** Las marcas que hay que batir: las que ninguna otra iguala a la vez en kilos y en repeticiones. */
    fun toBeat(before: List<Mark>): List<RecordLine> = before.filter { it.reps > 0 }.map { RecordLine(it.weight, it.reps) }.distinct()
        .let { all -> all.filter { one -> all.none { it != one && it.weight >= one.weight && it.reps >= one.reps } } }.sortedByDescending { it.weight }

    /**
     * Cuántas repeticiones hacen falta con [weight] para que sea récord, o null si con ese peso no puede serlo o no hay qué batir. Es lo
     * mismo que cuenta [find], al revés.
     */
    fun repsNeeded(measure: Measure, weight: Double, toBeat: List<RecordLine>): Int? {
        if (toBeat.isEmpty()) return null
        return when (measure) {
            Measure.WEIGHT -> toBeat.maxOf { it.weight }.let { top -> if (weight > top) 1 else if (weight < top) null else toBeat.filter { it.weight == top }.maxOf { it.reps } + 1 }
            Measure.BODYWEIGHT -> (toBeat.filter { it.weight >= weight }.maxOfOrNull { it.reps } ?: 0) + 1
            else -> null
        }
    }
}

/** Una marca guardada con lo justo para saber si se bate. */
@Serializable
data class RecordLine(val weight: Double, val reps: Int)
