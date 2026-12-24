package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.manager.WorkoutDraft
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutOrderTest {

    /** "AABB.": cada letra es una serie hecha y cada punto una pendiente. */
    private fun exercise(id: String, sets: String, superset: String? = null) = ActiveWorkoutExercise(
        exerciseId = id, exerciseName = id, supersetId = superset,
        sets = sets.mapIndexed { index, it ->
            ActiveWorkoutSet(
                id = "$id$index", exerciseId = id, setNumber = index + 1, type = SetType.NORMAL, weight = 10.0, reps = 10,
                isCompleted = it != '.', completedAt = if (it != '.') it.code.toLong() else null
            )
        }
    )

    private fun NextSet?.text() = this?.let { "${it.exercise.exerciseId}${it.index + 1}" }

    @Test
    fun aNormalExerciseIsFinishedBeforeTheNextOne() {
        assertEquals("a2", WorkoutOrder.after(listOf(exercise("a", "1.."), exercise("b", "...")), "a").text())
        assertEquals("b1", WorkoutOrder.after(listOf(exercise("a", "12"), exercise("b", "..")), "a").text())
    }

    @Test
    fun whatWasLeftBehindComesAtTheEnd() {
        assertEquals("a2", WorkoutOrder.after(listOf(exercise("a", "1."), exercise("b", "23")), "b").text())
        assertNull(WorkoutOrder.after(listOf(exercise("a", "12"), exercise("b", "34")), "b"))
    }

    /** Opened out of turn, the list showed first what was left behind although it was not what came next. */
    @Test
    fun theOrderShownIsTheOneThatWillBeFollowed() {
        val day = listOf(exercise("a", ".."), exercise("b", "12"), exercise("c", ".."), exercise("d", ".."), exercise("e", ".."))
        fun List<ActiveWorkoutExercise>.ids() = joinToString("") { it.exerciseId }
        assertEquals("bcdea", WorkoutOrder.arranged(day, "c").ids())
        assertEquals("nothing to change", "abcde", WorkoutOrder.arranged(day, null).ids())
        // Moving the last one shown up by one leaves it exactly there
        val shown = WorkoutOrder.arranged(day, "c")
        assertEquals("bcdae", WorkoutOrder.move(shown, "a", "e").ids())
        assertEquals("a superset stays together", "abc", WorkoutOrder.arranged(listOf(exercise("a", "..", "s"), exercise("b", "..", "s"), exercise("c", "..")), "b").ids())
    }

    /** The machine was taken and another exercise was opened: the notification kept offering, and marking, the one that was next in the list. */
    @Test
    fun theOpenedExerciseIsTheOneThatComesNext() {
        val day = listOf(exercise("a", "1.."), exercise("b", ".."), exercise("c", ".."))
        assertEquals("a2", WorkoutOrder.next(day).text())
        assertEquals("c1", WorkoutOrder.next(day, "c").text())
        assertEquals("a finished one is only being looked at", "b1", WorkoutOrder.next(listOf(exercise("a", "12"), exercise("b", "..")), "a").text())
        assertEquals("a", WorkoutOrder.current(listOf(exercise("a", "12"), exercise("b", "..")), "a")?.exerciseId)
        assertEquals("one that was taken out", "a2", WorkoutOrder.next(day, "gone").text())
        assertEquals("with everything done, the last one", "a", WorkoutOrder.current(listOf(exercise("a", "4"), exercise("b", "3")), null)?.exerciseId)
    }

    @Test
    fun leavingOneForTheEndGoesToWhatCameAfterIt() {
        val day = listOf(exercise("a", ".."), exercise("b", "1.", "s"), exercise("c", "..", "s"), exercise("d", "23"), exercise("e", ".."))
        assertEquals("e", WorkoutOrder.insteadOf(day, "b")?.exerciseId)
        assertEquals("a", WorkoutOrder.insteadOf(day, "e")?.exerciseId)
        assertNull(WorkoutOrder.insteadOf(listOf(exercise("a", "..")), "a"))
    }

    @Test
    fun aSupersetAlternates() {
        val round = { a: String, b: String -> listOf(exercise("a", a, "s"), exercise("b", b, "s"), exercise("c", "..")) }
        assertEquals("b1", WorkoutOrder.after(round("1..", "..."), "a").text())
        assertEquals("a2", WorkoutOrder.after(round("1..", "2.."), "b").text())
        assertEquals("the one with more sets ends alone", "a3", WorkoutOrder.after(round("13.", "24"), "b").text())
        assertEquals("c1", WorkoutOrder.after(round("135", "246"), "b").text())
    }

    @Test
    fun theLastSetMarkedTellsWhereWeAre() {
        assertEquals("b2", WorkoutOrder.next(listOf(exercise("a", "1.."), exercise("b", "2.."))).text())
        assertEquals("a1", WorkoutOrder.next(listOf(exercise("a", ".."), exercise("b", ".."))).text())
        assertNull(WorkoutOrder.next(emptyList()))
    }

    @Test
    fun restComesAfterTheRound() {
        assertFalse(WorkoutOrder.restsAfter(listOf(exercise("a", "1.", "s"), exercise("b", "..", "s")), "a", 0))
        assertTrue(WorkoutOrder.restsAfter(listOf(exercise("a", "1.", "s"), exercise("b", "2.", "s")), "b", 0))
        assertTrue("b has no third set to wait for", WorkoutOrder.restsAfter(listOf(exercise("a", "123.", "s"), exercise("b", "45", "s")), "a", 2))
        assertFalse("nothing left to rest for", WorkoutOrder.restsAfter(listOf(exercise("a", "1")), "a", 0))
    }

    @Test
    fun linkingAndUnlinking() {
        val linked = WorkoutOrder.link(listOf(exercise("a", "."), exercise("b", "."), exercise("c", ".")), "a") { "s" }
        assertEquals(listOf("s", "s", null), linked.map { it.supersetId })
        val three = WorkoutOrder.link(linked, "b") { "other" }
        assertEquals("a third one joins the same superset", listOf("s", "s", "s"), three.map { it.supersetId })
        assertEquals("taking out the middle one leaves nobody together", listOf(null, null, null), WorkoutOrder.unlink(three, "b").map { it.supersetId })
        assertEquals(listOf("s", "s", null), WorkoutOrder.unlink(three, "c").map { it.supersetId })
    }

    @Test
    fun aSupersetSplitInTwoBecomesTwo() {
        assertEquals(listOf("s", "s", null, "s-3", "s-3"), Supersets.tidy(listOf("s", "s", null, "s", "s")))
        assertEquals("one left alone is no superset", listOf("s", "s", null, null), Supersets.tidy(listOf("s", "s", null, "s")))
        assertEquals("there is nobody below", listOf(null, null), Supersets.link(listOf(null, null), 1) { "s" })
        assertEquals("two supersets joined are one", listOf("a", "a", "a", "a"), Supersets.link(listOf("a", "a", "b", "b"), 1) { "s" })
    }

    @Test
    fun timeAwayCountsUnlessItWasForgotten() {
        val draft = WorkoutDraft("id", null, "", 0, emptyList(), durationSeconds = 600, isPaused = false, restEndsAt = 100_000, restTotal = 90, savedAt = 40_000)
        assertEquals(620, draft.resumedAt(60_000).durationSeconds)
        assertEquals(100_000L, draft.resumedAt(60_000).restEndsAt)
        assertNull("the rest ended while away", draft.resumedAt(120_000).restEndsAt)

        val hoursLater = draft.resumedAt(40_000 + 5 * 3_600_000L)
        assertTrue(hoursLater.isPaused)
        assertEquals(600, hoursLater.durationSeconds)
        assertEquals("paused time does not count", 600, draft.copy(isPaused = true).resumedAt(60_000).durationSeconds)
    }

    @Test
    fun `moving one takes its superset along and never splits another`() {
        fun one(id: String, superset: String? = null) = ActiveWorkoutExercise(id, id, supersetId = superset)
        val all = listOf(one("bench"), one("raise", "s"), one("pushdown", "s"), one("dips"), one("plank"))
        fun moved(id: String, to: String) = WorkoutOrder.move(all, id, to).map { it.exerciseId }
        assertEquals(listOf("raise", "pushdown", "bench", "dips", "plank"), moved("bench", "raise"))
        assertEquals(listOf("bench", "dips", "raise", "pushdown", "plank"), moved("raise", "dips"))
        assertEquals("up over a superset", listOf("bench", "dips", "raise", "pushdown", "plank"), moved("dips", "pushdown"))
        assertEquals("inside its own only the turn changes", listOf("bench", "pushdown", "raise", "dips", "plank"), moved("pushdown", "raise"))
        assertEquals(listOf("plank", "bench", "raise", "pushdown", "dips"), moved("plank", "bench"))
        assertEquals(all, WorkoutOrder.move(all, "bench", "nobody"))
    }
}
