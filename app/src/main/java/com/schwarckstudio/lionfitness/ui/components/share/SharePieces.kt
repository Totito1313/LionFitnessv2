package com.schwarckstudio.lionfitness.ui.components.share

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLine
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.SharePiece
import com.schwarckstudio.lionfitness.domain.logic.ShareStyle
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.exercises.bodyColors
import com.schwarckstudio.lionfitness.ui.components.exercises.drawBody
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.muscles.RankMedal
import com.schwarckstudio.lionfitness.ui.components.muscles.color
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.components.workouts.level
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.weekDayLetter
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.abs

private const val MostLines = 6
private const val MostRanks = 6
private const val MostRecords = 3
private const val MostMuscles = 4

/** Una pieza de la tarjeta, en el marco que pide su diseño. */
@Composable
internal fun SharePieceView(piece: SharePiece, data: ShareData, look: ShareLook, words: ShareWords, panel: Color) {
    if (piece == SharePiece.Figures) return Figures(words.figures, changeText(data.volumeChange), look.style, panel)
    Frame(titleOf(piece, data), look.style, panel) {
        when (piece) {
            SharePiece.Figures -> Unit
            SharePiece.Body -> Worked(data)
            SharePiece.BodyRanks -> data.board?.let { RankedBody(it) }
            SharePiece.Ranking -> data.board?.let { Ranking(it) }
            SharePiece.Radar -> LionRadar(BodyZone.entries.map { it.label }, BodyZone.entries.map { data.zones[it] ?: 0f }, stringResource(R.string.share_radar))
            SharePiece.Exercises -> Lines(data.lines, MostLines, words)
            SharePiece.Record -> Lines(data.records, MostRecords, words, UiIcons.Trophy)
            SharePiece.Strength -> Strength(data, words)
            SharePiece.Volume -> Volume(data, look, words)
            SharePiece.Calendar -> MonthGrid(data)
            SharePiece.Streak -> Streak(data.streakWeeks)
            SharePiece.Weight -> Weight(data, words)
        }
    }
}

@Composable
private fun titleOf(piece: SharePiece, data: ShareData): String? = when (piece) {
    // Lo dice el propio dibujo
    SharePiece.Volume, SharePiece.Streak, SharePiece.Figures -> null
    SharePiece.Radar -> stringResource(if (data.topic == ShareTopic.Ranks) R.string.share_radar_ranks else R.string.share_radar)
    SharePiece.Calendar -> monthText(data.month, appLocale)
    else -> piece.label
}

/** Un panel, una raya encima o nada, según el diseño. */
@Composable
private fun Frame(title: String?, style: ShareStyle, panel: Color, content: @Composable ColumnScope.() -> Unit) {
    val centered = style == ShareStyle.Centered
    Column(
        Modifier.fillMaxWidth().then(
            if (style == ShareStyle.Cards) Modifier.clip(LionShapes.Card).background(panel).padding(LionSpace.x16) else Modifier
        ),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x10),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        if (style == ShareStyle.Poster) Box(Modifier.fillMaxWidth().height(2.dp).background(LionTheme.colors.TextPrimary.copy(alpha = 0.32f)))
        if (title != null) Eyebrow(title, color = LionTheme.colors.TextSecondary)
        content()
    }
}

