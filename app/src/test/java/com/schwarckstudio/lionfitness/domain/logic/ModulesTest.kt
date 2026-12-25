package com.schwarckstudio.lionfitness.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModulesTest {
    @Test
    fun `nothing belongs to two modules`() {
        assertEquals(emptyList<Any>(), Module.entries.flatMap { it.blocks }.groupBy { it }.filter { it.value.size > 1 }.keys.toList())
        assertEquals(emptyList<Any>(), Module.entries.flatMap { it.destinations }.groupBy { it }.filter { it.value.size > 1 }.keys.toList())
    }

    @Test
    fun `turning everything off leaves the way to train and to turn it on again`() {
        val left = Destination.entries.without(Module.entries.toSet())
        assertTrue(left.containsAll(listOf(Destination.Home, Destination.Progress, Destination.Training, Destination.Body, Destination.Exercises, Destination.Settings)))
        assertTrue(Block.entries.count { it.page == BlockPage.Home && it.placed && it.offIn(ModuleSet.Essential.off) == null } >= 5)
    }

    @Test
    fun `what is off only hides what is its own`() {
        assertEquals(Destination.entries - Destination.Journal, Destination.entries.without(setOf(Module.Journal)))
        assertEquals(Module.Ranks, Block.HomeRanks.offIn(setOf(Module.Journal, Module.Ranks)))
        assertNull(Block.HomeRanks.offIn(setOf(Module.Journal)))
    }
}
