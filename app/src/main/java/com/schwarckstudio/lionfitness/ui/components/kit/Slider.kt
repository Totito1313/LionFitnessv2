package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn
import kotlin.math.roundToInt


/** El valor que toca en [fraction] del recorrido, pegado al paso más cercano. */
internal fun sliderValue(fraction: Float, range: IntRange, step: Int): Int {
    val raw = range.first + fraction.coerceIn(0f, 1f) * (range.last - range.first)
    return (range.first + ((raw - range.first) / step).roundToInt() * step).coerceIn(range.first, range.last)
}

/**
 * El deslizador: una pista gruesa que se llena de color y vibra en cada paso. Solo responde al arrastre de
 * lado, así que bajar por la pantalla con el dedo encima no cambia el valor.
 *
 * [label] y [valueText] son lo que dice el lector de pantalla. [onChange] llega en cada paso.
 */
@Composable
fun LionSlider(
    value: Int,
    onChange: (Int) -> Unit,
    range: IntRange,
    label: String,
    modifier: Modifier = Modifier,
    step: Int = 1,
    valueText: String = value.toString(),
    enabled: Boolean = true,
    color: Color = LionTheme.colors.Primary,
    onChangeFinished: () -> Unit = {}
) {
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    val finished by rememberUpdatedState(onChangeFinished)
    var dragging by remember { mutableStateOf(false) }
    val trackSize = LionTheme.tokens.toggle.track.dp
    val thumbLength = LionTheme.tokens.toggle.thumb.dp
    val scale by animateFloatAsState(if (dragging) 0.9f else 1f, LionTheme.tokens.motion.let { spring(it.popDamping, it.popStiffness) }, label = "sliderThumb")
    val corner by animateDpAsState(if (dragging) trackSize / 2 else 0.dp, label = "sliderFill")
    val fraction = ((value - range.first) / (range.last - range.first).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier.alpha(if (enabled) 1f else 0.5f).fillMaxWidth().height(LionSpace.touch)
            .semantics {
                contentDescription = label
                stateDescription = valueText
                if (!enabled) disabled()
                setProgress { target ->
                    val next = sliderValue((target - range.first) / (range.last - range.first), range, step)
                    if (next == current) false else {
                        change(next)
                        finished()
                        true
                    }
                }
            }
            .progressSemantics(value.toFloat(), range.first.toFloat()..range.last.toFloat(), ((range.last - range.first) / step - 1).coerceAtLeast(0)),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val thumb = with(density) { thumbLength.toPx() }
        val length = (constraints.maxWidth - thumb).coerceAtLeast(1f)

        fun moveTo(x: Float) {
            val next = sliderValue((x - thumb / 2) / length, range, step)
            if (next == current) return
            haptics.step()
            change(next)
        }
        Box(
            Modifier.fillMaxWidth().fillMaxHeight()
                .pointerInput(enabled, length, range, step) {
                    if (enabled) detectTapGestures { moveTo(it.x); finished() }
                }
                .pointerInput(enabled, length, range, step) {
                    if (!enabled) return@pointerInput
                    fun end() {
                        dragging = false
                        finished()
                    }
                    detectHorizontalDragGestures(onDragStart = { dragging = true; moveTo(it.x) }, onDragEnd = ::end, onDragCancel = ::end) { event, _ ->
                        event.consume()
                        moveTo(event.position.x)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(Modifier.fillMaxWidth().height(trackSize).frostControl(LionShapes.Pill, solid = LionTheme.colors.Neutral)) {
                Box(
                    Modifier.fillMaxHeight().width(with(density) { (fraction * length + thumb / 2).toDp() })
                        .clip(RoundedCornerShape(topEnd = corner, bottomEnd = corner)).background(color)
                )
            }
            Box(
                Modifier.offset(x = with(density) { (length * fraction).toDp() }).size(thumbLength, trackSize)
                    .graphicsLayer { scaleX = scale; scaleY = scale }.background(color, LionShapes.Pill),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(thumbLength - LionSpace.x4, trackSize - LionSpace.x4).shadow(2.dp, LionShapes.Pill).background(contentColorOn(color), LionShapes.Pill))
            }
        }
    }
}
