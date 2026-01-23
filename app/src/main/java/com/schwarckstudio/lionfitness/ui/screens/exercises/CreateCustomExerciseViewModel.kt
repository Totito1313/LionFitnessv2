package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateCustomExerciseViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _muscle = MutableStateFlow("")
    val muscle: StateFlow<String> = _muscle.asStateFlow()

    private val _equipment = MutableStateFlow("")
    val equipment: StateFlow<String> = _equipment.asStateFlow()

    private val _level = MutableStateFlow("")
    val level: StateFlow<String> = _level.asStateFlow()

    private val _instructions = MutableStateFlow("")
    val instructions: StateFlow<String> = _instructions.asStateFlow()

    private val _mediaUri = MutableStateFlow<String?>(null)
    val mediaUri: StateFlow<String?> = _mediaUri.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun onNameChange(newValue: String) {
        _name.value = newValue
    }

    fun onMuscleChange(newValue: String) {
        _muscle.value = newValue
    }

    fun onEquipmentChange(newValue: String) {
        _equipment.value = newValue
    }

    fun onLevelChange(newValue: String) {
        _level.value = newValue
    }

    fun onInstructionsChange(newValue: String) {
        _instructions.value = newValue
    }

    fun onMediaSelected(uri: String?) {
        _mediaUri.value = uri
    }

    fun saveExercise(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val newExercise = Exercise(
                    id = UUID.randomUUID().toString(),
                    name = _name.value,
                    bodyPart = _muscle.value.lowercase(), 
                    equipment = _equipment.value.lowercase(),
                    target = _muscle.value.lowercase(), // Default target to bodyPart for now
                    difficulty = _level.value.ifEmpty { "beginner" },
                    instructions = listOf(_instructions.value),
                    language = "es", // Defaulting to Spanish context
                    // Default values for required fields
                    gifUrl = null,
                    secondaryMuscles = emptyList(),
                    category = "custom", // was "strength" or similar, "custom" is likely safer or keep "strength"
                    description = null,
                    isCustom = true,
                    userNotes = null
                )
                exerciseRepository.upsertExercise(newExercise)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error
            } finally {
                _isSaving.value = false
            }
        }
    }
}
