package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignTokensTest {
    @Test
    fun `only what differs from the factory values is written, and it comes back`() {
        assertEquals("{}", DesignTokens().toJson())
        val tokens = DesignTokens(
            topBar = TopBarTokens(material = BarMaterial(blur = 9f), titleSize = 30f),
            card = CardTokens(shadow = CardShadow.Soft),
            colors = ColorOverrides(dark = mapOf("Primary" to "0BD1C9"))
        )
        assertTrue(tokens.toJson(), "height" !in tokens.toJson())
        assertEquals(tokens, DesignTokens.fromJson(tokens.toJson()))
    }

    @Test
    fun `a file that cannot be read falls back to the factory values`() {
        for (json in listOf(null, "", "nada", "{\"topBar\":7}")) assertEquals("$json", DesignTokens(), DesignTokens.fromJson(json))
        assertEquals(DesignTokens(), DesignTokens.fromJson("{\"somethingFromTheFuture\":{\"x\":1},\"card\":{\"shadow\":\"Huge\"}}"))
    }

    @Test
    fun `every colour of the palette is in the list, once, and reads and writes its own`() {
        val fields = LionColors::class.java.declaredFields.filter { it.type == java.lang.Long.TYPE }.map { it.name }
        assertEquals(fields.sorted(), ColorToken.entries.map { it.name }.sorted())
        val odd = Color(0xFF123456)
        for (token in ColorToken.entries) {
            val changed = with(token) { LightLionColors.write(odd) }
            assertEquals(token.name, odd, token.read(changed))
            assertEquals(token.name, LightLionColors, with(token) { changed.write(token.read(LightLionColors)) })
        }
    }

    @Test
    fun `a colour of your own brings what is read on top of it`() {
        val colors = lionColors(dark = false, Appearance(), ColorOverrides(light = mapOf("Primary" to "202020", "Nobody" to "FFFFFF", "Cta" to "roto")))
        assertEquals(Color(0xFF202020), colors.Primary)
        assertEquals(Color.White, colors.OnPrimary)
        assertEquals(LightLionColors.Cta, colors.Cta)
        assertEquals(DarkLionColors.withAccent(Accent.Cyan.dark), lionColors(dark = true, Appearance(), ColorOverrides(light = mapOf("Primary" to "202020"))))
    }

    @Test
    fun `a hex colour with and without opacity`() {
        assertEquals(Color(0xFF0BD1C9), parseHexColor("#0bd1c9"))
        assertEquals(Color(0x800BD1C9), parseHexColor("800BD1C9"))
        for (bad in listOf("", "#12", "0BD1CG", "0BD1C9F")) assertNull(bad, parseHexColor(bad))
        assertEquals("0BD1C9", Color(0xFF0BD1C9).toHex())
        assertEquals("800BD1C9", Color(0x800BD1C9).toHex())
    }
}
