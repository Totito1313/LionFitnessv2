package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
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
    val shape = LionShapes.Menu
    val fill = LionTheme.colors.Menu
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = DpOffset(0.dp, 6.dp),
        // El Frost va en el panel entero, también en sus márgenes. Su sombra la pone Material
        modifier = if (frost) modifier.frostPanel(shape, solid = fill, elevation = 0.dp) else modifier,
        shape = shape,
        containerColor = if (frost) Color.Transparent else fill,
        border = if (frost) null else BorderStroke(0.5.dp, LionTheme.colors.Hairline),
        tonalElevation = 0.dp,
        shadowElevation = tokens.shadow.dp
    ) {
        val appear = remember { Animatable(0f) }
        val moves = LocalMotionEnabled.current
        LaunchedEffect(Unit) { if (moves) appear.animateTo(1f, tween(tokens.millis, easing = FastOutSlowInEasing)) else appear.snapTo(1f) }
        CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1, LocalEdgeColor provides frostPanelColor(fill)) {
            Column(
                Modifier
                    .graphicsLayer {
                        alpha = appear.value
                        scaleX = 0.96f + 0.04f * appear.value
                        scaleY = scaleX
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    }
                    .widthIn(min = minWidth).heightIn(max = tokens.maxHeight.dp).fadingVerticalScroll().padding(vertical = LionSpace.x4),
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
