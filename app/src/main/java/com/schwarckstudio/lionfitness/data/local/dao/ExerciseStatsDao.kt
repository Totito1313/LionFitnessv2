package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.*
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseStatsDao {
    @Query("SELECT * FROM exercise_stats")
    fun getAllStats(): Flow<List<ExerciseStatsEntity>>

    @Query("SELECT * FROM exercise_stats WHERE exerciseId = :exerciseId")
    fun getStatsByExerciseId(exerciseId: String): Flow<ExerciseStatsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: ExerciseStatsEntity)

    @Update
    suspend fun updateStats(stats: ExerciseStatsEntity)

    @Delete
    suspend fun deleteStats(stats: ExerciseStatsEntity)

    @Query("SELECT ghostData FROM exercise_stats WHERE exerciseId = :exerciseId")
    suspend fun getGhostData(exerciseId: String): String?
}
