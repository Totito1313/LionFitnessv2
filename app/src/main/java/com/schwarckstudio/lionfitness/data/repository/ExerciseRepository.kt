package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.mapper.toDomain
import com.schwarckstudio.lionfitness.data.remote.dto.ExerciseDto
import com.schwarckstudio.lionfitness.domain.model.Exercise
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExerciseRepository @Inject constructor(
    private val exerciseDao: ExerciseDao,
    private val supabase: SupabaseClient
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

    suspend fun syncExercisesIfNeeded(language: String) {
        val count = exerciseDao.getExerciseCount(language)
        if (count == 0) {
            fetchAndSaveExercises(language)
        }
    }

    private suspend fun fetchAndSaveExercises(language: String) {
        val tableName = if (language == "es") "exercises_es" else "exercises_en"
        try {
            val exercisesDto = supabase.postgrest.from(tableName)
                .select()
                .decodeList<ExerciseDto>()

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
        } catch (e: Exception) {
            e.printStackTrace()
            // Handle error (log, show message, etc.)
        }
    }
}
