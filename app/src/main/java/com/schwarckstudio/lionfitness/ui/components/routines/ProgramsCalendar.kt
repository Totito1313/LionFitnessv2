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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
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

/** Con menos ancho, el nombre no diría nada: queda la barra. */
private val RoomForName = 58.dp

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
            line.months.forEachIndexed { index, month ->
                val x = width * line.at(month.atDay(1))
                if (index > 0) Box(Modifier.offset(x = x).width(1.dp).fillMaxHeight().background(colors.Hairline))
                val isNow = month.month == today.month && month.year == today.year
                Text(
                    month.atDay(1).text("MMM", appLocale).replaceFirstChar { it.uppercase() }, Modifier.offset(x = x + LionSpace.x6), if (isNow) colors.TextPrimary else colors.TextSecondary,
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
                Column(
                    Modifier.offset(x = start, y = MonthRow * scale + LaneHeight * scale * span.lane).width(size).height(LaneHeight * scale - LionSpace.x4).pressable({ onOpen(program.id) }).clip(LionShapes.Pill)
                        .background(program.kind.color).semantics(mergeDescendants = true) { contentDescription = label }.padding(horizontal = LionSpace.x10, vertical = LionSpace.x4),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    if (size > RoomForName) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Text(program.name, Modifier.weight(1f, fill = false), colors.OnDark, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (program.pausedWeek != null) Icon(UiIcons.Pause, null, tint = colors.OnDark, modifier = Modifier.size(LionIcon.Tiny))
                    }
                    PhaseMarks(program)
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
