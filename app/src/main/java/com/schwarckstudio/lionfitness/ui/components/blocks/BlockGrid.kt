package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.PlacedBlock
import com.schwarckstudio.lionfitness.ui.components.kit.HoldToDrag
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * Una pantalla hecha de bloques. Mantener pulsado levanta un bloque y arrastrarlo lo cambia de sitio; soltarlo sin
 * moverlo abre sus opciones. [hasContent] deja fuera, sin quitarlos, los que ahora no tienen nada que mostrar.
 */
@Composable
fun BlockGrid(
    page: BlockPage,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    hasContent: (Block) -> Boolean = { true },
    enter: @Composable () -> Modifier = { Modifier },
    viewModel: BlocksViewModel = hiltViewModel(),
    grid: LazyGridState = rememberLazyGridState(),
    /** Lo que un bloque añade a sus opciones. */
    options: @Composable ColumnScope.(Block) -> Unit = {},
    content: @Composable (block: Block, half: Boolean) -> Unit
) {
    val placed = viewModel.placed(page).collectAsStateWithLifecycle().value ?: return
    val navigator = LocalNavigator.current
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(placed)
    var held by rememberSaveable { mutableStateOf<Block?>(null) }
    var isDragging by remember { mutableStateOf(false) }
    val gap = LionTheme.tokens.card.gap.dp
    val shown = placed.filter { hasContent(it.block) }
    // Mientras se arrastra nadie se estira: se ve el hueco que se va a llenar
    val halves = if (isDragging) shown.map { it.half } else BlockLayout.halves(shown)
    val order = rememberReorderableLazyGridState(grid, contentPadding) { from, to ->
        val block = Block.entries.firstOrNull { it.name == from.key } ?: return@rememberReorderableLazyGridState
        val target = Block.entries.firstOrNull { it.name == to.key } ?: return@rememberReorderableLazyGridState
        viewModel.set(page, BlockLayout.move(current, block, target))
        haptics.tick()
    }

    held?.let { block ->
        placed.firstOrNull { it.block == block }?.let { BlockSheet(it, placed, shown.map { it.block }, { viewModel.set(page, it) }, options) { held = null } }
    }
    LazyVerticalGrid(
        GridCells.Fixed(2), modifier.fillMaxSize(), grid, contentPadding,
        verticalArrangement = Arrangement.spacedBy(gap), horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
        itemsIndexed(shown, key = { _, it -> it.block.name }, span = { index, _ -> GridItemSpan(if (halves[index]) 1 else 2) }) { index, item ->
            ReorderableItem(order, item.block.name) { isLifted ->
                val lift by animateFloatAsState(if (isLifted) 1f else 0f, label = "lift")
                val hold = remember(item.block) { HoldToDrag { held = item.block } }
                Box(
                    enter()
                        .graphicsLayer {
                            scaleX = 1f + 0.03f * lift
                            scaleY = scaleX
                        }
                        // Levantado tapa lo de debajo: las tarjetas dejan ver a través
                        .background(LionTheme.colors.Background.copy(alpha = lift), LionShapes.Card)
                        .draggableHandle(
                            onDragStarted = { isDragging = true; haptics.threshold() },
                            onDragStopped = { isDragging = false },
                            dragGestureDetector = hold
                        )
                ) { content(item.block, halves[index]) }
            }
        }
        item(key = "customize", span = { GridItemSpan(2) }) {
            if (shown.isEmpty()) {
                LionCard(Modifier.fillMaxWidth()) {
                    LionEmpty(UiIcons.Widgets, stringResource(R.string.blocks_none), stringResource(R.string.blocks_none_message)) {
                        LionButton(stringResource(page.customizeTitle), { navigator.navigate(Screen.Customize(page)) }, icon = UiIcons.Widgets)
                    }
                }
            } else Box(Modifier.fillMaxWidth().padding(top = LionSpace.x4), contentAlignment = Alignment.Center) {
                LionButton(
                    stringResource(page.customizeTitle), { navigator.navigate(Screen.Customize(page)) },
                    style = LionButtonStyle.Secondary, size = LionButtonSize.Small, icon = UiIcons.Widgets
                )
            }
        }
    }
}

/** Un bloque de fila entera: su título y, debajo, su tarjeta. */
@Composable
fun Titled(block: Block, trailing: @Composable (RowScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = LionSpace.x10), verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp)) {
        SectionTitle(stringResource(block.title), trailing = trailing)
        content()
    }
}

/** Lo que se puede hacer con un bloque: su ancho, moverlo de uno en uno entre los que se ven ([shown]) y quitarlo. */
@Composable
internal fun BlockSheet(
    item: PlacedBlock, placed: List<PlacedBlock>, shown: List<Block>, onChange: (List<PlacedBlock>) -> Unit, options: @Composable ColumnScope.(Block) -> Unit = {}, onDismiss: () -> Unit
) {
    val index = shown.indexOf(item.block)
    fun moveTo(target: Block) = onChange(BlockLayout.move(placed, item.block, target))
    LionSheet(onDismiss, title = stringResource(item.block.title), subtitle = stringResource(R.string.blocks_options_note)) {
        options(item.block)
        if (item.block.canBeHalf) LionTabs(
            listOf(stringResource(R.string.blocks_half), stringResource(R.string.blocks_whole)), if (item.half) 0 else 1,
            { onChange(BlockLayout.resize(placed, item.block, it == 0)) }, Modifier.padding(bottom = LionSpace.x8)
        )
        if (index > 0) LionRow(stringResource(R.string.order_up), icon = UiIcons.ArrowUp, onClick = { moveTo(shown[index - 1]) }) {}
        if (index in 0 until shown.lastIndex) LionRow(stringResource(R.string.order_down), icon = UiIcons.ArrowDown, onClick = { moveTo(shown[index + 1]) }) {}
        LionRow(
            stringResource(R.string.blocks_take_away), icon = UiIcons.Minus, color = LionTheme.colors.NegativeText,
            onClick = { onChange(BlockLayout.remove(placed, item.block)); onDismiss() }
        ) {}
    }
}
