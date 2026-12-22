package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.FrostMenu
import com.schwarckstudio.lionfitness.ui.components.kit.MenuPopup
import com.schwarckstudio.lionfitness.ui.components.kit.onMenu
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** El menú de los tres puntos de la barra: crece desde la esquina del botón y lo cubre. */
@Composable
internal fun BarMenu(items: List<TopBarMenuItem>, open: Boolean, onDismiss: () -> Unit) {
    MenuPopup(open, onDismiss, covering = true) {
        val colors = LionTheme.colors
        FrostMenu(Modifier.width(LionTheme.tokens.menu.width.dp), PaddingValues(vertical = LionSpace.x8)) {
            items.forEach { item ->
                val color = if (item.color == Color.Unspecified) null else item.color.onMenu()
                Row(
                    Modifier.pressable({ onDismiss(); item.onClick() }, scaleDown = 1f, indication = ripple())
                        .fillMaxWidth().padding(horizontal = LionSpace.x16, vertical = LionSpace.x12),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
                ) {
                    if (item.icon != null) Icon(item.icon, null, tint = color ?: colors.TextSecondary.onMenu(), modifier = Modifier.size(LionIcon.Row))
                    Text(item.text, style = LionType.button.copy(fontWeight = FontWeight.Normal), color = color ?: colors.TextPrimary)
                }
            }
        }
    }
}
