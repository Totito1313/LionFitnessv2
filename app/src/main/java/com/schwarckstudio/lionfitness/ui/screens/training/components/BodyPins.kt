package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.shortNames
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.exercises.main
import com.schwarckstudio.lionfitness.ui.components.exercises.onBody
import com.schwarckstudio.lionfitness.ui.components.exercises.pieces
import com.schwarckstudio.lionfitness.ui.components.exercises.posterColors
import com.schwarckstudio.lionfitness.ui.components.exercises.strength
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.frostControl
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** De la cabeza a medio muslo: lo que se ve del cuerpo, para que los brazos y el pecho queden grandes. */
private const val SeenPart = 0.6f
private const val MostPins = 6
private const val OthersLevel = 0.4f

/** Un ejercicio señalado en el cuerpo: dónde da, en el lienzo del cuerpo, y de qué lado va su nombre. */
private class Pin(val exercise: ActiveWorkoutExercise, val number: Int, val at: Offset, val onLeft: Boolean)

/** Los que se ven por este lado, repartidos a izquierda y derecha para que sus nombres no se amontonen. */
private fun pinsOf(exercises: List<ActiveWorkoutExercise>, side: BodyShapes): List<Pin> {
    var left = 0
    var right = 0
    return exercises.mapIndexedNotNull { index, exercise ->
        val box = side.boundsOf(exercise.work.main()) ?: return@mapIndexedNotNull null
        val onLeft = left <= right
        if (onLeft) left++ else right++
        // Las partes van a los dos lados del eje: se señala la mitad que queda más cerca del nombre
        Pin(exercise, index + 1, Offset(box.center.x + box.width / 4 * (if (onLeft) -1 else 1), box.center.y), onLeft)
    }.take(MostPins)
}

/** El cuerpo entero con cada ejercicio señalado donde trabaja. Tocar un nombre, o el músculo, abre ese ejercicio. */
@Composable
fun BodyPins(exercises: List<ActiveWorkoutExercise>, current: ActiveWorkoutExercise, color: Color, onOpen: (ActiveWorkoutExercise) -> Unit, modifier: Modifier = Modifier) {
    val form = LocalBodyForm.current
    val side = remember(form, current.exerciseId) { current.work.main().let { main -> listOf(BodyShapes.front(form), BodyShapes.back(form)).maxBy { it.shownOf(main) } } }
    val pins = remember(exercises.map { it.exerciseId }, side) { pinsOf(exercises, side) }
    val ink = posterColors(color)
    val helper = LionTheme.tokens.poster.helper
    val motion = LionTheme.tokens.motion
    val planned = remember(exercises.map { it.exerciseId }) { exercises.flatMap { it.work.main() }.toSet() }
    val levels = MusclePart.entries.map { part ->
        animateFloatAsState(maxOf(current.work.strength(part, helper), if (part in planned) OthersLevel else 0f), tween(motion.medium), label = "pinned")
    }
    val open by rememberUpdatedState(onOpen)
    val all by rememberUpdatedState(exercises)
    // De hombro a hombro ocupa el ancho; en una pantalla ancha manda el alto, para que se vea hasta el muslo
    fun scaleOf(size: Size) = minOf(size.width / BodyShapes.WIDTH, size.height / (BodyShapes.HEIGHT * SeenPart)).coerceAtLeast(size.height / BodyShapes.HEIGHT)
    fun originOf(size: Size) = Offset(size.width / 2 - BodyShapes.WIDTH / 2 * scaleOf(size), 0f)
    val line = LionTheme.colors.OnDark
    Layout(
        content = {
            Canvas(
                Modifier.fillMaxSize().pointerInput(side) {
                    detectTapGestures { finger ->
                        val canvas = Size(size.width.toFloat(), size.height.toFloat())
                        val muscle = side.partAt((finger - originOf(canvas)) / scaleOf(canvas))?.muscle ?: return@detectTapGestures
                        (all.firstOrNull { (it.work.muscles[muscle] ?: 0f) >= 1f } ?: all.firstOrNull { muscle in it.work.muscles })?.let(open)
                    }
                }
            ) { onBody(originOf(size), scaleOf(size)) { pieces(side, ink) { levels[it.ordinal].value } } }
            Canvas(Modifier) {
                val origin = originOf(size)
                val scale = scaleOf(size)
                val rows = pinRows(pins, size.height, origin, scale, PinHeight.toPx())
                pins.forEachIndexed { index, pin ->
                    val to = origin + pin.at * scale
                    val from = Offset(if (pin.onLeft) size.width * PinReach else size.width * (1 - PinReach), rows[index] + PinHeight.toPx() / 2)
                    drawLine(line, from, to, 2.dp.toPx())
                    drawCircle(line, 6.dp.toPx(), to)
                    drawCircle(color, 3.dp.toPx(), to)
                }
            }
            val names = shortNames(pins.map { it.exercise.exerciseName })
            pins.forEach { pin -> PinLabel(pin, names.getValue(pin.exercise.exerciseName), pin.exercise.exerciseId == current.exerciseId) { onOpen(pin.exercise) } }
        }, modifier = modifier
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val whole = Constraints.fixed(width, height)
        val back = measurables.take(2).map { it.measure(whole) }
        val labels = measurables.drop(2).map { it.measure(Constraints(maxWidth = (width * 0.5f).toInt())) }
        val rows = pinRows(pins, height.toFloat(), originOf(Size(width.toFloat(), height.toFloat())), scaleOf(Size(width.toFloat(), height.toFloat())), PinHeight.toPx())
        layout(width, height) {
            back.forEach { it.place(0, 0) }
            labels.forEachIndexed { index, label -> label.place(if (pins[index].onLeft) 0 else width - label.width, rows[index].toInt()) }
        }
    }
}

