package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.OpenArrow
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Cuántas de dentro asoman en la píldora de una carpeta. */
private const val Peeks = 3

/** Una carpeta en la lista: las medallas de lo que lleva dentro, unas detrás de otras, y cuántas son. Tocarla enseña sus rutinas debajo. */
@Composable
fun FolderPill(name: String, routines: List<RoutineLook>, open: Boolean, onToggle: () -> Unit, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val state = stringResource(if (open) R.string.folder_open else R.string.folder_closed)
    LionPill(modifier.semantics { stateDescription = state }, onToggle) {
        PillHeader(
            name, pluralStringResource(R.plurals.folder_count, routines.size, routines.size),
            trailing = {
                if (open) LionIconButton(UiIcons.Edit, stringResource(R.string.folder_rename), onEdit, size = LionSize.Medium, background = LionTheme.colors.Cell)
                OpenArrow(open, Modifier.padding(start = LionSpace.x8))
            }
        ) {
            val peeks = routines.take(Peeks)
            val overlap = LionSpace.x14
            Box(Modifier.width(LionSize.Thumb + overlap * (peeks.size - 1))) {
                // La primera, delante
                peeks.indices.reversed().forEach { at -> Box(Modifier.offset(x = overlap * at)) { RoutineMedal(peeks[at], size = LionSize.Thumb) } }
            }
        }
    }
}

/** A qué carpeta va una rutina: una de las que hay, una nueva o ninguna. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FolderSheet(current: String?, folders: List<String>, onChoose: (String?) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    LionSheet(onDismiss, title = stringResource(R.string.folder_move), subtitle = stringResource(R.string.folder_move_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            if (folders.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                folders.forEach { folder -> LionChip(folder, folder == current, { onChoose(folder.takeIf { it != current }) }) }
            }
            NameField(name, { name = it }, stringResource(R.string.folder_new))
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                if (current != null) LionButton(stringResource(R.string.folder_out), { onChoose(null) }, Modifier.weight(1f), LionButtonStyle.Secondary)
                LionButton(stringResource(R.string.common_save), { onChoose(name.trim()) }, Modifier.weight(1f), enabled = name.isNotBlank())
            }
        }
    }
}

/** Cambiarle el nombre a una carpeta o deshacerla: las rutinas se quedan. */
@Composable
fun FolderEditSheet(folder: String, onRename: (String) -> Unit, onUndo: () -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable(folder) { mutableStateOf(folder) }
    LionSheet(onDismiss, title = stringResource(R.string.folder_rename)) {
        NameField(name, { name = it }, stringResource(R.string.folder_name))
        LionButton(stringResource(R.string.common_save), { onRename(name.trim()) }, Modifier.fillMaxWidth().padding(top = LionSpace.x14), enabled = name.isNotBlank())
        LionButton(stringResource(R.string.folder_undo), onUndo, Modifier.fillMaxWidth().padding(top = LionSpace.x4), LionButtonStyle.Ghost)
    }
}

@Composable
private fun NameField(name: String, onChange: (String) -> Unit, label: String) =
    LionTextField(name, { onChange(it.take(LongestName)) }, placeholder = label, icon = UiIcons.Layers, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))

private const val LongestName = 30
