package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

data class QuickAction(val label: String, val icon: ImageVector, val onClick: () -> Unit)

/** Lo que más se hace en una pantalla, a mano sobre la isla. */
@Composable
fun QuickActionButton(action: QuickAction, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .pressable(action.onClick, haptic = { tap() })
            .islandShadow()
            .height(LionTheme.tokens.island.rowHeight.dp)
            .clip(CircleShape)
            .background(LionTheme.colors.Cta)
            .padding(start = 18.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(action.icon, null, tint = LionTheme.colors.OnCta, modifier = Modifier.size(20.dp))
        Text(
            action.label, style = LionType.title, color = LionTheme.colors.OnCta,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}
