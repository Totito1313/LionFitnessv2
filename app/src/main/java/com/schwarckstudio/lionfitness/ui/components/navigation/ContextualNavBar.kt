package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dev.chrisbanes.haze.HazeState

/** [iconPath] va en una rejilla de 24. [label] lo nombra para el lector de pantalla. */
data class ContextualOption(val label: String, val iconPath: String)

/** La píldora que alterna entre las dos caras de una sección (Entrenos y Rutinas, Medidas y Composición). */
@Composable
fun ContextualNavBar(
    options: List<ContextualOption>,
    selected: Int,
    onSelect: (Int) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val haptics = rememberLionHaptics()
    val island = LionTheme.tokens.island
    val item = DpSize(island.pillItem.dp, (island.rowHeight - island.padding * 2).dp)
    val position by animateFloatAsState(selected.toFloat(), spring(island.damping, island.stiffness), label = "contextual")
    Box(modifier.height(island.rowHeight.dp).glass(hazeState).padding(island.padding.dp)) {
        Box(
            Modifier
                .size(item)
                .graphicsLayer { translationX = position * size.width }
                .background(LionTheme.colors.TextPrimary.copy(alpha = island.indicator), CircleShape)
        )
        Row(Modifier.selectableGroup()) {
            options.forEachIndexed { index, option ->
                val color by animateColorAsState(
                    if (index == selected) LionTheme.colors.TextPrimary else LionTheme.colors.InactiveColor, tween(LionTheme.tokens.motion.short), label = "contextualColor"
                )
                Box(
                    modifier = Modifier
                        .size(item)
                        .selectable(
                            selected = index == selected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                haptics.tick()
                                onSelect(index)
                            }
                        )
                        .semantics { contentDescription = option.label },
                    contentAlignment = Alignment.Center
                ) {
                    DrawSvgPath(option.iconPath, color, Modifier.size(island.icon.dp), viewportWidth = 24f, viewportHeight = 24f)
                }
            }
        }
    }
}
