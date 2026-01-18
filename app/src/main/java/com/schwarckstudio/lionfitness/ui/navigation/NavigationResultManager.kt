package com.schwarckstudio.lionfitness.ui.navigation

import com.schwarckstudio.lionfitness.domain.model.Exercise
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object NavigationResultManager {
    private var _selectedExercises: List<Exercise>? = null
    
    fun setResult(exercises: List<Exercise>) {
        _selectedExercises = exercises
    }
    
    fun consumeResult(): List<Exercise>? {
        val result = _selectedExercises
        _selectedExercises = null
        return result
    }

    private var _selectedRoutine: String? = null
    private val _createdRoutineId = MutableSharedFlow<String>(replay = 1)
    val createdRoutineId = _createdRoutineId.asSharedFlow()

    fun setRoutineResult(routineId: String) {
        _selectedRoutine = routineId
        _createdRoutineId.tryEmit(routineId)
    }
    
    fun consumeRoutineResult(): String? {
        val result = _selectedRoutine
        _selectedRoutine = null
        return result
    }
}
