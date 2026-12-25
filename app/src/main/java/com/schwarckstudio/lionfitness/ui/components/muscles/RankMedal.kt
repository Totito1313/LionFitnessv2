package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.domain.logic.Rank
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** El color de un rango. Es para rellenos y trazos: el nombre que lleva al lado se escribe en el color del texto. */
val Rank.color: Color
    @Composable get() {
        val colors = LionTheme.colors
        return when (this) {
            Rank.Iron -> colors.RankIron
            Rank.Bronze -> colors.RankBronze
            Rank.Silver -> colors.RankSilver
            Rank.Gold -> colors.RankGold
            Rank.Diamond -> colors.RankDiamond
            Rank.Lion -> colors.RankLion
        }
    }

/** El lienzo en el que está dibujada la medalla. */
internal const val MedalCanvas = 40f
internal const val RankShield = "M23.71 4.49L31.29 7.51C33.44 8.38 35 10.68 35 13L35 20C35 27.67 30.28 32.8 23.62 36.31C21.52 37.29 18.48 37.29 16.38 36.31C9.72 32.8 5 27.67 5 20L5 13C5 10.68 6.56 8.38 8.71 7.51L16.29 4.49C18.44 3.62 21.56 3.62 23.71 4.49Z"

/** Los galones que caben en el escudo: el de Diamante lleva los mismos que el de Oro y se distingue por el color. */
private const val MostStripes = 4
private const val ManeRays = 10

/**
 * La medalla de un rango: un escudo con un galón más por cada uno y, en el último, la melena del león. [description] es lo
 * que lee TalkBack; null si el nombre ya está escrito al lado.
 */
@Composable
fun RankMedal(rank: Rank, modifier: Modifier = Modifier, size: Dp = LionSize.Small, description: String? = rank.label) {
    val color = rank.color
    val shield = remember { PathParser().parsePathString(RankShield).toPath() }
    val spoken = if (description != null) Modifier.semantics { contentDescription = description } else Modifier.clearAndSetSemantics { }
    Canvas(modifier.size(size).then(spoken).drawnOnce()) {
        scale(this.size.minDimension / MedalCanvas, pivot = Offset.Zero) {
            drawPath(shield, color, alpha = 0.17f)
            drawPath(shield, color, style = Stroke(2f, join = StrokeJoin.Round))
            if (rank == Rank.Lion) drawMane(color) else drawStripes(color, (rank.ordinal + 1).coerceAtMost(MostStripes))
        }
    }
}

private fun DrawScope.drawStripes(color: Color, count: Int) {
    repeat(count) { index ->
        val y = 23.5f - 4.6f * index + (count - 1) * 2.3f
        val stripe = Path().apply {
            moveTo(12.5f, y)
            lineTo(17.6f, y - 2.7f)
            quadraticTo(20f, y - 4f, 22.4f, y - 2.7f)
            lineTo(27.5f, y)
        }
        drawPath(stripe, color, style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawMane(color: Color) {
    val middle = Offset(20f, 20f)
    repeat(ManeRays) { index ->
        val angle = (2 * PI * index / ManeRays).toFloat()
        drawLine(color, middle, middle + Offset(sin(angle), -cos(angle)) * 11.5f, 2.4f, StrokeCap.Round)
    }
    drawCircle(color, 5.6f, middle)
}
