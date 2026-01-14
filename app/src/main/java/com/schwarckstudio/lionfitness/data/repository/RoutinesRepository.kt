package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import kotlinx.coroutines.flow.Flow

interface RoutinesRepository {
    fun getAllIndividualRoutines(): Flow<List<RoutineWithExercises>>
    fun getAllWeeklyRoutines(): Flow<List<WeeklyRoutineWithRoutines>>
    fun getAllPrograms(): Flow<List<ProgramWithWeeklyRoutines>>

    suspend fun getRoutineById(id: String): RoutineWithExercises?
    suspend fun getWeeklyRoutineById(id: String): WeeklyRoutineWithRoutines?
    suspend fun getProgramById(id: String): ProgramWithWeeklyRoutines?

    suspend fun insertRoutine(routine: RoutineEntity)
    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)
    suspend fun insertProgram(program: ProgramEntity)

    suspend fun insertRoutineExerciseCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef)
    suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef)
    
    // Helper to check if data exists (for seeding)
    suspend fun hasRoutines(): Boolean
    suspend fun hasWeeklyRoutines(): Boolean
    suspend fun hasPrograms(): Boolean
}
