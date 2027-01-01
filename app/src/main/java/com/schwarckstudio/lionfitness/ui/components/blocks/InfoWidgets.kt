package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.logic.Balance
import com.schwarckstudio.lionfitness.domain.logic.BalancePair
import com.schwarckstudio.lionfitness.domain.logic.BlockLook
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.EffortWeek
import com.schwarckstudio.lionfitness.domain.logic.Insights
import com.schwarckstudio.lionfitness.domain.logic.MonthTotals
import com.schwarckstudio.lionfitness.domain.logic.NearRecord
import com.schwarckstudio.lionfitness.domain.logic.RestState
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.Stretch
import com.schwarckstudio.lionfitness.domain.logic.WorkoutFacts
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.logic.zones
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.MuscleCloseUp
import com.schwarckstudio.lionfitness.ui.components.exercises.PaintedBodies
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.ui.theme.markOf
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate

// Los widgets que salen de lo que los entrenos ya decían y no se contaba en ningún sitio. En los pequeños, el dibujo es el dato: un título con
// su número y unas rayas se parecen todos. [BlockLook] dice de qué manera se ve cada uno.

// La racha

/** Las semanas seguidas: cada una, un disco más en la barra. Grande, frente a la racha de antes y con medio año debajo. */
@Composable
fun RunWidget(size: BlockSize, look: BlockLook?, insights: Insights, facts: WorkoutFacts, onClick: () -> Unit) = Widget(size, onClick) {
    val name = stringResource(R.string.block_streak)
    val told = pluralStringResource(R.plurals.widget_weeks_in_a_row, insights.streak)
    val count = insights.streak.toString()
    val isPending = insights.weeks.lastOrNull() != true
    val isBest = insights.streak >= insights.bestStreak && insights.streak > 0
    when (size) {
        BlockSize.Small -> when (look) {
            BlockLook.Flame, BlockLook.Ring -> {
                val shape = Modifier.align(Alignment.CenterEnd).offset(x = -LionSpace.x4)
                Column(Modifier.fillMaxHeight().padding(Inside).width(RunText), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) { Name(name); Note(told, lines = 2) }
                if (look == BlockLook.Flame) FlameShape(if (insights.streak > 0) LionTheme.colors.RoutineLegs else LionTheme.colors.Track, shape.size(RunFlame)) {
                    Text(count, Modifier.padding(top = LionSpace.x32), if (insights.streak > 0) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary, style = LionType.figure, maxLines = 1)
                } else StreakRing(insights.streak, shape.padding(end = LionSpace.x4).size(RunRing)) { Text(count, style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1) }
            }
            else -> Column(Modifier.fillMaxSize().padding(Inside)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { Text(count, style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1); Note(told, lines = 2) }
                Spacer(Modifier.weight(1f))
                StreakBar(insights.streak, isPending, Modifier.fillMaxWidth().height(RunBar))
            }
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Column { Name(name); Big(count, size); Note(told) }
            StreakBar(insights.streak, isPending, Modifier.weight(1f).height(RunBarWide))
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                Text(count, style = LionType.hero, color = LionTheme.colors.TextPrimary, maxLines = 1)
                Note(told, Modifier.weight(1f), lines = 2)
                Column(horizontalAlignment = Alignment.End) {
                    if (isBest) Note(stringResource(R.string.widget_run_best_now), color = LionTheme.colors.PositiveText)
                    val other = if (isBest) facts.streakBefore else insights.bestStreak
                    if (other > 0) Text(pluralStringResource(if (isBest) R.plurals.widget_run_before else R.plurals.widget_run_best, other, other), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1)
                }
            }
            StreakBar(insights.streak, isPending, Modifier.fillMaxWidth().height(RunBarLarge))
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Name(stringResource(R.string.widget_run_half_year))
                WeekDots(facts.halfYear, insights.streak)
            }
        }
    }
}

private val RunText = 84.dp
private val RunFlame = 112.dp
private val RunRing = 92.dp
private val RunBar = 48.dp
private val RunBarWide = 80.dp
private val RunBarLarge = 86.dp

/** Medio año en columnas, una por semana, con un punto por entreno. Las de la racha de ahora, encendidas. */
@Composable
private fun WeekDots(weeks: List<Int>, streak: Int) {
    val colors = LionTheme.colors
    val most = (weeks.maxOrNull() ?: 0).coerceIn(LeastDots, MostDots)
    val description = stringResource(R.string.widget_run_strip, weeks.count { it > 0 }, weeks.size)
    // La de ahora puede no contar todavía
    val from = weeks.size - streak - if (weeks.lastOrNull() == 0) 1 else 0
    Row(Modifier.fillMaxWidth().semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(DotGap)) {
        weeks.forEachIndexed { index, count ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DotGap)) {
                repeat(most) { row -> Box(Modifier.fillMaxWidth().height(DotsHeight / most - DotGap).clip(RoundedCornerShape(DotGap)).background(if (most - row > count) colors.Track else if (index >= from) colors.PositiveText else colors.PositiveText.copy(alpha = LionVeil.Half))) }
            }
        }
    }
}

