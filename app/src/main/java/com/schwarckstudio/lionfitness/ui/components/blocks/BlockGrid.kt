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
import androidx.compose.foundation.lazy.grid.LazyGridScope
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockLook
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.lookIn
import com.schwarckstudio.lionfitness.domain.logic.offIn
import com.schwarckstudio.lionfitness.ui.components.kit.HoldToDrag
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.TourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.kit.tourSpot
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalModulesOff
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

/**
 * Una pantalla hecha de bloques, sobre una rejilla de dos columnas. Mantener pulsado levanta un bloque y arrastrarlo lo cambia de sitio;
 * soltarlo sin moverlo saca su hoja: tamaño, variante, moverlo o quitarlo. [hasContent] deja fuera, sin quitarlos, los que
 * ahora no tienen nada que mostrar. [content] recibe el tamaño y la variante con los que hay que dibujarlo.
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
    /** Lo que va detrás de los bloques y no se ordena ni se quita: los que están por encender. */
    after: LazyGridScope.() -> Unit = {},
    /** Si sus variantes se distinguen ahora mismo: con poco que contar, algunos se ven igual en todas. */
    varies: (Block) -> Boolean = { true },
    content: @Composable (block: Block, size: BlockSize, look: BlockLook?) -> Unit
) {
    val placed = viewModel.placed(page).collectAsStateWithLifecycle().value ?: return
    val navigator = LocalNavigator.current
    val haptics = rememberLionHaptics()
    val current by rememberUpdatedState(placed)
    var held by rememberSaveable { mutableStateOf<Block?>(null) }
    val gap = LionTheme.tokens.card.gap.dp
    val off = LocalModulesOff.current
    val shown = BlockLayout.flow(placed.filter { hasContent(it.block) && it.block.offIn(off) == null })
    val sizes = BlockLayout.sizes(shown, placed)
    val seen by rememberUpdatedState(shown)
    val order = rememberReorderableLazyGridState(grid, contentPadding) { from, to ->
        val block = Block.entries.firstOrNull { it.name == from.key } ?: return@rememberReorderableLazyGridState
        val target = Block.entries.firstOrNull { it.name == to.key } ?: return@rememberReorderableLazyGridState
        viewModel.set(page, BlockLayout.move(BlockLayout.follow(current, seen), block, target))
        haptics.tick()
    }

    held?.let { block ->
        val item = shown.find { it.block == block }
        if (item != null) BlockSheet(item, shown.map { it.block }, BlockLayout.follow(placed, shown), { viewModel.set(page, it) }, { held = null }, options[block], varies(block), content)
    }
    // Lo que toca se cuenta aparte, y solo si la persona no lo quitó de Inicio
    val toured = shown.firstOrNull { it.block != Block.HomeToday }?.block
    LazyVerticalGrid(
        GridCells.Fixed(2), modifier.fillMaxSize(), grid, contentPadding,
        verticalArrangement = Arrangement.spacedBy(gap), horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
        itemsIndexed(shown, key = { _, it -> it.block.name }, span = { index, _ -> GridItemSpan(if (sizes[index] == BlockSize.Small) 1 else 2) }) { index, item ->
            ReorderableItem(order, item.block.name) { isLifted ->
                val lift by animateFloatAsState(if (isLifted) 1f else 0f, label = "lift")
                val hold = remember(item.block) { HoldToDrag { held = item.block } }
                Box(
                    (if (item.block == Block.HomeToday) Modifier.tourSpot(TourSpot.Today) else if (item.block == toured) Modifier.tourSpot(TourSpot.Widget) else Modifier).then(enter(item.block))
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
                ) { content(item.block, sizes[index], item.lookIn(sizes[index])) }
            }
        }
        after()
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

val BlockSize.icon: ImageVector get() = when (this) { BlockSize.Small -> UiIcons.SizeSmall; BlockSize.Wide -> UiIcons.SizeWide; BlockSize.Large -> UiIcons.SizeLarge }

@get:StringRes
val BlockSize.label: Int get() = when (this) { BlockSize.Small -> R.string.blocks_small; BlockSize.Wide -> R.string.blocks_wide; BlockSize.Large -> R.string.blocks_large }
