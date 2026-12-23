package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.toggled
import com.schwarckstudio.lionfitness.ui.components.navigation.glass
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.HazeState

/** Una pieza de un [LionButtonGroup]. Sin [text], [description] es lo único que la nombra. [count] va al lado, en pequeño. */
@Immutable
class GroupPiece(
    val onClick: () -> Unit,
    val text: String? = null,
    val icon: ImageVector? = null,
    val count: String? = null,
    /** El ícono va detrás del texto: el de avanzar apunta hacia donde se va. */
    val iconLast: Boolean = false,
    val description: String? = null,
    /** Se queda pulsada: pintada del acento. */
    val active: Boolean = false,
    /** Su ícono da media vuelta mientras lo que abre está abierto. */
    val expanded: Boolean = false,
    val enabled: Boolean = true
)

/**
 * Varios botones pegados en uno, con una línea entre ellos: "Me gusta | 43", "Anterior | Siguiente". Con [fill] ocupan todo
 * el ancho y se lo reparten los que llevan texto.
 */
@Composable
fun LionButtonGroup(
    pieces: List<GroupPiece>,
    modifier: Modifier = Modifier,
    style: LionButtonStyle = LionButtonStyle.Secondary,
    size: LionButtonSize = LionButtonSize.Medium,
    fill: Boolean = false,
    enabled: Boolean = true,
    tone: Color? = null
) {
    val colors = style.colors(tone)
    val shape = LionShapes.Button
    val tokens = LionTheme.tokens.actions
    val onlyIcons = pieces.none { it.text != null }
    Row(
        modifier.alpha(if (enabled) 1f else 0.5f).then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = size.height).height(IntrinsicSize.Min)
            .then(if (style == LionButtonStyle.Secondary) Modifier.frostControl(shape) else Modifier.clip(shape).background(colors.rest))
            .then(if (style == LionButtonStyle.Outline) Modifier.border(1.dp, LionTheme.colors.Separator, shape) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        pieces.forEachIndexed { index, piece ->
            // Junto al que está pintado, la línea sobra
            if (index > 0) Box(
                Modifier.width(1.dp).fillMaxHeight(tokens.divider)
                    .background(colors.content.copy(alpha = if (piece.active || pieces[index - 1].active) 0f else tokens.dividerOpacity))
            )
            Piece(piece, colors.content, size, enabled, if (fill && (onlyIcons || piece.text != null)) Modifier.weight(1f) else Modifier)
        }
    }
}

@Composable
private fun Piece(piece: GroupPiece, ink: Color, size: LionButtonSize, enabled: Boolean, modifier: Modifier) {
    val colors = LionTheme.colors
    val motion = LionTheme.tokens.motion
    val tokens = LionTheme.tokens.actions
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val fill by animateColorAsState(
        when {
            piece.active -> colors.Primary.copy(alpha = tokens.active + if (pressed) tokens.pressed else 0f)
            pressed -> ink.copy(alpha = tokens.pressed)
            else -> ink.copy(alpha = 0f)
        }, tween(motion.quick), label = "piece"
    )
    val content by animateColorAsState(if (piece.active) colors.AccentText else ink, tween(motion.short), label = "pieceInk")
    val turn by animateFloatAsState(if (piece.expanded) 180f else 0f, spring(motion.slideDamping, motion.slideStiffness), label = "pieceTurn")
    val bare = piece.text == null && piece.count == null
    Row(
        modifier.fillMaxHeight().alpha(if (piece.enabled) 1f else 0.5f).background(fill)
            .pressable(piece.onClick, enabled = enabled && piece.enabled, scaleDown = 1f, source = source, haptic = { tap() })
            .semantics {
                if (piece.description != null) contentDescription = piece.description
                if (piece.active) selected = true
            }
            .widthIn(min = size.height).padding(horizontal = if (bare) 0.dp else size.padding).pressBounce(source),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x8, Alignment.CenterHorizontally)
    ) {
        val icon: @Composable () -> Unit = {
            if (piece.icon != null) Icon(piece.icon, null, tint = content, modifier = Modifier.size(size.icon).rotate(turn).iconGesture(source, piece.icon))
        }
        if (!piece.iconLast) icon()
        if (piece.text != null) Text(
            piece.text, style = if (size == LionButtonSize.Large) LionType.button else LionType.control, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (piece.count != null) LionTag(piece.count, color = content)
        if (piece.iconLast) icon()
    }
}

