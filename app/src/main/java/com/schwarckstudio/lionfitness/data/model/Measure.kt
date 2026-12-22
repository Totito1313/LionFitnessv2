package com.schwarckstudio.lionfitness.data.model

import com.schwarckstudio.lionfitness.util.inLanguage

/** En qué se miden las series de un ejercicio: qué se pregunta al hacerlas y qué cuenta como mejorar. */
enum class Measure(private val es: String, private val en: String) {
    /** Kilos y repeticiones. */
    WEIGHT("Peso y repeticiones", "Weight and reps"),
    /** Repeticiones con el peso del cuerpo. Los kilos, si hay, son lastre. */
    BODYWEIGHT("Solo repeticiones", "Reps only"),
    /** Aguantar: una plancha. Los kilos, si hay, son lastre. */
    TIME("Tiempo", "Time"),
    /** Kilómetros y tiempo: correr, remar, pedalear. */
    DISTANCE("Distancia y tiempo", "Distance and time");

    val label: String get() = inLanguage(es, en)
    /** Con cuántas series empieza un ejercicio nuevo: correr se hace de una vez. */
    val usualSets: Int get() = if (this == DISTANCE) 1 else 3
    val hasReps: Boolean get() = this == WEIGHT || this == BODYWEIGHT

    companion object {
        /** [saved] manda. El catálogo del servidor no lo dice: se deduce de la parte del cuerpo y el equipo. */
        fun of(saved: Measure?, bodyPart: String, equipment: String): Measure = saved ?: when {
            bodyPart == "cardio" -> if (equipment in DISTANCE_EQUIPMENT) DISTANCE else TIME
            equipment in NO_LOAD -> BODYWEIGHT
            else -> WEIGHT
        }

        // Sin kilos que elegir. "weighted" es con lastre: las repeticiones siguen mandando
        private val NO_LOAD = setOf(
            "body weight", "weighted", "assisted", "band", "resistance band", "suspension", "stability ball", "bosu ball", "wheel roller", "roller"
        )
        private val DISTANCE_EQUIPMENT = setOf("treadmill", "stationary bike", "elliptical machine", "rowing machine", "skierg machine")
    }
}
