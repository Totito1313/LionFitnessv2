package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchRoutine

private class DrawnBody(side: BodySide) {
    val silhouette = whole(side.outline)
    val pieces = side.strokes.map { it.part to whole(it.outline) }

    /** El hueco que ocupa lo que más se trabaja; sin nada, el pecho. */
    fun whereIs(parts: Map<String, Float>): Rect {
        val most = parts.values.maxOrNull() ?: return Chest
        val bounds = pieces.filter { (part, _) -> (parts[part] ?: 0f) >= most }.map { it.second.getBounds() }
        return if (bounds.isEmpty()) Chest else Rect(bounds.minOf { it.left }, bounds.minOf { it.top }, bounds.maxOf { it.right }, bounds.maxOf { it.bottom })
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
private val Chest = Rect(110f, 134f, 290f, 234f)

private val man by lazy { DrawnBody(BodyStrokes.manFront) to DrawnBody(BodyStrokes.manBack) }
private val woman by lazy { DrawnBody(BodyStrokes.womanFront) to DrawnBody(BodyStrokes.womanBack) }

/**
 * El cuerpo del cartel, con los mismos trazos que en el teléfono: en blanco lo que trabaja la rutina, y a la altura de lo que trabaja: con pierna se ven las piernas.
 * [left] y [wide], en puntos del diseño. Por la izquierda se funde, para que el nombre se lea.
 */
@Composable
fun RoutineBody(routine: WatchRoutine, look: Look, left: Number, wide: Number, modifier: Modifier = Modifier) =
    Body(routine.parts, routine.isWoman, routine.isBack, look.skin, look.muscle, Color.White, 236f, 56f, modifier, { Frame(left.toFloat(), wide.toFloat()) }) { from, to ->
        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = from, endX = from + (to - from) * 0.34f), blendMode = BlendMode.DstIn)
        // Por abajo también se funde: al bajar la lista se vería el corte
        drawRect(Brush.verticalGradient(0.58f to Color.Black, 0.98f to Color.Transparent), blendMode = BlendMode.DstIn)
    }

/** Lo que trabaja este ejercicio, detrás de los números de la serie y por el lado por el que se ve. Se acerca hasta que lo que trabaja llena la esfera. */
@Composable
fun BodyBehind(exercise: WatchExercise, routine: WatchRoutine?, look: Look, modifier: Modifier = Modifier, isWoman: Boolean = routine?.isWoman == true) {
    val isKnown = exercise.parts.isNotEmpty()
    val parts = if (isKnown) exercise.parts else routine?.parts ?: return
    Body(parts, isWoman, if (isKnown) exercise.isBack else routine?.isBack == true, look.shade(0.2f), look.shade(0.3f), look.shade(0.95f), 222f, 40f, modifier, { where ->
        val wide = Wide * minOf(400f / where.width, 330f / where.height).coerceIn(1.05f, 1.75f)
        Frame(240f - wide / 2, wide)
    }) { _, _ -> drawRect(Night.copy(alpha = 0.3f), blendMode = BlendMode.SrcAtop) }
}

/** El dibujo que representa una rutina o un día, como en el teléfono: el cuerpo de cerca con lo que trabaja encendido, en un círculo de su color. */
@Composable
fun Medal(parts: Map<String, Float>, isWoman: Boolean, isBack: Boolean, color: Color, size: Number, modifier: Modifier = Modifier) {
    val look = remember(color) { Look(color) }
    Canvas(modifier.size(px(size)).clip(CircleShape).background(color).clearAndSetSemantics { }) { closeUp(parts, isWoman, isBack, look, center, this.size.width) }
}

/** El cuerpo entero, de pie, con su centro en [x] y [tall] de alto desde [top]. */
internal fun DrawScope.standing(parts: Map<String, Float>, isWoman: Boolean, isBack: Boolean, look: Look, x: Float, top: Float, tall: Float) {
    val body = (if (isWoman) woman else man).let { if (isBack) it.second else it.first }
    val whole = body.silhouette.getBounds()
    val grown = tall / whole.height
    withTransform({ translate(x - whole.center.x * grown, top - whole.top * grown); scale(grown, grown, Offset.Zero) }) {
        drawPath(body.silhouette, look.skin)
        body.pieces.forEach { (part, path) ->
            drawPath(path, look.muscle)
            val level = parts[part] ?: 0f
            if (level > 0f) drawPath(path, Color.White, alpha = 0.25f + 0.75f * level)
        }
    }
}