/** Un botón con otro al lado que abre las demás formas de hacer lo mismo: "Empezar | ⌄". [menu] recibe cómo cerrarlo. */
@Composable
fun LionSplitButton(
    text: String,
    onClick: () -> Unit,
    menuDescription: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: LionButtonStyle = LionButtonStyle.Primary,
    size: LionButtonSize = LionButtonSize.Large,
    fill: Boolean = false,
    enabled: Boolean = true,
    /** Otro color en lugar del acento: el de la rutina que se va a hacer. */
    tone: Color? = null,
    menu: @Composable ColumnScope.(close: () -> Unit) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        LionButtonGroup(
            listOf(GroupPiece(onClick, text, icon), GroupPiece({ open = true }, icon = UiIcons.ChevronDown, description = menuDescription, expanded = open)),
            style = style, size = size, fill = fill, enabled = enabled, tone = tone
        )
        // El menú nace de la flecha, no del botón entero: ocupa su sitio, al final
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
            Box(Modifier.width(size.height).fillMaxHeight()) { LionDropDownMenu(open, { open = false }) { menu { open = false } } }
        }
    }
}

/** Un botón que se queda pulsado: "Superserie", "Favorito". Sin [text], [description] lo nombra. */
@Composable
fun LionToggleButton(
    selected: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    description: String? = null,
    size: LionButtonSize = LionButtonSize.Medium,
    enabled: Boolean = true
) = LionButtonGroup(listOf(GroupPiece({ onChange(!selected) }, text, icon, description = description, active = selected)), modifier, size = size, enabled = enabled)

/** Una opción de un [LionToggleGroup]. */
@Immutable
class ToggleOption(val text: String? = null, val icon: ImageVector? = null, val description: String? = null, val enabled: Boolean = true)

/**
 * Opciones que se quedan pulsadas, pegadas o, con [apart], sueltas. Con [multiple] se puede elegir más de una. Si siempre hay
 * una elegida y ocupan todo el ancho, son unas [LionTabs].
 */
@Composable
fun LionToggleGroup(
    options: List<ToggleOption>,
    chosen: Set<Int>,
    onChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    required: Boolean = !multiple,
    size: LionButtonSize = LionButtonSize.Medium,
    fill: Boolean = false,
    apart: Boolean = false,
    enabled: Boolean = true
) {
    val pieces = options.mapIndexed { index, it ->
        GroupPiece({ onChange(toggled(chosen, index, multiple, required)) }, it.text, it.icon, description = it.description, active = index in chosen, enabled = it.enabled)
    }
    if (!apart) return LionButtonGroup(pieces, modifier, size = size, fill = fill, enabled = enabled)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        pieces.forEach { LionButtonGroup(listOf(it), if (fill) Modifier.weight(1f) else Modifier, size = size, fill = fill, enabled = enabled) }
    }
}

/**
 * Una fila de herramientas. Con [floating] va en su propia píldora, por encima de lo demás, del vidrio de la isla. [over] es lo que
 * desenfoca, y tiene que quedar fuera de ella; sin él es opaca.
 */
@Composable
fun LionToolbar(modifier: Modifier = Modifier, floating: Boolean = true, over: HazeState? = null, content: @Composable RowScope.() -> Unit) {
    val base = if (floating) modifier.glass(over, LionShapes.Pill).padding(LionSpace.x6) else modifier
    Row(
        base.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), content = content
    )
}

/** La línea entre dos grupos de una [LionToolbar]. */
@Composable
fun LionToolbarDivider() = Box(
    Modifier.width(1.dp).fillMaxHeight(LionTheme.tokens.actions.divider)
        .background(LionTheme.colors.TextPrimary.copy(alpha = LionTheme.tokens.actions.dividerOpacity))
)
