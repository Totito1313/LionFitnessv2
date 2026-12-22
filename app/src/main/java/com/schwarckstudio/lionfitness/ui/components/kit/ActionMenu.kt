package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.navigation.glass
import com.schwarckstudio.lionfitness.ui.components.navigation.islandShadow
import dev.chrisbanes.haze.HazeState
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn

/** Una acción de un [LionActionMenu]: qué hace y, debajo, para qué. */
@Immutable
class LionAction(
    val title: String,
    val icon: ImageVector,
    val subtitle: String? = null,
    val color: Color? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

/** El menú de lo que se puede hacer: cada acción con su ícono de color y una línea que la explica. Nace del botón que lo abre. */
@Composable
fun LionActionMenu(open: Boolean, onDismiss: () -> Unit, actions: List<LionAction>, title: String? = null) {
    val tokens = LionTheme.tokens.actions
    val fill = LionTheme.colors.Menu
    MenuPopup(open, onDismiss) {
        CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1, LocalEdgeColor provides frostPanelColor(fill)) {
            Column(
                Modifier.frostPanel(LionShapes.Menu, solid = fill, elevation = 0.dp).width(tokens.menuWidth.dp)
                    .heightIn(max = LionTheme.tokens.menu.maxHeight.dp).fadingVerticalScroll().padding(LionSpace.x8),
                verticalArrangement = Arrangement.spacedBy(LionSpace.x2)
            ) {
                if (title != null) Eyebrow(title, Modifier.padding(start = LionSpace.x10, end = LionSpace.x10, top = LionSpace.x8, bottom = LionSpace.x4))
                actions.forEach { ActionRow(it, onDismiss) }
            }
        }
    }
}

@Composable
private fun ActionRow(action: LionAction, onDismiss: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val color = action.color ?: LionTheme.colors.AccentText
    Row(
        Modifier.alpha(if (action.enabled) 1f else 0.5f)
            .pressable({ onDismiss(); action.onClick() }, enabled = action.enabled, scaleDown = LionTheme.tokens.motion.pressWide, source = source, haptic = { tap() })
            .fillMaxWidth().heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x8, vertical = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        IconCircle(action.icon, Modifier.iconGesture(source, action.icon), color = color, size = LionTheme.tokens.actions.menuIcon.dp)
        Column(Modifier.weight(1f)) {
            Text(action.title, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (action.subtitle != null) Text(action.subtitle, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** El botón redondo que reúne varias acciones: su ícono gira al abrir el menú. Mide lo que la isla. */
@Composable
fun LionActionButton(actions: List<LionAction>, description: String, modifier: Modifier = Modifier, title: String? = null, icon: ImageVector = UiIcons.Plus) {
    var open by remember { mutableStateOf(false) }
    val motion = LionTheme.tokens.motion
    val island = LionTheme.tokens.island
    val turn by animateFloatAsState(if (open) 45f else 0f, spring(motion.popDamping, motion.popStiffness), label = "actionTurn")
    Box(modifier) {
        Box(
            Modifier.pressable({ open = true }, haptic = { tap() }).semantics { contentDescription = description }
                .islandShadow().size(island.rowHeight.dp).clip(CircleShape).background(LionTheme.colors.Cta),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = LionTheme.colors.OnCta, modifier = Modifier.size(island.icon.dp).rotate(turn)) }
        LionActionMenu(open, { open = false }, actions, title)
    }
}

/** Uno de los botones redondos de un [LionActionDock]. */
@Immutable
class DockAction(val icon: ImageVector, val description: String, val danger: Boolean = false, val enabled: Boolean = true, val onClick: () -> Unit)

/**
 * Lo que se hace con lo que hay en pantalla, flotando donde va la isla: en el centro lo principal, con lo que va a pasar escrito
 * debajo, y a los lados volver, borrar o lo que toque. Con [color], el centro se pinta de él; sin él es del vidrio de la isla.
 * [over] es lo que desenfoca, y tiene que quedar fuera de él; si falta, es opaco.
 */
@Composable
fun LionActionDock(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    color: Color? = null,
    start: DockAction? = null,
    end: DockAction? = null,
    over: HazeState? = null,
    enabled: Boolean = true
) {
    val island = LionTheme.tokens.island
    val motion = LionTheme.tokens.motion
    val source = remember { MutableInteractionSource() }
    val ink = if (color == null) LionTheme.colors.TextPrimary else contentColorOn(color)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(island.rowGap.dp)) {
        if (start != null) DockButton(start, over)
        Box(
            Modifier.weight(1f).pressable(onClick, enabled = enabled, source = source, haptic = { tap() }).height(island.rowHeight.dp)
                .then(if (color == null) Modifier.glass(over) else Modifier.islandShadow().clip(CircleShape).background(color))
                .alpha(if (enabled) 1f else 0.5f).padding(horizontal = LionSpace.x16),
            contentAlignment = Alignment.Center
        ) {
            // El texto cambia con lo que hay en pantalla: el viejo se va y el nuevo llega
            AnimatedContent(
                Triple(title, subtitle, icon), contentAlignment = Alignment.Center, label = "dock",
                transitionSpec = {
                    fadeIn(tween(motion.short)) + scaleIn(tween(motion.short), 0.92f) togetherWith fadeOut(tween(motion.quick)) + scaleOut(tween(motion.quick), 0.92f) using SizeTransform(clip = false)
                }
            ) { (name, note, drawing) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    if (drawing != null) Icon(drawing, null, tint = ink, modifier = Modifier.size(LionIcon.Row).iconGesture(source, drawing))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(name, style = LionType.button, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (note != null) Text(note, style = LionType.caption, color = ink.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (end != null) DockButton(end, over)
    }
}

@Composable
private fun DockButton(action: DockAction, over: HazeState?) {
    val island = LionTheme.tokens.island
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier.pressable(action.onClick, enabled = action.enabled, source = source, haptic = { tap() }).semantics { contentDescription = action.description }
            .size(island.rowHeight.dp).glass(over),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            action.icon, null, tint = if (action.danger) LionTheme.colors.NegativeText else LionTheme.colors.TextPrimary,
            modifier = Modifier.alpha(if (action.enabled) 1f else 0.5f).size(island.icon.dp).iconGesture(source, action.icon)
        )
    }
}
