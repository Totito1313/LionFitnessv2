package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyZone
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Insights
import com.schwarckstudio.lionfitness.domain.logic.NearRecord
import com.schwarckstudio.lionfitness.domain.logic.RestState
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.logic.zones
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.MuscleCloseUp
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionBlocks
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate

// Los widgets que salen de [Insights]: lo que los entrenos ya decían y no se contaba en ningún sitio. Como los demás, cada uno en sus tres tamaños.

/** Las semanas seguidas, con las últimas en fila. Ancho y grande, frente a la mejor racha que se ha tenido. */
@Composable
fun RunWidget(size: BlockSize, insights: Insights, onClick: () -> Unit) = Widget(size, onClick) {
    val name = stringResource(R.string.block_streak)
    val told = pluralStringResource(R.plurals.widget_weeks_in_a_row, insights.streak)
    val best = if (insights.streak >= insights.bestStreak && insights.streak > 0) stringResource(R.string.widget_run_best_now) else pluralStringResource(R.plurals.widget_run_best, insights.bestStreak, insights.bestStreak)
    val flame = if (insights.streak > 0) LionTheme.colors.RoutineLegs else LionTheme.colors.Track
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(name)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { Big(insights.streak.toString(), size); Note(told, lines = 2) }
            Spacer(Modifier.weight(1f))
            WeekStrip(insights.weeks.takeLast(WeeksInCell), Modifier.height(LionSpace.x22))
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            IconCircle(UiIcons.Flame, color = LionTheme.colors.OnDark, size = LionSize.Tile, background = flame)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { Big(insights.streak.toString(), size); Note(told, lines = 2) }
                WeekStrip(insights.weeks, Modifier.height(LionSpace.x14))
                Note(best, color = LionTheme.colors.TextSecondary)
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Name(name)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                        Text(insights.streak.toString(), style = LionType.hero, color = LionTheme.colors.TextPrimary, maxLines = 1)
                        Note(told, lines = 2)
                    }
                }
                IconCircle(UiIcons.Flame, color = LionTheme.colors.OnDark, size = LionSize.Tile + LionSpace.x12, background = flame)
            }
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Name(stringResource(R.string.widget_run_weeks))
                WeekStrip(insights.weeks, Modifier.height(LionSize.Small))
            }
            Note(best, color = LionTheme.colors.TextSecondary)
        }
    }
}

private const val WeeksInCell = 7

/** Una casilla por semana: verde si se entrenó. La de ahora, si aún no, con el borde marcado. */
@Composable
private fun WeekStrip(weeks: List<Boolean>, modifier: Modifier) {
    val colors = LionTheme.colors
    val trained = weeks.count { it }
    val description = stringResource(R.string.widget_run_strip, trained, weeks.size)
    Row(modifier.fillMaxWidth().semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        weeks.forEachIndexed { index, done ->
            val isNow = index == weeks.lastIndex
            Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(LionSpace.x6)).background(if (done) colors.SuccessFill else if (isNow) colors.TextPrimary else colors.Track))
        }
    }
}

/** Lo que se ha entrenado esta semana en tiempo, y lo que suele durar un entreno. */
@Composable
fun TimeWidget(size: BlockSize, insights: Insights, weeks: List<String>, onClick: () -> Unit) = Widget(size, onClick) {
    val name = stringResource(R.string.widget_time)
    val shown = durationText(((insights.minutes.lastOrNull() ?: 0.0) * 60).toLong())
    val each = stringResource(R.string.widget_time_each, durationText(insights.minutesEach * 60L))
    val description = "$name, $shown"
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(name)
            Big(shown, size)
            LionBlocks(insights.minutes, description, Modifier.fillMaxWidth().weight(1f).padding(top = LionSpace.x6))
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(Inside), horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Column(Modifier.weight(1f)) { Name(name); Big(shown, size); Note(each, color = LionTheme.colors.TextSecondary, lines = 2) }
            LionBlocks(insights.minutes, description, Modifier.weight(1f).fillMaxHeight())
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Column { Name(name); Big(shown, size) }
            LionBlocks(insights.minutes, description, Modifier.fillMaxWidth().weight(1f), weeks)
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Told(stringResource(R.string.widget_time_usual), durationText(insights.minutesEach * 60L), Modifier.weight(1f))
                Told(stringResource(R.string.widget_time_longest), durationText(insights.longest * 60L), Modifier.weight(1f))
            }
        }
    }
}

