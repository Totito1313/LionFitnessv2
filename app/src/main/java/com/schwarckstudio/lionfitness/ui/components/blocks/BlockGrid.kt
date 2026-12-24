package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.annotation.StringRes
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.PlacedBlock
import com.schwarckstudio.lionfitness.ui.components.kit.HoldToDrag
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionHeld
import com.schwarckstudio.lionfitness.ui.components.kit.LionHint
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbarDivider
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * Una pantalla hecha de bloques, sobre una rejilla de dos columnas. Mantener pulsado levanta un bloque y arrastrarlo lo cambia de sitio;
 * soltarlo sin moverlo saca lo que se le puede hacer: su tamaño, moverlo o quitarlo. [hasContent] deja fuera, sin quitarlos, los que
 * ahora no tienen nada que mostrar. [content] recibe el tamaño con el que hay que dibujarlo.
 */
@Composable
fun BlockGrid(
    page: BlockPage,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    hasContent: (Block) -> Boolean = { true },
    enter: @Composable (Block) -> Modifier = { Modifier },
    viewModel: BlocksViewModel = hiltViewModel(),
    grid: LazyGridState = rememberLazyGridState(),
    /** Los bloques que tienen algo más que elegir, y qué. */
    options: Map<Block, @Composable ColumnScope.() -> Unit> = emptyMap(),
    content: @Composable (block: Block, size: BlockSize) -> Unit
) {
    val placed = viewModel.placed(page).collectAsStateWithLifecycle().value ?: return
    val navigator = LocalNavigator.current
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(placed)
    var held by remember { mutableStateOf<Block?>(null) }
    var choosing by rememberSaveable { mutableStateOf<Block?>(null) }
    val bounds = remember { mutableMapOf<Block, Rect>() }
    val gap = LionTheme.tokens.card.gap.dp
    val shown = BlockLayout.flow(placed.filter { hasContent(it.block) })
    val sizes = BlockLayout.sizes(shown, placed)
    val seen by rememberUpdatedState(shown)
    val order = rememberReorderableLazyGridState(grid, contentPadding) { from, to ->
        val block = Block.entries.firstOrNull { it.name == from.key } ?: return@rememberReorderableLazyGridState
        val target = Block.entries.firstOrNull { it.name == to.key } ?: return@rememberReorderableLazyGridState
        viewModel.set(page, BlockLayout.move(BlockLayout.follow(current, seen), block, target))
        haptics.tick()
    }

    held?.let { block ->
        val index = shown.indexOfFirst { it.block == block }
        val at = bounds[block]
        if (index >= 0 && at != null) LionHeld(
            at, { held = null }, hint = { LionHint("block_sizes", stringResource(R.string.blocks_hint_title), stringResource(R.string.blocks_hint_text), tail = 0.3f, leavesSeen = true) },
            toolbar = {
                BlockTools(shown[index].copy(size = sizes[index]), shown.map { it.block }, BlockLayout.follow(placed, shown), { viewModel.set(page, it) }, onOptions = { choosing = block }.takeIf { block in options }) { held = null }
            }
            // Es el mismo que ya se estaba viendo: si sus gráficas se dibujaran otra vez desde cero, asomaría vacío
        ) { CompositionLocalProvider(LocalMotionEnabled provides false) { content(block, sizes[index]) } }
    }
    choosing?.let { block -> options[block]?.let { more -> LionSheet({ choosing = null }, title = stringResource(block.title)) { more() } } }
    LazyVerticalGrid(
        GridCells.Fixed(2), modifier.fillMaxSize(), grid, contentPadding,
        verticalArrangement = Arrangement.spacedBy(gap), horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
        itemsIndexed(shown, key = { _, it -> it.block.name }, span = { index, _ -> GridItemSpan(if (sizes[index] == BlockSize.Small) 1 else 2) }) { index, item ->
            ReorderableItem(order, item.block.name) { isLifted ->
                val lift by animateFloatAsState(if (isLifted) 1f else 0f, label = "lift")
                val hold = remember(item.block) { HoldToDrag { held = item.block } }
                Box(
                    enter(item.block)
                        .onGloballyPositioned { bounds[item.block] = it.boundsInWindow() }
                        .graphicsLayer {
                            scaleX = 1f + 0.03f * lift
                            scaleY = scaleX
                        }
                        // Levantado tapa lo de debajo: las tarjetas dejan ver a través
                        .background(LionTheme.colors.Background.copy(alpha = lift), LionShapes.Card)
                        .draggableHandle(
                            onDragStarted = { haptics.threshold() },
                            dragGestureDetector = hold
                        )
                ) { content(item.block, sizes[index]) }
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

/** Lo que se puede hacer con un bloque, en una barra: ponerlo en otro tamaño, moverlo de uno en uno entre los que se ven ([shown]) y quitarlo. */
@Composable
internal fun RowScope.BlockTools(item: PlacedBlock, shown: List<Block>, placed: List<PlacedBlock>, onChange: (List<PlacedBlock>) -> Unit, onOptions: (() -> Unit)? = null, onDone: () -> Unit) {
    val index = shown.indexOf(item.block)
    val block = item.block
    fun moveTo(target: Block) = onChange(BlockLayout.move(placed, block, target))
    @Composable
    fun Tool(icon: ImageVector, label: Int, isOn: Boolean = false, tint: Color = LionTheme.colors.TextPrimary, onClick: () -> Unit) = LionIconButton(
        icon, stringResource(label), { onDone(); onClick() }, Modifier.semantics { selected = isOn }, size = LionSize.Large, background = if (isOn) LionTheme.colors.Primary.copy(alpha = 0.25f) else Color.Transparent, tint = if (isOn) LionTheme.colors.AccentText else tint
    )
    if (block.sizes.size > 1) {
        block.sizes.forEach { size -> Tool(size.icon, size.label, isOn = size == item.size) { onChange(BlockLayout.resize(placed, block, size)) } }
        LionToolbarDivider()
    }
    if (index > 0) Tool(UiIcons.ArrowUp, R.string.order_up) { moveTo(shown[index - 1]) }
    if (index in 0 until shown.lastIndex) Tool(UiIcons.ArrowDown, R.string.order_down) { moveTo(shown[index + 1]) }
    if (onOptions != null) Tool(UiIcons.Settings, R.string.blocks_more_options, onClick = onOptions)
    LionToolbarDivider()
    Tool(UiIcons.Trash, R.string.blocks_take_away, tint = LionTheme.colors.NegativeText) { onChange(BlockLayout.remove(placed, block)) }
}

val BlockSize.icon: ImageVector get() = when (this) { BlockSize.Small -> UiIcons.SizeSmall; BlockSize.Wide -> UiIcons.SizeWide; BlockSize.Large -> UiIcons.SizeLarge }

@get:StringRes
val BlockSize.label: Int get() = when (this) { BlockSize.Small -> R.string.blocks_small; BlockSize.Wide -> R.string.blocks_wide; BlockSize.Large -> R.string.blocks_large }
