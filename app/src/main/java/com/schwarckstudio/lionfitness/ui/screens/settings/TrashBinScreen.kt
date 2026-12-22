package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText

/** Lo borrado, por si se borró sin querer. */
@Composable
fun TrashBinScreen(viewModel: TrashBinViewModel = hiltViewModel()) {
    val items = viewModel.items.collectAsStateWithLifecycle().value
    val navigator = LocalNavigator.current
    // Lo que se va a borrar para siempre: uno o todos
    var deleting by remember { mutableStateOf<List<TrashItem>?>(null) }
    ConfigureTopBar(
        stringResource(R.string.trash_title), onBackClick = { navigator.back() },
        menuItems = if (items.isNullOrEmpty()) emptyList() else {
            listOf(TopBarMenuItem(stringResource(R.string.trash_empty_action), { deleting = items }, UiIcons.Trash, LionTheme.colors.NegativeText))
        }
    )
    deleting?.let { targets ->
        LionConfirmSheet(
            title = if (targets.size == 1) stringResource(R.string.trash_delete_title, targets.first().name) else stringResource(R.string.trash_empty_title),
            message = stringResource(R.string.trash_delete_message), confirmText = stringResource(R.string.trash_delete_forever),
            onConfirm = { viewModel.delete(targets); deleting = null }, onDismissRequest = { deleting = null }, icon = UiIcons.Trash, destructive = true
        )
    }
    if (items == null) return
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Trash, stringResource(R.string.trash_none_title), stringResource(R.string.trash_none_message), hero = true)
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = barsPadding(BottomBar.None), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        items(items, key = { it.id }) { item ->
            TrashRow(item, Modifier.animateItem(), { viewModel.restore(item) }, { deleting = listOf(item) })
        }
    }
}

@Composable
private fun TrashRow(item: TrashItem, modifier: Modifier, onRestore: () -> Unit, onDelete: () -> Unit) {
    val kind = stringResource(
        when (item.kind) {
            TrashKind.ROUTINE -> R.string.trash_routine
            TrashKind.WEEKLY -> R.string.trash_weekly
            TrashKind.PROGRAM -> R.string.trash_program
        }
    )
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircle(
                when (item.kind) { TrashKind.ROUTINE -> UiIcons.Barbell; TrashKind.WEEKLY -> UiIcons.Calendar; TrashKind.PROGRAM -> UiIcons.Layers }, size = LionSize.Medium
            )
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(item.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(kind, item.deletedAt?.let { dayText(it, appLocale) }).joinToString("  ·  "),
                    style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            LionButton(stringResource(R.string.trash_restore), onRestore, style = LionButtonStyle.Secondary, size = LionButtonSize.Small)
            LionIconButton(
                UiIcons.Trash, stringResource(R.string.trash_delete_forever), onDelete, Modifier.padding(start = LionSpace.x6), size = LionSize.Small,
                tint = LionTheme.colors.NegativeText
            )
        }
    }
}