/** Los récords que la última vez se quedaron a una, dos o tres repeticiones. */
@Composable
fun NearWidget(size: BlockSize, near: List<NearRecord>, onOpen: (exerciseId: String) -> Unit) = Widget(size, near.firstOrNull()?.let { { onOpen(it.exercise.exerciseId) } }) {
    val name = stringResource(R.string.widget_near)
    val gold = LionTheme.colors.RoutineOchre
    val first = near.firstOrNull()
    if (first == null) Column(Modifier.padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Name(name); Note(stringResource(R.string.widget_near_none), color = LionTheme.colors.TextSecondary, lines = 4) }
    else if (size == BlockSize.Small) Column(Modifier.fillMaxSize().padding(Inside)) {
        Name(name)
        Headline(shortName(first.exercise.displayName()), Modifier.padding(top = LionSpace.x2), style = LionType.section, lines = 2)
        Spacer(Modifier.weight(1f))
        Note(first.told(), color = LionTheme.colors.GoldText, lines = 2)
    } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        Name(name)
        near.take(if (size == BlockSize.Large) 4 else 2).forEach { one ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                ExerciseMark(one.exercise.displayName(), one.exercise.work, gold, size = if (size == BlockSize.Large) LionSize.Medium else LionSize.Small)
                Text(shortName(one.exercise.displayName()), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(one.told(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.GoldText, maxLines = 1)
            }
        }
        // Con uno solo, el resto de la tarjeta dice qué hacer con él
        if (size == BlockSize.Large && near.size < 3) Note(stringResource(R.string.widget_near_how), color = LionTheme.colors.TextSecondary, lines = 3)
    }
}

/** «1 rep más con 80 kg». */
@Composable
private fun NearRecord.told(): String = if (weight > 0) pluralStringResource(R.plurals.widget_near_reps, missing, missing, weight.localText()) else pluralStringResource(R.plurals.widget_near_bare, missing, missing)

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
            resting.take(5).forEach { (muscle, days) ->
                Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                    Row {
                        Text(muscle.label, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(pluralStringResource(R.plurals.widget_rest_days, days, days), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1)
                    }
                    LionProgressBar(days / most.toFloat(), color = if (days >= RestState.IDLE_FROM) LionTheme.colors.ChartSecond else LionTheme.colors.Chart)
                }
            }
        }
    }
}

/** Este mes hasta hoy frente al pasado hasta el mismo día. */
@Composable
fun MonthWidget(size: BlockSize, insights: Insights, onClick: () -> Unit) = Widget(size, onClick) {
    val now = insights.month
    val before = insights.monthBefore
    val locale = appLocale
    val today = remember { LocalDate.now() }
    val last = remember(today, locale) { today.minusMonths(1).text("LLLL", locale) }
    val name = stringResource(R.string.widget_month)
    val change = now.change(before) { it.kilos }
    val told = if (change == null) stringResource(R.string.widget_month_first) else stringResource(R.string.widget_month_kilos, last)
    val value = change?.let { "${it.signedText(0)} %" } ?: "${now.kilos.localText(0)} kg"
    val tone = if (change != null && change > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) { Name(name); Big(value, size); Note(told, color = tone, lines = 2) }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Column(Modifier.weight(1f)) { Name(name); Big(value, size); Note(told, color = tone, lines = 2) }
            Column(Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                val most = maxOf(now.kilos, before.kilos).coerceAtLeast(1.0)
                Against(today.text("LLLL", locale), "${now.kilos.localText(0)} kg", (now.kilos / most).toFloat(), LionTheme.colors.Chart)
                Against(last, "${before.kilos.localText(0)} kg", (before.kilos / most).toFloat(), LionTheme.colors.TextTertiary)
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row { Name(name, Modifier.weight(1f)); Name(stringResource(R.string.widget_month_against, last)) }
            MonthLine(stringResource(R.string.nav_workouts_short), now.workouts.toString(), now.change(before) { it.workouts }, now.workouts, before.workouts)
            MonthLine(stringResource(R.string.report_volume), "${now.kilos.localText(0)} kg", change, now.kilos, before.kilos)
            MonthLine(stringResource(R.string.report_time), durationText(now.minutes * 60L), now.change(before) { it.minutes }, now.minutes, before.minutes)
            MonthLine(stringResource(R.string.report_sets), now.sets.toString(), now.change(before) { it.sets }, now.sets, before.sets)
        }
    }
}

@Composable
private fun Against(label: String, value: String, share: Float, color: Color) = Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
    Row {
        Text(label.replaceFirstChar { it.uppercase() }, Modifier.weight(1f), LionTheme.colors.TextSecondary, style = LionType.control, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
    }
    LionProgressBar(share, color = color, height = LionSpace.x8)
}

