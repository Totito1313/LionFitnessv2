package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Block
import com.schwarckstudio.lionfitness.domain.logic.BlockLayout
import com.schwarckstudio.lionfitness.domain.logic.BlockLook
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.PlacedBlock
import com.schwarckstudio.lionfitness.domain.logic.lookIn
import com.schwarckstudio.lionfitness.domain.logic.looks
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlin.math.min
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay

/**
 * Lo que se le puede hacer a un bloque: cambiar su tamaño, elegir entre sus variantes, moverlo de uno en uno entre los que se ven ([shown])
 * y quitarlo. Se queda abierta al elegir, para probar. [content] lo dibuja, y así cada variante se enseña con los datos de verdad. [more]
 * es lo que solo tiene ese bloque.
 */
@Composable
internal fun BlockSheet(
    item: PlacedBlock, shown: List<Block>, placed: List<PlacedBlock>, onChange: (List<PlacedBlock>) -> Unit, onDismiss: () -> Unit,
    more: (@Composable ColumnScope.() -> Unit)? = null, varies: Boolean = true, content: @Composable (Block, BlockSize, BlockLook?) -> Unit
) = LionSheet(onDismiss, title = stringResource(item.block.title), subtitle = stringResource(R.string.blocks_drag)) {
    val block = item.block
    val looks = if (varies) block.looks(item.size) else emptyList()
    val look = item.lookIn(item.size)
    val index = shown.indexOf(block)
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        // Lo que tiene sus propias opciones ya enseña en ellas cómo queda
        if (block.sizes.size > 1 && (more == null || item.size != BlockSize.Large)) {
            Sample(item.size, SampleTall, Modifier.align(Alignment.CenterHorizontally)) { content(block, item.size, look) }
        }
        if (block.sizes.size > 1) LionTabs(block.sizes.map { stringResource(it.label) }, block.sizes.indexOf(item.size), { onChange(BlockLayout.resize(placed, block, block.sizes[it])) })
        if (looks.isNotEmpty()) Looks(looks, look, item.size, { onChange(BlockLayout.restyle(placed, block, it)) }) { content(block, item.size, it) }
        if (more != null && item.size == BlockSize.Large) Column { more() }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            fun moveTo(target: Block) = onChange(BlockLayout.move(placed, block, target))
            LionButton(stringResource(R.string.order_up), { moveTo(shown[index - 1]) }, Modifier.weight(1f), LionButtonStyle.Secondary, LionButtonSize.Medium, UiIcons.ArrowUp, enabled = index > 0)
            LionButton(stringResource(R.string.order_down), { moveTo(shown[index + 1]) }, Modifier.weight(1f), LionButtonStyle.Secondary, LionButtonSize.Medium, UiIcons.ArrowDown, enabled = index in 0 until shown.lastIndex)
            LionButton(stringResource(R.string.blocks_drop), { onDismiss(); onChange(BlockLayout.remove(placed, block)) }, Modifier.weight(1f), LionButtonStyle.Danger, LionButtonSize.Medium, UiIcons.Trash)
        }
    }
}

private val SampleTall = 176.dp

/** Las variantes de un tamaño, en pequeño y con lo que de verdad enseñarían. */
@Composable
private fun Looks(looks: List<BlockLook>, chosen: BlockLook?, size: BlockSize, onChoose: (BlockLook) -> Unit, content: @Composable (BlockLook) -> Unit) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    // Tres pequeños caben enteros; de los anchos, el tercero asoma y así se sabe que hay más
    val each = if (size == BlockSize.Small) (maxWidth - LionSpace.x8 * 2) / 3 else if (looks.size > 2) maxWidth * 0.44f else (maxWidth - LionSpace.x8) / 2
    Row(Modifier.fadingHorizontalScroll().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        looks.forEachIndexed { index, look ->
            val isChosen = look == chosen
            val ring by animateDpAsState(if (isChosen) RingWide else 0.dp, label = "lookRing")
            Column(
                Modifier.pressable({ onChoose(look) }, role = Role.RadioButton).semantics(mergeDescendants = true) { selected = isChosen; contentDescription = look.label },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)
            ) {
                val scale = (each - RingRoom * 2) / size.width()
                Box(Modifier.then(if (ring > 0.dp) Modifier.border(ring, LionTheme.colors.Primary, RoundedCornerShape(LionTheme.tokens.card.radius.dp * scale + RingRoom)) else Modifier).padding(RingRoom)) {
                    // De una en una: dibujar todas a la vez hacía tartamudear la hoja al subir
                    if (rememberTurn(index)) Sample(size, Dp.Infinity, wide = each - RingRoom * 2) { content(look) } else Spacer(Modifier.size(each - RingRoom * 2, size.height() * scale))
                }
                Text(look.label, Modifier.clearAndSetSemantics { }, if (isChosen) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
        }
    }
}

/** Si ya le toca aparecer a la que hace [index]: con la hoja quieta y dejando un respiro entre una y otra. */
@Composable
private fun rememberTurn(index: Int): Boolean {
    var isTurn by remember { mutableStateOf(false) }
    val rise = LionTheme.tokens.motion.medium
    LaunchedEffect(Unit) {
        delay(rise + index * TurnGap)
        isTurn = true
    }
    return isTurn
}

private const val TurnGap = 50L

private val RingWide = 2.5.dp
private val RingRoom = 5.dp

/** Lo que mide de ancho un bloque de ese tamaño en la pantalla. */
@Composable
private fun BlockSize.width(): Dp {
    val page = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } - LionSpace.x16 * 2
    return if (this == BlockSize.Small) (page - LionTheme.tokens.card.gap.dp) / 2 else page
}

/** Un bloque del tamaño que tiene en la pantalla, encogido hasta caber en [tall] de alto y [wide] de ancho. Solo se mira: ni se toca ni se lee. */
@Composable
private fun Sample(size: BlockSize, tall: Dp, modifier: Modifier = Modifier, wide: Dp = Dp.Infinity, content: @Composable () -> Unit) {
    val own = size.width()
    Box(modifier.clearAndSetSemantics { }) {
        Box(
            Modifier.layout { measurable, room ->
                val width = own.roundToPx()
                val drawn = measurable.measure(Constraints(minWidth = width, maxWidth = width))
                val most = minOf(room.maxWidth, if (wide == Dp.Infinity) Int.MAX_VALUE else wide.roundToPx())
                val scale = min(1f, min(most / width.toFloat(), if (tall == Dp.Infinity) 1f else tall.toPx() / drawn.height))
                layout((width * scale).toInt(), (drawn.height * scale).toInt()) {
                    drawn.placeWithLayer(0, 0) { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0f) }
                }
            }
                // Sobre el fondo de la pantalla: encima de la hoja, su tarjeta no se distinguiría
                .background(LionTheme.colors.Background, LionShapes.Card)
            // Ya se estaba viendo detrás: sin volver a dibujar sus gráficas desde cero
        ) { CompositionLocalProvider(LocalMotionEnabled provides false) { content() } }
        // Tapa lo de dentro sin quedarse con el toque: quien lo enseña decide qué hacer con él
        Box(Modifier.matchParentSize().pointerInput(Unit) { awaitCancellation() })
    }
}