private const val LeastDots = 3
private const val MostDots = 7
private val DotsHeight = 58.dp
private val DotGap = 3.dp

// El tiempo

/** «1:43», para el centro de una rueda. */
private fun clockOf(minutes: Int): String = "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"

/** Lo que se ha entrenado esta semana, cada entreno de su color. [planned]: lo que aún toca esta semana. */
@Composable
fun TimeWidget(size: BlockSize, look: BlockLook?, facts: WorkoutFacts, longest: Int, planned: List<RoutineLook> = emptyList(), onClick: () -> Unit) = Widget(size, onClick) {
    val week = facts.timeWeeks.lastOrNull()?.second.orEmpty()
    val minutes = week.sumOf { it.minutes }
    val shown = durationText(minutes * 60L)
    val usual = durationText(facts.usualWeek * 60L)
    val slices = week.map { Slice(it.minutes.toFloat(), it.look.color) }
    val clock: @Composable BoxScope.() -> Unit = { Text(clockOf(minutes), style = LionType.section, color = LionTheme.colors.TextPrimary, maxLines = 1) }
    when (size) {
        BlockSize.Small -> if (look == BlockLook.Each) Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Column { if (week.size < 2) Name(stringResource(R.string.widget_time)); Text(shown, style = LionType.tile, color = LionTheme.colors.TextPrimary, maxLines = 1) }
            val most = week.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
            week.takeLast(2).forEach { one ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    RoutineMedal(one.look, size = LionSize.Dot)
                    Row(Modifier.weight(1f)) { Box(Modifier.fillMaxWidth(one.minutes / most.toFloat()).height(LionSpace.x14).clip(LionShapes.Pill).background(one.look.color)) }
                    Note("${one.minutes}")
                }
            }
        } else {
            Wheel(slices, facts.usualWeek.toFloat(), Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x10).size(TimeWheel).semantics { contentDescription = shown }, clock)
            Column(Modifier.fillMaxHeight().padding(Inside).width(TimeText)) {
                Name(stringResource(R.string.report_time))
                Spacer(Modifier.weight(1f))
                if (facts.usualWeek > 0) {
                    Note(stringResource(R.string.widget_of, clockOf(facts.usualWeek)))
                    Text(stringResource(R.string.widget_usual), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 2)
                }
            }
        }
        BlockSize.Wide -> if (look == BlockLook.WheelAndList) Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Wheel(slices, facts.usualWeek.toFloat(), Modifier.size(TimeWheel + LionSpace.x10), clock)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                week.takeLast(2).forEach { one -> StretchLine(one) }
                if (week.isEmpty()) Name(stringResource(R.string.widget_time))
                val left = facts.usualWeek - minutes
                if (facts.usualWeek > 0) Text(if (left > 0) stringResource(R.string.widget_time_left, durationText(left * 60L)) else stringResource(R.string.widget_time_passed), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 2)
            }
        } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Text(shown, style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1)
                Note(stringResource(R.string.widget_this_week), Modifier.weight(1f))
                if (facts.usualWeek > 0) Name(stringResource(R.string.widget_usual_is, usual))
            }
            TimeRibbon(week, planned)
        }
        BlockSize.Large -> if (look == BlockLook.PerRoutine && facts.paces.isNotEmpty()) Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = if (facts.paces.size > 2) Arrangement.SpaceBetween else Arrangement.spacedBy(LionSpace.x18)) {
            Row { Name(stringResource(R.string.widget_lasts), Modifier.weight(1f)); Note(stringResource(R.string.widget_time_week, shown)) }
            val most = facts.paces.maxOf { it.minutes }.coerceAtLeast(1)
            facts.paces.forEach { pace ->
                Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    RoutineMedal(pace.look, size = LionSize.Medium)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Row { Strong(pace.look.name, Modifier.weight(1f)); Strong("${pace.minutes} min") }
                        LionProgressBar(pace.minutes / most.toFloat(), color = pace.look.color, height = LionSpace.x10)
                    }
                    Text(stringResource(R.string.widget_per_set, clockOf(pace.secondsPerSet)), Modifier.width(PerSet), LionTheme.colors.TextSecondary, style = LionType.caption, textAlign = TextAlign.End, maxLines = 1)
                }
            }
        } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Row {
                Column(Modifier.weight(1f)) { Name(stringResource(R.string.widget_time)); Text(shown, style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1) }
                if (facts.usualWeek > 0) Column(horizontalAlignment = Alignment.End) { Text(stringResource(R.string.widget_usual), style = LionType.caption, color = LionTheme.colors.TextSecondary); Strong(usual) }
            }
            TimeTowers(facts.timeWeeks, Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Told(stringResource(R.string.widget_per_workout), durationText(facts.paceEach * 60L), Modifier.weight(1f))
                Told(stringResource(R.string.widget_each_set), "${clockOf(facts.secondsPerSet)} min", Modifier.weight(1f))
                Told(stringResource(R.string.widget_time_longest), durationText(longest * 60L), Modifier.weight(1f))
            }
        }
    }
}

