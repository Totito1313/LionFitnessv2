package com.schwarckstudio.lionfitness.domain.manager

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.BundledCatalog
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.WorkoutDraftStore
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.domain.logic.toActive
import com.schwarckstudio.lionfitness.domain.logic.toLive
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.usecase.CompleteRoutineInPlanUseCase
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import com.schwarckstudio.lionfitness.watch.LiveLedger
import com.schwarckstudio.lionfitness.watch.LiveWorkout
import com.schwarckstudio.lionfitness.watch.PulseLine
import com.schwarckstudio.lionfitness.watch.PulseSoFar
import com.schwarckstudio.lionfitness.watch.WatchBeat
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.watch.toLive
import com.schwarckstudio.lionfitness.watch.toWatch
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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

/** El motor de verdad del teléfono y el del reloj, hablándose como lo hacen por el aire. */
@RunWith(RobolectricTestRunner::class)
@Config(application = android.app.Application::class, sdk = [35])
class LiveSharedTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val bench = "lf_barbell_bench_press_medium_grip"
    private val squat = "lf_barbell_squat"
    private val curl = "lf_barbell_curl"
    private var shapes = listOf(bench, squat).associateWith { WatchExercise(it, it, "PressFlatBb") }
    private lateinit var db: LionDatabase
    private lateinit var exercises: ExerciseRepository
    private lateinit var workouts: WorkoutRepositoryImpl
    private lateinit var manager: ActiveWorkoutManager
    private lateinit var finish: FinishWorkoutUseCase
    private var watch: WatchWorkout? = null
    private val phoneBook = LiveLedger()
    private val watchBook = LiveLedger()

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        BundledCatalog(db.exerciseDao(), ServerCatalog(context), context).install("es")
        val offline = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        exercises = ExerciseRepository(db.exerciseDao(), ServerCatalog(context), offline, context)
        workouts = WorkoutRepositoryImpl(db.workoutDao())
        val routines = RoutinesRepositoryImpl(db.routineDao())
        manager = ActiveWorkoutManager(workouts, exercises, ActiveWorkoutRulesTest.NoWatch, SettingsRepositoryImpl(context), WorkoutDraftStore(context))
        finish = FinishWorkoutUseCase(workouts, manager, routines, CompleteRoutineInPlanUseCase(routines))
    }

    @After
    fun tearDown() {
        manager.cancelWorkout()
        db.close()
    }

    private fun waitFor(what: () -> Boolean) {
        val until = System.currentTimeMillis() + 5_000
        while (!what() && System.currentTimeMillis() < until) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5) }
        assertTrue("it never happened", what())
    }

    private fun here() = manager.state.value.toLive(System.currentTimeMillis(), 7, false, shapes)

    /** El teléfono cuenta y el reloj escucha. */
    private fun phoneSays() {
        val news = phoneBook.local(here()) ?: return
        watchBook.remote(news)?.let { merged -> watch = merged.toWatch(watch, System.currentTimeMillis()); watchBook.applied(watch!!.toLive(System.currentTimeMillis())) }
    }

    /** Se hace algo en el reloj y el teléfono escucha. */
    private fun onWatch(change: (WatchWorkout) -> WatchWorkout) {
        watch = change(watch!!)
        val news = watchBook.local(watch!!.toLive(System.currentTimeMillis())) ?: return
        phoneBook.local(here())
        phoneBook.remote(news)?.let(::follow)
    }

    private fun follow(merged: LiveWorkout) {
        val missing = merged.shape.exercises.filter { one -> manager.state.value.exercises.none { it.exerciseId == one.id } }
        val fresh = missing.map { one -> one.toActive(runBlocking { exercises.getExerciseById(one.id).first()!! }, merged.sets.filter { it.exerciseId == one.id }) }
        var grown = false
        CoroutineScope(Dispatchers.Main).launch { manager.grow(merged, fresh); grown = true }
        waitFor { grown }
        manager.follow(merged)
        shadowOf(Looper.getMainLooper()).idle()
        phoneBook.applied(here())
    }

    /** Se une a él como lo hace la app: sin parar el hilo de la pantalla, que es el que tiene que seguir andando. */
    private fun join(live: LiveWorkout, known: List<ActiveWorkoutExercise>): Boolean {
        var joined: Boolean? = null
        CoroutineScope(Dispatchers.Main).launch { joined = manager.join(live, known) }
        waitFor { joined != null }
        return joined!!
    }

    private fun startOnPhone() {
        val sets = { id: String -> List(3) { ActiveWorkoutSet("$id$it", id, it + 1, SetType.NORMAL, null, null, targetWeight = 60.0, targetReps = "6-8", restSeconds = 90) } }
        manager.startWorkout("Empuje", listOf(ActiveWorkoutExercise(bench, "Press", sets = sets(bench)), ActiveWorkoutExercise(squat, "Sentadilla", sets = sets(squat))))
        waitFor { manager.state.value.isActive }
        phoneSays()
    }

    @Test
    fun `what the phone starts is on the watch with the numbers the phone shows`() {
        startOnPhone()
        assertEquals(manager.state.value.sessionId, watch!!.id)
        assertEquals(listOf(bench, squat), watch!!.exercises.map { it.id })
        assertEquals(WatchSet(1, weight = 60.0, reps = 6, rest = 90, asked = "6-8"), watch!!.set)
    }

    @Test
    fun `sets go back and forth until it is saved once, with who counted`() {
        startOnPhone()
        onWatch { it.with(reps = 8).complete(System.currentTimeMillis(), isCounted = true).effort(1) }
        val first = manager.state.value.exercises.first().sets.first()
        assertTrue(first.isCompleted)
        assertEquals(8, first.reps)
        assertEquals(9f, first.rpe)
        waitFor { manager.state.value.isRestTimerRunning }
        assertTrue("the rest is the same one", kotlin.math.abs(manager.state.value.restEndsAt - watch!!.restUntil!!) < 50)

        manager.cancelRestTimer()
        phoneSays()
        assertNull("skipping it here skips it there", watch!!.restUntil)
        manager.completeSet(bench, 1, Mark(62.5, 7), null)
        phoneSays()
        assertEquals(2, watch!!.setsDone)
        assertEquals(62.5, watch!!.done.getValue(0).last().weight, 0.0)

        val id = manager.state.value.sessionId!!
        runBlocking { finish(); finish() }
        val saved = runBlocking { workouts.getSessionWithSets(id).first()!! }
        assertEquals(listOf(true, false), saved.sets.sortedBy { it.setNumber }.map { it.countedByWatch })
        assertEquals(60.0 * 8 + 62.5 * 7, saved.session.totalVolumeKg!!, 0.01)
    }

    @Test
    fun `changing the reps by hand stops saying the watch counted them`() {
        startOnPhone()
        onWatch { it.with(reps = 8).complete(System.currentTimeMillis(), isCounted = true) }
        manager.updateSetValues(bench, 0, manager.state.value.exercises.first().sets.first().input.copy(reps = 7))
        assertFalse(manager.state.value.exercises.first().sets.first().countedByWatch)
    }

    @Test
    fun `a set added or an exercise removed on the phone changes the watch without losing what was done`() {
        startOnPhone()
        onWatch { it.complete(System.currentTimeMillis()) }
        manager.addSet(bench)
        phoneSays()
        assertEquals(4, watch!!.exercises.first().sets.size)
        assertEquals(1, watch!!.setsDone)
        manager.removeExercise(squat)
        phoneSays()
        assertEquals(listOf(bench), watch!!.exercises.map { it.id })
        manager.openExercise(bench)
        phoneSays()
        assertEquals(1, watch!!.setsDone)
    }

    @Test
    fun `an exercise and a set added on the watch are on the phone too, and are saved`() {
        startOnPhone()
        onWatch { it.complete(System.currentTimeMillis()).oneMore(0) }
        assertEquals(listOf(1, 2, 3, 4), manager.state.value.exercises.first().sets.map { it.setNumber })
        assertEquals("with the numbers of the last one", 60.0, manager.state.value.exercises.first().sets.last().toLog(Measure.WEIGHT).weight, 0.0)
        shapes = shapes + (curl to WatchExercise(curl, "Curl", "PressFlatBb"))
        onWatch { it.add(WatchExercise(curl, "Curl", "PressFlatBb", superset = "x", sets = listOf(WatchSet(1, weight = 12.0, reps = 10)))) }
        assertEquals(listOf(bench, squat, curl), manager.state.value.exercises.map { it.exerciseId })
        assertNull("nothing to answer", phoneBook.local(here()))
        onWatch { it.jumpTo(2).complete(System.currentTimeMillis()) }
        assertEquals(2, manager.state.value.completedSets)
        val id = manager.state.value.sessionId!!
        runBlocking { finish() }
        assertEquals(mapOf(bench to 1, curl to 1), runBlocking { workouts.getSessionWithSets(id).first()!! }.sets.groupBy { it.exerciseId }.mapValues { it.value.size })
    }

    @Test
    fun `what the watch starts goes on in the phone, knowing the last time`() {
        val routine = WatchRoutine("gone", "Tirón", 3, "PressFlatBb", exercises = listOf(WatchExercise(bench, "Press", "PressFlatBb", sets = (1..2).map { WatchSet(it, weight = 70.0, reps = 5, asked = "5") })))
        watch = WatchWorkout.start("from-watch", routine, 90, System.currentTimeMillis() - 65_000).complete(System.currentTimeMillis())
        val news = watchBook.local(watch!!.toLive(System.currentTimeMillis()))!!
        val known = news.shape.exercises.map { one -> one.toActive(runBlocking { exercises.getExerciseById(one.id).first()!! }, news.sets.filter { it.exerciseId == one.id }) }
        assertTrue(join(news, known))
        val state = manager.state.value
        assertEquals("from-watch", state.sessionId)
        assertEquals("Tirón", state.routineName)
        assertEquals(1, state.completedSets)
        assertTrue("it counts from when it began", state.liveStats.durationSeconds in 63..68)
        assertEquals(70.0, state.next!!.mark.weight, 0.0)
        phoneBook.recall(news)
        phoneBook.applied(here())
        assertNull("and it has nothing to answer", phoneBook.local(here()))
        assertFalse("another one does not take its place", join(news.copy(id = "other"), known))
    }

    @Test
    fun `the watch's workout takes the place of an empty one without a moment with none`() {
        startOnPhone()
        val mine = manager.state.value.sessionId
        val routine = WatchRoutine("gone", "Tirón", 3, "PressFlatBb", exercises = listOf(WatchExercise(bench, "Press", "PressFlatBb", sets = listOf(WatchSet(1, weight = 70.0, reps = 5)))))
        val news = LiveLedger().local(WatchWorkout.start("from-watch", routine, 90, System.currentTimeMillis()).toLive(System.currentTimeMillis()))!!
        val known = news.shape.exercises.map { one -> one.toActive(runBlocking { exercises.getExerciseById(one.id).first()!! }, emptyList()) }
        val seen = mutableListOf<Pair<Boolean, String?>>()
        val watching = CoroutineScope(Dispatchers.Main.immediate).launch { manager.state.collect { seen += it.isActive to it.sessionId } }
        var joined: Boolean? = null
        CoroutineScope(Dispatchers.Main).launch { joined = manager.join(news, known, insteadOf = mine) }
        waitFor { joined != null }
        watching.cancel()
        assertEquals(true, joined)
        assertEquals("from-watch", manager.state.value.sessionId)
        assertTrue("the training screen would have closed: $seen", seen.all { it.first })
    }

    @Test
    fun `the pulse of the watch is saved with its zones`() {
        startOnPhone()
        for (beats in listOf(120, 150, 180)) manager.beat(WatchBeat(beats, 90), 190)
        assertEquals(180, manager.state.value.liveStats.heartRate)
        assertEquals(90, manager.state.value.liveStats.calories)
        // El reloj, al terminar, manda la cuenta entera: es la que vale
        val started = manager.state.value.startTime
        manager.measured(PulseSoFar(142, 1, 181, listOf(0, 60_000, 300_000, 120_000, 5_000), line = PulseLine(started + 10_000, 5_000, listOf(120, 150, 181))), 210)
        manager.measured(PulseSoFar(142, 1, 181, listOf(0, 60_000, 300_000, 120_000, 5_000)), 210)
        manager.completeSet(bench, 0, Mark(60.0, 6), null)
        val id = manager.state.value.sessionId!!
        runBlocking { finish() }
        val saved = runBlocking { workouts.getSessionWithSets(id).first()!! }.session
        assertEquals(listOf(142, 181, "0,60,300,120,5", 210), listOf(saved.avgHeartRate, saved.maxHeartRate, saved.pulseZones, saved.totalCalories))
        assertEquals("a watch that does not send its line does not erase it", "10;5;120,150,181", saved.pulseLine)
    }

    @Test
    fun `pausing and changing exercise on the watch does it here too`() {
        startOnPhone()
        onWatch { it.pause(System.currentTimeMillis()) }
        assertTrue(manager.state.value.isPaused)
        onWatch { it.resume(System.currentTimeMillis()) }
        assertFalse(manager.state.value.isPaused)
        onWatch { it.jumpTo(1) }
        assertEquals(squat, manager.state.value.next?.exercise?.exerciseId)
        manager.openExercise(bench)
        phoneSays()
        assertEquals(bench, watch!!.exercise!!.id)
    }
}
