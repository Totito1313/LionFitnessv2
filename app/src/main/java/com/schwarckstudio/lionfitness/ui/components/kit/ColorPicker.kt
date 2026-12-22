package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.Hsv
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.roundToInt

/** Todos los tonos, del rojo al rojo. */
val HueStops: List<Color> = List(7) { Color.hsv((it * 60f) % 360f, 1f, 1f) }

/** Las orillas del cuadro, que son las mismas en cualquier tema: sin saturación y sin brillo. */
private val Unsaturated = Color.hsv(0f, 0f, 1f)
private val Unlit = Color.hsv(0f, 0f, 0f)

/** Lo que se mueve la saturación o el brillo desde el lector de pantalla. */
private const val SpokenStep = 0.1f

/**
 * Elegir un color arrastrando un punto: en el cuadro, más vivo hacia la derecha y más oscuro hacia abajo; en la barra,
 * el tono. Con [opacity] lleva otra barra para cuánto deja ver lo de atrás. [onChange] llega con cada movimiento.
 */
@Composable
fun LionColorPicker(color: Hsv, onChange: (Hsv) -> Unit, modifier: Modifier = Modifier, opacity: Boolean = false) {
    val pure = Color.hsv(color.hue.coerceIn(0f, 360f), 1f, 1f)
    val solid = color.copy(alpha = 1f).toColor()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
        Square(color, pure, solid, onChange)
        Bar(
            color.hue / 360f, Brush.horizontalGradient(HueStops), pure, stringResource(R.string.kit_hue),
            stringResource(R.string.kit_degrees, color.hue.roundToInt())
        ) { onChange(color.copy(hue = it * 360f)) }
        if (opacity) Bar(
            color.alpha, Brush.horizontalGradient(listOf(solid.copy(alpha = 0f), solid)), color.toColor(), stringResource(R.string.kit_opacity),
            stringResource(R.string.kit_percent, (color.alpha * 100).roundToInt()), under = LionTheme.colors.Neutral
        ) { onChange(color.copy(alpha = it)) }
    }
}

@Composable
private fun Square(color: Hsv, pure: Color, solid: Color, onChange: (Hsv) -> Unit) {
    val now by rememberUpdatedState(color)
    val change by rememberUpdatedState(onChange)
    val name = stringResource(R.string.kit_shade)
    val state = stringResource(R.string.kit_shade_state, (color.saturation * 100).roundToInt(), (color.value * 100).roundToInt())
    val spoken = listOf(
        stringResource(R.string.kit_more_vivid) to Offset(SpokenStep, 0f), stringResource(R.string.kit_less_vivid) to Offset(-SpokenStep, 0f),
        stringResource(R.string.kit_lighter) to Offset(0f, SpokenStep), stringResource(R.string.kit_darker) to Offset(0f, -SpokenStep)
    )
    val thumb = LionTheme.tokens.picker.thumb.dp
    Box(
        Modifier.fillMaxWidth().height(LionTheme.tokens.picker.square.dp)
            // El círculo no se sale del cuadro: en una orilla se queda dentro, entero
            .drawWithContent {
                drawContent()
                val radius = thumb.toPx() / 2
                val x = (now.saturation * size.width).coerceIn(radius, size.width - radius)
                thumb(Offset(x, ((1f - now.value) * size.height).coerceIn(radius, size.height - radius)), solid, radius)
            }
            .clip(LionShapes.Cell)
            .background(pure)
            .background(Brush.horizontalGradient(listOf(Unsaturated, Unsaturated.copy(alpha = 0f))))
            .background(Brush.verticalGradient(listOf(Unlit.copy(alpha = 0f), Unlit)))
            .semantics {
                contentDescription = name
                stateDescription = state
                customActions = spoken.map { (label, by) ->
                    CustomAccessibilityAction(label) {
                        change(now.copy(saturation = (now.saturation + by.x).coerceIn(0f, 1f), value = (now.value + by.y).coerceIn(0f, 1f)))
                        true
                    }
                }
            }
            .follow { x, y -> change(now.copy(saturation = x, value = 1f - y)) }
    )
}

@Composable
private fun Bar(value: Float, brush: Brush, color: Color, label: String, state: String, under: Color = color, onChange: (Float) -> Unit) {
    val now by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    val thumb = LionTheme.tokens.picker.thumb.dp
    Box(
        Modifier.fillMaxWidth().height(LionTheme.tokens.picker.bar.dp)
            .drawWithContent {
                drawContent()
                val radius = thumb.toPx() / 2
                thumb(Offset(radius + now.coerceIn(0f, 1f) * (size.width - 2 * radius), size.height / 2), color, radius)
            }
            .clip(LionShapes.Pill).background(under).background(brush)
            .semantics {
                contentDescription = label
                stateDescription = state
                setProgress { change(it.coerceIn(0f, 1f)); true }
            }
            .progressSemantics(value.coerceIn(0f, 1f))
            .follow(inset = LionTheme.tokens.picker.thumb / 2) { x, _ -> change(x) }
    )
}

/** Sigue al dedo desde que toca, sin esperar a que se decida hacia dónde va. [inset], en dp, es lo que no llega a pisar en cada punta. */
@Composable
private fun Modifier.follow(inset: Float = 0f, onMove: (x: Float, y: Float) -> Unit): Modifier {
    val haptics = rememberLionHaptics()
    val move by rememberUpdatedState(onMove)
    return pointerInput(haptics, inset) {
        val edge = inset.dp.toPx()
        fun report(at: Offset) = move(((at.x - edge) / (size.width - 2 * edge)).coerceIn(0f, 1f), (at.y / size.height).coerceIn(0f, 1f))
        awaitEachGesture {
            val down = awaitFirstDown()
            haptics.tick()
            report(down.position)
            down.consume()
            drag(down.id) {
                report(it.position)
                it.consume()
            }
            haptics.tick()
        }
    }
}

/** Blanco con un aro fino oscuro por fuera: se ve sobre cualquier color. */
private fun DrawScope.thumb(center: Offset, color: Color, radius: Float) {
    val ring = 3.dp.toPx()
    drawCircle(Unlit.copy(alpha = 0.28f), radius, center, style = Stroke(1.dp.toPx()))
    drawCircle(color.copy(alpha = 1f), radius - ring / 2, center)
    drawCircle(Unsaturated, radius - ring / 2, center, style = Stroke(ring))
}