/** Lo que dura de media un entreno de los de ahora. */
private val WorkoutFacts.paceEach: Int get() = timeWeeks.flatMap { it.second }.takeIf { it.isNotEmpty() }?.let { all -> all.sumOf { it.minutes } / all.size } ?: 0

private val TimeWheel = 90.dp
private val TimeText = 76.dp
private val PerSet = 82.dp

@Composable
internal fun Strong(text: String, modifier: Modifier = Modifier, color: Color = LionTheme.colors.TextPrimary) = Text(text, modifier, color, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun StretchLine(one: Stretch) = Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    RoutineMedal(one.look, size = LionSize.Dot + LionSpace.x4)
    Strong(one.look.name, Modifier.weight(1f))
    Strong("${one.minutes} min")
}

/** La semana en una cinta: lo hecho, de su color y tan largo como duró; lo que falta, punteado. */
@Composable
private fun TimeRibbon(week: List<Stretch>, planned: List<RoutineLook>) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val known = week.map { it.minutes }.filter { it > 0 }.takeIf { it.isNotEmpty() }?.average() ?: 45.0
    val next = planned.map { it to (it.minutes.takeIf { min -> min > 0 } ?: known.toInt()) }
    val total = (week.sumOf { it.minutes } + next.sumOf { it.second }).coerceAtLeast(1)
    val room = maxWidth
    if (week.isEmpty() && next.isEmpty()) Box(Modifier.fillMaxWidth().height(LionSize.Large).clip(LionShapes.Pill).background(LionTheme.colors.Track))
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        week.forEach { one ->
            Row(
                Modifier.weight(one.minutes.coerceAtLeast(MinRibbon).toFloat()).height(LionSize.Large).clip(LionShapes.Pill).background(one.look.color).padding(LionSpace.x4).semantics(mergeDescendants = true) { contentDescription = "${one.look.name}, ${one.minutes} min" },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
            ) {
                RoutineMedal(one.look, size = LionSize.Small)
                // En una semana cargada no cabe la cifra en todas: antes que cortarla, no se pone
                if (room * (one.minutes / total.toFloat()) > RibbonText) Text("${one.minutes}′", style = LionType.stat, color = LionTheme.colors.OnDark, maxLines = 1)
            }
        }
        next.forEach { (look, minutes) ->
            Box(Modifier.weight(minutes.coerceAtLeast(MinRibbon).toFloat()).height(LionSize.Large).dashed(), Alignment.Center) { RoutineMedal(look, size = LionSize.Dot, resting = true) }
        }
    }
}

private const val MinRibbon = 24
private val RibbonText = 78.dp

/** Cada semana, sus entrenos uno sobre otro. */
@Composable
private fun TimeTowers(weeks: List<Pair<LocalDate, List<Stretch>>>, modifier: Modifier) {
    val most = weeks.maxOfOrNull { (_, all) -> all.sumOf { it.minutes } }?.coerceAtLeast(1) ?: 1
    Row(modifier.fillMaxWidth().clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        weeks.forEachIndexed { index, (monday, all) ->
            val isNow = index == weeks.lastIndex
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(LionSpace.x2), horizontalAlignment = Alignment.CenterHorizontally) {
                val left = most - all.sumOf { it.minutes }
                if (left > 0) Spacer(Modifier.weight(left.toFloat()))
                all.reversed().forEach { one -> Box(Modifier.fillMaxWidth().weight(one.minutes.coerceAtLeast(1).toFloat()).clip(RoundedCornerShape(LionSpace.x6)).background(one.look.color.copy(alpha = if (isNow) 1f else LionVeil.Strong))) }
                Text(monday.dayOfMonth.toString(), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (isNow) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, maxLines = 1)
            }
        }
    }
}

// A un paso de récord

