package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints
import com.schwarckstudio.lionfitness.ui.components.navigation.advancedShadow

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

/**
 * Routine Floating Toolbar
 * FAB-like toolbar for creating Routines (+) and AI Routines (Stars)
 */
@Composable
fun RoutineFloatingToolbar(
    hazeState: HazeState,
    onAddClick: () -> Unit,
    onAiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Dimensions based on ContextualNavBar
    val containerHeight = 58.dp
    val itemSize = 50.dp
    val containerShape = RoundedCornerShape(79.dp)
    val itemShape = RoundedCornerShape(39.dp)
    
    // Icons SVG Paths
    val addIconPath = "M20.375 11.25H12.75V3.625C12.75 3.211 12.414 2.875 12 2.875C11.586 2.875 11.25 3.211 11.25 3.625V11.25H3.625C3.211 11.25 2.875 11.586 2.875 12C2.875 12.414 3.211 12.75 3.625 12.75H11.25V20.375C11.25 20.789 11.586 21.125 12 21.125C12.414 21.125 12.75 20.789 12.75 20.375V12.75H20.375C20.789 12.75 21.125 12.414 21.125 12C21.125 11.586 20.789 11.25 20.375 11.25Z"
    
    // Combined paths for AI icon
    val aiIconPath = "M7.78192 4.4269L8.34692 2.9999C8.41492 2.8669 8.60692 2.8669 8.67492 2.9999L9.23992 4.4269L10.3549 4.9889C10.4899 5.0559 10.4899 5.2469 10.3549 5.3149L9.23992 5.8769L8.67492 7.3039C8.60692 7.4369 8.41492 7.4369 8.34692 7.3039L7.78192 5.8769L6.66692 5.3149C6.53192 5.2469 6.53192 5.0559 6.66692 4.9889L7.78192 4.4269Z " +
            "M17.6091 18.0419L18.1741 16.6139C18.2421 16.4809 18.4341 16.4809 18.5021 16.6139L19.0671 18.0419L20.1821 18.6029C20.3161 18.6709 20.3161 18.8619 20.1821 18.9289L19.0671 19.4909L18.5021 20.9179C18.4341 21.0519 18.2421 21.0519 18.1741 20.9179L17.6091 19.4909L16.4941 18.9289C16.3591 18.8619 16.3591 18.6709 16.4941 18.6029L17.6091 18.0419Z " +
            "M7.64596 8.75803C7.79696 8.45403 8.22296 8.45403 8.37396 8.75803L8.88796 10.092L8.47696 10.302C7.04496 11.054 7.31796 12.454 8.44496 12.95L8.47696 12.967L11.247 14.372L11.274 14.442L9.62596 15.295L8.37396 18.538C8.22296 18.842 7.79696 18.842 7.64596 18.538L6.39396 15.295L3.92396 14.019C3.62496 13.431 3.92396 13.277L6.39396 12.001L7.64596 8.75803Z " +
            "M16.3279 9.46197L14.6339 5.14797C14.4289 4.74397 13.8529 4.74397 13.6479 5.14797L11.9529 9.46197L8.60891 11.159C8.20491 11.363 8.20491 11.94 8.60891 12.145L11.9529 13.842L13.6479 18.156C13.8529 18.56 14.4289 18.56 14.6339 18.156L16.3279 13.842L19.6729 12.145C20.0759 11.94 20.0759 11.363 19.6729 11.159L16.3279 9.46197Z"

    // Figma Colors (Node 112:4197)
    // Figma Colors (Node 112:4197)
    // Gradient: Adapted for Dark Mode via Colors.kt
    val gradientColors = listOf(
        LionTheme.colors.RoutineToolbarGradientStart,
        LionTheme.colors.RoutineToolbarGradientEnd
    )
    val containerBrush = Brush.horizontalGradient(gradientColors)
    
    // Item Background: Adapted via Colors.kt
    val itemBackgroundColor = LionTheme.colors.RoutineToolbarItemBackground

    val isBlurEnabled = LionTheme.blurEnabled
    
    // Outer Box: Layout Inflation
    Box(
        modifier = modifier
            .layout { measurable, constraints ->
                val shadowPadding = 20.dp.roundToPx()
                val placeable = measurable.measure(constraints)
                layout(placeable.width + shadowPadding * 2, placeable.height + shadowPadding * 2) {
                    placeable.place(shadowPadding, shadowPadding)
                }
            }
    ) {
        // Inner Box: Component + Shadow
        Box(
            modifier = Modifier
                .height(containerHeight)
                .width(120.dp)
                .advancedShadow(
                    color = LionTheme.colors.ShadowColor,
                    alpha = 0.25f,
                    cornersRadius = 79.dp / 2, // Explicitly float/radius calculation if needed, 79.dp radius
                    shadowBlurRadius = 15.dp,
                    offsetY = 4.dp
                )
        ) {
            // Content Box
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(containerShape)
                    .then(
                        if (isBlurEnabled) {
                            Modifier.hazeChild(
                                state = hazeState,
                                style = dev.chrisbanes.haze.HazeStyle(
                                    backgroundColor = LionTheme.colors.RoutineToolbarHazeBackground,
                                    blurRadius = 14.dp,
                                    tint = null
                                )
                            )
                        } else {
                            Modifier.background(LionTheme.colors.RoutineToolbarHazeBackground)
                        }
                    )
                    .background(containerBrush)
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Add Button (Left)
                    Box(
                        modifier = Modifier
                            .size(itemSize)
                            .clip(itemShape)
                            .background(itemBackgroundColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = LionTheme.colors.Primary),
                                onClick = onAddClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        DrawSvgPath(
                            pathData = addIconPath,
                            color = LionTheme.colors.TextPrimary,
                            viewportWidth = 24f,
                            viewportHeight = 24f,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // AI Button (Right)
                    Box(
                        modifier = Modifier
                            .size(itemSize)
                            .clip(itemShape)
                            .background(itemBackgroundColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = LionTheme.colors.AccentBlue),
                                onClick = onAiClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        DrawSvgPath(
                            pathData = aiIconPath,
                            color = LionTheme.colors.TextPrimary,
                            viewportWidth = 24f,
                            viewportHeight = 24f,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

// Reusing helper from ContextualNavBar
@Composable
private fun DrawSvgPath(
    pathData: String,
    color: Color,
    viewportWidth: Float,
    viewportHeight: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val path = PathParser().parsePathString(pathData).toPath()
        val scaleX = size.width / viewportWidth
        val scaleY = size.height / viewportHeight
        
        scale(scaleX, scaleY, pivot = Offset.Zero) {
            drawPath(path = path, color = color)
        }
    }
}
