package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.MOUTH_X
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.MOUTH_Y
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningTest {
    private val plans = listOf(OpeningPlan.Short, OpeningPlan.Long)

    private fun opening(style: OpeningStyle = OpeningStyle.Daily, fromIcon: Boolean = true, training: Boolean = false, seen: Boolean = true, moves: Boolean = true, wanted: Boolean = true) =
        openingFor(style, wanted, fromIcon, training, seen, moves)

    private fun OpeningPlan.bent(t: Float, x: Float, y: Float, jaw: Boolean = true) = FloatArray(2).also { bend(t, floatArrayOf(x, y), it, jaw) }

    @Test
    fun `the whole one is shown once and the short one every day after`() {
        assertEquals(Opening.Long, opening(seen = false))
        assertEquals(Opening.Short, opening(seen = true))
    }

    @Test
    fun `nothing stands in the way of who came for something`() {
        for (style in OpeningStyle.entries) for (seen in listOf(true, false)) {
            assertEquals(Opening.None, opening(style, fromIcon = false, seen = seen))
            assertEquals(Opening.None, opening(style, training = true, seen = seen))
            assertEquals(Opening.None, opening(style, moves = false, seen = seen))
            assertEquals(Opening.None, opening(style, wanted = false, seen = seen))
        }
    }

    @Test
    fun `the chosen style wins over whether it was seen`() {
        for (seen in listOf(true, false)) {
            assertEquals(Opening.Short, opening(OpeningStyle.Short, seen = seen))
            assertEquals(Opening.Long, opening(OpeningStyle.Long, seen = seen))
        }
    }

    @Test
    fun `it starts exactly as the loading screen left it`() = plans.forEach { plan ->
        assertEquals(0f, plan.grown(0f), 0f)
        assertEquals(1f, plan.size(0f), 0f)
        assertEquals(0f, plan.reach(0f), 0f)
        assertEquals(0f, plan.glare(0f) + plan.fangs(0f) + plan.shake(0f), 0f)
        for ((x, y) in listOf(10f to 10f, 520f to 330f, 100f to 700f, MOUTH_X to MOUTH_Y)) assertArrayEquals(floatArrayOf(x, y), plan.bent(0f, x, y), 0f)
        repeat(plan.waves) { assertTrue(plan.wave(it, 0f) < 0f) }
    }

    @Test
    fun `it ends with everything behind in sight and no wave left`() = plans.forEach { plan ->
        assertEquals(1f, plan.reach(plan.end), 0f)
        assertTrue(plan.wipeTo <= plan.end)
        assertEquals(0f, plan.shake(plan.end), 0f)
    }

    @Test
    fun `the name is said before the roar and what is behind comes after it`() {
        plans.forEach { assertTrue(it.roar < it.wipeFrom) }
        val plan = OpeningPlan.Long
        assertTrue(plan.name!! < plan.roar)
        assertEquals(1f, plan.letter(10, plan.roar), 0.001f)
        assertEquals(0f, plan.drop(plan.roar), 0.001f)
        assertEquals(0f, OpeningPlan.Short.letter(0, 900f), 0f)
    }

    @Test
    fun `only the jaw drops with the roar`() = plans.forEach { plan ->
        val chin = 520f to 360f
        val nose = 520f to 260f
        assertTrue(plan.bent(plan.roar, chin.first, chin.second)[1] > plan.bent(plan.roar, chin.first, chin.second, jaw = false)[1] + 10f)
        assertArrayEquals(plan.bent(plan.roar, nose.first, nose.second, jaw = false), plan.bent(plan.roar, nose.first, nose.second), 0f)
    }

    @Test
    fun `the mane follows the head later`() {
        val plan = OpeningPlan.Short
        // A los 230 ms la cara ya gira y la punta de la melena sigue donde estaba
        assertTrue(plan.bent(230f, 470f, 250f)[1] != 250f)
        assertArrayEquals(floatArrayOf(100f, 700f), plan.bent(230f, 100f, 700f), 0f)
    }
}
