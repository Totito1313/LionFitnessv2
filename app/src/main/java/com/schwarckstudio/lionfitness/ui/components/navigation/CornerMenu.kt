package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.components.kit.FrostMenu
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import dev.chrisbanes.haze.HazeState

/** Lo que no está en la isla, en la esquina de donde sale. */
@Composable
fun CornerMenu(items: List<Destination>, hazeState: HazeState?, onOpen: (Destination) -> Unit, modifier: Modifier = Modifier) {
    val (sections, others) = items.partition { it < Destination.News }
    FrostMenu(modifier.islandShadow(LionShapes.Menu).width(LionTheme.tokens.menu.width.dp), source = hazeState, maxHeight = LocalConfiguration.current.screenHeightDp.dp * MostOfScreen) {
        sections.forEach { MenuRow(it, onOpen) }
        if (sections.isNotEmpty() && others.isNotEmpty()) Hairline(Modifier.padding(horizontal = LionSpace.x12, vertical = LionSpace.x6))
        others.forEach { MenuRow(it, onOpen) }
    }
}

/** Lo que puede llegar a medir: el menú se lee de una vez, sin que lo último quede escondido. */
private const val MostOfScreen = 0.78f

@Composable
private fun MenuRow(destination: Destination, onOpen: (Destination) -> Unit) {
    Row(
        Modifier.pressable({ onOpen(destination) }, scaleDown = LionTheme.tokens.motion.pressWide).fillMaxWidth().heightIn(min = LionSpace.touch).padding(horizontal = LionSpace.x12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
    ) {
        Box(Modifier.size(24.dp)) { DestinationIcon(destination, LionTheme.colors.TextPrimary) }
        Text(destination.label(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
    }
}
