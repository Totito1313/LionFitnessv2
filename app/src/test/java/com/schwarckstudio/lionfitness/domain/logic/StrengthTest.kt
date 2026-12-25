package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Measure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StrengthTest {
    private val from = TODAY.minusWeeks(5)

    private fun points(vararg values: Pair<Long, Double>) = values.map { (daysAgo, max) -> StrengthPoint(TODAY.minusDays(daysAgo), max) }
    private fun lift(vararg values: Pair<Long, Double>) = liftOf(lifted("press", 60.0, 5), points(*values), from, TODAY)

    @Test
    fun `the estimate leaves warm-ups out and never grows past fifteen reps`() {
        assertEquals(100.0, lifted("press", 100.0, 1, warmup = 140.0).estimatedMax()!!, 0.001)
        assertEquals(120.0, lifted("press", 90.0, 10).estimatedMax()!!, 0.001)
        assertEquals(lifted("press", 40.0, 15).estimatedMax()!!, lifted("press", 40.0, 30).estimatedMax()!!, 0.001)
        assertNull("no load says nothing", lifted("plancha", 0.0, 12).estimatedMax())
        assertNull("nor does holding still", lifted("plancha", 20.0, 0).estimatedMax())
        assertEquals("with the body on top", 80.0, lifted("dominadas", 0.0, 1).estimatedMax(80.0)!!, 0.001)
    }

    @Test
    fun `a lift is compared with how it came into the period`() {
        val lift = lift(60L to 80.0, 50L to 84.0, 40L to 82.0, 20L to 85.0, 10L to 88.2, 2L to 86.0)!!

        assertEquals("from the best of the last three", 5.0, lift.change!!, 0.001)
        assertEquals(88.2, lift.now, 0.001)
        assertEquals(LiftState.Rising, lift.state)
        assertEquals("the line starts where it came from", listOf(82.0, 85.0, 88.2, 86.0), lift.points.map { it.max })
    }

    @Test
    fun `starting inside the period compares with the first time`() {
        assertEquals(10.0, lift(20L to 50.0, 3L to 55.0)!!.change!!, 0.001)
        val once = lift(3L to 55.0)!!
        assertNull(once.change)
        assertEquals(LiftState.New, once.state)
        assertNull("not done in the period", lift(60L to 80.0))
    }

    @Test
    fun `a lift stalls when it keeps being done and does not improve`() {
        val stalled = lift(45L to 100.0, 33L to 99.0, 20L to 100.0, 6L to 99.5)!!
        assertEquals(LiftState.Stalled, stalled.state)
        assertEquals(6, stalled.weeksSinceBest)
        assertEquals("twice since then is too soon to say", LiftState.Steady, lift(45L to 100.0, 20L to 100.0, 6L to 99.5)!!.state)
        assertEquals(LiftState.Falling, lift(45L to 100.0, 33L to 95.0, 20L to 95.0, 6L to 95.0)!!.state)
    }

    @Test
    fun `the lifts that give a rank go first and those without weight are not there`() {
        fun day(ago: Long) = TODAY.minusDays(ago)
        val reports = listOf(
            workoutOn(day(1), lifted("mío", 20.0, 10), lifted("lf_barbell_squat", 100.0, 5), lifted("lf_pullups", 0.0, 8, measure = Measure.BODYWEIGHT)),
            workoutOn(day(8), lifted("mío", 20.0, 10), lifted("lf_barbell_squat", 95.0, 5), lifted("lf_barbell_curl", 30.0, 8)),
            workoutOn(day(15), lifted("mío", 20.0, 10))
        )
        val lifts = liftsOf(reports, from, TODAY)

        assertEquals(listOf("lf_barbell_squat", "lf_barbell_curl", "mío"), lifts.map { it.exercise.exerciseId })
        assertEquals("only what can be compared", (5.263 + 0.0) / 2, lifts.strengthChange()!!, 0.001)
        assertNull(emptyList<Lift>().strengthChange())
        assertTrue(liftsOf(reports, LocalDate.of(2027, 1, 1), TODAY).isEmpty())
    }

    @Test
    fun `lifting oneself is told in reps and compared by strength`() {
        val pullUp = LoadRule(body = 1f)
        fun day(ago: Long, extra: Double, reps: Int, body: Double? = 80.0) = workoutOn(TODAY.minusDays(ago), lifted("dominadas", extra, reps, measure = Measure.BODYWEIGHT).copy(load = pullUp, bodyKg = body))
        val lift = liftsOf(listOf(day(20, 0.0, 6), day(2, 0.0, 9)), from, TODAY).single()

        assertEquals(9, lift.reps)
        assertEquals("1.3 times oneself after 1.2", 8.333, lift.change!!, 0.001)
        // (80 + 20) kg a cinco son 1,458 veces uno mismo: casi catorce sin lastre
        assertEquals(14, liftsOf(listOf(day(2, 20.0, 5)), from, TODAY).single().reps)
        assertEquals("without a weight only the reps count", 5, liftsOf(listOf(day(2, 20.0, 5, body = null)), from, TODAY).single().reps)
        assertEquals("nothing is told of what does not lift", emptyList<Lift>(), liftsOf(listOf(workoutOn(TODAY, lifted("crunch", 0.0, 20, measure = Measure.BODYWEIGHT))), from, TODAY))
    }

    @Test
    fun `with a machine that helps less help is more strength`() {
        val assisted = LoadRule(body = 1f, isHelp = true)
        fun done(help: Double) = lifted("asistidas", help, 8, measure = Measure.BODYWEIGHT).copy(load = assisted, bodyKg = 80.0)
        val lift = liftsOf(listOf(workoutOn(TODAY.minusDays(9), done(40.0)), workoutOn(TODAY, done(30.0))), from, TODAY).single()

        assertEquals("fifty kilos of oneself", 50 * (1 + 8 / 30.0), lift.now, 0.001)
        assertEquals(LiftState.Rising, lift.state)
        assertNull(lift.reps)
        val twoSets = done(40.0).let { it.copy(sets = listOf(it.sets[0], it.sets[1].copy(weight = 25.0))) }
        assertEquals("the best is the one with the least help", 25.0, twoSets.best!!.weight, 0.0)
    }
}
