package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Un grupo de filas con su título encima. */
@Composable
fun LionRowGroup(title: String?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (title != null) SectionTitle(title)
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp), content = content)
    }
}

/** Una fila de ajustes: ícono en su círculo, qué es, y a la derecha su valor o una flecha. */
@Composable
fun LionRow(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    value: String? = null,
    color: Color = LionTheme.colors.TextPrimary,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier.then(if (onClick != null) Modifier.pressable(onClick, scaleDown = 0.98f) else Modifier).fillMaxWidth().heightIn(min = 60.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) IconCircle(icon, Modifier.padding(end = 12.dp), color = color, size = 38.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = color)
            if (subtitle != null) Text(subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        if (value != null) Text(
            value, Modifier.padding(start = 12.dp), style = LionType.body, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) Box(Modifier.padding(start = 12.dp)) { trailing() }
        else if (onClick != null) Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(start = 8.dp).size(16.dp))
    }
}

/** La fila entera es el interruptor. */
@Composable
fun LionSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null
) {
    val haptics = rememberLionHaptics()
    LionRow(
        title, modifier.toggleable(checked, interactionSource = null, indication = null, role = Role.Switch) { haptics.tick(); onCheckedChange(it) },
        icon, subtitle, trailing = { LionSwitch(checked) }
    )
}

@Composable
private fun LionSwitch(checked: Boolean) {
    val track by animateColorAsState(if (checked) LionTheme.colors.AccentGreen else LionTheme.colors.Track, label = "track")
    val x by animateDpAsState(if (checked) 23.dp else 3.dp, spring(0.7f, Spring.StiffnessMedium), label = "thumb")
    Box(Modifier.size(width = 50.dp, height = 30.dp).clip(CircleShape).background(track)) {
        // La bolita es blanca en los dos temas, como en el sistema
        Box(Modifier.offset(x = x, y = 3.dp).size(24.dp).background(Color.White, CircleShape))
    }
}
