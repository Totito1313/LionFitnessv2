package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.logic.Destination.Body
import com.schwarckstudio.lionfitness.domain.logic.Destination.Exercises
import com.schwarckstudio.lionfitness.domain.logic.Destination.Home
import com.schwarckstudio.lionfitness.domain.logic.Destination.News
import com.schwarckstudio.lionfitness.domain.logic.Destination.Profile
import com.schwarckstudio.lionfitness.domain.logic.Destination.Progress
import com.schwarckstudio.lionfitness.domain.logic.Destination.Settings
import com.schwarckstudio.lionfitness.domain.logic.Destination.Training
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandLayoutTest {
    @Test
    fun `nothing saved gives the factory island, and its menu has the rest`() {
        assertEquals(listOf(Home, Progress, Training, Body), IslandLayout.read(null))
        assertEquals(IslandLayout.default, IslandLayout.read(""))
        assertEquals(listOf(Profile, Destination.Community, Exercises, News, Settings), IslandLayout.inMenu(IslandLayout.default))
    }

    @Test
    fun `what is saved comes back in the same order`() {
        val items = listOf(Training, Home, Settings)
        assertEquals(items, IslandLayout.read(IslandLayout.write(items)))
    }

    @Test
    fun `unknown and repeated names are dropped and home always stays`() {
        assertEquals(listOf(Home, Training, Body), IslandLayout.read("Training,Nutrition,Body,Training"))
        assertEquals(listOf(Progress, Training, Body, Profile, Home), IslandLayout.read("Progress,Training,Body,Profile,News,Settings,Home"))
    }

    @Test
    fun `home cannot be removed and a full island takes no more`() {
        assertEquals(IslandLayout.default, IslandLayout.remove(IslandLayout.default, Home))
        val full = IslandLayout.add(IslandLayout.default, Exercises)
        assertEquals(IslandLayout.MAX, full.size)
        assertFalse(IslandLayout.canAdd(full))
        assertEquals(full, IslandLayout.add(full, News))
        assertEquals(full, IslandLayout.add(full, Exercises))
    }

    @Test
    fun `the usual sections keep the island even when they are only in the menu`() {
        val items = listOf(Home, Settings)
        assertTrue(IslandLayout.hasIsland(items, Body))
        assertTrue(IslandLayout.hasIsland(items, Settings))
        assertFalse(IslandLayout.hasIsland(items, Profile))
    }

    @Test
    fun `moving changes one place and ignores what is out of range`() {
        assertEquals(listOf("b", "c", "a"), listOf("a", "b", "c").moved(0, 2))
        assertEquals(listOf("c", "a", "b"), listOf("a", "b", "c").moved(2, 0))
        assertEquals(listOf("a", "b"), listOf("a", "b").moved(0, 5))
    }
}
