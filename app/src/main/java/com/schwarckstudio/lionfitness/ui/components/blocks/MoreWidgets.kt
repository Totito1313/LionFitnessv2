package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.Hours
import com.schwarckstudio.lionfitness.domain.logic.Moods
import com.schwarckstudio.lionfitness.domain.logic.MuscleRank
import com.schwarckstudio.lionfitness.domain.logic.RankBoard
import com.schwarckstudio.lionfitness.domain.logic.RestState
import com.schwarckstudio.lionfitness.domain.logic.RoundNumber
import com.schwarckstudio.lionfitness.domain.logic.TapeChange
import com.schwarckstudio.lionfitness.domain.logic.ThenAndNow
import com.schwarckstudio.lionfitness.domain.logic.Versus
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.PaintedBodies
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.TapedBody
import com.schwarckstudio.lionfitness.ui.components.exercises.TapedTorso
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.exerciseFigure
import com.schwarckstudio.lionfitness.ui.components.journal.MoodFace
import com.schwarckstudio.lionfitness.ui.components.journal.moodName
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.muscles.RankMedal
import com.schwarckstudio.lionfitness.ui.components.muscles.color
import com.schwarckstudio.lionfitness.ui.components.routines.daysAheadText
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.inShownLength
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.round

// Los widgets que cuentan lo que aún no se contaba en Inicio: qué cargar, contra quién se va, desde cuándo y cómo se sale.

/** El color de un ejercicio: el de lo que más trabaja. */
private val ExerciseReport.tone: Color @Composable get() = kindOf(listOf(work to 1)).color

// Los días que lleva cada músculo

@Composable
private fun sinceTone(days: Int): Color = with(LionTheme.colors) { if (days >= RestState.IDLE_FROM) WarningText else if (days >= RestState.SOME_FROM) GoldText.copy(alpha = LionVeil.Strong) else Chart }

/** El cuerpo por los días que lleva cada músculo sin trabajar. No dice si ya está recuperado: eso no se puede saber. */
@Composable
fun SinceWidget(size: BlockSize, since: Map<Muscle, Int>, onClick: () -> Unit) = Widget(size, onClick) {
    val order = remember(since) { since.entries.sortedByDescending { it.value } }
    val tones = since.mapValues { sinceTone(it.value) }
    val first = order.firstOrNull() ?: return@Widget
    val name = stringResource(R.string.block_since)
    when (size) {
        BlockSize.Small -> {
            PaintedBodies(tones, Modifier.align(Alignment.CenterEnd).offset(x = SinceOut).height(SinceBody))
            Column(Modifier.padding(Inside).fillMaxWidth(0.64f)) {
                Name(stringResource(R.string.widget_since_idle))
                Headline(first.key.label, style = LionType.tile)
                Note(pluralStringResource(R.plurals.widget_rest_days, first.value, first.value), color = if (first.value >= RestState.IDLE_FROM) LionTheme.colors.WarningText else LionTheme.colors.TextSecondary)
            }
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(horizontal = LionSpace.x14, vertical = LionSpace.x10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            PaintedBodies(tones, Modifier.fillMaxHeight())
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Name(name)
                // Lo que más lleva parado y, para comparar, lo último que se trabajó
                (order.take(2) + order.last()).distinct().forEach { (muscle, days) ->
                    Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                        Box(Modifier.size(LionSpace.x10).clip(CircleShape).background(sinceTone(days)))
                        Strong(muscle.label, Modifier.weight(1f))
                        Name(agoText(days))
                    }
                }
            }
        }
        BlockSize.Large -> Row(Modifier.fillMaxSize().padding(horizontal = LionSpace.x14, vertical = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            PaintedBodies(tones, Modifier.weight(1.15f, fill = false).fillMaxHeight())
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                Name(name)
                (order.take(4) + order.last()).distinct().forEach { (muscle, days) -> DaysLine(muscle.label, days, order.first().value, sinceTone(days)) }
            }
        }
    }
}

private val SinceBody = 108.dp
private val SinceOut = 34.dp

@Composable
private fun agoText(days: Int): String = if (days == 0) stringResource(R.string.home_today) else pluralStringResource(R.plurals.widget_rest_days, days, days)

// Los discos de lo próximo

