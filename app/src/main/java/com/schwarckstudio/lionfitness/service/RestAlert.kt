package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** El aviso de que se acabó el descanso: vibra y suena, bajando la música en vez de cortarla. */
class RestAlert @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsRepository
) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

    suspend fun play() {
        if (settings.restVibration.first()) vibrate()
        if (settings.soundEffects.first() && canSound()) sound()
    }

    /** Un toque corto: cambia el trozo de un trabajo por tiempo. */
    suspend fun cue() {
        if (settings.restVibration.first()) vibrate(longArrayOf(0, 220))
        if (settings.soundEffects.first() && canSound()) sound()
    }

    /** Con el teléfono en silencio solo suena por los audífonos: en el gimnasio lo oiría todo el mundo. */
    private fun canSound(): Boolean = audio.ringerMode == AudioManager.RINGER_MODE_NORMAL ||
        audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { it.type in HEADPHONES }

    /** Como un temporizador, no como un mensaje: con el teléfono en silencio, Android calla la vibración de los avisos pero no la de las alarmas. */
    private fun vibrate(times: LongArray = longArrayOf(0, 180, 120, 180, 120, 320)) {
        val vibrator = context.getSystemService(Vibrator::class.java)?.takeIf { it.hasVibrator() } ?: return
        val pattern = VibrationEffect.createWaveform(times, -1)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(pattern, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        }
    }

    private fun sound() {
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(attributes).build()
        try {
            val player = MediaPlayer.create(context, R.raw.rest_end, attributes, audio.generateAudioSessionId()) ?: return
            audio.requestAudioFocus(focus)
            player.setOnCompletionListener {
                it.release()
                audio.abandonAudioFocusRequest(focus)
            }
            player.start()
        } catch (e: IllegalStateException) {
            Log.w("RestAlert", "Could not play the alert", e)
            audio.abandonAudioFocusRequest(focus)
        }
    }

    private companion object {
        val HEADPHONES = setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLE_HEADSET
        )
    }
}
