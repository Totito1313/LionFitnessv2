package com.schwarckstudio.lionfitness.util

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShownByIdTest {
    private val stored = MutableStateFlow(mapOf("push" to "Empuje", "legs" to "Pierna"))
    private fun TestScope.shown() = ShownById(backgroundScope, "loading") { id -> stored.map { it[id] ?: "missing" } }

    @Test
    fun `opening one never starts with the one opened before`() = runTest(UnconfinedTestDispatcher()) {
        val shown = shown()
        backgroundScope.launch { shown["push"].collect {} }
        assertEquals("Empuje", shown["push"].value)
        assertEquals("loading", shown["legs"].value)
    }

    @Test
    fun `coming back shows at once what was already read`() = runTest(UnconfinedTestDispatcher()) {
        val shown = shown()
        val visit = backgroundScope.launch { shown["push"].collect {} }
        visit.cancel()
        advanceTimeBy(60_000)
        assertEquals("Empuje", shown["push"].value)
    }

    @Test
    fun `deleting one keeps it on screen until leaving and does not freeze the others`() = runTest(UnconfinedTestDispatcher()) {
        val shown = shown()
        val push = shown["push"]
        backgroundScope.launch { push.collect {} }
        shown.leave("push")
        stored.value = mapOf("legs" to "Pierna B")
        assertEquals("Empuje", push.value)
        backgroundScope.launch { shown["legs"].collect {} }
        assertEquals("Pierna B", shown["legs"].value)
    }

    @Test
    fun `one that is restored after deleting is read again`() = runTest(UnconfinedTestDispatcher()) {
        val shown = shown()
        val before = shown["push"]
        backgroundScope.launch { before.collect {} }
        shown.leave("push")
        stored.value = mapOf("push" to "Empuje nuevo")
        backgroundScope.launch { shown["push"].collect {} }
        assertNotSame(before, shown["push"])
        assertEquals("Empuje nuevo", shown["push"].value)
    }
}
