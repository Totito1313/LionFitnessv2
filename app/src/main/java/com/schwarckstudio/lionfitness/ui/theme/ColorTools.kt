package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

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

/** Cuánto de claro lo ve el ojo, de 0 a 1, sea del tono que sea: un amarillo y un azul con la misma pesan lo mismo. */
val Color.lightness: Float get() = convert(ColorSpaces.Oklab).red

/**
 * El mismo color, más claro o más oscuro: con la [lightness] que se pida, su tono girado [turn] grados y su viveza por [vivid]. Donde la
 * pantalla no llega a tanta viveza se queda en la que puede, sin cambiar de tono.
 */
fun Color.tone(lightness: Float, turn: Float = 0f, vivid: Float = 1f): Color {
    val lab = convert(ColorSpaces.Oklab)
    val hue = atan2(lab.blue, lab.green) + turn * PI.toFloat() / 180f
    val most = hypot(lab.green, lab.blue) * vivid
    if (most < 0.004f) return oklab(lightness, 0f, 0f)!!
    var from = 0f
    var to = most
    if (oklab(lightness, most * cos(hue), most * sin(hue)) == null) repeat(14) {
        val middle = (from + to) / 2
        if (oklab(lightness, middle * cos(hue), middle * sin(hue)) != null) from = middle else to = middle
    } else from = most
    return oklab(lightness, from * cos(hue), from * sin(hue)) ?: oklab(lightness, 0f, 0f)!!
}

/** Un color de OKLab, o null si la pantalla no lo tiene. Un gris siempre lo tiene. */
private fun oklab(lightness: Float, a: Float, b: Float): Color? {
    val l = (lightness + 0.3963377774f * a + 0.2158037573f * b).let { it * it * it }
    val m = (lightness - 0.1055613458f * a - 0.0638541728f * b).let { it * it * it }
    val s = (lightness - 0.0894841775f * a - 1.2914855480f * b).let { it * it * it }
    val linear = listOf(
        4.0767416621f * l - 3.3077115913f * m + 0.2309699292f * s, -1.2684380046f * l + 2.6097574011f * m - 0.3413193965f * s, -0.0041960863f * l - 0.7034186147f * m + 1.7076147010f * s
    )
    if ((a != 0f || b != 0f) && linear.any { it < -0.001f || it > 1.001f }) return null
    val (red, green, blue) = linear.map { it.coerceIn(0f, 1f) }
    return Color(red, green, blue, 1f, ColorSpaces.LinearSrgb).convert(ColorSpaces.Srgb)
}