/** En un póster, la primera manda; en los demás van iguales. [change] es cuánto cambió el volumen. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Figures(figures: List<ShareFigure>, change: String?, style: ShareStyle, panel: Color) {
    val colors = LionTheme.colors
    when (style) {
        ShareStyle.Cards -> Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            figures.chunked(2).forEach { row ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    row.forEach { figure ->
                        Column(Modifier.weight(1f).fillMaxHeight().clip(LionShapes.Card).background(panel).padding(horizontal = LionSpace.x16, vertical = LionSpace.x14)) {
                            // La unidad no se corta: una cifra larga se escribe más pequeña
                            Text(
                                figureWithUnit(figure.value, figure.unit), style = LionType.headline, color = colors.TextPrimary, maxLines = 1, softWrap = false,
                                autoSize = TextAutoSize.StepBased(LionType.headline.fontSize / 2, LionType.headline.fontSize)
                            )
                            Text(figure.label, style = LionType.caption, color = colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        ShareStyle.Poster -> Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            val first = figures.first()
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    Text(figureWithUnit(first.value, first.unit), style = LionType.celebration, color = colors.AccentText, maxLines = 1)
                    if (change != null) LionTag(change, color = colors.AccentText)
                }
                Text(first.label, style = LionType.body, color = colors.TextSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x20)) {
                figures.drop(1).forEach { figure ->
                    Column {
                        Text(figureWithUnit(figure.value, figure.unit), style = LionType.tile, color = colors.TextPrimary, maxLines = 1)
                        Text(figure.label, style = LionType.caption, color = colors.TextSecondary, maxLines = 1)
                    }
                }
            }
        }
        ShareStyle.Centered -> FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x24, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(LionSpace.x14)
        ) {
            figures.forEach { figure ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(figureWithUnit(figure.value, figure.unit), style = LionType.headline, color = colors.TextPrimary, maxLines = 1)
                    Text(figure.label, style = LionType.caption, color = colors.TextSecondary, maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.Worked(data: ShareData) {
    BodyMap(data.work, Modifier.height(BodyHeight).align(Alignment.CenterHorizontally))
    FlowRow(
        Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(LionSpace.x14, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x4)
    ) {
        data.work.muscles.entries.filter { it.value > 0f }.sortedByDescending { it.value }.take(MostMuscles).forEach { (muscle, _) ->
            Text(muscle.label, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
        }
    }
}

private val BodyHeight = 208.dp
private const val RankHeat = 0.86f

/** Cada músculo del color de su rango, y el rango general debajo. */
@Composable
private fun ColumnScope.RankedBody(board: RankBoard) {
    val colors = bodyColors()
    val tints = board.muscles.associate { it.muscle to it.score.rank.color }
    val form = LocalBodyForm.current
    Row(Modifier.height(BodyHeight).align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEach { side ->
            Canvas(Modifier.fillMaxHeight().aspectRatio(side.whole.width / side.whole.height)) {
                drawBody(side, side.whole, colors, fibers = true, tint = { tints[it.muscle] ?: colors.worked }) { if (it.muscle in tints) RankHeat else 0f }
            }
        }
    }
    board.overall?.let { overall ->
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            RankMedal(overall.rank, size = LionSize.Large, description = null)
            Column {
                Text(overall.rank.label, style = LionType.headline, color = LionTheme.colors.TextPrimary)
                Text(stringResource(R.string.share_figure_rank), style = LionType.caption, color = LionTheme.colors.TextSecondary)
            }
        }
    }
}

@Composable
private fun Ranking(board: RankBoard) = Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    board.muscles.take(MostRanks).forEach { rank ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            RankMedal(rank.score.rank, description = null)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Told(rank.muscle.label, rank.score.rank.label)
                LionProgressBar(rank.score.progress, color = rank.score.rank.color)
            }
        }
    }
}

