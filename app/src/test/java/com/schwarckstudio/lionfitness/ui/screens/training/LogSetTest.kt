package com.schwarckstudio.lionfitness.ui.screens.training

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.ServerCatalog
import com.schwarckstudio.lionfitness.data.local.WorkoutDraftStore
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutManager
import com.schwarckstudio.lionfitness.domain.manager.WearableManager
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.usecase.CompleteRoutineInPlanUseCase
import com.schwarckstudio.lionfitness.domain.usecase.FinishWorkoutUseCase
import com.schwarckstudio.lionfitness.domain.usecase.StartRoutineUseCase
import com.schwarckstudio.lionfitness.ui.navigation.LionNavigator
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** What the user types during a workout must be what ends up in the database. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp")
class LogSetTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var db: LionDatabase
    private lateinit var manager: ActiveWorkoutManager
    private lateinit var viewModel: ActiveTrainingViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, LionDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        runBlocking { db.exerciseDao().upsertExercise(benchPress) }

        val settings = SettingsRepositoryImpl(context)
        val workouts = WorkoutRepositoryImpl(db.workoutDao())
        val routines = RoutinesRepositoryImpl(db.routineDao())
        val offlineClient = createSupabaseClient("http://localhost", "test") { install(Postgrest) }
        manager = ActiveWorkoutManager(
            workouts,
            ExerciseRepository(db.exerciseDao(), ServerCatalog(context), offlineClient, context),
            NoWatch,
            settings,
            WorkoutDraftStore(context)
        )
        viewModel = ActiveTrainingViewModel(
            manager,
            FinishWorkoutUseCase(workouts, manager, routines, CompleteRoutineInPlanUseCase(routines)),
            StartRoutineUseCase(routines, manager, workouts, settings),
            settings,
            routines
        )
    }

    @After
    fun tearDown() {
        manager.cancelWorkout()
        db.close()
    }

    @Test
    fun savesTheWeightAndRepsTheUserTyped() {
        startWorkout(targetWeight = 60.0, targetReps = "8-12")

        weightField().type("72,5")
        repsField().type("9")
        checkbox().performClick()

        val saved = finishAndReadSets().single()
        assertEquals(72.5, saved.weight, 0.0)
        assertEquals(9, saved.reps)
    }

    @Test
    fun usesTheTargetWhenTheUserTypesNothing() {
        startWorkout(targetWeight = 60.0, targetReps = "8-12")

        checkbox().performClick()

        val saved = finishAndReadSets().single()
        assertEquals(60.0, saved.weight, 0.0)
        assertEquals("a range falls back to its lower bound, never to 0", 8, saved.reps)
    }

    @Test
    fun theWholeWorkoutLogsTheSameAsThePanel() {
        startWorkout(targetWeight = 60.0, targetReps = "10")
        compose.onNode(hasText(ApplicationProvider.getApplicationContext<Context>().getString(R.string.train_whole))).performClick()
        compose.waitForIdle()

        weightField().type("62,5")
        repsField().type("7")
        checkbox().performClick()

        val saved = finishAndReadSets().single()
        assertEquals(62.5, saved.weight, 0.0)
        assertEquals(7, saved.reps)
    }

    @Test
    fun aFoldedCardStillLogsTheSet() {
        startWorkout(targetWeight = 60.0, targetReps = "10")
        val context = ApplicationProvider.getApplicationContext<Context>()
        compose.onNodeWithContentDescription(context.getString(R.string.train_fold)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(context.getString(R.string.train_complete_set)).performClick()

        assertEquals(60.0, finishAndReadSets().single().weight, 0.0)
    }

    @Test
    fun aCompletedSetCanBeCorrected() {
        startWorkout(targetWeight = 60.0, targetReps = "10")

        checkbox().performClick()
        seeSets()
        weightField().type("80")

        val saved = finishAndReadSets().single()
        assertEquals(80.0, saved.weight, 0.0)
        assertEquals(10, saved.reps)
    }

    @Test
    fun aSetCanBeUnchecked() {
        startWorkout(targetWeight = 60.0, targetReps = "10")

        checkbox().performClick()
        compose.waitForIdle()
        viewModel.onEvent(ActiveTrainingEvent.CancelRestTimer)
        seeSets()
        checkbox().performClick()
        compose.waitForIdle()

        assertFalse(manager.state.value.exercises.single().sets.single().isCompleted)
    }

    @Test
    fun aHoldIsTypedWithoutColons() {
        startWorkout(measure = Measure.TIME)

        compose.onAllNodes(hasSetTextAction())[0].type("130")
        checkbox().performClick()

        val saved = finishAndReadSets().single()
        assertEquals(90, saved.timeDuration)
        assertEquals(0, saved.reps)
    }

    @Test
    fun aRunIsTypedInKilometresAndMinutes() {
        startWorkout(measure = Measure.DISTANCE)

        compose.onAllNodes(hasSetTextAction())[0].type("5,2")
        compose.onAllNodes(hasSetTextAction())[1].type("28")
        checkbox().performClick()

        val saved = finishAndReadSets().single()
        assertEquals(5200.0, saved.distance!!, 0.001)
        assertEquals(1680, saved.timeDuration)
    }

    @Test
    fun pullUpsAskForRepsFirst() {
        startWorkout(measure = Measure.BODYWEIGHT)

        compose.onAllNodes(hasSetTextAction())[0].type("12")
        checkbox().performClick()

        val saved = finishAndReadSets().single()
        assertEquals(12, saved.reps)
        assertEquals(0.0, saved.weight, 0.0)
    }

    @Test
    fun anEmptyHoldIsNotSaved() {
        startWorkout(measure = Measure.TIME)

        checkbox().performClick()
        compose.waitForIdle()

        assertFalse(manager.state.value.exercises.single().sets.single().isCompleted)
    }

    @Test
    fun finishingFromTheSheetSaysItWasSavedAndThenOpensTheSummary() {
        val opened = mutableListOf<String>()
        startWorkout(targetWeight = 60.0, targetReps = "10", sets = 2, onSummary = opened::add)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sessionId = manager.state.value.sessionId!!
        compose.onAllNodes(isToggleable())[0].performClick()
        viewModel.onEvent(ActiveTrainingEvent.CancelRestTimer)
        compose.waitForIdle()

        compose.onNode(hasText(context.getString(R.string.train_finish))).performClick()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription(context.getString(R.string.train_slide_finish)).performSemanticsAction(SemanticsActions.OnClick)
        waitFor { manager.state.value.isFinished }
        compose.mainClock.advanceTimeBy(300)

        val slide = compose.onNodeWithContentDescription(context.getString(R.string.train_slide_finish))
        slide.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, context.getString(R.string.train_saved)))
        slide.assertIsNotEnabled()
        compose.onNodeWithContentDescription(context.getString(R.string.train_hold_discard)).assertIsNotEnabled()
        assertEquals("the sheet is still telling it was saved", emptyList<String>(), opened)

        compose.mainClock.autoAdvance = true
        waitFor { opened.isNotEmpty() }
        compose.waitForIdle()
        assertEquals(listOf(sessionId), opened)
        assertEquals(1, runBlocking { db.workoutDao().getSessionWithSets(sessionId).first()!!.sets }.size)
    }

    private fun startWorkout(
        targetWeight: Double? = null, targetReps: String? = null, measure: Measure = Measure.WEIGHT, sets: Int = 1, others: List<ActiveWorkoutExercise> = emptyList(), onSummary: (String) -> Unit = {}, onBack: () -> Unit = {}
    ) {
        manager.startWorkout(
            "Pecho",
            listOf(
                ActiveWorkoutExercise(
                    exerciseId = benchPress.id,
                    exerciseName = benchPress.name,
                    measure = measure,
                    sets = List(sets) {
                        ActiveWorkoutSet(
                            exerciseId = benchPress.id,
                            setNumber = it + 1,
                            type = SetType.NORMAL,
                            weight = null,
                            reps = null,
                            targetWeight = targetWeight,
                            targetReps = targetReps
                        )
                    }
                )
            ) + others
        )
        waitFor { manager.state.value.isActive }
        compose.setContent {
            CompositionLocalProvider(LocalNavigator provides LionNavigator(Screen.ActiveTraining)) {
                LionFitnessTheme {
                    ActiveTrainingScreen(onNavigateBack = onBack, onNavigateToSummary = onSummary, pack = {}, watch = { _, _ -> }, viewModel = viewModel)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun weightField() = compose.onAllNodes(hasSetTextAction())[0]
    private fun repsField() = compose.onAllNodes(hasSetTextAction())[1]
    private fun checkbox() = compose.onNode(isToggleable())

    /** With every set done the screen only offers to finish; the sets are one tap away. */
    private fun seeSets() {
        compose.waitForIdle()
        compose.onNode(hasText(ApplicationProvider.getApplicationContext<Context>().getString(R.string.train_see_sets))).performClick()
        compose.waitForIdle()
    }

    /** El reloj lo descarta mientras se está mirando: antes la pantalla se quedaba cargando para siempre. */
    @Test
    fun leavesWhenTheWatchDropsTheWorkout() {
        var left = 0
        startWorkout(targetWeight = 60.0, targetReps = "10", onBack = { left++ })
        manager.cancelWorkout()
        waitFor { left > 0 }
        compose.waitForIdle()
        assertEquals(1, left)
    }

    /** Uno descartado en el reloj sin mirarlo aquí cerraba la pantalla de todos los que venían después, y había que tocar la tarjeta varias veces. */
    @Test
    fun aWorkoutDroppedBeforeDoesNotCloseTheNextOne() {
        manager.startWorkout("Pierna", emptyList())
        waitFor { manager.state.value.isActive }
        manager.cancelWorkout()
        waitFor { !manager.state.value.isActive }

        var left = 0
        startWorkout(targetWeight = 60.0, targetReps = "10", onBack = { left++ })
        compose.waitForIdle()
        assertEquals(0, left)
        assertEquals(true, manager.state.value.isActive)
    }

    /** What is asked while resting ends up in the set that was just done. */
    @Test
    fun theRepsLeftAreSavedWithTheSetJustDone() {
        startWorkout(targetWeight = 60.0, targetReps = "10", sets = 2)

        compose.onNode(isToggleable()).performClick()
        compose.waitForIdle()
        compose.onNode(hasText("2") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).performClick()
        compose.waitForIdle()

        assertEquals(listOf(8f, null), manager.state.value.exercises.single().sets.map { it.rpe })
        viewModel.onEvent(ActiveTrainingEvent.CancelRestTimer)
        assertEquals(8f, finishAndReadSets().single().rpe)
    }

    @Test
    fun withEverythingDoneAnotherExerciseCanStillBeOpened() {
        val squat = ActiveWorkoutExercise("squat", "Sentadilla", sets = listOf(ActiveWorkoutSet(exerciseId = "squat", setNumber = 1, type = SetType.NORMAL, weight = 80.0, reps = 5)))
        startWorkout(targetWeight = 60.0, targetReps = "10", others = listOf(squat))
        listOf(benchPress.id, "squat").forEach { viewModel.onEvent(ActiveTrainingEvent.CompleteSet(it, 0, Mark(60.0, 10), null)) }
        waitFor { manager.state.value.pendingSets == 0 }
        compose.waitForIdle()
        viewModel.onEvent(ActiveTrainingEvent.CancelRestTimer)
        waitFor { !manager.state.value.isRestTimerRunning }
        seeSets()

        val context = ApplicationProvider.getApplicationContext<Context>()
        val isSquatOpen = compose.onAllNodes(hasText("Sentadilla")).fetchSemanticsNodes().isNotEmpty()
        val (open, other) = if (isSquatOpen) 2 to benchPress.name else 1 to "Sentadilla"
        compose.onNode(hasText(context.getString(R.string.train_order_of, open, 2))).assertExists()
        compose.onNode(hasContentDescription(other) and hasClickAction()).performClick()
        compose.waitForIdle()

        compose.onNode(hasText(context.getString(R.string.train_order_of, 3 - open, 2))).assertExists()
        compose.onNode(hasText(context.getString(R.string.train_done_title))).assertDoesNotExist()
    }

    /** One key at a time, like a real keyboard. */
    private fun SemanticsNodeInteraction.type(text: String) {
        performTextClearance()
        text.forEach { performTextInput(it.toString()) }
    }

    /** Room answers from another thread, so the main looper has to run between checks. */
    private fun waitFor(condition: () -> Boolean) = compose.waitUntil(5_000) {
        shadowOf(Looper.getMainLooper()).idle()
        condition()
    }

    private fun finishAndReadSets(): List<WorkoutSetEntity> {
        compose.waitForIdle()
        val sessionId = manager.state.value.sessionId!!
        viewModel.onEvent(ActiveTrainingEvent.FinishWorkout)
        waitFor { manager.state.value.isFinished }
        return runBlocking { db.workoutDao().getSessionWithSets(sessionId).first()!!.sets }
    }

    private object NoWatch : WearableManager {
        override fun look() = Unit
    }

    private val benchPress = ExerciseEntity(
        id = "0025",
        name = "Press de banca",
        bodyPart = "chest",
        equipment = "barbell",
        target = "pectorals",
        gifUrl = null,
        secondaryMuscles = emptyList(),
        instructions = emptyList(),
        category = "strength",
        description = null,
        difficulty = "intermediate",
        language = "es"
    )
}
