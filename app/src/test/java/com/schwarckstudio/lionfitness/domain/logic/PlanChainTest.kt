package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.logic.ProgramStage.InWeek
import com.schwarckstudio.lionfitness.domain.logic.ProgramStage.Over
import com.schwarckstudio.lionfitness.domain.logic.ProgramStage.Waiting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PlanChainTest {

    private val monday = LocalDate.of(2026, 12, 14)
    private val weeks = mapOf(1 to "ppl", 2 to "ppl", 3 to "heavy", 4 to "heavy")

    @Test
    fun eachWeekBringsItsOwnPlan() {
        assertEquals(InWeek(1, "ppl"), programStage(monday, weeks, monday))
        assertEquals("until the Sunday it is still the first", InWeek(1, "ppl"), programStage(monday, weeks, monday.plusDays(6)))
        assertEquals(InWeek(2, "ppl"), programStage(monday, weeks, monday.plusDays(7)))
        assertEquals(InWeek(3, "heavy"), programStage(monday, weeks, monday.plusDays(14)))
        assertEquals(InWeek(4, "heavy"), programStage(monday, weeks, monday.plusDays(27)))
        assertEquals(Over, programStage(monday, weeks, monday.plusDays(28)))
    }

    @Test
    fun aProgramCanWaitForItsMonday() {
        assertEquals(Waiting, programStage(monday, weeks, monday.minusDays(1)))
    }

    @Test
    fun startingMidweekCountsThatWeekButStartingLateGivesTheWholeNextOne() {
        val wednesday = monday.plusDays(2)
        assertEquals(InWeek(2, "ppl"), programStage(wednesday, weeks, monday.plusDays(7)))
        val friday = monday.plusDays(4)
        assertEquals(InWeek(1, "ppl"), programStage(friday, weeks, friday))
        assertEquals("two days are not a week", InWeek(1, "ppl"), programStage(friday, weeks, monday.plusDays(13)))
        assertEquals(InWeek(2, "ppl"), programStage(friday, weeks, monday.plusDays(14)))
        assertEquals(monday.plusDays(27), programEnd(wednesday, 4))
        assertEquals(monday.plusDays(34), programEnd(friday, 4))
    }

    @Test
    fun aWeekWithoutAPlanIsARestAndAnEmptyProgramIsOver() {
        assertEquals(InWeek(2, null), programStage(monday, mapOf(1 to "ppl", 3 to "heavy"), monday.plusDays(8)))
        assertEquals(Over, programStage(monday, emptyMap(), monday))
    }

    @Test
    fun resumingPutsTodayInTheWeekWhereItStopped() {
        val saturday = LocalDate.of(2027, 2, 6)
        (1..4).forEach { week -> assertEquals(week, (programStage(startToBeIn(week, saturday), weeks, saturday) as InWeek).week) }
    }

    @Test
    fun theWeekIsDoneWhenEveryPlannedDayIs() {
        val plan = listOf("push", "pull", null, "legs", null, null, null)
        val done = listOf(DoneWorkout("push", monday), DoneWorkout("pull", monday.plusDays(1)))
        assertFalse(isWeekDone(plan, done, monday))
        assertTrue("another day of the same week also counts", isWeekDone(plan, done + DoneWorkout("legs", monday.plusDays(5)), monday))
        assertFalse(isWeekDone(plan, done + DoneWorkout("legs", monday.minusDays(2)), monday))
        assertFalse(isWeekDone(List(7) { null }, done, monday))
    }
}
