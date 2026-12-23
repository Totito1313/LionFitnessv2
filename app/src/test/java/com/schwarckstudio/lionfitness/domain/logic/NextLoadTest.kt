package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextLoadTest {
    private fun day(daysAgo: Long, kilos: Double, vararg reps: Int, rpe: Float? = null) =
        LoadDay(TODAY.minusDays(daysAgo), reps.map { WorkoutSetEntity(sessionId = "s$daysAgo", exerciseId = "press", setNumber = 1, type = SetType.NORMAL, weight = kilos, reps = it, rpe = rpe) })

    @Test
    fun `all the reps done asks for more weight and fewer reps`() {
        val next = nextLoad(listOf(day(4, 80.0, 12, 12, 12)), 8..12, 2.5, TODAY)!!
        assertEquals(LoadReason.Up, next.reason)
        assertEquals(82.5, next.kilos, 0.0)
        assertEquals(8, next.reps)
    }

    @Test
    fun `a set short keeps the weight and asks for one more rep`() {
        val next = nextLoad(listOf(day(4, 80.0, 12, 10, 9)), 8..12, 2.5, TODAY)!!
        assertEquals(LoadReason.Reps to 80.0, next.reason to next.kilos)
        assertEquals(10, next.reps)
    }

    @Test
    fun `an easy day goes up and a brutal one does not`() {
        assertEquals(LoadReason.Up, nextLoad(listOf(day(4, 80.0, 10, 10, 9, rpe = 6.5f)), 8..12, 2.5, TODAY)!!.reason)
        assertEquals(LoadReason.Reps, nextLoad(listOf(day(4, 80.0, 12, 12, 12, rpe = 10f)), 8..12, 2.5, TODAY)!!.reason)
    }

    @Test
    fun `short twice in a row goes down and once does not`() {
        val bad = day(4, 80.0, 6, 5, 5)
        assertEquals(LoadReason.Reps, nextLoad(listOf(bad), 8..12, 2.5, TODAY)!!.reason)
        val next = nextLoad(listOf(day(8, 80.0, 7, 6, 5), bad), 8..12, 2.5, TODAY)!!
        assertEquals(LoadReason.Down to 72.5, next.reason to next.kilos)
    }

    @Test
    fun `short twice but getting better keeps the weight`() {
        val load = nextLoad(listOf(day(14, 72.5, 7, 6, 5), day(7, 72.5, 8, 7, 6)), 8..10, 2.5, TODAY)!!
        assertEquals(LoadReason.Reps to 72.5, load.reason to load.kilos)
    }

    @Test
    fun `after weeks away it comes back lighter`() {
        val next = nextLoad(listOf(day(30, 100.0, 5, 5, 5)), null, 2.5, TODAY)!!
        assertEquals(LoadReason.Back to 90.0, next.reason to next.kilos)
        assertEquals(30, next.daysAway)
    }

    @Test
    fun `warm up and other weights do not count and nothing gives nothing`() {
        val warm = WorkoutSetEntity(sessionId = "s", exerciseId = "press", setNumber = 1, type = SetType.WARMUP, weight = 40.0, reps = 20)
        val real = day(3, 80.0, 8, 8, 8)
        assertEquals(80.0, nextLoad(listOf(LoadDay(real.day, List(5) { warm } + real.sets)), 8..8, 2.5, TODAY)!!.lastKilos, 0.0)
        assertNull(nextLoad(listOf(LoadDay(TODAY, listOf(warm))), null, 2.5, TODAY))
        assertNull(nextLoad(emptyList(), null, 2.5, TODAY))
    }

    @Test
    fun `the step follows the equipment and never goes below what there is`() {
        assertEquals(2.5, loadStep("barbell", listOf(20.0, 1.25)), 0.0)
        assertEquals(5.0, loadStep("Barbell", listOf(20.0, 2.5)), 0.0)
        assertEquals(2.0, loadStep("dumbbell", listOf(1.25)), 0.0)
        assertEquals(12.0, nextLoad(listOf(day(2, 10.0, 12, 12)), 8..12, 2.0, TODAY)!!.kilos, 0.0)
        assertEquals(2.0, nextLoad(listOf(day(40, 2.0, 12, 12)), 8..12, 2.0, TODAY)!!.kilos, 0.0)
    }
}
