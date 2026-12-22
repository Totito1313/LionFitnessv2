package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Dos colores de la marca y el que se lee encima de los dos. */
data class LionGradient(val start: Color, val end: Color, val onTop: Color = Color.White) {
    val colors: List<Color> get() = listOf(start, end)
    val diagonal: Brush get() = Brush.linearGradient(colors)
    val horizontal: Brush get() = Brush.horizontalGradient(colors)
}

/**
 * Los degradados de la marca: agua, brote y brasa. Cada uno tiene su versión viva, para piezas pequeñas,
 * y su versión honda, para tarjetas grandes con texto blanco.
 */
object LionGradients {
    val Aqua = LionGradient(Color(0xFF66A1F3), Color(0xFF22C9A6), onTop = Color.Black)
    val Sprout = LionGradient(Color(0xFF85F366), Color(0xFF22C9A6), onTop = Color.Black)

    /** El de la marca. Sin texto encima: ni el negro ni el blanco se leen en los dos extremos. */
    val Ember = LionGradient(Color(0xFF8A2BE2), Color(0xFFFF6B00))

    val AquaDeep = LionGradient(Color(0xFF1F6FE0), Color(0xFF0A8068))
    val SproutDeep = LionGradient(Color(0xFF3A841B), Color(0xFF08776F))
    val EmberDeep = LionGradient(Color(0xFF8A2BE2), Color(0xFFC94A00))
}
