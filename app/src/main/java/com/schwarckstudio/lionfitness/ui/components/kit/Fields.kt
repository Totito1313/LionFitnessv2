package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

private val FieldHeight = 52.dp

/**
 * El campo de formulario de la app: rótulo arriba, relleno suave, filo del acento al enfocar (rojo si hay [error]) y
 * la ayuda o el error debajo. [suffix] es la unidad de lo que se escribe; [trailing], un botón.
 */
@Composable
fun LionTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    icon: ImageVector? = null,
    suffix: String? = null,
    help: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    shape: Shape = LionShapes.Field,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: @Composable (() -> Unit)? = null
) {
    val colors = LionTheme.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val border by animateColorAsState(
        when {
            error != null -> colors.NegativeText
            focused -> colors.AccentText
            else -> Color.Transparent
        },
        label = "fieldBorder"
    )
    Column(modifier.alpha(if (enabled) 1f else 0.5f)) {
        if (label != null) {
            Eyebrow(label, Modifier.padding(start = 4.dp, bottom = 8.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = LionType.body.copy(color = colors.TextPrimary),
            cursorBrush = SolidColor(colors.AccentText),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = source,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    if (label != null) contentDescription = label
                    if (error != null) error(error)
                },
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = FieldHeight)
                        .clip(shape)
                        .background(colors.Cell)
                        .border(1.dp, border, shape)
                        .padding(start = 16.dp, end = if (trailing == null) 16.dp else 8.dp),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (icon != null) Icon(icon, null, tint = colors.TextSecondary, modifier = Modifier.size(20.dp))
                    // El margen de arriba y abajo es del texto: así un botón a la derecha no hace crecer el campo
                    Box(Modifier.weight(1f).padding(vertical = 12.dp), contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart) {
                        if (value.isEmpty()) {
                            Text(placeholder, style = LionType.body, color = colors.TextSecondary, maxLines = if (singleLine) 1 else 3, overflow = TextOverflow.Ellipsis)
                        }
                        inner()
                    }
                    if (suffix != null) Text(suffix, style = LionType.body, color = colors.TextSecondary)
                    trailing?.invoke()
                }
            }
        )
        val below = error ?: help
        if (below != null) Text(
            below, style = LionType.caption, color = if (error != null) colors.NegativeText else colors.TextSecondary,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
        )
    }
}

/** Una fila de formulario que abre un selector: "Nivel … Intermedio ⌄". */
@Composable
fun LionPickerField(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val colors = LionTheme.colors
    Column(modifier) {
        Eyebrow(label, Modifier.padding(start = 4.dp, bottom = 8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressable(onClick, scaleDown = 0.98f)
                .heightIn(min = FieldHeight)
                .clip(LionShapes.Field)
                .background(colors.Cell)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, null, tint = colors.TextSecondary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = value ?: placeholder,
                style = LionType.body,
                color = if (value == null) colors.TextSecondary else colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(UiIcons.ChevronDown, null, tint = colors.TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}
