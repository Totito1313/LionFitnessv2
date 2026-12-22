package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.geometry.Size
import com.schwarckstudio.lionfitness.ui.components.kit.BackdropPainter
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.key
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.roundToInt

internal val BarHeight = 64.dp

/** Lo que flota abajo en una pantalla: nada, la isla de navegación, o la isla con una fila de botones encima. */
enum class BottomBar(val space: Dp) { None(28.dp), Island(104.dp), IslandAndRow(172.dp) }

/** El aire que deja una pantalla para las barras que flotan encima. */
@Composable
fun barsPadding(bottomBar: BottomBar = BottomBar.None, horizontal: Dp = 16.dp, extraTop: Dp = 0.dp): PaddingValues {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(
        start = horizontal,
        end = horizontal,
        top = top + BarHeight + 8.dp + extraTop,
        bottom = bottom + bottomBar.space
    )
}

/** La barra superior, la misma para toda la app. Cada pantalla la llena con [ConfigureTopBar]. */
@Composable
fun TopBar(state: TopBarState, currentScreen: Screen, hazeState: HazeState?, backdrop: BackdropPainter, modifier: Modifier = Modifier) {
    val content = state.content?.takeIf { it.screen == currentScreen }
    AnimatedVisibility(content != null, modifier, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
        val shown = content ?: remember { state.content } ?: return@AnimatedVisibility
        Box(Modifier.fillMaxWidth()) {
            val fade = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + BarHeight + 14.dp
            val header = shown.header
            val density = LocalDensity.current
            EdgeFade(
                hazeState, { fade + with(density) { (header?.state?.extraPx ?: 0f).toDp() } }, fromTop = true, backdrop = backdrop,
                // Con el encabezado abierto no hay nada debajo que tapar: se ve el fondo tal cual
                veil = { VeilAlpha * (header?.state?.risen ?: 1f) }
            )
            // El título se aparta mientras el encabezado sube a su sitio
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().height(BarHeight).padding(horizontal = 16.dp).graphicsLayer {
                    val risen = header?.state?.risen ?: 0f
                    alpha = (1f - risen * 1.6f).coerceIn(0f, 1f)
                    translationY = -risen * 18.dp.toPx()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    shown.onBack != null,
                    enter = fadeIn() + expandHorizontally(clip = false),
                    exit = fadeOut() + shrinkHorizontally(clip = false)
                ) {
                    GlassButtons(hazeState, Modifier.padding(end = 12.dp)) {
                        GlassIcon(
                            icon = if (shown.closes) UiIcons.Close else UiIcons.Back,
                            label = stringResource(if (shown.closes) R.string.content_desc_close else R.string.content_desc_back),
                            onClick = { shown.onBack?.invoke() }
                        )
                    }
                }
                AnimatedContent(
                    targetState = Title(shown.title, shown.subtitle, large = shown.onBack == null),
                    transitionSpec = { fadeIn(tween(220, delayMillis = 60)) togetherWith fadeOut(tween(120)) },
                    modifier = Modifier.weight(1f),
                    label = "title"
                ) { TitleBlock(it) }
                if (shown.actions.isNotEmpty() || shown.menuItems.isNotEmpty()) {
                    GlassButtons(hazeState, Modifier.padding(start = 12.dp)) {
                        shown.actions.forEach { GlassIcon(it.icon, it.label, it.onClick) }
                        if (shown.menuItems.isNotEmpty()) key(currentScreen) { MoreMenu(shown.menuItems) }
                    }
                }
            }
            AnimatedContent(
                targetState = header,
                transitionSpec = { fadeIn(tween(220, delayMillis = 60)) togetherWith fadeOut(tween(120)) using null },
                contentKey = { it?.state },
                label = "header"
            ) { target ->
                if (target != null) {
                    FigureHeader(
                        target.state, target.figure,
                        Modifier.statusBarsPadding().offset { IntOffset(0, (BarHeight.toPx() - target.state.shiftPx).roundToInt()) }
                    )
                }
            }
        }
    }
}

private data class Title(val text: String, val subtitle: String?, val large: Boolean)

@Composable
private fun TitleBlock(title: Title) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = title.text,
            style = if (title.subtitle != null) LionType.display(21.sp, 26.sp)
            else if (title.large) LionType.display(30.sp, 36.sp) else LionType.display(25.sp, 30.sp),
            color = LionTheme.colors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
        if (title.subtitle != null) {
            Text(
                title.subtitle, style = LionType.secondary, color = LionTheme.colors.TextSecondary,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MoreMenu(items: List<TopBarMenuItem>) {
    var open by remember { mutableStateOf(false) }
    Box {
        GlassIcon(UiIcons.More, stringResource(R.string.content_desc_more), { open = true })
        LionDropDownMenu(expanded = open, onDismissRequest = { open = false }) {
            items.forEach { item ->
                val tinted = item.color != Color.Unspecified
                LionDropdownMenuItem(
                    text = item.text,
                    icon = item.icon,
                    textColor = if (tinted) item.color else LionTheme.colors.TextPrimary,
                    iconColor = if (tinted) item.color else LionTheme.colors.TextSecondary,
                    onClick = {
                        open = false
                        item.onClick()
                    }
                )
            }
        }
    }
}

/** Lo que tapa el velo de una barra: con menos se lee por detrás del título, con más no se ve el desenfoque. */
private const val VeilAlpha = 0.84f

/**
 * El desvanecido detrás de las barras: el contenido se desenfoca y se apaga hacia el borde, sin una
 * línea que diga dónde empieza la barra. Arriba y abajo es el mismo, en espejo.
 */
@Composable
fun EdgeFade(
    hazeState: HazeState?,
    height: () -> Dp,
    fromTop: Boolean,
    modifier: Modifier = Modifier,
    backdrop: BackdropPainter? = null,
    veil: () -> Float = { VeilAlpha }
) {
    val color = LionTheme.colors.Background
    val screen = LocalWindowInfo.current.containerSize
    // Se apaga en los últimos 26 dp, sea cual sea el alto: lo que hay sobre la barra se lee siempre
    val stops = arrayOf(0f to 0.94f, 0.35f to 0.72f, 0.65f to 0.3f, 0.85f to 0.08f, 1f to 0f)
    fun DrawScope.brush(tint: Color): Brush {
        val length = (26.dp.toPx() / size.height).coerceAtMost(1f)
        val fading = stops.map { (at, alpha) -> (1f - length + at * length) to tint.copy(alpha = alpha) }
        val colors = (listOf(0f to tint) + fading).map { (at, color) -> (if (fromTop) at else 1f - at) to color }
        return Brush.verticalGradient(*colors.sortedBy { it.first }.toTypedArray())
    }
    val blurred = hazeState != null && LionTheme.blurEnabled
    Box(
        modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(Constraints.fixed(constraints.maxWidth, height().roundToPx()))
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(brush(Color.Black), blendMode = BlendMode.DstIn)
            }
            .then(if (blurred) Modifier.hazeEffect(hazeState!!, HazeStyle(backgroundColor = color, blurRadius = 16.dp, tint = null)) else Modifier)
            .drawBehind {
                val alpha = if (blurred) veil() else 1f
                if (backdrop != null) backdrop(Size(size.width, screen.height.toFloat()), alpha) else drawRect(color, alpha = alpha)
            }
    )
}
