package com.schwarckstudio.lionfitness.ui.components.share

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.CompareSpan
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.ShareBack
import com.schwarckstudio.lionfitness.domain.logic.ShareData
import com.schwarckstudio.lionfitness.domain.logic.ShareLine
import com.schwarckstudio.lionfitness.domain.logic.ShareLook
import com.schwarckstudio.lionfitness.domain.logic.SharePiece
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.StoryLayout
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyColors
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.exercises.WorkedBody
import com.schwarckstudio.lionfitness.ui.components.exercises.bodyColors
import com.schwarckstudio.lionfitness.ui.components.exercises.drawBody
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.muscles.RankMedal
import com.schwarckstudio.lionfitness.ui.components.muscles.color
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.drawingRatio
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.components.workouts.isDrawn
import com.schwarckstudio.lionfitness.ui.components.workouts.level
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColorsOn
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.lionColors
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.told
import com.schwarckstudio.lionfitness.util.weekDayLetter
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.abs

private const val MostLines = 4
private const val MostRanks = 4
private const val MostMuscles = 3

/** Con más, el dibujo se repite tanto que ya no se cuenta: se pone uno. */
private const val MostDrawn = 6

/** Lo más ancho que se pone algo en el lienzo. */
internal val StoryWide = 312.dp
private val PanelWidth = 280.dp

/** La cifra grande deja sitio al cuerpo. */
private val TotalWidth = 220.dp
private val BodyHeight = StoryLayout.BODY.dp
private val RanksHeight = 300.dp

/** Una pieza con datos, a su tamaño. Se escribe con los colores de [LionTheme], que en el lienzo son los que mejor se leen sobre el fondo. */
@Composable
internal fun StoryPiece(piece: SharePiece, data: ShareData, look: ShareLook, words: ShareWords, panel: Color) {
    val ink = LionTheme.colors.TextPrimary
    when (piece) {
        SharePiece.Title -> Column(Modifier.widthIn(max = StoryWide)) {
            Text(words.title, style = LionType.hero, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(LionType.section.fontSize, LionType.hero.fontSize))
            Text(words.moment.replaceFirstChar { it.uppercase() }, style = Bold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        SharePiece.Total -> words.total()?.let { (figure, label) ->
            Column(Modifier.widthIn(max = TotalWidth)) {
                Text(
                    figure, style = LionType.clock.copy(lineHeight = 1.02.em), color = ink, maxLines = 1, softWrap = false, autoSize = TextAutoSize.StepBased(LionType.headline.fontSize, LionType.clock.fontSize)
                )
                Text(label, style = Bold, color = ink, maxLines = 1)
            }
        }
        SharePiece.Body -> StoryBody(data.work, look.back, Modifier.height(BodyHeight))
        SharePiece.Sets -> Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
            data.work.muscles.entries.filter { it.value >= 0.5f }.sortedByDescending { it.value }.take(MostMuscles).forEach { (muscle, sets) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(words.number(sets.toDouble(), 0), style = LionType.hero, color = ink)
                    Text(muscle.label, style = Bold, color = ink, maxLines = 1)
                }
            }
        }
        SharePiece.Volume -> Compared(data, look, words)
        SharePiece.Streak -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Icon(UiIcons.Flame, null, Modifier.size(LionSize.Row), tint = ink)
            Column {
                Text(data.streakWeeks.toString(), style = LionType.hero, color = ink)
                Text(pluralStringResource(R.plurals.share_streak, data.streakWeeks), style = Bold, color = ink, maxLines = 1)
            }
        }
        SharePiece.Calendar -> Column(Modifier.width(MonthWidth), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val days = data.setsByDay.size
            Text(pluralStringResource(R.plurals.share_month_workouts, days, days, monthText(data.month, appLocale).substringBefore(' ')), style = Bold, color = ink, maxLines = 1)
            MonthGrid(data)
        }
        SharePiece.Record -> Records(data, words)
        SharePiece.Strength -> Strength(data, words)
        SharePiece.BodyRanks -> data.board?.let { board -> Column { RankedBody(board) } }
        SharePiece.Ranking -> data.board?.let { Panel(panel) { Ranking(it) } }
        SharePiece.Exercises -> Panel(panel) { Lines(data.lines, MostLines, words) }
        SharePiece.Figures -> Figures(words.figures, panel)
        SharePiece.Radar -> Panel(panel) {
            Text(stringResource(if (data.topic == ShareTopic.Ranks) R.string.share_radar_ranks else R.string.share_radar), style = Bold, color = ink)
            LionRadar(BodyZone.entries.map { it.label }, BodyZone.entries.map { data.zones[it] ?: 0f }, stringResource(R.string.share_radar))
        }
        SharePiece.Weight -> Weight(data, words)
    }
}

private val Bold: TextStyle @Composable @ReadOnlyComposable get() = LionType.body.copy(fontWeight = FontWeight.Bold)
private val MonthWidth = 204.dp

/** Lo que lleva renglones va en su caja: suelto sobre un dibujo no se leería. */
@Composable
private fun Panel(color: Color, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.width(PanelWidth).clip(LionShapes.Card).background(color).padding(LionSpace.x16), verticalArrangement = Arrangement.spacedBy(LionSpace.x10), content = content)

/** El cuerpo entero, por el lado que mejor enseña lo que se trabajó: sobre un color lo oscurece, y sobre lo demás se aclara. */
@Composable
internal fun StoryBody(work: BodyWork, back: ShareBack, modifier: Modifier = Modifier) {
    val ink = LionTheme.colors.TextPrimary
    val overColor = back == ShareBack.Accent || back == ShareBack.Gradient
    val poster = LionTheme.tokens.poster
    val shade = if (overColor) LionTheme.colors.Ink else ink
    val kind = remember(work) { kindOf(listOf(work to 1)) }
    WorkedBody(work, BodyColors(shade.copy(alpha = if (overColor) poster.silhouette else 0.16f), shade.copy(alpha = if (overColor) poster.muscle else 0.12f), ink, Color.Transparent), modifier, kind)
}

