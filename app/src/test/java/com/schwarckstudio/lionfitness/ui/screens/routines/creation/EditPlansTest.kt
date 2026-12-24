package com.schwarckstudio.lionfitness.ui.screens.routines.creation

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineExecutionEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef
import com.schwarckstudio.lionfitness.data.mapper.ExportMapper
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.exercises.toneIn
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.createSupabaseClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Editing a routine, a weekly plan or a program must not lose anything the editor does not show. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class EditPlansTest {

    private lateinit var db: LionDatabase
    private lateinit var routines: RoutinesRepositoryImpl
    private lateinit var exercises: ExerciseRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java).allowMainThreadQueries().build()
        routines = RoutinesRepositoryImpl(db.routineDao())
        exercises = ExerciseRepository(db.exerciseDao(), ServerCatalog(context), createSupabaseClient("http://localhost", "test") { install(Postgrest) }, context)
        runBlocking { db.exerciseDao().upsertExercises(listOf(exercise("press", "pectorals"), exercise("row", "upper back"))) }
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun editingARoutineKeepsItsCountersAndItsPlaceInThePlans() {
        val routineId = createRoutine("Empuje")
        val weeklyId = createWeekly("Semana", day = 0, routineId = routineId)
        runBlocking {
            val saved = routine(routineId)
            db.routineDao().updateRoutine(saved.copy(isFavorite = true, executionCount = 7, userNotes = "Codos adentro"))
        }

        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine(routineId, isEditMode = true))
        waitFor { editor.state.value.exercises.isNotEmpty() }
        editor.onNameChange("Empuje fuerte")
        saveRoutine(editor)

        val edited = runBlocking { routine(routineId) }
        assertEquals("Empuje fuerte", edited.name)
        assertEquals(7, edited.executionCount)
        assertEquals("Codos adentro", edited.userNotes)
        assertTrue(edited.isFavorite)
        assertEquals(listOf(routineId), daysOf(weeklyId).map { it.routineId })
    }

    @Test
    fun aRoutineKeepsTheSetsThatWereTyped() {
        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine())
        addPress(editor)
        editor.onNameChange("Pecho")
        val item = editor.state.value.exercises.single()
        editor.updateSet(item.id, 0, item.sets[0].copy(weight = 62.5, repsMin = 6, repsMax = 8, rpe = 8.5f))
        val id = saveRoutine(editor).let { runBlocking { db.routineDao().getAllIndividualRoutines().first().single().routine.id } }

        val first = runBlocking { db.routineDao().getRoutineSets(id).first() }.minBy { it.setNumber }
        assertEquals(62.5, first.targetWeight!!, 0.0)
        assertEquals(6, first.repsMin)
        assertEquals(8, first.repsMax)
        assertEquals(8.5f, first.targetRpe!!, 0f)
    }

    @Test
    fun timeAndDistanceAreKeptWithTheRoutineAndWhenItIsShared() {
        runBlocking { db.exerciseDao().upsertExercise(exercise("run", "cardiovascular system").copy(bodyPart = "cardio", equipment = "treadmill")) }
        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine())
        editor.addExercises(runBlocking { listOf(exercises.getExerciseById("run").first()!!) })
        editor.onNameChange("Cardio")
        val item = editor.state.value.exercises.single()
        assertEquals(Measure.DISTANCE, item.measure)
        editor.updateSet(item.id, 0, item.sets.single().copy(distance = 5000.0, durationSeconds = 1800))
        assertEquals("half an hour running takes half an hour", 30, editor.state.value.minutes)
        saveRoutine(editor)

        val id = runBlocking { ids().single() }
        val set = runBlocking { db.routineDao().getRoutineSets(id).first() }.single()
        assertEquals(5000.0, set.distance!!, 0.0)
        assertEquals(1800, set.timeDuration)

        val shared = runBlocking {
            ExportMapper.mapToExportDto(db.routineDao().getRoutineById(id).first()!!, db.routineDao().getRoutineExercisesDetails(id).first(), listOf(set))
        }.exercises.single()
        assertEquals(Measure.DISTANCE, shared.measure)
        assertEquals(5000.0, shared.setsDetails.single().distance!!, 0.0)
        assertEquals(1800, shared.setsDetails.single().timeDuration)
    }

    @Test
    fun aProgramIsSpreadAgainWithoutLosingItsWeeks() {
        val (light, heavy) = listOf("Suave", "Fuerte").map { WeeklyOption(it, it, 3, com.schwarckstudio.lionfitness.data.model.Difficulty.BEGINNER) }
        val start = CreateProgramState(phases = listOf(ProgramPhase(name = "Mi base", weeks = listOf(light, heavy))))
        val four = start.reshaped(4, PhaseFocus.FUERZA, filler = null)
        assertEquals(listOf(PhaseFocus.HIPERTROFIA, PhaseFocus.FUERZA), four.phases.map { it.focus })
        assertEquals("what was written stays with its phase", "Mi base", four.phases.first().name)
        assertEquals("the rest repeats the last one", listOf(light, heavy, heavy, heavy), four.phases.flatMap { it.weeks })
        assertEquals(PhaseFocus.FUERZA, four.aim)
        val eight = four.reshaped(8, PhaseFocus.FUERZA, filler = null)
        assertEquals(PhaseFocus.DESCARGA, eight.phases.last().focus)
        assertEquals("the easy week does not change what is wanted", PhaseFocus.FUERZA, eight.aim)
        assertEquals(8, eight.totalWeeks)
        val empty = CreateProgramState()
        assertEquals("without plans there is nothing to put", 0, empty.reshaped(4, PhaseFocus.FUERZA, filler = null).totalWeeks)
        assertEquals(4, empty.reshaped(4, PhaseFocus.FUERZA, filler = light).totalWeeks)
    }

    @Test
    fun theRestOfAnExerciseIsKeptWithEverySet() {
        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine())
        addPress(editor)
        editor.onNameChange("Pecho")
        editor.setRest(editor.state.value.exercises.single().id, 120)
        saveRoutine(editor)
        val sets = runBlocking { db.routineDao().getRoutineSets(ids().single()).first() }
        assertTrue(sets.isNotEmpty() && sets.all { it.restTimeSeconds == 120 })
    }

    @Test
    fun aSupersetIsKeptWithTheRoutine() {
        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine())
        editor.addExercises(runBlocking { listOf("press", "row").map { exercises.getExerciseById(it).first()!! } })
        editor.onNameChange("Empuje y jalón")
        editor.linkWithNext(editor.state.value.exercises.first().id)
        saveRoutine(editor)

        val id = runBlocking { ids().single() }
        val saved = runBlocking { db.routineDao().getRoutineExercisesDetails(id).first() }
        assertEquals(listOf("press", "row"), saved.map { it.exercise.id })
        assertNotNull(saved.first().supersetGroupId)
        assertEquals(1, saved.map { it.supersetGroupId }.distinct().size)

        editor.open(Screen.CreateRoutine(id, isEditMode = true))
        waitFor { editor.state.value.exercises.size == 2 }
        editor.removeExercise(editor.state.value.exercises.last().id)
        assertEquals("alone it is no longer a superset", listOf(null), editor.state.value.exercises.map { it.supersetId })
    }

    @Test
    fun aWeeklyPlanIsSavedOnTheDaysTheRestOfTheAppReads() {
        val weeklyId = createWeekly("Semana", day = 2, routineId = createRoutine("Empuje"))

        assertEquals(listOf("X"), daysOf(weeklyId).map { it.dayOfWeek })
    }

    @Test
    fun aPlanSavedWithTheOldDayNumbersOpensOnItsDays() {
        val routineId = createRoutine("Empuje")
        val weeklyId = createWeekly("Semana", day = 0, routineId = routineId)
        runBlocking {
            db.routineDao().deleteWeeklyRoutineCrossRefs(weeklyId)
            db.routineDao().insertWeeklyRoutineRoutineCrossRef(WeeklyRoutineRoutineCrossRef(weeklyId, routineId, "4"))
        }

        val editor = CreateWeeklyRoutineViewModel(routines)
        editor.open(Screen.CreateWeeklyRoutine(weeklyId, isEditMode = true))
        waitFor { editor.state.value.trainingDays > 0 }

        assertEquals(listOf(4), editor.state.value.days.indices.filter { editor.state.value.days[it].isNotEmpty() })
    }

    @Test
    fun editingAWeeklyPlanKeepsItsHistoryAndItsProgram() {
        val weeklyId = createWeekly("Semana", day = 0, routineId = createRoutine("Empuje"))
        val programId = createProgram("Fuerza", weeklyId)
        runBlocking {
            db.routineDao().activateWeeklyRoutine(weeklyId)
            db.routineDao().insertWeeklyRoutineExecution(
                WeeklyRoutineExecutionEntity("run", weeklyId, startDate = 1, status = ExecutionStatus.COMPLETED)
            )
        }

        val editor = CreateWeeklyRoutineViewModel(routines)
        editor.open(Screen.CreateWeeklyRoutine(weeklyId, isEditMode = true))
        waitFor { editor.state.value.trainingDays > 0 }
        editor.onNameChange("Semana A")
        save { done -> editor.save(onSaved = done) }

        val edited = runBlocking { db.routineDao().getWeeklyRoutineById(weeklyId).first()!!.weeklyRoutine }
        assertEquals("Semana A", edited.name)
        assertTrue("it was in use and still is", edited.isActive)
        assertEquals(1, runBlocking { db.routineDao().getWeeklyRoutineExecutions(weeklyId).first() }.size)
        assertEquals(1, runBlocking { db.routineDao().getProgramWeeklyRoutineCrossRefs(programId).first() }.size)
    }

    @Test
    fun anEditorThatClosesLateDoesNotEmptyTheOneThatJustOpened() {
        val routineId = createRoutine("Empuje")
        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine())
        editor.open(Screen.CreateRoutine(routineId, isEditMode = true))
        editor.close(Screen.CreateRoutine())
        waitFor { editor.state.value.exercises.isNotEmpty() }

        assertEquals("Empuje", editor.state.value.name)
    }

    @Test
    fun `a week has one routine a day and dragging one onto another swaps them`() {
        val editor = CreateWeeklyRoutineViewModel(routines)
        fun option(id: String) = RoutineOption(id, id, 30, 4, 12, com.schwarckstudio.lionfitness.data.model.Difficulty.BEGINNER, emptyMap())
        fun week() = editor.state.value.days.map { day -> day.joinToString("+") { it.id } }
        editor.open(Screen.CreateWeeklyRoutine())
        editor.addToDay(0, option("push"))
        editor.addToDay(0, option("pull"))
        assertEquals("the second one takes its place: only one would be counted", listOf("pull", "", "", "", "", "", ""), week())
        editor.addToDay(2, option("legs"))
        editor.move(0, 2, "pull")
        assertEquals(listOf("legs", "", "pull", "", "", "", ""), week())
        editor.move(2, 6, "pull")
        assertEquals(listOf("legs", "", "", "", "", "", "pull"), week())
        // Nothing happens with a day or a routine that is not there
        editor.move(1, 3, "legs"); editor.move(0, 9, "legs"); editor.move(6, 6, "pull")
        assertEquals(listOf("legs", "", "", "", "", "", "pull"), week())
    }

    /** A workout left halfway was painted by what little was done: green in the list and orange when finishing it. */
    @Test
    fun `a routine says its colour from all it works, unless it was given one`() {
        val id = createRoutine("Push")
        fun tone() = runBlocking { routines.routineColors.first()[id] }
        assertEquals("the press is what it works", RoutineKind.Push.name, tone())
        val colors = lionColors(dark = true, Appearance())
        assertEquals("and it is the one of the whole app", RoutineLook("x", "x", ownColor = tone()).colorIn(colors), toneIn(colors, RoutineKind.Push.name))
        runBlocking { routines.setRoutineColor(id, "#112233") }
        assertEquals("#112233", tone())
        assertEquals(parseHexColor("#112233"), toneIn(colors, tone()))
        assertNull("something unreadable leaves the choice to the drawing", toneIn(colors, "nothing"))
    }

    private fun createRoutine(name: String): String {
        val before = runBlocking { ids() }
        val editor = CreateRoutineViewModel(routines, exercises)
        editor.open(Screen.CreateRoutine())
        addPress(editor)
        editor.onNameChange(name)
        saveRoutine(editor)
        return runBlocking { (ids() - before).single() }
    }

    private suspend fun ids() = db.routineDao().getAllIndividualRoutines().first().map { it.routine.id }.toSet()

    private suspend fun routine(id: String) = db.routineDao().getRoutineById(id).first()!!.routine

    private fun addPress(editor: CreateRoutineViewModel) {
        val press = runBlocking { exercises.getExerciseById("press").first() }
        assertNotNull(press)
        editor.addExercises(listOf(press!!))
    }

    private fun createWeekly(name: String, day: Int, routineId: String): String {
        val editor = CreateWeeklyRoutineViewModel(routines)
        editor.open(Screen.CreateWeeklyRoutine())
        editor.onNameChange(name)
        editor.addToDay(day, RoutineOption(routineId, "", 0, 0, 0, com.schwarckstudio.lionfitness.data.model.Difficulty.BEGINNER, emptyMap()))
        save { done -> editor.save(onSaved = done) }
        return runBlocking { db.routineDao().getAllWeeklyRoutines().first().single { it.weeklyRoutine.name == name }.weeklyRoutine.id }
    }

    private fun createProgram(name: String, weeklyId: String): String {
        val editor = CreateProgramViewModel(routines)
        editor.open(Screen.CreateProgram())
        editor.onNameChange(name)
        editor.addWeek(
            editor.state.value.phases.single().id,
            WeeklyOption(weeklyId, "", 1, com.schwarckstudio.lionfitness.data.model.Difficulty.BEGINNER)
        )
        save { done -> editor.save(onSaved = done) }
        return runBlocking { db.routineDao().getAllPrograms().first().single().program.id }
    }

    private fun daysOf(weeklyId: String) = runBlocking { db.routineDao().getWeeklyRoutineCrossRefs(weeklyId).first() }

    private fun saveRoutine(editor: CreateRoutineViewModel) = save { done -> editor.save { done() } }

    private fun save(action: (onSaved: () -> Unit) -> Unit) {
        var saved = false
        action { saved = true }
        waitFor { saved }
    }

    /** Room answers from another thread, so the main looper has to run between checks. */
    private fun waitFor(condition: () -> Boolean) {
        val limit = System.currentTimeMillis() + 5_000
        while (!condition()) {
            check(System.currentTimeMillis() < limit) { "Timed out" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
    }

    private fun exercise(id: String, target: String) = ExerciseEntity(
        id = id, name = id, bodyPart = "", equipment = "barbell", target = target, gifUrl = null, secondaryMuscles = emptyList(),
        instructions = emptyList(), category = "strength", description = null, difficulty = "intermediate", language = "es"
    )
}
