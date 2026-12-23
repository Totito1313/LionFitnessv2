package com.schwarckstudio.lionfitness.data.local

import android.content.Context
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.readParts
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** Un estiramiento no cuenta como series de ningún músculo. */
const val STRETCHING = "stretching"

fun gifOnServer(id: String) = "${BuildConfig.SUPABASE_URL}/storage/v1/object/public/gifts/$id.gif"

/**
 * El catálogo del servidor trae músculos mal puestos y nombres traducidos por máquina. Aquí está lo que trabaja de verdad
 * cada uno, su nombre y cuáles repiten a otro. El archivo lo genera `scripts/build_server_exercises.py`.
 */
@Singleton
class ServerCatalog @Inject constructor(@ApplicationContext private val context: Context) {
    private val known: Map<String, ServerExercise> by lazy {
        context.assets.open("server_exercises.json").bufferedReader().use { Json.decodeFromString<List<ServerExercise>>(it.readText()) }.associateBy { it.id }
    }

    fun correct(exercise: ExerciseEntity): ExerciseEntity {
        val real = known[exercise.id] ?: return exercise
        val helpers = readParts(real.parts).keys.map { it.muscle }.distinct().filterNot { it.id == real.target }.map { it.id }
        return exercise.copy(
            name = if (exercise.language == "es") real.es else exercise.name,
            target = real.target,
            secondaryMuscles = if (real.parts.isEmpty()) exercise.secondaryMuscles else helpers,
            parts = real.parts.ifEmpty { null },
            compound = real.compound,
            sameAs = real.same,
            category = if (real.stretch) STRETCHING else exercise.category,
            measure = if (real.stretch) Measure.TIME else exercise.measure
        )
    }
}

@Serializable
private data class ServerExercise(
    val id: String, val es: String, val target: String, val parts: String, val compound: Boolean = false, val stretch: Boolean = false, val same: String? = null
)
