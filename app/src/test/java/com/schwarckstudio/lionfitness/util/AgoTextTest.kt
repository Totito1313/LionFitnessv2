package com.schwarckstudio.lionfitness.util

import android.app.Application
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class AgoTextTest {
    private val now = Instant.parse("2026-12-25T00:20:00Z")
    private fun ago(at: String, language: String) = Instant.parse(at).agoText(Locale.forLanguageTag(language), now, ZoneOffset.UTC)

    @Test
    fun `time ago is told in the language of the app`() {
        assertEquals("Hace 30 minutos", ago("2026-12-24T23:50:00Z", "es"))
        assertEquals("30 minutes ago", ago("2026-12-24T23:50:00Z", "en"))
        assertEquals("Ayer", ago("2026-12-24T10:00:00Z", "es"))
        assertEquals("Yesterday", ago("2026-12-24T10:00:00Z", "en"))
        assertEquals("Hace 3 días", ago("2026-12-22T10:00:00Z", "es"))
    }

    @Test
    fun `a clock ahead of the server is not in the future`() = assertEquals("1 minute ago", ago("2026-12-25T00:25:00Z", "en"))

    @Test
    fun `a percentage is written in the language asked and not in that of the machine`() {
        assertEquals("30 %", "30".percent(Locale.forLanguageTag("es")))
        assertEquals("30%", "30".percent(Locale.US))
    }
}
