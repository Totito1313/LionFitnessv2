package com.schwarckstudio.lionfitness.ui.components.opening

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.util.lerp
import androidx.core.graphics.createBitmap
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.LION_HEIGHT
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.LION_WIDTH
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.MOUTH_X
import com.schwarckstudio.lionfitness.domain.logic.OpeningPlan.Companion.MOUTH_Y
import kotlin.math.roundToInt

/** En qué orden se pintan las piezas del logo: la melena de atrás adelante y la cara encima. */
private val Order = intArrayOf(0, 2, 5, 6, 8, 1, 7, 9, 4, 3)

/** Un filo del mismo color, en las medidas del dibujo: al doblarse, entre dos piezas vecinas asomaría una raya. */
private val Seam = Stroke(1.4f, join = StrokeJoin.Round)

/** Las dos últimas de [Order], por las que pasa la mandíbula. */
private const val FacePieces = 2

/** La malla con que se dobla la melena, y lo que sobra de imagen alrededor para que el filo no se corte. */
private const val MeshColumns = 34
private const val MeshRows = 44
private const val Edge = 6f

private const val Eye = "M400 172C414 171 429 171 444 172L469 204C440 200 418 192 400 172Z"
private const val UpperFang = "M503 303L523 299L516 327Z"
private const val LowerFang = "M507 316L526 316L519 295Z"

/** El león del ícono en piezas que se doblan. Sale del mismo dibujo que el ícono: si cambia el logo, cambia aquí. */
internal class LionArt(logo: ImageVector, private val ground: Color, private val ink: Color, private val glow: Color) {
    private val pieces = logo.root.paths().let { all -> Order.map { Piece(PathParser().addPathNodes(all[it].pathData).toPath(), ink.copy(alpha = all[it].fillAlpha).compositeOver(ground)) } }
    /** Lo que no toca la mandíbula: la melena y el cuello, que son lo grande. La cara se abre y va siempre en trazos. */
    private val mane = pieces.dropLast(FacePieces)
    private val face = pieces.takeLast(FacePieces)
    private val eye = Piece(PathParser().parsePathString(Eye).toPath(), glow)
    private val upper = Piece(PathParser().parsePathString(UpperFang).toPath(), ink)
    private val lower = Piece(PathParser().parsePathString(LowerFang).toPath(), ink)
    private val lips = floatArrayOf(MOUTH_X, MOUTH_Y)
    private val spoken = FloatArray(2)
    private val rest = FloatArray((MeshColumns + 1) * (MeshRows + 1) * 2) { at ->
        val point = at / 2
        if (at % 2 == 0) lerp(-Edge, LION_WIDTH + Edge, point % (MeshColumns + 1) / MeshColumns.toFloat()) else lerp(-Edge, LION_HEIGHT + Edge, point / (MeshColumns + 1) / MeshRows.toFloat())
    }
    private val mesh = FloatArray(rest.size)
    private val smooth = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)

    @Volatile
    private var sheet: Bitmap? = null
    private var isBent = false
    private var glare = 0f
    private var fangs = 0f

    /** Dónde le queda la boca tal como está puesto. */
    val mouth: Offset get() = Offset(spoken[0], spoken[1])

    /**
     * Pinta la melena una sola vez, con el león de [tall] píxeles de alto, para luego doblar la imagen. Trazarla en cada fotograma no le daba
     * tiempo a un teléfono de 120 Hz. Tarda: fuera del hilo principal. Mientras no esté, el león va en trazos y se ve igual.
     */
    fun prepare(tall: Float) {
        val scale = tall / LION_HEIGHT
        if (sheet != null || scale <= 0f) return
        val bitmap = createBitmap(((LION_WIDTH + Edge * 2) * scale).roundToInt(), ((LION_HEIGHT + Edge * 2) * scale).roundToInt())
        val canvas = Canvas(bitmap)
        canvas.scale(bitmap.width / (LION_WIDTH + Edge * 2), bitmap.height / (LION_HEIGHT + Edge * 2))
        canvas.translate(Edge, Edge)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL_AND_STROKE; strokeWidth = Seam.width; strokeJoin = Paint.Join.ROUND }
        mane.forEach { piece -> canvas.drawPath(piece.still(), paint.apply { color = piece.color.toArgb() }) }
        bitmap.prepareToDraw()
        sheet = bitmap
    }

    fun pose(plan: OpeningPlan, t: Float) {
        isBent = sheet != null && t > 0f
        glare = plan.glare(t)
        fangs = plan.fangs(t)
        if (isBent) plan.bend(t, rest, mesh, jaw = false) else mane.forEach { it.bend(plan, t) }
        face.forEach { it.bend(plan, t) }
        if (glare > 0f) eye.bend(plan, t)
        if (fangs > 0f) {
            upper.bend(plan, t, jaw = false)
            lower.bend(plan, t)
        }
        plan.bend(t, lips, spoken)
    }

    fun DrawScope.draw() {
        if (glare > 0f) drawPath(eye.path, glow.copy(alpha = glow.alpha * glare).compositeOver(ground))
        val painted = sheet
        if (isBent && painted != null) drawIntoCanvas { it.nativeCanvas.drawBitmapMesh(painted, MeshColumns, MeshRows, mesh, 0, null, 0, smooth) } else mane.forEach { piece(it) }
        face.forEach { piece(it) }
        if (fangs > 0f) {
            val tooth = ink.copy(alpha = ink.alpha * fangs).compositeOver(ground)
            drawPath(upper.path, tooth)
            drawPath(lower.path, tooth)
        }
    }

    private fun DrawScope.piece(piece: Piece) {
        drawPath(piece.path, piece.color)
        drawPath(piece.path, piece.color, style = Seam)
    }
}

/** Una pieza, toda en curvas: así se puede doblar punto a punto y las vecinas no se separan. */
private class Piece(private val source: Path, val color: Color) {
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

    /** Como está en el ícono, sin doblar. */
    fun still(): android.graphics.Path = source.asAndroidPath()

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