/** Los récords que la última vez se quedaron a una, dos o tres repeticiones: las hechas y las que faltan, una a una. */
@Composable
fun NearWidget(size: BlockSize, look: BlockLook?, near: List<NearRecord>, plates: (Double) -> List<Double>, onOpen: (exerciseId: String) -> Unit) = Widget(size, near.firstOrNull()?.let { { onOpen(it.exercise.exerciseId) } }) {
    val name = stringResource(R.string.widget_near)
    val first = near.firstOrNull()
    if (first == null) return@Widget Column(Modifier.padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Name(name); Note(stringResource(R.string.widget_near_none), color = LionTheme.colors.TextSecondary, lines = 4) }
    if (size != BlockSize.Small) return@Widget Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        if (size == BlockSize.Large) Row { Name(name, Modifier.weight(1f)); Name(stringResource(R.string.widget_near_left)) }
        near.take(if (size == BlockSize.Large) 4 else 2).forEach { NearLine(it) }
        // Con uno solo, el resto de la tarjeta dice qué hacer con él
        if (size == BlockSize.Large && near.size < 3) Note(stringResource(R.string.widget_near_how), color = LionTheme.colors.TextSecondary, lines = 3)
    }
    val called = shortName(first.exercise.displayName())
    when (look) {
        BlockLook.Stairs -> {
            Stairs(first.exercise.displayName(), first.missing, Modifier.fillMaxSize().padding(horizontal = LionSpace.x14))
            Column(Modifier.padding(Inside).fillMaxWidth(0.62f)) { Name(stringResource(R.string.widget_near_short)); Note(called, lines = 1); if (first.weight > 0) Note(first.weight.weighed(), color = LionTheme.colors.GoldText) }
        }
        BlockLook.Loaded -> {
            if (first.weight > 0) Barbell(plates(first.weight), Modifier.align(Alignment.BottomEnd).padding(bottom = LionSpace.x12).width(HalfBar).height(HalfBarTall), isHalf = true)
            Column(Modifier.padding(Inside)) {
                Name(called)
                if (first.weight > 0) Big(first.weight.localWeight(1), size, unit = Units.weight)
                Note(stringResource(R.string.widget_near_of, first.needed - first.missing, first.needed), Modifier.padding(top = LionSpace.x2), LionTheme.colors.GoldText)
            }
        }
        else -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                ExerciseMark(first.exercise.displayName(), first.exercise.work, LionTheme.colors.RoutineOchre, size = LionSize.Medium)
                Column { Strong(called); if (first.weight > 0) Name(first.weight.weighed()) }
            }
            Spacer(Modifier.weight(1f))
            RepDots(first.needed - first.missing, first.missing)
            Note(pluralStringResource(R.plurals.widget_near_and, first.missing, first.missing), Modifier.padding(top = LionSpace.x6), LionTheme.colors.GoldText)
        }
    }
}

internal val HalfBar = 88.dp
internal val HalfBarTall = 68.dp

@Composable
private fun NearLine(one: NearRecord) = Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    ExerciseMark(one.exercise.displayName(), one.exercise.work, LionTheme.colors.RoutineOchre, size = LionSize.Medium)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row { Strong(shortName(one.exercise.displayName()), Modifier.weight(1f)); if (one.weight > 0) Name(one.weight.weighed()) }
        RepDots(one.needed - one.missing, one.missing, height = 9.dp)
    }
    val told = pluralStringResource(R.plurals.widget_near_bare, one.missing, one.missing)
    Text("+${one.missing}", Modifier.semantics { contentDescription = told }, LionTheme.colors.GoldText, style = LionType.number.copy(fontWeight = FontWeight.Bold), maxLines = 1)
}

// Lo que descansa

/** Los músculos que más días llevan sin trabajarse. No dice que haya que trabajarlos ya: solo cuánto hace. */
@Composable
fun RestWidget(size: BlockSize, resting: List<Pair<Muscle, Int>>, onClick: () -> Unit) = Widget(size, onClick) {
    val name = stringResource(R.string.widget_rest)
    val first = resting.firstOrNull()
    if (first == null) Column(Modifier.padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Name(name); Note(stringResource(R.string.widget_rest_none), color = LionTheme.colors.TextSecondary, lines = 3) }
    else when (size) {
        BlockSize.Small -> {
            Box(Modifier.align(Alignment.BottomEnd).padding(LionSpace.x10).size(LionSize.Tile).clip(CircleShape).background(LionTheme.colors.Cell)) { MuscleCloseUp(setOf(first.first), Modifier.fillMaxSize()) }
            Column(Modifier.padding(Inside)) { Name(name); Big(first.second.toString(), size, unit = pluralStringResource(R.plurals.days_unit, first.second)); Note(first.first.label, Modifier.fillMaxWidth(0.55f), LionTheme.colors.TextSecondary, lines = 2) }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Name(name)
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                resting.take(4).forEach { (muscle, days) ->
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                        Box(Modifier.size(LionSize.Thumb).clip(CircleShape).background(LionTheme.colors.Cell)) { MuscleCloseUp(setOf(muscle), Modifier.fillMaxSize()) }
                        Text(muscle.label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(pluralStringResource(R.plurals.widget_rest_days, days, days), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
                    }
                }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Name(name)
            val most = first.second.coerceAtLeast(1)
            resting.take(5).forEach { (muscle, days) -> DaysLine(muscle.label, days, most, if (days >= RestState.IDLE_FROM) LionTheme.colors.WarningText else LionTheme.colors.Chart) }
        }
    }
}

/** Un músculo o una zona y los días que lleva. */
@Composable
internal fun DaysLine(label: String, days: Int, most: Int, color: Color) = Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
    Row {
        Strong(label, Modifier.weight(1f))
        Text(pluralStringResource(R.plurals.widget_rest_days, days, days), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1)
    }
    LionProgressBar((days / most.coerceAtLeast(1).toFloat()).coerceIn(0.04f, 1f), color = color)
}