private val PinHeight = 40.dp

/** Hasta dónde llega la línea por debajo de su nombre, en parte del ancho: el nombre la tapa. */
private const val PinReach = 0.12f
private const val PinGap = 1.2f

/**
 * A qué altura va cada nombre: los de un lado se reparten desde por encima de su primer músculo hasta por debajo del último, así
 * ninguno tapa lo que señala.
 */
private fun pinRows(pins: List<Pin>, height: Float, origin: Offset, scale: Float, label: Float): List<Float> {
    val rows = FloatArray(pins.size)
    listOf(true, false).forEach { left ->
        val order = pins.indices.filter { pins[it].onLeft == left }.sortedBy { pins[it].at.y }
        if (order.isEmpty()) return@forEach
        val room = label * PinGap * (order.size - 1)
        val top = (origin.y + pins[order.first()].at.y * scale - label * AboveFirst).coerceAtLeast(0f)
        val bottom = (origin.y + pins[order.last()].at.y * scale + label * BelowLast).coerceIn(top + room, maxOf(top + room, height - label))
        order.forEachIndexed { index, pin -> rows[pin] = if (order.size == 1) top else top + (bottom - top) * index / (order.size - 1) }
    }
    return rows.toList()
}

private const val AboveFirst = 2.6f
private const val BelowLast = 1.5f

@Composable
private fun PinLabel(pin: Pin, name: String, isCurrent: Boolean, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val ink = if (isCurrent) colors.Ink else colors.TextPrimary
    Row(
        Modifier.pressable(onClick).height(PinHeight).then(if (isCurrent) Modifier.clip(LionShapes.Pill).background(colors.OnDark) else Modifier.frostControl(LionShapes.Pill, colors.CardBackground)).semantics(mergeDescendants = true) { selected = isCurrent }
            .padding(start = LionSpace.x14, end = LionSpace.x16),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        Text(pin.number.toString(), style = LionType.number.copy(fontWeight = FontWeight.Bold), color = ink)
        Text(name, Modifier.widthIn(max = LionSize.Tile * 2.8f), ink, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
