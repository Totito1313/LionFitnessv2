package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.SyncChangeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SyncStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {
    @Query("SELECT * FROM sync_changes ORDER BY seq LIMIT :limit")
    suspend fun getChanges(limit: Int): List<SyncChangeEntity>

    @Query("SELECT * FROM sync_changes WHERE kind = :kind AND itemId = :itemId")
    suspend fun getChange(kind: String, itemId: String): SyncChangeEntity?

    /** Cuánto queda por subir. */
    @Query("SELECT COUNT(*) FROM sync_changes")
    fun countChanges(): Flow<Int>

    @Query("DELETE FROM sync_changes WHERE seq IN (:seqs)")
    suspend fun forget(seqs: List<Long>)

    @Query("SELECT value FROM sync_state WHERE name = :name")
    suspend fun getState(name: String): String?

    @Upsert
    suspend fun setState(state: SyncStateEntity)

    @Query("DELETE FROM sync_state WHERE name = :name")
    suspend fun clearState(name: String)
}
