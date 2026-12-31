package com.schwarckstudio.lionfitness.domain.manager

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.WorkoutDraftStore
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineExerciseCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.RepsTargetType
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.pack.PackChannel
import com.schwarckstudio.lionfitness.data.pack.PackChannels
import com.schwarckstudio.lionfitness.data.pack.PackMessage
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.PackMood
import com.schwarckstudio.lionfitness.domain.logic.PackStatus
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.usecase.sharing.SaveSharedRoutineUseCase
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import com.schwarckstudio.lionfitness.domain.logic.PackRoar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
class PackManagerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = SettingsRepositoryImpl(context)
    private val room = Line()
    private lateinit var db: LionDatabase
    private lateinit var routines: RoutinesRepositoryImpl
    private lateinit var exercises: ExerciseRepository
    private lateinit var workout: ActiveWorkoutManager
    private lateinit var pack: PackManager

    /** The other side of the room: what this phone said, and a way to talk to it or to cut the line. */
    private class Line : PackChannels, PackChannel {
        override val messages = MutableSharedFlow<PackMessage>(extraBufferCapacity = 50)
        override val isOpen = MutableStateFlow(false)
        val said = mutableListOf<PackMessage>()
        var closed = 0
        val statuses get() = said.filterIsInstance<PackMessage.Status>().map { it.status }

        override fun room(code: String): PackChannel = this
        override suspend fun open() { isOpen.value = true }
        override suspend fun say(message: PackMessage) { if (isOpen.value) said += message else error("no line") }
        override suspend fun close() { closed++; isOpen.value = false }
    }

    private object NoWatch : WearableManager {
        override fun look() = Unit
        override fun sendActiveWorkoutData(sessionId: String, routineName: String, elapsedSeconds: Long) = Unit
        override fun requestHeartRateUpdates(): Flow<Int> = emptyFlow()
        override fun sendCommand(action: String) = Unit
    }

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        routines = RoutinesRepositoryImpl(db.routineDao())
        val offline = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        exercises = ExerciseRepository(db.exerciseDao(), ServerCatalog(context), offline, context)
        workout = ActiveWorkoutManager(WorkoutRepositoryImpl(db.workoutDao()), exercises, NoWatch, settings, WorkoutDraftStore(context))
        pack = PackManager(room, workout, routines, settings)
        runBlocking {
            db.exerciseDao().upsertExercise(ExerciseEntity(
                id = "press", name = "Press", bodyPart = "chest", equipment = "barbell", target = "pectorals", gifUrl = null, secondaryMuscles = emptyList(), instructions = emptyList(), category = "strength",
                description = null, difficulty = "intermediate", language = "es"
            ))
            settings.setPackName("Leo")
            settings.setPackShowsWeight(false)
        }
    }

    @After
    fun tearDown() {
        pack.leave()
        workout.cancelWorkout()
        idle()
        db.close()
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun waitFor(condition: () -> Boolean) {
        repeat(300) { idle(); if (condition()) return; Thread.sleep(10) }
        throw AssertionError("it never happened: ${room.said}")
    }

    private fun train(routineId: String? = null) {
        workout.startWorkout("Day", listOf(ActiveWorkoutExercise("press", "Press", sets = List(3) { ActiveWorkoutSet("s$it", "press", it + 1, SetType.NORMAL, 60.0, 10) })), routineId)
        waitFor { workout.state.value.isActive }
    }

    private fun hear(message: PackMessage) = runBlocking { room.messages.emit(message) }.also { idle() }

    @Test
    fun `it tells each step once and never the weight unless asked`() {
        train()
        pack.create()
        waitFor { room.statuses.isNotEmpty() }
        assertTrue(room.said.first() is PackMessage.Hello)
        workout.completeSet("press", 0, Mark(62.5, 9), null)
        waitFor { room.statuses.last().mood == PackMood.Rest }
        val resting = room.statuses.last()
        assertEquals(listOf("Leo", "Press", 1, 3), listOf(resting.name, resting.exercise, resting.done, resting.total))
        assertTrue("the rest is told with it", resting.restLeft > 0)
        assertTrue(room.statuses.all { it.weight == null && it.reps == null })

        val told = room.said.size
        repeat(5) { Thread.sleep(300); idle() }
        assertEquals("the rest going down is not news", told, room.said.size)

        runBlocking { settings.setPackShowsWeight(true) }
        waitFor { room.statuses.last().weight == 62.5 }
        assertEquals("each one is newer", room.statuses.map { it.seq }.sorted().distinct(), room.statuses.map { it.seq })
    }

    @Test
    fun `losing the line loses nothing and coming back tells it all again`() {
        train()
        pack.join("ABCDEFGH")
        waitFor { room.statuses.isNotEmpty() }
        hear(PackMessage.Status(PackStatus("ana", "Ana", PackMood.Set, "press", "Press", 1, 3, 0, 3, seq = 1)))
        assertEquals(listOf("Ana"), pack.state.value.mates.map { it.status.name })

        room.isOpen.value = false
        waitFor { !pack.state.value.isJoined }
        workout.completeSet("press", 0, Mark(60.0, 10), null)
        idle()
        assertEquals("the workout goes on", 1, workout.state.value.completedSets)
        assertEquals("and the others are still there", 1, pack.state.value.mates.size)

        val before = room.said.size
        room.isOpen.value = true
        waitFor { room.said.size > before + 1 }
        assertTrue(room.said[before] is PackMessage.Hello)
        assertEquals(1, room.statuses.last().done)
    }

    @Test
    fun `leaving says goodbye and closes the line`() {
        pack.join("ABCDEFGH")
        waitFor { pack.state.value.isJoined && room.statuses.isNotEmpty() }
        assertEquals("not training yet", PackMood.Waiting, room.statuses.last().mood)
        pack.leave()
        waitFor { room.closed == 1 }
        assertEquals(PackMood.Gone, room.statuses.last().mood)
        assertFalse(pack.state.value.isActive)
    }

    @Test
    fun `a roar goes out only with a line and not twice in a row`() {
        assertFalse("there is no room", pack.roar())
        pack.join("ABCDEFGH")
        waitFor { pack.state.value.isJoined && room.statuses.isNotEmpty() }
        assertTrue(pack.roar())
        assertFalse("too soon", pack.roar())
        waitFor { room.said.any { it is PackMessage.Roar } }
        val heard = mutableListOf<String>()
        val listening = CoroutineScope(Dispatchers.Main).launch { pack.roars.collect { heard += it } }
        idle()
        hear(PackMessage.Roar(PackRoar("other", " Ana ")))
        waitFor { heard == listOf("Ana") }
        listening.cancel()
    }

    @Test
    fun `after closing the summary it is still the one who finished`() {
        train()
        pack.join("ABCDEFGH")
        waitFor { room.statuses.isNotEmpty() }
        workout.completeSet("press", 0, Mark(60.0, 10), null)
        workout.finishWorkout()
        waitFor { room.statuses.last().mood == PackMood.Done }
        workout.cancelWorkout()
        hear(PackMessage.Hello)
        waitFor { room.said.size > 3 }
        assertEquals(PackMood.Done to 1, room.statuses.last().let { it.mood to it.done })
    }

    @Test
    fun `the plan of the host arrives without its weights and is saved only once`() {
        runBlocking {
            routines.saveRoutine(
                RoutineEntity(
                    id = "mine", name = "Pecho", isAiCreated = false, isSynced = false, isImported = false, executionCount = 0, userNotes = "me duele", description = null, muscleGroups = emptyList(), equipmentUsed = emptyList(),
                    lastPerformed = null, difficulty = Difficulty.INTERMEDIATE, recordsInRoutine = emptyList(), weightVolume = 0.0, setVolume = 1, achievedRecords = emptyList(), caloriesBurned = 0, userBpm = 0, avgRir = 0f,
                    activeDuration = 0, userDuration = 0, suggestedDuration = 0
                ),
                listOf(RoutineExerciseCrossRef("mine", "press", 0, 1, "8-10")),
                listOf(RoutineSetEntity(routineId = "mine", exerciseId = "press", setNumber = 1, type = SetType.NORMAL, repsType = RepsTargetType.RANGE, repsMin = 8, repsMax = 10, targetWeight = 80.0))
            )
        }
        train("mine")
        pack.create()
        waitFor { room.said.any { it is PackMessage.Plan } }
        val plan = room.said.filterIsInstance<PackMessage.Plan>().last().plan
        assertEquals(listOf("Leo", "Pecho", "", null), listOf(plan.name, plan.routine.name, plan.routine.notes, plan.routine.exercises.single().setsDetails.single().targetWeight))
        assertNull("one's own is not offered back", pack.state.value.plan)

        pack.leave()
        pack.join("ABCDEFGH")
        waitFor { pack.state.value.isJoined }
        hear(PackMessage.Plan(plan))
        val heard = pack.state.value.plan!!
        val id = Pack.copyId(heard.routine)
        assertEquals("the same workout is the same routine", id, Pack.copyId(plan.routine))
        val copy = runBlocking { SaveSharedRoutineUseCase(routines, exercises, settings)(heard.routine, id); routines.getRoutineSets(id).first().single() }
        assertEquals(listOf(8, 10, null), listOf(copy.repsMin, copy.repsMax, copy.targetWeight))
    }
}
