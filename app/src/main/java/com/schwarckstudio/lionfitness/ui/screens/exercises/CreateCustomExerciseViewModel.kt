package com.schwarckstudio.lionfitness.ui.screens.exercises

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.model.Exercise
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import com.schwarckstudio.lionfitness.data.model.Measure

data class ExerciseDraft(
    val name: String = "",
    val muscle: MuscleGroup? = null,
    /** Como lo guarda el catálogo ("barbell"). */
    val equipment: String? = null,
    val level: Difficulty? = null,
    /** Null mientras no se elija: entonces se deduce del equipo. */
    val measure: Measure? = null,
    /** Un paso por línea. */
    val instructions: String = "",
    val photo: Uri? = null,
    val isSaving: Boolean = false
) {
    val measureToSave: Measure get() = Measure.of(measure, muscle?.id.orEmpty(), equipment.orEmpty())
}

@HiltViewModel
class CreateCustomExerciseViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _draft = MutableStateFlow(ExerciseDraft())
    val draft: StateFlow<ExerciseDraft> = _draft.asStateFlow()

    fun edit(change: ExerciseDraft.() -> ExerciseDraft) = _draft.update(change)

    /** El ViewModel sobrevive a la pantalla: cada ejercicio nuevo empieza en blanco. */
    fun reset() {
        _draft.value = ExerciseDraft()
    }

    fun save(onSaved: (id: String) -> Unit) {
        val draft = _draft.value
        val muscle = draft.muscle
        if (draft.isSaving || draft.name.isBlank() || muscle == null) return
        _draft.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            exerciseRepository.upsertExercise(
                Exercise(
                    id = id,
                    name = draft.name.trim(),
                    bodyPart = muscle.id,
                    equipment = draft.equipment ?: "other",
                    target = muscle.id,
                    gifUrl = null,
                    secondaryMuscles = emptyList(),
                    instructions = draft.instructions.lines().map { it.trim() }.filter { it.isNotEmpty() },
                    category = "custom",
                    description = null,
                    difficulty = draft.level?.name?.lowercase().orEmpty(),
                    // La lista solo enseña los del idioma en uso
                    language = settingsRepository.language.first(),
                    isCustom = true,
                    measure = draft.measureToSave,
                    localMediaPath = draft.photo?.let { savePhoto(id, it) }
                )
            )
            reset()
            onSaved(id)
        }
    }

    /** Se copia: el permiso sobre la foto elegida se pierde al cerrar la app. */
    private suspend fun savePhoto(id: String, photo: Uri): String? = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "custom_exercises/$id")
        file.parentFile?.mkdirs()
        runCatching {
            context.contentResolver.openInputStream(photo)!!.use { input -> file.outputStream().use(input::copyTo) }
            file.absolutePath
        }.getOrNull()
    }
}