/** Los discos de las barras de lo próximo que toca, por lado. */
@Composable
fun NextBarWidget(size: BlockSize, bar: NextBar, onClick: () -> Unit) = Widget(size, onClick) {
    val first = bar.loads.first()
    val called = shortName(first.line.name)
    val day = daysAheadText(bar.daysAhead).lowercase()
    when (size) {
        BlockSize.Small -> {
            Barbell(first.plates, Modifier.align(Alignment.BottomEnd).padding(bottom = LionSpace.x12).fillMaxWidth(0.62f).height(HalfBarTall), isHalf = true)
            Column(Modifier.fillMaxSize().padding(Inside)) {
                Name("$called, $day")
                Big(first.kilos.localWeight(1), size, unit = Units.weight)
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.widget_per_side), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
            }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Name(stringResource(R.string.widget_bar_first, day)); Text(called, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                Text(first.kilos.localWeight(1), style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1)
                Name(" ${Units.weight}")
            }
            Barbell(first.plates, Modifier.fillMaxWidth().height(WholeBar))
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Row { Name("${day.replaceFirstChar { it.uppercase() }}, ${bar.routine.name}", Modifier.weight(1f)); Note(stringResource(R.string.widget_plates_side)) }
            // Con una o dos barras hay sitio para verlas enteras
            if (bar.loads.size < 3) bar.loads.forEach { load ->
                Column(Modifier.fillMaxWidth().weight(1f).semantics(mergeDescendants = true) {}, Arrangement.SpaceEvenly) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(shortName(load.line.name), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis); Name(told(load.plates)) }
                        Text(load.kilos.localWeight(1), style = if (bar.loads.size == 1) LionType.display else LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1)
                        Name(" ${Units.weight}")
                    }
                    Barbell(load.plates, Modifier.fillMaxWidth().height(if (bar.loads.size == 1) BigBar else SecondBar))
                }
            } else bar.loads.forEach { load ->
                Row(Modifier.fillMaxWidth().weight(1f, fill = false).height(BarLine).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    ExerciseMark(load.line.name, load.line.work, bar.routine.color, size = LionSize.Medium)
                    Column(Modifier.weight(1f)) {
                        Strong(shortName(load.line.name))
                        Text(told(load.plates), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Barbell(load.plates, Modifier.width(LineBar).height(LineBarTall), isHalf = true)
                    Text(load.kilos.localWeight(1), Modifier.widthIn(min = LionSize.Small), LionTheme.colors.TextPrimary, style = LionType.title, textAlign = TextAlign.End, maxLines = 1)
                }
            }
        }
    }
}

/** «25 + 10 + 2,5». */
@Composable
private fun told(plates: List<Double>): String = if (plates.isEmpty()) stringResource(R.string.widget_bar_empty) else plates.map { it.localWeight() }.joinToString(" + ")

private val WholeBar = 56.dp
private val BigBar = 112.dp
private val SecondBar = 54.dp
private val LineBar = 92.dp
private val LineBarTall = 50.dp
private val BarLine = 66.dp

// Contra la semana pasada

/** Los kilos de esta semana contra los de la pasada. [ahead] compara con ella a estas alturas, no entera. */
@Composable
fun VersusWidget(size: BlockSize, versus: Versus, onClick: () -> Unit) = Widget(size, onClick) {
    val gap = versus.ahead.signedWeight(0)
    val tone = if (versus.ahead >= 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
    val most = maxOf(versus.total, versus.lastTotal).coerceAtLeast(1.0)
    val lanes: @Composable (Dp, Boolean) -> Unit = { height, isTold ->
        @Composable
        fun text(kilos: Double) = kilos.localWeight(0).takeIf { isTold }
        Lane((versus.total / most).toFloat(), LionTheme.colors.RoutinePush, text(versus.total), height)
        // La pasada corre hasta donde iba a estas alturas; más claro, hasta donde llegó
        Lane((versus.sameDay / most).toFloat(), LionTheme.colors.RoutineGraphite, text(versus.sameDay), height, whole = (versus.lastTotal / most).toFloat(), wholeTold = text(versus.lastTotal))
    }
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(horizontal = LionSpace.x14, vertical = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Name(stringResource(R.string.widget_versus_short))
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { Text(gap, style = LionType.tile, color = tone, maxLines = 1); Name(" ${Units.weight}") }
            lanes(LionSpace.x20, false)
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Row { Name(stringResource(R.string.widget_versus), Modifier.weight(1f)); Strong(stringResource(R.string.widget_versus_now, "$gap ${Units.weight}"), color = tone) }
            Spacer(Modifier.weight(1f))
            lanes(LaneTall, true)
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            val left = 7 - versus.now.size
            Name(stringResource(R.string.block_versus))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Text(gap, style = LionType.figure, color = tone, maxLines = 1)
                Note(if (left > 0) pluralStringResource(R.plurals.widget_versus_left, left, left, Units.weight) else Units.weight, lines = 2)
            }
            VersusChart(versus, Modifier.fillMaxWidth().weight(1f))
            Row { repeat(7) { day -> Text(weekDayLetter(day), Modifier.weight(1f), if (day == versus.now.lastIndex) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, style = LionType.control.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center) } }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Told(stringResource(R.string.widget_versus_then), versus.sameDay.weighed(0), Modifier.weight(1f))
                Told(stringResource(R.string.widget_versus_best), versus.best.weighed(0), Modifier.weight(1f))
            }
        }
    }
}

