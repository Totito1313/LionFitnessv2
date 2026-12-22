package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/** De entero a nada entre [start] y [end], en píxeles y de arriba abajo, siguiendo [curve]. */
data class BlurFade(val start: Float, val end: Float, val curve: Easing)

/**
 * Desenfoca lo que pasa por debajo, según lo recoja [source]. Es la única puerta al desenfoque de la app: hojas, menús,
 * barras y botones de vidrio entran por aquí. [background] es el color sobre el que se mezcla, [tint] el velo que va
 * encima y [grain] el grano. Con [fade], el efecto entero (también el velo) se apaga poco a poco.
 */
@Composable
fun Modifier.blurBehind(
    source: HazeState,
    background: Color,
    radius: Dp,
    tint: Color = Color.Transparent,
    grain: Float = 0f,
    fade: BlurFade? = null
): Modifier {
    val style = remember(background, radius, tint, grain, fade) {
        HazeBlurStyle {
            backgroundColor(background)
            blurRadius(radius)
            noiseFactor(grain)
            colorEffects(if (tint.alpha > 0f) listOf(HazeColorEffect.tint(tint)) else emptyList())
            progressive(fade?.let { HazeProgressive.verticalGradient(it.curve, it.start, 1f, it.end, 0f) })
        }
    }
    return hazeBlur(HazeInput.Sources(source), style, HazePerformanceMode.Quality)
}
