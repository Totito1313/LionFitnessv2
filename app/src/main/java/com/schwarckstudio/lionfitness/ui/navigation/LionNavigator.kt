package com.schwarckstudio.lionfitness.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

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
        // Prevent duplicate top navigation if needed, or allow it.
        // Standard behavior: push to stack.
        if (backStack.last() != screen) {
            backStack.add(screen)
        }
    }

    fun back() {
        if (backStack.size > 1) {
            backStack.removeLast()
        }
    }

    fun replace(screen: Screen) {
        if (backStack.isNotEmpty()) {
            backStack.removeLast()
        }
        backStack.add(screen)
    }
    
    // Helper for popUpTo behavior (clearing stack until a specific screen)
    fun popUpTo(screenClass: kotlin.reflect.KClass<out Screen>, inclusive: Boolean) {
        // This is tricky with data objects vs classes.
        // We will simple iterate backwards.
        // Simplified Logic: Remove until we find an instance of the class.
        
        val index = backStack.indexOfLast { it::class == screenClass }
        if (index != -1) {
            val removeStart = if (inclusive) index else index + 1
            if (removeStart < backStack.size) {
                val countToRemove = backStack.size - removeStart
                repeat(countToRemove) {
                    backStack.removeLast()
                }
            }
        }
    }
}

@Composable
fun rememberLionNavigator(startDestination: Screen): LionNavigator {
    return remember { LionNavigator(startDestination) }
}
