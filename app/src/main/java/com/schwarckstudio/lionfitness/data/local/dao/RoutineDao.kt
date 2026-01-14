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
    suspend fun getRoutineById(id: String): RoutineWithExercises?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity)



    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExerciseCrossRef(crossRef: RoutineExerciseCrossRef)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)

    // --- Weekly Routines ---
    @Transaction
    @Query("SELECT * FROM weekly_routines")
    fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineWithRoutines>>

    @Transaction
    @Query("SELECT * FROM weekly_routines WHERE id = :id")
    suspend fun getWeeklyRoutineById(id: String): WeeklyRoutineWithRoutines?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: WeeklyRoutineRoutineCrossRef)

    @Delete
    suspend fun deleteWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    // --- Programs ---
    @Transaction
    @Query("SELECT * FROM programs")
    fun getAllPrograms(): Flow<List<ProgramWithWeeklyRoutines>>

    @Transaction
    @Query("SELECT * FROM programs WHERE id = :id")
    suspend fun getProgramById(id: String): ProgramWithWeeklyRoutines?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: ProgramEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: ProgramWeeklyRoutineCrossRef)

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
