package com.schwarckstudio.lionfitness.domain.logic

import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengesTest {
    private val month = YearMonth.from(TODAY)
    private fun badge(kind: BadgeKind, reports: List<com.schwarckstudio.lionfitness.domain.model.WorkoutReport>) = badgesOf(reports).first { it.kind == kind }

    @Test
    fun `a badge remembers the day of each level and what the next one asks`() {
        val badge = badge(BadgeKind.Workouts, (0L..11L).map { workoutOn(TODAY.minusDays(it), lifted("press", 60.0, 10)) })
        assertEquals(12 to 2, badge.value to badge.level)
        assertEquals(listOf(TODAY.minusDays(11), TODAY.minusDays(2)), badge.earned)
        assertEquals(25, badge.next)
        assertEquals(2 / 15f, badge.progress, 0.001f)
    }

    @Test
    fun `the longest streak counts even if it was broken`() {
        val weeks = listOf(1L, 6L, 7L, 8L, 9L, 10L)
        val badge = badge(BadgeKind.Streak, weeks.map { workoutOn(TODAY.minusWeeks(it), lifted("press", 60.0, 10)) })
        assertEquals(5 to 2, badge.value to badge.level)
    }

    @Test
    fun `without workouts nothing is earned`() {
        assertTrue(badgesOf(emptyList()).all { it.level == 0 && it.value == 0 && it.progress == 0f })
        assertTrue(pastChallenges(emptyList(), TODAY).isEmpty())
    }

    @Test
    fun `only the workout that reaches the level gives the badge`() {
        val reports = (0L..9L).map { workoutOn(TODAY.minusDays(it), lifted("press", 10.0, 1)) }
        assertEquals(listOf(BadgeKind.Workouts), badgesFrom(reports, reports.first().id).map { it.kind })
        assertTrue(badgesFrom(reports, "otro").isEmpty())
    }

    @Test
    fun `the goal of a month comes from the months before and does not move`() {
        val before = (1L..3L).flatMap { back -> (1..6).map { workoutOn(month.minusMonths(back).atDay(it * 3), lifted("press", 100.0, 10, record = true)) } }
        val now = listOf(workoutOn(month.atDay(2), lifted("press", 100.0, 10)))
        val challenges = challengesOf(before + now, month).associateBy { it.kind }
        assertEquals(1 to 7, challenges.getValue(ChallengeKind.Days).let { it.value to it.goal })
        // 6 días de 3.000 kg son 18.000; un poco más, redondeado
        assertEquals(3000 to 19000, challenges.getValue(ChallengeKind.Kilos).let { it.value to it.goal })
        assertEquals(0 to 6, challenges.getValue(ChallengeKind.Records).let { it.value to it.goal })
        assertEquals(challengesOf(before, month).map { it.goal }, challengesOf(before + now, month).map { it.goal })
        assertFalse(challenges.values.any { it.isDone })
    }

    @Test
    fun `the first month asks for little and compares with nothing`() {
        val first = challengesOf(listOf(workoutOn(month.atDay(1), lifted("press", 50.0, 10))), month)
        assertEquals(listOf(ChallengeKind.Days, ChallengeKind.WholeBody), first.map { it.kind })
        assertNull(badgesOf(List(500) { workoutOn(TODAY.minusDays(it.toLong()), lifted("press", 50.0, 10)) }).first { it.kind == BadgeKind.Workouts }.next)
    }
}
