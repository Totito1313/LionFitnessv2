package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance

/** Las formas de la app: la tarjeta y la celda que va dentro de ella, un cuadro pequeño, los controles y la píldora. */
object LionShapes {
    val Card = RoundedCornerShape(28.dp)
    val Cell = RoundedCornerShape(28.dp)
    val Tile = RoundedCornerShape(18.7.dp)
    val Button = RoundedCornerShape(24.dp)
    val Field = RoundedCornerShape(12.dp)
    val Pill = RoundedCornerShape(50)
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
    contentPadding: PaddingValues = PaddingValues(16.dp),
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
    val frost = LocalAppearance.current.frost && color == LionTheme.colors.CardBackground
    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.pressable(onClick, scaleDown = pressedScale) else Modifier)
            .clip(shape)
            .background(if (frost) color.copy(alpha = frostAlpha(FrostLevel.Control)) else color)
            .padding(contentPadding),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment
    ) {
        CompositionLocalProvider(LocalCardDepth provides LocalCardDepth.current + 1) { content() }
    }
}

/** Una cifra, una fila o un bloque dentro de una tarjeta o de una hoja. */
@Composable
fun LionCell(
    modifier: Modifier = Modifier,
    shape: Shape = LionShapes.Cell,
    color: Color = LionTheme.colors.Cell,
    contentPadding: PaddingValues = PaddingValues(12.dp),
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
    size: Dp = 40.dp,
    background: Color = color.copy(alpha = 0.12f),
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = color, modifier = Modifier.size(size * 0.5f))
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
            .padding(horizontal = 4.dp),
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
    valueStyle: TextStyle = LionType.display(androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)),
    shape: Shape = LionShapes.Cell
) {
    // Con letra grande, el sitio del ícono (que es de adorno) y parte del margen son para el rótulo
    val bigText = LocalDensity.current.fontScale > 1.1f
    LionCell(modifier, color = color, shape = shape, contentPadding = PaddingValues(horizontal = if (bigText) 10.dp else 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null && !bigText) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
            }
            Eyebrow(label)
        }
        Spacer(Modifier.height(6.dp))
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
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    letterSpacing = androidx.compose.ui.unit.TextUnit(0f, androidx.compose.ui.unit.TextUnitType.Sp)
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
