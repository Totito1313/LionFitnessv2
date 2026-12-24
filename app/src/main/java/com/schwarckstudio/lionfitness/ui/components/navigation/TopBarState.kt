package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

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
    val header: TopBarHeader? = null,
    val pinned: PinnedHeader? = null,
    val poster: PosterBar? = null,
    /** Se está eligiendo o moviendo algo: el botón principal de la sección no pinta nada. */
    val hidesAction: Boolean = false
)

/**
 * Un cartel de color que empieza detrás de la barra. Mientras se ve ([isOver]), la barra no lleva fondo ni título, que ya está en el
 * cartel, y sus botones van en blanco.
 */
@Stable
class PosterBar {
    var isOver by mutableStateOf(true)
}

/** Un encabezado bajo la barra que, al desplazar el contenido, ocupa su sitio. */
class TopBarHeader(val state: MorphingHeaderState, val figure: HeaderFigure)

/**
 * Lo que una pantalla deja fijo bajo la barra: unas pestañas, un buscador. Lo dibuja la barra, encima de su fondo:
 * así la lista pasa desenfocada por detrás. [height] es lo que mide, para que la lista empiece debajo.
 */
@Stable
class PinnedHeader internal constructor(estimate: Dp) {
    var height by mutableStateOf(estimate)
        internal set
    internal var content: @Composable () -> Unit by mutableStateOf({})

    /** Cuánto se ha recogido dentro de la barra, de 0 a 1. La lista empieza siempre donde empezaría abierto: así no salta al recogerse. */
    internal var folded: () -> Float by mutableStateOf({ 0f })
}

/** [estimate] vale hasta que se mide: con él la lista no salta al abrir la pantalla. */
@Composable
fun rememberPinnedHeader(estimate: Dp, folded: () -> Float = { 0f }, content: @Composable () -> Unit): PinnedHeader {
    val pinned = remember { PinnedHeader(estimate) }
    SideEffect { pinned.content = content; pinned.folded = folded }
    return pinned
}

@Stable
class TopBarState {
    var content by mutableStateOf<TopBarContent?>(null)
}

val LocalTopBarState = staticCompositionLocalOf<TopBarState> { error("No TopBarState provided") }

/** La pantalla que se está dibujando. Durante una transición hay dos a la vez y solo una es la actual. */
val LocalScreen = staticCompositionLocalOf<Screen> { error("No Screen provided") }

/** Si la pantalla que se está dibujando lleva la isla de navegación debajo. */
val LocalHasIsland = staticCompositionLocalOf { false }

/** Es una sección de la isla y no se llegó desde otra pantalla: no hay a dónde volver. */
@Composable
fun isRootSection(): Boolean = LocalHasIsland.current && LocalNavigator.current.backStack.size == 1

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
    header: TopBarHeader? = null,
    pinned: PinnedHeader? = null,
    poster: PosterBar? = null,
    hidesAction: Boolean = false
) {
    val state = LocalTopBarState.current
    val screen = LocalScreen.current
    val isCurrent = LocalNavigator.current.currentScreen == screen
    val onBack = onBackClick.takeUnless { isRootSection() && !closes }
    SideEffect {
        // Con menú «Más», editar y compartir van dentro: tres botones le quitaban el sitio al título
        val (tucked, shown) = if (menuItems.isEmpty()) emptyList<TopBarAction>() to actions else actions.partition { it.icon == UiIcons.Edit || it.icon == UiIcons.Share }
        if (isCurrent) state.content = TopBarContent(screen, title, subtitle, onBack, closes, shown, tucked.map { TopBarMenuItem(it.label, it.onClick, it.icon) } + menuItems, header, pinned, poster, hidesAction)
    }
}
