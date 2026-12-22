package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.roundToInt

internal val BarHeight = 56.dp

/** El aire entre la barra y lo primero de la pantalla. El fondo de la barra termina de apagarse ahí. */
private val ContentGap = 12.dp
private val ButtonSize = 46.dp
private val ButtonTop = (BarHeight - ButtonSize) / 2
private const val FadeMillis = 300

/** Lo que flota abajo en una pantalla: nada, la isla de navegación, o la isla con una fila de botones encima. */
enum class BottomBar(val space: Dp) { None(28.dp), Island(104.dp), IslandAndRow(172.dp) }

/** El aire que deja una pantalla para las barras que flotan encima. [pinned] es lo que la barra lleva debajo, fijo. */
@Composable
fun barsPadding(bottomBar: BottomBar = BottomBar.None, horizontal: Dp = 16.dp, pinned: PinnedHeader? = null): PaddingValues {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(
        start = horizontal,
        end = horizontal,
        top = top + BarHeight + (pinned?.height ?: 0.dp) + ContentGap,
        bottom = bottom + bottomBar.space
    )
}

/** La barra superior, la misma para toda la app. Cada pantalla la llena con [ConfigureTopBar]. */
@Composable
fun TopBar(state: TopBarState, currentScreen: Screen, hazeState: HazeState?, modifier: Modifier = Modifier) {
    val content = state.content?.takeIf { it.screen == currentScreen }
    AnimatedVisibility(content != null, modifier, enter = fadeIn(tween(FadeMillis)), exit = fadeOut(tween(FadeMillis))) {
        val shown = content ?: remember { state.content } ?: return@AnimatedVisibility
        val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val header = shown.header
        val hasBack = shown.onBack != null
        Box(Modifier.fillMaxWidth()) {
            val pinnedHeight by animateDpAsState(shown.pinned?.height ?: 0.dp, tween(FadeMillis), label = "pinned")
            BarBackdrop(hazeState, statusBar + BarHeight + pinnedHeight + ContentGap, full = pinnedHeight * 1.5f)
            // El título se aparta mientras el encabezado sube a su sitio
            Row(
                Modifier.fillMaxWidth().padding(top = statusBar).height(BarHeight).padding(horizontal = 16.dp).graphicsLayer {
                    val risen = header?.state?.risen ?: 0f
                    alpha = (1f - risen * 1.6f).coerceIn(0f, 1f)
                    translationY = -risen * 18.dp.toPx()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                val inset by animateDpAsState(if (hasBack) ButtonSize + 10.dp else 0.dp, spring(stiffness = Spring.StiffnessMediumLow), label = "inset")
                BarTitle(shown.title, shown.subtitle, Modifier.weight(1f).padding(start = inset + 8.dp))
                BarActions(hazeState, shown.actions, shown.menuItems, menuKey = currentScreen)
            }
            BackButton(
                hazeState, when { !hasBack -> null; shown.closes -> UiIcons.Close; else -> UiIcons.Back },
                { shown.onBack?.invoke() }, Modifier.padding(top = statusBar + ButtonTop)
            )
            AnimatedContent(
                targetState = header,
                transitionSpec = { fadeIn(tween(FadeMillis)) togetherWith fadeOut(tween(FadeMillis)) using null },
                contentKey = { it?.state },
                label = "header"
            ) { target ->
                if (target != null) {
                    FigureHeader(
                        target.state, target.figure,
                        Modifier.padding(top = statusBar).offset { IntOffset(0, (BarHeight.toPx() - target.state.shiftPx).roundToInt()) }
                    )
                }
            }
            AnimatedContent(
                targetState = shown.pinned,
                transitionSpec = { fadeIn(tween(FadeMillis)) togetherWith fadeOut(tween(FadeMillis)) using null },
                label = "pinned"
            ) { pinned ->
                if (pinned != null) {
                    val density = LocalDensity.current
                    Box(Modifier.fillMaxWidth().padding(top = statusBar + BarHeight).onSizeChanged { pinned.height = with(density) { it.height.toDp() } }) {
                        pinned.content()
                    }
                }
            }
        }
    }
}

/** El título no crece con la letra del teléfono, que ya es grande, y el subtítulo solo hasta donde caben los dos. */
@Composable
private fun BarTitle(title: String, subtitle: String?, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    Column(modifier) {
        AnimatedContent(title, transitionSpec = { fadeIn(tween(FadeMillis)) togetherWith fadeOut(tween(FadeMillis)) }, label = "title") { text ->
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
                Text(
                    text, Modifier.fillMaxWidth().semantics { heading() }, style = LionType.display(26.sp, 33.sp),
                    color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        AnimatedVisibility(!subtitle.isNullOrBlank(), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.3f))) {
                Text(
                    subtitle.orEmpty(), style = LionType.secondary.copy(fontWeight = FontWeight.Medium, lineHeight = 15.sp),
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
    val slide = with(density) { 20.dp.roundToPx() }
    AnimatedContent(
        targetState = icon,
        transitionSpec = {
            fadeIn(tween(200)) + slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -slide } togetherWith
                fadeOut(tween(200)) + slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -slide } using null
        },
        label = "back"
    ) { shown ->
        if (shown != null) {
            Box(modifier.padding(start = 14.dp, end = 30.dp, bottom = 30.dp).barGlass(hazeState)) {
                BarIcon(shown, stringResource(if (shown == UiIcons.Close) R.string.content_desc_close else R.string.content_desc_back), onClick)
            }
        }
    }
}

/** Las acciones de la derecha, juntas en una pastilla que se estira o se encoge con las que haya. */
@Composable
private fun BarActions(hazeState: HazeState?, actions: List<TopBarAction>, menuItems: List<TopBarMenuItem>, menuKey: Any) {
    val count = actions.size + if (menuItems.isEmpty()) 0 else 1
    val width by animateDpAsState(ButtonSize * count, spring(stiffness = Spring.StiffnessMediumLow), label = "actions")
    if (width < 1.dp) return
    Box(Modifier.padding(start = 12.dp).size(width, ButtonSize).barGlass(hazeState)) {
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

@Composable
private fun BarIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(ButtonSize).padding(4.dp).clip(CircleShape).pressable(onClick, indication = ripple()).semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = LionTheme.colors.TextPrimary, modifier = Modifier.size(24.dp)) }
}

private val BarBlur = 5.dp
private const val BarGrain = 0.05f
private const val BarTint = 0.3f

/** Hasta dónde llega el desvanecido, contado desde abajo: en casi todas las pantallas, el fondo entero. */
private val FadeLength = 200.dp

/** Lento al principio, así el título queda sobre lo más desenfocado, y sin escalón al final. */
private val FadeCurve = Easing { it * it }

/** El fondo de un botón de la barra: desenfoca lo de atrás, con un velo claro y una sombra pareja alrededor. */
@Composable
private fun Modifier.barGlass(hazeState: HazeState?): Modifier {
    val colors = LionTheme.colors
    return softShadow(CircleShape, blur = 25.dp, offsetY = 0.dp, alpha = 0.3f)
        .clip(CircleShape)
        .then(
            if (hazeState != null && LionTheme.blurEnabled) Modifier.hazeEffect(hazeState, HazeStyle(colors.Background, tint = null, BarBlur, BarGrain))
            else Modifier
        )
        .background(colors.GlassBackground.copy(alpha = 0.6f))
}

/**
 * El fondo de la barra: lo que pasa por debajo se desenfoca del todo arriba de la pantalla y cada vez menos hasta
 * [height], sin una línea que diga dónde empieza. Lo primero ([full]) va entero: con algo fijo bajo la barra, lo
 * que pasa por detrás se mezclaría con su texto. El aura es de la pantalla y se ve a través. Sin desenfoque posible,
 * el color del fondo con la misma curva.
 */
@Composable
private fun BarBackdrop(hazeState: HazeState?, height: Dp, full: Dp) {
    val background = LionTheme.colors.Background
    val density = LocalDensity.current
    val end = with(density) { height.toPx() }
    val start = with(density) { maxOf(height - FadeLength, full).toPx() }
    Box(
        Modifier.fillMaxWidth().height(height).then(
            if (hazeState != null && LionTheme.blurEnabled) {
                Modifier.hazeEffect(hazeState, HazeStyle(background, HazeTint(background.copy(alpha = BarTint)), BarBlur, BarGrain)) {
                    progressive = HazeProgressive.verticalGradient(easing = FadeCurve, startY = start, startIntensity = 1f, endY = end, endIntensity = 0f)
                }
            } else {
                Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawBehind {
                    drawRect(background)
                    val steps = Array(9) { it / 8f to Color.Black.copy(alpha = 1f - FadeCurve.transform(it / 8f)) }
                    drawRect(Brush.verticalGradient(*steps, startY = start, endY = end), blendMode = BlendMode.DstIn)
                }
            }
        )
    )
}
