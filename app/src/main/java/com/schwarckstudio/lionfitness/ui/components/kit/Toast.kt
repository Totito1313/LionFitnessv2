package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.ui.components.navigation.islandShadow
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlin.math.abs
import kotlinx.coroutines.delay

/** Un aviso que flota unos segundos y se va. [action] es lo que se puede hacer con él, casi siempre deshacer. */
@Immutable
class LionToast(val text: String, val tone: LionTone = LionTone.Neutral, val icon: ImageVector = tone.icon, val action: String? = null, val onAction: () -> Unit = {})

/** Los avisos que se ven ahora. Uno nuevo se pone delante y, con tres, el más viejo se va. */
@Stable
class LionToasts {
    internal val shown = mutableStateListOf<LionToast>()

    fun show(toast: LionToast) {
        shown += toast
        if (shown.size > Most) shown.removeAt(0)
    }

    fun show(text: String, tone: LionTone = LionTone.Neutral) = show(LionToast(text, tone))

    private companion object {
        const val Most = 3
    }
}

/** Para avisar desde cualquier pantalla. Los dibuja [LionToastHost], una vez, en la raíz. */
val LocalToasts = staticCompositionLocalOf { LionToasts() }

/** Donde salen los avisos. Se quitan solos, o arrastrándolos hacia su borde. Con una hoja abierta los enseña ella, encima: aquí quedarían tapados. */
@Composable
fun LionToastHost(toasts: LionToasts, modifier: Modifier = Modifier) {
    if (isSheetOpen()) return
    val tokens = LionTheme.tokens.notice
    Box(
        modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = LionSpace.x16).padding(vertical = tokens.toastLift.dp),
        contentAlignment = if (tokens.toastTop) Alignment.TopCenter else Alignment.BottomCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val list = if (tokens.toastTop) toasts.shown.asReversed() else toasts.shown
            list.toList().forEach { toast -> key(toast) { ToastPill(toast, tokens.toastTop) { toasts.shown.remove(toast) } } }
        }
    }
}

/** Los avisos sobre una hoja o un diálogo. */
@Composable
internal fun SheetToasts(modifier: Modifier = Modifier, top: Boolean = false) {
    val toasts = LocalToasts.current
    Column(modifier.fillMaxWidth().padding(horizontal = LionSpace.x16), horizontalAlignment = Alignment.CenterHorizontally) {
        toasts.shown.toList().forEach { toast -> key(toast) { ToastPill(toast, top) { toasts.shown.remove(toast) } } }
    }
}

@Composable
private fun ToastPill(toast: LionToast, top: Boolean, onGone: () -> Unit) {
    val tokens = LionTheme.tokens.notice
    val motion = LionTheme.tokens.motion
    val color = toast.tone.color
    val visible = remember { MutableTransitionState(false) }
    var leaving by remember { mutableStateOf(false) }
    visible.targetState = !leaving
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(toast) {
        val millis = tokens.toastMillis * if (toast.action != null) 2L else 1L
        // Quien necesita más tiempo para leer lo tiene puesto en los ajustes del teléfono
        val asked = accessibility?.calculateRecommendedTimeoutMillis(millis, containsIcons = true, containsText = true, containsControls = toast.action != null)
        delay((asked ?: millis).coerceAtLeast(millis))
        leaving = true
    }
    LaunchedEffect(visible.isIdle, visible.currentState) { if (leaving && visible.isIdle && !visible.currentState) onGone() }

    val density = LocalDensity.current
    val far = with(density) { LionSpace.x40.toPx() }
    var dragged by remember { mutableFloatStateOf(0f) }
    val offset by animateFloatAsState(dragged, spring(motion.slideDamping, motion.slideStiffness), label = "toastDrag")
    fun away(y: Float) = if (top) y < 0f else y > 0f
    AnimatedVisibility(
        visible,
        enter = fadeIn(tween(motion.short)) + scaleIn(spring(motion.popDamping, motion.popStiffness), 0.9f) + expandVertically(clip = false) + slideInVertically { if (top) -it else it },
        exit = fadeOut(tween(motion.short)) + scaleOut(tween(motion.short), 0.95f) + shrinkVertically(clip = false) + slideOutVertically { if (top) -it / 2 else it / 2 }
    ) {
        Row(
            Modifier.padding(vertical = LionSpace.x4).widthIn(max = tokens.toastWidth.dp).graphicsLayer {
                translationY = offset
                alpha = 1f - (abs(offset) / (far * 2.5f)).coerceIn(0f, 0.6f)
            }.islandShadow(LionShapes.Button).frostFloating(LionShapes.Button).background(color.copy(alpha = tokens.tint))
                .semantics { liveRegion = LiveRegionMode.Polite }
                .draggable(
                    // Hacia dentro cuesta: por ahí no se va
                    rememberDraggableState { dragged += if (away(it)) it else it / 4f }, Orientation.Vertical,
                    onDragStopped = { if (away(dragged) && abs(dragged) > far) leaving = true else dragged = 0f }
                )
                .heightIn(min = LionSpace.touch).padding(start = LionSpace.x10, end = LionSpace.x16, top = LionSpace.x8, bottom = LionSpace.x8),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
        ) {
            IconCircle(toast.icon, color = color, size = LionSize.Dot)
            Text(toast.text, Modifier.weight(1f, fill = false), style = LionType.control, color = LionTheme.colors.TextPrimary)
            if (toast.action != null) Text(
                toast.action,
                Modifier.pressable({ toast.onAction(); leaving = true }).clip(LionShapes.Pill).background(color.copy(alpha = tokens.tint))
                    .padding(horizontal = LionSpace.x12, vertical = LionSpace.x6),
                style = LionType.control.copy(fontWeight = FontWeight.SemiBold), color = inkOnTint(color, tokens.tint, LionTheme.colors.CardBackground, times = 2)
            )
        }
    }
}
