package com.schwarckstudio.lionfitness.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect

/**
 * Lo que tiene abierto un editor. Los ViewModel de esta app viven tanto como la actividad, así que
 * tienen que empezar limpios cada vez que se abre la pantalla y, a la vez, conservar lo escrito
 * cuando se va a otra a elegir algo. La pantalla que sale lo hace después de que entró la nueva:
 * por eso [close] solo cierra la suya.
 */
class EditorSession(private val clear: () -> Unit) {
    private var open: Screen? = null

    /** True si [screen] se abre de cero; false si solo se vuelve a ella. */
    fun open(screen: Screen): Boolean {
        if (open == screen) return false
        clear()
        open = screen
        return true
    }

    fun close(screen: Screen) {
        if (open != screen) return
        open = null
        clear()
    }
}

/** Abre el editor al mostrarse y lo cierra cuando [screen] ya salió de la pila. */
@Composable
fun EditorSessionEffect(screen: Screen, open: () -> Unit, close: (Screen) -> Unit) {
    val navigator = LocalNavigator.current
    LaunchedEffect(screen) { open() }
    DisposableEffect(screen) {
        onDispose { if (screen !in navigator.backStack) close(screen) }
    }
}
