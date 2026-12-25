package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PackTest {
    private fun exercise(id: String, done: Int, sets: Int = 3) = ActiveWorkoutExercise(
        id, id, sets = List(sets) { ActiveWorkoutSet(exerciseId = id, setNumber = it + 1, type = SetType.NORMAL, weight = 60.0, reps = 8, isCompleted = it < done, completedAt = if (it < done) it + 1L else null) }
    )

    private fun status(id: String, mood: PackMood = PackMood.Set, exercise: String? = "bench", rest: Int = 0, done: Int = 0, seq: Long = 1) = PackStatus(id, id, mood, exercise, exercise, done = done, restLeft = rest, seq = seq)

    @Test
    fun `a room code survives the camera, spaces and small letters`() {
        val room = Pack.newRoom(Random(1))
        assertEquals(room, Pack.roomOf(Pack.LINK + room))
        assertEquals(room, Pack.roomOf(" ${room.lowercase().chunked(4).joinToString("-")} "))
        listOf("", "ABC", "ABCDEFG1", "https://otra.cosa/ABCDEFGH").forEach { assertNull(it, Pack.roomOf(it)) }
        assertEquals("no letters that look alike", emptyList<Char>(), List(200) { Pack.newRoom(Random(it)) }.joinToString("").filter { it in "ILO01" }.toList())
    }

    @Test
    fun `it tells the set, the rest and nothing about weights unless asked`() {
        val state = ActiveWorkoutState(isActive = true, sessionId = "s", exercises = listOf(exercise("bench", done = 1), exercise("row", done = 0)))
        val told = Pack.statusOf(state, "me", "Leo", showsWeight = false, seq = 4)
        assertEquals(PackStatus("me", "Leo", PackMood.Set, "bench", "bench", set = 2, sets = 3, done = 1, total = 6, seq = 4), told)
        assertEquals(60.0 to 8, Pack.statusOf(state, "me", "Leo", showsWeight = true, seq = 5).let { it.weight to it.reps })
        val resting = Pack.statusOf(state.copy(isRestTimerRunning = true, restTimeRemaining = 75), "me", "Leo", false, 6)
        assertEquals(PackMood.Rest to 75, resting.mood to resting.restLeft)
        assertEquals(PackMood.Paused, Pack.statusOf(state.copy(isPaused = true), "me", "Leo", false, 7).mood)
        assertEquals(PackMood.Done, Pack.statusOf(state.copy(isActive = false, isFinished = true), "me", "Leo", false, 8).mood)
    }

    @Test
    fun `the rest keeps counting here without more messages`() {
        val mate = PackMate(status("leo", PackMood.Rest, rest = 60), heardAt = 1_000)
        assertEquals(listOf(60, 40, 0), listOf(1_000L, 21_000L, 90_000L).map(mate::restLeft))
        assertTrue(mate.isSilent(1_000 + PackMate.SILENT_MILLIS + 1))
        assertTrue("whoever finished is not missing", !PackMate(status("leo", PackMood.Done), 0).isSilent(9_999_999))
    }

    @Test
    fun `the old, the own and the ones that do not fit are not heard`() {
        val first = Pack.hear(emptyMap(), status("leo", seq = 5), "me", 0)
        assertEquals(setOf("leo"), first.keys)
        assertEquals("late", first, Pack.hear(first, status("leo", PackMood.Rest, seq = 4), "me", 0))
        assertEquals("mine", first, Pack.hear(first, status("me", seq = 9), "me", 0))
        assertEquals(PackMood.Rest, Pack.hear(first, status("leo", PackMood.Rest, seq = 6), "me", 0).getValue("leo").status.mood)
        assertTrue("leaving", Pack.hear(first, status("leo", PackMood.Gone, seq = 7), "me", 0).isEmpty())
        val full = (1..20).fold(emptyMap<String, PackMate>()) { mates, at -> Pack.hear(mates, status("m$at"), "me", 0) }
        assertEquals(Pack.MOST - 1, full.size)
        assertEquals(first, Pack.hear(first, status("x").copy(name = "a".repeat(41)), "me", 0))
    }

    @Test
    fun `sharing a machine the turn goes to whoever rests least`() {
        val bench = exercise("bench", 1)
        val leo = PackMate(status("leo", PackMood.Rest, rest = 20), 0)
        val ana = PackMate(status("ana", PackMood.Rest, rest = 50), 0)
        assertEquals("leo", Pack.turnAt(bench, myRest = 60, isResting = true, mates = listOf(ana, leo), now = 0)?.status?.id)
        assertNull("mine comes first", Pack.turnAt(bench, myRest = 10, isResting = true, mates = listOf(ana, leo), now = 0))
        assertNull("they are elsewhere", Pack.turnAt(exercise("row", 0), 60, true, listOf(ana, leo), 0))
        assertNull("already lifting", Pack.turnAt(bench, 0, isResting = false, mates = listOf(leo), now = 0))
    }
}
