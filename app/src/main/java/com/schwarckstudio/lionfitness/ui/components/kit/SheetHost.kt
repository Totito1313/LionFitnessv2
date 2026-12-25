package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionMotionScheme
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.SheetTokens

/** Una hoja abierta. Se dibuja en [LionSheetHost] y no donde se pide: así sigue ahí mientras baja, aunque quien la pidió ya no exista. */
@Stable
internal class SheetEntry(val centered: Boolean = false) {
    var locals by mutableStateOf<CompositionLocalContext?>(null)
    var onDismiss by mutableStateOf({})
    var content by mutableStateOf<@Composable () -> Unit>({})
    var leaving by mutableStateOf(false)
}

private val LocalSheetHost = staticCompositionLocalOf<MutableList<SheetEntry>?> { null }

/** Si hay una hoja delante. Mientras se va ya no cuenta. */
@Composable
internal fun isSheetOpen(): Boolean = LocalSheetHost.current?.any { !it.leaving } == true

/** Con varias, los avisos salen sobre la de más arriba. */
@Composable
private fun SheetEntry.isFront(): Boolean = LocalSheetHost.current?.lastOrNull { !it.leaving } === this

/** Donde viven las hojas de la app. Va una vez, en la raíz. */
@Composable
fun LionSheetHost(content: @Composable () -> Unit) {
    val sheets = remember { mutableStateListOf<SheetEntry>() }
    // Con una hoja delante el fondo se para: apenas se ve, y moverlo obliga a desenfocar de nuevo la hoja entera en cada paso
    val covered = LocalBackdropCovered.current
    val still = remember(covered) { { covered() || sheets.isNotEmpty() } }
    CompositionLocalProvider(LocalSheetHost provides sheets, LocalBackdropCovered provides still, content = content)
    sheets.forEach { entry -> key(entry) { SheetWindow(entry) { sheets.remove(entry) } } }
}

/** Pide la hoja a [LionSheetHost]. Al dejar de llamarse, la hoja baja y se va. Con [centered] es un diálogo en medio de la pantalla. Sin anfitrión, se dibuja aquí mismo. */
@Composable
internal fun HostedSheet(onDismissRequest: () -> Unit, centered: Boolean = false, content: @Composable () -> Unit) {
    val host = LocalSheetHost.current
    val entry = remember { SheetEntry(centered) }
    entry.onDismiss = onDismissRequest
    entry.content = content
    if (host == null) return SheetWindow(entry) {}
    // El contenido se dibuja en otro sitio, pero con lo de aquí: pantalla, colores, profundidad del Frost
    entry.locals = currentCompositionLocalContext
    DisposableEffect(host) {
        host.add(entry)
        onDispose { entry.leaving = true }
    }
}

@Composable
private fun SheetWindow(entry: SheetEntry, onGone: () -> Unit) {
    val locals = entry.locals
    val window: @Composable () -> Unit = { if (entry.centered) DialogWindow(entry, onGone) else SheetWindowContent(entry, onGone) }
    if (locals == null) window() else CompositionLocalProvider(locals, content = window)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetWindowContent(entry: SheetEntry, onGone: () -> Unit) {
    val tokens = LionTheme.tokens.sheet
    val moves = LocalMotionEnabled.current
    val state = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    val grown = remember { Animatable(if (moves) tokens.scale else 1f) }
    LaunchedEffect(entry.leaving) {
        if (!entry.leaving) {
            grown.animateTo(1f, spring(tokens.damping, tokens.stiffness))
            return@LaunchedEffect
        }
        // Si se cerró deslizándola, ya está abajo y no hay nada que esperar
        try { if (moves) state.hide() } finally { onGone() }
    }
    val scheme = remember(tokens, moves) { SheetMotion(tokens, moves) }
    LionMotionScheme(scheme) {
        ModalBottomSheet(
            onDismissRequest = { if (!entry.leaving) entry.onDismiss() },
            sheetState = state,
            shape = RectangleShape,
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            dragHandle = null,
            scrimColor = LionTheme.colors.Scrim,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {
            if (entry.isFront()) SheetToasts(Modifier.padding(bottom = LionSpace.x8))
            Box(
                Modifier.deaf(entry.leaving).graphicsLayer {
                    scaleX = grown.value
                    scaleY = grown.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
            ) { entry.content() }
        }
    }
}

/** El diálogo: crece desde el centro mientras se oscurece lo de detrás, y se va igual. La sombra de detrás es la de las hojas. */
@Composable
private fun DialogWindow(entry: SheetEntry, onGone: () -> Unit) {
    val tokens = LionTheme.tokens.sheet
    val moves = LocalMotionEnabled.current
    val shown = remember { Animatable(if (moves) 0f else 1f) }
    LaunchedEffect(entry.leaving) {
        if (!entry.leaving) shown.animateTo(1f, spring(tokens.damping, tokens.stiffness))
        else try { if (moves) shown.animateTo(0f, tween(tokens.exit, easing = LionEasing)) } finally { onGone() }
    }
    val dismiss = { if (!entry.leaving) entry.onDismiss() }
    Dialog(dismiss, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        // Oscurecer y animar lo hace esto: con lo del sistema encima, se vería dos veces
        SideEffect {
            window?.setDimAmount(0f)
            window?.setWindowAnimations(0)
        }
        val scrim = LionTheme.colors.Scrim
        val close = stringResource(R.string.kit_close)
        Box(
            Modifier.fillMaxSize().drawBehind { drawRect(scrim.copy(alpha = scrim.alpha * shown.value.coerceIn(0f, 1f))) }
                .pointerInput(Unit) { detectTapGestures { dismiss() } }.semantics { onClick(close) { dismiss(); true } }.safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.deaf(entry.leaving).graphicsLayer {
                    val at = shown.value
                    alpha = (at * 2).coerceIn(0f, 1f)
                    scaleX = lerp(DialogFrom, 1f, at)
                    scaleY = scaleX
                }
            ) { entry.content() }
            if (entry.isFront()) SheetToasts(Modifier.align(Alignment.TopCenter), top = true)
        }
    }
}

/** De qué tamaño nace un diálogo. */
private const val DialogFrom = 0.86f

/** No atiende al dedo: lo que se está yendo no se puede tocar dos veces. */
internal fun Modifier.deaf(on: Boolean): Modifier = if (!on) this else pointerInput(Unit) {
    awaitPointerEventScope { while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() } }
}

/** Material toma de aquí cómo sube la hoja, cómo baja y cómo se aclara lo de detrás. */
private class SheetMotion(private val tokens: SheetTokens, private val moves: Boolean) : MotionScheme {
    private fun <T> rise(): FiniteAnimationSpec<T> = if (moves) spring(tokens.damping, tokens.stiffness) else snap()
    private fun <T> fall(): FiniteAnimationSpec<T> = if (moves) tween(tokens.exit, easing = LionEasing) else snap()
    override fun <T> defaultSpatialSpec() = rise<T>()
    override fun <T> fastSpatialSpec() = rise<T>()
    override fun <T> slowSpatialSpec() = rise<T>()
    override fun <T> defaultEffectsSpec() = fall<T>()
    override fun <T> fastEffectsSpec() = fall<T>()
    override fun <T> slowEffectsSpec() = fall<T>()
}
