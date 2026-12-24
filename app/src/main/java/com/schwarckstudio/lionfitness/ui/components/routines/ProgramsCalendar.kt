package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.TimelineName
import com.schwarckstudio.lionfitness.domain.logic.timelineOf
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate

private val MonthRow = 26.dp
private val LaneHeight = 38.dp

/** Los programas en sus meses, con hoy marcado: lo que se siguió, lo que se sigue y hasta cuándo. Los que no se han empezado no tienen fecha y no salen. */
@Composable
fun ProgramsCalendar(programs: List<ProgramItem>, onOpen: (id: String) -> Unit, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val line = remember(programs, today) { timelineOf(programs.mapNotNull { program -> program.span?.let { program to it } }, today) } ?: return
    val colors = LionTheme.colors
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x12)) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(MonthRow * scale + LaneHeight * scale * line.lanes)) {
            val width = maxWidth
            line.marks.forEachIndexed { index, day ->
                val x = width * line.at(day)
                if (index > 0) Box(Modifier.offset(x = x).width(1.dp).fillMaxHeight().background(colors.Hairline))
                val isNow = if (line.byWeek) today in day..day.plusDays(6) else day.month == today.month && day.year == today.year
                Text(
                    day.text(if (line.byWeek) "dMMM" else "MMM", appLocale).replaceFirstChar { it.uppercase() }, Modifier.offset(x = x + LionSpace.x6), if (isNow) colors.TextPrimary else colors.TextSecondary,
                    style = LionType.secondary.copy(fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium), maxLines = 1
                )
            }
            val now = width * line.at(today)
            Box(Modifier.offset(x = now).padding(top = MonthRow * scale - LionSpace.x4).width(2.dp).fillMaxHeight().background(colors.Primary))
            line.spans.forEach { span ->
                val program = span.what
                val start = width * line.at(span.days.start)
                val size = (width * line.at(span.days.endInclusive.plusDays(1)) - start).coerceAtLeast(LionSpace.x10)
                val label = "${program.name}, ${program.stateText()}"
                val top = MonthRow * scale + LaneHeight * scale * span.lane
                val tall = LaneHeight * scale - LionSpace.x4
                Column(
                    Modifier.offset(x = start, y = top).width(size).height(tall).pressable({ onOpen(program.id) }).clip(LionShapes.Pill)
                        .background(program.kind.color).semantics(mergeDescendants = true) { contentDescription = label }.padding(horizontal = if (span.name == TimelineName.Inside) LionSpace.x10 else LionSpace.x6, vertical = LionSpace.x4),
                    verticalArrangement = if (span.name == TimelineName.Inside) Arrangement.SpaceEvenly else Arrangement.Center
                ) {
                    if (span.name == TimelineName.Inside) SpanName(program, colors.OnDark)
                    PhaseMarks(program)
                }
                // Uno corto lleva el nombre al lado: dentro no cabría ni su primera letra
                if (span.name != TimelineName.Inside) {
                    val after = span.name == TimelineName.After
                    // Hasta la siguiente de su renglón, y no más: encima de ella no se leería ninguna
                    val next = line.spans.filter { it.lane == span.lane && it.days.start > span.days.endInclusive }.minOfOrNull { width * line.at(it.days.start) } ?: width
                    val room = if (after) next - start - size else start
                    Box(
                        Modifier.offset(x = if (after) start + size else 0.dp, y = top).width(room).height(tall).clearAndSetSemantics { }.pressable({ onOpen(program.id) }, scaleDown = 1f).padding(horizontal = LionSpace.x8),
                        contentAlignment = if (after) Alignment.CenterStart else Alignment.CenterEnd
                    ) { SpanName(program, colors.TextPrimary) }
                }
            }
            // Encima de las barras: si un programa llega hasta hoy, no lo tapa
            Text(
                stringResource(R.string.home_today), Modifier.offset(x = (now - LionSpace.x18).coerceIn(0.dp, (width - LionSpace.x40).coerceAtLeast(0.dp))).clip(LionShapes.Pill).background(colors.Primary).padding(horizontal = LionSpace.x8, vertical = LionSpace.x2),
                colors.OnPrimary, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1
            )
        }
    }
}

@Composable
private fun SpanName(program: ProgramItem, ink: Color) = Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
    Text(program.name, Modifier.weight(1f, fill = false), ink, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    if (program.pausedWeek != null) Icon(UiIcons.Pause, null, tint = ink, modifier = Modifier.size(LionIcon.Tiny))
}

/** Sus fases, con lo que ya pasó en blanco entero. */
@Composable
private fun PhaseMarks(program: ProgramItem) {
    val white = LionTheme.colors.OnDark
    val passed = if (program.finishedOn != null && !program.isActive && program.pausedWeek == null) program.weeks.size else program.passedWeeks
    Row(Modifier.fillMaxWidth().height(3.dp), horizontalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
        var before = 0
        program.phases.forEach { phase ->
            val done = ((passed - before) / phase.weeks.toFloat()).coerceIn(0f, 1f)
            Box(Modifier.weight(phase.weeks.toFloat()).fillMaxHeight().clip(LionShapes.Pill).background(white.copy(alpha = 0.36f))) { Box(Modifier.fillMaxWidth(done).fillMaxHeight().background(white)) }
            before += phase.weeks
        }
    }
}
