package com.schwarckstudio.lionfitness.data.repository

import android.app.Application
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.LiveLook
import com.schwarckstudio.lionfitness.domain.logic.LiveMoment
import com.schwarckstudio.lionfitness.domain.logic.LivePlan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class SettingsPresetTest {
    private val settings = SettingsRepositoryImpl(ApplicationProvider.getApplicationContext())

    @Test
    fun `everything that says how the app is set up travels, and nothing about who uses it`() = runTest {
        settings.applyPreset(SettingsSnapshot())
        settings.setThemeMode("dark")
        settings.setRestTimerDuration(120)
        settings.setBarWeight(15.0)
        settings.setAvailablePlates(setOf(20.0, 10.0))
        settings.setBlocks(BlockPage.Home, "HomeToday")
        settings.setLivePlan(LivePlan().with(LiveMoment.Working, LiveLook.Figures).saved)
        settings.setLanguage("en")
        settings.setWeightGoal(74.0)
        settings.setReminder(480)
        val preset = settings.preset.first()
        assertEquals(setOf("theme_mode", "blocks_Home", "live_plan"), preset.strings.keys)
        assertEquals(mapOf("rest_timer_duration" to 120), preset.ints)
        assertEquals(mapOf("bar_weight" to 15.0), preset.doubles)
        assertEquals(setOf("plates"), preset.sets.keys)

        // En otro teléfono: se pone lo que trae, lo que no trae vuelve a como sale la app, y lo de la persona se queda
        settings.setThemeMode("light")
        settings.setSoundEffects(false)
        settings.setLanguage("es")
        settings.applyPreset(preset)
        assertEquals("dark", settings.themeMode.first())
        assertEquals(true, settings.soundEffects.first())
        assertEquals("es", settings.language.first())
        assertEquals(74.0, settings.weightGoal.first()!!, 0.0)
        assertEquals(preset, settings.preset.first())
    }

    /** What the app ships with sits underneath: what each one changes, or takes off, wins. */
    @Test
    fun `the factory setup shows until someone chooses something else`() {
        val factory = SettingsSnapshot(booleans = mapOf("frost" to false), strings = mapOf("own_accent" to "7B2FF7", "backdrop" to "Tide"))
        val frost = booleanPreferencesKey("frost")
        val accent = stringPreferencesKey("own_accent")
        val untouched = SettingsSnapshot().toPreferences().over(factory)
        assertEquals(false, untouched[frost])
        assertEquals("7B2FF7", untouched[accent])
        val changed = SettingsSnapshot(booleans = mapOf("frost" to true), strings = mapOf("own_accent" to "")).toPreferences().over(factory)
        assertEquals(true, changed[frost])
        assertNull("taken off, not back to the one it came with", changed[accent])
        assertEquals("Tide", changed[stringPreferencesKey("backdrop")])
    }
}