/** Un nombre a la izquierda y lo suyo a la derecha. */
@Composable
private fun Told(name: String, value: String, modifier: Modifier = Modifier, icon: ImageVector? = null, trailing: @Composable () -> Unit = {}) = Row(
    modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
) {
    if (icon != null) Icon(icon, null, Modifier.size(LionIcon.Small), tint = LionTheme.colors.Gold)
    Text(name, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
    Text(value, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
    trailing()
}

@Composable
private fun Lines(lines: List<ShareLine>, most: Int, words: ShareWords, icon: ImageVector? = null) = Column(
    Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
) {
    // Con uno solo de más se enseña ese, no «y 1 más»
    val shown = if (lines.size <= most + 1) lines else lines.take(most)
    shown.forEach { line ->
        Told(words.name(line), words.value(line), icon = icon ?: UiIcons.Trophy.takeIf { line.isRecord }) {
            changeText(line.change)?.let { Text(it, style = LionType.secondary, color = LionTheme.colors.TextSecondary) }
        }
    }
    val rest = lines.size - shown.size
    if (rest > 0) Text(pluralStringResource(R.plurals.share_more, rest, rest), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
}

@Composable
private fun Strength(data: ShareData, words: ShareWords) {
    val lift = data.lift ?: return
    val now = "${words.number(lift.now, 1)} ${ShareWords.KG}"
    if (data.name != lift.exercise.name) Text(
        lift.exercise.name.orEmpty(), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Text(now, style = LionType.headline, color = LionTheme.colors.TextPrimary)
        changeText(lift.change)?.let { LionTag(it, color = LionTheme.colors.AccentText) }
    }
    LionSparkline(lift.points.map { it.max }, now, Modifier.fillMaxWidth().height(SparkHeight), lift.points.map { it.day.toEpochDay() }, LionTheme.colors.Chart)
    Text(stringResource(R.string.share_estimated), style = LionType.caption, color = LionTheme.colors.TextSecondary)
}

private val SparkHeight = 64.dp

@Composable
private fun Volume(data: ShareData, look: ShareLook, words: ShareWords) {
    val (thing, count) = words.volume(look) ?: return
    Told(thing.icon, "${words.number(data.volumeKg, 0)} ${ShareWords.KG}", thing.countText(count), look.style)
}

@Composable
private fun Streak(weeks: Int) = Told(UiIcons.Flame, weeks.toString(), pluralStringResource(R.plurals.share_streak, weeks), null)

/** Un dibujo, su cifra y lo que quiere decir. */
@Composable
private fun Told(icon: ImageVector, figure: String, text: String, style: ShareStyle?) = Row(
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
) {
    IconCircle(icon, color = LionTheme.colors.AccentText, size = LionSize.Tile)
    Column(if (style == ShareStyle.Centered) Modifier else Modifier.weight(1f, fill = false)) {
        Text(figure, style = LionType.headline, color = LionTheme.colors.TextPrimary, maxLines = 1)
        Text(text, style = LionType.body, color = LionTheme.colors.TextSecondary)
    }
}

@Composable
private fun Weight(data: ShareData, words: ShareWords) {
    val weight = data.weight ?: return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Text(figureWithUnit(words.number(weight, 1), ShareWords.KG), style = LionType.headline, color = LionTheme.colors.TextPrimary)
        data.weightChange?.takeIf { abs(it) >= 0.05 }?.let {
            LionTag("${if (it > 0) "+" else "−"}${words.number(abs(it), 1)} ${ShareWords.KG}", color = LionTheme.colors.AccentText)
        }
    }
}

/** El mes entero, un cuadro por día: cuanto más fuerte, más series. */
@Composable
private fun MonthGrid(data: ShareData) {
    val colors = LionTheme.colors
    val levels = listOf(colors.Track, colors.HeatLevel1, colors.HeatLevel2, colors.HeatLevel3, colors.HeatLevel4)
    val most = data.setsByDay.values.maxOrNull() ?: 0
    val first = data.month.atDay(1)
    val blank = first.dayOfWeek.value - 1
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            DayOfWeek.entries.forEach {
                Text(weekDayLetter(it.value - 1), Modifier.weight(1f), style = LionType.caption, color = colors.TextSecondary, textAlign = TextAlign.Center)
            }
        }
        (0 until blank + data.month.lengthOfMonth()).chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                repeat(7) { slot ->
                    val day: LocalDate? = week.getOrNull(slot)?.let { it - blank }?.takeIf { it >= 0 }?.let { first.plusDays(it.toLong()) }
                    Box(
                        Modifier.weight(1f).height(DayHeight).clip(LionShapes.Tile)
                            .background(if (day == null) Color.Transparent else levels[level(data.setsByDay[day] ?: 0, most)])
                    )
                }
            }
        }
    }
}

private val DayHeight = 22.dp
