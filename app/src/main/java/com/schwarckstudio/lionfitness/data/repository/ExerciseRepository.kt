package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.mapper.toDomain
import com.schwarckstudio.lionfitness.data.mapper.toEntity
import com.schwarckstudio.lionfitness.data.remote.dto.ExerciseDto
import com.schwarckstudio.lionfitness.domain.model.Exercise
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

import io.github.jan.supabase.storage.storage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class ExerciseRepository @Inject constructor(
    private val exerciseDao: ExerciseDao,
    private val supabase: SupabaseClient,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) {

    fun getExercises(language: String): Flow<List<Exercise>> {
        return exerciseDao.getExercises(language).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun searchExercises(query: String, language: String): Flow<List<Exercise>> {
        return exerciseDao.searchExercises(query, language).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getExerciseById(id: String): Flow<Exercise?> {
        return exerciseDao.getExerciseById(id).map { it?.toDomain() }
    }

    suspend fun upsertExercise(exercise: Exercise) {
        // We use the toEntity mapper here
        exerciseDao.upsertExercise(exercise.toEntity())
    }

    suspend fun syncExercisesIfNeeded(language: String) {
        val tableName = if (language == "es") "exercises_es" else "exercises_en"
        val localCount = exerciseDao.getExerciseCount(language)
        
        try {
            val remoteCount = supabase.postgrest.from(tableName).select {
                count(io.github.jan.supabase.postgrest.query.Count.EXACT)
                head = true
            }.countOrNull() ?: 0
            if (remoteCount != localCount.toLong()) {
                fetchAndSaveExercises(language)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback: If network fails, we stick with local data

        }
        
        // Trigger background download of missing GIFs
        downloadMissingGifs(language)
    }

    suspend fun downloadMissingGifs(language: String) {
        withContext(Dispatchers.IO) {
            try {
                val missing = exerciseDao.getExercisesWithoutMedia(language)
                if (missing.isEmpty()) return@withContext

                val storage = supabase.storage.from("gifts")
                val exercisesDir = File(context.filesDir, "exercises")
                if (!exercisesDir.exists()) exercisesDir.mkdirs()

                missing.forEach { exercise ->
                    try {
                        val fileName = "${exercise.id}.gif"
                        val file = File(exercisesDir, fileName)
                        
                        // Download if not exists locally or if forcing update (though here we only check missing in DB)
                        // If file exists but DB says missing, we just update DB.
                        if (!file.exists()) {
                            val bytes = storage.downloadPublic(fileName)
                            file.writeBytes(bytes)
                        }
                        
                        // Update DB
                        exerciseDao.upsertExercise(exercise.copy(localMediaPath = file.absolutePath))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun fetchAndSaveExercises(language: String) {
        val tableName = if (language == "es") "exercises_es" else "exercises_en"
        val pageSize = 1000L
        var offset = 0L
        
        try {
            while (true) {
                // Fetch paginated data
                val exercisesDto = supabase.postgrest.from(tableName).select {
                    range(offset, offset + pageSize - 1)
                }.decodeList<ExerciseDto>()
                
                if (exercisesDto.isNotEmpty()) {
                     val exercisesEntity = exercisesDto.map { dto ->
                        ExerciseEntity(
                            id = dto.id,
                            name = dto.name ?: "",
                            bodyPart = dto.bodyPart ?: "",
                            equipment = dto.equipment ?: "",
                            target = dto.target ?: "",
                            gifUrl = dto.gifUrl,
                            secondaryMuscles = dto.secondaryMuscles ?: emptyList(),
                            instructions = dto.instructions ?: emptyList(),
                            category = dto.category ?: "",
                            description = dto.description,
                            difficulty = dto.difficulty ?: "",
                            language = language
                        )
                    }
                    exerciseDao.upsertExercises(exercisesEntity)
                }

                // If we fetched fewer items than requested, we reached the end
                if (exercisesDto.size < pageSize) {
                    break
                }
                
                offset += pageSize
            }

        } catch (e: Exception) {
            e.printStackTrace()
            // Handle error (log, show message, etc.)
        }
    }
}
