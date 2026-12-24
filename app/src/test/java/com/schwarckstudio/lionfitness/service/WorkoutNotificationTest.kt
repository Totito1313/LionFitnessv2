package com.schwarckstudio.lionfitness.service

import android.app.Application
import android.app.Notification
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.liveStretches
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.LiveWorkoutStats
import org.junit.Assert.assertEquals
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
                val shown = notification.build(state, look)
                // Lo que Android pide para ponerla arriba; en estas pruebas no sabe decirlo él
                assertTrue("$look asks for it", shown.extras.getBoolean(Notification.EXTRA_REQUEST_PROMOTED_ONGOING) && shown.flags and Notification.FLAG_ONGOING_EVENT != 0)
                assertTrue("$look asks a Samsung too", shown.extras.getBoolean(WorkoutNotification.SAMSUNG_LIVE))
                assertTrue("$look has a title and nothing drawn by hand", !shown.text(Notification.EXTRA_TITLE).isNullOrBlank() && shown.contentView == null && shown.bigContentView == null)
                assertTrue("$look keeps its buttons", shown.buttons().isNotEmpty())
            }
        }
        assertEquals("3/3", notification.build(day, LiveLook.Sets).shortCriticalText)
        val filling = notification.build(rest, LiveLook.Filling)
        assertEquals(90, filling.extras.getInt(Notification.EXTRA_PROGRESS_MAX))
        assertTrue(filling.extras.getInt(Notification.EXTRA_PROGRESS) in 44..46)
    }
}
