package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que falta para poder guardar, [missing], se dice en el propio botón. Con [onSaveAnd] el botón deja elegir también eso: guardar y ponerlo en marcha. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorScaffold(
    title: String,
    saveText: String,
    missing: String?,
    isSaving: Boolean,
    onSave: () -> Unit,
    onClose: () -> Unit,
    saveAndText: String? = null,
    onSaveAnd: (() -> Unit)? = null,
    content: @Composable BoxScope.(PaddingValues) -> Unit
) {
    ConfigureTopBar(title = title, onBackClick = onClose, closes = true)
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().imePadding()) {
        content(PaddingValues(start = LionSpace.x16, end = LionSpace.x16, top = top + LionTheme.tokens.topBar.height.dp + LionSpace.x20, bottom = bottom + LionSpace.action + LionSpace.x16))
        if (!WindowInsets.isImeVisible) {
            BottomAction(Modifier.align(Alignment.BottomCenter)) {
                if (missing == null && !isSaving && saveAndText != null && onSaveAnd != null) LionSplitButton(saveText, onSave, stringResource(R.string.content_desc_more), Modifier.fillMaxWidth(), fill = true) { close ->
                    LionDropdownMenuItem(saveAndText, { close(); onSaveAnd() }, icon = UiIcons.Play)
                } else LionButton(
                    text = missing ?: saveText,
                    onClick = onSave,
                    enabled = missing == null,
                    loading = isSaving,
                    haptic = { confirm() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** El dibujo y el nombre de lo que se arma, en una píldora. Tocar el dibujo, [mark], deja cambiarle la figura y, con [onColor], el color. */
@Composable
fun PlanIdentity(
    name: String, onNameChange: (String) -> Unit, placeholder: String, iconKey: String?, onIconSelected: (String) -> Unit, modifier: Modifier = Modifier, onColor: (() -> Unit)? = null, mark: @Composable () -> Unit
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val change = stringResource(if (onColor != null) R.string.create_look else R.string.editor_change_icon)
    LionCard(modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(LionSpace.x8)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box {
                Box(Modifier.pressable({ if (onColor != null) menu = true else picking = true }).size(LionSize.Thumb).clip(CircleShape).background(LionTheme.colors.Cell).semantics { contentDescription = change }, contentAlignment = Alignment.Center) { mark() }
                if (onColor != null) LionDropDownMenu(menu, { menu = false }) {
                    LionDropdownMenuItem(stringResource(R.string.routine_color), { menu = false; onColor() }, icon = UiIcons.Palette)
                    LionDropdownMenuItem(stringResource(R.string.create_figure), { menu = false; picking = true }, icon = UiIcons.Barbell)
                }
            }
            BasicTextField(
                name, onNameChange, Modifier.weight(1f).padding(horizontal = LionSpace.x12).focusRequester(focus).semantics { contentDescription = placeholder }, singleLine = true,
                textStyle = LionType.title.copy(color = LionTheme.colors.TextPrimary, fontWeight = FontWeight.Bold), cursorBrush = SolidColor(LionTheme.colors.AccentText),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (name.isEmpty()) Text(placeholder, style = LionType.title.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        inner()
                    }
                }
            )
            LionIconButton(UiIcons.Edit, placeholder, { focus.requestFocus() }, size = LionSize.Large, background = Color.Transparent, tint = LionTheme.colors.TextSecondary)
        }
    }
    if (picking) FigureSheet(iconKey, { onIconSelected(it); picking = false }) { picking = false }
}

@Composable
private fun FigureSheet(iconKey: String?, onPick: (String) -> Unit, onDismiss: () -> Unit) = LionSheet(onDismissRequest = onDismiss, title = stringResource(R.string.editor_icon_title), scrolls = false) {
    val grid = rememberLazyGridState()
    LazyVerticalGrid(
        columns = GridCells.Adaptive(54.dp), modifier = Modifier.heightIn(max = 420.dp).fadingEdges(grid), state = grid, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        gridItems(LionIcons.all.map { it.name to it.drawable }) { (key, resource) ->
            val chosen = key == iconKey
            Box(
                Modifier.pressable({ onPick(key) }).aspectRatio(1f).clip(CircleShape).background(if (chosen) LionTheme.colors.TextPrimary else LionTheme.colors.Cell).semantics { selected = chosen }, contentAlignment = Alignment.Center
            ) { Icon(painterResource(resource), key, tint = if (chosen) LionTheme.colors.Background else LionTheme.colors.TextPrimary, modifier = Modifier.size(LionIcon.Large)) }
        }
    }
}

/** El ícono que eligió la persona para su plan o, si no eligió, el de su tipo. */
@Composable
fun PlanIcon(iconKey: String?, fallback: ImageVector, modifier: Modifier = Modifier, tint: Color = LionTheme.colors.TextPrimary) {
    val resource = iconKey?.let { LionIcons.getDrawableResId(it) }
    if (resource != null) Icon(painterResource(resource), null, tint = tint, modifier = modifier.size(LionIcon.Large))
    else Icon(fallback, null, tint = tint, modifier = modifier.size(LionIcon.Large))
}

/** Algo que se puede sumar a un plan: una rutina a un día o una semana a una fase. */
interface PlanOption {
    val id: String
    val name: String
    val summary: String
}

/** Elegir entre lo que ya existe o crear algo nuevo sin perder lo que se estaba armando. */
@Composable
fun <T : PlanOption> OptionSheet(
    title: String,
    subtitle: String?,
    options: List<T>,
    emptyText: String,
    createText: String,
    onPick: (T) -> Unit,
    onCreate: () -> Unit,
    onDismiss: () -> Unit,
    mark: @Composable (T) -> Unit
) {
    LionSheet(onDismissRequest = onDismiss, title = title, subtitle = subtitle, scrolls = false) {
        if (options.isEmpty()) {
            Text(emptyText, style = LionType.body, color = LionTheme.colors.TextSecondary, modifier = Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x12))
        } else {
            val list = rememberLazyListState()
            LazyColumn(Modifier.heightIn(max = 380.dp).fadingEdges(list), list) {
                items(options, key = { it.id }) { option -> LionRow(option.name, subtitle = option.summary, onClick = { onPick(option) }, leading = { mark(option) }) }
            }
        }
        LionButton(
            text = createText,
            onClick = onCreate,
            icon = UiIcons.Plus,
            style = if (options.isEmpty()) LionButtonStyle.Primary else LionButtonStyle.Secondary,
            modifier = Modifier.padding(top = LionSpace.x10).fillMaxWidth()
        )
    }
}