// El mes

/** Este mes hasta hoy frente al pasado hasta el mismo día, y los dos sumándose a la vez. */
@Composable
fun MonthWidget(size: BlockSize, look: BlockLook?, insights: Insights, facts: WorkoutFacts, onClick: () -> Unit) = Widget(size, onClick) {
    val now = insights.month
    val before = insights.monthBefore
    val locale = appLocale
    val today = remember { LocalDate.now() }
    val last = remember(today, locale) { today.minusMonths(1).text("LLLL", locale) }
    val month = remember(today, locale) { today.text("LLLL", locale).replaceFirstChar { it.uppercase() } }
    val change = now.change(before) { it.kilos }
    val ahead = facts.race.ahead
    val isAhead = ahead >= 0
    val tone = if (change != null && isAhead) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
    val value = change?.let { it.signedText(0).percent() } ?: now.kilos.weighed(0)
    // Sin un mes con el que compararse, solo se dice cuánto se lleva
    val gap = if (change == null) stringResource(R.string.widget_month_first) else stringResource(if (isAhead) R.string.widget_month_ahead else R.string.widget_month_behind, last)
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) { Name(stringResource(R.string.widget_month)); Big(value, size); Note(if (change == null) gap else stringResource(R.string.widget_month_kilos, last), color = tone, lines = 2) }
        BlockSize.Wide -> if (look == BlockLook.Piles) Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            val each = plateWorth(maxOf(now.kilos, before.kilos))
            Column(Modifier.weight(1f)) { Name(stringResource(R.string.widget_month)); Big(value, size); Text(stringResource(R.string.widget_month_each, each.weighed(0)), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 2) }
            val most = (maxOf(now.kilos, before.kilos) / each).toFloat()
            listOf(last to before.kilos, month to now.kilos).forEachIndexed { index, (label, kilos) ->
                Column(Modifier.width(PileWidth), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    PlatePile((kilos / each).toFloat(), most, Modifier.fillMaxWidth().weight(1f))
                    Text(label.take(3).replaceFirstChar { it.uppercase() }, style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (index == 1) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, maxLines = 1)
                }
            }
        } else {
            RaceChart(facts.race.now, facts.race.before, Modifier.align(Alignment.CenterEnd).fillMaxWidth(0.58f).fillMaxHeight().padding(LionSpace.x10))
            Column(Modifier.padding(Inside).fillMaxWidth(0.44f)) { Name(month); Headline((if (change == null) now.kilos.localWeight(0) else ahead.signedWeight(0)) + " ${Units.weight}", style = LionType.figure); Note(gap, color = tone, lines = 2) }
        }
        BlockSize.Large -> if (look == BlockLook.Poster) MonthPoster(month, now, facts.race.records, change, last) else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Row {
                Column(Modifier.weight(1f)) { Name(month); Text(now.kilos.weighed(0), style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1) }
                Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) { Legend(month, LionTheme.colors.Chart); if (change != null) Legend(last, LionTheme.colors.TextTertiary) }
            }
            RaceChart(facts.race.now, facts.race.before, Modifier.fillMaxWidth().weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                MonthTold(stringResource(R.string.nav_workouts_short), now.workouts.toString(), now.change(before) { it.workouts })
                // Son cuatro casillas: «14 h 49 min» no cabe en una
                MonthTold(stringResource(R.string.report_time), if (now.minutes < 600) durationText(now.minutes * 60L) else "${(now.minutes / 60.0).localText(1)} h", now.change(before) { it.minutes })
                MonthTold(stringResource(R.string.report_sets), now.sets.toString(), now.change(before) { it.sets })
                MonthTold(stringResource(R.string.stats_records), facts.race.records.toString(), null, (facts.race.records - facts.race.recordsBefore).takeIf { change != null })
            }
        }
    }
}

private val PileWidth = 62.dp

/** Lo que vale cada disco de una pila, para que salgan ni uno solo ni cien. */
/** En números redondos de lo que se dice: de mil kilos o de mil libras. */
private fun plateWorth(kilos: Double): Double = Units.kilos * roundWorth(kilos / Units.kilos)

private fun roundWorth(kilos: Double): Double = listOf(100.0, 250.0, 500.0, 1_000.0, 2_500.0, 5_000.0, 10_000.0, 25_000.0, 50_000.0, 100_000.0).let { all -> all.firstOrNull { kilos / it <= MostPlates } ?: all.last() }

private const val MostPlates = 14

