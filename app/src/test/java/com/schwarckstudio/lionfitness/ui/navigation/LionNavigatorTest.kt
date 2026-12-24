package com.schwarckstudio.lionfitness.ui.navigation

import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.components.navigation.screen
import com.schwarckstudio.lionfitness.service.Door
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LionNavigatorTest {
    /** Exercises was pinned to the island, so it is the only screen left. Unpinning it must not trap the person there. */
    @Test
    fun `a section unpinned from the island still goes back to home`() {
        val navigator = LionNavigator(Screen.Home)
        navigator.replaceAll(Screen.Exercises)
        navigator.navigate(Screen.Settings)
        navigator.navigate(Screen.Island)

        assertTrue(navigator.back())
        assertTrue(navigator.back())
        assertEquals(Screen.Exercises, navigator.currentScreen)
        assertTrue(navigator.back())
        assertEquals(listOf<Screen>(Screen.Home), navigator.backStack.toList())
        assertFalse(navigator.back())
    }

    @Test
    fun `every section left alone goes back to home`() {
        val sections = Destination.entries.map { it.screen } + Screen.Routines + Screen.BodyMeasurements
        (sections - Screen.Home).forEach {
            val navigator = LionNavigator(it)
            assertTrue("$it", navigator.back())
            assertEquals(Screen.Home, navigator.currentScreen)
        }
    }

    /** Logging the weight from the icon did nothing when the workout was on screen. */
    @Test
    fun `a workout on screen only stops the ways into another one`() {
        listOf(Screen.ActiveTraining, Screen.ActiveWorkout("push")).forEach { screen ->
            assertEquals("$screen", listOf(Door.Weight, Door.Routine, Door.Week, Door.Progress, Door.Muscles), Door.entries.filter { screen.lets(it) })
        }
        assertTrue(Door.entries.all { Screen.Home.lets(it) })
        assertTrue(Door.entries.none { Screen.GetStarted.lets(it) })
    }

    @Test
    fun `the way into the app does not lead to home`() {
        listOf(Screen.GetStarted, Screen.Login, Screen.Onboarding, Screen.WelcomeBack).forEach {
            val navigator = LionNavigator(it)
            assertFalse("$it", navigator.back())
            assertEquals(it, navigator.currentScreen)
        }
    }
}
