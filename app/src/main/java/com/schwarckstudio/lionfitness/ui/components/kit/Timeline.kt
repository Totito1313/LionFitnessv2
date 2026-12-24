package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Un momento de una [LionTimeline]. Sin [done] todavía no ha pasado: su punto queda hueco. */
@Immutable
class TimelineEntry(
    val title: String,
    val date: String? = null,
    val subtitle: String? = null,
    val value: String? = null,
    val done: Boolean = true,
    val color: Color? = null,
    val onClick: (() -> Unit)? = null,
    /** Un dibujo en vez del punto, de [LionSize.Large]: qué pasó se reconoce sin leer. */
    val mark: (@Composable () -> Unit)? = null
)

/** Lo que fue pasando, de arriba abajo: un punto por momento y una línea que los une. La línea hacia lo que falta es más clara. */
@Composable
fun LionTimeline(entries: List<TimelineEntry>, modifier: Modifier = Modifier) {
    Column(modifier) {
        entries.forEachIndexed { index, it ->
            if (it.mark != null) MarkedRow(it, it.mark, isLast = index == entries.lastIndex) else TimelineRow(it, first = index == 0, next = entries.getOrNull(index + 1))
        }
    }
}

@Composable
private fun TimelineRow(entry: TimelineEntry, first: Boolean, next: TimelineEntry?) {
    val tokens = LionTheme.tokens.data
    val color = entry.color ?: LionTheme.colors.AccentText
    val rest = LionTheme.colors.Separator
    val gap = LionSpace.x14
    val top = LionSpace.x6
    Row(
        Modifier.then(if (entry.onClick != null) Modifier.pressable(entry.onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier.semantics(mergeDescendants = true) {})
            .fillMaxWidth().drawBehind {
                val dot = tokens.timelineDot.dp.toPx()
                val line = tokens.timelineLine.dp.toPx()
                val x = if (layoutDirection == LayoutDirection.Ltr) dot / 2 else size.width - dot / 2
                val y = top.toPx() + dot / 2
                fun line(from: Float, to: Float, color: Color) = drawLine(color, Offset(x, from), Offset(x, to), line)
                if (!first) line(0f, y - dot / 2, if (entry.done) color else rest)
                if (next != null) line(y + dot / 2, size.height, if (next.done) next.color ?: color else rest)
                if (entry.done) drawCircle(color, dot / 2, Offset(x, y)) else drawCircle(rest, dot / 2 - line / 2, Offset(x, y), style = Stroke(line))
            }.padding(start = tokens.timelineDot.dp + gap, bottom = if (next == null) 0.dp else LionSpace.x18),
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                entry.title, style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                color = if (entry.done) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
            )
            val note = listOfNotNull(entry.date, entry.subtitle).joinToString(" · ")
            if (note.isNotEmpty()) Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        if (entry.value != null) Text(entry.value, style = LionType.number, color = if (entry.done) LionTheme.colors.TextPrimary else LionTheme.colors.TextTertiary)
    }
}

/** El mismo momento con su dibujo: la línea pasa por detrás, de centro a centro. */
@Composable
private fun MarkedRow(entry: TimelineEntry, mark: @Composable () -> Unit, isLast: Boolean) {
    val line = LionTheme.colors.Separator
    val wide = LionTheme.tokens.data.timelineLine.dp
    val middle = LionSize.Large / 2
    Row(
        (if (entry.onClick != null) Modifier.pressable(entry.onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier.semantics(mergeDescendants = true) {}).fillMaxWidth().heightIn(min = LionSize.Row)
            .drawBehind {
                if (isLast) return@drawBehind
                val x = if (layoutDirection == LayoutDirection.Ltr) middle.toPx() else size.width - middle.toPx()
                drawLine(line, Offset(x, size.height / 2), Offset(x, size.height * 1.5f), wide.toPx())
            },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        mark()
        Column(Modifier.weight(1f).padding(vertical = LionSpace.x10)) {
            Text(entry.title, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!entry.subtitle.isNullOrEmpty()) Text(entry.subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        val side = entry.value ?: entry.date
        if (side != null) Text(side, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextSecondary, maxLines = 1)
    }
}