@Composable
internal fun Legend(label: String, color: Color) = Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
    Box(Modifier.size(LionSpace.x10).clip(CircleShape).background(color))
    Text(label.replaceFirstChar { it.uppercase() }, style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
}

@Composable
private fun RowScope.MonthTold(label: String, value: String, change: Double?, more: Int? = null) = Column(Modifier.weight(1f).clip(LionShapes.Tile).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x8, vertical = LionSpace.x6).semantics(mergeDescendants = true) {}) {
    val told = change?.let { it.signedText(0).percent() } ?: more?.toDouble()?.signedText(0)
    val isUp = (change ?: more?.toDouble() ?: 0.0) > 0
    Text(label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1)
    Headline(value, style = LionType.number.copy(fontWeight = FontWeight.Bold))
    Text(told ?: "–", style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (isUp) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary, maxLines = 1)
}

/** El mes en un cartel: lo que se lleva, a lo grande. */
@Composable
private fun BoxScope.MonthPoster(month: String, now: MonthTotals, records: Int, change: Double?, last: String) {
    val ink = LionTheme.colors.OnDark
    Box(Modifier.fillMaxSize().poster(LionTheme.colors.RoutinePush, LionShapes.Card)) {
        BodyPoster(remember { BodyWork.ofMuscles(Muscle.entries.associateWith { 1f }) }, 640.dp, kind = RoutineKind.Push, centerX = 0.88f, focusY = 0.62f)
        Column(Modifier.fillMaxHeight().padding(Inside).fillMaxWidth(0.62f)) {
            if (change != null) Note(stringResource(if (change >= 0) R.string.widget_month_leads else R.string.widget_month_trails, last), color = ink)
            Headline(month, color = ink, style = LionType.display)
            Row(Modifier.padding(top = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
                Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Giant(now.workouts.toString(), stringResource(R.string.nav_workouts_short)); Giant(durationText(now.minutes * 60L), stringResource(R.string.report_time)) }
                Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Giant(now.kilos.localWeight(0), Units.weight); Giant(records.toString(), stringResource(R.string.stats_records)) }
            }
            Spacer(Modifier.weight(1f))
            if (change != null) Text(stringResource(R.string.widget_month_in_kilos, change.signedText(0)), Modifier.clip(LionShapes.Pill).background(ink).padding(horizontal = LionSpace.x10, vertical = LionSpace.x4), LionTheme.colors.Ink, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        }
    }
}

@Composable
private fun Giant(value: String, label: String) = Column(Modifier.semantics(mergeDescendants = true) {}) {
    Text(value, style = LionType.tile, color = LionTheme.colors.OnDark, maxLines = 1)
    Text(label.lowercase(), style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.OnDark, maxLines = 1)
}

// El esfuerzo

/** Cuánto cuesta de media una serie. En RPE o en las que quedaban, como lo tenga puesto cada quien. Grande, serie a serie o semana a semana. */
@Composable
fun EffortWidget(size: BlockSize, look: BlockLook?, effort: List<Double>, facts: WorkoutFacts, onClick: () -> Unit) = Widget(size, onClick) {
    val inReserve = LocalEffortAsRir.current
    val name = stringResource(R.string.widget_effort)
    val last = effort.lastOrNull()
    if (last == null) return@Widget Column(Modifier.padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Name(name); Note(stringResource(R.string.widget_effort_none), color = LionTheme.colors.TextSecondary, lines = 4) }
    val shown = (if (inReserve) 10 - last else last).localText(1)
    val unit = if (inReserve) "RIR" else "RPE"
    val told = stringResource(if (last >= 9) R.string.widget_effort_hard else if (last >= 7) R.string.widget_effort_good else R.string.widget_effort_easy)
    val warm = LionTheme.colors.ChartSecond
    when (size) {
        BlockSize.Small -> {
            if (effort.size > 1) LionArea(effort, "$name, $shown $unit", Modifier.align(Alignment.BottomStart).fillMaxWidth().height(SmallChart), color = warm, least = 2.0)
            Column(Modifier.padding(Inside)) { Name(name); Big(shown, size, unit = unit); if (effort.size < 2) Note(told, color = LionTheme.colors.TextSecondary, lines = 2) }
        }
        BlockSize.Wide -> {
            Gauge(last.toFloat(), GaugeFrom, GaugeTo, warm, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x18).width(GaugeWide).height(GaugeWide * 0.58f))
            Column(Modifier.padding(Inside).fillMaxWidth(0.54f)) { Name(name); Big(shown, size, unit = unit); Note(told, lines = 2) }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (look == BlockLook.ByWeek && facts.effortWeeks.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) { Name(stringResource(R.string.widget_effort_weeks), Modifier.weight(1f)); Text(shown, style = LionType.section, color = LionTheme.colors.TextPrimary); Name(" $unit") }
                EffortWeeks(facts.effortWeeks, Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    val tones = reserveTones()
                    Legend(stringResource(R.string.widget_effort_limit), tones[0]); Legend(stringResource(R.string.widget_effort_kept_some), tones[2]); Legend(stringResource(R.string.widget_effort_light), tones[4])
                }
            } else {
                Row {
                    Column(Modifier.weight(1f)) { Name(name); Big(shown, size, unit = unit) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) { Gauge(last.toFloat(), GaugeFrom, GaugeTo, warm, Modifier.width(GaugeSmall).height(GaugeSmall * 0.58f)); Text(told, Modifier.width(GaugeSmall + LionSpace.x22), LionTheme.colors.TextPrimary, style = LionType.caption.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, maxLines = 2) }
                }
                ReserveBars(facts.reserve, Modifier.weight(1f))
                val all = facts.reserve.sum().coerceAtLeast(1)
                Row { Text(stringResource(R.string.widget_effort_kept), Modifier.weight(1f), LionTheme.colors.TextSecondary, style = LionType.caption, maxLines = 1); Text(stringResource(R.string.widget_effort_zone, facts.reserve.subList(1, 4).sum() * 100 / all), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1) }
            }
        }
    }
}

