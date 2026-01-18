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
    
    fun getProgramWeeklyRoutineCrossRefs(id: String): Flow<List<ProgramWeeklyRoutineCrossRef>>

    suspend fun insertRoutine(routine: RoutineEntity)
    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)
    suspend fun insertProgram(program: ProgramEntity)

    suspend fun insertRoutineExerciseCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef)
    suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef)
    
    suspend fun setWeeklyRoutineActive(id: String)
    suspend fun setWeeklyRoutineInactive(id: String)
    suspend fun deleteRoutine(id: String)
    suspend fun deleteWeeklyRoutine(id: String)
    
    // Edit support
    suspend fun updateRoutine(routine: RoutineEntity)
    suspend fun deleteRoutineExerciseCrossRefs(routineId: String)
    
    // Helper to check if data exists (for seeding)
    suspend fun hasRoutines(): Boolean
    suspend fun hasWeeklyRoutines(): Boolean
    suspend fun hasPrograms(): Boolean
}
