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
        val mine = BlockLayout.resize(BlockLayout.move(BlockLayout.remove(body, Block.BodyWater), Block.BodyPerimeters, Block.BodyWeight), Block.BodyMuscle, BlockSize.Wide)
        assertEquals(mine, BlockLayout.read(BlockPage.Body, BlockLayout.write(BlockPage.Body, mine)))
        assertEquals(emptyList<PlacedBlock>(), BlockLayout.read(BlockPage.Body, BlockLayout.write(BlockPage.Body, emptyList())))
    }

    @Test
    fun `what is unknown, repeated or from another page is left out`() {
        assertEquals(
            listOf(PlacedBlock(Block.BodyBmi), PlacedBlock(Block.BodyWeight)),
            BlockLayout.read(BlockPage.Body, "2,BodyBmi,Gone,BodyWeight:half,BodyBmi,ProgressRecords," + (Block.entries - Block.BodyBmi - Block.BodyWeight).joinToString(",") { "-${it.name}" })
        )
    }

    @Test
    fun `what a new version brings also reaches who had ordered the page`() {
        val old = BlockLayout.read(BlockPage.Muscles, "MusclesGoals,MusclesWeek,MusclesMap").map { it.block }
        assertEquals("behind the one it has in front from the factory", listOf(Block.MusclesGoals, Block.MusclesWeek, Block.MusclesShare, Block.MusclesCoach, Block.MusclesCompare, Block.MusclesMap), old)
        val without = BlockLayout.write(BlockPage.Muscles, BlockLayout.remove(BlockLayout.default(BlockPage.Muscles), Block.MusclesCompare))
        assertEquals("what was taken away does not come back", false, BlockLayout.read(BlockPage.Muscles, without).any { it.block == Block.MusclesCompare })
        assertEquals("nor to an empty page from before", emptyList<PlacedBlock>(), BlockLayout.read(BlockPage.Muscles, ""))
    }

    @Test
    fun `a block takes the place of another even with hidden ones between`() {
        val moved = BlockLayout.move(body, Block.BodyWeight, Block.BodyWater).map { it.block }
        assertEquals(
            listOf(
                Block.BodyGoal, Block.BodyChange, Block.BodyCoach, Block.BodyWaist, Block.BodyBmi, Block.BodyMuscle, Block.BodyWater, Block.BodyWeight, Block.BodyTape, Block.BodyPerimeters,
                Block.BodySides, Block.BodyRatios, Block.BodyPhotos
            ), moved
        )
        assertEquals(body, BlockLayout.move(body, Block.BodyWeight, Block.ProgressRecords))
    }

    @Test
    fun `adding and removing keep one of each`() {
        val without = BlockLayout.remove(body, Block.BodyMuscle)
        assertEquals("the fat waits outside from the factory", listOf(Block.BodyFat, Block.BodyMuscle), BlockLayout.missing(BlockPage.Body, without))
        assertEquals(Block.BodyMuscle, BlockLayout.add(without, Block.BodyMuscle).last().block)
        assertEquals(body, BlockLayout.add(body, Block.BodyMuscle))
    }

    @Test
    fun `only what fits in half a row can be half`() {
        assertEquals(body, BlockLayout.resize(body, Block.BodyWeight, BlockSize.Small))
    }

    @Test
    fun `a small one without a pair takes the whole row`() {
        val (small, wide, large) = BlockSize.entries
        fun sizes(vararg size: BlockSize) = BlockLayout.sizes(size.map { PlacedBlock(Block.HomeVolume, it) })
        assertEquals(listOf(small, small), sizes(small, small))
        assertEquals(listOf(small, small, wide), sizes(small, small, small))
        assertEquals(listOf(wide, large, small, small), sizes(small, large, small, small))
        assertEquals(emptyList<BlockSize>(), sizes())
    }

    @Test
    fun `every size comes back and so does what was saved with halves`() {
        val home = BlockLayout.default(BlockPage.Home)
        BlockSize.entries.forEach { size ->
            val mine = BlockLayout.resize(home, Block.HomeWeight, size)
            assertEquals(size, BlockLayout.read(BlockPage.Home, BlockLayout.write(BlockPage.Home, mine)).first { it.block == Block.HomeWeight }.size)
        }
        val old = BlockLayout.read(BlockPage.Home, "2,HomeVolume:whole,HomeWeight,HomeMuscles:half").associate { it.block to it.size }
        assertEquals(listOf(BlockSize.Wide, BlockSize.Small, BlockSize.Small), listOf(Block.HomeVolume, Block.HomeWeight, Block.HomeMuscles).map(old::get))
        assertEquals("what it cannot be is not kept", BlockSize.Wide, BlockLayout.read(BlockPage.Home, "2,HomeRecent:large").first { it.block == Block.HomeRecent }.size)
    }
}
