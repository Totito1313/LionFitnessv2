package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/** En una máscara solo cuenta la opacidad: el color da igual y nunca se ve. */
internal val Mask = Color.Black

/**
 * Cuánto se aplica el efecto a lo largo de una barra: entero en su borde y nada donde empieza el contenido, cayendo
 * despacio al principio y deprisa al final. [start] y [end] van en píxeles, de arriba abajo. Con [toTop], el borde es
 * el de abajo y todo va al revés.
 */
data class BlurFade(val start: Float, val end: Float, val toTop: Boolean = false) {
    private val from get() = if (toTop) 0f else 1f
    private val easing get() = if (toTop) Easing { 1f - (1f - it) * (1f - it) } else Easing { it * it }

    /** De 0 a 1, en el punto [at] (de 0 a 1) entre [start] y [end]. */
    fun strength(at: Float): Float = easing.transform(at).let { if (toTop) it else 1f - it }

    fun progressive(): HazeProgressive = HazeProgressive.verticalGradient(easing, start, from, end, 1f - from)

    /** La misma caída como máscara, para lo que no se puede desenfocar a medias. */
    fun mask(): Brush = Brush.verticalGradient(*Array(Steps + 1) { (it / Steps.toFloat()).let { at -> at to Mask.copy(alpha = strength(at)) } }, startY = start, endY = end)

    private companion object {
        const val Steps = 8
    }
}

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
            progressive(fade?.progressive())
        }
    }
    // Lo que se desenfoca no se ve al detalle: con todos los puntos de la pantalla, solo esto se comía el tiempo de un fotograma
    return hazeBlur(HazeInput.Sources(source), style, if (fade != null) HazePerformanceMode.Performance else HazePerformanceMode.Balanced)
}
