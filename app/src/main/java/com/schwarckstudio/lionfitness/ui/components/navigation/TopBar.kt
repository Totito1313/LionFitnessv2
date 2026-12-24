package com.schwarckstudio.lionfitness.ui.components.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.view.WindowCompat
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.blocks.title
import com.schwarckstudio.lionfitness.ui.components.exercises.figure
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwap
import com.schwarckstudio.lionfitness.ui.components.kit.SwapFrom
import com.schwarckstudio.lionfitness.ui.components.kit.frostFill
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.BarMaterial
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.TopBarTokens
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

/** Los fotogramas que se le dan a una pantalla para decir qué lleva en la barra antes de darla por vacía. */
private const val BareFrames = 3

/** Cuántos botones caben a la derecha, contando el de «Más». */
private const val MaxActions = 4

/**
 * La barra superior, la misma para toda la app. Cada pantalla la llena con [ConfigureTopBar]. Con [covering], le pasa contenido por debajo. [sideways] es
 * cuánto está corrida de lado una pantalla, en anchos: su encabezado y lo que lleva fijo van con ella. [from] es por dónde llega la pantalla
 * nueva: título, botones y encabezado se relevan pieza a pieza ([LionSwap]), y lo que tienen las dos se queda.
 */
@Composable
fun TopBar(
    state: TopBarState, currentScreen: Screen, hazeState: HazeState?, covering: Boolean, modifier: Modifier = Modifier, from: SwapFrom = SwapFrom.Below,
    sideways: (Screen) -> Float = { 0f }
) {
    // La pantalla nueva dice lo suyo un instante después de llegar: mientras, sigue lo anterior. Darla por vacía apagaba la barra y la volvía a encender
    val own = state.content?.takeIf { it.screen == currentScreen }
    var bare by remember { mutableStateOf(own == null) }
    LaunchedEffect(currentScreen, own == null) {
        if (own == null) repeat(BareFrames) { withFrameNanos {} }
        bare = own == null
    }
    val bar = LionTheme.tokens.topBar
    val swap = LionTheme.tokens.swap
    AnimatedVisibility(own != null || !bare, modifier, enter = fadeIn(tween(swap.enter, swap.wait)), exit = fadeOut(tween(swap.exit))) {
        val shown = own ?: state.content ?: return@AnimatedVisibility
        val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val barHeight = bar.height.dp
        val header = shown.header
        Box(Modifier.fillMaxWidth()) {
            val pinnedHeight by animateDpAsState(shown.pinned?.height ?: 0.dp, tween(bar.transition), label = "pinned")
            // En cuanto algo pasa por debajo, o el encabezado empieza a encogerse, el fondo se alarga y tapa más: la letra de encima tiene que leerse
            val shrinking by remember(header?.state) { derivedStateOf { (header?.state?.offset ?: 0f) > 0f } }
            val busy = shrinking || covering
            val extension by animateDpAsState(if (busy) bar.coveredExtension.dp else 0.dp, tween(bar.transition), label = "coveredExtension")
            val fold = { shown.pinned?.folded?.invoke()?.coerceIn(0f, 1f) ?: 0f }
            val solid = statusBar + barHeight + pinnedHeight + extension
            val covered by animateFloatAsState(if (busy) 1f else 0f, tween(bar.transition), label = "covered")
            val material = bar.material.copy(
                tint = lerp(bar.material.tint, maxOf(bar.material.tint, bar.coveredTint), covered),
                blur = lerp(bar.material.blur, maxOf(bar.material.blur, bar.coveredBlur), covered)
            )
            val overPoster = shown.poster?.isOver == true
            LightStatusIcons(overPoster)
            // Sobre un cartel la barra no tiene fondo, y el título ya está escrito en él
            val plain by animateFloatAsState(if (overPoster) 0f else 1f, tween(bar.transition), label = "plainBar")
            if (plain > 0f) Box(Modifier.graphicsLayer { alpha = plain }) { FoldingBackdrop(hazeState, solid + minOf(bar.gap, bar.material.fade).dp, pinnedHeight, fold, material) }
            CompositionLocalProvider(LocalOverPoster provides overPoster) {
            if (bar.hairline) Hairline(Modifier.offset(y = solid))
            val buttons = rememberHandedLeave(header?.state)
            Row(Modifier.fillMaxWidth().padding(top = statusBar).height(barHeight).padding(horizontal = bar.side.dp), verticalAlignment = Alignment.CenterVertically) {
                LionSwap(
                    shown, Modifier.weight(1f), from, Alignment.CenterStart, key = { listOf(it.title, it.onBack != null, it.header?.state) }, label = "title"
                ) { of ->
                    // Cada título con el recorrido de su encabezado: el que ya se había ido no vuelve a verse al cambiar
                    val moved = of.header?.state
                    // El que va escrito en un cartel no llega a verse en la barra al entrar
                    val written by animateFloatAsState(if (of.poster?.isOver == true) 0f else 1f, tween(bar.transition), label = "writtenTitle")
                    BarTitle(
                        of.title, of.subtitle.takeIf { bar.subtitle }, { moved?.offset ?: 0f }, { order -> Modifier.piece(order, blur = true) },
                        Modifier.graphicsLayer { alpha = written }.leaving { leaveShare(moved, bar) }.padding(start = LionSpace.x8 + if (of.onBack != null) (bar.buttonSize + 10f).dp else 0.dp)
                    )
                }
                BarActions(shown, Modifier.leaving(buttons).graphicsLayer { alpha = (1f - fold() * 2f).coerceAtLeast(0f) })
            }
            BackButton(
                when { shown.onBack == null -> null; shown.closes -> UiIcons.Close; else -> UiIcons.Back },
                { shown.onBack?.invoke() }, Modifier.leaving(buttons).padding(top = statusBar + (barHeight - bar.buttonSize.dp) / 2)
            )
            }
            LionSwap(shown, from = from, key = { it.header?.state }, label = "header") { of ->
                val target = of.header
                if (target != null) Box(Modifier.fillMaxWidth().graphicsLayer { translationX = sideways(of.screen) * size.width }) {
                    FigureHeader(
                        target.state, target.figure,
                        Modifier.padding(top = statusBar).offset { IntOffset(0, (barHeight.toPx() - target.state.shiftPx).roundToInt()) }
                    ) { order -> Modifier.piece(order, blur = order < 3) }
                }
            }
            LionSwap(shown, from = from, key = { it.pinned }, label = "pinned") { of ->
                val pinned = of.pinned
                if (pinned != null) {
                    val density = LocalDensity.current
                    Box(Modifier.fillMaxWidth().graphicsLayer { translationX = sideways(of.screen) * size.width }.padding(top = statusBar + barHeight).onSizeChanged { pinned.height = with(density) { it.height.toDp() } }) {
                        Box(Modifier.piece(order = 1)) { pinned.content() }
                    }
                }
            }
        }
    }
}

