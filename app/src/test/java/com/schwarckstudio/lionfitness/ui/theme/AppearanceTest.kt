package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.schwarckstudio.lionfitness.ui.components.kit.companionOf
import com.schwarckstudio.lionfitness.ui.components.kit.highlightOf
import com.schwarckstudio.lionfitness.ui.components.kit.screenBackdropPeak
import androidx.compose.ui.graphics.lerp
import com.schwarckstudio.lionfitness.ui.components.kit.Aura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun `saving battery turns every surface off and keeps what was chosen for later`() {
        for (accent in Accent.entries) for (reach in AccentReach.entries) {
            val colors = lionColors(true, Appearance(accent = accent, accentReach = reach, saver = true)).onBlack()
            for (surface in listOf(colors.Background, colors.CardBackground, colors.Sheet, colors.Menu, colors.Island, colors.Dock)) assertEquals("$accent $reach", Color.Black, surface)
            for (text in listOf(colors.TextPrimary, colors.TextSecondary, colors.TextTertiary, colors.AccentText)) assertTrue("$accent $reach", contrastRatio(text, colors.CardBackground) >= 4.5f)
        }
        val chosen = Appearance(backdrop = Backdrop.Aurora, backdropMoves = true, backdropTrains = true, frost = true, edges = EdgeStyle.Blur, lessMotion = true)
        val saving = chosen.copy(saver = true)
        assertEquals(Backdrop.Clean, saving.inEffect.backdrop)
        assertTrue(listOf(saving.inEffect.backdropMoves, saving.inEffect.backdropTrains, saving.inEffect.frost).none { it })
        assertEquals("the rest stays as it was", chosen.copy(saver = true, backdrop = Backdrop.Clean, backdropMoves = false, backdropTrains = false, frost = false), saving.inEffect)
        assertEquals("turned off, everything is back", chosen, saving.copy(saver = false).inEffect)
    }

    @Test
    fun `black on black every surface has an edge`() {
        val tokens = DesignTokens().onBlack()
        assertTrue(tokens.card.border >= 1f && tokens.card.borderOpacity >= tokens.veil.light && tokens.menu.border >= 1f && tokens.island.border >= 1f)
        val own = DesignTokens(card = CardTokens(border = 3f, borderOpacity = 0.5f)).onBlack()
        assertEquals("a wider edge set by hand is kept", 3f to 0.5f, own.card.border to own.card.borderOpacity)
    }

    private val anyColour = (0..345 step 15).flatMap { hue -> listOf(0f, 0.35f, 1f).flatMap { s -> listOf(0.1f, 0.5f, 1f).map { v -> Hsv(hue.toFloat(), s, v).toColor() } } }

    @Test
    fun `any accent of your own can be seen in both themes and read on top`() {
        for (dark in listOf(false, true)) for (colour in anyColour) {
            val colors = lionColors(dark, Appearance(ownAccent = colour))
            val where = "${colour.toHex()} dark=$dark"
            assertTrue(where, contrastRatio(colors.Primary, colors.CardBackground) >= if (dark) 3f else 1.5f)
            assertTrue(where, contrastRatio(colors.OnPrimary, colors.Primary) >= 4.5f)
            assertTrue(where, contrastRatio(colors.AccentText, colors.CardBackground) >= 4.5f)
        }
    }

    @Test
    fun `forcing the accent reaches the data but not what a colour means`() {
        for (dark in listOf(false, true)) for (colour in anyColour + Accent.entries.map { it.color(dark) }) {
            val free = lionColors(dark, Appearance(ownAccent = colour))
            val forced = lionColors(dark, Appearance(ownAccent = colour, accentReach = AccentReach.Everywhere))
            val where = "${colour.toHex()} dark=$dark"
            for (chart in listOf(forced.Chart, forced.ChartSecond, forced.HeatLevel4)) assertTrue(where, contrastRatio(chart, forced.CardBackground) >= 3f)
            assertTrue("$where two series", contrastRatio(forced.Chart, forced.ChartSecond) >= 1.15f || forced.Chart.clashesWith(forced.ChartSecond, 30f).not())
            for (text in listOf(forced.InfoText, forced.TealText, forced.PurpleText)) assertTrue(where, contrastRatio(text, forced.CardBackground) >= 4.5f)
            for (deep in with(forced) { listOf(AquaStart, AquaEnd, SproutStart, SproutEnd, EmberStart, EmberEnd, AccentPurple) }) assertTrue(where, contrastRatio(forced.OnDark, deep) >= 4.5f)
            val same = listOf(
                ColorToken.PositiveText, ColorToken.NegativeText, ColorToken.WarningText, ColorToken.GoldText, ColorToken.Gold, ColorToken.AccentRed,
                ColorToken.DangerFill, ColorToken.Error, ColorToken.Cta, ColorToken.TextPrimary, ColorToken.TextSecondary
            ) + ColorToken.entries.filter { it.group == ColorGroup.Plates || it.group == ColorGroup.Ranks }
            for (token in same) assertEquals("$where ${token.name}", token.read(free), token.read(forced))
        }
    }

    /** A blue push day next to a yellow app looked like a piece of another one. */
    @Test
    fun `with the accent everywhere routines become shades of it that can be told apart and read on`() {
        for (dark in listOf(false, true)) for (colour in anyColour + Accent.entries.map { it.color(dark) }) {
            val forced = lionColors(dark, Appearance(ownAccent = colour, accentReach = AccentReach.Everywhere))
            val where = "${colour.toHex()} dark=$dark"
            val five = with(forced) { listOf(RoutinePush, RoutinePull, RoutineLegs, RoutineCore, RoutineFull) }
            val all = five + with(forced) { listOf(RoutineOther, RoutineRed, RoutineOchre, RoutineOlive, RoutineCyan, RoutineIndigo, RoutineGraphite, SuccessFill) }
            for (fill in all) assertTrue("$where ${fill.toHex()}", contrastRatio(forced.OnDark, fill) >= 4.5f)
            for (a in five.indices) for (b in 0 until a) assertTrue("$where $a and $b", abs(five[a].lightness - five[b].lightness) >= 0.02f)
            val hue = forced.Primary.hueDegrees ?: continue
            for (fill in five) fill.hueDegrees?.let { own -> assertTrue("$where strays: ${fill.toHex()}", abs(own - hue).let { minOf(it, 360f - it) } <= 65f) }
        }
    }

    @Test
    fun `a colour picked by hand becomes a shade too and is still there when the accent steps back`() {
        val forced = lionColors(dark = true, Appearance(accent = Accent.Yellow, accentReach = AccentReach.Everywhere))
        val tones = forced.tones!!
        assertEquals(forced.RoutinePush, tones.of(DarkLionColors.RoutinePush))
        assertEquals("what is saved is the colour, not its shade", DarkLionColors.RoutinePush, tones.behind(forced.RoutinePush))
        assertTrue(contrastRatio(forced.OnDark, tones.of(Color(0xFF7B2FF7))) >= 4.5f)
        assertTrue(tones.of(Color(0xFF7B2FF7)) != tones.of(Color(0xFF2F7B1F)))
        assertNull(lionColors(dark = true, Appearance(accent = Accent.Yellow)).tones)
    }

    @Test
    fun `surfaces take a little of the accent and stay just as light`() {
        for (dark in listOf(false, true)) for (accent in Accent.entries) {
            val free = lionColors(dark, Appearance(accent = accent))
            val forced = lionColors(dark, Appearance(accent = accent, accentReach = AccentReach.Everywhere))
            for (read in listOf<(LionColors) -> Color>({ it.Background }, { it.CardBackground }, { it.Sheet }, { it.Menu }, { it.Neutral })) {
                assertEquals("$accent dark=$dark", read(free).lightness, read(forced).lightness, 0.01f)
                assertTrue(contrastRatio(forced.TextSecondary, read(forced)) >= contrastRatio(free.TextSecondary, read(free)) - 0.35f)
            }
        }
    }

    @Test
    fun `a shade keeps its hue and never leaves the screen`() {
        for (accent in Accent.entries) for (step in 2..9) {
            val shade = accent.dark.tone(step / 10f)
            assertEquals("$accent $step", step / 10f, shade.lightness, 0.02f)
        }
        assertEquals("a grey has no hue to keep", null, Color.Gray.tone(0.4f, 90f).hueDegrees)
    }

    @Test
    fun `text can be read over a full screen backdrop at its strongest`() {
        for (dark in listOf(false, true)) for (accent in Accent.entries) for (style in Backdrop.entries.filter { it.fullScreen }) {
            val colors = lionColors(dark, Appearance(accent = accent))
            for (tone in listOf(colors.Primary, companionOf(colors.Primary, style), highlightOf(colors.Primary, style))) {
                val behind = tone.copy(alpha = screenBackdropPeak(dark)).compositeOver(colors.Background)
                val where = "$style $accent dark=$dark"
                assertTrue("$where primary", contrastRatio(colors.TextPrimary, behind) >= 7f)
                assertTrue("$where secondary ${contrastRatio(colors.TextSecondary, behind)}", contrastRatio(colors.TextSecondary, behind) >= 3f)
            }
        }
    }

    @Test
    fun `a grey accent gives a grey backdrop`() {
        for (style in Backdrop.entries) assertEquals(null, companionOf(Color.Gray, style).hueDegrees)
    }

    @Test
    fun `a red accent does not make badges look like errors`() {
        val forced = lionColors(dark = true, Appearance(accent = Accent.Red, accentReach = AccentReach.Everywhere))
        assertEquals(DarkLionColors.InfoText, forced.InfoText)
        assertTrue(Accent.Red.dark.clashesWith(DarkLionColors.NegativeText))
        assertTrue(!Color.Gray.clashesWith(Color.Red))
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
        assertEquals(Appearance().edges, EdgeStyle.from(null))
        assertEquals(Appearance().accentReach, AccentReach.from("Everything"))
        for (accent in Accent.entries) assertEquals(accent, Accent.from(accent.name))
        for (backdrop in Backdrop.entries) assertEquals(backdrop, Backdrop.from(backdrop.name))
    }
}
