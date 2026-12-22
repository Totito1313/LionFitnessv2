package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** [label] es lo que se lee en el botón; [description], lo que hace dicho entero. */
class QuickAction(val label: String, val icon: ImageVector, val description: String = label, val onClick: () -> Unit)

/** Lo que más se hace en una pantalla, a mano sobre la isla. Mide lo mismo que la píldora de las caras; [round], solo lleva el ícono. */
@Composable
fun QuickActionButton(action: QuickAction, modifier: Modifier = Modifier, round: Boolean = false) {
    val island = LionTheme.tokens.island
    val motion = LionTheme.tokens.motion
    val ink = LionTheme.colors.OnCta
    Box(
        modifier
            .pressable(action.onClick, haptic = { tap() })
            .semantics { contentDescription = action.description }
            .islandShadow()
            .height(island.rowHeight.dp)
            .widthIn(min = if (round) island.rowHeight.dp else island.pillWidth.dp)
            .clip(CircleShape)
            .background(LionTheme.colors.Cta),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            action,
            transitionSpec = {
                (fadeIn(tween(motion.medium)) + slideInVertically { it / 2 }) togetherWith (fadeOut(tween(motion.short)) + slideOutVertically { -it / 2 }) using SizeTransform(clip = false)
            },
            contentAlignment = Alignment.Center, label = "action", contentKey = { it.label to it.icon.name }
        ) { shown ->
            Row(
                Modifier.padding(horizontal = if (round) 0.dp else LionSpace.x8).clearAndSetSemantics {},
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
            ) {
                Icon(shown.icon, null, tint = ink, modifier = Modifier.size(if (round) island.icon.dp else 20.dp))
                if (!round) Text(shown.label, style = LionType.title, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
