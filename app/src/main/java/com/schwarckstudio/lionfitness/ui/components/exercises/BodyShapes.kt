package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.vector.PathParser
import com.schwarckstudio.lionfitness.body.BodySide
import com.schwarckstudio.lionfitness.body.BodyStroke
import com.schwarckstudio.lionfitness.body.BodyStrokes
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.MusclePart

/** El cuerpo que se dibuja: el de hombre o el de mujer. */
val LocalBodyForm = staticCompositionLocalOf { BodyForm.Male }

/** Un músculo del dibujo, a los dos lados del cuerpo. [part] es null en lo que solo se dibuja, como la rodilla. */
internal class BodyPiece(stroke: BodyStroke) {
    val part: MusclePart? = stroke.part?.let(MusclePart::valueOf)
    val outline: Path = mirrored(stroke.outline)
    val fibers: Path? = stroke.fibers.ifEmpty { null }?.let(::mirrored)
    val bounds: Rect = outline.getBounds()

    /** Solo la mitad izquierda: dónde está un brazo o una pierna, y no el hueco entre los dos. */
    val half: Rect by lazy { PathParser().parsePathString(stroke.outline).toPath().getBounds() }
}

/** El cuerpo visto por un lado, en un lienzo de [WIDTH] × [HEIGHT]. */
internal class BodyShapes private constructor(side: BodySide) {
    val silhouette: Path = mirrored(side.outline)
    val pieces: List<BodyPiece> = side.strokes.map(::BodyPiece)

    /** El cuerpo entero, sin el hueco que queda a sus lados. */
    val whole: Rect = silhouette.getBounds().let { Rect(it.left - 2f, 0f, it.right + 2f, HEIGHT) }

    /** Dónde caen esas partes, o null si por este lado no se ven. */
    fun boundsOf(parts: Collection<MusclePart>): Rect? = pieces.filter { it.part in parts }.map { it.bounds }.reduceOrNull { all, next ->
        Rect(minOf(all.left, next.left), minOf(all.top, next.top), maxOf(all.right, next.right), maxOf(all.bottom, next.bottom))
    }

    /** Cuánto se ve de esas partes por este lado. */
    fun shownOf(parts: Collection<MusclePart>): Float = pieces.filter { it.part in parts }.sumOf { (it.bounds.width * it.bounds.height).toDouble() }.toFloat()

    /** La parte que hay en ese punto o, si se tocó en una junta, la más cercana. */
    fun partAt(point: Offset): MusclePart? = REACH.firstNotNullOfOrNull { reach ->
        val finger = Path().apply { addRect(Rect(point, reach)) }
        pieces.filter { it.part != null && it.bounds.inflate(reach).contains(point) }
            .firstOrNull { !Path().apply { op(it.outline, finger, PathOperation.Intersect) }.isEmpty }?.part
    }

    companion object {
        const val WIDTH = 400f
        const val HEIGHT = 890f
        private val REACH = listOf(1f, 6f, 14f)

        private val manFront by lazy { BodyShapes(BodyStrokes.manFront) }
        private val manBack by lazy { BodyShapes(BodyStrokes.manBack) }
        private val womanFront by lazy { BodyShapes(BodyStrokes.womanFront) }
        private val womanBack by lazy { BodyShapes(BodyStrokes.womanBack) }

        fun front(form: BodyForm): BodyShapes = if (form == BodyForm.Female) womanFront else manFront
        fun back(form: BodyForm): BodyShapes = if (form == BodyForm.Female) womanBack else manBack
    }
}

/** Deja listos los dos lados de ese cuerpo. */
fun loadBody(form: BodyForm) {
    BodyShapes.front(form)
    BodyShapes.back(form)
}

private fun mirrored(half: String): Path {
    val left = PathParser().parsePathString(half).toPath()
    val right = Path().apply {
        addPath(left)
        transform(Matrix().apply { translate(x = BodyShapes.WIDTH); scale(x = -1f) })
    }
    return Path().apply { addPath(left); addPath(right) }
}
