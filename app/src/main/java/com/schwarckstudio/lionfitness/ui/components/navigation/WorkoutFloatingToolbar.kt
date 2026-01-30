package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

/**
 * Workout Floating Toolbar
 * FAB-like button for starting empty workouts
 * Positioned on the left side of WorkoutsScreen
 */
@Composable
fun WorkoutFloatingToolbar(
    hazeState: HazeState,
    onStartEmptyWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Dimensions
    val containerHeight = 58.dp
    val itemSize = 50.dp
    val containerShape = RoundedCornerShape(79.dp)
    val itemShape = RoundedCornerShape(39.dp)
    
    // Add Icon SVG Path
    val addIconPath = "M20.375 11.25H12.75V3.625C12.75 3.211 12.414 2.875 12 2.875C11.586 2.875 11.25 3.211 11.25 3.625V11.25H3.625C3.211 11.25 2.875 11.586 2.875 12C2.875 12.414 3.211 12.75 3.625 12.75H11.25V20.375C11.25 20.789 11.586 21.125 12 21.125C12.414 21.125 12.75 20.789 12.75 20.375V12.75H20.375C20.789 12.75 21.125 12.414 21.125 12C21.125 11.586 20.789 11.25 20.375 11.25Z"
    
    // Gradient Colors - Use workout-specific accent
    val gradientColors = listOf(
        LionTheme.colors.AccentBlue.copy(alpha = 0.8f),
        LionTheme.colors.Primary.copy(alpha = 0.9f)
    )
    val containerBrush = Brush.horizontalGradient(gradientColors)
    
    // Item Background
    val itemBackgroundColor = LionTheme.colors.RoutineToolbarItemBackground
    
    val isBlurEnabled = LionTheme.blurEnabled
    
    // Outer Box: Layout Inflation for shadow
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
                .width(68.dp)
                .advancedShadow(
                    color = LionTheme.colors.ShadowColor,
                    alpha = 0.25f,
                    cornersRadius = 79.dp / 2,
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
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // Add Button
                Box(
                    modifier = Modifier
                        .size(itemSize)
                        .clip(itemShape)
                        .background(itemBackgroundColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = LionTheme.colors.Primary),
                            onClick = onStartEmptyWorkout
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
            }
        }
    }
}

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
