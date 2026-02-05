package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import kotlinx.coroutines.flow.Flow

interface RoutinesRepository {
    fun getAllIndividualRoutines(): Flow<List<RoutineWithExercises>>
    fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineWithRoutines>>
    fun getAllPrograms(): Flow<List<ProgramWithWeeklyRoutines>>

    fun getRoutineWithExercises(id: String): Flow<RoutineWithExercises?>
    fun getRoutineExercisesDetails(id: String): Flow<List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails>>
    fun getWeeklyRoutineWithRoutines(id: String): Flow<WeeklyRoutineWithRoutines?>
    fun getProgramWithWeeklyRoutines(id: String): Flow<ProgramWithWeeklyRoutines?>
    
    fun getWeeklyRoutineCrossRefs(id: String): Flow<List<WeeklyRoutineRoutineCrossRef>>
    fun getAllWeeklyRoutineCrossRefs(): Flow<List<WeeklyRoutineRoutineCrossRef>>
    
    fun getProgramWeeklyRoutineCrossRefs(id: String): Flow<List<ProgramWeeklyRoutineCrossRef>>
    fun getAllProgramWeeklyRoutineCrossRefs(): Flow<List<ProgramWeeklyRoutineCrossRef>>

    fun getAllRoutineExerciseCrossRefs(): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef>>

    suspend fun insertRoutine(routine: RoutineEntity)
    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)
    suspend fun insertProgram(program: ProgramEntity)

    suspend fun insertRoutineExerciseCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef)
    suspend fun insertRoutineSet(routineSet: com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity)
    suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef)
    
    suspend fun setWeeklyRoutineActive(id: String)
    suspend fun setWeeklyRoutineInactive(id: String, reason: String? = null)
    suspend fun getWeeklyRoutineExecutionHistory(weeklyRoutineId: String): List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity>
    
    suspend fun deleteRoutine(id: String)
    suspend fun deleteWeeklyRoutine(id: String)
    suspend fun deleteProgram(id: String)
    
    // Edit support
    suspend fun updateRoutine(routine: RoutineEntity)
    suspend fun deleteRoutineExerciseCrossRefs(routineId: String)
    suspend fun clearWeeklyRoutineCrossRefs(weeklyRoutineId: String)
    suspend fun deleteProgramWeeklyRoutineCrossRefs(programId: String)
    
    // Helper to check if data exists (for seeding)
    suspend fun hasRoutines(): Boolean
    suspend fun hasWeeklyRoutines(): Boolean
    suspend fun hasPrograms(): Boolean

    // Program Activation
    suspend fun activateProgram(programId: String)
    suspend fun stopProgram(programId: String, reason: String? = null, endWeek: Int? = null, endDay: Int? = null)
    suspend fun getProgramExecutionHistory(programId: String): List<com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity>

    // Dependency Checks
    suspend fun getWeeklyRoutinesUsingRoutine(routineId: String): List<WeeklyRoutineEntity>
    suspend fun getProgramsUsingWeeklyRoutine(weeklyRoutineId: String): List<ProgramEntity>

    // Active Training Support
    fun getRoutineSets(routineId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>>
    suspend fun deleteRoutineSets(routineId: String)

    // Progress Tracking
    suspend fun findActiveExecutionForRoutine(routineId: String): com.schwarckstudio.lionfitness.data.local.dao.ActiveExecutionInfo?
    suspend fun insertDailyCompletion(completion: com.schwarckstudio.lionfitness.data.local.entity.DailyRoutineCompletionEntity)
    suspend fun updateProgramProgress(executionId: String, week: Int, day: String?)
    suspend fun getActiveWeeklyRoutineExecution(weeklyRoutineId: String): com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity?
    suspend fun getActiveProgramExecution(programId: String): com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity?
    fun getCompletionsForExecution(executionId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.DailyRoutineCompletionEntity>>

    // Soft-Delete
    suspend fun softDeleteRoutine(id: String)
    suspend fun softDeleteWeeklyRoutine(id: String)
    suspend fun softDeleteProgram(id: String)
    suspend fun restoreRoutine(id: String)
    suspend fun restoreWeeklyRoutine(id: String)
    suspend fun restoreProgram(id: String)
    suspend fun permanentlyDeleteRoutine(id: String)
    suspend fun permanentlyDeleteWeeklyRoutine(id: String)
    suspend fun permanentlyDeleteProgram(id: String)
    fun getDeletedRoutines(): Flow<List<RoutineEntity>>
    fun getDeletedWeeklyRoutines(): Flow<List<WeeklyRoutineEntity>>
    fun getDeletedPrograms(): Flow<List<ProgramEntity>>

    // Favorites
    suspend fun toggleRoutineFavorite(id: String)
    suspend fun toggleWeeklyRoutineFavorite(id: String)
    suspend fun toggleProgramFavorite(id: String)
}
