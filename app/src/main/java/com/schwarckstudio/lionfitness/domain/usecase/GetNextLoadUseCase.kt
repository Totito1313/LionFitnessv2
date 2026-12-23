package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.LoadDay
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.domain.logic.loadStep
import com.schwarckstudio.lionfitness.domain.logic.nextLoad
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

/** Qué peso probar en un ejercicio según las últimas veces; null si no se levanta peso, no hay con qué o está apagado. */
class GetNextLoadUseCase @Inject constructor(
    private val workouts: WorkoutRepository, private val exercises: ExerciseRepository, private val settings: SettingsRepository
) {
    /** [asked]: las repeticiones que pide la rutina, si pide alguna. */
    suspend operator fun invoke(exerciseId: String, asked: IntRange? = null): NextLoad? {
        val rules = settings.coachRules.first()
        if (!rules.enabled || !rules.loads) return null
        val exercise = exercises.getExerciseById(exerciseId).firstOrNull()?.takeIf { it.measure == Measure.WEIGHT } ?: return null
        val days = workouts.getLastSessionsForExercise(exerciseId, TIMES).reversed()
            .map { (session, sets) -> LoadDay(session.startTime.toLocalDate(), sets.filter { it.exerciseId == exerciseId }.sortedBy { it.setNumber }) }
        return nextLoad(days, asked, loadStep(exercise.equipment, settings.availablePlates.first()), LocalDate.now(), rules.load)
    }

    private companion object {
        const val TIMES = 3
    }
}
