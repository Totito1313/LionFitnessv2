package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen

/** Un botón de la barra superior. [label] lo nombra para el lector de pantalla. */
data class TopBarAction(val label: String, val icon: ImageVector, val onClick: () -> Unit)

/** Una línea del menú "Más" de la barra superior. */
data class TopBarMenuItem(
    val text: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val color: Color = Color.Unspecified
)

data class TopBarContent(
    val screen: Screen,
    val title: String,
    val subtitle: String?,
    val onBack: (() -> Unit)?,
    val closes: Boolean,
    val actions: List<TopBarAction>,
    val menuItems: List<TopBarMenuItem>,
    val header: TopBarHeader? = null
)

/** Un encabezado bajo la barra que, al desplazar el contenido, ocupa su sitio. */
class TopBarHeader(val state: MorphingHeaderState, val figure: HeaderFigure)

@Stable
class TopBarState {
    var content by mutableStateOf<TopBarContent?>(null)
}

val LocalTopBarState = staticCompositionLocalOf<TopBarState> { error("No TopBarState provided") }

/** La pantalla que se está dibujando. Durante una transición hay dos a la vez y solo una es la actual. */
val LocalScreen = staticCompositionLocalOf<Screen> { error("No Screen provided") }

/**
 * Lo que muestra la barra superior en esta pantalla. La que no la configura no la tiene.
 * Con [closes], el botón de la izquierda es una ✕: se abandona algo a medio hacer.
 */
@Composable
fun ConfigureTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    closes: Boolean = false,
    actions: List<TopBarAction> = emptyList(),
    menuItems: List<TopBarMenuItem> = emptyList(),
    header: TopBarHeader? = null
) {
    val state = LocalTopBarState.current
    val screen = LocalScreen.current
    val isCurrent = LocalNavigator.current.currentScreen == screen
    SideEffect {
        if (isCurrent) state.content = TopBarContent(screen, title, subtitle, onBackClick, closes, actions, menuItems, header)
    }
}
