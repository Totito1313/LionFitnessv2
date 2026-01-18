package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
// import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import androidx.compose.ui.graphics.drawscope.scale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import com.schwarckstudio.lionfitness.ui.components.navigation.advancedShadow

/**
 * Contextual Navigation Bar (Figma Design)
 * Floating pill with sliding toggle for specific sections.
 */
@Composable
fun ContextualNavBar(
    hazeState: HazeState,
    currentOption: Int,
    options: List<ContextualOption>,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return

    val itemSize = 50.dp
    val gap = 10.dp
    val horizontalPadding = 5.dp
    val verticalPadding = 4.dp
    
    // Calculate total width: (N * itemSize) + ((N - 1) * gap) + (2 * horizontalPadding)
    val totalWidth = (itemSize * options.size) + (gap * (options.size - 1)) + (horizontalPadding * 2)
    val containerHeight = itemSize + (verticalPadding * 2)

    val containerShape = RoundedCornerShape(containerHeight / 2)
    val indicatorShape = RoundedCornerShape(itemSize / 2)
    
    val isBlurEnabled = LionTheme.blurEnabled
    // Consistency Fix: Always use fondoMenus as base, but Transparent if blur is active to let haze effect work.
    // However, haze style uses fondoMenus. To ensure consistency when blur fails or is disabled, we should use fondoMenus (solid/alpha) as fallback.
    // Previous: SurfaceVariant (Solid) vs fondoMenus (Blur tint).
    val backgroundColor = if (isBlurEnabled) Color.Transparent else LionTheme.colors.fondoMenus

    // Outer Box: Handles external modifiers (positioning) and layout inflation (reserving space for shadow)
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
        // Inner Box: The actual component container with definitive size and shadow
        Box(
            modifier = Modifier
                .height(containerHeight)
                .width(totalWidth)
                .advancedShadow(
                    color = LionTheme.colors.ShadowColor,
                    alpha = 0.25f,
                    cornersRadius = containerHeight / 2,
                    shadowBlurRadius = 15.dp,
                    offsetY = 4.dp
                )
        ) {
            // Content Box: Handles clipping, background, and internal content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(containerShape)
                    .then(
                        if (isBlurEnabled) {
                            Modifier.hazeChild(
                                state = hazeState,
                                style = dev.chrisbanes.haze.HazeStyle(
                                    backgroundColor = LionTheme.colors.fondoMenus,
                                    blurRadius = 50.dp,
                                    tint = null
                                )
                            )
                        } else Modifier
                    )
                    .background(backgroundColor)
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                contentAlignment = Alignment.CenterStart
            ) {
                // Sliding Indicator
                // Offset = index * (itemSize + gap)
                val targetOffset by animateDpAsState(
                    targetValue = (itemSize + gap) * currentOption,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "indicator"
                )

                Box(
                    modifier = Modifier
                        .offset(x = targetOffset)
                        .size(itemSize)
                        // Shadow removed to avoid "double shadow" effect with the container
                        .clip(indicatorShape)
                        .background(LionTheme.colors.ActiveItemBackground)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    options.forEachIndexed { index, option ->
                        ContextualIconItem(
                            iconData = option.iconPath,
                            iconVector = option.iconVector,
                            isActive = currentOption == index,
                            onClick = { onOptionSelected(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContextualIconItem(
    iconData: String?,
    iconVector: ImageVector?,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(39.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        val contentColor = if (isActive) LionTheme.colors.TextPrimary else LionTheme.colors.TextPrimary.copy(alpha = 0.5f)
        
        if (iconData != null) {
            DrawSvgPath(
                pathData = iconData,
                color = contentColor,
                viewportWidth = 24f,
                viewportHeight = 24f,
                modifier = Modifier.size(24.dp) // Figma icon size
            )
        } else if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// Helper for drawing SVG paths (copied/adapted from CornerMenu style)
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

data class ContextualOption(
    val iconPath: String? = null,
    val iconVector: ImageVector? = null,
    val label: String = "" // Keep for accessibility/debugging
)

@Preview
@Composable
private fun PreviewContextualDesign() {
    val hazeState = remember { HazeState() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Gray),
        contentAlignment = Alignment.Center
    ) {
        ContextualNavBar(
            hazeState = hazeState,
            currentOption = 0,
            options = listOf(
                ContextualOption(label = "A"),
                ContextualOption(label = "B")
            ),
            onOptionSelected = {}
        )
    }
}
