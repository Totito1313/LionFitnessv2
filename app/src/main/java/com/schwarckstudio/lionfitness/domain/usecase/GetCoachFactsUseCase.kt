package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.CoachFacts
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn

/** Lo que se sabe de la persona, sus medidas y con qué criterio se la aconseja. */
class CoachContext(val facts: CoachFacts, val series: Map<BodyMetric, List<BodyMeasurementEntity>>, val rules: CoachRules)

class GetCoachFactsUseCase @Inject constructor(
    private val getReports: GetWorkoutReportsUseCase, private val getBody: GetBodyUseCase, private val exercises: ExerciseRepository, private val settings: SettingsRepository, private val journal: JournalDao
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<CoachContext> {
        val catalog = settings.language.flatMapLatest(exercises::getExercises)
        val chosen = combine(settings.setGoals, settings.availablePlates, settings.coachRules, ::Triple)
        return combine(getReports(), getBody(), catalog, journal.getEntries(), chosen) { reports, body, all, entries, (goals, plates, rules) ->
            CoachContext(CoachFacts(reports, all, SetGoals.read(goals), entries, plates, LocalDate.now()), body.series, rules)
        }.flowOn(Dispatchers.Default)
    }
}
