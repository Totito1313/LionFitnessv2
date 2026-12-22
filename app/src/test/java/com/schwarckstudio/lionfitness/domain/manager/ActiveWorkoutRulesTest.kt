package com.schwarckstudio.lionfitness.domain.manager

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.WorkoutDraftStore
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.usecase.CompleteRoutineInPlanUseCase
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
        return ActiveWorkoutManager(workouts, ExerciseRepository(db.exerciseDao(), offline, context), NoWatch, SettingsRepositoryImpl(context), drafts)
    }

    @After
    fun tearDown() {
        manager.cancelWorkout()
        db.close()
    }

    @Test
    fun theSessionStoresTheVolumeLifted() {
        start(sets = 2)
        manager.completeSet(press.id, 0, 60.0, 10, null)
        manager.completeSet(press.id, 1, 62.5, 8, null)
        val id = finishWorkout()

        assertEquals(60.0 * 10 + 62.5 * 8, runBlocking { db.workoutDao().getSessionWithSets(id).first()!!.session.totalVolumeKg!! }, 0.01)
    }

    @Test
    fun thereIsRestBetweenSetsButNotAfterTheLastOne() {
        start(sets = 2)
        manager.completeSet(press.id, 0, 60.0, 10, null)
        waitFor { manager.state.value.isRestTimerRunning }

        manager.completeSet(press.id, 1, 60.0, 10, null)
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(manager.state.value.isRestTimerRunning)
    }

    @Test
    fun theRestIsTheOneInThePlan() {
        start(sets = 2, restSeconds = 37)
        manager.completeSet(press.id, 0, 60.0, 10, null)
        waitFor { manager.state.value.isRestTimerRunning }

        assertEquals(37, manager.state.value.restTimeTotal)
    }

    @Test
    fun onlyOneSetPerExerciseIsTheRecord() {
        start(sets = 1)
        manager.completeSet(press.id, 0, 50.0, 10, null)
        finishWorkout()
        manager.cancelWorkout()

        start(sets = 3)
        manager.completeSet(press.id, 0, 60.0, 10, null)
        manager.completeSet(press.id, 1, 70.0, 10, null)
        manager.completeSet(press.id, 2, 65.0, 10, null)
        waitFor { records().isNotEmpty() && records().single() == 1 }

        assertEquals(listOf(1), records())
    }

    @Test
    fun theFirstWorkoutEverHasNoRecords() {
        start(sets = 1)
        manager.completeSet(press.id, 0, 60.0, 10, null)
        val id = finishWorkout()

        assertFalse(runBlocking { db.workoutDao().getSessionWithSets(id).first()!!.sets.single().isPersonalRecord })
    }

    @Test
    fun theWorkoutGoesOnAfterTheAppWasClosed() {
        start(sets = 3, restSeconds = 120)
        manager.updateSetValues(press.id, 1, 62.5, 8, null)
        manager.completeSet(press.id, 0, 60.0, 10, 8f)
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
        manager.completeSet(press.id, 0, 60.0, 10, null)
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
        manager.completeSet(press.id, 0, 60.0, 10, null)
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

        manager.completeSet(press.id, 0, 60.0, 10, null)
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(manager.state.value.isRestTimerRunning)

        manager.completeSet(row.id, 0, 50.0, 10, null)
        waitFor { manager.state.value.isRestTimerRunning }
    }

    @Test
    fun swappingAnExerciseKeepsWhatWasDone() {
        start(sets = 3)
        manager.completeSet(press.id, 0, 60.0, 10, null)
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
        manager.updateSetValues(press.id, 0, 60.0, 10, null)
        manager.completeNextSet()
        assertEquals(1, manager.state.value.completedSets)

        manager.completeNextSet()
        assertEquals("without reps there is nothing to log", 1, manager.state.value.completedSets)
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

    private object NoWatch : WearableManager {
        override fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long) = Unit
        override fun requestHeartRateUpdates(): Flow<Int> = emptyFlow()
        override fun sendCommand(action: String) = Unit
    }

    private val press = ExerciseEntity(
        id = "0025", name = "Press de banca", bodyPart = "chest", equipment = "barbell", target = "pectorals", gifUrl = null,
        secondaryMuscles = emptyList(), instructions = emptyList(), category = "strength", description = null, difficulty = "intermediate", language = "es"
    )

    private val row = press.copy(id = "0027", name = "Remo con barra", bodyPart = "back", target = "upper back")
}