@Composable
private fun Figures(figures: List<ShareFigure>, panel: Color) = Column(Modifier.width(StoryWide), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    figures.take(4).chunked(2).forEach { row ->
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            row.forEach { figure ->
                Column(Modifier.weight(1f).fillMaxHeight().clip(LionShapes.Card).background(panel).padding(horizontal = LionSpace.x16, vertical = LionSpace.x14)) {
                    // La unidad no se corta: una cifra larga se escribe más pequeña
                    Text(
                        figureWithUnit(figure.value, figure.unit), style = LionType.headline, color = LionTheme.colors.TextPrimary, maxLines = 1, softWrap = false,
                        autoSize = TextAutoSize.StepBased(LionType.headline.fontSize / 2, LionType.headline.fontSize)
                    )
                    Text(figure.label, style = Bold, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Lo levantado, en cosas que se sabe que pesan: tantas como caben o, si son muchas, una y cuántas. */
@Composable
private fun Compared(data: ShareData, look: ShareLook, words: ShareWords) {
    val (thing, count) = words.volume(look) ?: return
    val colors = LionTheme.colors
    val drawing = vehicleColorsOn(colors.TextPrimary, if (colors.TextPrimary.luminance() > 0.5f) colors.Ink else colors.OnDark)
    Column(Modifier.width(ComparedWidth), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        // De qué kilos se habla, si no son los de lo que se comparte
        val since = when (look.span) { CompareSpan.This -> null; CompareSpan.Month -> monthText(data.month, appLocale); CompareSpan.Always -> stringResource(R.string.share_compared_always) }
        if (since != null) Text(since, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
        val shown = if (count <= MostDrawn) count else 1
        // Un cohete es alto y un tren, largo: a cada uno, el ancho que le queda bien. En más de dos filas pisarían de dónde sale la imagen
        val columns = if (!thing.isDrawn) 6 else if (shown == 1) 1 else if (thing.drawingRatio < 1f) 6 else if (shown > 4) 3 else 2
        repeat((shown + columns - 1) / columns) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12), verticalAlignment = Alignment.Bottom) {
                repeat(columns) { column ->
                    val size = if (thing.drawingRatio < 1f) Modifier.height(120.dp) else Modifier.fillMaxWidth()
                    Box(Modifier.weight(1f)) {
                        if (row * columns + column < shown) if (thing.isDrawn) VehicleDrawing(thing, drawing, size) else Icon(thing.icon, null, Modifier.size(LionSize.Medium), tint = colors.TextPrimary)
                    }
                }
            }
        }
        Text(thing.countText(count), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
    }
}

private val ComparedWidth = 216.dp

/** Los récords del día, cada uno en su píldora: es lo que más se enseña. */
@Composable
private fun Records(data: ShareData, words: ShareWords) = Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    val colors = LionTheme.colors
    val light = colors.TextPrimary.luminance() > 0.5f
    val ink = if (light) colors.Ink else colors.OnDark
    data.records.take(2).forEach { line ->
        Row(
            Modifier.widthIn(max = StoryWide).clip(LionShapes.Pill).background(colors.TextPrimary).padding(start = LionSpace.x8, end = LionSpace.x20, top = LionSpace.x8, bottom = LionSpace.x8),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
        ) {
            ExerciseMark(line.exercise.name.orEmpty(), line.exercise.work, lionColors(dark = false, LocalAppearance.current).Gold, size = LionSize.Large)
            Column(Modifier.weight(1f, fill = false)) {
                Text(stringResource(R.string.share_record_in, words.name(line)), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(words.value(line), style = Bold, color = ink, maxLines = 1)
            }
        }
    }
}

private const val RankHeat = 0.86f

/** Cada músculo del color de su rango, de frente y de espaldas. */
@Composable
private fun ColumnScope.RankedBody(board: RankBoard) {
    val colors = bodyColors()
    val tints = board.muscles.associate { it.muscle to it.score.rank.color }
    val form = LocalBodyForm.current
    Row(Modifier.height(RanksHeight).align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        listOf(BodyShapes.front(form), BodyShapes.back(form)).forEach { side ->
            Canvas(Modifier.fillMaxHeight().aspectRatio(side.whole.width / side.whole.height)) {
                drawBody(side, side.whole, colors, fibers = true, tint = { tints[it.muscle] ?: colors.worked }) { if (it.muscle in tints) RankHeat else 0f }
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
    val now = lift.told(1)
    val ink = LionTheme.colors.TextPrimary
    Column(Modifier.width(PanelWidth), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        LionSparkline(lift.points.map { it.max }, now, Modifier.fillMaxWidth().height(SparkHeight), lift.points.map { it.day.toEpochDay() }, ink)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Text(now, style = LionType.headline, color = ink)
            changeText(lift.change)?.let { LionTag(it, color = ink) }
        }
        Text(if (data.name != lift.exercise.name) lift.exercise.name.orEmpty() else stringResource(R.string.share_estimated), style = Bold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private val SparkHeight = 72.dp

@Composable
private fun Weight(data: ShareData, words: ShareWords) {
    val weight = data.weight ?: return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Text(figureWithUnit(words.kilos(weight, 1), ShareWords.KG), style = LionType.headline, color = LionTheme.colors.TextPrimary)
        data.weightChange?.takeIf { abs(it) >= 0.05 }?.let {
            LionTag("${if (it > 0) "+" else "−"}${words.kilos(abs(it), 1)} ${ShareWords.KG}", color = LionTheme.colors.AccentText)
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
