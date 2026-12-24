package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled

/**
 * Algo de la pantalla que se mantuvo pulsado: se levanta donde está, lo demás se oscurece y a su lado sale una barra con lo que se le
 * puede hacer. [anchor] es dónde está en la ventana y [content], él mismo. La barra va debajo o, si no cabe, encima. [hint], un globo
 * que explica algo de ella.
 */
@Composable
fun LionHeld(anchor: Rect, onDismiss: () -> Unit, hint: (@Composable () -> Unit)? = null, toolbar: @Composable RowScope.() -> Unit, content: @Composable () -> Unit) {
    val motion = LionTheme.tokens.motion
    val moves = LocalMotionEnabled.current
    val shown = remember { Animatable(if (moves) 0f else 1f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(motion.popDamping, motion.popStiffness)) }
    val close = stringResource(R.string.kit_close)
    val scrim = LionTheme.colors.Scrim
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            window?.setDimAmount(0f)
            window?.setWindowAnimations(0)
        }
        val density = LocalDensity.current
        BoxWithConstraints(
            Modifier.fillMaxSize().drawBehind { drawRect(scrim.copy(alpha = scrim.alpha * shown.value.coerceIn(0f, 1f))) }.pointerInput(Unit) { detectTapGestures { onDismiss() } }.semantics { onClick(close) { onDismiss(); true } }
        ) {
            val top = with(density) { anchor.top.toDp() }
            val bottom = with(density) { anchor.bottom.toDp() }
            val isBelow = bottom + RoomBelow < maxHeight
            Box(
                Modifier.offset(with(density) { anchor.left.toDp() }, top).width(with(density) { anchor.width.toDp() }).graphicsLayer {
                    val size = 1f + 0.03f * shown.value
                    scaleX = size
                    scaleY = size
                }.shadow(20.dp, LionShapes.RowPill)
                    // Las tarjetas dejan ver a través, y detrás ahora está lo oscurecido
                    .background(LionTheme.colors.Background, LionShapes.RowPill)
            ) { content() }
            Column(
                Modifier.fillMaxWidth().then(if (isBelow) Modifier.offset(y = bottom + BarGap) else Modifier.align(Alignment.TopCenter).offset(y = (top - BarHeight - BarGap).coerceAtLeast(BarHeight))).graphicsLayer {
                    alpha = shown.value.coerceIn(0f, 1f)
                    scaleX = 0.8f + 0.2f * shown.value
                    scaleY = scaleX
                    transformOrigin = TransformOrigin(0.5f, if (isBelow) 0f else 1f)
                }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
            ) {
                LionToolbar(content = toolbar)
                if (isBelow && hint != null) Box(Modifier.widthIn(max = HintWidth)) { hint() }
            }
        }
    }
}

private val BarGap = 14.dp
private val BarHeight = 64.dp
private val RoomBelow = 190.dp
private val HintWidth = 300.dp
