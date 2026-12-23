package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepository
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import com.schwarckstudio.lionfitness.data.mapper.work
import com.schwarckstudio.lionfitness.domain.logic.BodyWork

/** Todos los entrenamientos terminados, del más reciente al más antiguo. */
class GetWorkoutReportsUseCase @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val routines: RoutinesRepository
) {
    operator fun invoke(): Flow<List<WorkoutReport>> = combine(
        workoutRepository.getAllSessionsWithSets(),
        exerciseRepository.getAllExercises(),
        routines.routineColors
    ) { sessions, catalog, colors ->
        val exercises = catalog.associateBy { it.id }
        sessions.map { (session, sets) ->
            WorkoutReport(
                session = session,
                ownColor = colors[session.routineId],
                exercises = sets.sortedBy { it.completedAt }.groupBy { it.exerciseId }.map { (id, done) ->
                    val exercise = exercises[id]
                    ExerciseReport(
                        exerciseId = id,
                        name = exercise?.name,
                        muscle = MuscleGroup.parse(exercise?.target).takeIf { it != MuscleGroup.OTHER } ?: MuscleGroup.parse(exercise?.bodyPart),
                        work = exercise?.work ?: BodyWork(),
                        target = exercise?.target,
                        gifUrl = exercise?.gifUrl,
                        localMediaPath = exercise?.localMediaPath,
                        sets = done.sortedBy { it.setNumber },
                        measure = exercise?.measure ?: Measure.WEIGHT
                    )
                }
            )
        }
    }.flowOn(Dispatchers.Default)
}

/** La vez anterior que se hizo la misma rutina, para comparar. */
fun List<WorkoutReport>.previousOf(report: WorkoutReport): WorkoutReport? {
    val routineId = report.session.routineId ?: return null
    return filter { it.session.routineId == routineId && it.startTime < report.startTime }.maxByOrNull { it.startTime }
}
