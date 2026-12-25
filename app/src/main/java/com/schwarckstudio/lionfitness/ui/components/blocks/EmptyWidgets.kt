package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.PendingBlocks
import com.schwarckstudio.lionfitness.ui.components.exercises.MiniBody
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.muscles.MedalCanvas
import com.schwarckstudio.lionfitness.ui.components.muscles.RankShield
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColors
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Los widgets el primer día. Lo punteado es el sitio de lo que va a haber, y cada uno dice qué hacer para llenarlo.

/** Lo que pide un widget para encenderse. */
@get:StringRes
private val Block.asks: Int
    get() = when (this) {
        Block.HomeVolume -> R.string.empty_kilos
        Block.HomeRecords -> R.string.empty_records
        Block.HomeRun -> R.string.empty_run
        Block.HomeMood -> R.string.empty_mood
        Block.HomeNear -> R.string.empty_near
        Block.HomeBar -> R.string.empty_bar
        Block.HomeStrength -> R.string.empty_strength
        Block.HomeSince -> R.string.empty_since
        Block.HomeVersus -> R.string.empty_versus
        Block.HomeRanks -> R.string.empty_ranks
        Block.HomeHour -> R.string.empty_hour
        Block.HomeRound -> R.string.empty_round
        Block.HomeThen -> R.string.empty_then
        else -> R.string.empty_tape
    }

/** Cuántos van encendidos, encima de los que faltan. */
@Composable
internal fun LightsUpTitle(pending: PendingBlocks) = Row(
    Modifier.fillMaxWidth().padding(start = LionSpace.x8, end = LionSpace.x8, top = LionSpace.x14, bottom = LionSpace.x2), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
) {
    Column(Modifier.weight(1f)) {
        Text(stringResource(R.string.empty_title), Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.section)
        Text(stringResource(R.string.empty_count, pending.lit, pending.total), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
    LionProgressBar(pending.lit / pending.total.coerceAtLeast(1).toFloat(), Modifier.width(CountWide), LionTheme.colors.Primary)
}

private val CountWide = 96.dp

/** Un widget sin nada que contar todavía, en pequeño. [onClick], solo si se puede llenar sin entrenar. */
@Composable
internal fun EmptyWidget(block: Block, onClick: (() -> Unit)? = null) = Widget(BlockSize.Small, onClick, Modifier.semantics(mergeDescendants = true) {}) {
    Drawing(block)
    Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        Name(stringResource(block.title))
        Text(stringResource(block.asks), Modifier.width(AskWide), LionTheme.colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.Bold))
    }
}

private val AskWide = 92.dp

/** Una línea a trozos de ese grueso. */
private fun DrawScope.dashed(width: Dp, on: Float = 2.2f, off: Float = 2.8f) = width.toPx().let { Stroke(it, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(it * on, it * off))) }

@Composable
private fun BoxScope.Art(width: Dp, height: Dp, alignment: Alignment = Alignment.CenterEnd, end: Dp = LionSpace.x12, draw: DrawScope.() -> Unit) =
    Canvas(Modifier.align(alignment).padding(end = end).size(width, height).clearAndSetSemantics { }.drawnOnce(), draw)

