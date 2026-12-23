package com.schwarckstudio.lionfitness.data.local

import android.content.Context
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import com.schwarckstudio.lionfitness.data.model.Measure

/** Con esto empiezan los ids de los ejercicios que vienen con la app. Las consultas de [ExerciseDao] lo repiten. */
const val BUNDLED_PREFIX = "lf_"

/**
 * Los ejercicios que vienen con la app: se puede entrenar desde el primer minuto, sin cuenta ni conexión.
 * El archivo lo genera `scripts/build_exercise_catalog.py`. Los del servidor van detrás (ver [ExerciseDao.getExercises]).
 */
@Singleton
class BundledCatalog @Inject constructor(
    private val exerciseDao: ExerciseDao,
    private val serverCatalog: ServerCatalog,
    @ApplicationContext private val context: Context
) {
    /** Los deja en la base de datos en [language]. Lo que la persona les añadió (sus notas) se respeta. */
    suspend fun install(language: String) = withContext(Dispatchers.IO) {
        exerciseDao.refreshCatalog(read().map { it.toEntity(language) })
        // Los que ya se habían bajado del servidor también aprenden lo que trabajan de verdad
        exerciseDao.refreshCatalog(exerciseDao.getServerExercises().map(serverCatalog::correct))
    }

    private fun read(): List<BundledExercise> = context.assets.open("exercises.json").bufferedReader().use { Json.decodeFromString(it.readText()) }
}

@Serializable
private data class BundledExercise(
    val id: String,
    val es: String,
    val en: String,
    val bodyPart: String,
    val target: String,
    val equipment: String,
    val secondary: List<String>,
    val parts: String,
    val difficulty: String,
    val category: String,
    val measure: Measure,
    val compound: Boolean,
    /** El GIF del servidor que lo enseña. Null si no hay ninguno igual. */
    val gif: String? = null,
    val stepsEs: List<String>,
    val stepsEn: List<String>
) {
    fun toEntity(language: String): ExerciseEntity {
        val inSpanish = language == "es"
        return ExerciseEntity(
            id = id,
            name = if (inSpanish) es else en,
            bodyPart = bodyPart,
            equipment = equipment,
            target = target,
            gifUrl = gif?.let(::gifOnServer),
            secondaryMuscles = secondary,
            instructions = if (inSpanish) stepsEs else stepsEn,
            category = category,
            description = null,
            difficulty = difficulty,
            language = language,
            measure = measure,
            parts = parts.ifEmpty { null },
            compound = compound
        )
    }
}
