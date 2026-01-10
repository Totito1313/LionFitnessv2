package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * LionFitness Design System - Spacing & Dimensions
 * Consistent spacing scale for premium UI
 */
object Spacing {
    // Base spacing scale (4dp increments)
    val none: Dp = 0.dp
    val xxxs: Dp = 2.dp
    val xxs: Dp = 4.dp
    val xs: Dp = 6.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
    val huge: Dp = 40.dp
    val massive: Dp = 48.dp
    
    // Page/Screen padding
    val screenHorizontal: Dp = 16.dp
    val screenVertical: Dp = 12.dp
    
    // Card internal padding
    val cardPadding: Dp = 16.dp
    val cardPaddingSmall: Dp = 12.dp
    
    // Component spacing
    val componentGap: Dp = 12.dp
    val sectionGap: Dp = 24.dp
}

/**
 * Border radius values for consistent rounded corners
 */
object Radius {
    val none: Dp = 0.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp     // Standard cards
    val xxl: Dp = 24.dp
    val xxxl: Dp = 28.dp   // Corner menu
    val pill: Dp = 79.dp   // Navbar, pills
    val circle: Dp = 999.dp
    
    // Specific components
    val card: Dp = 20.dp
    val button: Dp = 25.dp
    val chip: Dp = 16.dp
    val topBarButton: Dp = 25.dp
    val navBar: Dp = 79.dp
    val cornerMenu: Dp = 28.dp
}

/**
 * Elevation/Shadow values
 */
object Elevation {
    val none: Dp = 0.dp
    val xs: Dp = 2.dp
    val sm: Dp = 4.dp
    val md: Dp = 8.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    
    // Specific components
    val card: Dp = 4.dp
    val navBar: Dp = 16.dp
    val topBarButton: Dp = 8.dp
    val cornerMenu: Dp = 8.dp
    val floatingButton: Dp = 12.dp
}

/**
 * Icon sizes
 */
object IconSize {
    val xs: Dp = 16.dp
    val sm: Dp = 20.dp
    val md: Dp = 24.dp
    val lg: Dp = 32.dp
    val xl: Dp = 40.dp
    val xxl: Dp = 48.dp
    
    // Specific components
    val navItem: Dp = 24.dp
    val topBarAction: Dp = 24.dp
    val menuItem: Dp = 24.dp
}

/**
 * Component-specific dimensions
 */
object ComponentSize {
    // Navigation
    val navBarHeight: Dp = 60.dp
    val navItemWidth: Dp = 72.dp
    val navItemPaddingVertical: Dp = 6.dp
    val navItemPaddingHorizontal: Dp = 4.dp
    
    // TopBar
    val topBarHeight: Dp = 74.dp
    val topBarButtonSize: Dp = 50.dp
    val topBarPaddingHorizontal: Dp = 18.dp
    val topBarPaddingVertical: Dp = 12.dp
    
    // Cards
    val cardMinHeight: Dp = 80.dp
    val smartThingsCardHeight: Dp = 85.5.dp
    val heatMapHeight: Dp = 278.dp
    val weeklyRoutineCardHeight: Dp = 180.dp
    
    // Corner Menu
    val cornerMenuWidth: Dp = 220.dp
    val cornerMenuItemPaddingVertical: Dp = 4.dp
    val cornerMenuItemPaddingHorizontal: Dp = 9.dp
    
    // Buttons
    val buttonHeight: Dp = 48.dp
    val buttonHeightSmall: Dp = 36.dp
    val fabSize: Dp = 56.dp
    val fabSizeMini: Dp = 40.dp
    
    // Chips
    val chipHeight: Dp = 32.dp
    val chipPaddingHorizontal: Dp = 12.dp
    val chipPaddingVertical: Dp = 6.dp
    
    // Touch targets (accessibility)
    val minTouchTarget: Dp = 48.dp
}