@Composable
private fun BoxScope.Drawing(block: Block) {
    val colors = LionTheme.colors
    val line = colors.TextSecondary
    val track = colors.Track
    when (block) {
        Block.HomeVolume -> Box(Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x10).width(96.dp).alpha(LionVeil.Medium)) { VehicleDrawing(HeavyThing.Car, vehicleColors(), Modifier.fillMaxWidth()) }
        Block.HomeRecords -> Art(84.dp, 84.dp) {
            drawCircle(colors.GoldText, size.minDimension / 2 - 2.dp.toPx(), style = dashed(2.dp))
            drawCircle(colors.GoldText.copy(alpha = 0.6f), size.minDimension * 0.33f, style = dashed(1.4.dp))
            drawCircle(colors.GoldText, 5.dp.toPx(), style = Stroke(2.dp.toPx()))
        }
        Block.HomeRun, Block.HomeBar -> Art(104.dp, 52.dp, Alignment.CenterEnd, 0.dp) { bar(colors.TextTertiary, line, if (block == Block.HomeRun) 6 else 1) }
        Block.HomeMood -> Art(64.dp, 64.dp) {
            drawCircle(line, size.minDimension / 2 - 2.dp.toPx(), style = dashed(2.dp))
            listOf(0.36f, 0.64f).forEach { drawCircle(line, 3.4.dp.toPx(), Offset(size.width * it, size.height * 0.42f)) }
            drawLine(line, Offset(size.width * 0.33f, size.height * 0.64f), Offset(size.width * 0.67f, size.height * 0.64f), 3.dp.toPx(), StrokeCap.Round)
        }
        Block.HomeNear -> Art(62.dp, 84.dp) {
            // Ocho repeticiones por hacer
            val cell = Size(size.width * 0.44f, 13.dp.toPx())
            repeat(8) { at -> drawRoundRect(colors.GoldText, Offset(if (at % 2 == 0) 1.dp.toPx() else size.width - cell.width - 1.dp.toPx(), 2.dp.toPx() + at / 2 * (cell.height + 8.dp.toPx())), cell, CornerRadius(cell.height / 2), dashed(1.5.dp)) }
        }
        Block.HomeStrength, Block.HomeThen -> Art(92.dp, 74.dp, Alignment.CenterEnd, 0.dp) {
            drawPath(Path().apply { moveTo(0f, size.height * 0.9f); cubicTo(size.width * 0.35f, size.height * 0.86f, size.width * 0.4f, size.height * 0.4f, size.width, size.height * 0.12f) }, colors.Chart, style = dashed(2.4.dp, 0.6f, 2.6f))
            drawCircle(colors.Chart, 5.dp.toPx(), Offset(5.dp.toPx(), size.height * 0.9f))
        }
        Block.HomeSince, Block.HomeTape -> MiniBody({ 0f }, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x14, top = LionSpace.x8, bottom = LionSpace.x8).fillMaxHeight())
        Block.HomeVersus -> Art(78.dp, 60.dp) {
            // Dos calles: la de esta semana y la que viene detrás
            val lane = 22.dp.toPx()
            drawRoundRect(track, size = Size(size.width, lane), cornerRadius = CornerRadius(lane / 2))
            drawRoundRect(line, Offset(1.dp.toPx(), size.height - lane), Size(size.width - 2.dp.toPx(), lane - 1.dp.toPx()), CornerRadius(lane / 2), dashed(1.6.dp))
            drawCircle(colors.Chart, lane * 0.32f, Offset(lane / 2, lane / 2))
        }
        Block.HomeRanks -> Art(60.dp, 66.dp) {
            val w = size.width
            val h = size.height
            drawPath(Path().apply {
                addPath(PathParser().parsePathString(RankShield).toPath().apply { transform(Matrix().apply { scale(w / MedalCanvas, h / MedalCanvas) }) })
            }, line, style = dashed(2.dp))
        }
        Block.HomeHour -> Art(86.dp, 86.dp) {
            drawCircle(track, size.minDimension / 2 - 4.5.dp.toPx(), style = Stroke(9.dp.toPx()))
            repeat(12) { at ->
                val angle = at * PI / 6
                val to = Offset(sin(angle).toFloat(), -cos(angle).toFloat())
                drawLine(line, center + to * (size.minDimension * 0.33f), center + to * (size.minDimension * 0.28f), 1.6.dp.toPx(), StrokeCap.Round)
            }
            drawLine(line, center, center + Offset(0f, -size.height * 0.23f), 2.dp.toPx(), StrokeCap.Round)
            drawLine(line, center, center + Offset(size.width * 0.17f, size.height * 0.09f), 2.dp.toPx(), StrokeCap.Round)
        }
        Block.HomeRound -> Art(70.dp, 84.dp) {
            val x = size.width / 2
            drawLine(track, Offset(x, 0f), Offset(x, size.height), 7.dp.toPx(), StrokeCap.Round)
            drawLine(colors.Chart, Offset(x, size.height * 0.84f), Offset(x, size.height), 7.dp.toPx(), StrokeCap.Round)
            drawCircle(colors.Chart, 7.dp.toPx(), Offset(x, size.height * 0.84f))
            drawCircle(line, 12.dp.toPx(), Offset(x, 14.dp.toPx()), style = dashed(1.8.dp))
        }
        else -> Unit
    }
}

/** La punta de una barra con [plates] discos por poner. */
private fun DrawScope.bar(steel: Color, line: Color, plates: Int) {
    val middle = size.height / 2
    drawRoundRect(steel, Offset(0f, middle - 3.dp.toPx()), Size(size.width * 0.16f, 6.dp.toPx()), CornerRadius(2.dp.toPx()))
    drawRoundRect(steel, Offset(size.width * 0.13f, middle - 5.dp.toPx()), Size(size.width * 0.87f, 10.dp.toPx()), CornerRadius(3.dp.toPx()))
    drawRoundRect(steel, Offset(size.width * 0.11f, middle - 11.dp.toPx()), Size(6.dp.toPx(), 22.dp.toPx()), CornerRadius(2.dp.toPx()))
    repeat(plates) { at ->
        drawRoundRect(
            line.copy(alpha = if (at == 0) 1f else 0.45f - at * 0.06f), Offset(size.width * 0.21f + at * 12.dp.toPx(), 1.dp.toPx()), Size(8.dp.toPx(), size.height - 2.dp.toPx()), CornerRadius(3.dp.toPx()),
            dashed(if (at == 0) 1.8.dp else 1.2.dp)
        )
    }
}
