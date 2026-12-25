package com.schwarckstudio.lionfitness.service

import android.app.Application
import android.app.Notification
import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.logic.LiveDoor
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.LivePlan
import com.schwarckstudio.lionfitness.domain.logic.liveDoor
import com.schwarckstudio.lionfitness.domain.logic.liveStretches
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.LiveWorkoutStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "es")
class WorkoutNotificationTest {

    private val notification = WorkoutNotification(ApplicationProvider.getApplicationContext<Context>())
    private val sets = List(3) {
        ActiveWorkoutSet(exerciseId = "a", setNumber = it + 1, type = SetType.NORMAL, weight = null, reps = null, targetWeight = 62.5, targetReps = "8-12")
    }
    private val training = ActiveWorkoutState(
        isActive = true, sessionId = "s", routineName = "Pecho", liveStats = LiveWorkoutStats(durationSeconds = 600),
        exercises = listOf(ActiveWorkoutExercise("a", "Press de banca", sets = sets))
    )

    private fun Notification.text(key: String) = extras.getCharSequence(key)?.toString()
    private fun Notification.buttons() = actions.orEmpty().map { it.title.toString() }

    @Test
    fun saysWhichSetIsNextAndLetsYouLogIt() {
        val shown = notification.build(training)
        assertEquals("Press de banca", shown.text(Notification.EXTRA_TITLE))
        assertEquals("Serie 1 de 3 · 62,5 kg × 8-12", shown.text(Notification.EXTRA_TEXT))
        assertEquals(listOf("Serie hecha", "Pausar"), shown.buttons())
        assertTrue(shown.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
    }

    /** With the gear in the name the line of the rest broke in two on a phone. */
    @Test
    fun restingItNamesTheExerciseWithoutItsGearUnlessAnotherOneIsCalledTheSame() {
        val resting = training.copy(isRestTimerRunning = true, restEndsAt = System.currentTimeMillis() + 45_000)
        val barbell = ActiveWorkoutExercise("a", "Press de banca con barra", sets = sets)
        assertEquals("Sigue: Press de banca · Serie 1 de 3 · 62,5 kg × 8-12", notification.build(resting.copy(exercises = listOf(barbell))).text(Notification.EXTRA_TEXT))
        val both = listOf(barbell, ActiveWorkoutExercise("b", "Press de banca con mancuernas", sets = sets.map { it.copy(exerciseId = "b") }))
        assertEquals("Sigue: Press de banca con barra · Serie 1 de 3 · 62,5 kg × 8-12", notification.build(resting.copy(exercises = both)).text(Notification.EXTRA_TEXT))
    }

    @Test
    fun restingItCountsDownToTheEnd() {
        val endsAt = System.currentTimeMillis() + 45_000
        val shown = notification.build(training.copy(isRestTimerRunning = true, restEndsAt = endsAt))
        assertEquals("Descanso", shown.text(Notification.EXTRA_TITLE))
        assertEquals("Sigue: Press de banca · Serie 1 de 3 · 62,5 kg × 8-12", shown.text(Notification.EXTRA_TEXT))
        assertEquals(endsAt, shown.`when`)
        assertTrue(shown.extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN))
        assertEquals(listOf("+15 s", "Saltar descanso"), shown.buttons())
    }

    @Test
    fun aSetWithoutRepsCannotBeLoggedFromHere() {
        val empty = training.copy(exercises = listOf(ActiveWorkoutExercise("a", "Press de banca", sets = sets.map { it.copy(targetReps = null) })))
        assertEquals(listOf("Pausar"), notification.build(empty).buttons())
        assertEquals(listOf("Reanudar"), notification.build(empty.copy(isPaused = true)).buttons())
    }

    @Test
    fun theSecondsGoingByDoNotRepublishIt() {
        val later = training.copy(liveStats = training.liveStats.copy(durationSeconds = 601))
        assertEquals(WorkoutNotification.key(training), WorkoutNotification.key(later))
        assertNotEquals(WorkoutNotification.key(training), WorkoutNotification.key(training.copy(isPaused = true)))
    }

    private val day = training.copy(
        exercises = listOf(
            ActiveWorkoutExercise("a", "Press de banca", sets = sets.map { it.copy(isCompleted = it.setNumber < 3) }), ActiveWorkoutExercise("b", "Remo", sets = sets.take(2).map { it.copy(id = "b${it.setNumber}", exerciseId = "b") })
        )
    )

    /** What was done further ahead must not leave a hole in the bar. */
    @Test
    fun theBarHasAStretchPerExerciseAndGoesAsFarAsTheSetsDone() {
        val (stretches, done) = liveStretches(day.exercises, "a")
        assertEquals(listOf(3, 2), stretches.map { it.sets })
        assertEquals(2, done)
    }

