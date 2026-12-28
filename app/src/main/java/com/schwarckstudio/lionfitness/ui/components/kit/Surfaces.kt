package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.components.navigation.softShadow
import com.schwarckstudio.lionfitness.ui.theme.CardShadow
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor

/** Las formas de la app: la tarjeta y la celda que va dentro de ella, un cuadro pequeño, los controles y la píldora. */
object LionShapes {
    val Card: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.card.radius.dp)
    val Cell: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.card.cellRadius.dp)
    val Tile: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.card.tileRadius.dp)
    /** La de una lista. Es una píldora mientras mide dos veces su radio, y al abrirse conserva las esquinas. */
    val RowPill: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.card.pillRadius.dp)
    val Button: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.button.radius.dp)
    val Field: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.field.radius.dp)
    val Sheet: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.sheet.radius.dp)
    val Menu: Shape
        @Composable @ReadOnlyComposable get() = RoundedCornerShape(LionTheme.tokens.menu.radius.dp)
    val Pill: Shape = CircleShape
}

/**
 * La tarjeta: la unidad de casi todas las pantallas. Lo que va dentro es una [LionCell]. Con Frost deja pasar un poco
 * del fondo; una tarjeta con [color] propio lo conserva entero.
 */
@Composable
fun LionCard(
    modifier: Modifier = Modifier,
    shape: Shape = LionShapes.Card,
    color: Color = LionTheme.colors.CardBackground,
    contentPadding: PaddingValues = PaddingValues(LionTheme.tokens.card.padding.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) = Surface(modifier, shape, color, contentPadding, verticalArrangement, horizontalAlignment, onClick, 0.95f, content)

@Composable
private fun Surface(
    modifier: Modifier,
    shape: Shape,
    color: Color,
    contentPadding: PaddingValues,
    verticalArrangement: Arrangement.Vertical,
    horizontalAlignment: Alignment.Horizontal,
    onClick: (() -> Unit)?,
    pressedScale: Float,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LionTheme.tokens.card
    val isCard = color == LionTheme.colors.CardBackground
    val elevation = when (tokens.shadow) {
        CardShadow.None -> 0.dp
        CardShadow.Soft -> 4.dp
        CardShadow.Medium -> 10.dp
    }
    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.pressable(onClick, scaleDown = pressedScale) else Modifier)
            .then(if (isCard && elevation > 0.dp) Modifier.softShadow(shape, elevation * 2.5f, elevation / 2, if (LionTheme.isDark) 0.4f else 0.12f) else Modifier)
            .clip(shape)
            .background(if (isCard && LocalAppearance.current.frost) frostFill() else color)
            .then(if (isCard && tokens.border > 0f) Modifier.border(tokens.border.dp, LionTheme.colors.TextPrimary.copy(alpha = tokens.borderOpacity), shape) else Modifier)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment
    ) {
        // Lo de dentro ya no tiene detrás el color de la pantalla, sino el de esta pieza; un velo deja ver el que ya había
        val behind = if (isCard && LocalAppearance.current.frost) frostFill() else if (color.alpha == 1f) color else LocalEdgeColor.current
        CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1, LocalEdgeColor provides behind) { content() }
    }
}

/** Una cifra, una fila o un bloque dentro de una tarjeta o de una hoja. */
@Composable
fun LionCell(
    modifier: Modifier = Modifier,
    shape: Shape = LionShapes.Cell,
    color: Color = LionTheme.colors.Cell,
    contentPadding: PaddingValues = PaddingValues(LionTheme.tokens.card.cellPadding.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) = Surface(modifier, shape, color, contentPadding, verticalArrangement, horizontalAlignment, onClick, 0.97f, content)

/** El ícono de un elemento: siempre sobre un círculo del color suave de lo que dice. */
@Composable
fun IconCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextPrimary,
    size: Dp = LionSize.Medium,
    background: Color = color.copy(alpha = LionVeil.Soft),
    contentDescription: String? = null
) = IconCircle(size, modifier, color, background) { Icon(icon, contentDescription, tint = it, modifier = Modifier.fillMaxSize()) }

/** El mismo círculo con un dibujo que no es un [ImageVector]: los de la isla. */
@Composable
fun IconCircle(
    size: Dp,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.TextPrimary,
    background: Color = color.copy(alpha = LionVeil.Soft),
    icon: @Composable (Color) -> Unit
) {
    Box(modifier.size(size).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size * 0.5f)) { icon(color) }
    }
}

/** Rótulo en mayúsculas de un campo, una cifra o un grupo. */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = LionTheme.colors.TextTertiary) {
    // Con letra grande se junta un poco: mejor eso que cortar la palabra
    val style = LionType.label.let { if (LocalDensity.current.fontScale > 1.1f) it.copy(letterSpacing = 0.sp) else it }
    Text(text.uppercase(), modifier, color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Título de sección en la letra de títulos, con una acción opcional a la derecha. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LionSpace.x4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = LionType.section,
            color = LionTheme.colors.TextPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        trailing?.invoke(this)
    }
}

/** Una cifra con su rótulo: "VOLUMEN / 4.320 kg". */
@Composable
fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = LionTheme.colors.TextSecondary,
    color: Color = LionTheme.colors.Cell,
    valueStyle: TextStyle = LionType.section,
    shape: Shape = LionShapes.Cell
) {
    // Con letra grande, el sitio del ícono (que es de adorno) y parte del margen son para el rótulo
    val bigText = LocalDensity.current.fontScale > 1.1f
    LionCell(modifier, color = color, shape = shape, contentPadding = PaddingValues(horizontal = if (bigText) LionSpace.x10 else LionSpace.x14, vertical = LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null && !bigText) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(LionIcon.Small))
                Spacer(Modifier.width(LionSpace.x6))
            }
            Eyebrow(label)
        }
        Spacer(Modifier.height(LionSpace.x6))
        Text(
            text = figureWithUnit(value, unit),
            style = valueStyle,
            color = LionTheme.colors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** "4.320 kg": la cifra en la letra de títulos y la unidad pequeña, en la del cuerpo. */
@Composable
fun figureWithUnit(
    value: String,
    unit: String?,
    unitColor: Color = LionTheme.colors.TextSecondary,
    unitSize: TextUnit = LionType.secondary.fontSize
): AnnotatedString {
    val unitStyle = LionType.secondary
    return buildAnnotatedString {
        append(value)
        if (!unit.isNullOrBlank()) {
            withStyle(
                SpanStyle(
                    color = unitColor,
                    fontSize = unitSize,
                    fontFamily = unitStyle.fontFamily,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp
                )
            ) { append(" $unit") }
        }
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LionTheme.colors.Hairline)
    )
}
