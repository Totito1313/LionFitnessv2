package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.PainArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CareTest {

    @Test
    fun `from the front your right side is on the left of the drawing, and from behind it is not`() {
        assertEquals(Care(PainArea.Knee, side = BodySide.Right), careAt(BodyPoint(-0.07f, 0.71f), behind = false))
        assertEquals(Care(PainArea.Knee, side = BodySide.Left), careAt(BodyPoint(-0.07f, 0.71f), behind = true))
        assertEquals(Care(PainArea.Shoulder, side = BodySide.Left), careAt(BodyPoint(0.13f, 0.21f), behind = false))
    }

    @Test
    fun `the trunk has no sides and outside the body there is nothing`() {
        assertEquals(Care(PainArea.LowerBack), careAt(BodyPoint(0.03f, 0.40f), behind = true))
        assertEquals(Care(PainArea.Core), careAt(BodyPoint(-0.02f, 0.36f), behind = false))
        assertNull(careAt(BodyPoint(0.4f, 0.1f), behind = false))
        assertNull(careAt(BodyPoint(0.3f, 0.8f), behind = true))
    }

    @Test
    fun `every area can be touched, and its mark lands where it was touched`() {
        val found = listOf(false, true).flatMap { behind ->
            (-25..25).flatMap { x -> (10..97).mapNotNull { y -> careAt(BodyPoint(x / 100f, y / 100f), behind) } }
        }.map { it.area }.toSet()
        assertEquals(PainArea.entries.toSet(), found)
        PainArea.entries.forEach { area ->
            val care = Care(area, side = BodySide.Right).takeIf { listOf(false, true).any { b -> it.pointOn(b)?.x != 0f && it.pointOn(b) != null } } ?: Care(area)
            val behind = listOf(false, true).single { care.pointOn(it) != null }
            assertEquals(care, careAt(care.pointOn(behind)!!, behind))
        }
    }

    @Test
    fun `it is saved and read back, and what is not understood is nothing`() {
        val care = listOf(Care(PainArea.Knee, CareLevel.Avoid, BodySide.Right), Care(PainArea.LowerBack))
        assertEquals(care, Care.read(Care.write(care)))
        assertNull(Care.write(emptyList()))
        assertEquals(emptyList<Care>(), Care.read("algo raro"))
    }
}
