package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionGradient
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

private val TabHeight = 36.dp
private val TabSpring = spring<Dp>(dampingRatio = 0.8f, stiffness = 400f)
private val TabColorSpring = spring<Color>(dampingRatio = 0.8f, stiffness = 400f)
private const val TabMinSize = 10f

/**
 * Pestañas a todo el ancho: una píldora se desliza bajo la elegida. Todas llevan el mismo tamaño de letra, el
 * mayor con el que cabe la más larga. Con [gradient] la píldora es de color; si no, del tono de la tarjeta.
 */
@Composable
fun LionTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    gradient: LionGradient? = null
) {
    val colors = LionTheme.colors
    val style = LionType.control.copy(fontWeight = FontWeight.SemiBold)
    BoxWithConstraints(modifier.fillMaxWidth().frostControl(LionShapes.Button).padding(4.dp).selectableGroup()) {
        val width = maxWidth / options.size.coerceAtLeast(1)
        val shared = rememberSharedTextSize(options, style, width - 8.dp)
        val x by animateDpAsState(width * selectedIndex.coerceIn(0, options.lastIndex.coerceAtLeast(0)), TabSpring, label = "tab")
        val start by animateColorAsState(gradient?.start ?: colors.Segment, TabColorSpring, label = "tabStart")
        val end by animateColorAsState(gradient?.end ?: colors.Segment, TabColorSpring, label = "tabEnd")
        Box(
            Modifier.offset(x = x).width(width).height(TabHeight).shadow(2.dp, LionShapes.Pill)
                .background(Brush.horizontalGradient(listOf(start, end)), LionShapes.Pill)
        )
        Row(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val color by animateColorAsState(
                    if (selected) gradient?.onTop ?: colors.TextPrimary else colors.TextSecondary, tween(150), label = "tabText"
                )
                Box(
                    Modifier.weight(1f).height(TabHeight).clip(LionShapes.Pill)
                        .pressable({ if (!selected) onSelect(index) }, scaleDown = 1f, role = Role.Tab, indication = ripple(), haptic = { if (!selected) tick() })
                        .semantics { this.selected = selected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        option, style = style.copy(fontSize = shared, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                        color = color, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** El mayor tamaño, de medio en medio punto, con el que [texts] caben en [width]. */
@Composable
private fun rememberSharedTextSize(texts: List<String>, style: TextStyle, width: Dp): TextUnit {
    val measurer = rememberTextMeasurer()
    val available = with(LocalDensity.current) { width.roundToPx() }
    return remember(texts, style, available) {
        val largest = style.fontSize.value
        generateSequence(largest) { it - 0.5f }.takeWhile { it > TabMinSize }
            .firstOrNull { size -> texts.all { measurer.measure(it, style.copy(fontSize = size.sp), maxLines = 1).size.width <= available } }
            .let { (it ?: TabMinSize).sp }
    }
}

/** Píldora de opción (filtros, selección única o múltiple): con el acento si está elegida, neutra si no. */
@Composable
fun LionChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val colors = LionTheme.colors
    val source = remember { MutableInteractionSource() }
    val background by animateColorAsState(colors.Primary.copy(alpha = if (selected) 1f else 0f), tween(200), label = "chip")
    val content by animateColorAsState(if (selected) colors.OnPrimary else colors.TextPrimary, tween(200), label = "chipText")
    Row(
        modifier = modifier
            .pressable(onClick, source = source, haptic = null)
            .heightIn(min = 32.dp)
            .frostControl(LionShapes.Pill)
            .background(background)
            .focusRing(source, LionShapes.Pill)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .semantics { this.selected = selected },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
    ) {
        if (icon != null) Icon(icon, null, tint = content, modifier = Modifier.size(18.dp).iconGesture(source, icon))
        Text(text, style = LionType.control.copy(letterSpacing = 0.15.sp), color = content, maxLines = 1)
    }
}

/** Un dato corto en una píldora del color de lo que dice ("Intermedio", "En uso"). No es un botón. */
@Composable
fun LionTag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextSecondary,
    icon: ImageVector? = null,
    background: Color = color.copy(alpha = 0.2f)
) {
    Row(
        modifier = modifier
            .heightIn(min = 24.dp)
            .clip(LionShapes.Pill)
            .background(background)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            text = text,
            style = LionType.caption.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.15.sp),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
