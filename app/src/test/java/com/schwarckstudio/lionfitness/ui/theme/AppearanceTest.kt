package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.schwarckstudio.lionfitness.ui.components.kit.Aura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** Lo que se elige en Apariencia no puede dejar un texto sin leerse. */
class AppearanceTest {
    private val palettes = listOf(LightLionColors to false, DarkLionColors to true)

    @Test
    fun `text on every accent and accent text on every surface can be read`() {
        for ((palette, dark) in palettes) for (accent in Accent.entries) {
            val colors = palette.withAccent(accent.color(dark))
            val where = "$accent dark=$dark"
            assertTrue("$where on accent", contrastRatio(colors.OnPrimary, colors.Primary) >= 4.5f)
            assertTrue("$where on background", contrastRatio(colors.AccentText, colors.Background) >= 4.5f)
            assertTrue("$where on card", contrastRatio(colors.AccentText, colors.CardBackground) >= 4.5f)
        }
    }

    @Test
    fun `the accent leaves the rest of the palette alone`() {
        for ((palette, dark) in palettes) {
            val colors = palette.withAccent(Accent.Red.color(dark))
            assertEquals(palette, colors.copy(Primary = palette.Primary, OnPrimary = palette.OnPrimary, AccentText = palette.AccentText))
        }
    }

    @Test
    fun `text on a gradient can be read from one end to the other`() {
        val withText = palettes.flatMap { (colors, _) ->
            with(colors) { listOf(LionGradient(AquaStart, AquaEnd, OnDark), LionGradient(SproutStart, SproutEnd, OnDark), LionGradient(EmberStart, EmberEnd, OnDark)) }
        }
        for (gradient in withText) for (step in 0..20) {
            val at = lerp(gradient.start, gradient.end, step / 20f)
            // Lo del medio se admite como texto grande: ahí van el nombre y las cifras
            val needed = if (step == 0 || step == 20) 4.5f else 3f
            assertTrue("$gradient at $step: ${contrastRatio(gradient.onTop, at)}", contrastRatio(gradient.onTop, at) >= needed)
        }
    }

    @Test
    fun `readableOn keeps a colour that is already readable and fixes one that is not`() {
        assertEquals(Color.Black, Color.Black.readableOn(Color.White))
        val yellow = Accent.Yellow.color(false)
        assertTrue(contrastRatio(yellow, Color.White) < 4.5f)
        assertTrue(contrastRatio(yellow.readableOn(Color.White), Color.White) >= 4.5f)
    }

    @Test
    fun `rotating a hue goes around and leaves greys alone`() {
        assertEquals(Color.Gray, Color.Gray.rotateHue(90f))
        val turned = Color.Red.rotateHue(120f)
        assertTrue(turned.green > 0.99f && turned.red < 0.01f)
        val back = Accent.Blue.light.rotateHue(360f)
        assertTrue(abs(back.red - Accent.Blue.light.red) < 0.01f && abs(back.blue - Accent.Blue.light.blue) < 0.01f)
    }

    @Test
    fun `every section glows in a tone of its own`() {
        for (accent in Accent.entries) for (dark in listOf(false, true)) {
            val tones = Aura.entries.map { it.color(accent.color(dark)) }
            assertEquals("$accent", tones.size, tones.distinct().size)
        }
    }

    @Test
    fun `an unknown saved choice falls back to the default one`() {
        assertEquals(Appearance().accent, Accent.from("Turquoise"))
        assertEquals(Appearance().accent, Accent.from(null))
        assertEquals(Appearance().backdrop, Backdrop.from("Rain"))
        for (accent in Accent.entries) assertEquals(accent, Accent.from(accent.name))
        for (backdrop in Backdrop.entries) assertEquals(backdrop, Backdrop.from(backdrop.name))
    }
}
