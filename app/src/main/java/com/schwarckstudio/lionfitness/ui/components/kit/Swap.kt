package com.schwarckstudio.lionfitness.ui.components.kit

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SwapTokens
import kotlin.math.roundToInt

/** Por dónde llega lo nuevo; lo viejo sigue de largo hacia el lado contrario. */
@Immutable
enum class SwapFrom(internal val x: Int, internal val y: Int) {
    Below(0, 1), Above(0, -1), End(1, 0), Start(-1, 0), Here(0, 0);

    companion object {
        /** Al entrar en algo, por la derecha; al volver, por la izquierda; de una sección a otra, desde abajo. */
        fun forDepth(change: Int): SwapFrom = if (change > 0) End else if (change < 0) Start else Below
    }
}

/** Una de las dos cosas que se relevan. */
class SwapScope internal constructor(private val scope: AnimatedContentScope, private val from: SwapFrom, private val tokens: SwapTokens) {
    /**
     * Una pieza de lo que entra o sale. Las de más [order] llegan un poco después; al salir se van todas a la vez. Con [blur]
     * llega desenfocada, que en un texto suaviza el paso de una palabra a otra.
     */
    @Composable
    fun Modifier.piece(order: Int = 0, blur: Boolean = false): Modifier {
        val shift = with(LocalDensity.current) { tokens.shift.dp.toPx() }
        val wait = tokens.wait + order * tokens.step
        fun away(sign: Int) = IntOffset((from.x * sign * shift).roundToInt(), (from.y * sign * shift).roundToInt())
        val moved = with(scope) {
            animateEnterExit(
                fadeIn(tween(tokens.enter, wait, LionEasing)) + slideIn(tween(tokens.enter, wait, LionEasing)) { away(1) },
                fadeOut(tween(tokens.exit)) + slideOut(tween(tokens.exit)) { away(-1) }
            )
        }
        if (!blur || tokens.blur <= 0f || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return moved
        val radius by scope.transition.animateFloat(
            { if (EnterExitState.Visible isTransitioningTo EnterExitState.PostExit) tween(tokens.exit) else tween(tokens.enter, wait, LionEasing) }, "swapBlur"
        ) { if (it == EnterExitState.Visible) 0f else tokens.blur }
        return moved.graphicsLayer { renderEffect = (radius * density).let { if (it > 0.5f) BlurEffect(it, it, TileMode.Decal) else null } }
    }
}

/**
 * El relevo de lo que ocupa un mismo sitio en dos pantallas: lo viejo se va rápido y lo nuevo llega detrás, sin que se lean
 * los dos a la vez ni quede un hueco. Lo que tiene la misma [key] no se releva: se queda y se pone al día. Dentro, cada parte
 * se marca con [SwapScope.piece]; lo que no se marca aparece y desaparece de golpe.
 */
@Composable
fun <T> LionSwap(
    target: T,
    modifier: Modifier = Modifier,
    from: SwapFrom = SwapFrom.Below,
    alignment: Alignment = Alignment.TopStart,
    key: (T) -> Any? = { it },
    label: String = "swap",
    content: @Composable SwapScope.(T) -> Unit
) {
    // Se anima la clave y no lo que lleva: así, que cambie un botón a mitad del relevo no lo reinicia
    val current = key(target)
    val latest = remember { mutableStateMapOf<Any?, T>() }
    latest[current] = target
    val tokens = LionTheme.tokens.swap
    AnimatedContent(
        targetState = current, modifier = modifier, contentAlignment = alignment, label = label,
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.None using null }
    ) { shown ->
        // Lo que sale conserva la dirección con la que entró en el relevo
        val scope = remember(this, from, tokens) { SwapScope(this, from, tokens) }
        if (shown in latest) {
            @Suppress("UNCHECKED_CAST")
            scope.content(latest[shown] as T)
        }
        DisposableEffect(shown) { onDispose { latest.remove(shown) } }
    }
}
