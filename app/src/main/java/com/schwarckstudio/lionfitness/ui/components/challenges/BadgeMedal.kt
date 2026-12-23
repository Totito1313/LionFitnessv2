package com.schwarckstudio.lionfitness.ui.components.challenges

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.domain.logic.Badge
import com.schwarckstudio.lionfitness.domain.logic.Rank
import com.schwarckstudio.lionfitness.ui.components.muscles.color
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val Petals = 10
private const val Points = 180

/** Los colores de los rangos, del primer nivel al último: quien los conoce ya sabe leerlos. Sin ganar, gris. */
val Badge.color: Color
    @Composable get() =
        if (level == 0) LionTheme.colors.TextTertiary
        else Rank.entries[(level - 1) * (Rank.entries.size - 1) / (kind.goals.size - 1).coerceAtLeast(1)].color

/** La medalla de una insignia: una flor de bordes redondos, con su icono y alrededor lo que falta para el nivel siguiente. */
@Composable
fun BadgeMedal(badge: Badge, modifier: Modifier = Modifier, size: Dp = LionSize.Tile) {
    val color = badge.color
    val track = LionTheme.colors.Track
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val middle = center
            val radius = this.size.minDimension / 2
            val line = radius * 0.09f
            val flower = Path().apply {
                repeat(Points) { index ->
                    val angle = (2 * PI * index / Points).toFloat()
                    val reach = radius * (0.72f + 0.045f * cos(Petals * angle))
                    val point = middle + Offset(sin(angle), -cos(angle)) * reach
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
                close()
            }
            drawPath(flower, color, alpha = 0.17f)
            drawPath(flower, color, style = Stroke(line * 0.8f, join = StrokeJoin.Round))
            val inset = line / 2
            val arc = Size(radius * 2 - line, radius * 2 - line)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), arc, style = Stroke(line, cap = StrokeCap.Round))
            if (badge.progress > 0f) drawArc(color, -90f, 360f * badge.progress, false, Offset(inset, inset), arc, style = Stroke(line, cap = StrokeCap.Round))
        }
        Icon(badge.kind.icon, null, tint = color, modifier = Modifier.size(size * 0.36f))
    }
}
