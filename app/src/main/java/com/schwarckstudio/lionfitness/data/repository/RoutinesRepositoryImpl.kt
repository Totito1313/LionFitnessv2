package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.entity.DailyRoutineCompletionEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.domain.logic.DoneWorkout
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.ProgramStage
import com.schwarckstudio.lionfitness.domain.logic.isWeekDone
import com.schwarckstudio.lionfitness.domain.logic.programStage
import com.schwarckstudio.lionfitness.domain.logic.startToBeIn
import com.schwarckstudio.lionfitness.domain.usecase.toLook
import com.schwarckstudio.lionfitness.util.WEEK_DAY_CODES
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekDayIndex
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** Con lo que entra un ejercicio propuesto: sirve para casi todos y se cambia al editar. */
private const val NEW_REPS_MIN = 8
private const val NEW_REPS_MAX = 12

class RoutinesRepositoryImpl @Inject constructor(
    private val routineDao: RoutineDao
) : RoutinesRepository {

    override fun getAllIndividualRoutines(): Flow<List<RoutineWithExercises>> {
        return routineDao.getAllIndividualRoutines()
    }

    override fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineWithRoutines>> {
        return routineDao.getAllWeeklyRoutines()
    }

    override fun getAllPrograms(): Flow<List<ProgramWithWeeklyRoutines>> {
        return routineDao.getAllPrograms()
    }

    override fun getRoutineWithExercises(id: String): Flow<RoutineWithExercises?> {
        return routineDao.getRoutineById(id)
    }

    override fun getRoutineExercisesDetails(id: String): Flow<List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails>> {
        return routineDao.getRoutineExercisesDetails(id)
    }

    override fun getWeeklyRoutineWithRoutines(id: String): Flow<WeeklyRoutineWithRoutines?> {
        return routineDao.getWeeklyRoutineById(id)
    }

    override fun getProgramWithWeeklyRoutines(id: String): Flow<ProgramWithWeeklyRoutines?> {
        return routineDao.getProgramById(id)
    }

    override fun getWeeklyRoutineCrossRefs(id: String): Flow<List<WeeklyRoutineRoutineCrossRef>> {
        return routineDao.getWeeklyRoutineCrossRefs(id)
    }

    override fun getAllWeeklyRoutineCrossRefs(): Flow<List<WeeklyRoutineRoutineCrossRef>> {
        return routineDao.getAllWeeklyRoutineCrossRefs()
    }

    override fun getProgramWeeklyRoutineCrossRefs(id: String): Flow<List<ProgramWeeklyRoutineCrossRef>> {
        return routineDao.getProgramWeeklyRoutineCrossRefs(id)
    }

    override fun getAllProgramWeeklyRoutineCrossRefs(): Flow<List<ProgramWeeklyRoutineCrossRef>> {
        return routineDao.getAllProgramWeeklyRoutineCrossRefs()
    }

    override fun getAllRoutineExerciseCrossRefs(): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef>> {
        return routineDao.getAllRoutineExerciseCrossRefs()
    }

    override suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity) {
        routineDao.insertWeeklyRoutine(weeklyRoutine)
    }

    override suspend fun insertProgram(program: ProgramEntity) {
        routineDao.insertProgram(program)
    }

    override suspend fun saveRoutine(
        routine: RoutineEntity,
        exercises: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef>,
        sets: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>
    ) {
        routineDao.saveRoutine(routine, exercises, sets)
    }

    override suspend fun saveWeeklyRoutine(weekly: WeeklyRoutineEntity, days: List<WeeklyRoutineRoutineCrossRef>) = routineDao.together {
        routineDao.insertWeeklyRoutine(weekly)
        routineDao.deleteWeeklyRoutineCrossRefs(weekly.id)
        days.forEach { routineDao.insertWeeklyRoutineRoutineCrossRef(it) }
    }

    override suspend fun saveProgram(program: ProgramEntity, weeks: List<ProgramWeeklyRoutineCrossRef>) = routineDao.together {
        routineDao.insertProgram(program)
        routineDao.deleteProgramWeeklyRoutineCrossRefs(program.id)
        weeks.forEach { routineDao.insertProgramWeeklyRoutineCrossRef(it) }
    }

    override suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef) {
        routineDao.insertWeeklyRoutineRoutineCrossRef(crossRef)
    }

    override suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef) {
        routineDao.insertProgramWeeklyRoutineCrossRef(crossRef)
    }

    // --- La cadena: el programa manda en el plan de la semana, y el plan en la rutina de cada día ---

    /** El momento, para poder moverlo en las pruebas. */
    internal var clock: () -> LocalDateTime = LocalDateTime::now
    private val now: Long get() = clock().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private val today: LocalDate get() = clock().toLocalDate()

    override val inUse: Flow<InUse> = combine(
        routineDao.getAllPrograms(), routineDao.getAllProgramWeeklyRoutineCrossRefs(), routineDao.getAllWeeklyRoutines()
    ) { programs, refs, weekly ->
        val plan = weekly.find { it.weeklyRoutine.isActive }?.weeklyRoutine
        val program = programs.find { it.program.isActive }?.program
        val alive = weekly.map { it.weeklyRoutine.id }.toSet()
        val weeks = refs.filter { it.programId == program?.id }.byWeek(alive::contains)
        val stage = program?.let { programStage(it.startDate.toLocalDate(), weeks, today) }
        InUse(program?.id, program?.name, (stage as? ProgramStage.InWeek)?.week ?: 0, weeks.keys.maxOrNull() ?: 0, plan?.id, plan?.name)
    }

    override val pausedPrograms: Flow<Map<String, Int>> =
        routineDao.getPausedProgramExecutions().map { runs -> runs.associate { it.programId to (it.endWeek ?: 1) } }

    override val finishedPrograms: Flow<Map<String, Long>> =
        routineDao.getFinishedProgramExecutions().map { runs -> runs.groupBy { it.programId }.mapValues { (_, all) -> all.maxOf { it.endDate ?: it.startDate } } }

    private fun List<ProgramWeeklyRoutineCrossRef>.byWeek(isAlive: (String) -> Boolean): Map<Int, String?> =
        groupBy { it.weekNumber }.mapValues { (_, week) -> week.map { it.weeklyRoutineId }.firstOrNull(isAlive) }

    private suspend fun weeksOf(programId: String): Map<Int, String?> {
        val deleted = routineDao.getDeletedWeeklyRoutineIds().toSet()
        return routineDao.getProgramWeeklyRoutineCrossRefs(programId).first().byWeek { it !in deleted }
    }

    private suspend fun stageOf(program: ProgramEntity) = programStage(program.startDate.toLocalDate(), weeksOf(program.id), today)

    /** Deja en uso solo [planId], o ninguno. Lo que se seguía queda en el historial como [left]. */
    private suspend fun switchPlan(planId: String?, left: ExecutionStatus, reason: String? = null) {
        routineDao.getOpenWeeklyRoutineExecutions().filter { it.weeklyRoutineId != planId }.forEach {
            routineDao.updateWeeklyRoutineExecution(it.copy(endDate = now, status = left, cancellationReason = reason))
        }
        routineDao.deactivateAllWeeklyRoutines()
        if (planId == null) return
        routineDao.activateWeeklyRoutine(planId)
        if (routineDao.getActiveWeeklyRoutineExecution(planId) == null) {
            routineDao.insertWeeklyRoutineExecution(WeeklyRoutineExecutionEntity(UUID.randomUUID().toString(), planId, now, status = ExecutionStatus.ACTIVE))
        }
    }

    /** Cierra lo que se llevaba del programa, sin tocar el plan de la semana. */
    private suspend fun leaveProgram(program: ProgramEntity, status: ExecutionStatus, reason: String? = null) {
        val week = when (val stage = stageOf(program)) {
            is ProgramStage.InWeek -> stage.week
            ProgramStage.Waiting -> 1
            ProgramStage.Over -> weeksOf(program.id).keys.maxOrNull()
        }
        routineDao.deactivateProgram(program.id)
        routineDao.getActiveProgramExecution(program.id)?.let {
            routineDao.updateProgramExecution(it.copy(endDate = now, status = status, cancellationReason = reason, endWeek = week))
        }
    }

    override suspend fun syncPlans() = routineDao.together {
        val program = routineDao.getActiveProgram() ?: return@together
        when (val stage = stageOf(program)) {
            // Hasta que empiece se sigue con lo que se llevaba
            ProgramStage.Waiting -> Unit
            is ProgramStage.InWeek -> {
                if (routineDao.getActiveWeeklyRoutineId() != stage.planId) switchPlan(stage.planId, ExecutionStatus.COMPLETED)
                routineDao.setProgramWeek(program.id, stage.week)
            }
            ProgramStage.Over -> finish(program)
        }
    }

    private suspend fun finish(program: ProgramEntity) {
        leaveProgram(program, ExecutionStatus.COMPLETED)
        if (routineDao.getActiveWeeklyRoutineId() in weeksOf(program.id).values) switchPlan(null, ExecutionStatus.COMPLETED)
    }

    override suspend fun setWeeklyRoutineActive(id: String) = routineDao.together {
        val program = routineDao.getActiveProgram()
        val stage = program?.let { stageOf(it) }
        // Un programa que aún no ha empezado no se entera: llegará su lunes
        if (program != null && stage != ProgramStage.Waiting) {
            // Si es el que ya lleva el programa, no hay nada que cambiar; con otro, el programa espera
            if (id == routineDao.getActiveWeeklyRoutineId() && (stage as? ProgramStage.InWeek)?.planId == id) return@together
            leaveProgram(program, ExecutionStatus.PAUSED)
        }
        switchPlan(id, ExecutionStatus.CANCELLED)
    }

    override suspend fun setWeeklyRoutineInactive(id: String, reason: String?) = routineDao.together { stopPlan(id, reason) }

    private suspend fun stopPlan(id: String, reason: String?) {
        if (routineDao.getActiveWeeklyRoutineId() != id) return
        val program = routineDao.getActiveProgram()
        if (program != null && (stageOf(program) as? ProgramStage.InWeek)?.planId == id) leaveProgram(program, ExecutionStatus.PAUSED, reason)
        switchPlan(null, ExecutionStatus.CANCELLED, reason)
    }

    /** Pone el programa en marcha en lugar del que hubiera, que se queda en pausa. */
    private suspend fun putInUse(program: ProgramEntity, start: LocalDate, run: ProgramExecutionEntity) {
        routineDao.getActiveProgram()?.takeIf { it.id != program.id }?.let { leaveProgram(it, ExecutionStatus.PAUSED) }
        routineDao.deactivateAllPrograms()
        routineDao.activateProgram(program.id, start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())
        routineDao.insertProgramExecution(run)
    }

    override suspend fun activateProgram(programId: String, start: LocalDate?) = routineDao.together {
        val program = routineDao.getProgramById(programId).first()?.program ?: return@together
        // Empezar de nuevo cierra lo que se llevaba o estaba en pausa
        if (program.isActive) leaveProgram(program, ExecutionStatus.CANCELLED)
        routineDao.getPausedProgramExecution(programId)?.let { routineDao.updateProgramExecution(it.copy(status = ExecutionStatus.CANCELLED)) }
        putInUse(program, start ?: today, ProgramExecutionEntity(UUID.randomUUID().toString(), programId, now, status = ExecutionStatus.ACTIVE))
        syncPlans()
    }

    override suspend fun resumeProgram(programId: String) = routineDao.together {
        val program = routineDao.getProgramById(programId).first()?.program ?: return@together
        val run = routineDao.getPausedProgramExecution(programId) ?: return@together
        putInUse(program, startToBeIn(run.endWeek ?: 1, today), run.copy(status = ExecutionStatus.ACTIVE, endDate = null, endWeek = null, cancellationReason = null))
        syncPlans()
    }

    override suspend fun pauseProgram(programId: String) = stop(programId, ExecutionStatus.PAUSED, null)

    override suspend fun changeProgramWeek(programId: String, week: Int, planId: String) = routineDao.together {
        // De la fase a la que pertenece no cambia nada: solo qué plan se sigue
        val old = routineDao.getProgramWeeklyRoutineCrossRefs(programId).first().firstOrNull { it.weekNumber == week } ?: return@together
        routineDao.deleteProgramWeek(programId, week)
        routineDao.insertProgramWeeklyRoutineCrossRef(old.copy(weeklyRoutineId = planId))
        syncPlans()
    }

    override suspend fun stopProgram(programId: String, reason: String?) = stop(programId, ExecutionStatus.CANCELLED, reason)

    private suspend fun stop(programId: String, status: ExecutionStatus, reason: String?) = routineDao.together {
        val program = routineDao.getActiveProgram()?.takeIf { it.id == programId }
        if (program != null) {
            val plan = (stageOf(program) as? ProgramStage.InWeek)?.planId
            leaveProgram(program, status, reason)
            // Su plan era del programa: se va con él. Si aún no había empezado, el que se lleve no es suyo
            if (plan != null && routineDao.getActiveWeeklyRoutineId() == plan) switchPlan(null, ExecutionStatus.CANCELLED, reason)
        } else if (status == ExecutionStatus.CANCELLED) {
            routineDao.getPausedProgramExecution(programId)?.let { routineDao.updateProgramExecution(it.copy(status = status, cancellationReason = reason)) }
        }
    }

    override suspend fun recordInPlan(routineId: String, sessionId: String) = routineDao.together {
        val planId = routineDao.getActiveWeeklyRoutineId() ?: return@together
        val run = routineDao.getActiveWeeklyRoutineExecution(planId) ?: return@together
        val refs = routineDao.getWeeklyRoutineCrossRefs(planId).first()
        if (refs.none { it.routineId == routineId }) return@together
        val day = WEEK_DAY_CODES[today.dayOfWeek.value - 1]
        val before = routineDao.getCompletionsForDay(run.executionId, day).count { it.completedAt.toLocalDate() == today }
        routineDao.insertDailyCompletion(DailyRoutineCompletionEntity(UUID.randomUUID().toString(), run.executionId, day, routineId, sessionId, now, before))
        val program = routineDao.getActiveProgram() ?: return@together
        val stage = stageOf(program) as? ProgramStage.InWeek ?: return@together
        if (stage.planId != planId) return@together
        routineDao.getActiveProgramExecution(program.id)?.let { routineDao.updateProgramProgress(it.executionId, stage.week, day) }
        // Hecho lo último de la última semana, el programa está terminado: no hay que esperar al domingo
        if (stage.week < (weeksOf(program.id).keys.maxOrNull() ?: 0)) return@together
        val plan = (0..6).map { index -> refs.filter { weekDayIndex(it.dayOfWeek) == index }.minByOrNull { it.orderInDay }?.routineId }
        val done = routineDao.getCompletionsForExecution(run.executionId).first().map { DoneWorkout(it.routineId, it.completedAt.toLocalDate()) }
        if (isWeekDone(plan, done, today.weekStart())) finish(program)
    }

    override fun weeklyRuns(weeklyRoutineId: String) = routineDao.getWeeklyRoutineExecutions(weeklyRoutineId)

    override fun programRuns(programId: String) = routineDao.getProgramExecutions(programId)

    override suspend fun deleteRoutine(id: String) {
        routineDao.deleteRoutineById(id)
    }

    override suspend fun deleteWeeklyRoutine(id: String) = routineDao.together {
        routineDao.deleteWeeklyRoutineCrossRefs(id)
        routineDao.deleteWeeklyRoutineById(id)
    }

    override suspend fun hasRoutines(): Boolean {
        return routineDao.getAllIndividualRoutines().firstOrNull()?.isNotEmpty() == true
    }

    override suspend fun hasWeeklyRoutines(): Boolean {
        return routineDao.getAllWeeklyRoutines().firstOrNull()?.isNotEmpty() == true
    }

    override suspend fun hasPrograms(): Boolean {
        return routineDao.getAllPrograms().firstOrNull()?.isNotEmpty() == true
    }

    
    override suspend fun clearWeeklyRoutineCrossRefs(weeklyRoutineId: String) {
        routineDao.deleteWeeklyRoutineCrossRefs(weeklyRoutineId)
    }

    override suspend fun deleteProgramWeeklyRoutineCrossRefs(programId: String) {
        routineDao.deleteProgramWeeklyRoutineCrossRefs(programId)
    }

    override suspend fun deleteProgram(id: String) {
        routineDao.deleteProgramWeeklyRoutineCrossRefs(id)
        routineDao.deleteProgramById(id)
    }

    override fun getRoutineSets(routineId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>> {
        return routineDao.getRoutineSets(routineId)
    }

    override fun getAllRoutineSets() = routineDao.getAllRoutineSets()

    override suspend fun addExercise(routineId: String, exerciseId: String, sets: Int): Boolean {
        val lines = routineDao.getAllRoutineExerciseCrossRefs().first().filter { it.routineId == routineId }
        if (lines.any { it.exerciseId == exerciseId }) return false
        routineDao.addToRoutine(
            RoutineExerciseCrossRef(routineId, exerciseId, (lines.maxOfOrNull { it.orderIndex } ?: -1) + 1, sets, "$NEW_REPS_MIN-$NEW_REPS_MAX"),
            (1..sets).map {
                RoutineSetEntity(routineId = routineId, exerciseId = exerciseId, setNumber = it, repsType = RepsTargetType.RANGE, repsMin = NEW_REPS_MIN, repsMax = NEW_REPS_MAX)
            }
        )
        return true
    }

    override suspend fun removeExercise(routineId: String, exerciseId: String) = routineDao.together {
        routineDao.deleteFromRoutine(routineId, exerciseId)
        routineDao.deleteSetsOf(routineId, exerciseId)
    }

    // --- Progress Tracking ---
    override suspend fun getActiveWeeklyRoutineExecution(weeklyRoutineId: String): com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity? {
        return routineDao.getActiveWeeklyRoutineExecution(weeklyRoutineId)
    }

    override suspend fun getActiveProgramExecution(programId: String): com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity? {
        return routineDao.getActiveProgramExecution(programId)
    }

    override fun getCompletionsForExecution(executionId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.DailyRoutineCompletionEntity>> {
        return routineDao.getCompletionsForExecution(executionId)
    }

    // --- Soft-Delete ---
    override suspend fun softDeleteRoutine(id: String) {
        routineDao.softDeleteRoutine(id)
    }

    /** En la papelera no se sigue nada: lo que estuviera en uso se deja antes, y al recuperarlo el programa sigue en pausa. */
    override suspend fun softDeleteWeeklyRoutine(id: String) = routineDao.together {
        stopPlan(id, null)
        routineDao.softDeleteWeeklyRoutine(id)
    }

    override suspend fun softDeleteProgram(id: String) = routineDao.together {
        pauseProgram(id)
        routineDao.softDeleteProgram(id)
    }

    override suspend fun restoreRoutine(id: String) {
        routineDao.restoreRoutine(id)
    }

    override suspend fun restoreWeeklyRoutine(id: String) = routineDao.together {
        routineDao.restoreWeeklyRoutine(id)
        syncPlans() // Puede ser el que le faltaba a esta semana del programa
    }

    override suspend fun restoreProgram(id: String) {
        routineDao.restoreProgram(id)
    }

    override suspend fun permanentlyDeleteRoutine(id: String) {
        deleteRoutine(id) // Reuse existing hard delete
    }

    override suspend fun permanentlyDeleteWeeklyRoutine(id: String) {
        deleteWeeklyRoutine(id) // Reuse existing hard delete
    }

    override suspend fun permanentlyDeleteProgram(id: String) {
        deleteProgram(id) // Reuse existing hard delete
    }

    override fun getDeletedRoutines(): Flow<List<RoutineEntity>> {
        return routineDao.getDeletedRoutines()
    }

    override fun getDeletedWeeklyRoutines(): Flow<List<WeeklyRoutineEntity>> {
        return routineDao.getDeletedWeeklyRoutines()
    }

    override fun getDeletedPrograms(): Flow<List<ProgramEntity>> {
        return routineDao.getDeletedPrograms()
    }

    // --- Favorites ---
    override suspend fun toggleRoutineFavorite(id: String) {
        routineDao.toggleRoutineFavorite(id)
    }

    override suspend fun setRoutineFolder(id: String, folder: String?) = routineDao.setRoutineFolder(id, folder?.trim()?.ifEmpty { null })
    override suspend fun renameFolder(old: String, new: String?) = routineDao.renameFolder(old, new?.trim()?.ifEmpty { null })

    override suspend fun setRoutineColor(id: String, color: String?) = routineDao.setRoutineColor(id, color)

    override val routineColors: Flow<Map<String, String>> = combine(
        routineDao.getRoutineColors(), routineDao.getAllIndividualRoutines(), routineDao.getAllRoutineExerciseCrossRefs(), routineDao.getAllRoutineSets()
    ) { own, routines, lines, sets ->
        val linesOf = lines.groupBy { it.routineId }
        val setsOf = sets.groupBy { it.routineId }
        // Sin uno puesto, el de lo que trabaja la rutina entera: un entreno que se dejó a medias no cambia de color
        routines.associate { it.routine.id to it.toLook(linesOf[it.routine.id].orEmpty(), setsOf[it.routine.id].orEmpty(), emptyList()).kind.name } + own.associate { it.id to it.color }
    }.distinctUntilChanged().flowOn(Dispatchers.Default)

    override suspend fun toggleWeeklyRoutineFavorite(id: String) {
        routineDao.toggleWeeklyRoutineFavorite(id)
    }

    override suspend fun toggleProgramFavorite(id: String) {
        routineDao.toggleProgramFavorite(id)
    }
}
