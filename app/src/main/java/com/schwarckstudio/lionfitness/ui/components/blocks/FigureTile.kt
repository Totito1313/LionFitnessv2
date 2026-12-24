package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/**
 * Un bloque de una sola cifra, el que cabe en media fila: qué es, cuánto va y [note]. Sin [value] no se enseña una raya: [note] dice qué falta. Con
 * [visual], una gráfica pequeña debajo. Dos vecinos que lleven lo mismo miden igual.
 */
@Composable
fun FigureTile(
    label: String,
    icon: ImageVector,
    value: String?,
    unit: String?,
    note: String,
    modifier: Modifier = Modifier,
    iconColor: Color = LionTheme.colors.TextSecondary,
    noteColor: Color = LionTheme.colors.TextSecondary,
    noteLines: Int = 2,
    size: BlockSize = BlockSize.Small,
    onClick: (() -> Unit)? = null,
    visual: (@Composable () -> Unit)? = null
) {
    LionCard(modifier.fillMaxWidth().heightIn(min = size.height()), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(LionIcon.Small))
            Text(
                label, Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (onClick != null) Icon(if (value == null) UiIcons.Plus else UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Tiny))
        }
        Spacer(Modifier.height(LionSpace.x6))
        if (value != null) {
            Text(figureWithUnit(value, unit), style = LionType.tile, maxLines = 1, overflow = TextOverflow.Ellipsis, color = LionTheme.colors.TextPrimary)
            Text(note, style = LionType.secondary, color = noteColor, maxLines = noteLines, overflow = TextOverflow.Ellipsis)
        } else Text(note, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = noteLines, overflow = TextOverflow.Ellipsis)
        if (visual != null) {
            Spacer(Modifier.height(LionSpace.x12))
            Box(Modifier.fillMaxWidth().heightIn(min = LionTheme.tokens.blocks.chart.dp), contentAlignment = Alignment.CenterStart) { visual() }
        }
    }
}
