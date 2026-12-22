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
import com.schwarckstudio.lionfitness.data.model.Measure

/** Un ejercicio que llega dentro de una rutina compartida y puede no estar en este teléfono. */
data class MissingExercise(val id: String, val name: String, val measure: Measure? = null)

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

    /** El catálogo entero, en cualquier idioma: para ponerle nombre a lo que ya se entrenó. */
    fun getAllExercises(): Flow<List<Exercise>> = exerciseDao.getAllExercises().map { list -> list.map { it.toDomain() } }

    fun getExerciseById(id: String): Flow<Exercise?> {
        return exerciseDao.getExerciseById(id).map { it?.toDomain() }
    }

    suspend fun upsertExercise(exercise: Exercise) {
        // We use the toEntity mapper here
        exerciseDao.upsertExercise(exercise.toEntity())
    }

    /**
     * Una rutina compartida puede traer ejercicios que aquí no existen (los creó quien la compartió): se
     * añaden como propios, con su nombre, para que la rutina quede completa.
     */
    suspend fun addMissing(exercises: List<MissingExercise>, language: String) {
        val known = exerciseDao.getExercisesByIds(exercises.map { it.id }).map { it.id }.toSet()
        exerciseDao.upsertExercises(exercises.filter { it.id !in known }.map { (id, name, measure) ->
            ExerciseEntity(
                id = id, name = name, bodyPart = "other", equipment = "other", target = "other", gifUrl = null, secondaryMuscles = emptyList(),
                instructions = emptyList(), category = "strength", description = null, difficulty = "", language = language, isCustom = true,
                measure = measure
            )
        })
    }

    /**
     * Baja el catálogo del servidor si cambió. Las imágenes no: son unos 300 MB. Cada una se carga al verla, y
     * quien las quiera sin conexión las baja en Ajustes.
     */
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
    }

    suspend fun downloadMissingGifs(
        language: String,
        onProgress: ((progress: Float, current: Int, total: Int) -> Unit)? = null
    ) {
        withContext(Dispatchers.IO) {
            try {
                val missing = exerciseDao.getExercisesWithoutMedia(language)
                val total = missing.size
                android.util.Log.d("DEBUG_GIF", "Download - Missing count: $total for language: $language")
                
                if (missing.isEmpty()) {
                    onProgress?.invoke(1f, 0, 0)
                    return@withContext
                }

                val exercisesDir = File(context.filesDir, "exercises")
                if (!exercisesDir.exists()) exercisesDir.mkdirs()

                missing.forEachIndexed { index, exercise ->
                    try {
                        val fileName = "${exercise.id}.gif"
                        val file = File(exercisesDir, fileName)
                        
                        if (!file.exists()) {
                            android.util.Log.d("DEBUG_GIF", "Download - Attempting download for: $fileName")
                            
                            var success = false
                            
                            // Method 1: Supabase Storage (Preferred)
                            try {
                                val storage = supabase.storage.from("gifts")
                                val bytes = storage.downloadPublic(fileName)
                                file.writeBytes(bytes)
                                success = true
                                android.util.Log.d("DEBUG_GIF", "Download - [Supabase] Saved: $fileName")
                            } catch (e: Exception) {
                                android.util.Log.w("DEBUG_GIF", "Download - [Supabase] Failed for $fileName: ${e.message}. Trying fallback...")
                            }
                            
                            // Method 2: Manual Fallback (If Supabase DNS/Ktor fails)
                            if (!success) {
                                try {
                                    val fallbackUrl = "https://piwqnjuzludqpsmevxjc.supabase.co/storage/v1/object/public/gifts/$fileName"
                                    val connection = java.net.URL(fallbackUrl).openConnection() as java.net.HttpURLConnection
                                    connection.connectTimeout = 30000
                                    connection.readTimeout = 30000
                                    
                                    if (connection.responseCode == 200) {
                                        val bytes = connection.inputStream.readBytes()
                                        file.writeBytes(bytes)
                                        success = true
                                        android.util.Log.d("DEBUG_GIF", "Download - [Fallback] Saved: $fileName")
                                    } else {
                                        android.util.Log.e("DEBUG_GIF", "Download - [Fallback] Error ${connection.responseCode} for $fileName")
                                    }
                                    connection.disconnect()
                                } catch (e: Exception) {
                                    android.util.Log.e("DEBUG_GIF", "Download - [Fallback] CRITICAL ERROR for $fileName: ${e.message}")
                                }
                            }
                        } else {
                            // File already exists locally, but DB doesn't have the path
                            android.util.Log.d("DEBUG_GIF", "Download - File already exists: ${file.absolutePath}")
                        }
                        
                        // Update DB if we have a file now
                        if (file.exists()) {
                            android.util.Log.d("DEBUG_GIF", "Download - Updating DB for ID: ${exercise.id}")
                            exerciseDao.upsertExercise(exercise.copy(localMediaPath = file.absolutePath))
                        }
                    } catch (e: Throwable) {
                        // Use Throwable to catch EVERYTHING and prevent app crash
                        android.util.Log.e("DEBUG_GIF", "Download - UNEXPECTED ERROR for ID: ${exercise.id}: ${e.message}")
                    } finally {
                        // Always report progress
                        val current = index + 1
                        val progress = current.toFloat() / total
                        onProgress?.invoke(progress, current, total)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("DEBUG_GIF", "Download - Global process failed: ${e.message}")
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
                    exerciseDao.refreshCatalog(exercisesEntity)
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
