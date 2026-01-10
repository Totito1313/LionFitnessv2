package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.domain.model.Exercise
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExercisesUseCase @Inject constructor(
    private val repository: ExerciseRepository
) {
    operator fun invoke(language: String, query: String = ""): Flow<List<Exercise>> {
        return if (query.isBlank()) {
            repository.getExercises(language)
        } else {
            repository.searchExercises(query, language)
        }
    }
}
