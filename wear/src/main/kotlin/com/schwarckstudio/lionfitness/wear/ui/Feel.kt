package com.schwarckstudio.lionfitness.wear.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.data.Looks
import com.schwarckstudio.lionfitness.wear.data.Sounds

/** Lo que se nota en la muñeca al usar el reloj: cada gesto tiene su toque y su microsonido. Los toques son los del sistema, así que se sienten como en las demás apps del reloj. */
class Feel(private val view: View, private val sounds: Sounds, private val looks: Looks) {
    /** Una muesca: el número pasó al siguiente. */
    fun tick() = give(Turn.tick, Sounds.Kind.Tick)

    /** No hay más: se llegó al final. */
    fun limit() = give(Turn.limit, Sounds.Kind.Limit)

    fun tap() = give(HapticFeedbackConstants.CONTEXT_CLICK, Sounds.Kind.Tap)

    /** Se dejó el dedo quieto y ya se abrió lo que pedía. */
    fun held() = give(HapticFeedbackConstants.LONG_PRESS, Sounds.Kind.Tap)

    /** Una serie hecha. */
    fun done() = give(HapticFeedbackConstants.CONFIRM, Sounds.Kind.Done)

    private fun give(touch: Int, sound: Sounds.Kind) {
        if (looks.now.value.touch) view.performHapticFeedback(touch)
        sounds.play(sound)
    }

    /** Los toques del bisel y la corona. Antes de Android 13 cada marca usaba los suyos. */
    private object Turn {
        private val isNew = Build.VERSION.SDK_INT >= 33
        private val isSamsung = Build.MANUFACTURER.equals("samsung", ignoreCase = true)
        val tick = if (isNew) 18 else if (isSamsung) 101 else 10_002
        val limit = if (isNew) 20 else if (isSamsung) 50_107 else 10_003
    }
}

val LocalFeel = staticCompositionLocalOf<Feel?> { null }

@Composable
fun rememberFeel(): Feel {
    val view = LocalView.current
    return remember(view) { (view.context.applicationContext as WatchApp).let { Feel(view, it.sounds, it.looks) } }
}