@Composable
private fun MonthLine(label: String, value: String, change: Double?, now: Number, before: Number) = Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
    val most = maxOf(now.toDouble(), before.toDouble()).coerceAtLeast(1.0)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(label, Modifier.weight(1f), LionTheme.colors.TextSecondary, style = LionType.secondary, maxLines = 1)
        Text(value, style = LionType.number, color = LionTheme.colors.TextPrimary, maxLines = 1)
        if (change != null) Text("${change.signedText(0)} %", style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (change > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary, maxLines = 1)
    }
    // La raya de encima es este mes; la de debajo, el pasado
    LionProgressBar((now.toDouble() / most).toFloat(), color = LionTheme.colors.Chart)
    LionProgressBar((before.toDouble() / most).toFloat(), color = LionTheme.colors.TextTertiary, height = LionSpace.x2)
}

/** Cuánto cuesta de media una serie, semana a semana. En RPE o en las que quedaban, como lo tenga puesto cada quien. */
@Composable
fun EffortWidget(size: BlockSize, effort: List<Double>, onClick: () -> Unit) = Widget(size, onClick) {
    val inReserve = LocalEffortAsRir.current
    val name = stringResource(R.string.widget_effort)
    val last = effort.lastOrNull()
    if (last == null) return@Widget Column(Modifier.padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) { Name(name); Note(stringResource(R.string.widget_effort_none), color = LionTheme.colors.TextSecondary, lines = 4) }
    val shown = (if (inReserve) 10 - last else last).localText(1)
    val unit = if (inReserve) "RIR" else "RPE"
    val told = stringResource(if (last >= 9) R.string.widget_effort_hard else if (last >= 7) R.string.widget_effort_good else R.string.widget_effort_easy)
    if (effort.size > 1) LionArea(
        effort, "$name, $shown $unit", when (size) {
            BlockSize.Small -> Modifier.align(Alignment.BottomStart).fillMaxWidth().height(SmallChart)
            BlockSize.Wide -> Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.52f).fillMaxHeight(0.74f)
            BlockSize.Large -> Modifier.align(Alignment.BottomStart).fillMaxWidth().fillMaxHeight(0.5f)
        }, color = LionTheme.colors.ChartSecond, least = 2.0
    )
    Column(Modifier.padding(Inside)) {
        Name(name)
        Big(shown, size, unit = unit)
        if (size != BlockSize.Small || effort.size < 2) Note(told, Modifier.fillMaxWidth(if (size == BlockSize.Large) 1f else 0.6f), LionTheme.colors.TextSecondary, lines = 2)
    }
}

/** A qué zonas del cuerpo se va lo que se entrena: la que más y la que menos. Grande, el dibujo entero. */
@Composable
fun BalanceWidget(size: BlockSize, work: BodyWork, onClick: () -> Unit) = Widget(size, onClick) {
    val zones = remember(work) { work.zones() }
    val total = zones.values.sum().coerceAtLeast(0.001f)
    val order = zones.entries.sortedByDescending { it.value }
    val name = stringResource(R.string.widget_balance)
    val colors = zoneColors()
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(name)
            Headline(order.first().key.label, style = LionType.section)
            Note(stringResource(R.string.widget_balance_most, (order.first().value / total * 100).toInt()), color = LionTheme.colors.TextSecondary)
            Spacer(Modifier.weight(1f))
            ShareBar(order.map { it.value / total }, order.map { colors.getValue(it.key) }, Modifier.height(LionSpace.x14))
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Name(name)
            ShareBar(order.map { it.value / total }, order.map { colors.getValue(it.key) }, Modifier.height(LionSpace.x18))
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                order.filter { it.value > 0f }.take(4).forEach { (zone, share) ->
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Box(Modifier.size(LionSpace.x8).clip(CircleShape).background(colors.getValue(zone)))
                        Column {
                            Text(zone.label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${(share / total * 100).toInt()} %", style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
                        }
                    }
                }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(name)
            LionRadar(zones.keys.map { it.label }, zones.values.toList(), stringResource(R.string.zones_description, order.joinToString(", ") { it.key.label }), Modifier.fillMaxWidth(), height = RadarHeight)
        }
    }
}

private val RadarHeight = 210.dp

@Composable
private fun zoneColors(): Map<BodyZone, Color> {
    val colors = LionTheme.colors
    val tones = listOf(colors.RoutinePush, colors.RoutinePull, colors.RoutineLegs, colors.RoutineCore, colors.RoutineFull, colors.RoutineOchre, colors.RoutineGraphite)
    return BodyZone.entries.mapIndexed { index, zone -> zone to tones[index % tones.size] }.toMap()
}

/** Una barra partida según lo que toca a cada parte. */
@Composable
private fun ShareBar(shares: List<Float>, colors: List<Color>, modifier: Modifier) = Row(modifier.fillMaxWidth().clip(LionShapes.Pill), horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
    shares.forEachIndexed { index, share -> if (share > 0.01f) Box(Modifier.weight(share).fillMaxHeight().background(colors[index])) }
}
