package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.mapper.work
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.BodyWeights
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.util.toLocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** Todos los entrenamientos terminados, del más reciente al más antiguo. */
class GetWorkoutReportsUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val routines: RoutinesRepository,
    private val body: BodyDao,
    private val users: UserRepository
) {
    operator fun invoke(): Flow<List<WorkoutReport>> = combine(
        workoutRepository.getAllSessionsWithSets(),
        exerciseRepository.getAllExercises(),
        routines.routineColors,
        bodyWeights()
    ) { sessions, catalog, colors, weights ->
        val exercises = catalog.associateBy { it.id }
        sessions.map { (session, sets) ->
            WorkoutReport(
                session = session,
                ownColor = colors[session.routineId],
                exercises = sets.sortedBy { it.completedAt }.groupBy { it.exerciseId }.map { (id, done) ->
                    val exercise = exercises[id]
                    val load = exercise?.load ?: LoadRule()
                    ExerciseReport(
                        exerciseId = id,
                        name = exercise?.name,
                        muscle = MuscleGroup.parse(exercise?.target).takeIf { it != MuscleGroup.OTHER } ?: MuscleGroup.parse(exercise?.bodyPart),
                        work = exercise?.work ?: BodyWork(),
                        target = exercise?.target,
                        gifUrl = exercise?.gifUrl,
                        localMediaPath = exercise?.localMediaPath,
                        sets = done.sortedBy { it.setNumber },
                        measure = exercise?.measure ?: Measure.WEIGHT,
                        load = load,
                        bodyKg = if (load.needsBody || load.isHelp) weights.on(session.startTime.toLocalDate().toEpochDay()) else null
                    )
                }
            )
        }
    }.flowOn(Dispatchers.Default)

    /** Lo que pesaba la persona cada día. Sin ninguna medida, lo que dijo en su perfil. */
    private fun bodyWeights(): Flow<BodyWeights> = combine(body.getAll().map { all -> all.filter { it.metric == BodyMetric.WEIGHT }.associate { it.day to it.value } }.distinctUntilChanged(), users.profile.map { it.weight }.distinctUntilChanged(), ::BodyWeights)
}

/** La vez anterior que se hizo la misma rutina, para comparar. */
fun List<WorkoutReport>.previousOf(report: WorkoutReport): WorkoutReport? {
    val routineId = report.session.routineId ?: return null
    return filter { it.session.routineId == routineId && it.startTime < report.startTime }.maxByOrNull { it.startTime }
}
