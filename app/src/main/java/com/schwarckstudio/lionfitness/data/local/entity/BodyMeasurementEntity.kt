package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import com.schwarckstudio.lionfitness.data.model.BodyMetric

/** Una medida de un día. Volver a medir el mismo día la reemplaza. */
@Entity(tableName = "body_measurements", primaryKeys = ["metric", "day"])
data class BodyMeasurementEntity(
    val metric: BodyMetric,
    /** Días desde 1970 (`LocalDate.toEpochDay`): una medida es de un día, no de una hora. */
    val day: Long,
    val value: Double,
    /** De dónde salió, si no lo escribió la persona: un reloj o una báscula, por Health Connect. */
    val source: String? = null
)
