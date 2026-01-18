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

    override fun getProgramWeeklyRoutineCrossRefs(id: String): Flow<List<ProgramWeeklyRoutineCrossRef>> {
        return routineDao.getProgramWeeklyRoutineCrossRefs(id)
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

    override suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef) {
        routineDao.insertWeeklyRoutineRoutineCrossRef(crossRef)
    }

    override suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef) {
        routineDao.insertProgramWeeklyRoutineCrossRef(crossRef)
    }

    override suspend fun setWeeklyRoutineActive(id: String) {
        // Enforce single active routine logic
        // Verify if we can do this in a transaction block
        // For now, simple sequential calls
        routineDao.deactivateAllWeeklyRoutines()
        routineDao.activateWeeklyRoutine(id)
    }

    override suspend fun setWeeklyRoutineInactive(id: String) {
        routineDao.deactivateWeeklyRoutine(id)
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
    
    override suspend fun updateRoutine(routine: RoutineEntity) {
        routineDao.updateRoutine(routine)
    }
    
    override suspend fun deleteRoutineExerciseCrossRefs(routineId: String) {
        routineDao.deleteRoutineExerciseCrossRefs(routineId)
    }
}
