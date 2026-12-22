package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs

/** El contraste de WCAG, de 1 a 21. Con transparencias no vale: antes hay que mezclarlas con su fondo. */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/** Negro o blanco, el que mejor se lee sobre [background]. */
fun contentColorOn(background: Color): Color =
    if (contrastRatio(Color.Black, background) >= contrastRatio(Color.White, background)) Color.Black else Color.White

/** [this] como texto sobre [background]: se oscurece o se aclara lo justo para llegar a [minRatio], sin cambiar de tono. */
fun Color.readableOn(background: Color, minRatio: Float = 4.5f): Color {
    if (contrastRatio(this, background) >= minRatio) return this
    val target = if (background.luminance() > 0.5f) Color.Black else Color.White
    return (1..19).map { lerp(this, target, it * 0.05f) }.firstOrNull { contrastRatio(it, background) >= minRatio } ?: target
}

/** El tono en la rueda, de 0 a 360; null en los grises, que no tienen. */
val Color.hueDegrees: Float? get() = toHsv().takeIf { it.saturation > 0.08f && it.value > 0.08f }?.hue

/** Se parecen tanto que uno puede tomarse por el otro. Un gris no se confunde con nadie. */
fun Color.clashesWith(other: Color, degrees: Float = 24f): Boolean {
    val gap = abs((hueDegrees ?: return false) - (other.hueDegrees ?: return false))
    return minOf(gap, 360f - gap) < degrees
}

/** Un color como lo mueve una persona: el tono en grados y lo demás de 0 a 1. */
data class Hsv(val hue: Float, val saturation: Float, val value: Float, val alpha: Float = 1f) {
    fun toColor(): Color = Color.hsv(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f), alpha.coerceIn(0f, 1f))
}

fun Color.toHsv(): Hsv {
    val max = maxOf(red, green, blue)
    val range = max - minOf(red, green, blue)
    val hue = when {
        range == 0f -> 0f
        max == red -> 60f * (((green - blue) / range + 6f) % 6f)
        max == green -> 60f * ((blue - red) / range + 2f)
        else -> 60f * ((red - green) / range + 4f)
    }
    return Hsv(hue, if (max == 0f) 0f else range / max, max, alpha)
}

/** Otro color igual de vivo y de claro, [degrees] más allá en la rueda. */
fun Color.rotateHue(degrees: Float): Color {
    val max = maxOf(red, green, blue)
    val min = minOf(red, green, blue)
    val chroma = max - min
    if (chroma == 0f) return this
    val lightness = (max + min) / 2f
    val hue = when (max) {
        red -> 60f * (((green - blue) / chroma) % 6f)
        green -> 60f * ((blue - red) / chroma + 2f)
        else -> 60f * ((red - green) / chroma + 4f)
    }
    val saturation = (chroma / (1f - abs(2f * lightness - 1f))).coerceIn(0f, 1f)
    return Color.hsl(((hue + degrees) % 360f + 360f) % 360f, saturation, lightness, alpha)
}
