package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyDao {
    @Query("SELECT * FROM body_measurements ORDER BY day")
    fun getAll(): Flow<List<BodyMeasurementEntity>>

    @Upsert
    suspend fun save(measurements: List<BodyMeasurementEntity>)

    @Query("DELETE FROM body_measurements WHERE metric IN (:metrics) AND day = :day")
    suspend fun delete(metrics: List<BodyMetric>, day: Long)
}