private val LaneTall = 32.dp

/** Una calle con quien la corre al final de lo que lleva. [whole], hasta dónde llegó al acabar. */
@Composable
private fun Lane(share: Float, color: Color, told: String?, height: Dp, whole: Float = 0f, wholeTold: String? = null) = Box(Modifier.fillMaxWidth().height(height).clip(LionShapes.Pill).background(LionTheme.colors.Track)) {
    val runner = remember { exerciseFigure("running") }
    val bold = LionType.control.copy(fontWeight = FontWeight.Bold)
    if (whole > share) Box(Modifier.fillMaxWidth(whole.coerceIn(0f, 1f)).fillMaxHeight().clip(LionShapes.Pill).background(color.copy(alpha = LionVeil.Half)).padding(end = LionSpace.x10), Alignment.CenterEnd) {
        if (wholeTold != null && whole - share > RoomToTell) Text(wholeTold, style = bold, color = LionTheme.colors.TextPrimary, maxLines = 1)
    }
    Row(Modifier.fillMaxWidth(share.coerceIn(LeastLane, 1f)).fillMaxHeight().clip(LionShapes.Pill).background(color).padding(horizontal = LionSpace.x6), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { if (told != null && share > 0.3f) Text(told, Modifier.padding(start = LionSpace.x4), LionTheme.colors.OnDark, style = bold, maxLines = 1) }
        if (runner != null) Icon(painterResource(runner.drawable), null, tint = LionTheme.colors.OnDark, modifier = Modifier.size(height * 0.72f))
    }
}

/** Lo justo para que se vea quien corre, y para escribir una cifra tras él. */
private const val LeastLane = 0.14f
private const val RoomToTell = 0.18f

@Composable
private fun VersusChart(versus: Versus, modifier: Modifier) {
    val colors = LionTheme.colors
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val most = maxOf(versus.total, versus.lastTotal).coerceAtLeast(1.0)
        val dot = 5.dp.toPx()
        fun point(day: Int, kilos: Double) = Offset((day + 0.5f) * size.width / 7, size.height - dot - (kilos / most).toFloat() * (size.height - dot * 2.8f))
        fun line(values: List<Double>) = Path().apply { values.forEachIndexed { day, kilos -> point(day, kilos).let { if (day == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } } }
        drawPath(line(versus.before), colors.TextTertiary, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 7.dp.toPx()))))
        drawPath(line(versus.now), colors.Chart, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        versus.now.forEachIndexed { day, kilos -> if (day < versus.now.lastIndex) drawCircle(colors.Chart, dot, point(day, kilos)) }
        point(versus.now.lastIndex, versus.total).let { drawCircle(colors.CardBackground, dot * 1.7f, it); drawCircle(colors.TextPrimary, dot * 1.2f, it) }
    }
}

// Entonces y ahora

/** Lo más que se cargaba hace tres meses y lo más que se carga ahora. */
@Composable
fun ThenWidget(size: BlockSize, lifts: List<ThenAndNow>, plates: (Double) -> List<Double>, onOpen: (exerciseId: String) -> Unit) = Widget(size, lifts.firstOrNull()?.let { { onOpen(it.exercise.exerciseId) } }) {
    val first = lifts.firstOrNull() ?: return@Widget
    val called = shortName(first.exercise.displayName())
    when (size) {
        BlockSize.Small -> {
            Barbell(plates(first.before), Modifier.align(Alignment.BottomStart).padding(start = LionSpace.x12, bottom = LionSpace.x16).width(ThenBar).height(ThenBar * 0.62f).alpha(LionVeil.Half), isHalf = true)
            Barbell(plates(first.now), Modifier.align(Alignment.BottomEnd).padding(bottom = LionSpace.x8).width(ThenBar).height(ThenBar * 0.84f), isHalf = true)
            Column(Modifier.padding(horizontal = LionSpace.x16, vertical = LionSpace.x12)) {
                Name(called)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    Text(first.before.localWeight(1), style = LionType.title, color = LionTheme.colors.TextSecondary, maxLines = 1)
                    Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextSecondary, modifier = Modifier.size(LionIcon.Small))
                    Text(first.now.localWeight(1), style = LionType.tile, color = LionTheme.colors.TextPrimary, maxLines = 1)
                }
            }
        }
        BlockSize.Wide -> {
            Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
                Row { Name(called, Modifier.weight(1f)); Strong(((first.now / first.before - 1) * 100).signedText(0).percent(), color = LionTheme.colors.PositiveText) }
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
                    listOf(first.before to R.string.widget_three_months, first.now to R.string.widget_then_now).forEach { (kilos, label) ->
                        val isNow = kilos == first.now
                        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                                Text(kilos.localWeight(1), style = LionType.tile, color = if (isNow) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, maxLines = 1)
                                Text(stringResource(label), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Barbell(plates(kilos), Modifier.fillMaxWidth().height(LaneTall + LionSpace.x6).alpha(if (isNow) 1f else LionVeil.Strong))
                        }
                    }
                }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) { Name(stringResource(R.string.block_then), Modifier.weight(1f)); Legend(stringResource(R.string.widget_three_months), LionTheme.colors.TextSecondary); Legend(stringResource(R.string.home_today), LionTheme.colors.TextPrimary) }
            lifts.forEach { ThenLine(it, Modifier.weight(1f, fill = false)) }
        }
    }
}

