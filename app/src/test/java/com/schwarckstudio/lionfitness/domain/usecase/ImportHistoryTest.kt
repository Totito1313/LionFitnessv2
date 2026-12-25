package com.schwarckstudio.lionfitness.domain.usecase

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.GuestProfileTest
import com.schwarckstudio.lionfitness.data.local.BundledCatalog
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.remote.SupabaseSource
import com.schwarckstudio.lionfitness.data.repository.AvatarStore
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.domain.logic.ExerciseMatcher
import com.schwarckstudio.lionfitness.domain.logic.HistoryImport
import com.schwarckstudio.lionfitness.domain.logic.recordsAfterImport
import com.schwarckstudio.lionfitness.domain.model.Exercise
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.MutableStateFlow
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

@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [35])
class ImportHistoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var db: LionDatabase
    private lateinit var exercises: ExerciseRepository
    private lateinit var catalog: List<Exercise>
    private lateinit var users: UserRepository

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        BundledCatalog(db.exerciseDao(), ServerCatalog(context), context).install("es")
        val offline = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        exercises = ExerciseRepository(db.exerciseDao(), ServerCatalog(context), offline, context)
        users = UserRepository(db.userDao(), SupabaseSource(offline), GuestProfileTest.FakeAuth(MutableStateFlow(null)), AvatarStore(context))
        catalog = exercises.getAllExercises().first()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `the usual names of other apps are recognized`() {
        val ids = catalog.map { it.id }.toSet()
        assertEquals("every known name points to an exercise there is", emptyList<String>(), ExerciseMatcher.knownIds.filter { "lf_$it" !in ids })
        val matcher = ExerciseMatcher(catalog)
        mapOf(
            "Bench Press (Barbell)" to "lf_barbell_bench_press_medium_grip", "Squat (Barbell)" to "lf_barbell_squat", "Lat Pulldown (Cable)" to "lf_wide_grip_lat_pulldown", "Pull Up" to "lf_pullups",
            "Press de banca con barra" to "lf_barbell_bench_press_medium_grip", "Seated Calf Raise" to "lf_seated_calf_raise", "Hip Thrust" to "lf_barbell_hip_thrust"
        ).forEach { (name, id) -> assertEquals(name, id, matcher.find(name)?.id) }
        listOf("Zercher Carry", "My own thing", "").forEach { assertNull(it, matcher.find(it)) }
    }

    @Test
    fun `a history comes in once and its records are told in order`() = runBlocking {
        val workouts = WorkoutRepositoryImpl(db.workoutDao())
        val settings = SettingsRepositoryImpl(context)
        db.workoutDao().saveWorkout(
            WorkoutSessionEntity(id = "mine", routineId = null, name = "Mío", startTime = 1_800_000_000_000, endTime = 1_800_000_100_000),
            listOf(WorkoutSetEntity(sessionId = "mine", exerciseId = "lf_barbell_squat", setNumber = 1, weight = 90.0, reps = 5, isPersonalRecord = true))
        )
        val history = HistoryImport.read(
            """
            "title","start_time","end_time","description","exercise_title","superset_id","exercise_notes","set_index","set_type","weight_lbs","reps","distance_miles","duration_seconds","rpe"
            "Legs","1 Mar 2025, 10:00","1 Mar 2025, 11:00","","Squat (Barbell)",,"",0,"normal",225,5,,,
            "Legs","1 Mar 2025, 10:00","1 Mar 2025, 11:00","","Zercher Carry (Barbell)",,"",0,"normal",135,10,,,
            "Legs","8 Mar 2025, 10:00","8 Mar 2025, 11:00","","Squat (Barbell)",,"",0,"normal",245,5,,,
            """.trimIndent()
        )!!
        val bring = ImportHistoryUseCase(workouts, exercises, settings, GetWorkoutReportsUseCase(workouts, exercises, RoutinesRepositoryImpl(db.routineDao()), db.bodyDao(), users))
        val matches = mapOf("Squat (Barbell)" to "lf_barbell_squat")

        assertEquals(ImportResult(added = 2, known = 0), bring(history, matches, inPounds = true))
        assertEquals(ImportResult(added = 0, known = 2), bring(history, matches, inPounds = true))
        val squats = workouts.getWorkingSets("lf_barbell_squat").sortedBy { it.weight }
        assertEquals(listOf(90.0, 102.0583, 111.1301), squats.map { it.weight })
        assertEquals("the first ever is not a record, the heavier one is, and mine no longer", listOf(false, false, true), squats.map { it.isPersonalRecord })
        val new = exercises.getExerciseById("imported_zercher_carry_barbell").first()!!
        assertEquals(listOf("Zercher Carry (Barbell)", "barbell", Measure.WEIGHT, true), listOf(new.name, new.equipment, new.measure, new.isCustom))
        assertEquals(3600L, workouts.getAllSessions().first().first { it.name == "Legs" }.durationSeconds)
    }

    @Test
    fun `years of sets are gone through quickly`() {
        val years = (0 until 1_000).map { day -> day * 86_400_000L to List(8) { WorkoutSetEntity(sessionId = "$day", exerciseId = "a", setNumber = it + 1, weight = 50.0 + day % 90, reps = 5 + it) } }
        val start = System.nanoTime()
        val records = recordsAfterImport(years, emptyList()) { Measure.WEIGHT to com.schwarckstudio.lionfitness.domain.logic.LoadRule() }
        assertEquals(89, records.sets.count { it.isPersonalRecord })
        assertEquals("under two seconds", true, System.nanoTime() - start < 2_000_000_000)
    }
}
