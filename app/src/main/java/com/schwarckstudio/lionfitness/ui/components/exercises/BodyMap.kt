package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import kotlin.math.ceil

/** Lo que separa las dos medias figuras. */
private val HALVES_GAP = 0.5.dp

/** En cuántos pasos se tiñe un músculo: pocos, para que se distingan de un vistazo. */
const val HEAT_STEPS = 4

/** Cuánto se tiñe lo que lleva [share] de lo que más: 0 lo que no se tocó y, desde ahí, un paso por cada cuarto. */
fun heatOf(share: Float): Float = ceil(share.coerceIn(0f, 1f) * HEAT_STEPS - 0.001f).coerceAtLeast(0f) / HEAT_STEPS

/**
 * El cuerpo de frente y de espaldas con los músculos trabajados: cuanto más trabajo, más color.
 * [work] puede ir en cualquier unidad (series, porcentaje): se compara con el que más tiene.
 * Dale altura en [modifier]; el ancho sale solo.
 */
@Composable
fun BodyMap(work: BodyWork, modifier: Modifier = Modifier) {
    val worked = work.muscles.entries.filter { it.value > 0f }.sortedByDescending { it.value }.joinToString(", ") { it.key.label }
    val description = stringResource(R.string.body_map_description, worked)
    val colors = bodyColors()
    val heat = work.heat()
    val form = LocalBodyForm.current
    Row(modifier.semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEach { side ->
            Canvas(Modifier.fillMaxHeight().aspectRatio(side.whole.width / side.whole.height).drawnOnce()) {
                clipRect { drawBody(side, side.whole, colors, fibers = true) { heat[it] ?: 0f } }
            }
        }
    }
}

/** El cuerpo en muy pequeño: media figura de frente y media de espaldas. Lo que cuenta lo dice quien lo usa. */
@Composable
fun MiniBody(heat: (MusclePart) -> Float, modifier: Modifier = Modifier, worked: Color = LionTheme.colors.Chart) {
    val colors = bodyColors(worked)
    val form = LocalBodyForm.current
    val whole = BodyShapes.front(form).whole
    Canvas(modifier.aspectRatio(whole.width / whole.height).drawnOnce().clearAndSetSemantics { }) {
        val half = size.width / 2
        clipRect(right = half - HALVES_GAP.toPx()) { drawBody(BodyShapes.front(form), whole, colors, fibers = false, heat = heat) }
        clipRect(left = half + HALVES_GAP.toPx()) { drawBody(BodyShapes.back(form), whole, colors, fibers = false, heat = heat) }
    }
}

/** Solo la zona de [muscles], de cerca: la miniatura de un ejercicio sin imagen. */
@Composable
fun MuscleCloseUp(muscles: Set<Muscle>, modifier: Modifier = Modifier) {
    val parts = muscles.flatMap { it.parts }
    val form = LocalBodyForm.current
    val side = listOf(BodyShapes.front(form), BodyShapes.back(form)).maxBy { it.shownOf(parts) }
    val colors = bodyColors()
    Canvas(modifier.drawnOnce()) { clipRect { drawBody(side, side.windowOn(parts), colors, fibers = false) { if (it in parts) 1f else 0f } } }
}

/** Lo que trabaja un ejercicio, de cerca: la zona de lo que va a fondo y, más suave, lo que acompaña cerca de ella. */
@Composable
fun WorkCloseUp(work: BodyWork, modifier: Modifier = Modifier) {
    val main = work.parts.filterValues { it >= 1f }.keys.toList()
    val form = LocalBodyForm.current
    val side = listOf(BodyShapes.front(form), BodyShapes.back(form)).maxBy { it.shownOf(main) }
    val colors = bodyColors()
    val heat = work.heat()
    Canvas(modifier.drawnOnce()) { clipRect { drawBody(side, side.windowOn(main), colors, fibers = false) { heat[it] ?: 0f } } }
}

/** Un cuadrado centrado en el cuerpo, con los músculos dentro y algo de aire para reconocer dónde están. */
internal fun BodyShapes.windowOn(parts: Collection<MusclePart>): Rect {
    val shown = boundsOf(parts) ?: return Rect(Offset(BodyShapes.WIDTH / 2, BodyShapes.WIDTH * 0.7f), BodyShapes.WIDTH / 2)
    val widest = pieces.filter { it.part in parts }.maxOf { it.bounds.width }
    return Rect(Offset(BodyShapes.WIDTH / 2, shown.center.y), (maxOf(shown.height, widest) * 1.2f).coerceIn(190f, BodyShapes.WIDTH) / 2)
}

/** Cuánto se tiñe cada parte, comparada con la que más. */
internal fun BodyWork.heat(): Map<MusclePart, Float> {
    val shades = MusclePart.entries.associateWith(::shade)
    val most = shades.values.max()
    return if (most > 0f) shades.mapValues { heatOf(it.value / most) } else emptyMap()
}

internal class BodyColors(val skin: Color, val muscle: Color, val worked: Color, val fiber: Color)

@Composable
internal fun bodyColors(worked: Color = LionTheme.colors.Chart): BodyColors {
    val colors = LionTheme.colors
    return BodyColors(
        skin = colors.TextPrimary.copy(alpha = LionVeil.Faint),
        muscle = colors.TextPrimary.copy(alpha = LionVeil.Soft),
        worked = worked,
        fiber = colors.Background.copy(alpha = if (LionTheme.isDark) 0.5f else 0.62f)
    )
}

private const val FIBER_WIDTH = 0.8f
private const val OUTLINE_WIDTH = 1.2f

/** Dibuja el trozo [window] del cuerpo a lo ancho de donde se llame. [alpha] apaga lo que no se está mirando y [outlined] lo rodea. */
internal fun DrawScope.drawBody(
    side: BodyShapes, window: Rect, colors: BodyColors, fibers: Boolean,
    outlined: Set<MusclePart> = emptySet(), outline: Color = Color.Unspecified, alpha: (MusclePart?) -> Float = { 1f },
    tint: (MusclePart) -> Color = { colors.worked }, heat: (MusclePart) -> Float
) {
    val scale = minOf(size.width / window.width, size.height / window.height)
    withTransform({
        translate(size.width / 2, size.height / 2)
        scale(scale, scale, pivot = Offset.Zero)
        translate(-window.center.x, -window.center.y)
    }) {
        drawPath(side.silhouette, colors.skin)
        side.pieces.forEach { piece ->
            val shown = alpha(piece.part)
            drawPath(piece.outline, colors.muscle, alpha = shown)
            val level = piece.part?.let(heat) ?: 0f
            if (level > 0f) drawPath(piece.outline, piece.part?.let(tint) ?: colors.worked, alpha = level * shown)
            if (fibers) piece.fibers?.let { drawPath(it, colors.fiber, alpha = shown, style = Stroke(FIBER_WIDTH, cap = StrokeCap.Round)) }
            if (piece.part in outlined) drawPath(piece.outline, outline, style = Stroke(OUTLINE_WIDTH))
        }
    }
}
