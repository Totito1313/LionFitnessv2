package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.GoalState
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.ui.components.exercises.MuscleCloseUp
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionBlocks
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.detail.color as goalColor
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.components.workouts.level
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.figure
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.util.weighed
import java.time.LocalDate

// Los tamaños pequeños de lo que antes solo salía a página entera: lo primero que se miraría de cada sección.

/** Un entreno, en su medalla y con lo justo: el último que se hizo o, ancho, los dos últimos. */
@Composable
fun RecentWidget(size: BlockSize, recent: List<WorkoutReport>, onOpen: (id: String) -> Unit) = Widget(size, recent.firstOrNull()?.let { { onOpen(it.id) } }) {
    val last = recent.firstOrNull() ?: return@Widget
    if (size == BlockSize.Small) Column(Modifier.fillMaxSize().padding(Inside)) {
        Name(stringResource(R.string.widget_last_workout))
        Headline(last.name, Modifier.padding(top = LionSpace.x2), style = LionType.section, lines = 1)
        Note(last.told(), color = LionTheme.colors.TextSecondary)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            RoutineMedal(remember(last) { last.toLook() }, size = LionSize.Small)
            Note(durationText(last.seconds))
        }
    } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        Name(stringResource(R.string.home_recent))
        recent.take(2).forEach { one ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                RoutineMedal(remember(one) { one.toLook() }, size = LionSize.Small)
                Text(one.name, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(one.told(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1)
            }
        }
    }
}

/** Los kilos o, si no hubo, las series. */
@Composable
private fun WorkoutReport.told(): String = if (volumeKg > 0) volumeKg.weighed(0) else pluralStringResource(R.plurals.widget_sets_count, workingSets, workingSets)

