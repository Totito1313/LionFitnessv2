package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.ui.graphics.Color
import com.schwarckstudio.lionfitness.data.repository.SettingsSnapshot
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.domain.logic.IslandLayout
import com.schwarckstudio.lionfitness.ui.theme.Accent
import com.schwarckstudio.lionfitness.ui.theme.AccentReach
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.CardShadow
import com.schwarckstudio.lionfitness.ui.theme.CardTokens
import com.schwarckstudio.lionfitness.ui.theme.ColorOverrides
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.EdgeStyle
import com.schwarckstudio.lionfitness.ui.theme.toHsv
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminTest {
    private val factory = DesignTokens()
    private val everything = Json { encodeDefaults = true }
    private val knobs = AdminPage.entries.flatMap { it.groups }.flatMap { it.knobs }

    private fun leaves(element: JsonElement, path: String = ""): Map<String, String> =
        if (element is JsonObject) element.flatMap { (key, value) -> leaves(value, "$path/$key").entries }.associate { it.toPair() }
        else mapOf(path to element.toString())

    private fun leaves(tokens: DesignTokens) = leaves(everything.encodeToJsonElement(DesignTokens.serializer(), tokens)).filterKeys { !it.startsWith("/colors") }

    /** Mueve el mando a un valor que no es el de fábrica. */
    private fun moved(knob: Knob): DesignTokens = when (knob) {
        is SwitchKnob -> knob.write(factory, !knob.read(factory))
        is ChoiceKnob -> knob.write(factory, (knob.read(factory) + 1) % knob.labels.size)
        is NumberKnob -> knob.write(factory, knob.at(if (knob.position(factory) == 0) 1 else 0))
    }

    @Test
    fun `every token has one knob, and each knob moves only its own`() {
        val touched = knobs.map { knob ->
            val changed = leaves(moved(knob)).filter { (path, value) -> leaves(factory)[path] != value }.keys
            assertEquals("${knob.label}: $changed", 1, changed.size)
            assertTrue(knob.label, knob.changed(moved(knob)))
            assertEquals(knob.label, factory, knob.reset(moved(knob)))
            changed.single()
        }
        assertEquals(leaves(factory).keys.sorted(), touched.sorted())
    }

    @Test
    fun `the factory value is inside the range of its slider and does not move by itself`() {
        for (knob in knobs.filterIsInstance<NumberKnob>()) {
            val value = knob.read(factory)
            assertTrue("${knob.label}: $value", value in knob.from..knob.to)
            assertEquals(knob.label, value, knob.at(knob.position(factory)), 0f)
            assertEquals(knob.label, knob.to, knob.from + knob.steps * knob.step, 0.001f)
        }
    }

    @Test
    fun `the setup text says what changed and brings it back on another phone`() {
        val tokens = DesignTokens(card = CardTokens(radius = 12f, shadow = CardShadow.Soft), colors = ColorOverrides(dark = mapOf("Primary" to "0BD1C9")))
        val look = Appearance(accent = Accent.entries.last(), frost = false, edges = EdgeStyle.Fade)
        val text = setupText(tokens, look, "1.0", onlyChanged = true)
        assertTrue(text, ": 12 dp [28 dp]" in text)
        assertEquals(6, text.lines().count { it.startsWith("* ") })
        assertEquals(0, text.lines().count { it.startsWith("  ") })
        val back = checkNotNull(setupFrom("Hola:\n$text\n"))
        assertEquals(tokens, back.design)
        assertEquals(look, back.appearance)
        assertEquals(6, AdminPage.Setup.changes(tokens, look))
        assertEquals(0, AdminPage.Setup.changes(factory, Appearance()))
    }

    @Test
    fun `an accent of your own and where it goes travel with the setup`() {
        val look = Appearance(ownAccent = Color(0xFF7B2FF7), accentReach = AccentReach.Everywhere)
        val text = setupText(factory, look, "1.0", onlyChanged = true)
        assertTrue(text, "#7B2FF7" in text)
        assertEquals(look, checkNotNull(setupFrom(text)).appearance)
        assertEquals(2, AdminPage.Setup.changes(factory, look))
    }

    @Test
    fun `the setup also carries what the island has`() {
        val island = listOf(Destination.Training, Destination.Home, Destination.Settings)
        val text = setupText(factory, Appearance(), "1.0", onlyChanged = true, island = island)
        assertEquals(1, text.lines().count { it.startsWith("* ") })
        assertEquals(island, IslandLayout.read(checkNotNull(setupFrom(text)).island))
    }

    @Test
    fun `every setting travels with the setup and is told by its name`() {
        val settings = SettingsSnapshot(booleans = mapOf("sound_effects" to false, "frost" to false), ints = mapOf("rest_timer_duration" to 120), strings = mapOf("blocks_Home" to "HomeToday"))
        val text = setupText(factory, Appearance(frost = false), "1.0", onlyChanged = true, settings = settings)
        assertEquals(settings, checkNotNull(setupFrom(text)).settings)
        assertTrue(text, "120" in text.substringBefore("DATOS"))
        // Lo que ya se dice en Apariencia no se repite
        assertEquals(4, text.lines().count { it.startsWith("* ") })
    }

    @Test
    fun `a setup from an older version still works without what no longer exists`() {
        val old = """DATOS {"design":{"island":{"height":61.0},"topBar":{"buttonTint":0.2},"card":{"opacity":0.5,"radius":20.0},"colors":{"dark":{"GlassBackground":"FF0000"}}},"backdrop":"Tide"}"""
        val setup = setupFrom(old)!!
        assertEquals(61f, setup.design.island.height)
        assertEquals(20f, setup.design.card.radius)
        val text = setupText(setup.design, setup.appearance, "1.0", onlyChanged = true)
        assertTrue(text, "FF0000" !in text.substringBefore("DATOS"))
        assertEquals(0, AdminPage.Colors.changes(setup.design, setup.appearance))
    }

    @Test
    fun `text that is not a setup changes nothing`() {
        val text = setupText(factory, Appearance(), "1.0", onlyChanged = true)
        for (bad in listOf("", "hola", text.dropLast(3).plus("{"))) assertNull(bad, setupFrom(bad))
        assertEquals(AdminSetup(), setupFrom(text))
    }

    @Test
    fun `a colour goes to hue and back`() {
        for (color in listOf(Color(0xFF0BD1C9), Color(0xFFFF3B30), Color(0xFF34C759), Color(0xFF000000), Color(0xFFFFFFFF), Color(0x80808080))) {
            val back = color.toHsv().toColor()
            for ((a, b) in listOf(color.red to back.red, color.green to back.green, color.blue to back.blue, color.alpha to back.alpha))
                assertEquals("$color", a, b, 0.02f)
        }
    }
}
