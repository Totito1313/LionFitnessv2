package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.local.STRETCHING
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.bodyWork

data class Exercise(
    val id: String,
    val name: String,
    val bodyPart: String,
    val equipment: String,
    val target: String,
    val gifUrl: String?,
    val secondaryMuscles: List<String>,
    val instructions: List<String>,
    val category: String,
    val description: String?,
    val difficulty: String,
    val language: String,
    val isCustom: Boolean = false,
    val userNotes: String? = null,
    val localMediaPath: String? = null,
    val measure: Measure = Measure.WEIGHT,
    /** Qué partes de cada músculo trabaja; null si no se sabe. */
    val parts: String? = null,
    /** Si mueve más de una articulación; null si no se sabe. */
    val compound: Boolean? = null,
    val isFavorite: Boolean = false,
    /** El que ya enseña esto mismo, si está repetido. */
    val sameAs: String? = null,
    /** Cómo se cuentan sus kilos, si la persona lo cambió. */
    val loadRule: String? = null,
    /** Lo que la persona dijo que es su máximo de entrenamiento, en kilos. */
    val trainingMax: Double? = null
) {
    /** Cuánto se mueve de verdad con lo que se apunta. */
    val load: LoadRule by lazy(LazyThreadSafetyMode.PUBLICATION) { LoadRule.of(loadRule, id, name, equipment, measure) }

    val isStretch: Boolean get() = category == STRETCHING

    /** Lo que se estira, si es un estiramiento: no trabaja nada, pero hay que decir dónde se nota. */
    val stretched: BodyWork by lazy(LazyThreadSafetyMode.PUBLICATION) { if (isStretch) bodyWork(target, bodyPart, secondaryMuscles, parts) else BodyWork() }

    /** Lo que trabaja en una serie. Se lee una vez: elegir una rutina lo mira miles de veces. */
    val work: BodyWork by lazy(LazyThreadSafetyMode.PUBLICATION) { if (isStretch) BodyWork() else bodyWork(target, bodyPart, secondaryMuscles, parts) }
}
