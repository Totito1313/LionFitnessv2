package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import javax.inject.Inject

class SyncExercisesUseCase @Inject constructor(
    private val repository: ExerciseRepository
) {
    suspend operator fun invoke(language: String) {
        repository.syncExercisesIfNeeded(language)
    }
}