/** El fondo de la barra, que mengua lo que se recoja de lo que lleva fijo. Aparte: solo él se vuelve a componer mientras se recoge. */
@Composable
private fun FoldingBackdrop(hazeState: HazeState?, height: Dp, foldable: Dp, fold: () -> Float, material: BarMaterial) = BarBackdrop(hazeState, height - foldable * fold(), material)

/** Cuánto se ha ido lo de arriba con el encabezado: 0 en su sitio, 1 fuera. Se aparta desde que empieza a moverse. */
private fun Density.leaveShare(header: MorphingHeaderState?, bar: TopBarTokens): Float {
    val over = bar.leaveOver.dp.toPx().coerceAtMost(header?.totalPx ?: 0f)
    return if (header == null || over <= 0f) 0f else (header.offset / over).coerceIn(0f, 1f)
}

/** Sube y se apaga según [share], que se lee al dibujar. */
@Composable
private fun Modifier.leaving(share: Density.() -> Float): Modifier {
    val bar = LionTheme.tokens.topBar
    return graphicsLayer {
        val gone = share()
        alpha = 1f - gone
        translationY = -gone * bar.leaveOver.dp.toPx() * bar.leaveSpeed
    }
}

/**
 * Lo mismo para los botones, que siguen de una pantalla a otra: al cambiar van desde donde estaban hasta donde los pide el
 * encabezado nuevo, en vez de reaparecer de golpe.
 */
