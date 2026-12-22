package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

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

    override suspend fun insertRoutine(routine: RoutineEntity) {
        routineDao.insertRoutine(routine)
    }

    override suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity) {
        routineDao.insertWeeklyRoutine(weeklyRoutine)
    }

    override suspend fun insertProgram(program: ProgramEntity) {
        routineDao.insertProgram(program)
    }

    override suspend fun insertRoutineExerciseCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef) {
        routineDao.insertRoutineExerciseCrossRef(crossRef)
    }

    override suspend fun insertRoutineSet(routineSet: com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity) {
        routineDao.insertRoutineSet(routineSet)
    }

    override suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef) {
        routineDao.insertWeeklyRoutineRoutineCrossRef(crossRef)
    }

    override suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef) {
        routineDao.insertProgramWeeklyRoutineCrossRef(crossRef)
    }

    override suspend fun setWeeklyRoutineActive(id: String) {
        // Enforce single active routine logic
        routineDao.deactivateAllWeeklyRoutines()
        
        // Close any active execution for other routines? 
        // Ideally we should have closed them when they were deactivated.
        // But since we just batch deactivate, we might have widowed active executions.
        // For simplicity, we assume previous stop action closed them properly, 
        // or we just mark this new one as active.
        
        routineDao.activateWeeklyRoutine(id)
        
        // Create new execution record
        val executionId = java.util.UUID.randomUUID().toString()
        val execution = com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity(
            executionId = executionId,
            weeklyRoutineId = id,
            startDate = System.currentTimeMillis(),
            status = com.schwarckstudio.lionfitness.data.model.ExecutionStatus.ACTIVE
        )
        routineDao.insertWeeklyRoutineExecution(execution)
    }

    override suspend fun setWeeklyRoutineInactive(id: String, reason: String?) {
        routineDao.deactivateWeeklyRoutine(id)
        
        // Close active execution
        val activeExecution = routineDao.getActiveWeeklyRoutineExecution(id)
        activeExecution?.let {
            val updated = it.copy(
                endDate = System.currentTimeMillis(),
                status = com.schwarckstudio.lionfitness.data.model.ExecutionStatus.CANCELLED, // Or COMPLETED if logic differs
                cancellationReason = reason
            )
            routineDao.updateWeeklyRoutineExecution(updated)
        }
    }

    override suspend fun getWeeklyRoutineExecutionHistory(weeklyRoutineId: String): List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity> {
        return routineDao.getWeeklyRoutineExecutions(weeklyRoutineId)
    }

    override suspend fun deleteRoutine(id: String) {
        routineDao.deleteRoutineById(id)
    }

    override suspend fun deleteWeeklyRoutine(id: String) {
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

    override suspend fun activateProgram(programId: String) {
        // 1. Deactivate all programs
        routineDao.deactivateAllPrograms()
        // 2. Activate specific program
        routineDao.activateProgram(programId, startDate = System.currentTimeMillis())
        
        // 3. Create execution record
        val executionId = java.util.UUID.randomUUID().toString()
        val execution = com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity(
            executionId = executionId,
            programId = programId,
            startDate = System.currentTimeMillis(),
            status = com.schwarckstudio.lionfitness.data.model.ExecutionStatus.ACTIVE,
            currentWeek = 1
        )
        routineDao.insertProgramExecution(execution)
        
        // 4. Activate first weekly routine of the program
        // We need to fetch the cross refs to find week 1
        val crossRefs = routineDao.getProgramWeeklyRoutineCrossRefs(programId).firstOrNull()
        crossRefs?.find { it.weekNumber == 1 }?.let { ref ->
            setWeeklyRoutineActive(ref.weeklyRoutineId)
        }
    }

    override suspend fun stopProgram(programId: String, reason: String?, endWeek: Int?, endDay: Int?) {
        // 1. Deactivate program
        routineDao.deactivateProgram(programId)
        
        // 2. Update execution record
        val activeExecution = routineDao.getActiveProgramExecution(programId)
        activeExecution?.let {
            val updated = it.copy(
                endDate = System.currentTimeMillis(),
                status = com.schwarckstudio.lionfitness.data.model.ExecutionStatus.CANCELLED,
                cancellationReason = reason,
                endWeek = endWeek,
                endDay = endDay
            )
            routineDao.updateProgramExecution(updated)
        }
    }
    
    override suspend fun updateRoutine(routine: RoutineEntity) {
        routineDao.updateRoutine(routine)
    }

    override suspend fun getProgramExecutionHistory(programId: String): List<com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity> {
        return routineDao.getProgramExecutions(programId)
    }
    
    override suspend fun deleteRoutineExerciseCrossRefs(routineId: String) {
        routineDao.deleteRoutineExerciseCrossRefs(routineId)
    }

    override suspend fun clearWeeklyRoutineCrossRefs(weeklyRoutineId: String) {
        routineDao.deleteWeeklyRoutineCrossRefs(weeklyRoutineId)
    }

    override suspend fun deleteProgramWeeklyRoutineCrossRefs(programId: String) {
        routineDao.deleteProgramWeeklyRoutineCrossRefs(programId)
    }

    override suspend fun getWeeklyRoutinesUsingRoutine(routineId: String): List<WeeklyRoutineEntity> {
        return routineDao.getWeeklyRoutinesUsingRoutine(routineId)
    }

    override suspend fun getProgramsUsingWeeklyRoutine(weeklyRoutineId: String): List<ProgramEntity> {
        return routineDao.getProgramsUsingWeeklyRoutine(weeklyRoutineId)
    }

    override suspend fun deleteProgram(id: String) {
        routineDao.deleteProgramWeeklyRoutineCrossRefs(id)
        routineDao.deleteProgramById(id)
    }

    override fun getRoutineSets(routineId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>> {
        return routineDao.getRoutineSets(routineId)
    }

    override suspend fun deleteRoutineSets(routineId: String) {
        routineDao.deleteRoutineSets(routineId)
    }

    // --- Progress Tracking ---
    override suspend fun findActiveExecutionForRoutine(routineId: String): com.schwarckstudio.lionfitness.data.local.dao.ActiveExecutionInfo? {
        return routineDao.findActiveExecutionForRoutine(routineId)
    }

    override suspend fun insertDailyCompletion(completion: com.schwarckstudio.lionfitness.data.local.entity.DailyRoutineCompletionEntity) {
        routineDao.insertDailyCompletion(completion)
    }

    override suspend fun updateProgramProgress(executionId: String, week: Int, day: String?) {
        routineDao.updateProgramProgress(executionId, week, day)
    }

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

    override suspend fun softDeleteWeeklyRoutine(id: String) {
        routineDao.softDeleteWeeklyRoutine(id)
    }

    override suspend fun softDeleteProgram(id: String) {
        routineDao.softDeleteProgram(id)
    }

    override suspend fun restoreRoutine(id: String) {
        routineDao.restoreRoutine(id)
    }

    override suspend fun restoreWeeklyRoutine(id: String) {
        routineDao.restoreWeeklyRoutine(id)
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

    override suspend fun toggleWeeklyRoutineFavorite(id: String) {
        routineDao.toggleWeeklyRoutineFavorite(id)
    }

    override suspend fun toggleProgramFavorite(id: String) {
        routineDao.toggleProgramFavorite(id)
    }
}
