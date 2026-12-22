package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.ConfettiPiece
import com.schwarckstudio.lionfitness.domain.logic.ConfettiShape
import com.schwarckstudio.lionfitness.domain.logic.throwConfetti
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Los colores de una fiesta: el acento, los de los datos y el dorado de los récords. */
@Composable
fun confettiColors(): List<Color> = LionTheme.colors.let { listOf(it.Primary, it.Chart, it.Gold, it.AccentPurple, it.AccentGreen, it.Primary) }

/**
 * El confeti de lo que se celebra: papeles, cintas y discos que salen de las dos esquinas de abajo, frenan arriba y caen
 * meciéndose y dando vueltas. Solo una vez por pantalla, aunque se gire el teléfono. Sin movimiento, nada.
 */
@Composable
fun LionConfetti(modifier: Modifier = Modifier, colors: List<Color> = confettiColors()) {
    var finished by rememberSaveable { mutableStateOf(false) }
    if (finished || !LocalMotionEnabled.current) return
    val tokens = LionTheme.tokens.confetti
    val pieces = remember(tokens.pieces, colors.size) { throwConfetti(tokens.pieces, colors.size, Random.nextInt()) }
    val shade = LionTheme.colors.Ink
    // El reverso de un papel que gira, a la sombra
    val backs = remember(colors, shade) { colors.map { lerp(it, shade, 0.32f) } }
    val clock = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(tokens.seconds) {
        val start = withFrameNanos { it }
        while (clock.floatValue < tokens.seconds) clock.floatValue = (withFrameNanos { it } - start) / 1_000_000_000f
        finished = true
    }
    val brush = remember { ConfettiBrush() }
    Canvas(modifier) {
        val seconds = clock.floatValue * tokens.speed
        val end = tokens.seconds * tokens.speed
        val side = tokens.size.dp.toPx()
        // Al final se apagan todos juntos
        val fade = ((end - seconds) / (end * 0.22f)).coerceIn(0f, 1f)
        val canvas = drawContext.canvas
        for (piece in pieces) {
            val age = piece.age(seconds)
            if (age <= 0f) continue
            val x = piece.x(age) * size.width + piece.swayAt(age).dp.toPx()
            val y = piece.y(age) * size.height
            if (y > size.height + side * 3 || y < -side * 4) continue
            brush.draw(canvas, piece, age, x, y, side * piece.size, colors[piece.color], backs[piece.color], fade)
        }
    }
}

/** Dibuja un papelito tras otro con el mismo pincel: en cada fotograma hay más de cien. */
private class ConfettiBrush {
    private val fill = Paint()
    private val line = Paint().apply {
        style = PaintingStyle.Stroke
        strokeCap = StrokeCap.Round
    }
    private val ribbon = Path()

    fun draw(canvas: Canvas, piece: ConfettiPiece, age: Float, x: Float, y: Float, side: Float, front: Color, back: Color, alpha: Float) {
        val flip = piece.flip(age)
        val facing = cos(flip)
        val color = if (facing >= 0f) front else back
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(piece.turn(age))
        when (piece.shape) {
            ConfettiShape.Paper -> {
                // Nunca del todo de canto: desaparecería un instante
                canvas.scale(1f, abs(facing).coerceAtLeast(0.08f))
                fill.color = color
                fill.alpha = alpha
                canvas.drawRoundRect(-side * 0.42f, -side * 0.68f, side * 0.42f, side * 0.68f, side * 0.14f, side * 0.14f, fill)
            }
            ConfettiShape.Plate -> {
                canvas.scale(1f, abs(facing).coerceAtLeast(0.12f))
                line.color = color
                line.alpha = alpha
                line.strokeWidth = side * 0.3f
                canvas.drawOval(Rect(-side * 0.42f, -side * 0.42f, side * 0.42f, side * 0.42f), line)
            }
            ConfettiShape.Ribbon -> {
                ribbon.rewind()
                for (i in 0..RibbonPoints) {
                    val along = i / RibbonPoints.toFloat()
                    val px = sin(flip + along * 7f) * side * 0.34f
                    val py = (along - 0.5f) * side * 2.6f
                    if (i == 0) ribbon.moveTo(px, py) else ribbon.lineTo(px, py)
                }
                line.color = front
                line.alpha = alpha
                line.strokeWidth = side * 0.24f
                canvas.drawPath(ribbon, line)
            }
        }
        canvas.restore()
    }

    private companion object {
        const val RibbonPoints = 12
    }
}
