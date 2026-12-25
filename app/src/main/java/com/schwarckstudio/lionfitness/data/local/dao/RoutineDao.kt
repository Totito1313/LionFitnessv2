package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.*
import com.schwarckstudio.lionfitness.data.local.entity.*
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.relation.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    // --- Individual Routines ---
    @Transaction
    @Query("SELECT * FROM routines WHERE isDeleted = 0")
    fun getAllIndividualRoutines(): Flow<List<RoutineWithExercises>>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :id")
    fun getRoutineById(id: String): Flow<RoutineWithExercises?>

    // Upsert y no REPLACE: reemplazar borra la fila y, en cascada, su historial y su lugar en otros planes
    @Upsert
    suspend fun insertRoutine(routine: RoutineEntity)



    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExerciseCrossRef(crossRef: RoutineExerciseCrossRef)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutineById(id: String)
    
    @Update
    suspend fun updateRoutine(routine: RoutineEntity)
    
    @Query("DELETE FROM routine_exercise_cross_ref WHERE routineId = :routineId")
    suspend fun deleteRoutineExerciseCrossRefs(routineId: String)

    @Transaction
    @Query("""
        SELECT 
            e.*,
            e.localMediaPath,
            cref.sets, 
            cref.reps, 
            cref.orderIndex,
            cref.supersetGroupId,
            cref.timing
        FROM exercises e
        INNER JOIN routine_exercise_cross_ref cref ON e.id = cref.exerciseId
        WHERE cref.routineId = :routineId
        ORDER BY cref.orderIndex ASC
    """)
    fun getRoutineExercisesDetails(routineId: String): Flow<List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails>>


    @Query("SELECT * FROM routine_exercise_cross_ref")
    fun getAllRoutineExerciseCrossRefs(): Flow<List<RoutineExerciseCrossRef>>


    @Query("UPDATE routines SET color = :color, isSynced = 0 WHERE id = :id")
    suspend fun setRoutineColor(id: String, color: String?)

    @Query("UPDATE routines SET folder = :folder WHERE id = :id")
    suspend fun setRoutineFolder(id: String, folder: String?)

    @Query("UPDATE routines SET folder = :new WHERE folder = :old")
    suspend fun renameFolder(old: String, new: String?)

    /** También las de la papelera: lo entrenado con ellas sigue siendo de su color. */
    @Query("SELECT id, color FROM routines WHERE color IS NOT NULL")
    fun getRoutineColors(): Flow<List<RoutineColor>>

    // --- Weekly Routines ---
    @Transaction
    @Query("SELECT * FROM weekly_routines WHERE isDeleted = 0")
    fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineWithRoutines>>

    @Transaction
    @Query("SELECT * FROM weekly_routines WHERE id = :id")
    fun getWeeklyRoutineById(id: String): Flow<WeeklyRoutineWithRoutines?>

    // Upsert y no REPLACE: reemplazar borra la fila y, en cascada, su historial y su lugar en otros planes
    @Upsert
    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: WeeklyRoutineRoutineCrossRef)

    @Update
    suspend fun updateWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    @Query("UPDATE weekly_routines SET isActive = 0")
    suspend fun deactivateAllWeeklyRoutines()

    @Query("UPDATE weekly_routines SET isActive = 1 WHERE id = :id")
    suspend fun activateWeeklyRoutine(id: String)
    
    @Query("UPDATE weekly_routines SET isActive = 0 WHERE id = :id")
    suspend fun deactivateWeeklyRoutine(id: String)

    @Query("DELETE FROM weekly_routines WHERE id = :id")
    suspend fun deleteWeeklyRoutineById(id: String)
    
    @Query("SELECT * FROM weekly_routine_routine_cross_ref WHERE weeklyRoutineId = :weeklyRoutineId")
    fun getWeeklyRoutineCrossRefs(weeklyRoutineId: String): Flow<List<WeeklyRoutineRoutineCrossRef>>

    @Transaction
    @Query("SELECT * FROM weekly_routine_routine_cross_ref")
    fun getAllWeeklyRoutineCrossRefs(): Flow<List<WeeklyRoutineRoutineCrossRef>>

    @Query("DELETE FROM weekly_routine_routine_cross_ref WHERE weeklyRoutineId = :weeklyRoutineId")
    suspend fun deleteWeeklyRoutineCrossRefs(weeklyRoutineId: String)

    @Delete
    suspend fun deleteWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    // --- Weekly Routine Execution History ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRoutineExecution(execution: WeeklyRoutineExecutionEntity)

    @Update
    suspend fun updateWeeklyRoutineExecution(execution: WeeklyRoutineExecutionEntity)

    @Query("SELECT * FROM weekly_routine_executions WHERE weeklyRoutineId = :weeklyRoutineId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveWeeklyRoutineExecution(weeklyRoutineId: String): WeeklyRoutineExecutionEntity?

    @Query("SELECT * FROM weekly_routine_executions WHERE status = 'ACTIVE'")
    suspend fun getOpenWeeklyRoutineExecutions(): List<WeeklyRoutineExecutionEntity>

    @Query("SELECT id FROM weekly_routines WHERE isActive = 1 AND isDeleted = 0 LIMIT 1")
    suspend fun getActiveWeeklyRoutineId(): String?

    @Query("SELECT * FROM weekly_routine_executions WHERE weeklyRoutineId = :weeklyRoutineId ORDER BY startDate DESC")
    fun getWeeklyRoutineExecutions(weeklyRoutineId: String): Flow<List<WeeklyRoutineExecutionEntity>>

    // --- Programs ---
    @Transaction
    @Query("SELECT * FROM programs WHERE isDeleted = 0")
    fun getAllPrograms(): Flow<List<ProgramWithWeeklyRoutines>>

    @Transaction
    @Query("SELECT * FROM programs WHERE id = :id")
    fun getProgramById(id: String): Flow<ProgramWithWeeklyRoutines?>

    // Upsert y no REPLACE: reemplazar borra la fila y, en cascada, su historial y su lugar en otros planes
    @Upsert
    suspend fun insertProgram(program: ProgramEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: ProgramWeeklyRoutineCrossRef)

    @Query("SELECT * FROM program_weekly_routine_cross_ref WHERE programId = :programId")
    fun getProgramWeeklyRoutineCrossRefs(programId: String): Flow<List<ProgramWeeklyRoutineCrossRef>>

    @Query("SELECT * FROM program_weekly_routine_cross_ref")
    fun getAllProgramWeeklyRoutineCrossRefs(): Flow<List<ProgramWeeklyRoutineCrossRef>>

    @Delete
    suspend fun deleteProgram(program: ProgramEntity)

    @Query("DELETE FROM programs WHERE id = :id")
    suspend fun deleteProgramById(id: String)
    
    @Query("DELETE FROM program_weekly_routine_cross_ref WHERE programId = :programId")
    suspend fun deleteProgramWeeklyRoutineCrossRefs(programId: String)

    @Query("DELETE FROM program_weekly_routine_cross_ref WHERE programId = :programId AND weekNumber = :week")
    suspend fun deleteProgramWeek(programId: String, week: Int)

    @Query("UPDATE programs SET isActive = 0")
    suspend fun deactivateAllPrograms()

    // The current week is counted from the day it starts, not from the day it was created
    @Query("UPDATE programs SET isActive = 1, startDate = :startDate WHERE id = :id")
    suspend fun activateProgram(id: String, startDate: Long)
    
    @Query("UPDATE programs SET isActive = 0 WHERE id = :id")
    suspend fun deactivateProgram(id: String)

    // --- Program Execution History ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgramExecution(execution: ProgramExecutionEntity)

    @Update
    suspend fun updateProgramExecution(execution: ProgramExecutionEntity)

    @Query("SELECT * FROM program_executions WHERE programId = :programId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveProgramExecution(programId: String): ProgramExecutionEntity?

    @Query("SELECT * FROM programs WHERE isActive = 1 AND isDeleted = 0 LIMIT 1")
    suspend fun getActiveProgram(): ProgramEntity?

    @Query("SELECT * FROM program_executions WHERE status = 'PAUSED'")
    fun getPausedProgramExecutions(): Flow<List<ProgramExecutionEntity>>

    @Query("SELECT * FROM program_executions WHERE status = 'COMPLETED'")
    fun getFinishedProgramExecutions(): Flow<List<ProgramExecutionEntity>>

    @Query("SELECT * FROM program_executions WHERE programId = :programId AND status = 'PAUSED' ORDER BY endDate DESC LIMIT 1")
    suspend fun getPausedProgramExecution(programId: String): ProgramExecutionEntity?

    @Query("UPDATE program_executions SET currentWeek = :week WHERE programId = :programId AND status = 'ACTIVE'")
    suspend fun setProgramWeek(programId: String, week: Int)

    @Query("SELECT id FROM weekly_routines WHERE isDeleted = 1")
    suspend fun getDeletedWeeklyRoutineIds(): List<String>

    @Query("SELECT * FROM program_executions WHERE programId = :programId ORDER BY startDate DESC")
    fun getProgramExecutions(programId: String): Flow<List<ProgramExecutionEntity>>
    
    // --- Ghost Data ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineGhostData(ghostData: RoutineGhostDataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRoutineGhostData(ghostData: WeeklyRoutineGhostDataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgramGhostData(ghostData: ProgramGhostDataEntity)

    @Query("SELECT ghostDataJson FROM routine_ghost_data WHERE routineId = :routineId")
    suspend fun getRoutineGhostData(routineId: String): String?
    
    @Query("SELECT ghostDataJson FROM weekly_routine_ghost_data WHERE weeklyRoutineId = :weeklyRoutineId")
    suspend fun getWeeklyRoutineGhostData(weeklyRoutineId: String): String?
    
    @Query("SELECT ghostDataJson FROM program_ghost_data WHERE programId = :programId")
    suspend fun getProgramGhostData(programId: String): String?

    /** Varias escrituras de una misma acción: o todas o ninguna. */
    @Transaction
    suspend fun together(block: suspend () -> Unit) = block()

    /** Guarda una rutina entera o nada: si algo falla a medias, se queda como estaba. */
    @Transaction
    suspend fun saveRoutine(routine: RoutineEntity, exercises: List<RoutineExerciseCrossRef>, sets: List<RoutineSetEntity>) {
        insertRoutine(routine)
        deleteRoutineExerciseCrossRefs(routine.id)
        deleteRoutineSets(routine.id)
        exercises.forEach { insertRoutineExerciseCrossRef(it) }
        sets.forEach { insertRoutineSet(it) }
    }

    // --- Routine Sets (Detailed Planning) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineSet(routineSet: RoutineSetEntity)

    @Query("DELETE FROM routine_sets WHERE routineId = :routineId")
    suspend fun deleteRoutineSets(routineId: String)

    @Query("SELECT * FROM routine_sets WHERE routineId = :routineId ORDER BY exerciseId ASC, setNumber ASC")
    fun getRoutineSets(routineId: String): Flow<List<RoutineSetEntity>>

    @Query("SELECT * FROM routine_sets")
    fun getAllRoutineSets(): Flow<List<RoutineSetEntity>>

    /** Añade un ejercicio al final de una rutina, con sus series. */
    @Transaction
    suspend fun addToRoutine(line: RoutineExerciseCrossRef, sets: List<RoutineSetEntity>) {
        insertRoutineExerciseCrossRef(line)
        sets.forEach { insertRoutineSet(it) }
    }

    @Query("DELETE FROM routine_exercise_cross_ref WHERE routineId = :routineId AND exerciseId = :exerciseId")
    suspend fun deleteFromRoutine(routineId: String, exerciseId: String)

    @Query("DELETE FROM routine_sets WHERE routineId = :routineId AND exerciseId = :exerciseId")
    suspend fun deleteSetsOf(routineId: String, exerciseId: String)

    // --- Daily Routine Completions (Progress Tracking) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyCompletion(completion: DailyRoutineCompletionEntity)

    @Query("SELECT * FROM daily_routine_completions WHERE executionId = :executionId ORDER BY completedAt")
    fun getCompletionsForExecution(executionId: String): Flow<List<DailyRoutineCompletionEntity>>

    @Query("SELECT * FROM daily_routine_completions WHERE executionId = :executionId AND dayOfWeek = :day")
    suspend fun getCompletionsForDay(executionId: String, day: String): List<DailyRoutineCompletionEntity>

    @Query("DELETE FROM daily_routine_completions WHERE executionId = :executionId")
    suspend fun deleteCompletionsForExecution(executionId: String)

    // --- Program Progress Updates ---
    @Query("UPDATE program_executions SET currentWeek = :week, currentDayOfWeek = :day, totalRoutinesCompleted = totalRoutinesCompleted + 1 WHERE executionId = :executionId")
    suspend fun updateProgramProgress(executionId: String, week: Int, day: String?)

    // --- Soft-Delete ---
    @Query("UPDATE routines SET isDeleted = 1, deletedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteRoutine(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE weekly_routines SET isDeleted = 1, deletedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteWeeklyRoutine(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE programs SET isDeleted = 1, deletedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteProgram(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE routines SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restoreRoutine(id: String)

    @Query("UPDATE weekly_routines SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restoreWeeklyRoutine(id: String)

    @Query("UPDATE programs SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restoreProgram(id: String)

    @Query("SELECT * FROM routines WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM weekly_routines WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedWeeklyRoutines(): Flow<List<WeeklyRoutineEntity>>

    @Query("SELECT * FROM programs WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedPrograms(): Flow<List<ProgramEntity>>

    // --- Favorites ---
    @Query("UPDATE routines SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleRoutineFavorite(id: String)

    @Query("UPDATE weekly_routines SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleWeeklyRoutineFavorite(id: String)

    @Query("UPDATE programs SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleProgramFavorite(id: String)
}

/** El color propio de una rutina. */
data class RoutineColor(val id: String, val color: String)
