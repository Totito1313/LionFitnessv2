package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp

/**
 * El ancho de cada hueco de la isla. [open] dice cuánto está abierto cada uno (0, como los demás; 1, del todo) y [opened]
 * lo que mide abierto; los demás se reparten lo que queda. La suma es siempre [total], también a mitad del camino.
 */
internal fun slotWidths(total: Float, open: List<Float>, opened: List<Float>): List<Float> {
    val taken = open.indices.sumOf { (open[it] * opened[it]).toDouble() }.toFloat()
    val share = (total - taken) / open.sumOf { (1f - it).toDouble() }.toFloat()
    return open.indices.map { open[it] * opened[it] + (1f - open[it]) * share }
}

/** El valor en un punto intermedio de una lista: a mitad entre el 1 y el 2, la media de los dos. */
internal fun List<Float>.at(position: Float): Float {
    val index = position.toInt().coerceIn(0, lastIndex)
    return lerp(this[index], this[(index + 1).coerceAtMost(lastIndex)], (position - index).coerceIn(0f, 1f))
}

/** La división de la isla en dos momentos: primero la cintura se estrecha hasta cortarse y luego las dos partes se apartan. */
internal class Split(progress: Float, hold: Float) {
    /** De 0, entera, a 1, cortada. */
    val pinch: Float = (progress / hold).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }

    /** De 0, recién cortada, a 1, en su sitio. Con el rebote pasa de 1. */
    val apart: Float = ((progress - hold) / (1f - hold)).coerceAtLeast(0f)
}

/**
 * La silueta de la isla mientras se divide: a la derecha queda una píldora de [pill] de ancho, separada [gap]. Mientras
 * no se corta, un cuello las une; al cortarse, las puntas se recogen hasta quedar redondas.
 */
@Immutable
internal data class SplitShape(val progress: Float, val pill: Dp, val gap: Dp, val hold: Float, val roundness: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        Outline.Generic(splitPath(size, Split(progress, hold), pill.toPx(), gap.toPx(), roundness))
    }
}

/** Lo que se aparta la curva de un cuarto de círculo de su esquina. */
private const val Quarter = 0.5523f

private fun splitPath(size: Size, split: Split, pill: Float, gap: Float, roundness: Float): Path = Path().apply {
    val width = size.width
    val height = size.height
    val half = height / 2f
    val corner = half * roundness
    val cut = width - pill - gap / 2f
    val left = cut - gap / 2f * split.apart
    val right = cut + gap / 2f * split.apart
    val settled = split.apart.coerceAtMost(1f)
    // La punta: al cortarse es una gota; luego, la misma curva que las otras esquinas
    val tip = lerp(half, corner, settled)
    val round = (settled * 1.6f).coerceAtMost(1f)
    val waist = half * split.pinch
    val pull = 0.35f

    fun outerCorners(start: Boolean) {
        if (start) {
            lineTo(corner, height)
            cubicTo(corner * (1 - Quarter), height, 0f, height - corner * (1 - Quarter), 0f, height - corner)
            lineTo(0f, corner)
            cubicTo(0f, corner * (1 - Quarter), corner * (1 - Quarter), 0f, corner, 0f)
        } else {
            lineTo(width - corner, 0f)
            cubicTo(width - corner * (1 - Quarter), 0f, width, corner * (1 - Quarter), width, corner)
            lineTo(width, height - corner)
            cubicTo(width, height - corner * (1 - Quarter), width - corner * (1 - Quarter), height, width - corner, height)
        }
    }

    if (split.apart <= 0f) {
        moveTo(corner, 0f)
        lineTo(cut - half, 0f)
        cubicTo(cut - half * (1 - Quarter), 0f, cut - half * pull, waist, cut, waist)
        cubicTo(cut + half * pull, waist, cut + half * (1 - Quarter), 0f, cut + half, 0f)
        outerCorners(start = false)
        lineTo(cut + half, height)
        cubicTo(cut + half * (1 - Quarter), height, cut + half * pull, height - waist, cut, height - waist)
        cubicTo(cut - half * pull, height - waist, cut - half * (1 - Quarter), height, cut - half, height)
        outerCorners(start = true)
        close()
    } else {
        // Hasta dónde llega el tirón de la punta: horizontal en la gota, vertical en el círculo
        val inX = lerp(tip * pull, 0f, round)
        val inY = lerp(tip, tip * (1 - Quarter), round)
        moveTo(corner, 0f)
        lineTo(left - tip, 0f)
        cubicTo(left - tip * (1 - Quarter), 0f, left - inX, inY, left, tip)
        lineTo(left, height - tip)
        cubicTo(left - inX, height - inY, left - tip * (1 - Quarter), height, left - tip, height)
        outerCorners(start = true)
        close()
        moveTo(right + tip, 0f)
        outerCorners(start = false)
        lineTo(right + tip, height)
        cubicTo(right + tip * (1 - Quarter), height, right + inX, height - inY, right, height - tip)
        lineTo(right, tip)
        cubicTo(right + inX, inY, right + tip * (1 - Quarter), 0f, right + tip, 0f)
        close()
    }
}
