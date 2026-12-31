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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import kotlin.math.abs
import kotlin.math.pow

/**
 * De qué tamaño se ve una fila que está a [away] del centro, con la esfera de radio 1. Es la curva de las listas de Samsung, medida en los Ajustes de un Galaxy Watch9: hasta medio
 * camino no cambia nada, y solo en el último tramo encoge de verdad.
 */
internal fun sizeAt(away: Float): Float = 1f - 0.652f * (abs(away).coerceAtMost(1.15f) - 0.2f).coerceAtLeast(0f).pow(2.9f)

/** Encoge entera una fila, con su fondo y su letra, al acercarse al borde. Se apoya en el lado que mira al centro, y así la separación con la siguiente no cambia. */
@Composable
fun Modifier.rolls(): Modifier {
    val away = remember { mutableFloatStateOf(0f) }
    val root = LocalView.current
    return onGloballyPositioned { away.floatValue = ((it.positionInRoot().y + it.size.height / 2f) / root.height.coerceAtLeast(1) - 0.5f) * 2 }.graphicsLayer {
        val size = sizeAt(away.floatValue)
        scaleX = size
        scaleY = size
        transformOrigin = TransformOrigin(0.5f, if (away.floatValue < 0) 1f else 0f)
    }
}

/** Si esta pantalla es la de delante. La que asoma al deslizar para volver, no: no puede quedarse con el bisel. */
internal val LocalIsFront = staticCompositionLocalOf { true }

/** El bisel habla con esta pantalla mientras esté delante, también al volver de otra ventana, como la de un permiso. */
@Composable
internal fun TakesBezel(focus: FocusRequester) {
    val isFront = LocalIsFront.current && LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFront) { if (isFront) focus.requestFocus() }
}

/** Lo que rueda: baja con el dedo, con el bisel o con la corona, y en el borde se ve por dónde se va. */
@Composable
fun BoxScope.Rolling(state: LazyListState = rememberLazyListState(), top: Number = 74, hasBar: () -> Boolean = { true }, content: LazyListScope.() -> Unit) {
    val focus = remember { FocusRequester() }
    LazyColumn(
        Modifier.fillMaxSize().rotaryScrollable(RotaryScrollableDefaults.behavior(state), focus), state, PaddingValues(top = px(top), bottom = px(150)),
        verticalArrangement = Arrangement.spacedBy(px(14)), horizontalAlignment = Alignment.CenterHorizontally, content = content
    )
    TakesBezel(focus)
    Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
        val info = state.layoutInfo
        val seen = info.visibleItemsInfo
        if (!hasBar() || seen.isEmpty() || !state.canScrollForward && !state.canScrollBackward) return@Canvas
        val at = if (!state.canScrollForward) 1f else (seen.first().index - seen.first().offset / seen.first().size.toFloat().coerceAtLeast(1f)) / info.totalItemsCount
        edge(74f, 106f, Color.White.copy(alpha = 0.22f), 7f, 231f)
        edge(74f + at.coerceIn(0f, 1f) * 19f, 87f + at.coerceIn(0f, 1f) * 19f, Color.White, 7f, 231f)
    }
}

/** Una fila en píldora. */
@Composable
fun RollingPill(
    title: String, detail: String, color: Color, figure: String?, onClick: () -> Unit, height: Number = 100, plate: Color = Color.Black.copy(alpha = 0.26f), tint: Color = Color.White,
    titleColor: Color = Color.White, detailColor: Color = Color.White, lead: (@Composable () -> Unit)? = null, trail: (@Composable () -> Unit)? = null
) {
    val feel = LocalFeel.current
    Row(
        Modifier.rolls().width(px(RowWide)).height(px(height)).clip(CircleShape).background(color).clickable(role = Role.Button) { feel?.tap(); onClick() }.padding(start = px(13), end = px(30)),
        Arrangement.spacedBy(px(15)), Alignment.CenterVertically
    ) {
        Box(Modifier.size(px(height.toFloat() - 26)).background(plate, CircleShape), Alignment.Center) { if (lead != null) lead() else if (figure != null) Figure(figure, height.toFloat() * 0.5f, tint) }
        Column(Modifier.weight(1f)) {
            Name(title, 28, if (trail == null) 20 else 17, color = titleColor)
            Say(detail, 22, color = detailColor, align = TextAlign.Start)
        }
        trail?.invoke()
    }
}

/** Lo que mide de ancho una fila, como en los Ajustes de Samsung. */
internal const val RowWide = 452

/** Una tarjeta de las que van debajo de la primera pantalla. No encoge ella, sino cada línea de dentro. */
@Composable
fun Card(color: Color = LocalLook.current.card, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.width(px(RowWide)).clip(RoundedCornerShape(px(56))).background(color).then(modifier).padding(horizontal = px(34), vertical = px(20)), content = content)

/** Una línea dentro de una tarjeta: su dibujo, qué es y cuánto. */
@Composable
fun CardLine(figure: String?, title: String, detail: String, modifier: Modifier = Modifier, plate: Color = StrongVeil, lead: (@Composable () -> Unit)? = null, trail: (@Composable () -> Unit)? = null) =
    Row(Modifier.rolls().then(modifier).height(px(80)), Arrangement.spacedBy(px(14)), Alignment.CenterVertically) {
        Box(Modifier.size(px(58)).background(plate, CircleShape), Alignment.Center) { if (lead != null) lead() else if (figure != null) Figure(figure, 40) }
        Column(Modifier.weight(1f)) {
            Name(title, 26, if (trail == null) 22 else 19)
            Say(detail, 22, color = LocalLook.current.pale, align = TextAlign.Start)
        }
        trail?.invoke()
    }
