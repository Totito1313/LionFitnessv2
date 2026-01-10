package com.schwarckstudio.lionfitness.ui.theme

/**
 * Glass effect modifier - Now deprecated in favor of Haze library.
 * 
 * Use hazeEffect() from dev.chrisbanes.haze for real backdrop blur.
 * This file is kept for backward compatibility if any component still uses it.
 */

// Note: The glass modifier has been replaced by Haze library implementation
// in FloatingNavBar.kt and CornerMenu.kt for real backdrop blur.
// 
// Usage pattern with Haze:
// 1. val hazeState = rememberHazeState()
// 2. Apply .hazeSource(hazeState) to the content to be blurred
// 3. Apply .hazeEffect(state = hazeState, style = HazeDefaults.style(...)) to the blur overlay