private val ThenBar = 78.dp

@Composable
private fun ThenLine(lift: ThenAndNow, modifier: Modifier) = Row(modifier.fillMaxWidth().height(LionSize.Tile).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    ExerciseMark(lift.exercise.displayName(), lift.exercise.work, lift.exercise.tone, size = LionSize.Medium)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Row { Strong(shortName(lift.exercise.displayName()), Modifier.weight(1f)); Note("${(lift.now - lift.before).signedWeight(1)} ${Units.weight}", color = LionTheme.colors.PositiveText) }
        val tone = lift.exercise.tone
        val track = LionTheme.colors.Track
        val card = LionTheme.colors.CardBackground
        val before = LionTheme.colors.TextSecondary
        val now = LionTheme.colors.TextPrimary
        Canvas(Modifier.fillMaxWidth().height(LionSpace.x18).clearAndSetSemantics { }.drawnOnce()) {
            val big = size.height / 2
            // Cada uno en su escala: en la de todos, un kilo más en unas elevaciones no se vería
            val least = lift.before * 0.7
            val most = lift.now * 1.02
            fun at(kilos: Double) = Offset(big + ((kilos - least) / (most - least)).toFloat().coerceIn(0f, 1f) * (size.width - big * 2), center.y)
            drawLine(track, Offset(0f, center.y), Offset(size.width, center.y), 4.dp.toPx(), StrokeCap.Round)
            drawLine(tone, at(lift.before), at(lift.now), 8.dp.toPx())
            listOf(Triple(at(lift.before), big * 0.72f, before), Triple(at(lift.now), big * 0.92f, now)).forEach { (point, radius, color) -> drawCircle(card, radius + 2.5.dp.toPx(), point); drawCircle(color, radius, point) }
        }
    }
    Text(lift.now.localWeight(1), Modifier.widthIn(min = LionSize.Small), LionTheme.colors.TextPrimary, style = LionType.number.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, maxLines = 1)
}

// El próximo número redondo

/** Cuánto falta para los 60, los 80 o los 100. La fecha es una estimación con lo que se ha subido. */
@Composable
fun RoundWidget(size: BlockSize, rounds: List<RoundNumber>, plates: (Double) -> List<Double>, onOpen: (exerciseId: String) -> Unit) = Widget(size, rounds.firstOrNull()?.let { { onOpen(it.exercise.exerciseId) } }) {
    val first = rounds.firstOrNull() ?: return@Widget
    val called = shortName(first.exercise.displayName())
    val goal = first.goal.localWeight(0)
    when (size) {
        BlockSize.Small -> {
            // Los discos de la meta: los que aún no se cargan, punteados
            val wanted = plates(first.goal)
            Barbell(wanted, Modifier.align(Alignment.BottomEnd).padding(bottom = LionSpace.x10).width(HalfBar).height(HalfBarTall + LionSpace.x8), isHalf = true, pending = if (wanted.isEmpty()) 0 else 1)
            Column(Modifier.padding(Inside).fillMaxWidth(0.72f)) { Name(called); Big(first.now.localWeight(1), size, unit = Units.weight); Note(stringResource(R.string.widget_round_missing, first.missing.localWeight(1), goal), lines = 2) }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Row { Name(stringResource(R.string.widget_round_road, called, goal), Modifier.weight(1f)); Note(stringResource(R.string.widget_round_left, first.missing.localWeight(1))) }
            RoundRoad(first, Modifier.fillMaxWidth().weight(1f))
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Name(stringResource(R.string.block_round))
            rounds.take(3).forEach { round ->
                Row(Modifier.fillMaxWidth().weight(1f, fill = false).height(RoundLine).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    LionRing((round.now / round.goal).toFloat(), size = LionSize.Tile, color = round.exercise.tone) { ExerciseMark(round.exercise.displayName(), round.exercise.work, round.exercise.tone, size = LionSize.Large) }
                    Column(Modifier.weight(1f)) {
                        Strong(shortName(round.exercise.displayName()))
                        Text(round.around?.let { stringResource(R.string.widget_round_around, monthOf(it)) } ?: stringResource(R.string.widget_round_now, round.now.weighed(1)), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 2)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.Bottom) { Text(round.goal.localWeight(0), style = LionType.section, color = LionTheme.colors.TextPrimary, maxLines = 1); Name(" ${Units.weight}") }
                        Text(stringResource(R.string.widget_round_left, round.missing.localWeight(1)), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
                    }
                }
            }
        }
    }
}

