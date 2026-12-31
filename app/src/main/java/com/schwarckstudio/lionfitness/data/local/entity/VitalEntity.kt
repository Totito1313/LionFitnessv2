package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import com.schwarckstudio.lionfitness.data.model.Vital

/** Lo de un día, en días desde 1970. Lo dormido es del día en que uno se despierta. [source]: qué app lo midió. */
@Entity(tableName = "vitals", primaryKeys = ["vital", "day"])
data class VitalEntity(val vital: Vital, val day: Long, val value: Double, val source: String)
