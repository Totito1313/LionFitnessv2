package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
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

    override suspend fun getRoutineById(id: String): RoutineWithExercises? {
        return routineDao.getRoutineById(id)
    }

    override suspend fun getWeeklyRoutineById(id: String): WeeklyRoutineWithRoutines? {
        return routineDao.getWeeklyRoutineById(id)
    }

    override suspend fun getProgramById(id: String): ProgramWithWeeklyRoutines? {
        return routineDao.getProgramById(id)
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

    override suspend fun hasRoutines(): Boolean {
        return routineDao.getAllIndividualRoutines().firstOrNull()?.isNotEmpty() == true
    }

    override suspend fun hasWeeklyRoutines(): Boolean {
        return routineDao.getAllWeeklyRoutines().firstOrNull()?.isNotEmpty() == true
    }

    override suspend fun hasPrograms(): Boolean {
        return routineDao.getAllPrograms().firstOrNull()?.isNotEmpty() == true
    }
}
