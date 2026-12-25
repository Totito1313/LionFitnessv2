package com.schwarckstudio.lionfitness.service

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.os.VibrationAttributes
import android.os.Vibrator
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsSnapshot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class RestAlertTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = SettingsRepositoryImpl(context)
    private val vibrator = shadowOf(context.getSystemService(Vibrator::class.java))

    @Before
    fun setUp() = runBlocking<Unit> { settings.applyPreset(SettingsSnapshot()) }

    /** In a gym the phone is usually on silent, and there Android drops the vibration of notifications. */
    @Test
    fun `the end of the rest vibrates as an alarm so a silent phone still tells it`() = runBlocking {
        context.getSystemService(AudioManager::class.java).ringerMode = AudioManager.RINGER_MODE_SILENT
        RestAlert(context, settings).play()
        assertTrue(vibrator.isVibrating)
        assertEquals(VibrationAttributes.USAGE_ALARM, (vibrator.vibrationAttributesFromLastVibration as VibrationAttributes).usage)
    }

    @Test
    fun `it has its own switch and whoever had turned vibration off stays without it`() = runBlocking {
        settings.setHapticFeedback(false)
        RestAlert(context, settings).play()
        assertFalse(vibrator.isVibrating)
        settings.setRestVibration(true)
        RestAlert(context, settings).play()
        assertTrue(vibrator.isVibrating)
    }
}
