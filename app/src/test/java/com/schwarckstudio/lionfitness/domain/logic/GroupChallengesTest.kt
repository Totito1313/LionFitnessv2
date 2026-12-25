package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.ChallengePerson
import com.schwarckstudio.lionfitness.domain.model.GroupChallenge
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupChallengesTest {
    private fun challenge(metric: String, vararg people: ChallengePerson) = GroupChallenge(
        "c", "Reto", metric, starts = TODAY.minusDays(3).toString(), ends = TODAY.plusDays(3).toString(), joined = true, people = people.size, total = people.sumOf { it.value.toLong() }, top = people.toList()
    )
    private val me = ChallengePerson("m", "Yo", value = 100, place = 2, mine = true)
    private val ana = ChallengePerson("a", "Ana", value = 300, place = 1)

    @Test
    fun `only what was trained inside the challenge counts`() {
        val reports = listOf(
            workoutOn(TODAY.minusDays(4), lifted("bench", 100.0, 10)), workoutOn(TODAY.minusDays(3), lifted("bench", 100.0, 10)),
            workoutOn(TODAY, lifted("bench", 50.0, 10)), workoutOn(TODAY, lifted("squat", 50.0, 10))
        )
        assertEquals("two workouts on one day are one day", 2, challenge("days").reached(reports))
        assertEquals(reports.drop(1).sumOf { it.volumeKg }.toInt(), challenge("kilos").reached(reports))
        assertEquals((reports.drop(1).sumOf { it.seconds } / 60).toInt(), challenge("minutes").reached(reports))
        assertEquals("what this version cannot count is not made up", 0, challenge("steps").reached(reports))
    }

    @Test
    fun `my number moves me and the sum at once`() {
        val now = challenge("kilos", ana, me).withMine(450)
        assertEquals(listOf("Yo" to 1, "Ana" to 2), now.top.map { it.name to it.place })
        assertEquals(750L, now.total)
        assertEquals("Yo", now.leader()!!.name)
    }

    @Test
    fun `with people out of sight nobody is given a place that is not known`() {
        val now = challenge("kilos", ana, me.copy(place = 40)).copy(people = 50).withMine(450)
        assertEquals(40, now.me!!.place)
        assertEquals(450, now.me!!.value)
    }

    @Test
    fun `a challenge without anyone training has no winner`() = assertNull(challenge("days", ana.copy(value = 0), me.copy(value = 0)).leader())

    @Test
    fun `it can still be told for two days after the end`() {
        val one = challenge("days")
        assertEquals(4, one.daysLeft(TODAY))
        assertEquals(1, one.daysLeft(TODAY.plusDays(3)))
        assertEquals(ChallengePhase.Over, one.phase(TODAY.plusDays(4)))
        assertTrue(one.isOpen(TODAY.plusDays(5)))
        assertFalse(one.isOpen(TODAY.plusDays(6)))
        assertEquals(ChallengePhase.Ahead, one.phase(TODAY.minusDays(4)))
    }

    @Test
    fun `how long it lasts counts today`() {
        val friday = LocalDate.of(2026, 12, 25)
        assertEquals(LocalDate.of(2026, 12, 27), ChallengeSpan.Week.end(friday))
        assertEquals(LocalDate.of(2026, 12, 31), ChallengeSpan.Seven.end(friday))
        assertEquals(LocalDate.of(2026, 12, 31), ChallengeSpan.Month.end(friday))
        assertEquals(LocalDate.of(2027, 1, 23), ChallengeSpan.Thirty.end(friday))
    }
}
