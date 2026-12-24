package com.schwarckstudio.lionfitness.ui.components.opening

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.MOUTH_X
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.MOUTH_Y

/** En qué orden se pintan las piezas del logo: la melena de atrás adelante y la cara encima. */
private val Order = intArrayOf(0, 2, 5, 6, 8, 1, 7, 9, 4, 3)

/** Un filo del mismo color, en las medidas del dibujo: al doblarse, entre dos piezas vecinas asomaría una raya. */
private val Seam = Stroke(1.4f, join = StrokeJoin.Round)

private const val Eye = "M400 172C414 171 429 171 444 172L469 204C440 200 418 192 400 172Z"
private const val UpperFang = "M503 303L523 299L516 327Z"
private const val LowerFang = "M507 316L526 316L519 295Z"

/** El león del ícono en piezas que se doblan. Sale del mismo dibujo que el ícono: si cambia el logo, cambia aquí. */
internal class LionArt(logo: ImageVector, private val ground: Color, private val ink: Color, private val glow: Color) {
    private val pieces = logo.root.paths().let { all -> Order.map { Piece(PathParser().addPathNodes(all[it].pathData).toPath(), ink.copy(alpha = all[it].fillAlpha).compositeOver(ground)) } }
    private val eye = Piece(PathParser().parsePathString(Eye).toPath(), glow)
    private val upper = Piece(PathParser().parsePathString(UpperFang).toPath(), ink)
    private val lower = Piece(PathParser().parsePathString(LowerFang).toPath(), ink)
    private val lips = floatArrayOf(MOUTH_X, MOUTH_Y)
    private val spoken = FloatArray(2)
    private var glare = 0f
    private var fangs = 0f

    /** Dónde le queda la boca tal como está puesto. */
    val mouth: Offset get() = Offset(spoken[0], spoken[1])

    fun pose(plan: OpeningPlan, t: Float) {
        glare = plan.glare(t)
        fangs = plan.fangs(t)
        pieces.forEach { it.bend(plan, t) }
        if (glare > 0f) eye.bend(plan, t)
        if (fangs > 0f) {
            upper.bend(plan, t, jaw = false)
            lower.bend(plan, t)
        }
        plan.bend(t, lips, spoken)
    }

    fun DrawScope.draw() {
        if (glare > 0f) drawPath(eye.path, glow.copy(alpha = glow.alpha * glare).compositeOver(ground))
        pieces.forEach {
            drawPath(it.path, it.color)
            drawPath(it.path, it.color, style = Seam)
        }
        if (fangs > 0f) {
            val tooth = ink.copy(alpha = ink.alpha * fangs).compositeOver(ground)
            drawPath(upper.path, tooth)
            drawPath(lower.path, tooth)
        }
    }
}

/** Una pieza, toda en curvas: así se puede doblar punto a punto y las vecinas no se separan. */
private class Piece(source: Path, val color: Color) {
    private val kinds = mutableListOf<PathSegment.Type>()
    private val points: FloatArray
    private val bent: FloatArray
    val path = Path()

    init {
        val all = mutableListOf<Float>()
        val p = FloatArray(8)
        val steps = source.iterator()
        while (steps.hasNext()) when (val kind = steps.next(p)) {
            PathSegment.Type.Move -> { kinds += kind; all += p[0]; all += p[1] }
            PathSegment.Type.Line -> curve(all, p[0] + (p[2] - p[0]) / 3, p[1] + (p[3] - p[1]) / 3, p[0] + (p[2] - p[0]) * 2 / 3, p[1] + (p[3] - p[1]) * 2 / 3, p[2], p[3])
            PathSegment.Type.Quadratic -> curve(all, p[0] + (p[2] - p[0]) * 2 / 3, p[1] + (p[3] - p[1]) * 2 / 3, p[4] + (p[2] - p[4]) * 2 / 3, p[5] + (p[3] - p[5]) * 2 / 3, p[4], p[5])
            PathSegment.Type.Cubic -> curve(all, p[2], p[3], p[4], p[5], p[6], p[7])
            PathSegment.Type.Close -> kinds += kind
            else -> Unit
        }
        points = all.toFloatArray()
        bent = FloatArray(points.size)
    }

    private fun curve(all: MutableList<Float>, vararg to: Float) {
        kinds += PathSegment.Type.Cubic
        to.forEach { all += it }
    }

    fun bend(plan: OpeningPlan, t: Float, jaw: Boolean = true) {
        plan.bend(t, points, bent, jaw)
        path.rewind()
        var at = 0
        for (kind in kinds) when (kind) {
            PathSegment.Type.Move -> { path.moveTo(bent[at], bent[at + 1]); at += 2 }
            PathSegment.Type.Cubic -> { path.cubicTo(bent[at], bent[at + 1], bent[at + 2], bent[at + 3], bent[at + 4], bent[at + 5]); at += 6 }
            else -> path.close()
        }
    }
}

/** Los trazos de un dibujo, en su orden y sin los grupos que los colocan. */
private fun VectorGroup.paths(): List<VectorPath> = flatMap {
    when (it) {
        is VectorGroup -> it.paths()
        is VectorPath -> listOf(it)
    }
}
