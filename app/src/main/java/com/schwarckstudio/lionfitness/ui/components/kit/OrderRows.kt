package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import sh.calvin.reorderable.ReorderableColumn

/**
 * Las filas de una tarjeta que se ordenan arrastrando su asa. Con el lector de pantalla no se arrastra: cada fila tiene
 * las acciones de subir y bajar.
 */
@Composable
fun <T : Any> LionOrderRows(
    items: List<T>,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Cada fila en su propia píldora, en vez de separadas por una raya. */
    pills: Boolean = false,
    row: @Composable (item: T, handle: @Composable () -> Unit) -> Unit
) {
    val haptics = rememberLionHaptics()
    ReorderableColumn(items, onMove, modifier, onMove = { haptics.tick() }) { index, item, isDragging ->
        key(item) {
            ReorderableItem {
                val lift by animateFloatAsState(if (isDragging) 1f else 0f, label = "lift")
                Column(
                    Modifier
                        .graphicsLayer {
                            scaleX = 1f + 0.02f * lift
                            scaleY = scaleX
                        }
                        .padding(top = if (pills && index > 0) LionSpace.x6 else 0.dp)
                        .background(LionTheme.colors.Cell.copy(alpha = LionTheme.colors.Cell.alpha * if (pills) 1f + lift else lift), if (pills) LionShapes.RowPill else LionShapes.Cell)
                        .semantics(mergeDescendants = true) {}
                        .orderActions(index, items.lastIndex) { onMove(index, it) }
                ) {
                    if (index > 0 && !pills) Hairline()
                    row(item) {
                        Box(Modifier.size(LionSize.Small).draggableHandle(onDragStarted = { haptics.tap() }), contentAlignment = Alignment.Center) {
                            Icon(UiIcons.Drag, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Row))
                        }
                    }
                }
            }
        }
    }
}

/** Lo mismo que arrastrar, para quien usa el lector de pantalla. */
@Composable
fun Modifier.orderActions(index: Int, last: Int, onMove: (to: Int) -> Unit): Modifier {
    val up = stringResource(R.string.order_up)
    val down = stringResource(R.string.order_down)
    return semantics {
        customActions = buildList {
            if (index > 0) add(CustomAccessibilityAction(up) { onMove(index - 1); true })
            if (index < last) add(CustomAccessibilityAction(down) { onMove(index + 1); true })
        }
    }
}
