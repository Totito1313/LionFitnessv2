package com.schwarckstudio.lionfitness.data.model

/** Lo que se puede medir del cuerpo. El nombre se guarda en la base de datos: no se cambia. */
enum class BodyMetric(val unit: String, val max: Double) {
    WEIGHT("kg", 500.0),
    FAT("%", 100.0), MUSCLE("%", 100.0), WATER("%", 100.0),
    NECK("cm", 300.0), SHOULDERS("cm", 300.0), CHEST("cm", 300.0), ARM("cm", 300.0),
    WAIST("cm", 300.0), HIPS("cm", 300.0), THIGH("cm", 300.0), CALF("cm", 300.0);

    companion object {
        val COMPOSITION = listOf(FAT, MUSCLE, WATER)
        val PERIMETERS = entries.filter { it.unit == "cm" }
    }
}
