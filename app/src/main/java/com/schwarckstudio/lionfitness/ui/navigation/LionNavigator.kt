package com.schwarckstudio.lionfitness.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Manual Navigation Implementation for Type-Safety until Navigation 3 is stable


@Stable
class LionNavigator(initialScreen: Screen) {
    // We use a simple mutable list for the back stack. 
    // In a real app, we might want to wrap this in a SaveableStateHolder.
    // For now, let's keep it simple to prove the migration.
    val backStack = mutableStateListOf<Screen>(initialScreen)

    val currentScreen: Screen
        get() = backStack.last()

    fun navigate(screen: Screen) {
        android.util.Log.d("DEBUG_NAV", "navigate: Adding $screen. Current Stack: ${backStack.map { it::class.simpleName }}")
        // Prevent duplicate top navigation if needed, or allow it.
        // Standard behavior: push to stack.
        if (backStack.last() != screen) {
            backStack.add(screen)
        }
    }

    fun back() {
        android.util.Log.d("DEBUG_NAV", "back: Current Size: ${backStack.size} - Stack: ${backStack.map { it::class.simpleName }}")
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
             android.util.Log.d("DEBUG_NAV", "back: Stack size <= 1, cannot go back.")
        }
    }

    fun replace(screen: Screen) {
        android.util.Log.d("DEBUG_NAV", "replace: Replacing with $screen")
        if (backStack.isNotEmpty()) {
            backStack.removeAt(backStack.lastIndex)
        }
        backStack.add(screen)
    }

    // Safe method to replace the entire stack with a new root
    fun replaceAll(screen: Screen) {
         android.util.Log.d("DEBUG_NAV", "replaceAll: Setting root to $screen")
         backStack.add(screen)
         while (backStack.size > 1) {
             backStack.removeAt(0)
         }
         android.util.Log.d("DEBUG_NAV", "replaceAll: New Stack: ${backStack.map { it::class.simpleName }}")
    }
    
    // Helper for popUpTo behavior (clearing stack until a specific screen)
    fun popUpTo(screenClass: kotlin.reflect.KClass<out Screen>, inclusive: Boolean) {
        android.util.Log.d("DEBUG_NAV", "popUpTo: ${screenClass.simpleName}, inclusive=$inclusive")
        // This is tricky with data objects vs classes.
        // We will simple iterate backwards.
        // Simplified Logic: Remove until we find an instance of the class.
        
        val index = backStack.indexOfLast { it::class == screenClass }
        if (index != -1) {
            val removeStart = if (inclusive) index else index + 1
            if (removeStart < backStack.size) {
                val countToRemove = backStack.size - removeStart
                android.util.Log.d("DEBUG_NAV", "popUpTo: Removing $countToRemove items from index $removeStart")
                repeat(countToRemove) {
                    backStack.removeAt(backStack.lastIndex)
                }
            }
        } else {
             android.util.Log.d("DEBUG_NAV", "popUpTo: Screen not found in stack")
        }
    }
}



@Composable
fun rememberLionNavigator(startDestination: Screen): LionNavigator {
    return rememberSaveable(
        saver = Saver(
            save = { navigator ->
                try {
                    // Serialize the backStack list to a JSON string
                    // We simply encode the list of Screen objects.
                    // Polymorphism is handled by @Serializable on sealed interface.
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
