package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

/** El campo de formulario de la app: rótulo arriba, relleno suave y filo al enfocar. */
@Composable
fun LionTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    icon: ImageVector? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    background: Color = LionTheme.colors.CardBackground,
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
            focused -> colors.TextPrimary
            else -> Color.Transparent
        },
        label = "fieldBorder"
    )
    Column(modifier) {
        if (label != null) {
            Eyebrow(label, Modifier.padding(start = 6.dp, bottom = 6.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = LionType.body.copy(color = colors.TextPrimary),
            cursorBrush = SolidColor(colors.TextPrimary),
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
                        .heightIn(min = 54.dp)
                        .clip(LionShapes.Cell)
                        .background(background)
                        .border(1.5.dp, border, LionShapes.Cell)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
                ) {
                    if (icon != null) {
                        Icon(icon, null, tint = colors.TextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                    }
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(placeholder, style = LionType.body, color = colors.TextTertiary, maxLines = if (singleLine) 1 else 3, overflow = TextOverflow.Ellipsis)
                        }
                        inner()
                    }
                    trailing?.invoke()
                }
            }
        )
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error, style = LionType.caption, color = colors.NegativeText, modifier = Modifier.padding(start = 6.dp))
        }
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
    icon: ImageVector? = null,
    background: Color = LionTheme.colors.CardBackground
) {
    val colors = LionTheme.colors
    Column(modifier) {
        Eyebrow(label, Modifier.padding(start = 6.dp, bottom = 6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressable(onClick, scaleDown = 0.98f)
                .heightIn(min = 54.dp)
                .clip(LionShapes.Cell)
                .background(background)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, null, tint = colors.TextSecondary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = value ?: placeholder,
                style = LionType.body,
                color = if (value == null) colors.TextTertiary else colors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(UiIcons.ChevronDown, null, tint = colors.TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}
