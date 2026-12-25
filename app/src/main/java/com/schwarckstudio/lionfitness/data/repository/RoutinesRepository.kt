package com.schwarckstudio.lionfitness.data.repository

import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.relation.ProgramWithWeeklyRoutines
import com.schwarckstudio.lionfitness.data.local.relation.RoutineWithExercises
import com.schwarckstudio.lionfitness.data.local.relation.WeeklyRoutineWithRoutines
import com.schwarckstudio.lionfitness.domain.logic.InUse
import java.time.LocalDate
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

    suspend fun insertWeeklyRoutine(weeklyRoutine: WeeklyRoutineEntity)
    suspend fun insertProgram(program: ProgramEntity)

    /** La rutina con sus ejercicios y series, de una vez. */
    suspend fun saveRoutine(
        routine: RoutineEntity,
        exercises: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef>,
        sets: List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>
    )
    /** Guarda un plan de la semana con sus [days], entero o nada. */
    suspend fun saveWeeklyRoutine(weekly: WeeklyRoutineEntity, days: List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef>)
    /** Guarda un programa con sus [weeks], entero o nada. */
    suspend fun saveProgram(program: ProgramEntity, weeks: List<com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef>)
    suspend fun insertWeeklyRoutineRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef)
    suspend fun insertProgramWeeklyRoutineCrossRef(crossRef: com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef)
    
    /** Lo que se sigue ahora: programa, semana y plan. */
    val inUse: Flow<InUse>

    /** Los programas en pausa y la semana en la que se quedaron. */
    val pausedPrograms: Flow<Map<String, Int>>

    /** Cuándo se completó por última vez cada programa. */
    val finishedPrograms: Flow<Map<String, Long>>

    /** Pone cada cosa donde toca hoy: cambia de plan al cambiar de semana y termina el programa que ya pasó. */
    suspend fun syncPlans()

    /** Si lo que se sigue es un programa que esta semana lleva otro plan, el programa se queda en pausa. */
    suspend fun setWeeklyRoutineActive(id: String)
    suspend fun setWeeklyRoutineInactive(id: String, reason: String? = null)

    /** Las veces que se siguió un plan, de la más reciente a la más antigua. */
    fun weeklyRuns(weeklyRoutineId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity>>
    
    suspend fun deleteRoutine(id: String)
    suspend fun deleteWeeklyRoutine(id: String)
    suspend fun deleteProgram(id: String)
    
    // Edit support
    suspend fun clearWeeklyRoutineCrossRefs(weeklyRoutineId: String)
    suspend fun deleteProgramWeeklyRoutineCrossRefs(programId: String)
    
    // Helper to check if data exists (for seeding)
    suspend fun hasRoutines(): Boolean
    suspend fun hasWeeklyRoutines(): Boolean
    suspend fun hasPrograms(): Boolean

    // Program Activation
    /** Empieza el programa por su primera semana el día [start]; sin él, hoy. El que hubiera en marcha se queda en pausa. */
    suspend fun activateProgram(programId: String, start: LocalDate? = null)

    /** Sigue un programa en pausa por la semana en la que se quedó. */
    suspend fun resumeProgram(programId: String)
    suspend fun pauseProgram(programId: String)

    /** Pone otro plan en una sola semana de un programa; el resto queda igual. Si es la de ahora, se pasa a él en el acto. */
    suspend fun changeProgramWeek(programId: String, week: Int, planId: String)
    suspend fun stopProgram(programId: String, reason: String? = null)

    /** Apunta en el plan que se sigue un entreno de una de sus rutinas; si era lo último del programa, lo termina. */
    suspend fun recordInPlan(routineId: String, sessionId: String)

    /** Las veces que se siguió un programa, de la más reciente a la más antigua. */
    fun programRuns(programId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.ProgramExecutionEntity>>

    // Active Training Support
    fun getRoutineSets(routineId: String): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>>
    fun getAllRoutineSets(): Flow<List<com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity>>

    /** Pone [sets] series de un ejercicio al final de una rutina. Si ya lo lleva, no toca nada y devuelve `false`. */
    suspend fun addExercise(routineId: String, exerciseId: String, sets: Int): Boolean

    /** Lo quita con sus series: deshacer lo anterior. */
    suspend fun removeExercise(routineId: String, exerciseId: String)

    // Progress Tracking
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

    /** Null le devuelve el de lo que más trabaja. */
    suspend fun setRoutineColor(id: String, color: String?)

    /** Null la saca de donde esté. Una carpeta es el nombre que comparten sus rutinas: sin ninguna, ya no hay carpeta. */
    suspend fun setRoutineFolder(id: String, folder: String?)

    /** Con [new] nulo se deshace, y sus rutinas quedan sueltas. */
    suspend fun renameFolder(old: String, new: String?)

    /** El color de cada rutina, por su id: el que se le puso, en hexadecimal, o el nombre de lo que más trabaja (`toneIn`). */
    val routineColors: Flow<Map<String, String>>
    suspend fun toggleWeeklyRoutineFavorite(id: String)
    suspend fun toggleProgramFavorite(id: String)
}
