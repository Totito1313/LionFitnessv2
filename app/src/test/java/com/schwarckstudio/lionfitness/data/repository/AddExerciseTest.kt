package com.schwarckstudio.lionfitness.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.BundledCatalog
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.model.Difficulty
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What the plan suggests is added to the routine with one tap, and undone without leaving a trace. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class AddExerciseTest {

    private lateinit var db: LionDatabase
    private lateinit var repository: RoutinesRepositoryImpl

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        BundledCatalog(db.exerciseDao(), ServerCatalog(context), context).install("es")
        repository = RoutinesRepositoryImpl(db.routineDao())
        repository.saveRoutine(
            RoutineEntity(
                id = "push", name = "Empuje", isAiCreated = false, isSynced = false, executionCount = 0, userNotes = "", description = "", muscleGroups = emptyList(), equipmentUsed = emptyList(), lastPerformed = null,
                difficulty = Difficulty.entries.first(), recordsInRoutine = emptyList(), weightVolume = 0.0, setVolume = 0, achievedRecords = emptyList(), caloriesBurned = 0, userBpm = 0, avgRir = 0f, activeDuration = 0,
                userDuration = 0, suggestedDuration = 0
            ),
            listOf(RoutineExerciseCrossRef("push", BENCH, 0, 3, "8")), (1..3).map { RoutineSetEntity(routineId = "push", exerciseId = BENCH, setNumber = it, repsMin = 8) }
        )
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun itGoesLastWithItsSetsAndCanBeUndone() = runBlocking {
        assertTrue(repository.addExercise("push", PLANK, 2))
        assertEquals(listOf(BENCH, PLANK), order())
        assertEquals(mapOf(BENCH to 3, PLANK to 2), sets())
        repository.removeExercise("push", PLANK)
        assertEquals(listOf(BENCH), order())
        assertEquals(mapOf(BENCH to 3), sets())
    }

    @Test
    fun whatIsAlreadyThereIsLeftAsItWas() = runBlocking {
        assertFalse(repository.addExercise("push", BENCH, 5))
        assertEquals(mapOf(BENCH to 3), sets())
    }

    private suspend fun order() = repository.getRoutineExercisesDetails("push").first().map { it.exercise.id }
    private suspend fun sets() = repository.getRoutineSets("push").first().groupingBy { it.exerciseId }.eachCount()

    private companion object {
        const val BENCH = "lf_barbell_bench_press_medium_grip"
        const val PLANK = "lf_plank"
    }
}
