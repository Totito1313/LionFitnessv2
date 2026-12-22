package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.MenuPopup
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalEdgeColor

/**
 * El menú de los tres puntos de la barra: crece desde la esquina del botón y lo cubre. No lleva Frost, porque cae
 * sobre el título y los degradados de la pantalla.
 */
@Composable
internal fun BarMenu(items: List<TopBarMenuItem>, open: Boolean, onDismiss: () -> Unit) {
    val tokens = LionTheme.tokens.menu
    MenuPopup(open, onDismiss, covering = true) {
        val colors = LionTheme.colors
        val shape = LionShapes.Menu
        CompositionLocalProvider(LocalEdgeColor provides colors.Sheet) {
            Column(
                Modifier.width(tokens.width.dp).clip(shape).background(colors.Sheet)
                    .border(0.5.dp, colors.Separator.copy(alpha = 0.7f), shape)
                    .heightIn(max = tokens.maxHeight.dp).fadingVerticalScroll().padding(vertical = LionSpace.x8)
            ) {
                items.forEach { item ->
                    val tinted = item.color != Color.Unspecified
                    Row(
                        Modifier.pressable({ onDismiss(); item.onClick() }, scaleDown = 1f, indication = ripple())
                            .fillMaxWidth().padding(horizontal = LionSpace.x16, vertical = LionSpace.x12),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
                    ) {
                        if (item.icon != null) Icon(item.icon, null, tint = if (tinted) item.color else colors.TextTertiary, modifier = Modifier.size(LionIcon.Row))
                        Text(item.text, style = LionType.button.copy(fontWeight = FontWeight.Normal), color = if (tinted) item.color else colors.TextPrimary)
                    }
                }
            }
        }
    }
}