/** El cuerpo entero con los colores que se pidan y la coronilla en [top]. [wide]: lo que mide de ancho, aunque se salga por abajo. */
internal fun DrawScope.figured(parts: Map<String, Float>, isWoman: Boolean, isBack: Boolean, x: Float, top: Float, wide: Float, skin: Color, muscle: Color, lit: Color) {
    val body = (if (isWoman) woman else man).let { if (isBack) it.second else it.first }
    val whole = body.silhouette.getBounds()
    val grown = wide / whole.width
    withTransform({ translate(x - whole.center.x * grown, top - whole.top * grown); scale(grown, grown, Offset.Zero) }) {
        drawPath(body.silhouette, skin)
        body.pieces.forEach { (part, path) ->
            drawPath(path, muscle)
            val level = parts[part] ?: 0f
            if (level > 0f) drawPath(path, lit, alpha = level)
        }
    }
}

/** Si lo trabajado se ve mejor de espaldas: lo que no sale de frente pesa más. */
internal fun seenFromBehind(parts: Map<String, Float>, isWoman: Boolean): Boolean {
    val (front, back) = if (isWoman) woman else man
    fun shown(body: DrawnBody) = body.pieces.map { it.first }.toSet().sumOf { (parts[it] ?: 0f).toDouble() }
    return shown(back) > shown(front)
}

/** El cuerpo de cerca: lo que trabaja, en blanco y centrado en [at], ocupando [wide]. Con [least] a 330 no se acerca más por ser un músculo pequeño: se ve siempre del mismo tamaño. */
internal fun DrawScope.closeUp(parts: Map<String, Float>, isWoman: Boolean, isBack: Boolean, look: Look, at: Offset, wide: Float, skin: Color = look.skin, muscle: Color = look.muscle, least: Float = 150f) {
    val body = (if (isWoman) woman else man).let { if (isBack) it.second else it.first }
    val where = body.whereIs(parts)
    val grown = wide / (maxOf(where.width, where.height).coerceIn(least, 330f) * 1.22f)
    withTransform({ translate(at.x - where.center.x * grown, at.y - where.center.y * grown); scale(grown, grown, Offset.Zero) }) {
        drawPath(body.silhouette, skin)
        body.pieces.forEach { (part, path) ->
            drawPath(path, muscle)
            val level = parts[part] ?: 0f
            if (level > 0f) drawPath(path, Color.White, alpha = level)
        }
    }
}

/** Los músculos de un ejercicio a la derecha, en blanco, fundidos por la izquierda y por abajo. */
@Composable
fun ExerciseBeside(exercise: WatchExercise, look: Look, isWoman: Boolean, modifier: Modifier = Modifier) =
    Body(exercise.parts, isWoman, exercise.isBack, look.skin, look.muscle, Color.White, 214f, 10f, modifier, { where ->
        val wide = Wide * minOf(330f / where.width, 300f / where.height).coerceIn(0.95f, 1.35f)
        Frame(402f - wide / 2, wide)
    }) { from, to ->
        drawRect(Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = maxOf(from, 0f) + (to - from) * 0.06f, endX = maxOf(from, 0f) + (to - from) * 0.42f), blendMode = BlendMode.DstIn)
        drawRect(Brush.verticalGradient(0.6f to Color.Black, 0.96f to Color.Transparent), blendMode = BlendMode.DstIn)
    }

private class Frame(val left: Float, val wide: Float)

@Composable
private fun Body(
    parts: Map<String, Float>, isWoman: Boolean, isBack: Boolean, skin: Color, muscle: Color, worked: Color, at: Float, highest: Float, modifier: Modifier, framing: (Rect) -> Frame, over: DrawScope.(Float, Float) -> Unit
) {
    val body = remember(isWoman, isBack) { (if (isWoman) woman else man).let { if (isBack) it.second else it.first } }
    val where = remember(body, parts) { body.whereIs(parts) }
    val frame = remember(where) { framing(where) }
    Canvas(modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen; clip = true }.clearAndSetSemantics { }) {
        val unit = size.width / 480f
        val grown = frame.wide / Wide
        val top = (at - where.center.y * grown).coerceIn(minOf(size.height / unit - Tall * grown, highest), highest)
        withTransform({ translate(frame.left * unit, top * unit); scale(grown * unit, grown * unit, Offset.Zero) }) {
            drawPath(body.silhouette, skin)
            body.pieces.forEach { (part, path) ->
                drawPath(path, muscle)
                val level = parts[part] ?: 0f
                if (level > 0f) drawPath(path, worked, alpha = level)
            }
        }
        over(frame.left * unit, (frame.left + frame.wide) * unit)
    }
}
