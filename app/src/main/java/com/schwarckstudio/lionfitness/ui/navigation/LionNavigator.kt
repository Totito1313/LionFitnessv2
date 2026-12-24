package com.schwarckstudio.lionfitness.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import com.schwarckstudio.lionfitness.service.Door
import com.schwarckstudio.lionfitness.ui.components.navigation.destination
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** El historial de pantallas. La última es la que se ve. */
@Stable
class LionNavigator(initialScreen: Screen) {
    val backStack = mutableStateListOf(initialScreen)

    val currentScreen: Screen get() = backStack.last()

    fun navigate(screen: Screen) {
        if (backStack.last() != screen) backStack.add(screen)
    }

    /**
     * Vuelve a la anterior. Una sección que se quedó sola en el historial vuelve a Inicio, esté o no en la isla: si se la
     * quitó de ella mientras se veía, no habría otra salida. Falso si ya no queda a dónde volver.
     */
    fun back(): Boolean {
        when {
            backStack.size > 1 -> backStack.removeAt(backStack.lastIndex)
            currentScreen != Screen.Home && currentScreen.destination != null -> replace(Screen.Home)
            else -> return false
        }
        return true
    }

    fun replace(screen: Screen) {
        backStack[backStack.lastIndex] = screen
    }

    /** Deja [screen] como única pantalla. La añade antes de quitar las demás: el historial nunca está vacío. */
    fun replaceAll(screen: Screen) {
        backStack.add(screen)
        while (backStack.size > 1) backStack.removeAt(0)
    }
}

@Composable
fun rememberLionNavigator(startDestination: Screen): LionNavigator {
    return rememberSaveable(
        saver = Saver(
            save = { navigator ->
                try {
                    Json.encodeToString(navigator.backStack.toList())
                } catch (e: Exception) {
                    android.util.Log.e("LionNavigator", "Failed to save state", e)
                    null
                }
            },
            restore = { jsonString ->
                try {
                    val restoredStack = Json.decodeFromString<List<Screen>>(jsonString)
                    if (restoredStack.isNotEmpty()) {
                        LionNavigator(restoredStack.first()).apply {
                            backStack.clear()
                            backStack.addAll(restoredStack)
                        }
                    } else {
                        LionNavigator(startDestination)
                    }
                } catch (e: Exception) {
                    android.util.Log.e("LionNavigator", "Failed to restore state", e)
                    LionNavigator(startDestination)
                }
            }
        )
    ) {
        LionNavigator(startDestination)
    }
}

/** Si desde esta pantalla se puede pasar por [door]: no se interrumpe la entrada a la app ni se vuelve a abrir el entrenamiento que ya está a la vista. */
internal fun Screen.lets(door: Door): Boolean = when (this) {
    Screen.GetStarted, Screen.Login, Screen.AuthRouter, Screen.Onboarding, Screen.Welcome, is Screen.WelcomeBack -> false
    Screen.ActiveTraining, is Screen.ActiveWorkout, is Screen.RepeatWorkout -> !door.trains
    else -> true
}
