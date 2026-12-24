package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.PlacedBlock
import com.schwarckstudio.lionfitness.domain.logic.moved
import com.schwarckstudio.lionfitness.ui.components.blocks.BlocksViewModel
import com.schwarckstudio.lionfitness.ui.components.blocks.customizeTitle
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.label
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.blocks.waitsForData
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionOrderRows
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadioRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.screens.home.HomeTopPicker
import com.schwarckstudio.lionfitness.ui.screens.home.HomeTopPreview
import com.schwarckstudio.lionfitness.ui.screens.home.HomeViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Qué bloques lleva una pantalla: ordenarlos, quitarlos y volver a ponerlos. */
@Composable
fun CustomizeScreen(page: BlockPage, viewModel: BlocksViewModel = hiltViewModel()) {
    val placed = viewModel.placed(page).collectAsStateWithLifecycle().value
    val navigator = LocalNavigator.current
    var held by rememberSaveable { mutableStateOf<Block?>(null) }
    var isResetting by rememberSaveable { mutableStateOf(false) }
    ConfigureTopBar(stringResource(page.customizeTitle), onBackClick = { navigator.back() })
    if (placed == null) return

    val blocks = placed.map { it.block }
    held?.let { block ->
        placed.firstOrNull { it.block == block }?.let { item -> SizeSheet(item, { viewModel.set(page, BlockLayout.resize(placed, block, it)) }) { held = null } }
    }
    if (isResetting) LionConfirmSheet(
        stringResource(R.string.blocks_reset), stringResource(R.string.blocks_reset_message), stringResource(R.string.blocks_reset),
        { viewModel.set(page, BlockLayout.default(page)); isResetting = false }, { isResetting = false }, icon = UiIcons.Undo, destructive = true
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x22)
    ) {
        if (page == BlockPage.Home) HomeTopSection()
        Text(stringResource(R.string.blocks_hint), Modifier.padding(horizontal = LionSpace.x4), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        if (placed.isNotEmpty()) LionRowGroup(stringResource(R.string.blocks_shown)) {
            LionOrderRows(blocks, { from, to -> viewModel.set(page, placed.moved(from, to)) }) { block, handle ->
                val size = placed.first { it.block == block }.size
                BlockRow(block, waitingNote(block) ?: stringResource(size.label).takeIf { block.sizes.size > 1 }, { held = block }.takeIf { block.sizes.size > 1 }) {
                    LionIconButton(
                        UiIcons.Minus, stringResource(R.string.blocks_remove, stringResource(block.title)),
                        { viewModel.set(page, BlockLayout.remove(placed, block)) }, size = ButtonSize, tint = LionTheme.colors.NegativeText
                    )
                    handle()
                }
            }
        }
        LionRowGroup(stringResource(R.string.blocks_hidden)) {
            val missing = BlockLayout.missing(page, placed)
            missing.forEachIndexed { index, block ->
                if (index > 0) Hairline()
                BlockRow(block, waitingNote(block), null) {
                    LionIconButton(
                        UiIcons.Plus, stringResource(R.string.blocks_add, stringResource(block.title)),
                        { viewModel.set(page, BlockLayout.add(placed, block)) }, size = ButtonSize, tint = LionTheme.colors.AccentText
                    )
                }
            }
            if (missing.isEmpty()) Text(
                stringResource(R.string.blocks_all_shown), Modifier.padding(vertical = LionSpace.x14), style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
        }
        if (placed != BlockLayout.default(page)) {
            LionButton(stringResource(R.string.blocks_reset), { isResetting = true }, Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Undo)
        }
    }
}

/** Cómo se ve lo de arriba de Inicio, en pequeño y al momento. Solo tiene sentido si se sigue un plan. */
@Composable
private fun HomeTopSection(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val plan = state.plan ?: return
    LionRowGroup(stringResource(R.string.home_top)) {
        HomeTopPreview(state.top, plan, Modifier.align(Alignment.CenterHorizontally).padding(vertical = LionSpace.x14))
        HomeTopPicker(state.top, viewModel::setTop, Modifier.padding(bottom = LionSpace.x14))
    }
}

private val ButtonSize = 40.dp

/** De qué tamaño se pone un widget. */
@Composable
private fun SizeSheet(item: PlacedBlock, onSize: (BlockSize) -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = stringResource(item.block.title), subtitle = stringResource(R.string.blocks_size_text)) {
    item.block.sizes.forEach { size -> LionRadioRow(stringResource(size.label), size == item.size, { onSize(size); onDismiss() }) }
}

@Composable
private fun waitingNote(block: Block): String? = if (block.waitsForData) stringResource(R.string.block_with_data) else null

@Composable
private fun BlockRow(block: Block, note: String?, onClick: (() -> Unit)?, trailing: @Composable () -> Unit) {
    LionRow(
        stringResource(block.title), icon = block.icon, subtitle = note, onClick = onClick,
        trailing = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { trailing() } }
    )
}
