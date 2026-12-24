package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingTest {

    private val all = Block.entries.filter { it.page == BlockPage.Home && it.placed }

    @Test
    fun `on day one it shows what the next workout lights up`() {
        val pending = pendingBlocks(all, workouts = 0) { false }
        assertEquals(listOf(Block.HomeVolume, Block.HomeRecords, Block.HomeRun, Block.HomeMood, Block.HomeNear, Block.HomeBar), pending.next)
        assertEquals(0, pending.lit)
    }

    @Test
    fun `what is already lit makes room for the next ones`() {
        val lit = setOf(Block.HomeVolume, Block.HomeRecords, Block.HomeRun)
        val pending = pendingBlocks(all, workouts = 1) { it in lit }
        assertTrue(pending.next.none { it in lit })
        assertEquals(6, pending.next.size)
        assertEquals(3, pending.lit)
    }

    @Test
    fun `what the person took away does not come back empty, and there is never half a row`() {
        val pending = pendingBlocks(listOf(Block.HomeVolume, Block.HomeRun, Block.HomeMood), workouts = 0) { false }
        assertEquals(listOf(Block.HomeVolume, Block.HomeRun), pending.next)
    }

    @Test
    fun `after a few workouts nothing empty is announced`() = assertEquals(emptyList<Block>(), pendingBlocks(all, workouts = 8) { false }.next)
}
