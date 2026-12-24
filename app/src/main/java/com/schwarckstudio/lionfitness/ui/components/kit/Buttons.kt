package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn

enum class LionButtonStyle {
    /** La acción principal, en el color de acento. */
    Primary,

    /** Neutro, para lo secundario. Con Frost, translúcido. */
    Secondary,

    /** De contorno: añadir algo al final de una lista. */
    Outline,

    /** Rojo suave: descartar, quitar. */
    Danger,

    /** Rojo entero: confirmar algo que no se puede deshacer. */
    DangerSolid,

    /** Solo texto. */
    Ghost,

    /** Solo texto, en el color de acento: lleva a otra parte ("Ver todo"). */
    Link,

    /** Blanco, para ir sobre un héroe de color. */
    OnHero,

    /** Translúcido, para lo segundo sobre un héroe de color: que mande el blanco. */
    OnHeroSoft
}

enum class LionButtonSize(internal val padding: Dp, internal val icon: Dp) {
    Small(12.dp, 16.dp), Medium(16.dp, 20.dp), Large(16.dp, 20.dp);

    val height: Dp
        @Composable @ReadOnlyComposable get() = with(LionTheme.tokens.button) {
            when (this@LionButtonSize) {
                Small -> small
                Medium -> medium
                Large -> large
            }
        }.dp
}

/** Relleno en reposo, relleno presionado y contenido. */
internal data class ButtonColors(val rest: Color, val pressed: Color, val content: Color)

@Composable
internal fun LionButtonStyle.colors(tone: Color? = null): ButtonColors {
    val colors = LionTheme.colors
    if (tone != null) return ButtonColors(tone, tone, contentColorOn(tone))
    return when (this) {
        LionButtonStyle.Primary -> ButtonColors(colors.Primary, colors.Primary, colors.OnPrimary)
        // El relleno en reposo lo pone el Frost
        LionButtonStyle.Secondary -> ButtonColors(Color.Transparent, colors.Hover, colors.TextPrimary)
        LionButtonStyle.Outline, LionButtonStyle.Ghost -> ButtonColors(Color.Transparent, colors.Neutral, colors.TextPrimary)
        LionButtonStyle.Link -> ButtonColors(Color.Transparent, colors.Neutral, colors.AccentText)
        LionButtonStyle.Danger -> colors.NegativeText.let { ButtonColors(it.copy(alpha = LionVeil.Soft), it.copy(alpha = LionVeil.Light), it) }
        LionButtonStyle.DangerSolid -> ButtonColors(colors.DangerFill, colors.DangerFill, colors.OnDanger)
        LionButtonStyle.OnHero -> ButtonColors(colors.OnDark, colors.OnDark.copy(alpha = LionVeil.Dense), colors.Ink)
        LionButtonStyle.OnHeroSoft -> ButtonColors(colors.OnDark.copy(alpha = LionVeil.Light), colors.OnDark.copy(alpha = LionVeil.Medium), colors.OnDark)
    }
}

/** El botón de la app: rebota al soltarlo. Los de Material no se usan. [image] es un logo con sus propios colores. */
@Composable
fun LionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LionButtonStyle = LionButtonStyle.Primary,
    size: LionButtonSize = LionButtonSize.Large,
    icon: ImageVector? = null,
    image: Painter? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    haptic: (LionHaptics.() -> Unit)? = { tap() },
    /** Otro color en lugar del acento: el de la rutina que se va a hacer. */
    tone: Color? = null
) {
    val colors = style.colors(tone)
    val shape = LionShapes.Button
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val background by animateColorAsState(if (pressed) colors.pressed else colors.rest, tween(LionTheme.tokens.motion.quick), label = "button")
    val content by animateColorAsState(colors.content, tween(LionTheme.tokens.motion.quick), label = "buttonContent")

    Row(
        modifier = modifier
            .alpha(if (!enabled) 0.5f else if (loading) 0.8f else 1f)
            .pressable(onClick, enabled = enabled && !loading, source = source, haptic = haptic)
            .heightIn(min = size.height)
            .then(if (style == LionButtonStyle.Secondary) Modifier.frostControl(shape) else Modifier.clip(shape))
            .background(background)
            .then(if (style == LionButtonStyle.Outline) Modifier.border(1.dp, LionTheme.colors.Separator, shape) else Modifier)
            .focusRing(source, shape)
            .padding(horizontal = size.padding, vertical = LionSpace.x6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x8, Alignment.CenterHorizontally)
    ) {
        when {
            loading -> LionSpinner(color = content, size = size.icon)
            image != null -> Image(image, null, Modifier.size(size.icon))
            icon != null -> Icon(icon, null, tint = content, modifier = Modifier.size(size.icon).iconGesture(source, icon))
        }
        Text(
            text = text,
            style = if (size == LionButtonSize.Large) LionType.button else LionType.control,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** El aro de quien tiene el foco del teclado. Con el dedo no aparece. */
@Composable
internal fun Modifier.focusRing(source: InteractionSource, shape: Shape): Modifier {
    val focused by source.collectIsFocusedAsState()
    return if (focused) border(2.dp, LionTheme.colors.InfoText.copy(alpha = LionVeil.Strong), shape) else this
}

/** Un cuarto de vuelta que gira sobre su pista: algo se está haciendo. */
@Composable
fun LionSpinner(modifier: Modifier = Modifier, color: Color = LionTheme.colors.Primary, size: Dp = 20.dp) {
    val turn by rememberInfiniteTransition(label = "spinner")
        .animateFloat(0f, 360f, infiniteRepeatable(tween(LionTheme.tokens.motion.spinner, easing = LinearEasing)), label = "spinnerTurn")
    Canvas(modifier.size(size).progressSemantics()) {
        val width = 2.5.dp.toPx()
        val arc = Size(this.size.width - width, this.size.height - width)
        val corner = Offset(width / 2, width / 2)
        drawArc(color.copy(alpha = 0.3f), 0f, 360f, false, corner, arc, style = Stroke(width))
        drawArc(color, turn, 90f, false, corner, arc, style = Stroke(width, cap = StrokeCap.Round))
    }
}

/**
 * Botón redondo de solo ícono, en 36, 40 o 44 dp como los demás. [contentDescription] es obligatorio: es lo único
 * que lo nombra. Sin [background] es neutro, con Frost. Con [expanded], el ícono da media vuelta al abrirse.
 */
@Composable
fun LionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = LionButtonSize.Large.height,
    background: Color? = null,
    tint: Color = LionTheme.colors.TextPrimary,
    enabled: Boolean = true,
    expanded: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val rest = background ?: Color.Transparent
    val held = if (background == null || background == Color.Transparent) LionTheme.colors.Neutral else background
    val fill by animateColorAsState(if (pressed) held else rest, tween(LionTheme.tokens.motion.quick), label = "iconButton")
    val turn by animateFloatAsState(if (expanded) 180f else 0f, spring(LionTheme.tokens.motion.slideDamping, LionTheme.tokens.motion.slideStiffness), label = "iconTurn")
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .pressable(onClick, enabled = enabled, source = source, haptic = { tap() })
            .size(size)
            .then(if (background == null) Modifier.frostControl(CircleShape) else Modifier.clip(CircleShape))
            .background(fill)
            .focusRing(source, CircleShape)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        val iconSize = if (size <= LionButtonSize.Small.height) LionButtonSize.Small.icon else LionButtonSize.Large.icon
        Icon(icon, null, tint = tint, modifier = Modifier.size(iconSize).rotate(turn).iconGesture(source, icon))
    }
}
