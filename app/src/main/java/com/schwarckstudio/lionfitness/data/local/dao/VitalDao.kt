package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.VitalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalDao {
    @Query("SELECT * FROM vitals ORDER BY day")
    fun getAll(): Flow<List<VitalEntity>>

    @Upsert
    suspend fun save(vitals: List<VitalEntity>)
}
