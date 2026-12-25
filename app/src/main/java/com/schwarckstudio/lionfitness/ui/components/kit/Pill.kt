package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.navigation.MorphingHeaderState
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Una fila de lista con forma de píldora que, al tocarla, se abre y enseña lo suyo sin salir de la lista. [header] es lo que se ve
 * siempre, casi siempre un [PillHeader]. Con [cover], al abrirse el encabezado deja su sitio a esa pieza. Mantenerla pulsada la abre
 * también, salvo que [onHold] haga otra cosa.
 */
@Composable
fun LionPill(
    open: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, cover: (@Composable () -> Unit)? = null, onHold: (() -> Unit)? = null, holdLabel: String? = null, header: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val motion = LionTheme.tokens.motion
    val state = stringResource(if (open) R.string.kit_open else R.string.kit_closed)
    // Una sola cuenta para todo lo que cambia de alto, y leída al medir: con las animaciones de fábrica, el marco que hace viajar los
    // carteles mide además cómo va a quedar, y una lista se colocaba en ese sitio antes de tiempo
    val grown = remember { Animatable(if (open) 1f else 0f) }
    val isShown by remember { derivedStateOf { grown.value > 0f } }
    val isMoving by remember { derivedStateOf { grown.value < 1f } }
    LaunchedEffect(open) { grown.animateTo(if (open) 1f else 0f, tween(motion.medium, easing = LionEasing)) }
    val inset by animateDpAsState(if (open && cover != null) LionSpace.x8 else LionSpace.x12, tween(motion.medium, easing = LionEasing), label = "pillInset")
    LionCard(modifier.fillMaxWidth().touchable(onToggle, onHold ?: onToggle), shape = LionShapes.RowPill, contentPadding = PaddingValues(inset)) {
        val row: @Composable () -> Unit = { Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Thumb).padding(end = LionSpace.x6), verticalAlignment = Alignment.CenterVertically, content = header) }
        Box(
            Modifier.fillMaxWidth().pressable(onToggle, scaleDown = motion.pressWide, onLongClick = onHold ?: onToggle, onLongClickLabel = holdLabel, onClickLabel = stringResource(if (open) R.string.plan_collapse else R.string.plan_expand))
                .semantics(mergeDescendants = true) { stateDescription = state }
        ) {
            if (cover == null) row() else CoverLayout({ grown.value }, open || isShown, !open || isMoving, row, cover)
        }
        if (open || isShown) Column(
            Modifier.clipToBounds().layout { measurable, constraints ->
                val placed = measurable.measure(constraints)
                layout(placed.width, (placed.height * grown.value).roundToInt()) { placed.place(0, 0) }
            }.graphicsLayer { alpha = ((grown.value - ContentFrom) / (1f - ContentFrom)).coerceIn(0f, 1f) }.fillMaxWidth().padding(top = LionSpace.x12), content = content
        )
    }
}

/** Lo que tiene que haberse abierto para que empiece a verse lo de dentro. */
private const val ContentFrom = 0.35f

/** La fila y la franja, una sobre otra: mide lo que va de una a otra, y la franja nace de la medalla, que lleva su color. */
@Composable
private fun CoverLayout(grown: () -> Float, showsCover: Boolean, showsRow: Boolean, row: @Composable () -> Unit, cover: @Composable () -> Unit) = Layout({
    Box(Modifier.graphicsLayer { alpha = (1f - grown() * 3f).coerceAtLeast(0f) }) { if (showsRow) row() }
    Box(Modifier.growsFromMedal(grown)) { if (showsCover) cover() }
}) { (small, big), constraints ->
    val closed = small.measure(constraints.copy(minHeight = 0))
    val open = big.measure(constraints.copy(minHeight = 0))
    val height = if (open.height == 0) closed.height else if (closed.height == 0) open.height else lerp(closed.height, open.height, grown())
    layout(constraints.maxWidth, height) {
        closed.place(0, 0)
        open.place(0, 0)
    }
}

/**
 * Toda la tarjeta responde al dedo, no solo su encabezado: un toque o mantenerla. Lo que lleve botón propio se queda con el suyo, y
 * el lector de pantalla sigue teniendo un solo botón, el encabezado.
 */
@Composable
private fun Modifier.touchable(onTouch: () -> Unit, onHold: () -> Unit): Modifier {
    val touch by rememberUpdatedState(onTouch)
    val hold by rememberUpdatedState(onHold)
    val haptics = rememberLionHaptics()
    return pointerInput(Unit) {
        detectTapGestures(onLongPress = { haptics.tap(); hold() }, onTap = { haptics.tick(); touch() })
    }
}

/** De la medalla de la fila a la franja entera: con [grown] a 0 es solo el círculo de la izquierda; a 1, todo. */
@Composable
private fun Modifier.growsFromMedal(grown: () -> Float): Modifier {
    val medal = with(LocalDensity.current) { LionSize.Thumb.toPx() }
    val edge = with(LocalDensity.current) { LionSpace.x4.toPx() }
    return graphicsLayer {
        val by = grown()
        if (by >= 1f) return@graphicsLayer
        clip = true
        shape = GenericShape { size, _ ->
            val tall = medal.coerceAtMost(size.height)
            val round = lerp(tall / 2, edge * 4, by)
            addRoundRect(RoundRect(lerp(edge, 0f, by), 0f, lerp(edge + tall, size.width, by), lerp(tall, size.height, by), CornerRadius(round)))
        }
        // Al empezar todavía se ve la medalla de la fila: la franja asoma encima sin que se note el relevo
        alpha = (by * 6f).coerceAtMost(1f)
    }
}

