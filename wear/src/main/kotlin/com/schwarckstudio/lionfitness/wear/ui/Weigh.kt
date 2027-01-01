package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.schwarckstudio.lionfitness.wear.R
import kotlin.math.roundToInt

/** Kilos o libras, como en el teléfono, que es quien lo dice. Se guarda y se manda siempre en kilos: esto solo cambia cómo se lee. */
object Weigh {
    private const val Pound = 0.45359237

    var inPounds by mutableStateOf(false)
        internal set

    val unit: Int get() = if (inPounds) R.string.pounds else R.string.kilos
    val each: Int get() = if (inPounds) R.string.pounds_each else R.string.kilos_each
    val word: Int get() = if (inPounds) R.string.pounds_word else R.string.kilos_word

    fun shown(kilos: Double): Double = if (inPounds) kilos / Pound else kilos
}

/** Muchos kilos en poco sitio: «11,9» y toneladas; o, en libras, miles. */
internal fun heavy(kilos: Double): Pair<String, Int> = Weigh.shown(kilos).let {
    if (it < 1_000) "${it.roundToInt()}" to Weigh.unit else ((it / 100).roundToInt() / 10.0).short() to if (Weigh.inPounds) R.string.thousand_pounds else R.string.tonnes
}

/** Un peso, como se lee: de medio en medio en libras, que los discos no bajan de ahí. */
internal fun Double.asWeight(): String = if (Weigh.inPounds) ((Weigh.shown(this) * 2).roundToInt() / 2.0).short() else short()
