package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.TableSort
import com.schwarckstudio.lionfitness.domain.logic.sortedRows
import com.schwarckstudio.lionfitness.domain.logic.tappedSort
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Una columna de una [LionTable]. Con [order] se puede ordenar tocando su título. */
@Immutable
class TableColumn<T>(val title: String, val weight: Float = 1f, val numeric: Boolean = false, val order: Comparator<T>? = null, val text: (T) -> String)

/** Datos en filas y columnas. El título de la columna que manda lleva una flecha, y otro toque le da la vuelta. */
@Composable
fun <T> LionTable(
    columns: List<TableColumn<T>>,
    rows: List<T>,
    modifier: Modifier = Modifier,
    initial: TableSort? = null,
    striped: Boolean = false,
    onRowClick: ((T) -> Unit)? = null
) {
    var by by rememberSaveable { mutableIntStateOf(initial?.column ?: -1) }
    var descending by rememberSaveable { mutableStateOf(initial?.descending ?: false) }
    val sort = if (by < 0) null else TableSort(by, descending)
    val shown = remember(rows, sort, columns) { sortedRows(rows, sort?.let { columns[it.column].order }, descending) }
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            columns.forEachIndexed { index, column ->
                HeaderCell(column, sort?.takeIf { it.column == index }, Modifier.weight(column.weight)) {
                    val next = tappedSort(sort, index)
                    by = next.column
                    descending = next.descending
                }
            }
        }
        Hairline()
        shown.forEachIndexed { index, row ->
            Row(
                Modifier.then(if (onRowClick != null) Modifier.pressable({ onRowClick(row) }, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier.semantics(mergeDescendants = true) {})
                    .fillMaxWidth().heightIn(min = LionSize.Medium)
                    .then(if (striped && index % 2 == 1) Modifier.clip(LionShapes.Tile).background(LionTheme.colors.Hover) else Modifier),
                verticalAlignment = Alignment.CenterVertically
            ) {
                columns.forEachIndexed { at, column ->
                    Text(
                        column.text(row), Modifier.weight(column.weight).padding(horizontal = LionSpace.x6),
                        style = if (column.numeric) LionType.number else LionType.body,
                        color = if (at == 0) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary,
                        textAlign = if (column.numeric) TextAlign.End else TextAlign.Start, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> HeaderCell(column: TableColumn<T>, sort: TableSort?, modifier: Modifier, onSort: () -> Unit) {
    val motion = LionTheme.tokens.motion
    val color = if (sort != null) LionTheme.colors.AccentText else LionTheme.colors.TextTertiary
    val turn by animateFloatAsState(if (sort?.descending == false) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "sortTurn")
    val state = sort?.let { stringResource(if (it.descending) R.string.kit_descending else R.string.kit_ascending) }
    Row(
        modifier.then(if (column.order != null) Modifier.pressable(onSort).semantics { if (state != null) stateDescription = state } else Modifier)
            .heightIn(min = LionSize.Medium).padding(horizontal = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x2, if (column.numeric) Alignment.End else Alignment.Start)
    ) {
        if (sort != null && column.numeric) Icon(UiIcons.ArrowDown, null, tint = color, modifier = Modifier.size(LionIcon.Tiny).rotate(turn))
        Eyebrow(column.title, Modifier.weight(1f, fill = false), color)
        if (sort != null && !column.numeric) Icon(UiIcons.ArrowDown, null, tint = color, modifier = Modifier.size(LionIcon.Tiny).rotate(turn))
    }
}
