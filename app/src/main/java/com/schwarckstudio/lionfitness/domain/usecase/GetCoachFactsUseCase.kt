package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.CoachFacts
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.TrainingProfile
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** Lo que se sabe de la persona, sus medidas y con qué criterio se la aconseja. */
class CoachContext(val facts: CoachFacts, val series: Map<BodyMetric, List<BodyMeasurementEntity>>, val rules: CoachRules)

class GetCoachFactsUseCase @Inject constructor(
    private val getReports: GetWorkoutReportsUseCase, private val getBody: GetBodyUseCase, private val exercises: ExerciseRepository, private val settings: SettingsRepository, private val journal: JournalDao,
    private val users: UserRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<CoachContext> {
        val catalog = settings.language.flatMapLatest(exercises::getExercises)
        val chosen = combine(settings.setGoals, settings.availablePlates, settings.coachRules, ::Triple)
        val profile = combine(users.profile.map { Goal.from(it.goal) }.distinctUntilChanged(), settings.experience, settings.care, ::TrainingProfile)
        return combine(getReports(), getBody(), catalog, journal.getEntries(), combine(chosen, profile, ::Pair)) { reports, body, all, entries, (rest, person) ->
            val (goals, plates, rules) = rest
            CoachContext(CoachFacts(reports, all, SetGoals.read(goals), entries, plates, LocalDate.now(), person), body.series, rules)
        }.flowOn(Dispatchers.Default)
    }
}
