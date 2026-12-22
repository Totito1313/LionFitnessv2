package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

enum class LionButtonStyle {
    /** La acción principal, en el color de acento. */
    Primary,

    /** Neutro, para lo secundario. Con Frost, translúcido. */
    Secondary,

    /** Verde: algo queda hecho (una serie). */
    Success,

    /** Rojo suave: descartar, quitar. */
    Danger,

    /** Solo texto. */
    Ghost,

    /** Blanco, para ir sobre un héroe de color. */
    OnHero
}

enum class LionButtonSize(val height: Dp, val padding: Dp, val icon: Dp) {
    Small(36.dp, 14.dp, 16.dp),
    Medium(44.dp, 18.dp, 18.dp),
    Large(54.dp, 22.dp, 20.dp)
}

/** El botón de la app: una píldora que rebota. Los de Material no se usan. */
@Composable
fun LionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LionButtonStyle = LionButtonStyle.Primary,
    size: LionButtonSize = LionButtonSize.Large,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    haptic: (LionHaptics.() -> Unit)? = { tap() }
) {
    val colors = LionTheme.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val neutral = enabled && style == LionButtonStyle.Secondary
    val (background, content) = if (!enabled) colors.Track to colors.TextSecondary else when (style) {
        LionButtonStyle.Primary -> colors.Primary to colors.OnPrimary
        LionButtonStyle.Secondary -> Color.Transparent to colors.TextPrimary
        LionButtonStyle.Success -> colors.SuccessFill to Color.White
        LionButtonStyle.Danger -> colors.NegativeText.copy(alpha = 0.12f) to colors.NegativeText
        LionButtonStyle.Ghost -> Color.Transparent to colors.AccentText
        LionButtonStyle.OnHero -> Color.White to Color.Black
    }
    // Presionado se nota también en el color, no solo en el tamaño
    val shade = if (pressed) content.copy(alpha = 0.10f) else content.copy(alpha = 0f)
    val animatedBackground by animateColorAsState(background, tween(200), label = "button")
    val animatedShade by animateColorAsState(shade, tween(100), label = "buttonShade")
    val textStyle = if (size == LionButtonSize.Large) LionType.title else LionType.body

    Row(
        modifier = modifier
            .pressable(onClick, enabled = enabled && !loading, source = source, haptic = haptic)
            .heightIn(min = size.height)
            .then(if (neutral) Modifier.frostControl(LionShapes.Pill) else Modifier.clip(LionShapes.Pill))
            .background(animatedBackground)
            .background(animatedShade)
            .padding(horizontal = size.padding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        when {
            loading -> LionSpinner(color = content, size = size.icon)
            icon != null -> Icon(icon, null, tint = content, modifier = Modifier.size(size.icon).iconGesture(source, icon))
        }
        Text(
            text = text,
            style = textStyle.copy(fontWeight = FontWeight.SemiBold),
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Un cuarto de vuelta que gira sobre su pista: algo se está haciendo. */
@Composable
fun LionSpinner(modifier: Modifier = Modifier, color: Color = LionTheme.colors.Primary, size: Dp = 20.dp) {
    val turn by rememberInfiniteTransition(label = "spinner")
        .animateFloat(0f, 360f, infiniteRepeatable(tween(800, easing = LinearEasing)), label = "spinnerTurn")
    Canvas(modifier.size(size).progressSemantics()) {
        val width = this.size.minDimension * 0.125f
        val arc = Size(this.size.width - width, this.size.height - width)
        val corner = Offset(width / 2, width / 2)
        drawArc(color.copy(alpha = 0.3f), 0f, 360f, false, corner, arc, style = Stroke(width))
        drawArc(color, turn, 90f, false, corner, arc, style = Stroke(width, cap = StrokeCap.Round))
    }
}

/** Botón redondo de solo ícono. [contentDescription] es obligatorio: es lo único que lo nombra. */
@Composable
fun LionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    background: Color = LionTheme.colors.Cell,
    tint: Color = LionTheme.colors.TextPrimary,
    enabled: Boolean = true
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.35f)
            .pressable(onClick, enabled = enabled, scaleDown = 0.88f, source = source)
            .size(size)
            .clip(CircleShape)
            .background(background)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(iconSize).iconGesture(source, icon))
    }
}

/** "+ Añadir ejercicio": una acción ancha y discreta, de contorno. */
@Composable
fun LionOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .pressable(onClick, enabled = enabled, source = source, haptic = { tap() })
            .heightIn(min = 52.dp)
            .clip(LionShapes.Pill)
            .border(1.5.dp, LionTheme.colors.TextPrimary.copy(alpha = 0.14f), LionShapes.Pill)
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        if (icon != null) Icon(icon, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(18.dp).iconGesture(source, icon))
        Text(text, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1)
    }
}
