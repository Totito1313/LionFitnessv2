package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.model.Gym
import com.schwarckstudio.lionfitness.domain.model.GymPost
import com.schwarckstudio.lionfitness.domain.model.GymShare
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MembershipState
import com.schwarckstudio.lionfitness.domain.model.MyGym
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GymRulesTest {
    private val today = LocalDate.of(2026, 12, 24)
    private val now = Instant.parse("2026-12-24T15:00:00Z")
    private fun member(ends: String?, paused: Boolean = false) = Membership("m", "Ana", "Mensual", expiresOn = ends, paused = paused)
    private fun gym(membership: Membership? = null, vararg posts: GymPost) = MyGym(Gym("g", "Hierro"), membership = membership, posts = posts.toList())
    private fun post(id: String, kind: String, created: String, starts: String? = null, ends: String? = null) = GymPost(id, kind = kind, title = id, createdAt = created, startsAt = starts, endsAt = ends)
    private fun keys(gym: MyGym, told: Set<String> = emptySet(), muted: Set<String> = emptySet(), on: LocalDate = today) = gymAlerts(listOf(gym), told, muted, now, on).map { it.key }

    @Test
    fun `the last day still counts`() {
        assertEquals(
            listOf(MembershipState.Active, MembershipState.EndsSoon, MembershipState.EndsSoon, MembershipState.Ended, MembershipState.Active, MembershipState.Paused),
            listOf(member("2027-01-20"), member("2026-12-31"), member("2026-12-24"), member("2026-12-23"), member(null), member("2026-12-01", paused = true)).map { it.state(today) }
        )
        assertEquals(listOf(0, 7, null), listOf(member("2026-12-24"), member("2026-12-31"), member(null)).map { it.daysLeft(today) })
    }

    @Test
    fun `an ending membership is told a week before, three days before and on the last day, once each`() {
        val gym = gym(member("2026-12-31"))
        val told = mutableSetOf<String>()
        val rung = (0L..9L).mapNotNull { day -> keys(gym, told, on = today.plusDays(day)).singleOrNull()?.also { told += it }?.let { day } }
        assertEquals("on the 24th, the 28th, the 31st and once it is over", listOf(0L, 4L, 7L, 8L), rung)
        assertEquals("renewed starts again", 1, keys(gym(member("2027-01-31")), told, on = LocalDate.of(2027, 1, 25)).size)
        assertTrue(keys(gym(member("2026-12-25", paused = true))).isEmpty())
        assertTrue(keys(gym(member(null))).isEmpty())
    }

    @Test
    fun `only fresh notices ring and muting leaves the membership`() {
        val gym = gym(member("2026-12-25"), post("new", "notice", "2026-12-24T10:00:00Z"), post("old", "notice", "2026-12-01T10:00:00Z"), post("read", "news", "2026-12-24T10:00:00Z"))
        assertEquals(listOf("ending m 2026-12-25 3", "post new"), keys(gym))
        assertEquals(listOf("ending m 2026-12-25 3"), keys(gym, muted = setOf("g")))
        assertTrue(keys(gym, told = keys(gym).toSet()).isEmpty())
    }

    @Test
    fun `events are the ones still to come, the closest first`() {
        val gym = gym(
            null, post("later", "event", "2026-12-01T00:00:00Z", "2027-01-05T18:00:00+00:00"), post("on now", "event", "2026-12-01T00:00:00Z", "2026-12-24T14:00:00Z", "2026-12-24T16:00:00Z"),
            post("over", "event", "2026-12-01T00:00:00Z", "2026-12-23T14:00:00Z"), post("news", "news", "2026-12-02T00:00:00Z")
        )
        assertEquals(listOf("on now", "later"), gym.events(now).map { it.id })
        assertEquals(listOf("news"), gym.news.map { it.id })
    }

    @Test
    fun `what is not shared does not travel`() {
        val reports = listOf(workoutOn(today, lifted("Press", 60.0, 8, record = true)), workoutOn(today.minusDays(9), lifted("Press", 50.0, 8)))
        val days = gymSummary(reports, GymShare(days = true), today)
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 1, 1), days.days)
        assertEquals("2026-12-24", days.lastDay)
        assertNull(days.volume)
        assertNull(days.records)
        val all = gymSummary(reports, GymShare(true, true, true), today)
        assertEquals(1440, all.volume!!.last())
        assertEquals(listOf(60.0), all.records!!.map { it.kilos })
        assertNull(gymSummary(reports, GymShare(days = false, records = true), today).lastDay)
    }

    @Test
    fun `a code is easy to say`() = assertEquals("ABCDE-FGHJK", spokenCode("ABCDEFGHJK"))
}
