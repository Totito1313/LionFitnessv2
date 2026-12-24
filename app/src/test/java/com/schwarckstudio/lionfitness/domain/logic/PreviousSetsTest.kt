package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import org.junit.Assert.assertEquals
import org.junit.Test

class PreviousSetsTest {
    private fun done(number: Int, kilos: Double, type: SetType = SetType.NORMAL) = WorkoutSetEntity(sessionId = "s", exerciseId = "bench", setNumber = number, type = type, weight = kilos, reps = 8)

    private val last = listOf(done(3, 65.0), done(1, 32.5, SetType.WARMUP), done(2, 50.0, SetType.WARMUP), done(4, 65.0), done(5, 62.5, SetType.DROP_SET))

    @Test
    fun `without warming up today the first set is compared with the first real one`() {
        assertEquals(listOf(65.0, 65.0, 62.5, null), previousFor(List(4) { SetType.NORMAL }, last).map { it?.weight })
    }

    @Test
    fun `a warm-up is compared with a warm-up`() {
        assertEquals(listOf(32.5, 65.0, 65.0), previousFor(listOf(SetType.WARMUP, SetType.NORMAL, SetType.NORMAL), last).map { it?.weight })
        assertEquals(listOf(null, null), previousFor(listOf(SetType.WARMUP, SetType.NORMAL), emptyList()).map { it?.weight })
    }
}
