package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.roundToInt

private const val ITEMS = 5
private const val MENU = 4

/**
 * La isla de navegación. El indicador se desliza de una opción a otra y se estira un poco en el
 * camino. Con [compact] (al bajar por una lista) se encoge para dejar ver el contenido.
 */
@Composable
fun FloatingNavBar(
    currentScreen: Screen?,
    isMenuOpen: Boolean,
    onNavigate: (Screen) -> Unit,
    onMenuClick: () -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val activeTab = when (currentScreen) {
        is Screen.Home -> 0
        is Screen.Statistics -> 1
        is Screen.Routines, is Screen.Workouts -> 2
        is Screen.BodyMeasurements, is Screen.VisualComposition -> 3
        else -> -1
    }
    val island = LionTheme.tokens.island
    val target = if (isMenuOpen) MENU else activeTab
    val position by animateFloatAsState(target.coerceAtLeast(0).toFloat(), spring(island.damping, island.stiffness), label = "indicator")
    val indicatorAlpha by animateFloatAsState(if (target < 0) 0f else 1f, tween(LionTheme.tokens.motion.short), label = "indicatorAlpha")
    val shrink by animateFloatAsState(if (compact && island.shrinks && !isMenuOpen) 1f else 0f, spring(dampingRatio = 0.9f, stiffness = 380f), label = "compact")

    Box(
        modifier
            .graphicsLayer {
                translationX = island.offsetX.dp.toPx()
                scaleX = 1f - island.shrink * shrink
                scaleY = 1f - island.shrink * shrink
                translationY = 5.dp.toPx() * shrink
            }
            .widthIn(max = island.maxWidth.dp)
            .fillMaxWidth()
            .height(island.height.dp)
            .glass(hazeState, RoundedCornerShape((island.roundness * 50).roundToInt()))
            .padding(island.padding.dp)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(1f / ITEMS)
                .graphicsLayer {
                    translationX = position * size.width
                    scaleX = 1f + island.stretch * abs(target - position).coerceAtMost(1f)
                    alpha = indicatorAlpha
                }
                .background(LionTheme.colors.TextPrimary.copy(alpha = island.indicator), RoundedCornerShape((island.roundness * 50).roundToInt()))
        )
        Row(Modifier.fillMaxSize().selectableGroup()) {
            NavItem(stringResource(R.string.nav_home), target == 0, { onNavigate(Screen.Home) }) { color ->
                DrawSvgPath(SvgPaths.HOME_VECTOR, color, style = "fill_stroke", viewportWidth = 13f, viewportHeight = 15f)
            }
            NavItem(stringResource(R.string.nav_statistics_short), target == 1, { onNavigate(Screen.Statistics) }) { color ->
                DrawSvgPath(SvgPaths.STATS_VECTOR, color, style = "stroke")
            }
            NavItem(stringResource(R.string.nav_workouts_short), target == 2, { onNavigate(Screen.Workouts) }) { color ->
                DrawSvgPath(SvgPaths.WORKOUT_VECTOR, color, style = "fill_even_odd")
            }
            NavItem(stringResource(R.string.nav_measurements_short), target == 3, { onNavigate(Screen.BodyMeasurements) }) { color ->
                DrawSvgPath(SvgPaths.MEASURE_FILL, color, style = "fill_even_odd")
                DrawSvgPath(SvgPaths.MEASURE_STROKE, color, style = "stroke")
            }
            NavItem(stringResource(R.string.nav_menu_short), target == MENU, onMenuClick, role = Role.Button) { color ->
                DrawSvgPath(SvgPaths.MENU_FILL, color, style = "fill")
                DrawSvgPath(SvgPaths.MENU_STROKE, color, style = "stroke")
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    role: Role = Role.Tab,
    icon: @Composable (Color) -> Unit
) {
    val haptics = rememberLionHaptics()
    val color by animateColorAsState(if (isActive) LionTheme.colors.TextPrimary else LionTheme.colors.InactiveColor, tween(LionTheme.tokens.motion.short), label = "navColor")
    val pop = remember { Animatable(1f) }
    LaunchedEffect(isActive) {
        if (isActive) {
            pop.snapTo(0.72f)
            pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 420f))
        }
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = isActive,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = role,
                onClick = {
                    haptics.tick()
                    onClick()
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Box(
            Modifier.size(LionTheme.tokens.island.icon.dp).graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
        ) { icon(color) }
        if (LionTheme.tokens.island.labels) Text(label, style = LionType.nav, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Un ícono dibujado desde su trazo SVG, centrado y sin deformarse. */
@Composable
fun DrawSvgPath(
    pathData: String,
    color: Color,
    modifier: Modifier = Modifier.fillMaxSize(),
    style: String = "fill",
    strokeWidth: Float = 1.5f,
    viewportWidth: Float = 20f,
    viewportHeight: Float = 20f
) {
    val path = remember(pathData) {
        SvgPaths.parse(pathData).apply { if (style == "fill_even_odd") fillType = PathFillType.EvenOdd }
    }
    Canvas(modifier) {
        val factor = minOf(size.width / viewportWidth, size.height / viewportHeight)
        val left = (size.width - viewportWidth * factor) / 2f
        val top = (size.height - viewportHeight * factor) / 2f
        translate(left, top) {
            scale(factor, pivot = Offset.Zero) {
                if (style != "stroke") drawPath(path, color)
                if (style == "stroke" || style == "fill_stroke") {
                    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}