private val RoundLine = 70.dp

/** «marzo», y con el año si no es este. */
@Composable
private fun monthOf(day: LocalDate): String = day.text(if (day.year == LocalDate.now().year) "LLLL" else "LLLLyyyy", appLocale)

/** El camino hasta la meta, con lo que ya se pasó y quien lo sube. */
@Composable
private fun RoundRoad(round: RoundNumber, modifier: Modifier) = BoxWithConstraints(modifier) {
    val marks = round.passed + round.goal
    val step = marks.last() - (marks.getOrNull(marks.lastIndex - 1) ?: 0.0)
    val from = marks.first() - step * 0.4
    val to = marks.last() + step * 0.3
    fun at(kilos: Double): Dp = maxWidth * ((kilos - from) / (to - from)).toFloat().coerceIn(0f, 1f)
    val road = maxHeight - RoadBottom
    Box(Modifier.offset(y = road - RoadThick / 2).fillMaxWidth().height(RoadThick).clip(LionShapes.Pill).background(LionTheme.colors.Track))
    Box(Modifier.offset(y = road - RoadThick / 2).width(at(round.now)).height(RoadThick).clip(LionShapes.Pill).background(LionTheme.colors.Chart))
    marks.forEach { mark ->
        val isPassed = mark <= round.now
        Box(Modifier.offset(at(mark) - RoadMark / 2, road - RoadMark / 2).size(RoadMark).clip(CircleShape).background(if (isPassed) LionTheme.colors.Chart else LionTheme.colors.CardBackground).then(if (isPassed) Modifier else Modifier.dashed()), Alignment.Center) {
            if (isPassed) Icon(UiIcons.Check, null, tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Tiny))
        }
        Text(mark.localText(0), Modifier.offset(at(mark) - RoadLabel / 2, road + RoadMark / 2).width(RoadLabel), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, maxLines = 1)
    }
    ExerciseMark(round.exercise.displayName(), round.exercise.work, round.exercise.tone, Modifier.offset((at(round.now) - RoadFigure / 2).coerceAtMost(maxWidth - RoadFigure), road - RoadMark / 2 - RoadFigure - LionSpace.x2), RoadFigure)
}

private val RoadBottom = 30.dp
private val RoadThick = 10.dp
private val RoadMark = 24.dp
private val RoadLabel = 60.dp
private val RoadFigure = 34.dp

// A qué hora

/** A qué hora se suele empezar y a cuál se rinde más. Grande, cada día con sus horas. */
@Composable
fun HourWidget(size: BlockSize, hours: Hours, onClick: () -> Unit) = Widget(size, onClick) {
    val locale = appLocale
    val time = remember(hours, locale) { LocalTime.of(hours.usual / 60, hours.usual % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)) }
    // En inglés, «6:30 PM» no cabe al lado de la esfera: la mitad del día va debajo
    val (clock, half) = remember(time) { time.split(Regex("[\\s\\u00A0\\u202F]+"), 2).let { it.first() to it.getOrNull(1) } }
    val better = hours.better?.let { stringResource(if (it.isLate) R.string.widget_hour_late else R.string.widget_hour_early, it.percent) }
    when (size) {
        BlockSize.Small -> {
            HourDial(hours.starts, hours.usual, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x8).size(SmallDial))
            Column(Modifier.fillMaxHeight().padding(Inside).fillMaxWidth(0.46f)) { Name(stringResource(R.string.block_hour)); Spacer(Modifier.weight(0.6f)); Headline(clock, style = LionType.tile); if (half != null) Note(half); Spacer(Modifier.weight(1f)) }
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            HourDial(hours.starts, hours.usual, Modifier.size(SmallDial + LionSpace.x12))
            Column(Modifier.weight(1f)) { Name(stringResource(R.string.widget_hour_usual)); Headline(stringResource(R.string.widget_hour_at, time), style = LionType.tile); Note(better ?: stringResource(R.string.widget_hour_months), lines = 2) }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Row {
                Column(Modifier.weight(1f)) { Name(stringResource(R.string.widget_hour_usual)); Text(time, style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1) }
                Text(better ?: stringResource(R.string.widget_hour_months), Modifier.width(HourNote), LionTheme.colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, maxLines = 3)
            }
            HourGrid(hours, Modifier.weight(1f))
        }
    }
}

