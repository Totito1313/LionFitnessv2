package com.schwarckstudio.lionfitness.ui.screens.training.components

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/** De una cifra a la siguiente: el dedo mueve la rueda lo mismo que se mueve él. */
private val Notch = 47.dp

/** Cuántas se dibujan a cada lado: girando deprisa asoma más de una. */
private const val Around = 2

/** Entre dos golpes de la rueda en la mano: más seguidos se vuelven un zumbido. */
private const val TickGapMillis = 26L

/**
 * Una cifra como en una rueda: encima, la anterior; debajo, la siguiente. Se tocan, se gira o se escribe, que con las manos cansadas cada
 * uno acierta con lo suyo. Al soltarla sigue con la fuerza que llevaba y se posa en una cifra exacta.
 */
@Composable
internal fun WheelInput(figure: SetFigure, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    val haptics = rememberLionHaptics()
    val scope = rememberCoroutineScope()
    val now by rememberUpdatedState(figure)
    val draft = remember { NumberDraft(figure.text) }
    val spin = remember { WheelSpin() }
    spin.follow(figure.text)
    var focused by remember { mutableStateOf(false) }
    val notch = with(LocalDensity.current) { Notch.toPx() }
    val job = remember { arrayOfNulls<Job>(1) }
    fun goTo(steps: Int, velocity: Float = 0f) {
        val at = if (now.after(steps) != null || steps == 0) steps else return haptics.reject()
        job[0]?.cancel()
        job[0] = scope.launch { spin.goTo(at, velocity) { draft.put(now.put(it)) } }
    }
    // Hasta dónde se puede girar por cada lado, sin buscar más allá de lo que da un tirón
    fun reach(side: Int): Int = (1..Farthest).takeWhile { now.after(it * side) != null }.lastOrNull()?.times(side) ?: 0
    LaunchedEffect(spin) {
        var last = 0L
        snapshotFlow { spin.nearest }.drop(1).collect {
            val time = SystemClock.uptimeMillis()
            if (time - last >= TickGapMillis && !spin.isStill) {
                last = time
                haptics.roll()
            }
        }
    }
    val fill by animateColorAsState(if (figure.error) colors.NegativeText.copy(alpha = LionVeil.Soft) else if (focused) colors.InfoText.copy(alpha = LionVeil.Soft) else colors.Cell, label = "wheel")
    val ink = if (figure.error) colors.NegativeText else colors.TextPrimary
    val big = LionType.display.copy(textAlign = TextAlign.Center, color = ink)
    val long = LionType.figure.copy(textAlign = TextAlign.Center, color = ink)
    val unitStyle = LionType.control.copy(fontWeight = FontWeight.Bold)
    val measurer = rememberTextMeasurer()
    fun styleOf(text: String) = if (text.length > 5) long else big
    var ends by remember { mutableStateOf(0 to 0) }
    Box(
        modifier.height(LionSize.Row + LionSize.Medium * 2).draggable(
            rememberDraggableState { spin.drag(-it / notch, ends.first, ends.second) }, Orientation.Vertical, enabled = !figure.readOnly && !focused,
            onDragStarted = { job[0]?.cancel(); ends = reach(-1) to reach(1) },
            // Hacia arriba es sumar: la que viene por debajo es la mayor
            onDragStopped = { velocity -> goTo(spin.restingFrom(-velocity / notch, ends.first, ends.second), -velocity / notch) }
        ), Alignment.Center
    ) {
        Box(Modifier.fillMaxWidth().height(LionSize.Row).background(fill, LionShapes.Card))
        // Las que pasan. La del centro, parada, la pone el campo donde se escribe
        if (!focused) for (step in spin.nearest - Around..spin.nearest + Around) key(step) {
            val text = figure.after(step)
            if (text != null && text.isNotEmpty() && !(step == 0 && spin.isStill)) Text(
                text, Modifier.clearAndSetSemantics { }.graphicsLayer {
                    val away = step - spin.turn
                    val far = abs(away)
                    translationY = away * notch
                    val size = lerp(1f, NextSize, far.coerceAtMost(1f))
                    scaleX = size
                    scaleY = size
                    alpha = if (far <= 1f) lerp(1f, NextInk, far) else (NextInk * (1f - (far - 1f) * 2.2f)).coerceAtLeast(0f)
                }, style = styleOf(text), maxLines = 1, softWrap = false
            )
        }
        Column(Modifier.fillMaxSize()) {
            Neighbour(figure.less, figure.lessDescription) { goTo(spin.next(-1)) }
            Spacer(Modifier.height(LionSize.Row))
            Neighbour(figure.more, figure.moreDescription) { goTo(spin.next(1)) }
        }
        NumberField(
            figure.text, draft, figure.label, ::styleOf, figure.onType, Modifier.fillMaxWidth().graphicsLayer { alpha = if (spin.isStill || focused) 1f else 0f }, figure.keyboard, figure.ime, figure.readOnly, { focused = it }
        ) { isEmpty, style, inner ->
            Box(Modifier.fillMaxWidth().height(LionSize.Row).padding(horizontal = LionSpace.x10), Alignment.Center) {
                Box(Modifier.width(IntrinsicSize.Min), Alignment.Center) {
                    if (isEmpty) Text("—", style = style, color = colors.TextTertiary.copy(alpha = LionVeil.Strong), maxLines = 1)
                    inner()
                }
            }
        }
        // La unidad va pegada a la cifra que haya en el centro, sin moverla de su eje
        // Con el cronómetro en marcha no hay otras cifras alrededor: la del centro es la que se ve
        val centre = (if (focused) draft.value.text else if (spin.isStill) figure.text else figure.after(spin.nearest).orEmpty()).ifEmpty { "—" }
        val gap = with(LocalDensity.current) { LionSpace.x4.roundToPx() }
        val half = remember(centre, big, long) { measurer.measure(centre, styleOf(centre), maxLines = 1).size.width / 2 }
        Text(
            figure.unit, Modifier.clearAndSetSemantics { }.layout { measurable, constraints ->
                val placed = measurable.measure(constraints.copy(minWidth = 0))
                layout(0, 0) { placed.place(half + gap, -placed.height / 2 + gap) }
            }, colors.TextSecondary, style = unitStyle, maxLines = 1, softWrap = false
        )
    }
}

/** Lo más lejos que se busca una cifra: ni el tirón más fuerte pasa de aquí. */
private const val Farthest = 60

/** El tamaño y la tinta de las de al lado, frente a la del centro. */
private const val NextSize = 0.52f
private const val NextInk = 0.42f

/** Donde se toca para pasar a la de al lado. */
@Composable
private fun Neighbour(text: String?, description: String, onTap: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(LionSize.Medium).then(if (text == null) Modifier else Modifier.pressable(onTap, scaleDown = 1f).semantics { contentDescription = "$description, $text" })
    )
}
