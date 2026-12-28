package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.markOf
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import kotlin.math.roundToInt

/** Dónde se señala un músculo: por qué lado del cuerpo y, si va a los dos lados del eje, en cuál. */
private enum class Side { Middle, Left, Right }
private class Spot(val muscle: Muscle, val isBack: Boolean, val side: Side)

/** Los que se señalan siempre; los demás se tocan en el cuerpo, y salen aquí cuando ya llevan algo. */
private val Usual = listOf(
    Spot(Muscle.CHEST, false, Side.Middle), Spot(Muscle.DELTS, false, Side.Left), Spot(Muscle.BICEPS, false, Side.Left), Spot(Muscle.ABDOMINALS, false, Side.Middle), Spot(Muscle.QUADS, false, Side.Left),
    Spot(Muscle.TRAPS, true, Side.Middle), Spot(Muscle.LATS, true, Side.Middle), Spot(Muscle.TRICEPS, true, Side.Right), Spot(Muscle.GLUTES, true, Side.Middle), Spot(Muscle.HAMSTRINGS, true, Side.Left), Spot(Muscle.CALVES, true, Side.Right)
)

private fun spotsFor(counts: Map<Muscle, Int>, front: BodyShapes, back: BodyShapes): List<Spot> =
    Usual + counts.keys.filter { muscle -> Usual.none { it.muscle == muscle } }.map { Spot(it, back.shownOf(it.parts) > front.shownOf(it.parts), Side.Right) }

private fun Spot.at(shapes: BodyShapes): Offset? {
    val pieces = shapes.pieces.filter { it.part?.muscle == muscle }.ifEmpty { return null }
    if (side == Side.Middle) return shapes.boundsOf(muscle.parts)?.center
    // La pieza más grande dice mejor dónde está que la media de todas
    val half: Rect = pieces.maxBy { it.half.width * it.half.height }.half
    return if (side == Side.Left) half.center else Offset(BodyShapes.WIDTH - half.center.x, half.center.y)
}

/** De frente y de espaldas, cada músculo con un botón para ponerle ejercicios o, si ya los tiene, con cuántos lleva. Tocar el músculo hace lo mismo. */
@Composable
fun MusclePicker(work: BodyWork, counts: Map<Muscle, Int>, color: Color, onPick: (Muscle) -> Unit, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    val front = BodyShapes.front(form)
    val back = BodyShapes.back(form)
    val colors = bodyColors(color)
    val helper = LionTheme.tokens.poster.helper
    val spots = remember(counts.keys, form) { spotsFor(counts, front, back).mapNotNull { spot -> spot.at(if (spot.isBack) back else front)?.let { spot to it } } }
    val pick by rememberUpdatedState(onPick)
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val size = with(density) { Size(maxWidth.toPx(), maxHeight.toPx()) }
        val scale = minOf(size.height / BodyShapes.HEIGHT, size.width / 2 / front.whole.width)
        fun origin(isBack: Boolean) = Offset(size.width * (if (isBack) 0.75f else 0.25f) - BodyShapes.WIDTH / 2 * scale, (size.height - BodyShapes.HEIGHT * scale) / 2)
        Canvas(
            Modifier.fillMaxSize().pointerInput(form, size) {
                detectTapGestures { finger ->
                    val isBack = finger.x > size.width / 2
                    (if (isBack) back else front).partAt((finger - origin(isBack)) / scale)?.let { pick(it.muscle) }
                }
            }
        ) {
            listOf(false, true).forEach { isBack -> onBody(origin(isBack), scale) { pieces(if (isBack) back else front, colors) { work.strength(it, helper) } } }
        }
        spots.forEach { (spot, at) ->
            val centre = origin(spot.isBack) + at * scale
            val half = with(density) { TouchSize.toPx() / 2 }
            MuscleButton(spot.muscle, counts[spot.muscle] ?: 0, color, Modifier.offset { IntOffset((centre.x - half).roundToInt(), (centre.y - half).roundToInt()) }) { onPick(spot.muscle) }
        }
    }
}

/** El cuerpo por los dos lados con lo que trabaja teñido de [color]; sin él, cada músculo del color de su lado. Dale altura en [modifier]. */
@Composable
fun BothSides(work: BodyWork, color: Color?, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEach { WorkedSide(it, work, color, Modifier.fillMaxHeight()) }
    }
}

/** Donde solo cabe un cuerpo: por el lado que más se ha trabajado. Dale altura en [modifier]. */
@Composable
fun BestSide(work: BodyWork, color: Color?, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    val side = remember(work, form) { bestSide(form, work.main()) }
    WorkedSide(side, work, color, modifier)
}

@Composable
private fun WorkedSide(side: BodyShapes, work: BodyWork, color: Color?, modifier: Modifier) {
    val colors = bodyColors(color ?: LionTheme.colors.Chart)
    val kinds = RoutineKind.entries.associateWith { LionTheme.colors.markOf(it.color) }
    val helper = LionTheme.tokens.poster.helper
    Canvas(modifier.aspectRatio(side.whole.width / side.whole.height, matchHeightConstraintsFirst = true).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        drawBody(side, side.whole, colors, fibers = false, tint = { if (color != null) color else kinds.getValue(kindOf(it.muscle)) }) { work.strength(it, helper) }
    }
}

/** El cuerpo por los dos lados, cada músculo del color que se le dé; los demás, apagados. Dale altura en [modifier]. */
@Composable
fun PaintedBodies(tones: Map<Muscle, Color>, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    val colors = bodyColors()
    Row(modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEach { side ->
            Canvas(Modifier.fillMaxHeight().aspectRatio(side.whole.width / side.whole.height).drawnOnce()) {
                drawBody(side, side.whole, colors, fibers = false, tint = { tones[it.muscle] ?: colors.worked }) { if (it.muscle in tones) 1f else 0f }
            }
        }
    }
}

private val TouchSize = 44.dp
private val ButtonSize = 32.dp

@Composable
private fun MuscleButton(muscle: Muscle, count: Int, color: Color, modifier: Modifier, onClick: () -> Unit) {
    val description = if (count == 0) stringResource(R.string.create_add_to_muscle, muscle.label) else "${muscle.label}, ${pluralStringResource(R.plurals.detail_exercises, count, count)}"
    Box(modifier.pressable(onClick).size(TouchSize).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(ButtonSize).shadow(5.dp, CircleShape).clip(CircleShape).background(if (count > 0) color else LionTheme.colors.Segment).then(if (count > 0) Modifier else Modifier.border(1.dp, LionTheme.colors.Hairline, CircleShape)), contentAlignment = Alignment.Center) {
            if (count > 0) Text(count.toString(), style = LionType.number.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.OnDark)
            else Icon(UiIcons.Plus, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Medium))
        }
    }
}
