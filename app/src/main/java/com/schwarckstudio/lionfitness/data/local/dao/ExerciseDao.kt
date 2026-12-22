package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Upsert
    suspend fun upsertExercises(exercises: List<ExerciseEntity>)

    @Upsert
    suspend fun upsertExercise(exercise: ExerciseEntity)

    /** Pone al día el catálogo sin perder lo que la persona añadió a cada ejercicio: su nota y su imagen descargada. */
    @Transaction
    suspend fun refreshCatalog(exercises: List<ExerciseEntity>) {
        exercises.chunked(500).forEach { chunk ->
            val known = getExercisesByIds(chunk.map { it.id }).associateBy { it.id }
            val changed = chunk
                .map { new -> known[new.id]?.let { new.copy(userNotes = it.userNotes, localMediaPath = it.localMediaPath) } ?: new }
                .filter { it != known[it.id] }
            if (changed.isNotEmpty()) upsertExercises(changed)
        }
    }

    @Query("SELECT * FROM exercises WHERE id IN (:ids)")
    suspend fun getExercisesByIds(ids: List<String>): List<ExerciseEntity>

    /**
     * El catálogo en un idioma y, en cualquiera, los ejercicios creados por la persona. Los que vienen con la
     * app ("lf_") se apartan cuando ya se bajó el catálogo del servidor: tendría cada ejercicio dos veces.
     */
    @Query("""
        SELECT * FROM exercises
        WHERE isCustom = 1 OR (language = :language AND (
            substr(id, 1, 3) != 'lf_'
            OR NOT EXISTS (SELECT 1 FROM exercises WHERE language = :language AND isCustom = 0 AND substr(id, 1, 3) != 'lf_')
        ))
        ORDER BY name ASC
    """)
    fun getExercises(language: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getExerciseById(id: String): Flow<ExerciseEntity?>

    @Query("SELECT COUNT(*) FROM exercises WHERE language = :language AND isCustom = 0 AND substr(id, 1, 3) != 'lf_'")
    suspend fun getExerciseCount(language: String): Int

    @Query("SELECT * FROM exercises WHERE isCustom = 0 AND substr(id, 1, 3) != 'lf_' AND localMediaPath IS NULL AND language = :language")
    suspend fun getExercisesWithoutMedia(language: String): List<ExerciseEntity>
}
