package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Algo que la persona toma, cuánto y a qué horas. [substanceId]: el del catálogo, o null si lo escribió ella. [times]: minutos desde medianoche, separados por comas.
 * [days]: un bit por día, el lunes el primero. Se queda en el teléfono: no sube a la nube.
 */
@Entity(tableName = "supplement_plans")
data class SupplementPlanEntity(
    @PrimaryKey val id: String, val substanceId: String?, val name: String, val amount: Double, val unit: String, val times: String, val days: Int, val remind: Boolean, val startedOn: Long
)

/** Una toma hecha. Lleva su nombre y su cantidad: cambiar o borrar el plan no cambia lo que ya se tomó. [minute]: la hora a la que tocaba. */
@Entity(tableName = "supplement_intakes", indices = [Index("day")])
data class SupplementIntakeEntity(
    @PrimaryKey val id: String, val planId: String?, val substanceId: String?, val name: String, val amount: Double, val unit: String, val day: Long, val minute: Int, val takenAt: Long
)
