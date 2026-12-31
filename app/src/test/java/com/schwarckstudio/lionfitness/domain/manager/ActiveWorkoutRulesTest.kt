package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.domain.logic.WarmupStep
import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.WorkoutDraftStore
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.domain.usecase.CompleteRoutineInPlanUseCase
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class ActiveWorkoutRulesTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val drafts = WorkoutDraftStore(context)
    private lateinit var db: LionDatabase
    private lateinit var workouts: WorkoutRepositoryImpl
    private lateinit var manager: ActiveWorkoutManager
    private lateinit var finish: FinishWorkoutUseCase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        runBlocking { db.exerciseDao().upsertExercise(press) }
        runBlocking { db.exerciseDao().upsertExercise(row) }
        val routines = RoutinesRepositoryImpl(db.routineDao())
        workouts = WorkoutRepositoryImpl(db.workoutDao())
        manager = newManager()
        finish = FinishWorkoutUseCase(workouts, manager, routines, CompleteRoutineInPlanUseCase(routines))
    }

    /** Uno nuevo es lo que hay después de que Android cierre la app. */
    private fun newManager(): ActiveWorkoutManager {
        val offline = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        return ActiveWorkoutManager(workouts, ExerciseRepository(db.exerciseDao(), ServerCatalog(context), offline, context), NoWatch, SettingsRepositoryImpl(context), drafts)
    }

    @After
    fun tearDown() {
        manager.cancelWorkout()
        db.close()
    }

    @Test
    fun theSessionStoresTheVolumeLifted() {
        start(sets = 2)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        manager.completeSet(press.id, 1, Mark(62.5, 8), null)
        val id = finishWorkout()

        assertEquals(60.0 * 10 + 62.5 * 8, runBlocking { db.workoutDao().getSessionWithSets(id).first()!!.session.totalVolumeKg!! }, 0.01)
    }

    @Test
    fun thereIsRestBetweenSetsButNotAfterTheLastOne() {
        start(sets = 2)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        waitFor { manager.state.value.isRestTimerRunning }

        manager.completeSet(press.id, 1, Mark(60.0, 10), null)
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(manager.state.value.isRestTimerRunning)
    }

    @Test
    fun theSetDoneFromTheNotificationIsOfTheOpenedExercise() {
        val sets = { id: String -> List(2) { ActiveWorkoutSet("$id$it", id, it + 1, SetType.NORMAL, 60.0, 10) } }
        manager.startWorkout("Day", listOf(ActiveWorkoutExercise(press.id, "Press", sets = sets(press.id)), ActiveWorkoutExercise(row.id, "Row", sets = sets(row.id))))
        waitFor { manager.state.value.isActive }
        manager.openExercise(row.id)
        // Closed by Android halfway: it comes back on the same one
        waitFor { runBlocking { drafts.load() }?.openId == row.id }

        manager.completeNextSet()
        fun done(id: String) = manager.state.value.exercises.single { it.exerciseId == id }.completedSets
        assertEquals(1, done(row.id))
        assertEquals(0, done(press.id))
        assertNull("after a set, the order rules again", manager.state.value.openId)
        assertEquals(row.id, manager.state.value.next?.exercise?.exerciseId)

        manager.postponeExercise(row.id)
        assertEquals(press.id, manager.state.value.next?.exercise?.exerciseId)
    }

    @Test
    fun theRestIsTheOneInThePlan() {
        start(sets = 2, restSeconds = 37)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        waitFor { manager.state.value.isRestTimerRunning }

        assertEquals(37, manager.state.value.restTimeTotal)
    }

    @Test
    fun onlyOneSetPerExerciseIsTheRecord() {
        start(sets = 1)
        manager.completeSet(press.id, 0, Mark(50.0, 10), null)
        finishWorkout()
        manager.cancelWorkout()

        start(sets = 3)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        manager.completeSet(press.id, 1, Mark(70.0, 10), null)
        manager.completeSet(press.id, 2, Mark(65.0, 10), null)
        waitFor { records().isNotEmpty() && records().single() == 1 }

        assertEquals(listOf(1), records())
    }

    @Test
    fun theFirstWorkoutEverHasNoRecords() {
        start(sets = 1)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        val id = finishWorkout()

        assertFalse(runBlocking { db.workoutDao().getSessionWithSets(id).first()!!.sets.single().isPersonalRecord })
    }

    @Test
    fun theWorkoutGoesOnAfterTheAppWasClosed() {
        start(sets = 3, restSeconds = 120)
        manager.updateSetValues(press.id, 1, SetInput(62.5, 8))
        manager.completeSet(press.id, 0, Mark(60.0, 10), 8f)
        waitFor { manager.state.value.isRestTimerRunning && savedDraft()?.restEndsAt != null }
        val before = manager.state.value

        val after = newManager().also { reopened -> waitForRestore(reopened) }.state.value
        assertEquals(before.sessionId, after.sessionId)
        assertEquals(before.exercises, after.exercises)
        assertTrue("the rest goes on too", after.isRestTimerRunning && after.restTimeRemaining in 110..120)
        assertEquals(120, after.restTimeTotal)
    }

    @Test
    fun aFinishedOrDiscardedWorkoutDoesNotComeBack() {
        start(sets = 1)
        waitFor { savedDraft() != null }
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        finishWorkout()
        waitFor { savedDraft() == null }

        manager.cancelWorkout()
        start(sets = 1)
        waitFor { savedDraft() != null }
        manager.cancelWorkout()
        waitFor { savedDraft() == null }
    }

    @Test
    fun aWorkoutAlreadyInTheHistoryIsNotSavedTwice() {
        start(sets = 1)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        waitFor { savedDraft()?.exercises?.single()?.isCompleted == true }
        val draft = savedDraft()!!
        finishWorkout()
        waitFor { savedDraft() == null }
        // La app se cerró entre guardarlo y olvidar el borrador
        runBlocking { drafts.save(draft) }

        val reopened = newManager()
        waitForRestore(reopened)
        assertFalse(reopened.state.value.isActive)
        assertNull(savedDraft())
    }

    @Test
    fun aSupersetRestsOnlyWhenTheRoundIsOver() {
        start(sets = 2, restSeconds = 60, others = listOf(row))
        manager.linkWithNext(press.id)

        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(manager.state.value.isRestTimerRunning)

        manager.completeSet(row.id, 0, Mark(50.0, 10), null)
        waitFor { manager.state.value.isRestTimerRunning }
    }

    @Test
    fun swappingAnExerciseKeepsWhatWasDone() {
        start(sets = 3)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        manager.replaceExercise(press.id, row.id)
        waitFor { manager.state.value.exercises.size == 2 }

        val (old, new) = manager.state.value.exercises
        assertEquals(listOf(true), old.sets.map { it.isCompleted })
        assertEquals(row.id, new.exerciseId)
        assertEquals("the two that were left", 2, new.sets.size)
        assertEquals("the weight of another exercise means nothing here", 0.0, new.sets.first().weightToLog, 0.0)
    }

    @Test
    fun theButtonInTheNotificationLogsTheNextSet() {
        start(sets = 2)
        manager.completeNextSet()
        assertEquals("without reps there is nothing to log", 0, manager.state.value.completedSets)

        manager.updateSetValues(press.id, 0, SetInput(60.0, 10))
        manager.completeNextSet()
        assertEquals(1, manager.state.value.completedSets)

        manager.completeNextSet()
        assertEquals(2, manager.state.value.completedSets)
        assertEquals("the same as the one before", Mark(60.0, 10), manager.state.value.exercises.single().sets.last().toLog(Measure.WEIGHT))
    }

    @Test
    fun aHoldIsKeptInSecondsAndComesBackNextTime() {
        startOne(plank, Measure.TIME)
        manager.completeSet(plank.id, 0, Mark(seconds = 75), null)
        val saved = runBlocking { db.workoutDao().getSessionWithSets(finishWorkout()).first()!!.sets.single() }
        assertEquals(75, saved.timeDuration)
        assertEquals(0, saved.reps)

        manager.cancelWorkout()
        startOne(plank, Measure.TIME)
        waitFor { manager.state.value.exercises.single().sets.single().previousSeconds != null }
        val next = manager.state.value.exercises.single().sets.single()
        assertEquals("the same as last time until something else is typed", Mark(seconds = 75), next.toLog(Measure.TIME))
        assertNull("it was not zero reps", next.previousReps)
    }

    @Test
    fun aHoldThatLastsLongerIsARecord() {
        startOne(plank, Measure.TIME)
        manager.completeSet(plank.id, 0, Mark(seconds = 60), null)
        finishWorkout()

        manager.cancelWorkout()
        startOne(plank, Measure.TIME)
        manager.completeSet(plank.id, 0, Mark(seconds = 61), null)
        waitFor { records().isNotEmpty() }
    }

    @Test
    fun aRunIsKeptWithItsDistanceAndLiftsNoKilos() {
        startOne(plank.copy(id = "run", bodyPart = "cardio"), Measure.DISTANCE)
        manager.updateSetValues("run", 0, SetInput(meters = 5200.0))
        manager.updateSetValues("run", 0, manager.state.value.exercises.single().sets.single().input.copy(seconds = 1690))
        manager.completeNextSet()
        val session = runBlocking { db.workoutDao().getSessionWithSets(finishWorkout()).first()!! }
        assertEquals(5200.0, session.sets.single().distance!!, 0.0)
        assertEquals(1690, session.sets.single().timeDuration)
        assertEquals(0.0, session.session.totalVolumeKg, 0.0)
    }

    /** The training screen came back with the app and started an empty workout before the one left halfway had been read. */
    @Test
    fun aWorkoutLeftHalfwayIsNotReplacedByTheScreenThatComesBack() {
        start(sets = 2)
        manager.completeSet(press.id, 0, Mark(60.0, 10), null)
        waitFor { savedDraft()?.exercises?.single()?.sets?.first()?.isCompleted == true }
        val id = manager.state.value.sessionId

        val reborn = newManager()
        reborn.startWorkout("Entreno libre", emptyList())
        waitForRestore(reborn)
        waitFor { reborn.state.value.isActive }

        assertEquals(id, reborn.state.value.sessionId)
        assertTrue(reborn.state.value.exercises.single().sets.first().isCompleted)
        assertEquals(id, savedDraft()?.sessionId)
    }

    @Test
    fun aWorkoutLeftHalfwayIsNotReplacedByRepeatingAnother() {
        start(sets = 1)
        manager.completeSet(press.id, 0, Mark(50.0, 10), null)
        val past = finishWorkout()
        manager.cancelWorkout()
        start(sets = 2)
        waitFor { savedDraft()?.exercises?.single()?.sets?.size == 2 }
        val id = manager.state.value.sessionId

        val reborn = newManager()
        reborn.startFromPreviousSession(past)
        waitForRestore(reborn)
        waitFor { reborn.state.value.isActive }

        assertEquals(id, reborn.state.value.sessionId)
    }

    @Test
    fun repeatingAWorkoutKeepsItsSupersets() {
        runBlocking { db.exerciseDao().upsertExercise(plank) }
        start(sets = 1, others = listOf(plank, row))
        manager.linkWithNext(press.id)
        waitFor { manager.state.value.exercises.first().supersetId != null }
        manager.state.value.exercises.forEach { manager.completeSet(it.exerciseId, 0, Mark(50.0, 10, 30), null) }
        val past = finishWorkout()
        manager.cancelWorkout()

        manager.startFromPreviousSession(past)
        waitFor { manager.state.value.isActive }
        val groups = manager.state.value.exercises.associate { it.exerciseId to it.supersetId }
        assertTrue(groups[press.id] != null && groups[press.id] == groups[plank.id])
        assertEquals("the one on its own stays on its own", null, groups[row.id])
    }

    @Test
    fun aWorkoutThatWasOpenBeforeTheUpdateStillLoads() {
        val old = """{"exerciseId":"0025","exerciseName":"Press","sets":[
            {"exerciseId":"0025","setNumber":1,"type":"NORMAL","weight":60.0,"reps":10,"isCompleted":true}]}"""
        val exercise = Json { ignoreUnknownKeys = true }.decodeFromString<ActiveWorkoutExercise>(old)
        assertEquals(Measure.WEIGHT, exercise.measure)
        assertEquals(Mark(60.0, 10), exercise.sets.single().toLog(exercise.measure))
    }

    @Test
    fun theRestFollowsHowHardTheSetWas() {
        start(sets = 3, restSeconds = 90)
        manager.completeSet(press.id, 0, Mark(60.0, 10), 10f)
        waitFor { manager.state.value.isRestTimerRunning }
        assertEquals("nothing left: half a minute more", 120, manager.state.value.restTimeTotal)

        // Se corrige mientras se descansa: sobraban cuatro
        manager.updateSetValues(press.id, 0, SetInput(60.0, 10, rpe = 6f))
        waitFor { manager.state.value.restTimeRemaining <= 60 }
        assertTrue(manager.state.value.isRestTimerRunning)

        runBlocking { SettingsRepositoryImpl(context).setRestAdapts(false) }
        manager.completeSet(press.id, 1, Mark(60.0, 10), 10f)
        waitFor { manager.state.value.restTimeTotal == 90 }
        runBlocking { SettingsRepositoryImpl(context).setRestAdapts(true) }
    }

    @Test
    fun theWarmupGoesFirstAndIsNeverDoubled() {
        start(sets = 2)
        val steps = listOf(WarmupStep(20.0, 10), WarmupStep(40.0, 5))
        manager.addWarmup(press.id, steps)
        manager.addWarmup(press.id, steps)
        val sets = manager.state.value.exercises.single().sets
        assertEquals(listOf(SetType.WARMUP, SetType.WARMUP, SetType.NORMAL, SetType.NORMAL), sets.map { it.type })
        assertEquals(listOf(1, 2, 3, 4), sets.map { it.setNumber })
        assertEquals(Mark(20.0, 10), sets.first().toLog(Measure.WEIGHT))

        manager.completeSet(press.id, 0, Mark(20.0, 10), null)
        assertEquals("warming up does not add volume", 0.0, manager.state.value.liveStats.totalVolumeKg, 0.0)
    }

    private fun startOne(exercise: ExerciseEntity, measure: Measure) {
        runBlocking { db.exerciseDao().upsertExercise(exercise) }
        manager.startWorkout(
            "Core",
            listOf(
                ActiveWorkoutExercise(
                    exerciseId = exercise.id, exerciseName = exercise.name, measure = measure,
                    sets = listOf(ActiveWorkoutSet(exerciseId = exercise.id, setNumber = 1, type = SetType.NORMAL, weight = null, reps = null))
                )
            )
        )
        waitFor { manager.state.value.isActive }
    }

    private fun savedDraft() = runBlocking { drafts.load() }

    private fun waitForRestore(manager: ActiveWorkoutManager) {
        val done = CoroutineScope(Dispatchers.Default).launch { manager.restore() }
        waitFor { done.isCompleted }
    }

    private fun records() = manager.state.value.exercises.single().sets.mapIndexedNotNull { index, set -> index.takeIf { set.isPersonalRecord } }

    private fun start(sets: Int, restSeconds: Int? = null, others: List<ExerciseEntity> = emptyList()) {
        manager.startWorkout(
            "Pecho",
            (listOf(press) + others).map { exercise ->
                ActiveWorkoutExercise(
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    sets = (1..sets).map {
                        ActiveWorkoutSet(
                            exerciseId = exercise.id, setNumber = it, type = SetType.NORMAL, weight = null, reps = null, restSeconds = restSeconds
                        )
                    }
                )
            }
        )
        waitFor { manager.state.value.isActive }
    }

    private fun finishWorkout(): String {
        val id = manager.state.value.sessionId!!
        runBlocking { finish() }
        return id
    }

    private fun waitFor(condition: () -> Boolean) {
        val limit = System.currentTimeMillis() + 5_000
        while (!condition()) {
            check(System.currentTimeMillis() < limit) { "Timed out" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
    }

    internal object NoWatch : WearableManager {
        override fun look() = Unit
        override fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long) = Unit
        override fun requestHeartRateUpdates(): Flow<Int> = emptyFlow()
        override fun sendCommand(action: String) = Unit
    }

    private val press = ExerciseEntity(
        id = "0025", name = "Press de banca", bodyPart = "chest", equipment = "barbell", target = "pectorals", gifUrl = null,
        secondaryMuscles = emptyList(), instructions = emptyList(), category = "strength", description = null, difficulty = "intermediate", language = "es"
    )

    private val plank = press.copy(id = "plank", name = "Plancha", bodyPart = "waist", equipment = "body weight", target = "abs")
    private val row = press.copy(id = "0027", name = "Remo con barra", bodyPart = "back", target = "upper back")
}