/** Las rutinas a un toque: pequeño, la primera en su cartel; ancho, las cuatro primeras en sus medallas. */
@Composable
fun RoutinesWidget(size: BlockSize, routines: List<RoutineLook>, onStart: (id: String) -> Unit, onOpen: (id: String) -> Unit) {
    val first = routines.firstOrNull() ?: return
    if (size == BlockSize.Small) return PosterCell(size, first, first.minutes.takeIf { it > 0 }?.let { "$it min" }.orEmpty(), { onStart(first.id) }) { onOpen(first.id) }
    Widget(size, null) {
        Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Name(stringResource(R.string.home_your_routines))
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                routines.take(4).forEach { one ->
                    Column(Modifier.weight(1f).pressable({ onOpen(one.id) }).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        RoutineMedal(one, size = LionSize.Large)
                        Text(one.name, style = LionType.caption.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                repeat((4 - routines.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** El músculo que más se queda corto esta semana o, ancho, los cuatro primeros con lo que llevan. */
@Composable
fun SetsWidget(size: BlockSize, sets: List<GoalProgress>, onClick: () -> Unit) = Widget(size, onClick) {
    val short = remember(sets) { sets.filter { it.state == GoalState.Short }.sortedBy { it.sets / it.goal.from.coerceAtLeast(1) } }
    val shown = short.ifEmpty { sets }
    val first = shown.firstOrNull() ?: return@Widget
    if (size == BlockSize.Small) {
        Box(Modifier.align(Alignment.BottomEnd).padding(LionSpace.x10).size(LionSize.Tile).clip(CircleShape).background(LionTheme.colors.Cell)) { MuscleCloseUp(setOf(first.muscle), Modifier.fillMaxSize()) }
        Column(Modifier.padding(Inside)) {
            Name(stringResource(if (short.isEmpty()) R.string.widget_all_done else R.string.widget_muscle_short))
            Headline(first.muscle.label, style = LionType.section)
            Note(stringResource(R.string.plan_of, first.sets.toDouble().localText(1), first.goal.from), color = first.goalColor())
        }
    } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        Name(stringResource(R.string.block_sets))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            shown.take(4).forEach { one ->
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
                    LionRing(one.sets / one.goal.from.coerceAtLeast(1), size = LionSize.Large, color = one.goalColor()) { Box(Modifier.size(LionSize.Small).clip(CircleShape)) { MuscleCloseUp(setOf(one.muscle), Modifier.fillMaxSize()) } }
                    Text(one.muscle.label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(R.string.plan_of, one.sets.toDouble().localText(1), one.goal.from), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
                }
            }
        }
    }
}

/** Los días entrenados, en casillas: cuanto más se hizo, más color. Pequeño, las últimas semanas; ancho, los últimos meses. */
@Composable
fun ActivityWidget(size: BlockSize, setsByDay: Map<LocalDate, Int>, today: LocalDate, perWeek: Double?, onClick: () -> Unit) = Widget(size, onClick) {
    val weeks = if (size == BlockSize.Small) 7 else 18
    val from = today.weekStart().minusWeeks(weeks - 1L)
    val days = remember(setsByDay, from) { setsByDay.count { it.key >= from && it.value > 0 } }
    Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Name(stringResource(if (perWeek != null) R.string.widget_per_week else R.string.home_activity), Modifier.weight(1f))
            Note(perWeek?.localText(1) ?: pluralStringResource(R.plurals.widget_rest_days, days, days))
        }
        HeatStrip(setsByDay, today, weeks, Modifier.fillMaxWidth().weight(1f))
    }
}

/** Siete filas, una por día, y una columna por semana. */
@Composable
private fun HeatStrip(setsByDay: Map<LocalDate, Int>, today: LocalDate, weeks: Int, modifier: Modifier) {
    val colors = LionTheme.colors
    val levels = listOf(colors.Track, colors.HeatLevel1, colors.HeatLevel2, colors.HeatLevel3, colors.HeatLevel4)
    val start = today.weekStart().minusWeeks(weeks - 1L)
    val most = remember(setsByDay) { setsByDay.values.maxOrNull() ?: 0 }
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val gap = 2.5.dp.toPx()
        val cell = Size((size.width - gap * (weeks - 1)) / weeks, (size.height - gap * 6) / 7)
        repeat(weeks) { week ->
            repeat(7) { day ->
                val date = start.plusDays(week * 7L + day)
                if (date <= today) drawRoundRect(levels[level(setsByDay[date] ?: 0, most)], Offset(week * (cell.width + gap), day * (cell.height + gap)), cell, CornerRadius(2.5.dp.toPx()))
            }
        }
    }
}

/** El ejercicio que más ha subido o, ancho, los dos primeros con su curva. */
@Composable
fun LiftsWidget(size: BlockSize, lifts: List<Lift>, onOpen: (exerciseId: String) -> Unit) {
    val best = lifts.maxByOrNull { it.change ?: Double.NEGATIVE_INFINITY } ?: return
    Widget(size, { onOpen(best.exercise.exerciseId) }) {
        if (size == BlockSize.Small) {
            if (best.points.size > 1) LionArea(best.points.map { it.max }, best.exercise.displayName(), Modifier.align(Alignment.BottomStart).fillMaxWidth().height(SmallChart), days = best.points.map { it.day.toEpochDay() })
            Column(Modifier.padding(Inside)) {
                Name(shortName(best.exercise.displayName()))
                best.figure(appLocale).let { (number, unit) -> Big(number, size, unit = unit) }
                if (best.points.size < 2) best.change?.let { Note(it.signedText().percent(), color = LionTheme.colors.PositiveText) }
            }
        } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Name(stringResource(R.string.block_strength))
            lifts.take(2).forEach { LiftLine(it) }
        }
    }
}

/** Lo primero que se diría: un consejo o algo que ha pasado. Tocarlo lleva a todos. */
@Composable
fun SaidWidget(size: BlockSize, name: String, icon: ImageVector, color: Color, title: String, text: String?, onClick: () -> Unit) = Widget(size, onClick) {
    if (size == BlockSize.Small) Column(Modifier.fillMaxSize().padding(Inside)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Name(name, Modifier.weight(1f)); IconCircle(icon, color = LionTheme.colors.CardBackground, size = LionSize.Small, background = color) }
        Spacer(Modifier.weight(1f))
        Text(title, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 3, overflow = TextOverflow.Ellipsis)
    } else Row(Modifier.fillMaxSize().padding(Inside), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        IconCircle(icon, color = LionTheme.colors.CardBackground, size = LionSize.Tile, background = color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
            Name(name)
            Text(title, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (text != null) Text(text, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** El resumen del periodo en pequeño: los kilos con su gráfica o, ancho, las cuatro cifras. */
@Composable
fun SummaryWidget(size: BlockSize, period: String, figures: List<Pair<String, String>>, volume: List<Double>, onClick: () -> Unit) = Widget(size, onClick) {
    Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        if (size == BlockSize.Small) {
            Column { Name(figures.first().first); Big(figures.first().second, size) }
            LionBlocks(volume, "${figures.first().first}, ${figures.first().second}", Modifier.fillMaxWidth().height(SmallChart))
        } else {
            Name(period)
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                figures.forEach { (label, value) ->
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                        Headline(value, style = LionType.section)
                        Text(label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
