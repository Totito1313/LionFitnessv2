package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/**
 * Lo que se ve cuando no hay nada: qué es este sitio, qué va a aparecer y cómo empezar. [hero] es la
 * versión grande, para cuando ocupa toda la pantalla.
 */
@Composable
fun LionEmpty(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    hero: Boolean = false,
    color: Color = if (hero) LionTheme.colors.AccentText else LionTheme.colors.TextPrimary,
    action: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LionSpace.x24, vertical = if (hero) LionSpace.x24 else LionSpace.x20),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (hero) {
            Box(Modifier.size(160.dp).background(color.copy(alpha = 0.08f), CircleShape), contentAlignment = Alignment.Center) {
                Box(Modifier.size(128.dp).background(color.copy(alpha = 0.13f), CircleShape), contentAlignment = Alignment.Center) {
                    IconCircle(icon, size = 88.dp, color = color, background = LionTheme.colors.Background)
                }
            }
        } else {
            IconCircle(icon, size = LionSize.Tile, color = color)
        }
        Spacer(Modifier.height(if (hero) LionSpace.x24 else LionSpace.x14))
        Text(
            text = title,
            style = if (hero) LionType.figure else LionType.title,
            color = LionTheme.colors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(if (hero) LionSpace.x8 else LionSpace.x4))
        Text(
            text = message,
            style = if (hero) LionType.body else LionType.secondary,
            color = LionTheme.colors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )
        if (action != null) {
            Spacer(Modifier.height(if (hero) LionSpace.x24 else LionSpace.x16))
            action()
        }
    }
}
