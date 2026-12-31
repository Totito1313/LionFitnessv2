package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.wear.R
import androidx.compose.ui.res.stringResource
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A dónde lleva el dedo: deslizando hacia la derecha, atrás; hacia la izquierda, adelante. */
internal enum class Way { Back, On }

/**
 * Los gestos de toda la app: deslizar para volver, viendo lo que hay detrás mientras el dedo decide, y dejar pulsado para los ajustes. El sistema solo sabe cerrar la app entera, y a mitad de
 * un entreno eso no puede pasar: por eso van aquí. Lo de dentro manda sobre su propio dedo (una lista, el carrusel), salvo si se entra desde el borde.
 *
 * [behind] dibuja la pantalla de ese lado, o devuelve null si por ahí no hay nada.
 */
@Composable
internal fun Swiping(key: Any, behind: (Way) -> (@Composable () -> Unit)?, onGo: (Way) -> Unit, onHold: (() -> Unit)?, content: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val feel = LocalFeel.current
    // Con cada pantalla se empieza en su sitio: la que llega ya estaba ahí, detrás
    val moved = remember(key) { Animatable(0f) }
    var way by remember(key) { mutableStateOf<Way?>(null) }
    val sides by rememberUpdatedState(behind)
    val go by rememberUpdatedState(onGo)
    val hold by rememberUpdatedState(onHold)
    Box(
        Modifier.fillMaxSize().pointerInput(key) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val isFromEdge = down.position.x < size.width * Edge
                val asked = when (val first = firstMove(down.id, if (isFromEdge) PointerEventPass.Initial else PointerEventPass.Main)) {
                    First.Held -> {
                        val held = hold ?: return@awaitEachGesture
                        feel?.held()
                        held()
                        restConsumed(down.id)
                        return@awaitEachGesture
                    }
                    First.Right -> Way.Back
                    First.Left -> Way.On
                    First.Else -> return@awaitEachGesture
                }
                if (sides(asked) == null) return@awaitEachGesture
                way = asked
                val sign = if (asked == Way.Back) 1f else -1f
                val speed = VelocityTracker()
                var at = 0f
                var isUp = false
                while (!isUp) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                    speed.addPosition(change.uptimeMillis, change.position)
                    at = ((at + change.positionChange().x) * sign).coerceIn(0f, size.width.toFloat()) * sign
                    change.consume()
                    scope.launch { moved.snapTo(at) }
                    isUp = !change.pressed
                }
                val thrown = speed.calculateVelocity().x * sign
                val isGone = isUp && (abs(at) > size.width * 0.42f || thrown > size.width * 1.6f && abs(at) > size.width * 0.08f) && thrown > -size.width * 0.5f
                scope.launch {
                    if (isGone) {
                        feel?.tick()
                        moved.animateTo(size.width * sign, tween(170, easing = FastOutSlowInEasing))
                        go(asked)
                        // Si no había a dónde ir, se vuelve a su sitio
                        delay(500)
                        moved.snapTo(0f)
                        way = null
                    } else {
                        moved.animateTo(0f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium))
                        way = null
                    }
                }
            }
        }
    ) {
        val under = way?.let { behind(it) }
        if (under != null) {
            Box(Modifier.fillMaxSize().clearAndSetSemantics { }.graphicsLayer {
                val shown = abs(moved.value) / size.width
                scaleX = 0.86f + 0.14f * shown
                scaleY = scaleX
            }) { under() }
            Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) { drawRect(Color.Black.copy(alpha = 0.6f * (1f - abs(moved.value) / size.width).coerceIn(0f, 1f))) }
        }
        Box(Modifier.fillMaxSize().graphicsLayer {
            translationX = moved.value
            if (moved.value != 0f) { clip = true; shape = CircleShape }
        }) { content() }
    }
}

/** De un borde así de ancho sale siempre el gesto de volver, aunque debajo haya un carrusel. */
private const val Edge = 0.12f

private enum class First { Right, Left, Held, Else }

/** Qué quiere hacer el dedo: se decide con el primer trecho que recorre, o con quedarse quieto. */
private suspend fun AwaitPointerEventScope.firstMove(id: PointerId, pass: PointerEventPass): First {
    var x = 0f
    var y = 0f
    val slop = viewConfiguration.touchSlop
    return withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis + 100) {
        var answer: First? = null
        while (answer == null) {
            val change = awaitPointerEvent(pass).changes.firstOrNull { it.id == id }
            answer = if (change == null || !change.pressed || change.isConsumed && change.previousPressed) First.Else else {
                val step = change.positionChange()
                x += step.x
                y += step.y
                when {
                    abs(y) > slop && abs(y) >= abs(x) -> First.Else
                    x > slop -> First.Right.also { change.consume() }
                    x < -slop -> First.Left.also { change.consume() }
                    else -> null
                }
            }
        }
        answer
    } ?: First.Held
}

/** Ya se hizo lo que pedía: lo que quede del dedo no pulsa nada. */
private suspend fun AwaitPointerEventScope.restConsumed(id: PointerId) {
    while (true) {
        val change: PointerInputChange = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == id } ?: return
        change.consume()
        if (!change.pressed) return
    }
}

/**
 * Un botón que hay que mantener: se va llenando y, si se suelta antes, se vacía y no pasa nada. Para lo que no debe hacerse de un roce, como terminar el entreno.
 * Con TalkBack basta el doble toque, que ya avisa antes de qué botón es.
 */
@Composable
internal fun HoldPill(label: String, icon: ImageVector, color: Color, full: Color, width: Number, height: Number, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val filled = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val feel = LocalFeel.current
    val done by rememberUpdatedState(onDone)
    var isHinting by remember { mutableStateOf(false) }
    if (isHinting) LaunchedEffect(Unit) { delay(1_600); isHinting = false }
    Row(
        modifier.width(px(width)).height(px(height)).graphicsLayer {
            val sunk = 1f - 0.05f * filled.value
            scaleX = sunk
            scaleY = sunk
        }.clip(CircleShape).background(color).pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown().consume()
                val filling = scope.launch {
                    feel?.tap()
                    var told = 0
                    filled.animateTo(1f, tween(((1f - filled.value) * HoldFor).toInt(), easing = LinearEasing)) {
                        // La muñeca nota cómo se llena
                        val now = (value * 6).toInt()
                        if (now > told && now < 6) { told = now; feel?.tick() }
                    }
                    feel?.done()
                    done()
                    filled.snapTo(0f)
                }
                waitForUpOrCancellation()
                if (filled.value < 1f && filling.isActive) {
                    filling.cancel()
                    if (filled.value < 0.35f) isHinting = true
                    scope.launch { filled.animateTo(0f, tween(220)) }
                }
            }
        }.semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = label
            onClick { done(); true }
        }, Arrangement.Center, Alignment.CenterVertically
    ) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) { drawRect(full, Offset.Zero, Size(size.width * filled.value, size.height)) }
            Row(horizontalArrangement = Arrangement.spacedBy(px(10)), verticalAlignment = Alignment.CenterVertically) {
                if (!isHinting) Glyph(icon, 32)
                Say(if (isHinting) stringResource(R.string.keep_holding) else label, if (isHinting) 22 else 28, Modifier.clearAndSetSemantics { })
            }
        }
    }
}

private const val HoldFor = 1_100