/**
 * Una lista que está arriba del todo sigue arriba cuando cambia [first], lo que lleva al principio. Sin esto se agarra a lo que se veía, y lo que
 * acaba de nacer encima queda escondido bajo la barra.
 */
@Composable
fun rememberTopList(first: Any?): LazyListState {
    val list = rememberLazyListState()
    fun atEdge(): Any? = list.layoutInfo.visibleItemsInfo.find { it.index == list.firstVisibleItemIndex }?.key.takeIf { list.firstVisibleItemScrollOffset == 0 }
    // La lista se corre antes de que se pueda preguntar si estaba arriba: se recuerda qué había en lo alto
    val top = remember { arrayOfNulls<Any>(1) }
    LaunchedEffect(list) { snapshotFlow { if (list.firstVisibleItemIndex == 0) atEdge() else null }.collect { if (it != null) top[0] = it } }
    LaunchedEffect(first) { if (top[0] != null && atEdge() == top[0]) list.scrollToItem(0) }
    return list
}

/**
 * Al abrir o cerrar algo de una lista, eso se queda donde se tocó. Si no, la lista se agarra a lo primero que se ve: cuando lo que se
 * pliega está más arriba, todo lo demás da un salto. Si lo que se abre no cabe por abajo, sube lo justo mientras crece; con un [header]
 * abierto encima, primero se encoge él. Devuelve con qué avisarle, dándole la clave de lo que se toca, justo antes de cambiarlo.
 */
@Composable
fun rememberListHold(list: LazyListState, header: MorphingHeaderState? = null): (key: Any) -> Unit {
    val scope = rememberCoroutineScope()
    val long = LionTheme.tokens.motion.medium + SettleMillis
    return remember(list, long, header) {
        var job: Job? = null
        { key: Any ->
            job?.cancel()
            job = scope.launch {
                fun held() = list.layoutInfo.visibleItemsInfo.find { it.key == key }
                var y = held()?.offset ?: return@launch
                var gaveWay = false
                val start = withFrameNanos { it }
                // Se pide dentro del fotograma, junto con lo que avanza la animación: pedido después, lo gastaría una medida con los altos de
                // antes, y la de verdad se haría sin él
                while (withFrameNanos { now ->
                        val item = held()
                        // Si la persona se pone a deslizar, manda ella
                        val goesOn = item != null && !list.isScrollInProgress && now - start < long * 1_000_000L
                        if (goesOn) {
                            val info = list.layoutInfo
                            // El encabezado abierto empuja la lista hacia abajo: es sitio que falta por ahí
                            val room = info.viewportEndOffset - info.afterContentPadding - (header?.extraPx ?: 0f).roundToInt()
                            val missing = y + item.size - room
                            if (missing > 0) {
                                val given = header?.moveBy(missing.toFloat())?.roundToInt() ?: 0
                                if (given > 0) gaveWay = true
                                y = (y - missing + given).coerceIn(minOf(0, y), y)
                            }
                            list.requestScrollToItem(item.index, -y)
                        }
                        goesOn
                    }) Unit
                if (gaveWay && !list.isScrollInProgress) header?.settle(closing = true)
            }
        }
    }
}

/** Lo que se sigue sujetando después de la animación, por si el último fotograma llega tarde. */
private const val SettleMillis = 80

/** Una píldora que no se abre: lleva a otra parte o, sin [onClick], solo cuenta algo. */
@Composable
fun LionPill(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, header: @Composable RowScope.() -> Unit) {
    LionCard(modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x12), onClick = onClick) {
        Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Thumb).padding(end = LionSpace.x6), verticalAlignment = Alignment.CenterVertically, content = header)
    }
}

/** Lo que lleva una píldora: el círculo, qué es, y a la derecha su cifra con una nota debajo. */
@Composable
fun RowScope.PillHeader(
    title: String, subtitle: String?, value: String? = null, note: String? = null, noteColor: Color = LionTheme.colors.TextSecondary,
    trailing: @Composable (RowScope.() -> Unit)? = null, leading: @Composable () -> Unit
) {
    leading()
    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
        PillTitle(title)
        if (!subtitle.isNullOrBlank()) Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    if (value != null) Column(horizontalAlignment = Alignment.End) {
        Text(value, style = LionType.number, color = LionTheme.colors.TextPrimary, maxLines = 1)
        if (note != null) Text(note, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), color = noteColor, textAlign = TextAlign.End, maxLines = 1)
    }
    trailing?.invoke(this)
}

@Composable
fun PillTitle(text: String, modifier: Modifier = Modifier, lines: Int = 1) =
    Text(text, modifier, LionTheme.colors.TextPrimary, style = LionType.title, maxLines = lines, overflow = TextOverflow.Ellipsis)

/** La flecha que dice que algo se abre y da media vuelta al abrirse. Va dentro de lo que se toca: no se toca ella. */
@Composable
fun OpenArrow(open: Boolean, modifier: Modifier = Modifier) {
    val motion = LionTheme.tokens.motion
    val turn by animateFloatAsState(if (open) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "openArrow")
    Icon(UiIcons.ChevronDown, null, tint = LionTheme.colors.TextTertiary, modifier = modifier.size(LionIcon.Row).rotate(turn))
}

/** El rótulo de una parte de la lista y, a la derecha, cuántos hay o de dónde salen. Con [onNote], eso se toca y lleva a todos. */
@Composable
fun ListLabel(text: String, modifier: Modifier = Modifier, note: String? = null, onNote: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(horizontal = LionSpace.x12), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(text, Modifier.weight(1f).semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
        if (note != null && onNote != null) Box(Modifier.pressable(onNote).heightIn(min = LionSize.Medium), contentAlignment = Alignment.Center) {
            Text(note, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.AccentText, maxLines = 1)
        } else if (note != null) Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
