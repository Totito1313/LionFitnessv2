package com.schwarckstudio.lionfitness.ui.components.watch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

// Los dos aparatos, dibujados con trazos: un reloj de caja cuadrada y pantalla redonda y un teléfono de bordes finos. No son la foto de ninguna marca, y dentro llevan lo que enseñe la app.

/** El metal, de la luz a la sombra. */
internal class Metal(val light: Color, val body: Color, val dark: Color, val edge: Color, val glass: Color, val band: Color, val bandDark: Color)

@Composable
@ReadOnlyComposable
internal fun metal(): Metal {
    val ink = LionTheme.colors.Ink
    val paper = LionTheme.colors.OnDark
    return Metal(lerp(ink, paper, 0.82f), lerp(ink, paper, 0.56f), lerp(ink, paper, 0.3f), lerp(ink, paper, 0.14f), ink, lerp(ink, paper, 0.3f), lerp(ink, paper, 0.16f))
}

private const val WatchWide = 1.06f
private const val WatchTall = 1.86f
private const val GlassShare = 0.8f

/** El reloj. [size]: lo que mide su caja. Lo de dentro recibe lo que mide la pantalla. */
@Composable
fun WatchMock(size: Dp, modifier: Modifier = Modifier, content: @Composable BoxScope.(glass: Dp) -> Unit) {
    val metal = metal()
    val shine = LionTheme.colors.OnDark
    Box(modifier.size(size * WatchWide, size * WatchTall), Alignment.Center) {
        Canvas(Modifier.matchParentSize()) { drawWatch(metal, this.size.height / WatchTall) }
        Box(Modifier.size(size * GlassShare).clip(CircleShape).background(metal.glass), Alignment.Center) {
            content(size * GlassShare)
            // El reflejo del cristal, apenas
            Box(Modifier.matchParentSize().background(Brush.linearGradient(0f to shine.copy(alpha = 0.10f), 0.34f to shine.copy(alpha = 0.02f), 0.36f to Color.Transparent)))
        }
    }
}

private fun DrawScope.drawWatch(metal: Metal, w: Float) {
    val c = center
    // La correa sale de debajo de la caja, se estrecha y se pierde
    for (side in listOf(-1f, 1f)) {
        val near = c.y + side * w * 0.42f
        val far = c.y + side * w * (WatchTall / 2)
        val band = Path().apply {
            moveTo(c.x - w * 0.39f, near)
            cubicTo(c.x - w * 0.37f, near + side * w * 0.16f, c.x - w * 0.3f, near + side * w * 0.2f, c.x - w * 0.29f, far)
            lineTo(c.x + w * 0.29f, far)
            cubicTo(c.x + w * 0.3f, near + side * w * 0.2f, c.x + w * 0.37f, near + side * w * 0.16f, c.x + w * 0.39f, near)
            close()
        }
        val ends = if (side < 0) arrayOf(0f to metal.band.copy(alpha = 0f), 0.5f to metal.band, 1f to metal.bandDark) else arrayOf(0f to metal.bandDark, 0.5f to metal.band, 1f to metal.band.copy(alpha = 0f))
        drawPath(band, Brush.verticalGradient(*ends, startY = minOf(near, far), endY = maxOf(near, far)))
        // El surco de cada lado
        for (x in listOf(-0.2f, 0.2f)) drawLine(
            Brush.verticalGradient(listOf(metal.light.copy(alpha = if (side < 0) 0f else 0.22f), metal.light.copy(alpha = if (side < 0) 0.22f else 0f)), minOf(near, far), maxOf(near, far)),
            Offset(c.x + w * x * 1.25f, near), Offset(c.x + w * x, far), w * 0.012f, StrokeCap.Round
        )
    }
    // Los dos botones asoman por la derecha
    for (y in listOf(-0.2f, 0.07f)) drawRoundRect(
        Brush.verticalGradient(listOf(metal.light, metal.dark), c.y + w * y, c.y + w * (y + 0.13f)), Offset(c.x + w * 0.475f, c.y + w * y), Size(w * 0.05f, w * 0.13f), CornerRadius(w * 0.02f)
    )
    val box = Offset(c.x - w / 2, c.y - w / 2)
    drawRoundRect(Brush.linearGradient(listOf(metal.light, metal.body, metal.dark), box, box + Offset(w, w)), box, Size(w, w), CornerRadius(w * 0.35f))
    val rim = w * 0.022f
    drawRoundRect(Brush.linearGradient(listOf(metal.body, metal.dark, metal.body), box, box + Offset(w, w)), box + Offset(rim, rim), Size(w - rim * 2, w - rim * 2), CornerRadius(w * 0.33f))
    drawCircle(Brush.linearGradient(listOf(metal.dark, metal.light), c - Offset(w * 0.4f, w * 0.4f), c + Offset(w * 0.4f, w * 0.4f)), w * 0.452f)
    drawCircle(metal.edge, w * 0.44f)
    drawCircle(metal.glass, w * 0.428f)
}

private const val PhoneTall = 2.1f
private const val PhoneRim = 0.03f

/** Lo que mide de alto un teléfono de [width]. */
fun phoneHeight(width: Dp): Dp = width * PhoneTall

/** El teléfono, de bordes finos y con la cámara en un agujero. Lo de dentro recibe lo que mide de ancho la pantalla. */
@Composable
fun PhoneMock(width: Dp, modifier: Modifier = Modifier, content: @Composable BoxScope.(screen: Dp) -> Unit) {
    val metal = metal()
    Box(modifier.size(width, phoneHeight(width)), Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val round = CornerRadius(w * 0.125f)
            for ((from, tall) in listOf(0.2f to 0.13f, 0.36f to 0.07f)) drawRoundRect(metal.dark, Offset(w * 0.99f, size.height * from), Size(w * 0.022f, size.height * tall), CornerRadius(w * 0.01f))
            drawRoundRect(Brush.linearGradient(listOf(metal.light, metal.dark, metal.body), Offset.Zero, Offset(w, size.height)), cornerRadius = round)
            drawRoundRect(metal.glass, Offset(w * 0.012f, w * 0.012f), Size(w * 0.976f, size.height - w * 0.024f), CornerRadius(w * 0.114f))
        }
        Box(Modifier.size(width * (1 - PhoneRim * 2), phoneHeight(width) - width * PhoneRim * 2).clip(RoundedCornerShape(width * 0.1f))) {
            content(width * (1 - PhoneRim * 2))
            Canvas(Modifier.matchParentSize()) {
                val hole = Offset(size.width / 2, size.width * 0.062f)
                drawCircle(metal.glass, size.width * 0.026f, hole)
                drawCircle(metal.edge, size.width * 0.012f, hole, style = Stroke(size.width * 0.004f))
            }
        }
    }
}

/** Una letra dentro de un dibujo: mide lo que se le diga y no crece con la del teléfono, que aquí es parte del dibujo. */
@Composable
internal fun DrawnText(text: String, size: Dp, color: Color, modifier: Modifier = Modifier, isFigure: Boolean = false, weight: FontWeight = FontWeight.SemiBold) {
    val high = with(LocalDensity.current) { size.toSp() }
    Text(text, modifier, color, style = (if (isFigure) LionType.display else LionType.control.copy(fontWeight = weight)).copy(fontSize = high, lineHeight = high * 1.12f), maxLines = 1, softWrap = false)
}
