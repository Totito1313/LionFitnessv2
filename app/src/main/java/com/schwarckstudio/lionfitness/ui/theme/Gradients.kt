package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Dos colores de la marca y el que se lee encima de los dos. */
@Immutable
data class LionGradient(val start: Color, val end: Color, val onTop: Color) {
    val colors: List<Color> get() = listOf(start, end)
    val diagonal: Brush get() = Brush.linearGradient(colors)
    val horizontal: Brush get() = Brush.horizontalGradient(colors)
}

/** Los degradados de la marca, hondos, para tarjetas grandes con letra clara: agua, brote y brasa. */
object LionGradients {
    val Aqua: LionGradient
        @Composable @ReadOnlyComposable get() = with(LionTheme.colors) { LionGradient(AquaStart, AquaEnd, OnDark) }
    val Sprout: LionGradient
        @Composable @ReadOnlyComposable get() = with(LionTheme.colors) { LionGradient(SproutStart, SproutEnd, OnDark) }
    val Ember: LionGradient
        @Composable @ReadOnlyComposable get() = with(LionTheme.colors) { LionGradient(EmberStart, EmberEnd, OnDark) }
}