@Composable
private fun rememberHandedLeave(header: MorphingHeaderState?): Density.() -> Float {
    val bar = LionTheme.tokens.topBar
    val swap = LionTheme.tokens.swap
    val last = remember { floatArrayOf(-1f) }
    val start = remember(header) { last[0] }
    val progress = remember(header) { Animatable(if (start < 0f) 1f else 0f) }
    LaunchedEffect(progress) { progress.animateTo(1f, tween(swap.enter, easing = LionEasing)) }
    return { lerp(start, leaveShare(header, bar), progress.value).also { last[0] = it } }
}

/**
 * El título no crece con la letra del teléfono, que ya es grande, y el subtítulo solo hasta donde caben los dos. Con
 * [moved], lo que lleva desplazado el encabezado, el subtítulo se va antes que nada.
 */
@Composable
private fun BarTitle(title: String, subtitle: String?, moved: () -> Float, piece: @Composable (Int) -> Modifier, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val bar = LionTheme.tokens.topBar
    Column(modifier) {
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
            Text(
                title, piece(0).fillMaxWidth().semantics { heading() }, style = LionType.display(bar.titleSize.sp, bar.titleSize.sp * 1.27f),
                color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        AnimatedVisibility(!subtitle.isNullOrBlank(), piece(1), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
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
private fun BackButton(icon: ImageVector?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val side = LionTheme.tokens.topBar.side.dp
    // El círculo entra y sale entero; si lo llevan las dos pantallas se queda, y solo cambia el dibujo
    LionSwap(icon, from = SwapFrom.Start, key = { it != null }, label = "back") { shown ->
        if (shown != null) {
            Box(modifier.piece().padding(start = side - LionSpace.x2, end = LionSpace.x28, bottom = LionSpace.x28).barGlass()) {
                LionSwap(shown, from = SwapFrom.Here, label = "backIcon") { drawn ->
                    BarIcon(drawn, stringResource(if (drawn == UiIcons.Close) R.string.content_desc_close else R.string.content_desc_back), onClick, Modifier.piece())
                }
            }
        }
    }
}

/**
 * Las acciones de la derecha, juntas en una pastilla que se estira o se encoge con las que haya. Se cuentan desde la derecha,
 * donde está «Más»: la que siguen llevando las dos pantallas no se mueve y las demás se relevan en su hueco.
 */
@Composable
private fun BarActions(shown: TopBarContent, modifier: Modifier = Modifier) {
    val slots = shown.actions.map { BarSlot(it) } + if (shown.menuItems.isEmpty()) emptyList() else listOf(BarSlot(null, shown.menuItems, shown.screen))
    val size = LionTheme.tokens.topBar.buttonSize.dp
    // Sin botones, la pastilla se apaga con el tamaño que tenía en vez de encogerse vacía
    val count = remember { mutableIntStateOf(slots.size) }
    if (slots.isNotEmpty()) count.intValue = slots.size
    val width by animateDpAsState(size * count.intValue, spring(stiffness = Spring.StiffnessMediumLow), label = "actions")
    LionSwap(slots, from = SwapFrom.End, alignment = Alignment.CenterEnd, key = { it.isEmpty() }, label = "actionsPill") { now ->
        if (now.isEmpty()) return@LionSwap
        Box(Modifier.padding(start = LionSpace.x12).shadowRoom(LionSpace.x28).then(modifier).piece().padding(LionSpace.x28).size(width, size).barGlass()) {
            repeat(MaxActions) { place ->
                LionSwap(
                    now.getOrNull(now.lastIndex - place), Modifier.align(Alignment.CenterEnd).offset(x = -size * place).requiredSize(size), SwapFrom.Here,
                    key = { it?.key }, label = "action"
                ) { slot ->
                    val action = slot?.action
                    if (action != null) BarIcon(action.icon, action.label, action.onClick, Modifier.piece())
                    else if (slot != null) Box(Modifier.piece()) { key(slot.owner) { MoreMenu(slot.menu) } }
                }
            }
        }
    }
}

/** Deja [room] alrededor sin ocuparlo: lo que se funde se pinta en una capa de su tamaño, y sin ese aire se corta la sombra. */
private fun Modifier.shadowRoom(room: Dp): Modifier = layout { measurable, constraints ->
    val extra = room.roundToPx()
    val placeable = measurable.measure(constraints.offset(extra * 2, extra * 2))
    layout(placeable.width - extra * 2, placeable.height - extra * 2) { placeable.place(-extra, -extra) }
}

/** Un hueco de la pastilla: una acción o, sin ella, el menú «Más» de la pantalla [owner]. */
private class BarSlot(val action: TopBarAction?, val menu: List<TopBarMenuItem> = emptyList(), val owner: Any? = null) {
    val key: Any get() = action?.icon ?: "more"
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
private fun BarIcon(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bar = LionTheme.tokens.topBar
    val tint by animateColorAsState(if (LocalOverPoster.current) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary, tween(bar.transition), label = "barIcon")
    Box(
        modifier.size(bar.buttonSize.dp).padding(LionSpace.x4).clip(CircleShape).pressable(onClick, indication = ripple()).semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(bar.buttonIcon.dp)) }
}

/** Si la barra está sobre un cartel de color. */
private val LocalOverPoster = compositionLocalOf { false }

/** El velo blanco de lo que se toca sobre un cartel de color. */
@Composable
fun Modifier.posterGlass(shape: Shape = CircleShape): Modifier = clip(shape).background(LionTheme.colors.OnDark.copy(alpha = LionTheme.tokens.poster.button))

/** Con [on], los íconos de la barra del sistema van en blanco también en claro: detrás hay un color vivo. */
@Composable
fun LightStatusIcons(on: Boolean) {
    val view = LocalView.current
    val dark = LionTheme.isDark
    if (view.isInEditMode) return
    DisposableEffect(on, dark) {
        val bars = WindowCompat.getInsetsController((view.context as Activity).window, view)
        // Al pasar de un cartel a otro están los dos un momento: el que se va no puede apagar lo que pidió el que llega
        if (on) lightIconRequests++
        bars.isAppearanceLightStatusBars = !dark && lightIconRequests == 0
        onDispose {
            if (on) lightIconRequests--
            bars.isAppearanceLightStatusBars = !dark && lightIconRequests == 0
        }
    }
}

/** Cuántos carteles se están viendo. Solo se toca desde el hilo de la interfaz. */
private var lightIconRequests = 0

/**
 * El fondo de un botón de la barra: el material de las tarjetas, con una sombra pareja alrededor porque flota. No desenfoca por su cuenta: la
 * barra ya lo hizo con lo que pasa por detrás, y repetirlo en cada botón costaba más que dibujar el resto de la pantalla.
 */
@Composable
private fun Modifier.barGlass(): Modifier {
    val colors = LionTheme.colors
    val bar = LionTheme.tokens.topBar
    if (LocalOverPoster.current) return posterGlass()
    return softShadow(CircleShape, blur = bar.buttonShadowBlur.dp, offsetY = 0.dp, alpha = bar.buttonShadow)
        .then(if (bar.buttonGlass && LocalAppearance.current.frost) Modifier.clip(CircleShape).background(frostFill()) else Modifier.clip(CircleShape).background(colors.Neutral))
        .then(if (bar.buttonBorder > 0f) Modifier.border(1.dp, colors.TextPrimary.copy(alpha = bar.buttonBorder), CircleShape) else Modifier)
}
