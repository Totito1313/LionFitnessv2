package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.schwarckstudio.lionfitness.ui.theme.DarkLionColors
import com.schwarckstudio.lionfitness.ui.theme.SlideTokens
import com.schwarckstudio.lionfitness.ui.theme.LightLionColors
import com.schwarckstudio.lionfitness.ui.theme.NoticeTokens
import com.schwarckstudio.lionfitness.ui.theme.contrastRatio
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlRulesTest {
    @Test
    fun `a digit rolls the short way, and only forwards while the figure enters`() {
        assertEquals(10f, rollTarget(9f, 0, forward = false))
        assertEquals(-1f, rollTarget(0f, 9, forward = false))
        assertEquals(3f, rollTarget(5f, 3, forward = false))
        assertEquals(13f, rollTarget(5f, 3, forward = true))
        assertEquals(5f, rollTarget(-2.5f, 5, forward = true))
    }

    @Test
    fun `frost gets denser with the tint and never leaves the scale`() {
        for (level in FrostLevel.entries) {
            val steps = (0..10).map { frostAlpha(level, it / 10f) }
            assertEquals(level.name, steps.sorted(), steps)
            assertTrue(level.name, steps.all { it in 0f..1f })
            assertEquals(steps.last(), frostAlpha(level, 5f))
        }
        assertEquals(1f, frostAlpha(FrostLevel.Surface, 1f), 0.001f)
        assertTrue(frostAlpha(FrostLevel.Item) < frostAlpha(FrostLevel.Control))
        assertTrue(frostAlpha(FrostLevel.Item) < frostAlpha(FrostLevel.Surface))
    }

    /** Una hoja o un menú puede caer sobre un botón negro, uno blanco o un degradado: su texto se lee igual. */
    @Test
    fun `text on a sheet or a menu can be read over anything behind it`() {
        val behind = listOf(Color.Black, Color.White, Color(0xFF8A2BE2), Color(0xFF24833F), Color(0xFF00E5FF), Color(0xFFFFCB0C))
        for (colors in listOf(LightLionColors, DarkLionColors)) for (color in behind) {
            for ((solid, level) in listOf(colors.Sheet to FrostLevel.Surface, colors.CardBackground to FrostLevel.Control)) for (alpha in listOf(frostAlpha(level), NoBlurAlpha)) {
                val ratio = contrastRatio(colors.TextPrimary, solid.copy(alpha = alpha).compositeOver(color))
                assertTrue("$color at $alpha: $ratio", ratio >= 4.5f)
            }
        }
    }

    /** El menú de una rutina se abre encima de su tarjeta azul: «Eliminar» se lee igual. */
    @Test
    fun `coloured text in a menu can be read over a gradient`() {
        val blue = Color(0xFF1F6FE0)
        for (colors in listOf(LightLionColors, DarkLionColors)) for (text in with(colors) { listOf(NegativeText, PositiveText, TextSecondary, AccentText) }) {
            val shown = text.readableOn(colors.menuOnGradient())
            for (behind in listOf(colors.CardBackground, colors.CardBackground.copy(alpha = frostAlpha(FrostLevel.Control)).compositeOver(blue))) {
                assertTrue("$text on $behind: ${contrastRatio(shown, behind)}", contrastRatio(shown, behind) >= 4.5f)
            }
        }
    }

    @Test
    fun `every text colour can be read on a cell inside a sheet`() {
        for (palette in listOf(LightLionColors, DarkLionColors)) {
            val colors = palette.onFrostSheet()
            val cell = colors.Cell.compositeOver(colors.Sheet)
            val texts = with(colors) {
                listOf(
                    TextPrimary, TextSecondary, TextTertiary, PositiveText, NegativeText, WarningText, InfoText, AccentText, TealText, PurpleText, GoldText
                )
            }
            for (text in texts) for (surface in listOf(cell, colors.Sheet)) {
                assertTrue("$text on $surface: ${contrastRatio(text, surface)}", contrastRatio(text, surface) >= 4.5f)
            }
            // Con un botón negro (o blanco, en oscuro) justo detrás
            val worst = colors.Cell.compositeOver(colors.Sheet.copy(alpha = frostAlpha(FrostLevel.Surface)).compositeOver(colors.TextPrimary))
            for (text in listOf(colors.TextSecondary, colors.TextTertiary)) assertTrue("$text", contrastRatio(text, worst) >= 2.5f)
        }
    }

    /** Un aviso se tiñe de su propio color: ni su letra ni la explicación se pierden en él. */
    @Test
    fun `a notice can be read on its own tint`() {
        for (colors in listOf(LightLionColors, DarkLionColors)) for (tone in with(colors) { listOf(TextSecondary, AccentText, PositiveText, WarningText, NegativeText) }) {
            val surface = tone.copy(alpha = NoticeTokens().tint).compositeOver(colors.CardBackground)
            for (text in listOf(colors.TextPrimary, colors.TextSecondary, inkOnTint(tone, NoticeTokens().tint, colors.CardBackground))) {
                assertTrue("$text on $surface: ${contrastRatio(text, surface)}", contrastRatio(text, surface) >= 4.5f)
            }
        }
    }

    @Test
    fun `a control inside a card turns into a veil`() {
        assertEquals(FrostLevel.Control, frostLevelAt(FrostLevel.Control, 0))
        assertEquals(FrostLevel.Item, frostLevelAt(FrostLevel.Control, 1))
        assertEquals(FrostLevel.Surface, frostLevelAt(FrostLevel.Surface, 2))
    }

    @Test
    fun `the slider lands on its steps and stays in range`() {
        val range = 15..300
        assertEquals(15, sliderValue(0f, range, 15))
        assertEquals(300, sliderValue(1f, range, 15))
        assertEquals(15, sliderValue(-3f, range, 15))
        assertEquals(300, sliderValue(9f, range, 15))
        for (i in 0..100) {
            val value = sliderValue(i / 100f, range, 15)
            assertTrue("$value", value in range && value % 15 == 0)
        }
        // El último paso no cae justo en el final: se queda en el final
        assertEquals(10, sliderValue(1f, 0..10, 4).coerceAtMost(10))
        assertTrue(sliderValue(1f, 0..10, 4) <= 10)
    }

    @Test
    fun `a slide confirms at the end or when it is thrown past the middle`() {
        assertTrue(slideConfirms(1f, 0f))
        assertTrue(slideConfirms(SlideTokens().threshold, 0f))
        assertFalse(slideConfirms(SlideTokens().threshold - 0.01f, 0f))
        assertTrue(slideConfirms(0.6f, 4000f))
        assertFalse(slideConfirms(0.3f, 9000f))
        assertFalse(slideConfirms(0.6f, -4000f))
    }
}
