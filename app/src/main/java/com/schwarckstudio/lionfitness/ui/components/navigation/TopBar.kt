package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.blurBehind
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

/** Lo que flota abajo en una pantalla: nada, la isla de navegación, o la isla con una fila de botones encima. */
enum class BottomBar { None, Island, IslandAndRow }

/** El aire que deja una pantalla para las barras que flotan encima. La que se pone en la isla deja sitio para ella aunque no lo pida. [pinned] es lo que la barra lleva debajo, fijo. */
@Composable
fun barsPadding(
    bottomBar: BottomBar = BottomBar.None,
    horizontal: Dp = LionTheme.tokens.topBar.side.dp,
    pinned: PinnedHeader? = null
): PaddingValues {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bar = LionTheme.tokens.topBar
    val island = LionTheme.tokens.island
    val floating = when (if (bottomBar == BottomBar.None && LocalHasIsland.current) BottomBar.Island else bottomBar) {
        BottomBar.None -> 0f
        BottomBar.Island -> island.bottom + island.height
        BottomBar.IslandAndRow -> island.bottom + island.height + island.rowGap + island.rowHeight
    }
    return PaddingValues(
        start = horizontal,
        end = horizontal,
        top = top + (bar.height + bar.gap).dp + (pinned?.height ?: 0.dp),
        bottom = bottom + (floating + island.clearance).dp
    )
}

/**
 * La barra superior, la misma para toda la app. Cada pantalla la llena con [ConfigureTopBar]. Con [covering], le pasa contenido por debajo. [sideways] es
 * cuánto está corrida de lado una pantalla, en anchos: su encabezado y lo que lleva fijo van con ella.
 */
@Composable
fun TopBar(
    state: TopBarState, currentScreen: Screen, hazeState: HazeState?, covering: Boolean, modifier: Modifier = Modifier, sideways: (Screen) -> Float = { 0f }
) {
    val content = state.content?.takeIf { it.screen == currentScreen }
    val bar = LionTheme.tokens.topBar
    val motion = LionTheme.tokens.header
    val change = tween<Float>(bar.transition)
    AnimatedVisibility(content != null, modifier, enter = fadeIn(change), exit = fadeOut(change)) {
        val shown = content ?: remember { state.content } ?: return@AnimatedVisibility
        val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val barHeight = bar.height.dp
        val header = shown.header
        val hasBack = shown.onBack != null
        Box(Modifier.fillMaxWidth()) {
            val pinnedHeight by animateDpAsState(shown.pinned?.height ?: 0.dp, tween(bar.transition), label = "pinned")
            // En cuanto algo pasa por debajo, o el encabezado empieza a encogerse, el fondo se alarga y tapa más: la letra de encima tiene que leerse
            val shrinking by remember(header?.state) { derivedStateOf { (header?.state?.offset ?: 0f) > 0f } }
            val busy = shrinking || covering
            val extension by animateDpAsState(if (busy) bar.coveredExtension.dp else 0.dp, tween(bar.transition), label = "coveredExtension")
            val solid = statusBar + barHeight + pinnedHeight + extension
            val covered by animateFloatAsState(if (busy) 1f else 0f, change, label = "covered")
            val material = bar.material.copy(
                tint = lerp(bar.material.tint, maxOf(bar.material.tint, bar.coveredTint), covered),
                blur = lerp(bar.material.blur, maxOf(bar.material.blur, bar.coveredBlur), covered)
            )
            BarBackdrop(hazeState, solid + minOf(bar.gap, bar.material.fade).dp, material)
            if (bar.hairline) Hairline(Modifier.offset(y = solid))
            // El título y los botones se apartan desde que el encabezado empieza a moverse, a la mitad de su paso
            val leaving = Modifier.graphicsLayer {
                val moved = header?.state?.offset ?: 0f
                val over = bar.leaveOver.dp.toPx().coerceAtMost(header?.state?.totalPx ?: 0f)
                alpha = if (over <= 0f) 1f else (1f - moved / over).coerceIn(0f, 1f)
                translationY = -(moved * bar.leaveSpeed).coerceAtMost(over)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = statusBar).height(barHeight).padding(horizontal = bar.side.dp).then(leaving),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val inset by animateDpAsState(if (hasBack) (bar.buttonSize + 10f).dp else 0.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "inset")
                BarTitle(shown.title, shown.subtitle.takeIf { bar.subtitle }, { header?.state?.offset ?: 0f }, Modifier.weight(1f).padding(start = inset + LionSpace.x8))
                BarActions(hazeState, shown.actions, shown.menuItems, menuKey = currentScreen)
            }
            BackButton(
                hazeState, when { !hasBack -> null; shown.closes -> UiIcons.Close; else -> UiIcons.Back },
                { shown.onBack?.invoke() }, leaving.padding(top = statusBar + (barHeight - bar.buttonSize.dp) / 2)
            )
            AnimatedContent(
                targetState = shown,
                transitionSpec = {
                    fadeIn(tween(motion.enter)) + slideInVertically(tween(motion.enter)) { -it / 8 } togetherWith fadeOut(tween(motion.exit)) using null
                },
                contentKey = { it.header?.state },
                label = "header"
            ) { of ->
                val target = of.header
                if (target != null) Box(Modifier.fillMaxWidth().graphicsLayer { translationX = sideways(of.screen) * size.width }) {
                    FigureHeader(
                        target.state, target.figure,
                        Modifier.padding(top = statusBar).offset { IntOffset(0, (barHeight.toPx() - target.state.shiftPx).roundToInt()) }
                    )
                }
            }
            AnimatedContent(
                targetState = shown,
                transitionSpec = {
                    fadeIn(tween(motion.enter)) + slideInVertically(tween(motion.enter)) { -it / 8 } togetherWith fadeOut(tween(motion.exit)) using null
                },
                contentKey = { it.pinned },
                label = "pinned"
            ) { of ->
                val pinned = of.pinned
                if (pinned != null) {
                    val density = LocalDensity.current
                    Box(Modifier.fillMaxWidth().graphicsLayer { translationX = sideways(of.screen) * size.width }.padding(top = statusBar + barHeight).onSizeChanged { pinned.height = with(density) { it.height.toDp() } }) {
                        pinned.content()
                    }
                }
            }
        }
    }
}

