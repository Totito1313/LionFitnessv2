package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchUiState
import com.schwarckstudio.lionfitness.wear.data.Tours
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Lo que hace la mano en cada paso: se enseña con un dedo que lo hace una y otra vez. */
private enum class Hand { Tap, Turn, Back, Up, Hold }

/** Un paso: lo que se dice, dónde está (en puntos del diseño; null, en toda la pantalla) y el gesto. */
private class Halt(val text: Int, val hand: Hand, val spot: Rect? = null)

private fun stopsOf(place: Place, state: WatchUiState): List<Halt> = when (place) {
    Place.Home -> if (state.plan?.today == null) emptyList() else listOf(
        Halt(R.string.tour_start, Hand.Tap, Rect(182f, 344f, 298f, 460f)), Halt(R.string.tour_shelf, Hand.Tap, Rect(89f, 362f, 168f, 441f)), Halt(R.string.tour_hold, Hand.Hold)
    )
    Place.Set -> {
        val exercise = state.workout?.exercise
        val isByBody = state.setLook == SetLook.Body
        val hasBoth = exercise?.measure?.name == "WEIGHT"
        listOfNotNull(
            Halt(if (hasBoth) R.string.tour_turn else R.string.tour_turn_one, Hand.Turn, if (!isByBody) Rect(70f, 146f, 410f, 312f) else if (hasBoth) Rect(66f, 136f, 330f, 242f) else Rect(66f, 140f, 330f, 340f)),
            Halt(R.string.tour_other, Hand.Tap, if (isByBody) Rect(66f, 242f, 330f, 344f) else Rect(88f, 336f, 254f, 424f)).takeIf { hasBoth },
            Halt(R.string.tour_done, Hand.Tap, if (isByBody) Rect(188f, 350f, 292f, 454f) else if (hasBoth) Rect(268f, 324f, 380f, 436f) else Rect(184f, 324f, 296f, 436f)),
            Halt(R.string.tour_back, Hand.Back), Halt(R.string.tour_up, Hand.Up)
        )
    }
    Place.Rest -> listOf(Halt(R.string.tour_rest_more, Hand.Tap, Rect(92f, 322f, 388f, 428f)), Halt(R.string.tour_rest_go, Hand.Tap, Rect(188f, 322f, 292f, 426f)))
    else -> emptyList()
}

/** La guía de esta pantalla, la primera vez que se llega a ella: todo se oscurece menos lo que se cuenta. Un toque en cualquier sitio pasa al siguiente. */
@Composable
internal fun BoxScope.Guide(place: Place, state: WatchUiState, look: Look, tours: Tours, seen: Set<String>) {
    var isOn by remember(place) { mutableStateOf(false) }
    var at by remember(place) { mutableIntStateOf(0) }
    val stops = remember(place, state.setLook) { stopsOf(place, state) }
    val isNew = stops.isNotEmpty() && place.name !in seen
    // La pantalla puede cambiar con la guía puesta, al empezar a contar: mientras se va, sigue enseñando lo suyo
    val shown = remember { arrayOf(stops) }
    if (stops.isNotEmpty()) shown[0] = stops
    LaunchedEffect(place, isNew) {
        if (isNew) delay(SettlesIn)
        isOn = isNew
    }
    AnimatedVisibility(isOn, Modifier.matchParentSize(), enter = fadeIn(tween(260)), exit = fadeOut(tween(180))) {
        val feel = LocalFeel.current
        val next: () -> Unit = {
            feel?.tap()
            if (at < stops.lastIndex) at++ else tours.done(place.name)
        }
        BoxWithConstraints(Modifier.fillMaxSize().pointerInput(stops) { detectTapGestures { next() } }, Alignment.Center) {
            CompositionLocalProvider(LocalSide provides minOf(maxWidth, maxHeight), LocalLook provides look) { if (shown[0].isNotEmpty()) Shade(shown[0], at, next) }
        }
    }
}