private val SmallDial = 92.dp
private val HourNote = 150.dp

/** Un punto por cada hora de cada día: más grande y encendido cuanto más se empieza en ella. */
@Composable
private fun HourGrid(hours: Hours, modifier: Modifier) {
    val used = hours.starts.keys.map { it.second }
    // De la primera a la última, y al menos ocho: si no, unos puntos sueltos no serían un horario
    val first = (used.min() - 1).coerceAtLeast(0).coerceAtMost(24 - HoursShown)
    val last = (used.max() + 1).coerceAtMost(23).coerceAtLeast(first + HoursShown - 1)
    val columns = (first..last).toList()
    val most = hours.starts.values.max()
    val warm = LionTheme.colors.ChartSecond
    val rest = LionTheme.colors.Track
    Column(modifier.clearAndSetSemantics { }) {
        repeat(7) { day ->
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text(weekDayLetter(day), Modifier.width(LionSpace.x20), LionTheme.colors.TextPrimary, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                Canvas(Modifier.weight(1f).fillMaxHeight()) {
                    val step = size.width / columns.size
                    columns.forEachIndexed { index, hour ->
                        val times = hours.starts[day to hour] ?: 0
                        val room = minOf(step, size.height) / 2
                        drawCircle(if (times > 0) warm.copy(alpha = 0.5f + 0.5f * times / most) else rest, if (times > 0) room * (0.5f + 0.42f * times / most) else 2.dp.toPx(), Offset((index + 0.5f) * step, center.y))
                    }
                }
            }
        }
        Row {
            Spacer(Modifier.width(LionSpace.x20))
            val every = if (columns.size > 12) 3 else if (columns.size > 8) 2 else 1
            columns.forEachIndexed { index, hour -> Text(if (index % every == 0) "$hour" else "", Modifier.weight(1f), if (hour == hours.usual / 60) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, style = LionType.label, textAlign = TextAlign.Center, softWrap = false, maxLines = 1) }
        }
    }
}

private const val HoursShown = 8

// El programa

/** Por qué semana va el programa en marcha, lo hecho y lo que queda. */
@Composable
fun ProgramWidget(size: BlockSize, program: ProgramItem, onClick: () -> Unit) = Widget(size, onClick) {
    val now = program.currentWeek
    val left = program.weeks.drop(now - 1).sumOf { it.week.left }
    val lasts = pluralStringResource(R.plurals.widget_program_left, left, left)
    val ends = program.endsOn?.let { stringResource(R.string.widget_program_ends, it.text("dMMM", appLocale)) }
    // Un programa largo no cabe entero: se enseñan las semanas de alrededor
    fun around(count: Int) = (now - 1 - count / 2).coerceIn(0, (program.weeks.size - count).coerceAtLeast(0)).let { program.weeks.subList(it, minOf(it + count, program.weeks.size)) }
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(program.name)
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Column(Modifier.weight(1f).fillMaxHeight()) { Headline(stringResource(R.string.log_of, now, program.weeks.size), style = LionType.tile); Spacer(Modifier.weight(1f)); Note(lasts, lines = 2) }
                Row(Modifier.padding(top = LionSpace.x6), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { around(4).forEach { week -> ProgramColumn(week.week.days.filterNotNull(), week.number, now, week.week.done.count { it }) } }
            }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row { Strong(program.name, Modifier.weight(1f)); Name(ends ?: lasts) }
            Row(Modifier.fillMaxWidth().height(LionSize.Thumb), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                around(4).forEach { week ->
                    Row(Modifier.weight(1f).fillMaxHeight().clip(LionShapes.Pill).background(if (week.number == now) LionTheme.colors.RoutinePull.copy(alpha = LionVeil.Medium) else LionTheme.colors.Cell).padding(horizontal = LionSpace.x8), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                        week.week.days.forEachIndexed { day, routine -> if (routine != null) (week.week.done[day]).let { isDone -> Box(Modifier.width(LionSpace.x8).height(if (isDone) LionSpace.x24 else LionSpace.x8).clip(LionShapes.Pill).background(if (isDone) routine.color else LionTheme.colors.TextTertiary)) } }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                around(4).forEach { week -> Text(if (week.number == now) stringResource(R.string.widget_program_here) else stringResource(R.string.widget_program_week, week.number), Modifier.weight(1f), if (week.number == now) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, style = LionType.caption.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, maxLines = 1) }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(program.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(listOfNotNull(stringResource(R.string.widget_program_of, now, program.weeks.size), ends).joinToString(", "), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1) }
                LionTag(lasts, color = LionTheme.colors.PurpleText)
            }
            around(4).forEach { week ->
                Row(
                    Modifier.fillMaxWidth().weight(1f, fill = false).clip(LionShapes.Pill).background(if (week.number == now) LionTheme.colors.RoutinePull.copy(alpha = LionVeil.Medium) else Color.Transparent).padding(horizontal = LionSpace.x10, vertical = LionSpace.x4),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
                ) {
                    Text(stringResource(R.string.widget_program_week, week.number), Modifier.weight(1f), if (week.number <= now) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    week.week.days.forEachIndexed { day, routine -> if (routine != null) RoutineMedal(routine, size = LionSize.Small, resting = !week.week.done[day]) }
                }
            }
        }
    }
}

private val ProgramWide = 13.dp

@Composable
private fun ProgramColumn(days: List<RoutineLook>, number: Int, now: Int, done: Int) = Column(
    Modifier.width(ProgramWide + LionSpace.x4).fillMaxHeight().clip(LionShapes.Pill).background(if (number == now) LionTheme.colors.RoutinePull.copy(alpha = LionVeil.Medium) else LionTheme.colors.Cell).padding(LionSpace.x2), Arrangement.spacedBy(LionSpace.x2)
) {
    days.indices.forEach { Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(LionSpace.x6)).background(if (it < done) LionTheme.colors.RoutinePull else LionTheme.colors.Track)) }
}

