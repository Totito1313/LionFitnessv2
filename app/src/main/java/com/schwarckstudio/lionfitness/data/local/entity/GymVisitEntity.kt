package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un rato en el gimnasio. Sin [leftAt], aún se está allí o se olvidó apuntar la salida. */
@Entity(tableName = "gym_visits")
data class GymVisitEntity(@PrimaryKey val arrivedAt: Long, val leftAt: Long? = null)
