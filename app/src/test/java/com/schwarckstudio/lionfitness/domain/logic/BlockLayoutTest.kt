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
                Block.BodyGoal, Block.BodyChange, Block.BodyRest, Block.BodyCoach, Block.BodyWaist, Block.BodyBmi, Block.BodyMuscle, Block.BodyWater, Block.BodyWeight, Block.BodyTape, Block.BodyPerimeters,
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
    fun `each one keeps the size it was given, with or without a pair`() {
        val (small, wide, large) = BlockSize.entries
        val names = listOf(Block.HomeVolume, Block.HomeWeight, Block.HomeMuscles, Block.HomeStreak, Block.HomeRecords)
        fun placed(vararg size: BlockSize) = size.mapIndexed { index, it -> PlacedBlock(names[index], it) }
        assertEquals("the week made small is not swapped for another one", listOf(small, wide), BlockLayout.sizes(placed(small, wide)))
        assertEquals(listOf(small, small, small), BlockLayout.sizes(placed(small, small, small)))
        assertEquals(emptyList<BlockSize>(), BlockLayout.sizes(emptyList()))
        // Its pair has nothing to show yet: then it does fill the gap
        val all = placed(small, small, large)
        assertEquals(listOf(wide, large), BlockLayout.sizes(all.drop(1), all))
    }

    @Test
    fun `a gap is filled by a small one close by, never by one from far away`() {
        val (small, wide, large) = BlockSize.entries
        val names = listOf(Block.HomeVolume, Block.HomeWeight, Block.HomeMuscles, Block.HomeStreak, Block.HomeRecords)
        fun placed(vararg size: BlockSize) = size.mapIndexed { index, it -> PlacedBlock(names[index], it) }
        fun flow(vararg size: BlockSize) = BlockLayout.flow(placed(*size)).map { names.indexOf(it.block) }
        assertEquals(listOf(0, 2, 1, 3), flow(small, large, small, wide))
        assertEquals("too far", listOf(0, 1, 2, 3, 4), flow(small, large, wide, wide, small))
        // What is dragged is moved over what is seen
        val saved = placed(small, large, small, wide)
        val seen = BlockLayout.follow(saved, BlockLayout.flow(saved))
        assertEquals(listOf(Block.HomeVolume, Block.HomeMuscles, Block.HomeWeight, Block.HomeStreak), seen.map { it.block })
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
        assertEquals("what it cannot be is not kept", BlockSize.Wide, BlockLayout.read(BlockPage.Home, "2,HomeStart:large").first { it.block == Block.HomeStart }.size)
    }

    private fun after(blocks: List<PlacedBlock>) = BlockLayout.read(BlockPage.Home, BlockLayout.write(BlockPage.Home, blocks))
    private fun look(blocks: List<PlacedBlock>, block: Block) = blocks.first { it.block == block }.let { it.lookIn(it.size) }

    @Test
    fun `a look is kept, one for each size`() {
        val flame = BlockLayout.restyle(BlockLayout.default(BlockPage.Home), Block.HomeRun, BlockLook.Flame)
        assertEquals(BlockLook.Flame, look(after(flame), Block.HomeRun))
        val time = BlockLayout.add(BlockLayout.default(BlockPage.Home), Block.HomeTime)
        val both = BlockLayout.restyle(BlockLayout.resize(BlockLayout.restyle(time, Block.HomeTime, BlockLook.Each), Block.HomeTime, BlockSize.Large), Block.HomeTime, BlockLook.PerRoutine)
        assertEquals(BlockLook.PerRoutine, look(after(both), Block.HomeTime))
        assertEquals("the small one keeps its own", BlockLook.Each, look(BlockLayout.resize(after(both), Block.HomeTime, BlockSize.Small), Block.HomeTime))
        assertEquals("the wide one, the factory one", BlockLook.Ribbon, look(BlockLayout.resize(after(both), Block.HomeTime, BlockSize.Wide), Block.HomeTime))
    }

    @Test
    fun `going back to the factory look leaves nothing saved`() {
        val home = BlockLayout.default(BlockPage.Home)
        assertEquals(home, BlockLayout.restyle(BlockLayout.restyle(home, Block.HomeRun, BlockLook.Ring), Block.HomeRun, BlockLook.Bar))
        assertEquals("a look from another widget is not put", home, BlockLayout.restyle(home, Block.HomeRun, BlockLook.Seesaw))
        assertEquals("nor read", emptySet<BlockLook>(), BlockLayout.read(BlockPage.Home, "2,HomeRun:Seesaw:Bar:Nothing").first { it.block == Block.HomeRun }.looks)
    }

    @Test
    fun `a look that is not the factory one belongs to a single size`() {
        for (block in Block.entries) {
            val all = BlockSize.entries.map { block.looks(it) }.filter { it.isNotEmpty() }
            val chosen = all.flatMap { it.drop(1) }
            assertEquals(block.name, chosen.toSet().size, chosen.size)
            assertTrue(block.name, chosen.none { look -> all.any { it.first() == look } })
            assertTrue(block.name, BlockSize.entries.all { block.looks(it).size != 1 && (it in block.sizes || block.looks(it).isEmpty()) })
        }
    }
}
