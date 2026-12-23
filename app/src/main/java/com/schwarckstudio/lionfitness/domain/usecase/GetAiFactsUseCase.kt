package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.AiFacts
import com.schwarckstudio.lionfitness.domain.logic.AiRoutine
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull

/** Junta, una vez, todo lo que se le puede contar a una IA. */
class GetAiFactsUseCase @Inject constructor(
    private val getReports: GetWorkoutReportsUseCase, private val getBody: GetBodyUseCase, private val exercises: ExerciseRepository,
    private val routines: RoutinesRepository, private val users: UserRepository, private val settings: SettingsRepository, private val journal: JournalDao
) {
    suspend operator fun invoke(): AiFacts {
        // El perfil puede tener que buscar la cuenta: si tarda, se sigue sin él
        val user = withTimeoutOrNull(ProfileWait) { users.profile.firstOrNull() }
        val inUse = routines.getAllWeeklyRoutines().first().filter { it.weeklyRoutine.isActive }.flatMap { plan -> plan.routines.map { it.id } }.toSet()
        return AiFacts(
            reports = getReports().first(), body = getBody().first().let { body -> body.copy(height = body.height ?: user?.height, profileWeight = body.profileWeight ?: user?.weight) },
            goal = user?.goal, sex = user?.gender, age = user?.age,
            setGoals = SetGoals.read(settings.setGoals.first()), weightGoal = settings.weightGoal.first(), effortAsRir = settings.effortAsRir.first(),
            restSeconds = settings.restTimerDuration.first(), barKilos = settings.barWeight.first(), plates = settings.availablePlates.first(),
            routines = routines.getAllIndividualRoutines().first().filterNot { it.routine.isDeleted }.map { (routine, _) ->
                AiRoutine(routine.name, routine.userNotes, routines.getRoutineSets(routine.id).first(), routine.id in inUse)
            },
            journal = journal.getEntries().first(), catalog = exercises.getAllExercises().first(), language = settings.language.first(), appVersion = BuildConfig.VERSION_NAME
        )
    }

    private companion object {
        const val ProfileWait = 2_000L
    }
}
