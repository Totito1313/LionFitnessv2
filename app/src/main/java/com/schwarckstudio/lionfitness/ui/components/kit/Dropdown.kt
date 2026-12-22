package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** El menú que se abre desde un botón. Con Frost deja ver, desenfocado, lo que tapa. */
@Composable
fun LionDropDownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = LionTheme.tokens.menu.width.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val frost = LocalAppearance.current.frost
    val tokens = LionTheme.tokens.menu
    val fill = LionTheme.colors.Menu
    MenuPopup(expanded, onDismissRequest) {
        CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1, LocalEdgeColor provides frostPanelColor(fill)) {
            Column(
                modifier.frostPanel(LionShapes.Menu, solid = fill, elevation = 0.dp)
                    .then(if (frost) Modifier else Modifier.border(0.5.dp, LionTheme.colors.Hairline, LionShapes.Menu))
                    .width(IntrinsicSize.Max).widthIn(min = minWidth).heightIn(max = tokens.maxHeight.dp).fadingVerticalScroll().padding(vertical = LionSpace.x12),
                content = content
            )
        }
    }
}

/** Una opción del menú. La que está elegida lleva su marca a la derecha. */
@Composable
fun LionDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null,
    selected: Boolean = false,
    textColor: Color = LionTheme.colors.TextPrimary,
    iconColor: Color = LionTheme.colors.TextSecondary
) {
    val source = remember { MutableInteractionSource() }
    Row(
        modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide, source = source).fillMaxWidth().heightIn(min = LionSpace.touch)
            .padding(horizontal = LionSpace.x16, vertical = LionSpace.x8).semantics { if (selected) this.selected = true },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        if (icon != null) Icon(icon, null, tint = iconColor, modifier = Modifier.size(LionIcon.Row).iconGesture(source, icon))
        Column(Modifier.weight(1f)) {
            Text(text, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = textColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 2)
        }
        if (selected) Icon(UiIcons.Check, null, tint = LionTheme.colors.PositiveText, modifier = Modifier.size(LionIcon.Small))
    }
}
