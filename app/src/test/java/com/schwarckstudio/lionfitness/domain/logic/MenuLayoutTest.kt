package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.domain.logic.Destination.Challenges
import com.schwarckstudio.lionfitness.domain.logic.Destination.Coach
import com.schwarckstudio.lionfitness.domain.logic.Destination.Community
import com.schwarckstudio.lionfitness.domain.logic.Destination.Exercises
import com.schwarckstudio.lionfitness.domain.logic.Destination.Journal
import com.schwarckstudio.lionfitness.domain.logic.Destination.News
import com.schwarckstudio.lionfitness.domain.logic.Destination.Photos
import com.schwarckstudio.lionfitness.domain.logic.Destination.Profile
import com.schwarckstudio.lionfitness.domain.logic.Destination.Settings
import com.schwarckstudio.lionfitness.domain.logic.Destination.Tools
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuLayoutTest {
    private val island = IslandLayout.default
    private val factory = MenuLayout.read(null, island)

    @Test
    fun `the journal, challenges, photos and tools come right after the exercises`() {
        assertEquals(listOf(Profile, Community, Exercises, Journal, Challenges, Photos, Tools, News, Settings), factory.shown)
        assertEquals(listOf(Coach), factory.hidden)
        assertNull(MenuLayout.write(MenuLayout.read(null, emptyList())))
    }

    @Test
    fun `what is hidden stays hidden and what is put back is there`() {
        val mine = MenuLayout.show(MenuLayout.hide(MenuLayout.read(null, emptyList()), Journal), Coach)
        val back = MenuLayout.read(MenuLayout.write(mine), island)
        assertTrue(Journal !in back.shown && Journal in back.hidden)
        assertTrue(Coach in back.shown)
        assertEquals("the way back is always there", Settings, back.shown.last())
        assertEquals(factory, MenuLayout.hide(factory, Settings))
    }

    @Test
    fun `what goes to the bar leaves the menu and comes back to its place`() {
        val moved = MenuLayout.write(MenuItems(listOf(Exercises, Profile, Community, Journal, Challenges, Photos, Tools, News, Settings) + island, listOf(Coach)))
        assertEquals(listOf(Profile, Community, Journal, Challenges, Photos, Tools, News, Settings), MenuLayout.read(moved, island + Exercises).shown)
        assertEquals(Exercises, MenuLayout.read(moved, island).shown.first())
    }

    @Test
    fun `a section that arrives with a new version is shown where it belongs`() {
        assertEquals(listOf(Settings, Profile, Community, Exercises, Journal, Challenges, Photos, Tools, News), MenuLayout.read("Settings,Profile,Exercises,-Coach", island).shown)
        assertEquals(factory.shown, MenuLayout.read("Gone,Profile,-Coach", island).shown)
    }
}