private const val GaugeFrom = 6f
private const val GaugeTo = 10f
private val GaugeWide = 136.dp
private val GaugeSmall = 104.dp

/** De lo que se acabó al límite a lo que sobró: cada vez menos encendido. */
@Composable
@ReadOnlyComposable
private fun reserveTones(): List<Color> = with(LionTheme.colors) { listOf(AccentRed, ChartSecond, androidx.compose.ui.graphics.lerp(ChartSecond, Gold, 0.55f), androidx.compose.ui.graphics.lerp(Gold, TextTertiary, 0.45f), TextTertiary) }

/** Cuántas series se dejaron con cada margen. */
@Composable
private fun ReserveBars(reserve: List<Int>, modifier: Modifier) {
    val total = reserve.sum().coerceAtLeast(1)
    val most = reserve.maxOrNull()?.coerceAtLeast(1) ?: 1
    val tones = reserveTones()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        reserve.forEachIndexed { index, count ->
            val label = if (index == reserve.lastIndex) "$index+" else "$index"
            val share = "${count * 100 / total}".percent()
            Column(Modifier.weight(1f).fillMaxHeight().semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x2, Alignment.Bottom)) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x2, Alignment.Bottom)) {
                    Text(share, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (index in 1..3) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, maxLines = 1)
                    // Lo que queda debajo de su cifra
                    Box(Modifier.weight(1f, fill = false).fillMaxHeight(0.06f + 0.94f * count / most).fillMaxWidth().clip(RoundedCornerShape(LionSpace.x10)).background(tones[index]))
                }
                Text(label, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
            }
        }
    }
}

/** Cada semana repartida en lo que fue al límite, lo que se dejó con algo de sobra y lo fácil. */
@Composable
private fun EffortWeeks(weeks: List<EffortWeek>, modifier: Modifier) {
    val tones = reserveTones()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        weeks.forEachIndexed { index, week ->
            Column(Modifier.weight(1f).fillMaxHeight().semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                listOf(week.limit to tones[0], week.good to tones[2], week.easy to tones[4]).forEachIndexed { part, (count, tone) ->
                    if (count > 0) Box(Modifier.weight(count.toFloat()).fillMaxWidth().clip(RoundedCornerShape(LionSpace.x6)).background(tone), Alignment.Center) {
                        if (part == 1 && count * 4 > week.total) Text("${count * 100 / week.total}".percent(), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (tone.luminance() > 0.25f) LionTheme.colors.Ink else LionTheme.colors.OnDark, maxLines = 1)
                    }
                }
                Text(week.monday.dayOfMonth.toString(), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (index == weeks.lastIndex) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, maxLines = 1)
            }
        }
    }
}

// El equilibrio

