package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/** Cuánto se mete por cada lado algo que está a [away] del centro, con la esfera de radio 1. En el centro nada; en el borde, lo justo para no salirse. */
internal fun tuck(away: Float, widest: Float = 0.896f): Float {
    val reach = min(0.965f, abs(away) + 0.1f)
    val fits = sqrt(0.965f * 0.965f - reach * reach)
    return (widest - fits).coerceIn(0f, widest - 0.55f)
}

internal fun dim(away: Float): Float = max(0.55f, 1f - max(0f, abs(away) - 0.25f).pow(1.6f))

/** Lo que rueda: baja con el dedo, con el bisel o con la corona, y en el borde se ve por dónde se va. */
@Composable
fun BoxScope.Rolling(state: LazyListState = rememberLazyListState(), top: Number = 74, content: LazyListScope.() -> Unit) {
    val focus = remember { FocusRequester() }
    LazyColumn(
        Modifier.fillMaxSize().rotaryScrollable(RotaryScrollableDefaults.behavior(state), focus), state, PaddingValues(top = px(top), bottom = px(150)),
        verticalArrangement = Arrangement.spacedBy(px(10)), horizontalAlignment = Alignment.CenterHorizontally, content = content
    )
    LaunchedEffect(Unit) { focus.requestFocus() }
    Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
        val info = state.layoutInfo
        val seen = info.visibleItemsInfo
        if (seen.isEmpty() || !state.canScrollForward && !state.canScrollBackward) return@Canvas
        val at = if (!state.canScrollForward) 1f else (seen.first().index - seen.first().offset / seen.first().size.toFloat().coerceAtLeast(1f)) / info.totalItemsCount
        edge(74f, 106f, Color.White.copy(alpha = 0.22f), 7f, 231f)
        edge(74f + at.coerceIn(0f, 1f) * 19f, 87f + at.coerceIn(0f, 1f) * 19f, Color.White, 7f, 231f)
    }
}

/** Una fila en píldora que se estrecha al acercarse al borde. Lo que lleva dentro se corre con ella. */
@Composable
fun RollingPill(
    title: String, detail: String, color: Color, figure: String?, onClick: () -> Unit, height: Number = 92, plate: Color = Color.Black.copy(alpha = 0.26f), tint: Color = Color.White,
    lead: (@Composable () -> Unit)? = null, trail: (@Composable () -> Unit)? = null
) {
    val away = remember { mutableFloatStateOf(0f) }
    val root = LocalView.current
    Box(
        Modifier.width(px(430)).height(px(height))
            .onGloballyPositioned { away.floatValue = ((it.positionInRoot().y + it.size.height / 2f) / root.height.coerceAtLeast(1) - 0.5f) * 2 }
            .graphicsLayer { alpha = dim(away.floatValue) }
            .drawBehind {
                val inset = tuck(away.floatValue) * root.width / 2f
                drawRoundRect(color, Offset(inset, 0f), Size(size.width - inset * 2, size.height), CornerRadius(size.height / 2))
            }
            .clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        Alignment.CenterStart
    ) {
        Row(Modifier.graphicsLayer { translationX = tuck(away.floatValue) * root.width / 2f }.padding(start = px(11)), Arrangement.spacedBy(px(14)), Alignment.CenterVertically) {
            Box(Modifier.size(px(height.toFloat() - 22)).background(plate, CircleShape), Alignment.Center) { if (lead != null) lead() else if (figure != null) Figure(figure, height.toFloat() * 0.52f, tint) }
            Column(Modifier.width(px(if (trail == null) 306 else 252))) {
                Name(title, 28, if (trail == null) 19 else 16)
                Say(detail, 22, align = TextAlign.Start)
            }
            trail?.invoke()
        }
    }
}

/** Una tarjeta de las que van debajo de la primera pantalla. */
@Composable
fun Card(color: Color = LocalLook.current.card, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.width(px(410)).clip(RoundedCornerShape(px(52))).background(color).padding(horizontal = px(30), vertical = px(20)), content = content)

/** Una línea dentro de una tarjeta: su dibujo, qué es y cuánto. */
@Composable
fun CardLine(figure: String?, title: String, detail: String, modifier: Modifier = Modifier, lead: (@Composable () -> Unit)? = null, trail: (@Composable () -> Unit)? = null) =
    Row(modifier.height(px(78)), Arrangement.spacedBy(px(13)), Alignment.CenterVertically) {
        Box(Modifier.size(px(58)).background(StrongVeil, CircleShape), Alignment.Center) { if (lead != null) lead() else if (figure != null) Figure(figure, 40) }
        Column(Modifier.weight(1f)) {
            Name(title, 25, if (trail == null) 21 else 18)
            Say(detail, 22, color = LocalLook.current.pale, align = TextAlign.Start)
        }
        trail?.invoke()
    }
