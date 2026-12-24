package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetFactsTest {
    /** A Thursday. */
    private val today = LocalDate.of(2026, 12, 24)

    private fun at(day: LocalDate, time: String, vararg lifts: ExerciseReport, routine: String? = null, minutes: Int = 60): WorkoutReport = workoutOn(day, *lifts).let {
        it.copy(session = it.session.copy(routineId = routine, startTime = day.atTime(LocalTime.parse(time)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), durationSeconds = minutes * 60L))
    }

    private fun rated(rpe: Float, sets: Int) = lifted("a", 50.0, 5, sets).let { one -> one.copy(sets = one.sets.map { it.copy(rpe = rpe) }) }

    @Test
    fun `this week is compared with the last one up to the same day`() {
        val versus = versusOf(
            listOf(
                workoutOn(today.minusDays(1), lifted("a", 100.0, 10, 1)), workoutOn(today.minusDays(3), lifted("a", 50.0, 10, 1)),
                workoutOn(today.minusDays(6), lifted("a", 300.0, 10, 1)), workoutOn(today.minusDays(9), lifted("a", 80.0, 10, 1)), workoutOn(today.minusDays(20), lifted("a", 900.0, 10, 1))
            ), today
        )
        assertEquals("Monday to Thursday", listOf(500.0, 500.0, 1500.0, 1500.0), versus.now)
        assertEquals("Friday of last week does not count yet", 700.0, versus.ahead, 0.0)
        assertEquals(3800.0, versus.lastTotal, 0.0)
        assertEquals(9000.0, versus.best, 0.0)
        assertEquals(0.0, versusOf(emptyList(), today).ahead, 0.0)
    }

    @Test
    fun `the streak before is the best of those that ended`() {
        fun weeksAgo(vararg weeks: Long) = weeks.map { today.minusWeeks(it) }.toSet()
        assertEquals(3, streakBefore(weeksAgo(0, 1, 2, 3, 5, 6, 7, 9), today))
        assertEquals("not trained yet this week", 2, streakBefore(weeksAgo(1, 2, 3, 5, 6), today))
        assertEquals("the first one", 0, streakBefore(weeksAgo(0, 1), today))
        assertEquals("none now", 2, streakBefore(weeksAgo(4, 5), today))
        assertEquals(0, streakBefore(emptySet(), today))
    }

    @Test
    fun `sets are counted by the reps left in them`() {
        val facts = workoutFactsOf(listOf(workoutOn(today, rated(10f, 1), rated(9f, 2), rated(7f, 3), rated(5f, 4)), workoutOn(today.minusDays(40), rated(10f, 9))), today)
        assertEquals(listOf(1, 2, 0, 3, 4), facts.reserve)
        assertEquals("weeks with nothing rated are left out", 1, facts.effortWeeks.size)
        assertEquals(listOf(1, 5, 4), facts.effortWeeks.last().let { listOf(it.limit, it.good, it.easy) })
    }

    @Test
    fun `the month adds up day by day against the whole one before`() {
        val race = monthRace(listOf(workoutOn(LocalDate.of(2026, 12, 3), lifted("a", 100.0, 10, 1)), workoutOn(LocalDate.of(2026, 11, 28), lifted("a", 500.0, 10, 1)), workoutOn(LocalDate.of(2026, 11, 5), lifted("a", 40.0, 10, 1, record = true))), today)
        assertEquals(24, race.now.size)
        assertEquals(30, race.before.size)
        assertEquals("the 28th has not come", 600.0, race.ahead, 0.0)
        assertEquals(0 to 1, race.records to race.recordsBefore)
        assertEquals("31 against a month of 30", -5000.0, monthRace(listOf(workoutOn(LocalDate.of(2026, 11, 28), lifted("a", 500.0, 10, 1))), LocalDate.of(2026, 12, 31)).ahead, 0.0)
    }

    @Test
    fun `only what was already lifted three months ago has a then and now`() {
        val lifts = thenAndNow(
            listOf(
                workoutOn(today.minusDays(2), lifted("up", 72.5, 8), lifted("new", 40.0, 8), lifted("down", 50.0, 8)), workoutOn(today.minusDays(85), lifted("up", 62.5, 8), lifted("down", 60.0, 8)),
                workoutOn(today.minusDays(170), lifted("up", 40.0, 8))
            ), today
        )
        assertEquals(listOf(Triple("up", 62.5, 72.5)), lifts.map { Triple(it.exercise.exerciseId, it.before, it.now) })
    }

    @Test
    fun `the next round number comes with a date only if it is going up`() {
        fun round(vararg done: Pair<Long, Double>) = roundNumbers(done.map { (ago, kilos) -> workoutOn(today.minusDays(ago), lifted("squat", kilos, 5)) }, setOf("squat"), today).single()
        val rising = round(1L to 85.0, 31L to 80.0, 61L to 75.0)
        assertEquals(100.0 to 15.0, rising.goal to rising.missing)
        assertEquals(listOf(40.0, 60.0, 80.0), rising.passed)
        assertEquals("ten kilos in sixty days, fifteen left", today.plusDays(90), rising.around)
        assertNull("the same for months", round(1L to 85.0, 61L to 85.0).around)
        assertNull("a week says nothing", round(1L to 85.0, 8L to 80.0).around)
        assertEquals("on the number itself, the next one", 120.0, round(1L to 100.0).goal, 0.0)
        assertEquals("light lifts go ten by ten", 40.0, round(1L to 32.5).goal, 0.0)
        assertTrue("only with a barbell", roundNumbers(listOf(workoutOn(today, lifted("machine", 85.0, 5))), setOf("squat"), today).isEmpty())
    }

    @Test
    fun `the usual hour is not moved by an odd one, and mornings are compared routine by routine`() {
        fun week(ago: Long, time: String, kilos: Double, routine: String) = at(today.minusWeeks(ago), time, lifted("a", kilos, 10, 1), routine = routine)
        val hours = hoursOf(listOf(week(0, "19:12", 110.0, "push"), week(1, "19:05", 110.0, "push"), week(2, "19:20", 110.0, "push"), week(3, "08:00", 100.0, "push"), week(4, "08:00", 100.0, "push"), week(5, "08:00", 100.0, "push"), week(6, "23:50", 110.0, "push")), today)!!
        assertEquals("the one in the middle", 19 * 60 + 5, hours.usual)
        assertEquals(3, hours.starts[3 to 19])
        assertEquals(BetterTime(isLate = true, percent = 10), hours.better)
        assertNull("too few to say", hoursOf(listOf(week(0, "19:00", 1.0, "a")), today))
        assertNull("a heavier routine in the evening is not a better evening", hoursOf((0L..2L).map { week(it, "19:00", 200.0, "legs") } + (3L..5L).map { week(it, "08:00", 50.0, "arms") }, today)!!.better)
    }

    @Test
    fun `a routine lasts what it usually lasts, and free workouts are no routine`() {
        val paces = pacesOf(listOf(at(today, "19:00", lifted("a", 1.0, 1, 10), routine = "push", minutes = 50), at(today.minusDays(7), "19:00", lifted("a", 1.0, 1, 20), routine = "push", minutes = 70), at(today, "10:00", lifted("a", 1.0, 1, 5))), today)
        assertEquals(listOf(60 to 240), paces.map { it.minutes to it.secondsPerSet })
        assertEquals("the week that is not over does not count", 70, usualWeek(listOf(at(today, "19:00", minutes = 10), at(today.minusDays(7), "19:00", minutes = 70)), today))
    }

    @Test
    fun `measures say how much they changed in half a year`() {
        fun on(metric: BodyMetric, vararg values: Pair<Long, Double>) = metric to values.map { (ago, value) -> BodyMeasurementEntity(metric, today.minusDays(ago).toEpochDay(), value) }
        val tape = tapeChanges(mapOf(on(BodyMetric.WAIST, 300L to 95.0, 150L to 85.5, 1L to 82.0), on(BodyMetric.ARM, 160L to 36.0, 2L to 38.0), on(BodyMetric.CHEST, 3L to 106.0), on(BodyMetric.THIGH, 90L to 60.0, 2L to 58.0)), today)
        assertEquals(mapOf(BodyMetric.WAIST to -3.5, BodyMetric.ARM to 2.0, BodyMetric.THIGH to -2.0), tape.associate { it.metric to it.change })
        assertTrue(tape.first { it.metric == BodyMetric.WAIST }.isGood)
        assertFalse(tape.first { it.metric == BodyMetric.THIGH }.isGood)
        assertEquals("what went the wrong way, last", BodyMetric.THIGH, tape.last().metric)
    }

    @Test
    fun `how it feels is told by routine only when done more than once`() {
        val done = listOf(at(today, "19:00", routine = "pull"), at(today.minusDays(3), "19:00", routine = "pull"), at(today.minusDays(4), "19:00", routine = "legs"), at(today.minusDays(5), "19:00", routine = "push"))
        fun felt(index: Int, level: Int, note: String? = null) = JournalEntryEntity("$index", today.toEpochDay() - index, 0, sessionId = done[index].id, feeling = level, note = note)
        val moods = moodsOf(done, listOf(felt(0, 5, " Bien "), felt(1, 4), felt(2, 2)))
        assertEquals("oldest first", listOf(2, 4, 5), moods.last.map { it.level })
        assertEquals(listOf(4.5), moods.byRoutine.map { it.average })
        assertEquals("Bien", moods.note)
        assertEquals(Moods(), moodsOf(done, emptyList()))
    }
}
