package com.schwarckstudio.lionfitness.domain.manager

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class ActiveWorkoutRulesTest {

    private lateinit var db: LionDatabase
    private lateinit var manager: ActiveWorkoutManager
    private lateinit var finish: FinishWorkoutUseCase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        runBlocking { db.exerciseDao().upsertExercise(press) }
        val workouts = WorkoutRepositoryImpl(db.workoutDao())
        val routines = RoutinesRepositoryImpl(db.routineDao())
        val offline = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        manager = ActiveWorkoutManager(workouts, ExerciseRepository(db.exerciseDao(), offline, context), NoWatch, SettingsRepositoryImpl(context))
        finish = FinishWorkoutUseCase(workouts, manager, routines, CompleteRoutineInPlanUseCase(routines))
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

    private fun records() = manager.state.value.exercises.single().sets.mapIndexedNotNull { index, set -> index.takeIf { set.isPersonalRecord } }

    private fun start(sets: Int, restSeconds: Int? = null) {
        manager.startWorkout(
            "Pecho",
            listOf(
                ActiveWorkoutExercise(
                    exerciseId = press.id,
                    exerciseName = press.name,
                    sets = (1..sets).map {
                        ActiveWorkoutSet(
                            exerciseId = press.id, setNumber = it, type = SetType.NORMAL, weight = null, reps = null, restSeconds = restSeconds
                        )
                    }
                )
            )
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
}
