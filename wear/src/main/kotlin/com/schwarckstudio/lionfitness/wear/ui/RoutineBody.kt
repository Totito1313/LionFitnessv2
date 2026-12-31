package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.schwarckstudio.lionfitness.body.BodySide
import com.schwarckstudio.lionfitness.body.BodyStrokes
import com.schwarckstudio.lionfitness.watch.WatchRoutine

private class DrawnBody(side: BodySide) {
    val silhouette = whole(side.outline)
    val pieces = side.strokes.map { it.part to whole(it.outline) }

    /** A qué altura del cuerpo cae lo que más se trabaja. */
    fun middleOf(parts: Map<String, Float>): Float {
        val most = parts.values.maxOrNull() ?: return Chest
        val bounds = pieces.filter { (part, _) -> (parts[part] ?: 0f) >= most }.map { it.second.getBounds() }
        return if (bounds.isEmpty()) Chest else (bounds.minOf { it.top } + bounds.maxOf { it.bottom }) / 2
    }

    /** Los trazos son de medio cuerpo: el otro lado es su espejo. */
    private fun whole(half: String): Path {
        val left = PathParser().parsePathString(half).toPath()
        val right = Path().apply { addPath(left); transform(Matrix().apply { translate(x = Wide); scale(x = -1f) }) }
        return Path().apply { addPath(left); addPath(right) }
    }
}

private const val Wide = 400f
private const val Tall = 890f
private const val Chest = 184f

private val man by lazy { DrawnBody(BodyStrokes.manFront) to DrawnBody(BodyStrokes.manBack) }
private val woman by lazy { DrawnBody(BodyStrokes.womanFront) to DrawnBody(BodyStrokes.womanBack) }

/**
 * El cuerpo del cartel, con los mismos trazos que en el teléfono: en blanco lo que trabaja la rutina, y a la altura de lo que trabaja: con pierna se ven las piernas.
 * [left] y [wide], en puntos del diseño. Por la izquierda se funde, para que el nombre se lea.
 */
@Composable
fun RoutineBody(routine: WatchRoutine, look: Look, left: Number, wide: Number, modifier: Modifier = Modifier) =
    Body(routine, look.skin, look.muscle, Color.White, left.toFloat(), wide.toFloat(), 236f, 56f, modifier) { from, to ->
        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = from, endX = from + (to - from) * 0.34f), blendMode = BlendMode.DstIn)
    }

/** El mismo cuerpo, apagado y de cerca, detrás de los números de la serie. */
@Composable
fun BodyBehind(routine: WatchRoutine, look: Look, modifier: Modifier = Modifier) =
    Body(routine, look.shade(0.28f), look.shade(0.24f), look.shade(0.52f), -70f, 620f, 240f, 0f, modifier) { _, _ -> }

@Composable
private fun Body(routine: WatchRoutine, skin: Color, muscle: Color, worked: Color, left: Float, wide: Float, at: Float, highest: Float, modifier: Modifier, over: DrawScope.(Float, Float) -> Unit) {
    val body = remember(routine.isWoman, routine.isBack) { (if (routine.isWoman) woman else man).let { if (routine.isBack) it.second else it.first } }
    val middle = remember(body, routine.parts) { body.middleOf(routine.parts) }
    Canvas(modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen; clip = true }.clearAndSetSemantics { }) {
        val unit = size.width / 480f
        val grown = wide / Wide
        val top = (at - middle * grown).coerceIn(minOf(size.height / unit - Tall * grown, highest), highest)
        withTransform({ translate(left * unit, top * unit); scale(grown * unit, grown * unit, Offset.Zero) }) {
            drawPath(body.silhouette, skin)
            body.pieces.forEach { (part, path) ->
                drawPath(path, muscle)
                val level = routine.parts[part] ?: 0f
                if (level > 0f) drawPath(path, worked, alpha = level)
            }
        }
        over(left * unit, (left + wide) * unit)
    }
}
