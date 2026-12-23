package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RanksTest {
    private val bench = "lf_barbell_bench_press_medium_grip"
    private val curl = "lf_barbell_curl"
    private val squat = "lf_barbell_squat"

    private fun board(vararg reports: WorkoutReport, form: BodyForm = BodyForm.Male, weight: Double? = 80.0) =
        Ranks.boardOf(reports.toList(), form, TODAY) { weight }

    @Test
    fun `every scale goes up and women have their own`() {
        Ranks.standards.forEach { (id, standard) ->
            val steps = BodyForm.entries.map(standard::steps)
            steps.forEach { assertTrue(id, it.size == Rank.entries.size - 1 && it.zipWithNext().all { (one, next) -> next > one }) }
            assertTrue(id, steps[BodyForm.Female.ordinal].last() < steps[BodyForm.Male.ordinal].last())
        }
    }

    @Test
    fun `the rank is the estimated max against body weight`() {
        // Con 80 kg, la vara de León en banca son 144: Plata desde 72 y Oro desde 97,92
        val chest = board(workoutOn(TODAY, lifted(bench, 84.96, 1)))!![Muscle.CHEST]!!

        assertEquals(Rank.Silver, chest.score.rank)
        assertEquals(0.5f, chest.score.progress, 0.001f)
        assertEquals(12.96, chest.lift.toNext!!, 0.001)
        assertEquals("on the very mark it is already the next", Rank.Silver, board(workoutOn(TODAY, lifted(bench, 72.0, 1)))!![Muscle.CHEST]!!.score.rank)
        assertEquals("any set gives a rank", Rank.Iron, board(workoutOn(TODAY, lifted(bench, 20.0, 5)))!![Muscle.CHEST]!!.score.rank)
        assertEquals("the same lift is worth more for a woman", Rank.Diamond, board(workoutOn(TODAY, lifted(bench, 84.96, 1)), form = BodyForm.Female)!![Muscle.CHEST]!!.score.rank)
    }

    @Test
    fun `nothing is above lion`() {
        val lion = board(workoutOn(TODAY, lifted(bench, 200.0, 1)))!![Muscle.CHEST]!!

        assertEquals(RankScore(Rank.Lion, 1f), lion.score)
        assertNull(lion.lift.toNext)
        assertNull(Rank.Lion.next)
        assertEquals(5f, lion.score.position)
    }

    @Test
    fun `a pull-up lifts the whole body`() {
        val lats = board(workoutOn(TODAY, lifted("lf_pullups", 0.0, 10, measure = Measure.BODYWEIGHT)))!![Muscle.LATS]!!

        assertEquals(106.667, lats.lift.max, 0.001)
        assertEquals(Rank.Gold, lats.score.rank)
    }

    @Test
    fun `the best lift of the last six months decides`() {
        val board = board(
            workoutOn(TODAY, lifted(bench, 75.0, 1), lifted("lf_side_lateral_raise", 10.0, 1)),
            workoutOn(TODAY.minusDays(100), lifted("lf_barbell_incline_bench_press_medium_grip", 90.0, 1)),
            workoutOn(TODAY.minusDays(181), lifted(bench, 140.0, 1))
        )!!

        assertEquals("lf_barbell_incline_bench_press_medium_grip", board[Muscle.CHEST]!!.lift.exercise.exerciseId)
        assertEquals(listOf(Muscle.CHEST, Muscle.DELTS), board.muscles.map { it.muscle })
        assertTrue(Muscle.QUADS in board.waiting && Muscle.CHEST !in board.waiting)
        assertTrue("forearms have no scale", Muscle.FOREARMS !in board.waiting)
        assertNull("two muscles are not an average", board.overall)
    }

    @Test
    fun `a rise is told against a month ago`() {
        val old = workoutOn(TODAY.minusDays(40), lifted(bench, 70.0, 1), lifted(curl, 40.0, 1))
        val board = board(workoutOn(TODAY, lifted(bench, 75.0, 1), lifted(curl, 41.0, 1), lifted(squat, 100.0, 1)), old)!!

        assertTrue(board[Muscle.CHEST]!!.hasRisen)
        assertEquals(Rank.Bronze, board[Muscle.CHEST]!!.before)
        assertFalse(board[Muscle.BICEPS]!!.hasRisen)
        assertFalse("a first rank is not a rise", board[Muscle.QUADS]!!.hasRisen)
        assertEquals(board.muscles.map { it.score.position }.average().toFloat(), board.overall!!.position, 0.001f)
    }

    @Test
    fun `without a body weight there is no rank`() {
        assertNull(board(workoutOn(TODAY, lifted(bench, 75.0, 1)), weight = null))
        val weights = measured(BodyMetric.WEIGHT, 60L to 82.0, 10L to 80.0)
        assertEquals(80.0, weights.weightOn(TODAY)!!, 0.0)
        assertEquals(82.0, weights.weightOn(TODAY.minusDays(30))!!, 0.0)
        assertEquals("before the first, the first", 82.0, weights.weightOn(TODAY.minusDays(90))!!, 0.0)
        assertNull(emptyList<BodyMeasurementEntity>().weightOn(TODAY))
    }
}
