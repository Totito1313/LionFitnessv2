package com.schwarckstudio.lionfitness.domain.usecase

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.BundledCatalog
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.entity.DeviceSource
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.DoneSet
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Un entreno hecho con las reglas del reloj, viajando escrito y guardado en la base de datos del teléfono. */
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [35])
class SaveWatchWorkoutTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val bench = "lf_barbell_bench_press_medium_grip"
    private lateinit var db: LionDatabase
    private lateinit var workouts: WorkoutRepositoryImpl
    private lateinit var save: SaveWatchWorkoutUseCase

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        BundledCatalog(db.exerciseDao(), ServerCatalog(context), context).install("es")
        val offline = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        val routines = RoutinesRepositoryImpl(db.routineDao())
        workouts = WorkoutRepositoryImpl(db.workoutDao())
        save = SaveWatchWorkoutUseCase(workouts, ExerciseRepository(db.exerciseDao(), ServerCatalog(context), offline, context), routines, CompleteRoutineInPlanUseCase(routines))
    }

    @After
    fun tearDown() = db.close()

    private fun onWatch(id: String, weight: Double, startedAt: Long): DoneOnWatch {
        val routine = WatchRoutine("gone", "Empuje", 0, "PressFlatBb", exercises = listOf(WatchExercise(bench, "Press de banca", "PressFlatBb", sets = (1..2).map { WatchSet(it, weight = weight, reps = 6) })))
        val done = WatchWorkout.start(id, routine, 90, startedAt).complete(startedAt + 30_000, isCounted = true).effort(2).endRest().with(reps = 5).complete(startedAt + 200_000).finish(startedAt + 260_000)!!
        return Json.decodeFromString<DoneOnWatch>(Json.encodeToString(DoneOnWatch.serializer(), done))
    }

    private suspend fun setsOf(id: String) = workouts.getSessionWithSets(id).first()!!.sets.sortedBy { it.setNumber }

    @Test
    fun `a workout from the watch is saved whole`() = runBlocking {
        save(onWatch("w1", 60.0, 1_800_000_000_000))
        val session = workouts.getAllSessions().first().single()
        assertEquals(DeviceSource.WATCH_STANDALONE, session.source)
        assertEquals("Empuje", session.name)
        assertEquals(660.0, session.totalVolumeKg, 0.0)
        assertEquals(260L, session.durationSeconds)
        // La rutina ya no está en el teléfono: el entreno se guarda igual
        assertNull(session.routineId)
        val sets = setsOf("w1")
        assertEquals(listOf(6 to true, 5 to false), sets.map { it.reps to it.countedByWatch })
        assertEquals(8f, sets.first().rpe)
    }

    @Test
    fun `arriving twice does not repeat it`() = runBlocking {
        val done = onWatch("w1", 60.0, 1_800_000_000_000)
        save(done)
        save(done)
        assertEquals(1, workouts.getAllSessions().first().size)
        assertEquals(2, setsOf("w1").size)
    }

    @Test
    fun `beating the best is a record, once`() = runBlocking {
        save(onWatch("w1", 60.0, 1_800_000_000_000))
        save(onWatch("w2", 70.0, 1_800_100_000_000))
        save(onWatch("w3", 50.0, 1_800_200_000_000))
        assertEquals(listOf(true, false), setsOf("w2").map { it.isPersonalRecord })
        assertEquals(listOf(false, false), setsOf("w3").map { it.isPersonalRecord })
    }

    @Test
    fun `an exercise the phone does not have is left out, and nothing is saved if none is left`() = runBlocking {
        val strange = onWatch("w1", 60.0, 1_800_000_000_000).let { done -> done.copy(sets = done.sets.map { it.copy(exerciseId = "who-knows") }) }
        save(strange)
        assertEquals(0, workouts.getAllSessions().first().size)
        save(strange.copy(id = "w2", sets = strange.sets + DoneSet(bench, 1, weight = 40.0, reps = 8)))
        assertEquals(1, setsOf("w2").size)
    }
}
