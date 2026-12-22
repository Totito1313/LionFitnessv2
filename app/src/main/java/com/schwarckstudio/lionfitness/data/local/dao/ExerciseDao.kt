package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Upsert
    suspend fun upsertExercises(exercises: List<ExerciseEntity>)

    @Upsert
    suspend fun upsertExercise(exercise: ExerciseEntity)

    @Query("SELECT * FROM exercises WHERE language = :language ORDER BY name ASC")
    fun getExercises(language: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE language = :language AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchExercises(query: String, language: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getExerciseById(id: String): Flow<ExerciseEntity?>

    @Query("SELECT COUNT(*) FROM exercises WHERE language = :language AND isCustom = 0")
    suspend fun getExerciseCount(language: String): Int

    @Query("SELECT * FROM exercises WHERE isCustom = 0 AND localMediaPath IS NULL AND language = :language")
    suspend fun getExercisesWithoutMedia(language: String): List<ExerciseEntity>
}
