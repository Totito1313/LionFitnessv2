package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

/**
 * Deslizar de lado cambia de pestaña: lo que hay debajo de unas [LionTabs]. Se mueve un poco con el dedo, para que se note que
 * va a cambiar. Hacia donde ya no quedan pestañas no se queda con el gesto: lo usa quien esté detrás, como el paso de una pantalla a otra.
 */
@Composable
fun Modifier.swipeTabs(count: Int, selected: Int, enabled: Boolean = true, onSelect: (Int) -> Unit): Modifier {
    val tokens = LionTheme.tokens
    val haptics = rememberLionHaptics()
    val scope = rememberCoroutineScope()
    val shift = remember { Animatable(0f) }
    val at by rememberUpdatedState(selected)
    val select by rememberUpdatedState(onSelect)
    if (!enabled) return this
    return pointerInput(count) {
        val far = tokens.swipe.distance.dp.toPx()
        val fast = tokens.swipe.velocity.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            // El dedo hacia la izquierda trae la siguiente
            fun next(moved: Float) = at - sign(moved).toInt()
            var moved = 0f
            val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                if (next(over) in 0 until count) {
                    change.consume()
                    moved = over
                }
            } ?: return@awaitEachGesture
            val velocity = VelocityTracker()
            val finished = horizontalDrag(start.id) { change ->
                velocity.addPosition(change.uptimeMillis, change.position)
                moved += change.positionChange().x
                change.consume()
                val shown = if (next(moved) in 0 until count) moved * tokens.swipe.follow else 0f
                scope.launch { shift.snapTo(shown) }
            }
            val speed = velocity.calculateVelocity().x
            val flung = abs(speed) > fast && sign(speed) == sign(moved)
            if (finished && (abs(moved) > far || flung) && next(moved) in 0 until count) {
                haptics.tick()
                select(next(moved))
            }
            scope.launch { shift.animateTo(0f, spring(tokens.motion.slideDamping, tokens.motion.slideStiffness)) }
        }
    }.graphicsLayer { translationX = shift.value }
}
