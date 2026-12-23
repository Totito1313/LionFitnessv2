package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import kotlinx.coroutines.flow.Flow

/** Lo que la persona cuenta de sí misma: sus notas y sus fotos. */
@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY day DESC, updatedAt DESC")
    fun getEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE sessionId = :sessionId")
    fun getEntriesOf(sessionId: String): Flow<List<JournalEntryEntity>>

    @Upsert
    suspend fun saveEntries(entries: List<JournalEntryEntity>)

    @Query("DELETE FROM journal_entries WHERE id IN (:ids)")
    suspend fun deleteEntries(ids: List<String>)

    /** Guardar y quitar a la vez: o se hace todo o nada. */
    @Transaction
    suspend fun replace(save: List<JournalEntryEntity>, delete: List<String>) {
        saveEntries(save)
        deleteEntries(delete)
    }

    @Query("SELECT * FROM progress_photos ORDER BY day, id")
    fun getPhotos(): Flow<List<ProgressPhotoEntity>>

    @Upsert
    suspend fun savePhoto(photo: ProgressPhotoEntity)

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun deletePhoto(id: String)
}
