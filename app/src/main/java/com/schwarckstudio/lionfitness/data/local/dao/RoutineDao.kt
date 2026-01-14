package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.*
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    // --- Individual Routines ---
    @Query("SELECT * FROM routines")
    fun getAllIndividualRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineById(id: String): RoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)

    // --- Weekly Routines ---
    @Query("SELECT * FROM weekly_routines")
    fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineEntity>>

    @Query("SELECT * FROM weekly_routines WHERE id = :id")
    suspend fun getWeeklyRoutineById(id: String): WeeklyRoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    @Delete
    suspend fun deleteWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)

    // --- Programs ---
    @Query("SELECT * FROM programs")
    fun getAllPrograms(): Flow<List<ProgramEntity>>

    @Query("SELECT * FROM programs WHERE id = :id")
    suspend fun getProgramById(id: String): ProgramEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: ProgramEntity)

    @Delete
    suspend fun deleteProgram(program: ProgramEntity)
}