@Composable
private fun Shade(stops: List<Halt>, at: Int, onNext: () -> Unit) = Box(Modifier.size(px(480)).semantics { onClick { onNext(); true } }) {
    val stop = stops[at.coerceAtMost(stops.lastIndex)]
    val hole by animateRectAsState(stop.spot?.inflate(8f) ?: Rect(240f, 240f, 240f, 240f), spring(0.8f, 300f), label = "hole")
    val beat = rememberInfiniteTransition(label = "hand").animateFloat(0f, 1f, infiniteRepeatable(tween(HandMillis, easing = LinearEasing)), label = "handAt")
    Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.clearAndSetSemantics { }) {
        val unit = size.width / 480f
        drawRect(Color.Black.copy(alpha = 0.91f))
        val spot = Rect(hole.left * unit, hole.top * unit, hole.right * unit, hole.bottom * unit)
        val round = CornerRadius(minOf(spot.height / 2, 54f * unit))
        if (spot.width > 2) {
            drawRoundRect(Color.Black, spot.topLeft, spot.size, round, blendMode = BlendMode.Clear)
            val out = spot.inflate(beat.value * 14f * unit)
            drawRoundRect(Color.White, out.topLeft, out.size, CornerRadius(round.x + beat.value * 14f * unit), Stroke(3f * unit), 1f - beat.value)
        }
        hand(stop.hand, beat.value, unit)
    }
    // El texto va en la mitad que queda libre
    val isAbove = stop.spot != null && stop.spot.center.y > 262f
    val where = if (stop.spot == null) Modifier.align(Alignment.TopCenter).padding(top = px(if (stop.hand == Hand.Up) 74 else 96)) else if (isAbove) Modifier.align(Alignment.TopCenter).padding(top = px(if (stop.spot.top > 320f) 128 else 70)) else Modifier.align(Alignment.TopCenter).padding(top = px(stop.spot.bottom + 26))
    Crossfade(stop, where.width(px(350)), tween(160), label = "stop") { shown -> Say(stringResource(shown.text), 32, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, lines = 4) }
    Row(Modifier.align(if (isAbove) Alignment.TopCenter else Alignment.BottomCenter).padding(vertical = px(34)).height(px(12)).clearAndSetSemantics { }, Arrangement.spacedBy(px(8)), Alignment.CenterVertically) {
        repeat(stops.size) { Box(Modifier.size(px(if (it == at) 12 else 8)).background(Color.White.copy(alpha = if (it == at) 1f else 0.4f), CircleShape)) }
    }
}

/** El dedo haciendo el gesto. Tocar no lo lleva: ya lo dice el aro que late alrededor. */
private fun DrawScope.hand(hand: Hand, at: Float, unit: Float) {
    fun finger(x: Float, y: Float, alpha: Float) {
        drawCircle(Color.White.copy(alpha = 0.24f * alpha), 44f * unit, Offset(x * unit, y * unit))
        drawCircle(Color.White.copy(alpha = alpha), 24f * unit, Offset(x * unit, y * unit))
    }
    val shown = if (at < 0.15f) at / 0.15f else if (at > 0.8f) (1f - at) / 0.2f else 1f
    val gone = ((at - 0.15f) / 0.6f).coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }
    when (hand) {
        Hand.Tap -> Unit
        Hand.Back -> finger(130f + 220f * gone, 300f, shown)
        Hand.Up -> finger(240f, 380f - 160f * gone, shown)
        Hand.Hold -> {
            finger(240f, 310f, shown)
            drawArc(Color.White, -90f, 360f * gone, false, Offset(182f * unit, 252f * unit), Size(116f * unit, 116f * unit), shown, Stroke(8f * unit, cap = StrokeCap.Round))
        }
        Hand.Turn -> {
            // Por el borde, como el bisel: el dedo va dejando su rastro
            val angle = -70f + 100f * gone
            edge(-70f + 90f, angle + 90f, Color.White.copy(alpha = 0.5f * shown), 14f, 222f)
            val turned = angle / 180f * Math.PI.toFloat()
            finger(240f + 214f * cos(turned), 240f + 214f * sin(turned), shown)
        }
    }
}

private const val SettlesIn = 900L
private const val HandMillis = 1_900
