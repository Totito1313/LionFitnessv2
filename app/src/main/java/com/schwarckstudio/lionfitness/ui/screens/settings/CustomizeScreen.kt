package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.lookIn
import com.schwarckstudio.lionfitness.domain.logic.looks
import com.schwarckstudio.lionfitness.domain.logic.moved
import com.schwarckstudio.lionfitness.domain.logic.offIn
import com.schwarckstudio.lionfitness.ui.components.blocks.BlocksViewModel
import com.schwarckstudio.lionfitness.ui.components.blocks.customizeTitle
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.label
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.blocks.waitsForData
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionOrderRows
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.screens.home.HomeTopPicker
import com.schwarckstudio.lionfitness.ui.screens.home.HomeTopPreview
import com.schwarckstudio.lionfitness.ui.screens.home.HomeViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalModulesOff
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Qué bloques lleva una pantalla: ordenarlos, quitarlos y volver a ponerlos. */
@Composable
fun CustomizeScreen(page: BlockPage, viewModel: BlocksViewModel = hiltViewModel()) {
    val placed = viewModel.placed(page).collectAsStateWithLifecycle().value
    val navigator = LocalNavigator.current
    var isResetting by rememberSaveable { mutableStateOf(false) }
    ConfigureTopBar(stringResource(page.customizeTitle), onBackClick = { navigator.back() })
    if (placed == null) return

    val blocks = placed.map { it.block }
    if (isResetting) LionConfirmSheet(
        stringResource(R.string.blocks_reset), stringResource(R.string.blocks_reset_message), stringResource(R.string.blocks_reset),
        { viewModel.set(page, BlockLayout.default(page)); isResetting = false }, { isResetting = false }, icon = UiIcons.Undo, destructive = true
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x22)
    ) {
        if (page == BlockPage.Home) HomeTopSection()
        if (placed.isNotEmpty()) Section(stringResource(R.string.blocks_order), stringResource(R.string.blocks_order_note)) {
            LionOrderRows(blocks, { from, to -> viewModel.set(page, placed.moved(from, to)) }, pills = true) { block, handle ->
                val item = placed.first { it.block == block }
                val size = item.size
                val looks = block.looks(size)
                val look = item.lookIn(size)
                BlockRow(block, look?.let { "${stringResource(size.label)}, ${it.label.lowercase()}" } ?: waitingNote(block) ?: stringResource(size.label).takeIf { block.sizes.size > 1 }, handle) {
                    if (look != null) LionIconButton(UiIcons.Palette, stringResource(R.string.blocks_look_now, stringResource(block.title), look.label), { viewModel.set(page, BlockLayout.restyle(placed, block, looks[(looks.indexOf(look) + 1) % looks.size])) }, size = ButtonSize)
                    if (block.sizes.size > 1) SizeButton(block, size) { viewModel.set(page, BlockLayout.resize(placed, block, it)) }
                    LionIconButton(UiIcons.Eye, stringResource(R.string.blocks_remove, stringResource(block.title)), { viewModel.set(page, BlockLayout.remove(placed, block)) }, size = ButtonSize)
                }
            }
        }
        val missing = BlockLayout.missing(page, placed)
        if (missing.isNotEmpty()) Section(stringResource(R.string.blocks_hidden), missing.size.toString()) {
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                missing.forEach { block ->
                    key(block) {
                        Box(Modifier.alpha(OutOfSight).background(LionTheme.colors.Cell, LionShapes.RowPill)) {
                            BlockRow(block, waitingNote(block), null) {
                                LionIconButton(UiIcons.EyeOff, stringResource(R.string.blocks_add, stringResource(block.title)), { viewModel.set(page, BlockLayout.add(placed, block)) }, size = ButtonSize)
                            }
                        }
                    }
                }
            }
        }
        Text(stringResource(R.string.blocks_hint), Modifier.padding(horizontal = LionSpace.x12), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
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
    Section(stringResource(R.string.home_top), stringResource(R.string.home_top_note)) {
        HomeTopPreview(state.top, plan, Modifier.align(Alignment.CenterHorizontally).padding(vertical = LionSpace.x14))
        HomeTopPicker(state.top, viewModel::setTop, Modifier.padding(bottom = LionSpace.x14))
    }
}

private val ButtonSize = 40.dp

/** Lo que se quitó se ve, pero apagado: está a un toque. */
private const val OutOfSight = 0.7f

@Composable
private fun Section(title: String, note: String, content: @Composable ColumnScope.() -> Unit) = LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x12)) {
    Row(Modifier.fillMaxWidth().padding(start = LionSpace.x6, end = LionSpace.x6, top = LionSpace.x4, bottom = LionSpace.x10), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
        Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
    content()
}

/** Pasa al siguiente tamaño con cada toque: el dibujo dice en cuál está. */
@Composable
private fun SizeButton(block: Block, size: BlockSize, onSize: (BlockSize) -> Unit) {
    val motion = LionTheme.tokens.motion
    val description = stringResource(R.string.blocks_size_now, stringResource(block.title), stringResource(size.label))
    Box(
        Modifier.pressable({ onSize(block.sizes[(block.sizes.indexOf(size) + 1) % block.sizes.size]) }).size(ButtonSize).clip(CircleShape).semantics { contentDescription = description }, contentAlignment = Alignment.Center
    ) {
        AnimatedContent(size, transitionSpec = { (scaleIn(spring(motion.popDamping, motion.popStiffness), 0.5f) + fadeIn(tween(motion.quick))) togetherWith fadeOut(tween(motion.quick)) }, label = "blockSize") {
            Icon(it.icon, null, tint = LionTheme.colors.AccentText, modifier = Modifier.size(LionIcon.Large))
        }
    }
}

@Composable
private fun waitingNote(block: Block): String? = when {
    block.offIn(LocalModulesOff.current) != null -> stringResource(R.string.module_off_note)
    block == Block.HomeYear -> stringResource(R.string.block_year_when)
    block == Block.HomeRecap -> stringResource(R.string.block_recap_when)
    block.waitsForData -> stringResource(R.string.block_with_data)
    else -> null
}

/** Un bloque: su asa, si se puede mover, qué es, y a la derecha lo que se le puede hacer. */
@Composable
private fun BlockRow(block: Block, note: String?, handle: (@Composable () -> Unit)?, trailing: @Composable RowScope.() -> Unit) = Row(
    Modifier.fillMaxWidth().heightIn(min = LionSize.Row).padding(start = LionSpace.x10, end = LionSpace.x8, top = LionSpace.x4, bottom = LionSpace.x4), verticalAlignment = Alignment.CenterVertically
) {
    handle?.invoke()
    IconCircle(block.icon, Modifier.padding(start = LionSpace.x4), color = LionTheme.colors.TextPrimary, size = LionSize.Small)
    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x10)) {
        Text(stringResource(block.title), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (note != null) Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    trailing()
}
