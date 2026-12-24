package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.model.LastTime
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenCardsTest {
    private val today = LocalDate.of(2026, 12, 24)
    private fun routine(id: String, daysAgo: Long?) = RoutineLook(
        id, id, exercises = listOf(PlannedLine("x", "x", bodyWork(null, parts = "CHEST_MIDDLE"), Measure.WEIGHT, emptyList())), last = daysAgo?.let { LastTime("s", today.minusDays(it), 0.0, 0.0, 0L, 0, null) }
    )

    @Test
    fun `the one that has waited the longest goes first, and the never done after`() {
        val cards = openCards(null, listOf(routine("new", null), routine("monday", 3), routine("old", 12)), emptyList())
        assertEquals(listOf("old", "monday", "new"), cards.filterIsInstance<OpenCard.Mine>().map { it.routine.id })
        assertEquals("with a few of them, spreading them over the week makes sense", OpenCard.Plan, cards.last())
    }

    @Test
    fun `without routines it offers to make one`() {
        assertEquals(listOf(OpenCard.Create), openCards(null, emptyList(), emptyList()))
        assertEquals("an empty one cannot be started", listOf(OpenCard.Create), openCards(null, listOf(RoutineLook("e", "e")), emptyList()))
    }

    @Test
    fun `a single routine does not ask for a plan`() = assertEquals(1, openCards(null, listOf(routine("a", 1)), emptyList()).size)
}
