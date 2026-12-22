package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockLayoutTest {
    private val body = BlockLayout.default(BlockPage.Body)

    @Test
    fun `what comes from the factory is not saved`() {
        BlockPage.entries.forEach { page ->
            assertNull(BlockLayout.write(page, BlockLayout.default(page)))
            assertEquals(BlockLayout.default(page), BlockLayout.read(page, null))
            assertTrue(BlockLayout.default(page).all { it.block.page == page })
        }
    }

    @Test
    fun `an arrangement comes back as it was`() {
        val mine = BlockLayout.resize(BlockLayout.move(BlockLayout.remove(body, Block.BodyWater), Block.BodyPerimeters, Block.BodyWeight), Block.BodyFat, false)
        assertEquals(mine, BlockLayout.read(BlockPage.Body, BlockLayout.write(BlockPage.Body, mine)))
        assertEquals(emptyList<PlacedBlock>(), BlockLayout.read(BlockPage.Body, BlockLayout.write(BlockPage.Body, emptyList())))
    }

    @Test
    fun `what is unknown, repeated or from another page is left out`() {
        assertEquals(
            listOf(PlacedBlock(Block.BodyBmi), PlacedBlock(Block.BodyWeight)),
            BlockLayout.read(BlockPage.Body, "BodyBmi,Gone,BodyWeight:half,BodyBmi,ProgressRecords")
        )
    }

    @Test
    fun `a block takes the place of another even with hidden ones between`() {
        val moved = BlockLayout.move(body, Block.BodyWeight, Block.BodyWater).map { it.block }
        assertEquals(listOf(Block.BodyFat, Block.BodyMuscle, Block.BodyWater, Block.BodyWeight, Block.BodyBmi, Block.BodyPerimeters), moved)
        assertEquals(body, BlockLayout.move(body, Block.BodyWeight, Block.ProgressRecords))
    }

    @Test
    fun `adding and removing keep one of each`() {
        val without = BlockLayout.remove(body, Block.BodyFat)
        assertEquals(listOf(Block.BodyFat), BlockLayout.missing(BlockPage.Body, without))
        assertEquals(Block.BodyFat, BlockLayout.add(without, Block.BodyFat).last().block)
        assertEquals(body, BlockLayout.add(body, Block.BodyFat))
    }

    @Test
    fun `only what fits in half a row can be half`() {
        assertEquals(body, BlockLayout.resize(body, Block.BodyWeight, true))
    }

    @Test
    fun `a half without a pair takes the whole row`() {
        fun halves(vararg half: Boolean) = BlockLayout.halves(half.map { PlacedBlock(Block.BodyFat, it) })
        assertEquals(listOf(true, true), halves(true, true))
        assertEquals(listOf(true, true, false), halves(true, true, true))
        assertEquals(listOf(false, false, true, true), halves(true, false, true, true))
        assertEquals(emptyList<Boolean>(), halves())
    }
}
