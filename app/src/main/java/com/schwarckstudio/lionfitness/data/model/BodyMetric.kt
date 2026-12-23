package com.schwarckstudio.lionfitness.data.model

enum class BodySide { Left, Right }

/**
 * Lo que se puede medir del cuerpo. El nombre se guarda: no se cambia. Los sitios que son dos se pueden medir juntos o cada lado
 * por su cuenta: entonces [whole] es el sitio y [side] el lado.
 */
enum class BodyMetric(val unit: String, val max: Double, val whole: BodyMetric? = null, val side: BodySide? = null) {
    WEIGHT("kg", 500.0),
    FAT("%", 100.0), MUSCLE("%", 100.0), WATER("%", 100.0),
    NECK("cm", 300.0), SHOULDERS("cm", 300.0), CHEST("cm", 300.0), ARM("cm", 300.0),
    WAIST("cm", 300.0), HIPS("cm", 300.0), THIGH("cm", 300.0), CALF("cm", 300.0),
    ARM_LEFT("cm", 300.0, ARM, BodySide.Left), ARM_RIGHT("cm", 300.0, ARM, BodySide.Right),
    THIGH_LEFT("cm", 300.0, THIGH, BodySide.Left), THIGH_RIGHT("cm", 300.0, THIGH, BodySide.Right),
    CALF_LEFT("cm", 300.0, CALF, BodySide.Left), CALF_RIGHT("cm", 300.0, CALF, BodySide.Right);

    /** El izquierdo y el derecho; vacío si el sitio es uno. */
    val sides: List<BodyMetric> get() = entries.filter { it.whole == this }

    companion object {
        val COMPOSITION = listOf(FAT, MUSCLE, WATER)
        val PERIMETERS = entries.filter { it.unit == "cm" && it.whole == null }
    }
}
