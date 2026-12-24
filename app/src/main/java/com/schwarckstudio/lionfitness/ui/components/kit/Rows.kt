package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Un grupo de filas con su título encima. */
@Composable
fun LionRowGroup(title: String?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        if (title != null) SectionTitle(title)
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6), content = content)
    }
}

/** Lo mismo con el nombre en pequeño, para las páginas que son varios grupos seguidos. [note], algo corto a su derecha. */
@Composable
fun LionGroup(title: String, modifier: Modifier = Modifier, note: String? = null, content: @Composable ColumnScope.() -> Unit) = Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    ListLabel(title, note = note)
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6), content = content)
}

/** La raya entre dos filas con ícono: empieza donde el texto, así los círculos quedan sueltos. */
@Composable
fun RowDivider() = Hairline(Modifier.padding(start = LionSize.Medium + LionSpace.x12))

/** Una fila de ajustes: ícono en su círculo (o [leading], otro dibujo), qué es, y a la derecha su valor o una flecha. */
@Composable
fun LionRow(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    value: String? = null,
    color: Color = LionTheme.colors.TextPrimary,
    onClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier.then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide, onLongClickLabel = onLongClickLabel, onLongClick = onLongClick) else Modifier).fillMaxWidth().heightIn(min = LionSize.Row).padding(vertical = LionSpace.x8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) Box(Modifier.padding(end = LionSpace.x12)) { leading() }
        else if (icon != null) IconCircle(icon, Modifier.padding(end = LionSpace.x12), color = color, size = LionSize.Medium)
        Column(Modifier.weight(1f)) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = color)
            if (subtitle != null) Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        if (value != null) Text(
            value, Modifier.padding(start = LionSpace.x12), style = LionType.body, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) Box(Modifier.padding(start = LionSpace.x12)) { trailing() }
        else if (onClick != null) Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(start = LionSpace.x8).size(LionIcon.Small))
    }
}

/** Una fila con su interruptor. Responde entera, no solo la palanca. */
@Composable
fun LionSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    val source = remember { MutableInteractionSource() }
    LionRow(
        title, modifier.switchRow(checked, onCheckedChange, source, enabled), icon, subtitle,
        trailing = { LionSwitch(checked, source, enabled = enabled) }
    )
}