/** A qué zonas del cuerpo se va lo que se entrena: la que más y la que menos. Grande, el dibujo entero. */
@Composable
fun BalanceWidget(size: BlockSize, look: BlockLook?, work: BodyWork, balances: List<Balance>, onClick: () -> Unit) = Widget(size, onClick) {
    val zones = remember(work) { work.zones() }
    val total = zones.values.sum().coerceAtLeast(0.001f)
    val order = zones.entries.sortedByDescending { it.value }
    val name = stringResource(R.string.widget_balance)
    val colors = zoneColors()
    fun percent(value: Float) = (value / total * 100).toInt()
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(name)
            Headline(order.first().key.label, style = LionType.section)
            Note(stringResource(R.string.widget_balance_most, percent(order.first().value)), color = LionTheme.colors.TextSecondary)
            Spacer(Modifier.weight(1f))
            ShareBar(order.map { it.value / total }, order.map { colors.getValue(it.key) }, Modifier.height(LionSpace.x14))
        }
        BlockSize.Wide -> when (look) {
            BlockLook.Levels -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
                val short = balances.filter { it.isKnown && !it.isEven }.maxByOrNull { it.missing }
                Row { Name(name, Modifier.weight(1f)); Note(if (short != null) stringResource(R.string.widget_level_missing, (if (short.isFirstShort) short.pair.firstName() else short.pair.secondName()).lowercase(), short.missing) else stringResource(if (balances.any { it.isKnown }) R.string.widget_level_even else R.string.widget_level_unknown)) }
                balances.forEach { LevelLine(it) }
            }
            BlockLook.Rose -> Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
                RoseChart(order.map { it.value }, order.map { colors.getValue(it.key) }, Modifier.size(RoseSize))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    Strong(stringResource(R.string.widget_balance_leads, order.first().key.label.lowercase()))
                    order.chunked(2).forEach { pair -> Row { pair.forEach { (zone, _) -> Row(Modifier.weight(1f)) { Legend(zone.label, colors.getValue(zone)) } } } }
                }
            }
            else -> Row(Modifier.fillMaxSize().padding(horizontal = LionSpace.x16, vertical = LionSpace.x10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                val most = order.first().value.coerceAtLeast(0.001f)
                ZoneColumn(order.take(3).map { Triple(it.key.label, percent(it.value), it.value / most) }, order.take(3).map { colors.getValue(it.key) }, Alignment.End, Modifier.weight(1f))
                PaintedBodies(remember(colors) { Muscle.entries.associateWith { colors.getValue(it.zone) } }, Modifier.fillMaxHeight())
                ZoneColumn(order.drop(3).map { Triple(it.key.label, percent(it.value), it.value / most) }, order.drop(3).map { colors.getValue(it.key) }, Alignment.Start, Modifier.weight(1f))
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(name)
            LionRadar(zones.keys.map { it.label }, zones.values.toList(), stringResource(R.string.zones_description, order.joinToString(", ") { it.key.label }), Modifier.fillMaxWidth(), height = RadarHeight)
        }
    }
}

private val RadarHeight = 210.dp
private val RoseSize = 104.dp

/** Tres zonas a un lado del cuerpo, con su barra saliendo de él. */
@Composable
private fun ZoneColumn(zones: List<Triple<String, Int, Float>>, tones: List<Color>, side: Alignment.Horizontal, modifier: Modifier) = Column(modifier.fillMaxHeight(), Arrangement.SpaceEvenly, side) {
    zones.forEachIndexed { index, (label, percent, share) ->
        Column(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(LionSpace.x2), side) {
            val name: @Composable () -> Unit = { Text(label, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1) }
            val figure: @Composable () -> Unit = { Text("$percent".percent(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1) }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) { if (side == Alignment.End) { figure(); name() } else { name(); figure() } }
            Box(Modifier.fillMaxWidth(), if (side == Alignment.End) Alignment.CenterEnd else Alignment.CenterStart) { Box(Modifier.fillMaxWidth(share.coerceIn(0.08f, 1f)).height(LionSpace.x8).clip(LionShapes.Pill).background(tones[index])) }
        }
    }
}

@Composable
private fun BalancePair.firstName() = if (this == BalancePair.PushPull) stringResource(R.string.widget_level_push) else Muscle.QUADS.label

@Composable
private fun BalancePair.secondName() = stringResource(if (this == BalancePair.PushPull) R.string.widget_level_pull else R.string.widget_level_hamstrings)

@Composable
private fun LevelLine(balance: Balance) = Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    val lean = (0.5f - balance.share) * 2
    val tone: @Composable (Boolean) -> Color = { if (it) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary }
    Text(balance.pair.firstName(), Modifier.width(LevelText), tone(lean < 0), style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    Level(if (balance.isKnown) lean else 0f, balance.isEven, Modifier.weight(1f).height(LionSpace.x24))
    Text(balance.pair.secondName(), Modifier.width(LevelText), tone(lean > 0), style = LionType.control.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

private val LevelText = 78.dp

@Composable
internal fun zoneColors(): Map<BodyZone, Color> {
    val colors = LionTheme.colors
    // Sobre la tarjeta se tienen que distinguir todos, también los oscuros
    return remember(colors) { BodyZone.entries.zip(listOf(colors.RoutinePush, colors.RoutinePull, colors.RoutineLegs, colors.RoutineCore, colors.RoutineFull, colors.RoutineOchre).map { colors.markOf(it) }).toMap() }
}

/** Una barra partida según lo que toca a cada parte. */
@Composable
private fun ShareBar(shares: List<Float>, colors: List<Color>, modifier: Modifier) = Row(modifier.fillMaxWidth().clip(LionShapes.Pill), horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
    shares.forEachIndexed { index, share -> if (share > 0.01f) Box(Modifier.weight(share).fillMaxHeight().background(colors[index])) }
}