    @Test
    @Config(sdk = [36])
    fun everyLookCanGoOnTopAndKeepsItsButtons() {
        val rest = day.copy(isRestTimerRunning = true, restEndsAt = System.currentTimeMillis() + 45_000, restTimeTotal = 90)
        LiveLook.entries.forEach { look ->
            listOf(day, rest, day.copy(isPaused = true)).forEach { state ->
                val shown = notification.build(state, LivePlan(look, look))
                // Lo que Android pide para ponerla arriba; en estas pruebas no sabe decirlo él
                assertTrue("$look asks for it", shown.extras.getBoolean(Notification.EXTRA_REQUEST_PROMOTED_ONGOING) && shown.flags and Notification.FLAG_ONGOING_EVENT != 0)
                assertTrue("$look goes out under its own name", shown.extras.keySet().none { "ongoingActivityNoti" in it })
                assertTrue("$look has a title and nothing drawn by hand", !shown.text(Notification.EXTRA_TITLE).isNullOrBlank() && shown.contentView == null && shown.bigContentView == null)
                assertTrue("$look keeps its buttons", shown.buttons().isNotEmpty())
            }
        }
        assertEquals("3/3", notification.build(day, LivePlan(working = LiveLook.Sets)).shortCriticalText)
        val filling = notification.build(rest)
        assertEquals(90, filling.extras.getInt(Notification.EXTRA_PROGRESS_MAX))
        assertTrue(filling.extras.getInt(Notification.EXTRA_PROGRESS) in 44..46)
    }

    /** Doing a set and resting ask for different things, and each has its own look without being told. */
    @Test
    @Config(sdk = [36])
    fun eachMomentWearsItsOwnLook() {
        val rest = day.copy(isRestTimerRunning = true, restEndsAt = System.currentTimeMillis() + 45_000, restTimeTotal = 90)
        fun style(state: ActiveWorkoutState) = notification.build(state).text(Notification.EXTRA_TEMPLATE)?.substringAfterLast('$')
        assertEquals("BigTextStyle", style(day))
        assertEquals("3/3", notification.build(day).shortCriticalText)
        assertEquals("Serie 3 de 3 · 62,5 kg × 8-12\nDespués, Remo", notification.build(day).text(Notification.EXTRA_BIG_TEXT))
        assertEquals("ProgressStyle", style(rest))
        // En pausa no hay barra que se llene, y como el título lo ocupa la pausa, se dice de qué ejercicio es la serie
        assertEquals("BigTextStyle", style(rest.copy(isPaused = true)))
        assertEquals("Press de banca · Serie 3 de 3 · 62,5 kg × 8-12\nDespués, Remo", notification.build(rest.copy(isPaused = true)).text(Notification.EXTRA_BIG_TEXT))
    }

    /** Samsung signs whatever carries its mark as "Gemini Intelligence": only when asked, and never where its own switch already lets it through. */
    @Test
    @Config(sdk = [36])
    fun theSamsungMarkIsOnlyThereWhenAskedForAndNeeded() {
        val phone = ApplicationProvider.getApplicationContext<Context>().contentResolver
        fun isMarked(plan: LivePlan) = notification.build(day, plan).extras.getBoolean(WorkoutNotification.SAMSUNG_CHIP)
        Settings.Global.putInt(phone, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 1)
        Settings.Secure.putInt(phone, "enable_notification_nowbar_test", 0)
        assertFalse(isMarked(LivePlan()))
        assertTrue(isMarked(LivePlan(forcesChip = true)))
        Settings.Secure.putInt(phone, "enable_notification_nowbar_test", 1)
        assertFalse(isMarked(LivePlan(forcesChip = true)))
    }

    /** Which door is closed decides which page of the phone's settings opens. */
    @Test
    fun sendsYouOnlyToTheSwitchThatIsMissing() {
        assertEquals(LiveDoor.Open, liveDoor(forAllApps = 1, hasDeveloperOptions = true, canPromote = false))
        assertEquals(LiveDoor.SamsungSwitch, liveDoor(forAllApps = 0, hasDeveloperOptions = true, canPromote = false))
        // Con las opciones apagadas, el interruptor no manda aunque quedara encendido
        assertEquals(LiveDoor.SamsungHidden, liveDoor(forAllApps = 1, hasDeveloperOptions = false, canPromote = false))
        assertEquals(LiveDoor.Permission, liveDoor(forAllApps = null, hasDeveloperOptions = true, canPromote = false))
        assertEquals(LiveDoor.Open, liveDoor(forAllApps = null, hasDeveloperOptions = false, canPromote = true))
        // Con el permiso de Android dado, un Samsung sigue sin sacarla arriba
        assertEquals(LiveDoor.SamsungSwitch, liveDoor(forAllApps = 0, hasDeveloperOptions = true, canPromote = true))
    }

    @Test
    fun whatWasChosenForEachMomentIsKeptAndNonsenseFallsBackToTheFactoryOne() {
        val factory = LivePlan.read(null)
        assertEquals(LiveLook.Muscle, factory[LiveMoment.Working])
        assertEquals(LiveLook.Filling, factory[LiveMoment.Resting])
        LiveMoment.entries.forEach { moment -> moment.looks.forEach { look -> assertEquals(look, LivePlan.read(factory.with(moment, look).saved)[moment]) } }
        assertEquals(factory, LivePlan.read("Clocks"))
        assertEquals(factory.copy(forcesChip = true), LivePlan.read(factory.copy(forcesChip = true).saved))
        // Una barra de descanso no vale mientras se hace la serie
        assertEquals(LivePlan(LiveLook.Muscle, LiveLook.Clock), LivePlan.read("Filling,Clock"))
        assertEquals(LivePlan(LiveLook.Figures, LiveLook.Filling), LivePlan.read("Figures"))
    }
}