// Las medidas

/** Lo medido con cinta y cuánto ha cambiado, sobre el cuerpo. */
@Composable
fun TapeWidget(size: BlockSize, tape: List<TapeChange>, onClick: () -> Unit) = Widget(size, onClick) {
    val first = tape.firstOrNull() ?: return@Widget
    val locale = appLocale
    val since = stringResource(R.string.widget_tape_since, first.since.text("LLLL", locale))
    @Composable
    fun tone(one: TapeChange) = if (one.isGood) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
    when (size) {
        BlockSize.Small -> {
            TapedTorso(listOf(first.metric), Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.56f).offset(x = LionSpace.x12))
            Column(Modifier.padding(Inside).fillMaxWidth(0.6f)) {
                Name(first.metric.label())
                Big(first.now.inShownLength().localText(1), size, unit = Units.length)
                Note(first.change.inShownLength().signedText(1), color = tone(first))
                Text(since, Modifier.fillMaxWidth(0.8f), LionTheme.colors.TextSecondary, style = LionType.caption, maxLines = 2)
            }
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize()) {
            TapedTorso(tape.take(3).map { it.metric }, Modifier.fillMaxHeight().width(TorsoWide))
            Column(Modifier.weight(1f).fillMaxHeight().padding(LionSpace.x14), verticalArrangement = Arrangement.SpaceBetween) {
                Name(since.replaceFirstChar { it.uppercase() })
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    tape.take(3).forEach { one ->
                        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                            Name(one.metric.label())
                            Headline(one.now.inShownLength().localText(1), style = LionType.section)
                            Note(one.change.inShownLength().signedText(1), color = tone(one))
                        }
                    }
                }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(horizontal = LionSpace.x14, vertical = LionSpace.x12)) {
            Name(stringResource(R.string.widget_tape_all, since))
            TapedBody(tape.take(TapesShown).map { it.metric }.sortedBy(BodyMetric.PERIMETERS::indexOf), tape.map { it.metric }.toSet(), Modifier.fillMaxWidth().weight(1f), least = TapedTall) { metric, isLeft ->
                val one = tape.first { it.metric == metric }
                Column(Modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = if (isLeft) Alignment.End else Alignment.Start) {
                    Text(metric.label(), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Text(one.now.inShownLength().localText(1), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1); Text(one.change.inShownLength().signedText(1), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = tone(one), maxLines = 1) }
                }
            }
        }
    }
}

private val TorsoWide = 120.dp
private val TapedTall = 218.dp
private const val TapesShown = 6

// Los rangos

