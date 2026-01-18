package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.*
import com.schwarckstudio.lionfitness.data.local.entity.*
import com.schwarckstudio.lionfitness.data.local.relation.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    // --- Individual Routines ---
    @Transaction
    @Query("SELECT * FROM routines")
    fun getAllIndividualRoutines(): Flow<List<RoutineWithExercises>>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :id")
    fun getRoutineById(id: String): Flow<RoutineWithExercises?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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
            cref.sets, 
            cref.reps, 
            cref.orderIndex 
        FROM exercises e
        INNER JOIN routine_exercise_cross_ref cref ON e.id = cref.exerciseId
        WHERE cref.routineId = :routineId
        ORDER BY cref.orderIndex ASC
    """)
    fun getRoutineExercisesDetails(routineId: String): Flow<List<com.schwarckstudio.lionfitness.data.model.RoutineExerciseDetails>>


    // --- Weekly Routines ---
    @Transaction
    @Query("SELECT * FROM weekly_routines")
    fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineWithRoutines>>

    @Transaction
    @Query("SELECT * FROM weekly_routines WHERE id = :id")
    fun getWeeklyRoutineById(id: String): Flow<WeeklyRoutineWithRoutines?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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

    @Query("DELETE FROM weekly_routine_routine_cross_ref WHERE weeklyRoutineId = :weeklyRoutineId")
    suspend fun deleteWeeklyRoutineCrossRefs(weeklyRoutineId: String)

    @Delete
    suspend fun deleteWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    // --- Programs ---
    @Transaction
    @Query("SELECT * FROM programs")
    fun getAllPrograms(): Flow<List<ProgramWithWeeklyRoutines>>

    @Transaction
    @Query("SELECT * FROM programs WHERE id = :id")
    fun getProgramById(id: String): Flow<ProgramWithWeeklyRoutines?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: ProgramEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: ProgramWeeklyRoutineCrossRef)

    @Query("SELECT * FROM program_weekly_routine_cross_ref WHERE programId = :programId")
    fun getProgramWeeklyRoutineCrossRefs(programId: String): Flow<List<ProgramWeeklyRoutineCrossRef>>

    @Delete
    suspend fun deleteProgram(program: ProgramEntity)
    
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
}
