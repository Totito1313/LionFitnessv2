package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.contentColorOn

/** Qué clase de cosa se está diciendo: de ahí salen su color y su ícono. */
enum class LionTone(internal val icon: ImageVector) {
    Neutral(UiIcons.Info), Accent(UiIcons.Sparkle), Success(UiIcons.Check), Warning(UiIcons.Warning), Danger(UiIcons.Warning);

    val color: Color
        @Composable @ReadOnlyComposable get() = when (this) {
            Neutral -> LionTheme.colors.TextSecondary
            Accent -> LionTheme.colors.AccentText
            Success -> LionTheme.colors.PositiveText
            Warning -> LionTheme.colors.WarningText
            Danger -> LionTheme.colors.NegativeText
        }
}

/** [color] como letra sobre una pieza teñida de él mismo, [times] veces, encima de [base]: se oscurece o se aclara lo que haga falta. */
internal fun inkOnTint(color: Color, tint: Float, base: Color, times: Int = 1): Color =
    color.readableOn((1..times).fold(base.copy(alpha = 1f)) { under, _ -> color.copy(alpha = tint).compositeOver(under) })

/** Un aviso que se queda en la pantalla, junto a lo que explica. [action] dice qué se puede hacer; con [onDismiss] se puede quitar. */
@Composable
fun LionAlert(
    title: String,
    modifier: Modifier = Modifier,
    text: String? = null,
    tone: LionTone = LionTone.Neutral,
    icon: ImageVector = tone.icon,
    action: String? = null,
    onAction: () -> Unit = {},
    onDismiss: (() -> Unit)? = null,
    dismissDescription: String? = null
) {
    val color = tone.color
    Row(
        modifier.fillMaxWidth().clip(LionShapes.Cell).background(color.copy(alpha = LionTheme.tokens.notice.tint)).padding(LionSpace.x14),
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
    ) {
        IconCircle(icon, color = color, size = LionSize.Small)
        Column(Modifier.weight(1f).align(Alignment.CenterVertically), verticalArrangement = Arrangement.spacedBy(LionSpace.x2)) {
            Text(title, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            if (text != null) Text(text, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            if (action != null) Text(
                action, Modifier.pressable(onAction).heightIn(min = LionSize.Small).wrapContentHeight(), style = LionType.control.copy(fontWeight = FontWeight.SemiBold),
                color = inkOnTint(color, LionTheme.tokens.notice.tint, LionTheme.colors.CardBackground)
            )
        }
        if (onDismiss != null) LionIconButton(UiIcons.Close, dismissDescription.orEmpty(), onDismiss, size = LionSize.Small, background = Color.Transparent, tint = LionTheme.colors.TextSecondary)
    }
}

/** Un número o un punto en la esquina de [content]: lo que está sin ver. Al cambiar da un salto; con [text] y [dot] vacíos no hay nada. */
@Composable
fun LionBadge(text: String?, modifier: Modifier = Modifier, dot: Boolean = false, color: Color = LionTheme.colors.DangerFill, content: @Composable () -> Unit) {
    val tokens = LionTheme.tokens.notice
    val motion = LionTheme.tokens.motion
    val shown = text != null || dot
    val scale by animateFloatAsState(if (shown) 1f else 0f, spring(motion.popDamping, motion.popStiffness), label = "badge")
    val jump = remember { Animatable(1f) }
    var last by remember { mutableStateOf(text) }
    LaunchedEffect(text) {
        if (text != null && last != null && text != last) {
            jump.snapTo(1.3f)
            jump.animateTo(1f, spring(motion.popDamping, motion.popStiffness))
        }
        if (shown) last = text
    }
    // Al irse se encoge con lo último que decía
    val label = if (shown) text else last
    Box(modifier) {
        content()
        Box(
            Modifier.align(Alignment.TopEnd).layout { measurable, _ ->
                // Montada sobre la esquina, sin mover lo que lleva debajo
                val placed = measurable.measure(Constraints())
                layout(0, 0) { placed.place(-placed.width * 2 / 3, -placed.height / 3) }
            }.graphicsLayer {
                scaleX = scale * jump.value
                scaleY = scaleX
            }.then(
                if (label == null) Modifier.size(tokens.badgeDot.dp) else Modifier.height(tokens.badge.dp).widthIn(min = tokens.badge.dp)
            ).background(color, CircleShape).padding(horizontal = if (label == null) 0.dp else LionSpace.x4),
            contentAlignment = Alignment.Center
        ) { if (label != null) Text(label, style = LionType.tag, color = contentColorOn(color), maxLines = 1) }
    }
}

/** Un globo con lo que haga falta, junto al botón que lo contiene. Se cierra al tocar fuera. */
@Composable
fun LionPopover(open: Boolean, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) = MenuPopup(open, onDismiss) {
    CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1) {
        Column(
            Modifier.frostPanel(LionShapes.Menu, LionTheme.colors.Menu, elevation = 0.dp).widthIn(max = LionTheme.tokens.notice.bubble.dp)
                .padding(horizontal = LionSpace.x16, vertical = LionSpace.x12),
            content = content
        )
    }
}

/** Una explicación corta en un globo junto a lo que explica. [content] recibe cómo abrirlo. */
@Composable
fun LionTooltip(text: String, modifier: Modifier = Modifier, title: String? = null, content: @Composable (open: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        content { open = true }
        LionPopover(open, { open = false }) {
            if (title != null) Text(title, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
            Text(
                text, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = LionType.secondary,
                color = if (title == null) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary
            )
        }
    }
}

/** El hueco de lo que está cargando, con un brillo que lo recorre. Ponle el tamaño y la forma de lo que va a salir. */
@Composable
fun LionSkeleton(modifier: Modifier = Modifier, shape: Shape = LionShapes.Pill) {
    val tokens = LionTheme.tokens.notice
    val base = LionTheme.colors.TextPrimary.copy(alpha = tokens.skeletonShine)
    val shine = LionTheme.colors.TextPrimary.copy(alpha = tokens.skeletonShine)
    val surface = modifier.clip(shape).background(base)
    if (!LocalMotionEnabled.current) return Box(surface)
    val at by rememberInfiniteTransition(label = "skeleton").animateFloat(
        0f, 1f, infiniteRepeatable(tween(tokens.skeletonMillis, easing = LinearEasing)), label = "skeletonShine"
    )
    Box(surface.drawBehind {
        // Con el mismo ancho en todos los huecos, el brillo los cruza a la vez
        val band = size.height.coerceAtLeast(80.dp.toPx())
        val x = -band + (size.width + band * 2) * at
        drawRect(Brush.linearGradient(listOf(shine.copy(alpha = 0f), shine, shine.copy(alpha = 0f)), Offset(x - band / 2, 0f), Offset(x + band / 2, band / 3)))
    })
}

/** El hueco de una fila de lista: su círculo y sus dos líneas. */
@Composable
fun LionSkeletonRow(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        LionSkeleton(Modifier.size(LionSize.Medium), CircleShape)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LionSkeleton(Modifier.fillMaxWidth(0.62f).height(LionSpace.x14))
            LionSkeleton(Modifier.fillMaxWidth(0.38f).height(LionSpace.x10))
        }
    }
}