/** Lo fuerte que es cada músculo para lo que se pesa. */
@Composable
fun RanksWidget(size: BlockSize, board: RankBoard, onClick: () -> Unit) = Widget(size, onClick) {
    val best = board.muscles.firstOrNull() ?: return@Widget
    when (size) {
        BlockSize.Small -> {
            RankMedal(best.score.rank, Modifier.align(Alignment.BottomEnd).padding(LionSpace.x10), RankSize, null)
            Column(Modifier.fillMaxSize().padding(Inside)) {
                Name(best.muscle.label)
                Headline(best.score.rank.label, Modifier.fillMaxWidth(0.72f), style = LionType.section)
                Spacer(Modifier.weight(1f))
                best.score.rank.next?.let { Note(stringResource(R.string.widget_rank_next, it.label, (best.score.progress * 100).toInt()), Modifier.fillMaxWidth(0.52f), lines = 2) }
            }
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(horizontal = LionSpace.x10, vertical = LionSpace.x12)) {
            board.muscles.take(RanksInRow).forEach { one ->
                Column(Modifier.weight(1f).fillMaxHeight().semantics(mergeDescendants = true) {}, Arrangement.SpaceEvenly, Alignment.CenterHorizontally) {
                    RankMedal(one.score.rank, size = LionSize.Tile, description = null)
                    Text(one.muscle.label, style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(one.score.rank.label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1)
                }
            }
        }
        BlockSize.Large -> Row(Modifier.fillMaxSize().padding(horizontal = LionSpace.x14, vertical = LionSpace.x14), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            PaintedBodies(board.muscles.associate { it.muscle to it.score.rank.color }, Modifier.weight(1.1f, fill = false).fillMaxHeight())
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                Name(stringResource(R.string.widget_rank_title))
                board.muscles.take(RanksInColumn).forEach { RankLine(it) }
            }
        }
    }
}

private val RankSize = 70.dp
private const val RanksInRow = 5
private const val RanksInColumn = 5

@Composable
private fun RankLine(one: MuscleRank) = Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    RankMedal(one.score.rank, size = LionSize.Dot + LionSpace.x4, description = null)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Row { Text(one.muscle.label, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis); Text(one.score.rank.label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1) }
        LionProgressBar(one.score.progress, color = one.score.rank.color)
    }
}

// Cómo se sale

/** Lo que se apuntó en el Diario al terminar: cómo se salió de cada entreno y de cuáles se sale mejor. */
@Composable
fun MoodWidget(size: BlockSize, moods: Moods, onClick: () -> Unit) = Widget(size, onClick) {
    val last = moods.last.lastOrNull() ?: return@Widget
    val best = moods.byRoutine.takeIf { it.size > 1 }?.first()?.look?.name
    when (size) {
        BlockSize.Small -> {
            MoodFace(last.level, Modifier.align(Alignment.BottomEnd).padding(LionSpace.x14), FaceSize)
            Column(Modifier.fillMaxSize().padding(Inside)) {
                Name(stringResource(R.string.widget_mood_after))
                Text(stringResource(moodName(last.level)), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1)
                Spacer(Modifier.weight(1f))
                Text(last.look.name, Modifier.fillMaxWidth(0.55f), LionTheme.colors.TextSecondary, style = LionType.secondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { Name(stringResource(R.string.block_mood), Modifier.weight(1f)); if (best != null) Note(stringResource(R.string.widget_mood_best, best)) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                moods.last.forEach { one ->
                    val told = stringResource(moodName(one.level))
                    Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = "${one.look.name}, $told" }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                        MoodFace(one.level, size = LionSize.Small)
                        Box(Modifier.width(LionSpace.x24).height(LionSpace.x8).clip(LionShapes.Pill).background(one.look.color))
                    }
                }
                repeat((FacesShown - moods.last.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Name(stringResource(if (moods.byRoutine.isEmpty()) R.string.block_mood else R.string.widget_mood_each))
            val shown = moods.byRoutine.map { it.look to it.average }.ifEmpty { moods.last.takeLast(4).reversed().map { it.look to it.level.toDouble() } }
            shown.forEach { (look, level) ->
                Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    RoutineMedal(look, size = LionSize.Small)
                    Strong(look.name, Modifier.width(MoodName))
                    BoxWithConstraints(Modifier.weight(1f).height(LionSize.Dot), Alignment.CenterStart) {
                        Box(Modifier.fillMaxWidth().height(LionSpace.x6).clip(LionShapes.Pill).background(LionTheme.colors.Track))
                        MoodFace(round(level).toInt().coerceIn(1, 5), Modifier.offset(x = (maxWidth - LionSize.Dot) * ((level - 1) / 4).toFloat().coerceIn(0f, 1f)), LionSize.Dot)
                    }
                }
            }
            moods.note?.let { note ->
                Row(Modifier.fillMaxWidth().clip(LionShapes.Pill).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x14, vertical = LionSpace.x8), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Text("«${note.lineSequence().first()}»", Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    moods.noteDay?.let { Text(it.text("dMMM", appLocale), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1) }
                }
            }
        }
    }
}

private val FaceSize = 58.dp
private const val FacesShown = 8
private val MoodName = 92.dp
