package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Pestañas a todo el ancho: una píldora clara se desliza bajo la elegida sobre una pista gris. */
@Composable
fun LionTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LionTheme.colors
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(LionShapes.Pill)
            .background(colors.Neutral)
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / options.size.coerceAtLeast(1)
        val offset by animateDpAsState(
            targetValue = tabWidth * selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0)),
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
            label = "tab"
        )
        Box(
            Modifier
                .offset(x = offset)
                .width(tabWidth)
                .fillMaxHeight()
                .shadow(2.dp, LionShapes.Pill)
                .background(colors.Segment, LionShapes.Pill)
        )
        Row(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val color by animateColorAsState(if (selected) colors.TextPrimary else colors.TextSecondary, tween(200), label = "tabText")
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pressable({ if (!selected) onSelect(index) }, role = Role.Tab)
                        .semantics { this.selected = selected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option,
                        style = LionType.secondary.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Píldora de opción (filtros, selección única o múltiple): llena si está elegida, neutra si no. */
@Composable
fun LionChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val colors = LionTheme.colors
    val background by animateColorAsState(if (selected) colors.Primary else colors.Neutral, tween(200), label = "chip")
    val content by animateColorAsState(if (selected) colors.OnPrimary else colors.TextPrimary, tween(200), label = "chipText")
    Row(
        modifier = modifier
            .pressable(onClick, scaleDown = 0.94f)
            .heightIn(min = 38.dp)
            .clip(LionShapes.Pill)
            .background(background)
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .semantics { this.selected = selected },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (icon != null) Icon(icon, null, tint = content, modifier = Modifier.size(16.dp))
        Text(text, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), color = content, maxLines = 1)
    }
}

/** Un dato corto en una píldora del color de lo que dice ("Intermedio", "En uso"). No es un botón. */
@Composable
fun LionTag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextSecondary,
    icon: ImageVector? = null,
    background: Color = color.copy(alpha = 0.12f)
) {
    Row(
        modifier = modifier
            .clip(LionShapes.Pill)
            .background(background)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(13.dp))
        Text(
            text = text,
            style = LionType.caption.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
