package com.schwarckstudio.lionfitness.ui.components.routines.creation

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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.routines.detail.IconRow
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionIcons
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que falta para poder guardar, o null si ya está todo. Se dice en el propio botón. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorScaffold(
    title: String,
    saveText: String,
    missing: String?,
    isSaving: Boolean,
    onSave: () -> Unit,
    onClose: () -> Unit,
    content: @Composable BoxScope.(PaddingValues) -> Unit
) {
    ConfigureTopBar(title = title, onBackClick = onClose, closes = true)
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().imePadding()) {
        content(PaddingValues(start = LionSpace.x16, end = LionSpace.x16, top = top + LionTheme.tokens.topBar.height.dp + LionSpace.x20, bottom = bottom + LionSpace.action + LionSpace.x16))
        if (!WindowInsets.isImeVisible) {
            BottomAction(Modifier.align(Alignment.BottomCenter)) {
                LionButton(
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

/** El ícono y el nombre: con lo que se reconoce después en la lista. */
@Composable
fun PlanIdentity(
    name: String,
    onNameChange: (String) -> Unit,
    placeholder: String,
    iconKey: String?,
    onIconSelected: (String) -> Unit,
    fallbackIcon: ImageVector,
    modifier: Modifier = Modifier,
    /** El dibujo de lo que se arma, en lugar de su ícono. */
    mark: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val change = stringResource(R.string.editor_change_icon)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Box(
            modifier = Modifier
                .pressable({ picking = true })
                .size(LionSize.Thumb)
                .clip(CircleShape)
                .background(LionTheme.colors.Cell)
                .semantics { contentDescription = change },
            contentAlignment = Alignment.Center
        ) { mark?.invoke() ?: PlanIcon(iconKey, fallbackIcon) }
        LionTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = placeholder,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
    if (picking) {
        LionSheet(onDismissRequest = { picking = false }, title = stringResource(R.string.editor_icon_title), scrolls = false) {
            val grid = rememberLazyGridState()
            LazyVerticalGrid(
                columns = GridCells.Adaptive(54.dp),
                modifier = Modifier.heightIn(max = 420.dp).fadingEdges(grid),
                state = grid,
                horizontalArrangement = Arrangement.spacedBy(LionSpace.x8),
                verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
            ) {
                items(LionIcons.getAllIconResIds()) { (key, resource) ->
                    val chosen = key == iconKey
                    Box(
                        modifier = Modifier
                            .pressable({ onIconSelected(key); picking = false })
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(if (chosen) LionTheme.colors.TextPrimary else LionTheme.colors.Cell)
                            .semantics { selected = chosen },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(resource), key,
                            tint = if (chosen) LionTheme.colors.Background else LionTheme.colors.TextPrimary,
                            modifier = Modifier.size(LionIcon.Large)
                        )
                    }
                }
            }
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
    icon: ImageVector,
    emptyText: String,
    createText: String,
    onPick: (T) -> Unit,
    onCreate: () -> Unit,
    onDismiss: () -> Unit
) {
    LionSheet(onDismissRequest = onDismiss, title = title, subtitle = subtitle, scrolls = false) {
        if (options.isEmpty()) {
            Text(emptyText, style = LionType.body, color = LionTheme.colors.TextSecondary, modifier = Modifier.padding(horizontal = LionSpace.x4, vertical = LionSpace.x12))
        } else {
            val list = rememberLazyListState()
            LazyColumn(Modifier.heightIn(max = 380.dp).fadingEdges(list), list) {
                items(options, key = { it.id }) { option -> IconRow(icon, option.name, option.summary) { onPick(option) } }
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
