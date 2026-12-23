package com.schwarckstudio.lionfitness.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.domain.logic.InUse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** The program leads the weekly plan and the plan leads the routine of each day, without ever locking anything. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class PlansInUseTest {

    private lateinit var db: LionDatabase
    private lateinit var repository: RoutinesRepositoryImpl
    private val monday = LocalDate.of(2026, 12, 14)
    private var now = monday.atTime(18, 0)

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), LionDatabase::class.java).allowMainThreadQueries().build()
        repository = RoutinesRepositoryImpl(db.routineDao()).apply { clock = { now } }
        listOf("push", "legs").forEach { repository.saveRoutine(routine(it), emptyList(), emptyList()) }
        listOf("ppl", "heavy", "loose").forEach { plan ->
            repository.insertWeeklyRoutine(weekly(plan))
            repository.insertWeeklyRoutineRoutineCrossRef(WeeklyRoutineRoutineCrossRef(plan, "push", "L", 0))
            repository.insertWeeklyRoutineRoutineCrossRef(WeeklyRoutineRoutineCrossRef(plan, "legs", "J", 0))
        }
        program("strength", "ppl", "ppl", "heavy")
        program("volume", "loose", "loose")
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun theProgramChangesThePlanWhenTheWeekChanges() = runBlocking {
        repository.activateProgram("strength")
        assertEquals(using("strength", 1, 3, "ppl"), inUse())
        on(monday.plusDays(8))
        assertEquals(using("strength", 2, 3, "ppl"), inUse())
        on(monday.plusDays(14))
        assertEquals(using("strength", 3, 3, "heavy"), inUse())
        assertEquals("the plan of the first weeks was completed", listOf(ExecutionStatus.COMPLETED), runsOfPlan("ppl"))
        assertEquals(listOf(ExecutionStatus.ACTIVE), runsOfPlan("heavy"))
    }

    @Test
    fun aProgramEndsByItselfAndTakesItsPlanWithIt() = runBlocking {
        repository.activateProgram("strength")
        on(monday.plusDays(21))
        assertEquals(InUse(), inUse())
        assertEquals(listOf(ExecutionStatus.COMPLETED), runsOfProgram("strength"))
    }

    @Test
    fun theLastWorkoutOfTheLastWeekEndsTheProgram() = runBlocking {
        repository.activateProgram("strength")
        on(monday.plusDays(14))
        repository.recordInPlan("push", "a")
        assertEquals("strength", inUse().programId)
        on(monday.plusDays(18))
        repository.recordInPlan("legs", "b")
        assertEquals(InUse(), inUse())
        assertEquals(listOf(ExecutionStatus.COMPLETED), runsOfProgram("strength"))
    }

    @Test
    fun aWorkoutIsCountedInTheWeekTheProgramIsIn() = runBlocking {
        repository.activateProgram("strength")
        on(monday.plusDays(7))
        repository.recordInPlan("push", "a")
        repository.recordInPlan("other", "b")
        val run = repository.getActiveProgramExecution("strength")!!
        assertEquals(2, run.currentWeek)
        assertEquals("a routine from elsewhere is not from the plan", 1, run.totalRoutinesCompleted)
    }

    @Test
    fun anotherPlanCanAlwaysBeUsedAndTheProgramWaits() = runBlocking {
        repository.activateProgram("strength")
        on(monday.plusDays(9))
        repository.setWeeklyRoutineActive("loose")
        assertEquals(InUse(planId = "loose", planName = "loose"), inUse())
        assertEquals(mapOf("strength" to 2), repository.pausedPrograms.first())
        // Weeks go by with the other plan and the program does not move
        on(monday.plusDays(40))
        assertEquals("loose", inUse().planId)
        repository.resumeProgram("strength")
        assertEquals(using("strength", 2, 3, "ppl"), inUse())
        assertEquals("it is the same run", listOf(ExecutionStatus.ACTIVE), runsOfProgram("strength"))
        assertEquals(emptyMap<String, Int>(), repository.pausedPrograms.first())
        on(monday.plusDays(42))
        assertEquals(using("strength", 3, 3, "heavy"), inUse())
    }

    @Test
    fun usingThePlanTheProgramAlreadyLeadsChangesNothing() = runBlocking {
        repository.activateProgram("strength")
        repository.setWeeklyRoutineActive("ppl")
        assertEquals(using("strength", 1, 3, "ppl"), inUse())
        assertEquals(1, runsOfPlan("ppl").size)
    }

    @Test
    fun thePlanOfAProgramCanBeLeftAndTheProgramWaits() = runBlocking {
        repository.activateProgram("strength")
        repository.setWeeklyRoutineInactive("ppl", "Viaje")
        assertEquals(InUse(), inUse())
        assertEquals(mapOf("strength" to 1), repository.pausedPrograms.first())
    }

    @Test
    fun anotherProgramPausesTheFirstAndStoppingItLeavesNothingInUse() = runBlocking {
        repository.activateProgram("strength")
        repository.activateProgram("volume")
        assertEquals(using("volume", 1, 2, "loose"), inUse())
        assertEquals(mapOf("strength" to 1), repository.pausedPrograms.first())
        repository.stopProgram("volume", "Ya no")
        assertEquals("its plan goes with it", InUse(), inUse())
        repository.stopProgram("strength")
        assertEquals(emptyMap<String, Int>(), repository.pausedPrograms.first())
    }

    @Test
    fun startingOverClosesThePausedRun() = runBlocking {
        repository.activateProgram("strength")
        repository.pauseProgram("strength")
        on(monday.plusDays(7))
        repository.activateProgram("strength")
        assertEquals(using("strength", 1, 3, "ppl"), inUse())
        assertEquals(listOf(ExecutionStatus.ACTIVE, ExecutionStatus.CANCELLED), runsOfProgram("strength"))
    }

    @Test
    fun aProgramCanStartNextMondayAndUntilThenThePlanStays() = runBlocking {
        repository.setWeeklyRoutineActive("loose")
        repository.activateProgram("strength", monday.plusDays(7))
        assertEquals(InUse("strength", "strength", 0, 3, "loose", "loose"), inUse())
        repository.setWeeklyRoutineActive("heavy")
        assertEquals("a program that has not started does not mind", InUse("strength", "strength", 0, 3, "heavy", "heavy"), inUse())
        on(monday.plusDays(7))
        assertEquals(using("strength", 1, 3, "ppl"), inUse())
    }

    @Test
    fun nothingInTheTrashIsInUseAndItComesBackPaused() = runBlocking {
        repository.activateProgram("strength")
        repository.softDeleteProgram("strength")
        assertEquals(InUse(), inUse())
        repository.restoreProgram("strength")
        assertEquals(mapOf("strength" to 1), repository.pausedPrograms.first())

        repository.resumeProgram("strength")
        repository.softDeleteWeeklyRoutine("ppl")
        assertNull(inUse().planId)
        repository.restoreWeeklyRoutine("ppl")
        assertEquals("the plan is back but nobody asked to use it", InUse(), inUse())
    }

    @Test
    fun aWeekWithoutAPlanRestsAndTheNextOneGoesOn() = runBlocking {
        repository.activateProgram("strength")
        db.routineDao().softDeleteWeeklyRoutine("heavy")
        on(monday.plusDays(14))
        assertEquals(InUse("strength", "strength", 3, 3), inUse())
        repository.restoreWeeklyRoutine("heavy")
        assertEquals(using("strength", 3, 3, "heavy"), inUse())
    }

    @Test
    fun oneWeekCanFollowAnotherPlanAndTheRestStayTheSame() = runBlocking {
        db.routineDao().insertProgramWeeklyRoutineCrossRef(ProgramWeeklyRoutineCrossRef("strength", "ppl", 2, phaseNumber = 1, phaseName = "Base", phaseFocus = "Fuerza"))
        repository.activateProgram("strength")
        repository.changeProgramWeek("strength", 2, "loose")
        assertEquals("this week goes on", using("strength", 1, 3, "ppl"), inUse())
        on(monday.plusDays(7))
        assertEquals(using("strength", 2, 3, "loose"), inUse())
        val weeks = repository.getProgramWeeklyRoutineCrossRefs("strength").first().sortedBy { it.weekNumber }
        assertEquals(listOf("ppl", "loose", "heavy"), weeks.map { it.weeklyRoutineId })
        assertEquals("the phase keeps what was written", "Base" to "Fuerza", weeks[1].phaseName to weeks[1].phaseFocus)
        repository.changeProgramWeek("strength", 2, "ppl")
        assertEquals("changing the current one takes effect at once", using("strength", 2, 3, "ppl"), inUse())
    }

    private suspend fun on(day: LocalDate) {
        now = day.atTime(9, 0)
        repository.syncPlans()
    }

    private suspend fun inUse() = repository.inUse.first()
    private fun using(program: String, week: Int, weeks: Int, plan: String) = InUse(program, program, week, weeks, plan, plan)
    private suspend fun runsOfPlan(id: String) = repository.weeklyRuns(id).first().map { it.status }
    private suspend fun runsOfProgram(id: String) = repository.programRuns(id).first().map { it.status }

    private suspend fun program(id: String, vararg plans: String) {
        repository.insertProgram(
            ProgramEntity(
                id = id, name = id, description = null, executionCount = 0, isActive = false, isAiCreated = false, isSynced = false, userNotes = "", aiAnalysis = "",
                compositionQuality = 0f, lastPerformed = null, startDate = 0, endDate = 0, difficulty = Difficulty.INTERMEDIATE, recordsInProgram = emptyList(),
                weightVolume = 0.0, setVolume = 0, weeklyCalories = emptyMap(), programBpm = emptyMap()
            )
        )
        plans.forEachIndexed { week, plan -> repository.insertProgramWeeklyRoutineCrossRef(ProgramWeeklyRoutineCrossRef(id, plan, week + 1)) }
    }

    private fun weekly(id: String) = WeeklyRoutineEntity(
        id = id, name = id, description = null, difficulty = Difficulty.INTERMEDIATE, muscleFocusStats = emptyMap(), totalTime = 0, compositionQuality = 0f, isActive = false,
        isAiCreated = false, setVolume = 0, isProgramExecution = false, isIndividualExecution = false, isSynced = false, aiAnalysis = "", executionCount = 0, userNotes = "",
        startDate = 0, endDate = 0, lastPerformed = null, recordsInRoutine = emptyList(), weightVolume = 0.0, dailyCalories = emptyMap(), weeklyBpm = emptyMap(), avgRir = 0f
    )

    private fun routine(id: String) = RoutineEntity(
        id = id, name = id, isAiCreated = false, isSynced = false, executionCount = 0, userNotes = "", description = null, muscleGroups = emptyList(), equipmentUsed = emptyList(),
        lastPerformed = null, difficulty = Difficulty.INTERMEDIATE, recordsInRoutine = emptyList(), weightVolume = 0.0, setVolume = 0, achievedRecords = emptyList(),
        caloriesBurned = 0, userBpm = 0, avgRir = 0f, activeDuration = 0, userDuration = 0, suggestedDuration = 0
    )
}
