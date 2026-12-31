package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.schwarckstudio.lionfitness.body.BodySide
import com.schwarckstudio.lionfitness.body.BodyStrokes
import com.schwarckstudio.lionfitness.watch.WatchRoutine

private class DrawnBody(side: BodySide) {
    val silhouette = whole(side.outline)
    val pieces = side.strokes.map { it.part to whole(it.outline) }

    /** Los trazos son de medio cuerpo: el otro lado es su espejo. */
    private fun whole(half: String): Path {
        val left = PathParser().parsePathString(half).toPath()
        val right = Path().apply { addPath(left); transform(Matrix().apply { translate(x = Wide); scale(x = -1f) }) }
        return Path().apply { addPath(left); addPath(right) }
    }
}

private const val Wide = 400f

private val man by lazy { DrawnBody(BodyStrokes.manFront) to DrawnBody(BodyStrokes.manBack) }
private val woman by lazy { DrawnBody(BodyStrokes.womanFront) to DrawnBody(BodyStrokes.womanBack) }

/** El cuerpo del cartel, con los mismos trazos que en el teléfono: en blanco lo que trabaja la rutina. Por la izquierda se funde, para que el nombre se lea. */
@Composable
fun RoutineBody(routine: WatchRoutine, look: Look, modifier: Modifier = Modifier) {
    val body = remember(routine.isWoman, routine.isBack) { (if (routine.isWoman) woman else man).let { if (routine.isBack) it.second else it.first } }
    Canvas(modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.clearAndSetSemantics { }) {
        scale(size.width / Wide, Offset.Zero) {
            drawPath(body.silhouette, look.skin)
            body.pieces.forEach { (part, path) ->
                drawPath(path, look.muscle)
                val level = routine.parts[part] ?: 0f
                if (level > 0f) drawPath(path, Color.White, alpha = level)
            }
        }
        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.34f to Color.Black), blendMode = BlendMode.DstIn)
    }
}
