package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints
import com.schwarckstudio.lionfitness.ui.components.navigation.advancedShadow
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTextStyles
import com.schwarckstudio.lionfitness.ui.theme.Radius
import com.schwarckstudio.lionfitness.ui.theme.ComponentSize
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild

/**
 * Floating Navigation Bar Component
 * Premium glassmorphism style with real backdrop blur using Haze library
 */
@Composable
fun FloatingNavBar(
    currentScreen: Screen?,
    isMenuOpen: Boolean,
    onNavigate: (Screen) -> Unit,
    onMenuClick: () -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val activeTab = when (currentScreen) {
        is Screen.Home -> 0
        is Screen.Statistics -> 1
        is Screen.Routines, is Screen.Workouts -> 2
        is Screen.BodyMeasurements, is Screen.VisualComposition -> 3
        else -> -1
    }

    val targetIndex = if (isMenuOpen) 4 else activeTab

    val indicatorOffset by animateDpAsState(
        targetValue = (targetIndex * ComponentSize.navItemWidth.value).dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "indicatorOffset"
    )

    val indicatorAlpha by animateFloatAsState(
        targetValue = if (targetIndex != -1) 1f else 0f,
        animationSpec = tween(300),
        label = "indicatorAlpha"
    )

    val shape = RoundedCornerShape(Radius.navBar)

    val isBlurEnabled = LionTheme.blurEnabled
    val bgAlpha = if (isBlurEnabled) 0.5f else 1f
    
    // Outer Box: Handles external modifiers and layout inflation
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
        // Inner Box: Actual component with shadow and size
        Box(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .advancedShadow(
                    color = LionTheme.colors.ShadowColor,
                    alpha = 0.25f,
                    cornersRadius = Radius.navBar,
                    shadowBlurRadius = 15.dp,
                    offsetY = 4.dp
                )
        ) {
            // Content Box: Visuals and interactions
            Box(
                modifier = Modifier
                    .clip(shape)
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
                    .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
                    .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), shape)
            ) {
                // Sliding Active Indicator
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(ComponentSize.navItemWidth)
                            .fillMaxHeight()
                            .alpha(indicatorAlpha)
                            .clip(RoundedCornerShape(Radius.navBar))
                            .background(LionTheme.colors.ActiveItemBackground)
                    )

                    Row(
                        modifier = Modifier.wrapContentSize(),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavItem(
                            label = stringResource(R.string.nav_home),
                            isActive = activeTab == 0 && !isMenuOpen,
                            onClick = { onNavigate(Screen.Home) }
                        ) { color ->
                            DrawSvgPath(
                                pathData = SvgPaths.HOME_VECTOR,
                                color = color,
                                style = "fill_stroke",
                                viewportWidth = 13f,
                                viewportHeight = 15f
                            )
                        }

                        NavItem(
                            label = stringResource(R.string.nav_statistics_short),
                            isActive = activeTab == 1 && !isMenuOpen,
                            onClick = { onNavigate(Screen.Statistics) }
                        ) { color ->
                            DrawSvgPath(SvgPaths.STATS_VECTOR, color, style = "stroke")
                        }

                        NavItem(
                            label = stringResource(R.string.nav_workouts_short),
                            isActive = activeTab == 2 && !isMenuOpen,
                            onClick = { onNavigate(Screen.Workouts) } // Default to Workouts, logic handles switching in NavHost
                        ) { color ->
                            DrawSvgPath(SvgPaths.WORKOUT_VECTOR, color, style = "fill_even_odd")
                        }

                        NavItem(
                            label = stringResource(R.string.nav_measurements_short),
                            isActive = activeTab == 3 && !isMenuOpen,
                            onClick = { onNavigate(Screen.BodyMeasurements) } // Default to Body
                        ) { color ->
                            Box(Modifier.fillMaxSize()) {
                                DrawSvgPath(SvgPaths.MEASURE_FILL, color, style = "fill_even_odd")
                                DrawSvgPath(SvgPaths.MEASURE_STROKE, color, style = "stroke")
                            }
                        }

                        NavItem(
                            label = stringResource(R.string.nav_menu_short),
                            isActive = isMenuOpen,
                            onClick = { onMenuClick() }
                        ) { color ->
                            Box(Modifier.fillMaxSize()) {
                                DrawSvgPath(SvgPaths.MENU_FILL, color, style = "fill")
                                DrawSvgPath(SvgPaths.MENU_STROKE, color, style = "stroke")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable (Color) -> Unit
) {
    Box(
        modifier = Modifier
            .width(ComponentSize.navItemWidth)
            .clip(RoundedCornerShape(Radius.navBar))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(
                vertical = ComponentSize.navItemPaddingVertical,
                horizontal = ComponentSize.navItemPaddingHorizontal
            ),
        contentAlignment = Alignment.Center
    ) {
        // Inactive Content
        AnimatedVisibility(
            visible = !isActive,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.8f),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.8f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(ComponentSize.navItemWidth - 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent(LionTheme.colors.InactiveColor)
                }
                Text(
                    text = label,
                    style = LionTextStyles.NavLabel,
                    color = LionTheme.colors.InactiveColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }

        // Active Content
        AnimatedVisibility(
            visible = isActive,
            enter = fadeIn(tween(400)) + scaleIn(
                initialScale = 0.0f,
                animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(200))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(ComponentSize.navItemWidth - 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent(LionTheme.colors.TextPrimary)
                }
                Text(
                    text = label,
                    style = LionTextStyles.NavLabel,
                    color = LionTheme.colors.TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun DrawSvgPath(
    pathData: String,
    color: Color,
    style: String = "fill",
    strokeWidth: Float = 1.5f,
    viewportWidth: Float = 20f,
    viewportHeight: Float = 20f
) {
    val path = remember(pathData) { SvgPaths.parse(pathData) }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val scaleX = size.width / viewportWidth
        val scaleY = size.height / viewportHeight
        val finalScale = minOf(scaleX, scaleY)
        val translateX = (size.width - (viewportWidth * finalScale)) / 2f
        val translateY = (size.height - (viewportHeight * finalScale)) / 2f

        scale(scale = finalScale, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            translate(left = translateX / finalScale, top = translateY / finalScale) {
                when (style) {
                    "fill" -> drawPath(path, color)
                    "fill_even_odd" -> {
                        path.fillType = PathFillType.EvenOdd
                        drawPath(path, color)
                    }
                    "stroke" -> drawPath(
                        path,
                        color,
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    "fill_stroke" -> {
                        drawPath(path, color)
                        drawPath(
                            path,
                            color,
                            style = Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewFloatingNav() {
    val hazeState = remember { HazeState() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background),
        contentAlignment = Alignment.Center
    ) {
        FloatingNavBar(
            currentScreen = Screen.Home,
            isMenuOpen = false,
            onNavigate = {},
            onMenuClick = {},
            hazeState = hazeState
        )
    }
}
