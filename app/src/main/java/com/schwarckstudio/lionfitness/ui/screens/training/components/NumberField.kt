package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.util.fitsFigure

/** Lo que se está escribiendo en un [NumberField]. */
@Stable
internal class NumberDraft(text: String) {
    var value by mutableStateOf(TextFieldValue(text))

    /** Pone otra cifra, con el cursor al final. */
    fun put(text: String) {
        value = TextFieldValue(text, TextRange(text.length))
    }
}

/**
 * Una cifra que se escribe. Mientras tiene el foco enseña exactamente lo tecleado: si se volviera a pintar el valor guardado en cada
 * tecla, "72," pasaría a "72" y no habría forma de poner decimales. Al entrar queda todo seleccionado: lo primero que se teclea la reemplaza.
 */
@Composable
internal fun NumberField(
    text: String, draft: NumberDraft, label: String, style: (shown: String) -> TextStyle, onType: (String) -> Unit, modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number, imeAction: ImeAction = ImeAction.Done, readOnly: Boolean = false, onFocus: (Boolean) -> Unit = {},
    decoration: @Composable (isEmpty: Boolean, style: TextStyle, inner: @Composable () -> Unit) -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    LaunchedEffect(focused) {
        if (focused) draft.value = TextFieldValue(text, TextRange(0, text.length))
        onFocus(focused)
    }
    val shown = if (focused) draft.value else TextFieldValue(text)
    val written = style(shown.text)
    BasicTextField(
        value = shown,
        onValueChange = {
            // Una tecla de más no se escribe
            if (!fitsFigure(it.text, keyboardType == KeyboardType.Decimal)) return@BasicTextField
            val typed = it.text != draft.value.text
            draft.value = it
            if (typed) onType(it.text)
        },
        textStyle = written, singleLine = true, readOnly = readOnly, cursorBrush = SolidColor(LionTheme.colors.TextPrimary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction), interactionSource = source,
        modifier = modifier.semantics { contentDescription = label },
        decorationBox = { inner -> decoration(shown.text.isEmpty(), written, inner) }
    )
}
