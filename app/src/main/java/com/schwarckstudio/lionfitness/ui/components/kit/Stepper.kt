package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.movedRange
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.coroutines.delay

/** Un número que se sube y se baja de a poco. Dejando el dedo puesto, corre. [valueText] lo escribe con su unidad si hace falta. */
@Composable
fun LionStepper(
    value: Int,
    onChange: (Int) -> Unit,
    range: IntRange,
    label: String,
    modifier: Modifier = Modifier,
    step: Int = 1,
    unit: String? = null,
    valueText: String = value.toString(),
    enabled: Boolean = true
) {
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    fun move(by: Int) {
        val next = (current + by).coerceIn(range)
        if (next == current) return
        haptics.step()
        change(next)
    }
    Row(
        modifier.alpha(if (enabled) 1f else 0.5f).semantics {
            contentDescription = label
            stateDescription = listOfNotNull(valueText, unit).joinToString(" ")
        }.frostControl(LionShapes.Button).height(LionTheme.tokens.field.height.dp).padding(horizontal = LionSpace.x4),
        // A todo lo ancho, un botón en cada punta y la cifra en medio
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        StepperButton(UiIcons.Minus, stringResource(R.string.kit_less), enabled && value > range.first) { move(-step) }
        // El sitio es siempre el del número más largo: al pasar de 9 a 10 los botones no se mueven
        Box(Modifier.weight(1f, fill = false).widthIn(min = LionSpace.touch * 1.5f), contentAlignment = Alignment.Center) {
            RollingFigure(valueText, LionType.tile, unit = unit)
        }
        StepperButton(UiIcons.Plus, stringResource(R.string.kit_more), enabled && value < range.last) { move(step) }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, description: String, enabled: Boolean, onStep: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val step by rememberUpdatedState(onStep)
    val hold = LocalViewConfiguration.current.longPressTimeoutMillis
    LaunchedEffect(pressed, enabled) {
        if (!pressed || !enabled) return@LaunchedEffect
        delay(hold)
        var wait = RepeatFrom
        while (true) {
            step()
            delay(wait)
            // Cada vez más deprisa
            wait = (wait * 9 / 10).coerceAtLeast(RepeatTo)
        }
    }
    Box(
        Modifier.pressable({ step() }, enabled = enabled, source = source, haptic = null, onLongClick = {}).size(LionSpace.touch - LionSpace.x4)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = LionTheme.colors.TextPrimary.copy(alpha = if (enabled) 1f else 0.3f), modifier = Modifier.size(LionIcon.Row)) }
}

/** Lo que espera entre un paso y otro al dejar el dedo puesto: al empezar y cuando ya va lanzado. */
private const val RepeatFrom = 160L
private const val RepeatTo = 45L

/** Desde dónde hasta dónde: el mismo deslizador con dos agarres, que no se cruzan. Se mueve el que quede más cerca del dedo. */
@Composable
fun LionRangeSlider(
    value: IntRange,
    onChange: (IntRange) -> Unit,
    range: IntRange,
    label: String,
    modifier: Modifier = Modifier,
    step: Int = 1,
    valueText: @Composable (Int) -> String = { it.toString() },
    enabled: Boolean = true,
    color: Color = LionTheme.colors.Primary
) {
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    // Cuál se está moviendo: el de la izquierda, el de la derecha o ninguno
    var holding by remember { mutableStateOf<Boolean?>(null) }
    val track = LionTheme.tokens.toggle.track.dp
    val length = LionTheme.tokens.toggle.thumb.dp
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(modifier.alpha(if (enabled) 1f else 0.5f).fillMaxWidth().height(LionSpace.touch), contentAlignment = Alignment.Center) {
        val thumb = with(density) { length.toPx() }
        // Cada agarre tiene su propio sitio: con los dos en el mismo valor, quedan uno al lado del otro
        val room = (constraints.maxWidth - thumb * 2).coerceAtLeast(1f)
        val wide = constraints.maxWidth.toFloat()
        val total = (range.last - range.first).coerceAtLeast(1).toFloat()
        fun place(at: Int) = (at - range.first) / total * room
        fun valueAt(x: Float, start: Boolean) = sliderValue(((if (rtl) wide - x else x) - if (start) thumb / 2 else thumb * 1.5f) / room, range, step)
        fun grab(x: Float): Boolean {
            // El que quede más cerca. Nunca están en el mismo punto: con el mismo valor, uno va al lado del otro
            val at = if (rtl) wide - x else x
            return abs(at - place(current.first) - thumb / 2) < abs(at - place(current.last) - thumb * 1.5f)
        }
        fun move(x: Float, start: Boolean) {
            val next = movedRange(current, start, valueAt(x, start))
            if (next == current) return
            haptics.step()
            change(next)
        }
        Box(
            Modifier.fillMaxSize()
                .pointerInput(enabled, room, range, step) { if (enabled) detectTapGestures { move(it.x, grab(it.x)) } }
                .pointerInput(enabled, room, range, step) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(onDragStart = { holding = grab(it.x); move(it.x, holding == true) }, onDragEnd = { holding = null }, onDragCancel = { holding = null }) { event, _ ->
                        event.consume()
                        move(event.position.x, holding == true)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val from = with(density) { place(value.first).toDp() }
            val to = with(density) { place(value.last).toDp() + length }
            Box(Modifier.fillMaxWidth().height(track).frostControl(LionShapes.Pill))
            Box(Modifier.offset(x = from).width(to - from + length).height(track).background(color, LionShapes.Pill))
            RangeThumb(value.first, range.first..value.last, holding == true, stringResource(R.string.kit_range_from, label), valueText(value.first), step, color, Modifier.offset(x = from)) {
                change(movedRange(current, true, it))
            }
            RangeThumb(value.last, value.first..range.last, holding == false, stringResource(R.string.kit_range_to, label), valueText(value.last), step, color, Modifier.offset(x = to)) {
                change(movedRange(current, false, it))
            }
        }
    }
}

@Composable
private fun RangeThumb(at: Int, range: IntRange, held: Boolean, label: String, text: String, step: Int, color: Color, modifier: Modifier, onMove: (Int) -> Unit) {
    val motion = LionTheme.tokens.motion
    val toggle = LionTheme.tokens.toggle
    val scale by animateFloatAsState(if (held) 0.9f else 1f, spring(motion.popDamping, motion.popStiffness), label = "rangeThumb")
    Box(
        modifier.size(toggle.thumb.dp, toggle.track.dp).semantics {
            contentDescription = label
            stateDescription = text
            progressBarRangeInfo = ProgressBarRangeInfo(at.toFloat(), range.first.toFloat()..range.last.toFloat().coerceAtLeast(range.first + 1f), 0)
            setProgress { target ->
                // El lector pide un poco más o un poco menos: como poco, un paso
                val next = (at + ((target - at) / step).let { if (it > 0) ceil(it) else floor(it) }.toInt() * step).coerceIn(range)
                (next != at).also { if (it) onMove(next) }
            }
        }.graphicsLayer { scaleX = scale; scaleY = scale },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(toggle.thumb.dp - LionSpace.x4, toggle.track.dp - LionSpace.x4).shadow(2.dp, LionShapes.Pill).background(contentColorOn(color), LionShapes.Pill))
    }
}

/** Lo que se pregunta a la izquierda y con qué se contesta a la derecha. */
@Composable
fun AskedRow(label: String, control: @Composable (label: String) -> Unit) = Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(label, Modifier.weight(1f).padding(end = LionSpace.x10), LionTheme.colors.TextPrimary, style = LionType.body)
    control(label)
}
