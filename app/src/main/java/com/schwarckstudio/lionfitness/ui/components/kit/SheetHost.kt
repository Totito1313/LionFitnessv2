package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.theme.LionMotionScheme
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.ui.theme.SheetTokens

/** Una hoja abierta. Se dibuja en [LionSheetHost] y no donde se pide: así sigue ahí mientras baja, aunque quien la pidió ya no exista. */
@Stable
internal class SheetEntry {
    var locals by mutableStateOf<CompositionLocalContext?>(null)
    var onDismiss by mutableStateOf({})
    var content by mutableStateOf<@Composable () -> Unit>({})
    var leaving by mutableStateOf(false)
}

private val LocalSheetHost = staticCompositionLocalOf<MutableList<SheetEntry>?> { null }

/** Donde viven las hojas de la app. Va una vez, en la raíz. */
@Composable
fun LionSheetHost(content: @Composable () -> Unit) {
    val sheets = remember { mutableStateListOf<SheetEntry>() }
    CompositionLocalProvider(LocalSheetHost provides sheets, content = content)
    sheets.forEach { entry -> key(entry) { SheetWindow(entry) { sheets.remove(entry) } } }
}

/** Pide la hoja a [LionSheetHost]. Al dejar de llamarse, la hoja baja y se va. Sin anfitrión, se dibuja aquí mismo. */
@Composable
internal fun HostedSheet(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    val host = LocalSheetHost.current
    val entry = remember { SheetEntry() }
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
    if (locals == null) SheetWindowContent(entry, onGone) else CompositionLocalProvider(locals) { SheetWindowContent(entry, onGone) }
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
