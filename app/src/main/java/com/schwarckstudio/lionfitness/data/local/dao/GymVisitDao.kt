package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GymVisitDao {
    @Query("SELECT * FROM gym_visits ORDER BY arrivedAt DESC")
    fun getAll(): Flow<List<GymVisitEntity>>

    @Upsert
    suspend fun save(visit: GymVisitEntity)

    @Query("DELETE FROM gym_visits WHERE arrivedAt = :arrivedAt")
    suspend fun delete(arrivedAt: Long)

    /** La hora de llegada dice cuál es: corregirla es cambiar una por otra. */
    @Transaction
    suspend fun replace(old: GymVisitEntity, new: GymVisitEntity) {
        if (old.arrivedAt != new.arrivedAt) delete(old.arrivedAt)
        save(new)
    }
}
