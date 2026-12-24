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
private const val MedalCanvas = 40f
private const val Shield = "M20 3L35 9V20C35 29 28.5 34.5 20 38C11.5 34.5 5 29 5 20V9Z"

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
    val shield = remember { PathParser().parsePathString(Shield).toPath() }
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
            lineTo(20f, y - 4f)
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
