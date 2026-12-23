package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val CELL = 15.dp
private val GAP = 4.dp

/**
 * Un cuadro por día, una columna por semana: cuanto más oscuro, más series se hicieron. [setsByDay]
 * son las series de trabajo de cada día entrenado. Tocar un día dice cuántas fueron. [header] va encima, en la misma tarjeta.
 */
@Composable
fun ActivityCalendar(
    setsByDay: Map<LocalDate, Int>, today: LocalDate, modifier: Modifier = Modifier, header: @Composable ColumnScope.() -> Unit = {}
) {
    val colors = LionTheme.colors
    val levels = listOf(colors.Track, colors.HeatLevel1, colors.HeatLevel2, colors.HeatLevel3, colors.HeatLevel4)
    val locale = appLocale
    val measurer = rememberTextMeasurer()
    val label = LionType.label.copy(color = colors.TextTertiary)
    var selected by remember { mutableStateOf<LocalDate?>(null) }

    LionCard(modifier.fillMaxWidth()) {
        header()
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val weeks = ((maxWidth + GAP) / (CELL + GAP)).toInt()
            val first = today.weekStart().minusWeeks(weeks - 1L)
            val visible = setsByDay.filterKeys { it >= first }
            val max = visible.values.maxOrNull() ?: 0
            val summary = pluralStringResource(R.plurals.workouts_days_trained, visible.size, visible.size)
            Canvas(
                Modifier.fillMaxWidth().height(20.dp + (CELL + GAP) * 7)
                    .semantics { contentDescription = summary }
                    .pointerInput(first) {
                        detectTapGestures { tap ->
                            val step = size.width / weeks.toFloat()
                            val row = ((tap.y - 20.dp.toPx()) / (CELL + GAP).toPx()).toInt()
                            val day = first.plusWeeks((tap.x / step).toLong()).plusDays(row.toLong())
                            selected = day.takeIf { row in 0..6 && it <= today && it != selected }
                        }
                    }
            ) {
                val step = size.width / weeks
                val cell = CELL.toPx()
                var lastLabelEnd = 0f
                repeat(weeks) { week ->
                    val monday = first.plusWeeks(week.toLong())
                    // El mes se escribe en la primera semana que tiene su día 1
                    val month = (0L..6L).map { monday.plusDays(it) }.find { it.dayOfMonth == 1 }
                    if (month != null) {
                        val text = measurer.measure(month.text("MMM", locale).trimEnd('.'), label)
                        val x = minOf(step * week, size.width - text.size.width)
                        if (x >= lastLabelEnd) {
                            drawText(text, topLeft = Offset(x, 0f))
                            lastLabelEnd = x + text.size.width + 4.dp.toPx()
                        }
                    }
                    repeat(7) { row ->
                        val day = monday.plusDays(row.toLong())
                        if (day > today) return@repeat
                        val topLeft = Offset(step * week, 20.dp.toPx() + (CELL + GAP).toPx() * row)
                        drawRoundRect(levels[level(setsByDay[day] ?: 0, max)], topLeft, Size(cell, cell), CornerRadius(5.dp.toPx()))
                        if (day == selected || (selected == null && day == today)) {
                            drawRoundRect(colors.TextPrimary, topLeft, Size(cell, cell), CornerRadius(5.dp.toPx()), Stroke(1.5.dp.toPx()))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(LionSpace.x8))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(selected?.let { dayDetail(it, setsByDay[it] ?: 0) }.orEmpty(), Modifier.weight(1f), style = LionType.secondary, color = colors.TextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(stringResource(R.string.activity_less), style = LionType.caption, color = colors.TextTertiary)
                Spacer(Modifier.size(LionSpace.x2))
                levels.forEach { Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.5.dp)).background(it)) }
                Spacer(Modifier.size(LionSpace.x2))
                Text(stringResource(R.string.activity_more), style = LionType.caption, color = colors.TextTertiary)
            }
        }
    }
}

@Composable
private fun dayDetail(day: LocalDate, sets: Int): String {
    val date = day.text("EEEdMMM", appLocale)
    val detail = if (sets == 0) stringResource(R.string.activity_no_training) else pluralStringResource(R.plurals.train_sets_count, sets, sets)
    return "$date  ·  $detail"
}

/** De 0 (nada) a 4 (el día con más series de los que se ven). */
internal fun level(sets: Int, max: Int): Int = if (sets <= 0 || max <= 0) 0 else (sets * 4 + max - 1) / max

/** Semanas seguidas con al menos un entrenamiento. La actual cuenta si ya se entrenó, y si no, no la rompe. */
fun weekStreak(days: Set<LocalDate>, today: LocalDate): Int {
    val weeks = days.map { it.weekStart() }.toSet()
    var week = today.weekStart()
    if (week !in weeks) week = week.minusWeeks(1)
    val start = week
    while (week in weeks) week = week.minusWeeks(1)
    return ChronoUnit.WEEKS.between(week, start).toInt()
}
