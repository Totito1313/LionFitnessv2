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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.pow

/** Se ven mejor de espaldas; el resto, de frente. */
private val SEEN_FROM_BACK = setOf(
    Muscle.TRAPS, Muscle.UPPER_BACK, Muscle.LATS, Muscle.LOWER_BACK, Muscle.TRICEPS, Muscle.GLUTES, Muscle.ABDUCTORS, Muscle.HAMSTRINGS, Muscle.CALVES
)

/** El hueco a los lados del dibujo, que en un mapa entero solo estorba. */
private val WHOLE_BODY = Rect(14f, 0f, 186f, BodyShapes.HEIGHT)

/** Lo mínimo que se tiñe un músculo trabajado, para que se distinga del que no se tocó. */
private const val FAINTEST = 0.18f

/**
 * El cuerpo de frente y de espaldas con los músculos trabajados: cuanto más trabajo, más color.
 * [work] puede ir en cualquier unidad (series, porcentaje): se compara con el que más tiene.
 * Dale altura en [modifier]; el ancho sale solo.
 */
@Composable
fun BodyMap(work: Map<Muscle, Float>, modifier: Modifier = Modifier) {
    val worked = work.entries.filter { it.value > 0f }.sortedByDescending { it.value }.joinToString(", ") { it.key.label }
    val description = stringResource(R.string.body_map_description, worked)
    val colors = bodyColors()
    Row(modifier.semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        listOf(BodyShapes.front, BodyShapes.back).forEach { side ->
            Canvas(Modifier.fillMaxHeight().aspectRatio(WHOLE_BODY.width / WHOLE_BODY.height)) { drawBody(side, work, WHOLE_BODY, colors) }
        }
    }
}

/** Solo la zona de [muscles], de cerca: la miniatura de un ejercicio sin imagen. */
@Composable
fun MuscleCloseUp(muscles: Set<Muscle>, modifier: Modifier = Modifier) {
    val side = if (muscles.count { it in SEEN_FROM_BACK } * 2 > muscles.size) BodyShapes.back else BodyShapes.front
    val colors = bodyColors()
    Canvas(modifier) { drawBody(side, muscles.associateWith { 1f }, windowOn(muscles, side), colors) }
}

/** Un cuadrado centrado en el cuerpo, con los músculos dentro y algo de aire para reconocer dónde están. */
private fun windowOn(muscles: Set<Muscle>, side: BodyShapes): Rect {
    val shapes = muscles.mapNotNull { side.bounds[it.shape] }
    if (shapes.isEmpty()) return Rect(0f, 40f, BodyShapes.WIDTH, 40f + BodyShapes.WIDTH)
    val top = shapes.minOf { it.top }
    val bottom = shapes.maxOf { it.bottom }
    val reach = maxOf(bottom - top, shapes.maxOf { it.width })
    return Rect(Offset(BodyShapes.WIDTH / 2, (top + bottom) / 2), (reach * 1.2f).coerceIn(96f, 200f) / 2)
}

private class BodyColors(val silhouette: Color, val muscle: Color, val worked: Color)

@Composable
private fun bodyColors(): BodyColors {
    val colors = LionTheme.colors
    return BodyColors(silhouette = colors.TextPrimary.copy(alpha = 0.09f), muscle = colors.TextPrimary.copy(alpha = 0.11f), worked = colors.Chart)
}

private fun DrawScope.drawBody(side: BodyShapes, work: Map<Muscle, Float>, window: Rect, colors: BodyColors) {
    val scale = minOf(size.width / window.width, size.height / window.height)
    val most = work.values.maxOrNull() ?: 0f
    // Dos músculos pueden compartir dibujo: manda el más trabajado
    val byShape = work.entries.groupBy({ it.key.shape }, { it.value }).mapValues { it.value.max() }
    clipRect {
        withTransform({
            translate(size.width / 2, size.height / 2)
            scale(scale, scale, pivot = Offset.Zero)
            translate(-window.center.x, -window.center.y)
        }) {
            drawPath(side.silhouette, colors.silhouette)
            side.muscles.forEach { (muscle, path) ->
                drawPath(path, colors.muscle)
                val level = if (most > 0f) (byShape[muscle] ?: 0f) / most else 0f
                if (level > 0f) drawPath(path, colors.worked, alpha = FAINTEST + (1f - FAINTEST) * level.pow(1.5f))
            }
        }
    }
}

/** Los abductores quedan bajo el glúteo: se señalan ahí. */
private val Muscle.shape: Muscle get() = if (this == Muscle.ABDUCTORS) Muscle.GLUTES else this