/**
 * El título no crece con la letra del teléfono, que ya es grande, y el subtítulo solo hasta donde caben los dos. Con
 * [moved], lo que lleva desplazado el encabezado, el subtítulo se va antes que nada.
 */
@Composable
private fun BarTitle(title: String, subtitle: String?, moved: () -> Float, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val bar = LionTheme.tokens.topBar
    Column(modifier) {
        AnimatedContent(title, transitionSpec = { fadeIn(tween(bar.transition)) togetherWith fadeOut(tween(bar.transition)) }, label = "title") { text ->
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
                Text(
                    text, Modifier.fillMaxWidth().semantics { heading() }, style = LionType.display(bar.titleSize.sp, bar.titleSize.sp * 1.27f),
                    color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        AnimatedVisibility(!subtitle.isNullOrBlank(), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.3f))) {
                Text(
                    subtitle.orEmpty(),
                    Modifier.graphicsLayer { alpha = (1f - moved() / bar.subtitleLeaveOver.dp.toPx().coerceAtLeast(1f)).coerceIn(0f, 1f) },
                    style = LionType.secondary.let { it.copy(fontWeight = FontWeight.Medium, lineHeight = it.fontSize * 1.15f) },
                    color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** El botón de la izquierda entra desde el borde. Lleva aire alrededor para que el fundido no le corte la sombra. */
@Composable
private fun BackButton(hazeState: HazeState?, icon: ImageVector?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val side = LionTheme.tokens.topBar.side.dp
    val motion = LionTheme.tokens.motion
    val slide = LionSpace.x20.let { with(density) { it.roundToPx() } }
    AnimatedContent(
        targetState = icon,
        transitionSpec = {
            fadeIn(tween(motion.short)) + slideInHorizontally(spring(motion.slideDamping, motion.slideStiffness)) { -slide } togetherWith
                fadeOut(tween(motion.short)) + slideOutHorizontally(spring(motion.slideDamping, motion.slideStiffness)) { -slide } using null
        },
        label = "back"
    ) { shown ->
        if (shown != null) {
            Box(modifier.padding(start = side - LionSpace.x2, end = LionSpace.x28, bottom = LionSpace.x28).barGlass(hazeState)) {
                BarIcon(shown, stringResource(if (shown == UiIcons.Close) R.string.content_desc_close else R.string.content_desc_back), onClick)
            }
        }
    }
}

/** Las acciones de la derecha, juntas en una pastilla que se estira o se encoge con las que haya. */
@Composable
private fun BarActions(hazeState: HazeState?, actions: List<TopBarAction>, menuItems: List<TopBarMenuItem>, menuKey: Any) {
    val count = actions.size + if (menuItems.isEmpty()) 0 else 1
    val size = LionTheme.tokens.topBar.buttonSize.dp
    val width by animateDpAsState(size * count, spring(stiffness = Spring.StiffnessMediumLow), label = "actions")
    if (width < 1.dp) return
    Box(Modifier.padding(start = LionSpace.x12).size(width, size).barGlass(hazeState)) {
        Row(Modifier.wrapContentWidth(Alignment.Start, unbounded = true)) {
            actions.forEach { BarIcon(it.icon, it.label, it.onClick) }
            if (menuItems.isNotEmpty()) key(menuKey) { MoreMenu(menuItems) }
        }
    }
}

@Composable
private fun MoreMenu(items: List<TopBarMenuItem>) {
    var open by remember { mutableStateOf(false) }
    Box {
        BarIcon(UiIcons.More, stringResource(R.string.content_desc_more), { open = true })
        BarMenu(items, open, onDismiss = { open = false })
    }
}

@Composable
private fun BarIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    val bar = LionTheme.tokens.topBar
    Box(
        Modifier.size(bar.buttonSize.dp).padding(LionSpace.x4).clip(CircleShape).pressable(onClick, indication = ripple()).semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(bar.buttonIcon.dp)) }
}

/** El fondo de un botón de la barra: desenfoca lo de atrás, con un velo claro y una sombra pareja alrededor. */
@Composable
private fun Modifier.barGlass(hazeState: HazeState?): Modifier {
    val colors = LionTheme.colors
    val bar = LionTheme.tokens.topBar
    val glass = bar.buttonGlass && hazeState != null && LionTheme.blurEnabled
    return softShadow(CircleShape, blur = bar.buttonShadowBlur.dp, offsetY = 0.dp, alpha = bar.buttonShadow)
        .clip(CircleShape)
        .then(if (glass) Modifier.blurBehind(hazeState!!, colors.Background, bar.material.blur.dp, grain = bar.material.grain) else Modifier)
        .background(if (bar.buttonGlass) colors.GlassBackground.copy(alpha = bar.buttonTint) else colors.Neutral)
        .then(if (bar.buttonBorder > 0f) Modifier.border(1.dp, colors.TextPrimary.copy(alpha = bar.buttonBorder), CircleShape) else Modifier)
}
