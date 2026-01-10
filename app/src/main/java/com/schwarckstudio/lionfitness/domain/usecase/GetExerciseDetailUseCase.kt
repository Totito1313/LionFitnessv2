package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.domain.model.Exercise
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExerciseDetailUseCase @Inject constructor(
    private val repository: ExerciseRepository
) {
    operator fun invoke(id: String): Flow<Exercise?> {
        return repository.getExerciseById(id)
    }
}
