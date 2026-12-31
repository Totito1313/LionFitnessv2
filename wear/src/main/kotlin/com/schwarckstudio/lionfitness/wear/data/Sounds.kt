package com.schwarckstudio.lionfitness.wear.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.schwarckstudio.lionfitness.wear.R

/** Los microsonidos: muy cortos, y callados si el reloj está en silencio o en vibración, o si la persona los quita. */
class Sounds(context: Context, private val looks: Looks) {
    enum class Kind(val file: Int, val loud: Float) { Tick(R.raw.tick, 0.5f), Tap(R.raw.tap, 0.45f), Limit(R.raw.limit, 0.7f), Done(R.raw.done, 0.7f), RestOver(R.raw.rest_over, 1f) }

    private val audio = context.getSystemService(AudioManager::class.java)
    private val pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val loaded = Kind.entries.associateWith { pool.load(context, it.file, 1) }

    fun play(kind: Kind) {
        if (looks.now.value.sounds && audio?.ringerMode == AudioManager.RINGER_MODE_NORMAL) pool.play(loaded.getValue(kind), kind.loud, kind.loud, 1, 0, 1f)
    }
}
