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

    /** Pone al día el catálogo sin perder lo que la persona añadió a cada ejercicio: su nota, su imagen descargada, si es favorito y cómo se cuenta. */
    @Transaction
    suspend fun refreshCatalog(exercises: List<ExerciseEntity>) {
        exercises.chunked(500).forEach { chunk ->
            val known = getExercisesByIds(chunk.map { it.id }).associateBy { it.id }
            val changed = chunk
                .map { new -> known[new.id]?.let { new.copy(userNotes = it.userNotes, localMediaPath = it.localMediaPath, isFavorite = it.isFavorite, loadRule = it.loadRule, trainingMax = it.trainingMax) } ?: new }
                .filter { it != known[it.id] }
            if (changed.isNotEmpty()) upsertExercises(changed)
        }
    }

    @Query("SELECT * FROM exercises WHERE id IN (:ids)")
    suspend fun getExercisesByIds(ids: List<String>): List<ExerciseEntity>

    /**
     * El catálogo en un idioma y, en cualquiera, los ejercicios creados por la persona. Primero estos y los que
     * vienen con la app ("lf_"), revisados a mano; después los del servidor. Los repetidos no salen, salvo los favoritos.
     */
    @Query("""
        SELECT * FROM exercises
        WHERE (isCustom = 1 OR language = :language) AND (sameAs IS NULL OR isFavorite = 1)
        ORDER BY (isCustom = 0 AND substr(id, 1, 3) != 'lf_'), name ASC
    """)
    fun getExercises(language: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE isCustom = 0 AND substr(id, 1, 3) != 'lf_'")
    suspend fun getServerExercises(): List<ExerciseEntity>

    @Query("UPDATE exercises SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE exercises SET trainingMax = :kilos WHERE id = :id")
    suspend fun setTrainingMax(id: String, kilos: Double?)

    @Query("UPDATE exercises SET loadRule = :rule WHERE id = :id")
    suspend fun setLoadRule(id: String, rule: String?)

    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getExerciseById(id: String): Flow<ExerciseEntity?>

    @Query("SELECT COUNT(*) FROM exercises WHERE language = :language AND isCustom = 0 AND substr(id, 1, 3) != 'lf_'")
    suspend fun getExerciseCount(language: String): Int

    @Query("SELECT * FROM exercises WHERE isCustom = 0 AND substr(id, 1, 3) != 'lf_' AND localMediaPath IS NULL AND language = :language")
    suspend fun getExercisesWithoutMedia(language: String): List<ExerciseEntity>
}
