package com.schwarckstudio.lionfitness.ui.components.kit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.holdFill
import com.schwarckstudio.lionfitness.domain.logic.holdTicks
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Lo que se ve lleno antes de seguir, para que se note que ya está. */
private const val FullMillis = 220L
private const val HoldTicks = 22

/**
 * Mantener pulsado para lo que no se deshace. El relleno sale del dedo hacia los dos lados y al llegar a los bordes se hace;
 * soltar antes lo devuelve. La vibración va subiendo y al final da el golpe de lo que se borra, distinto del de confirmar.
 * Para el lector de pantalla es un botón normal.
 */
@Composable
fun LionHoldToConfirm(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = LionTheme.colors.DangerFill,
    onColor: Color = LionTheme.colors.OnDanger,
    textColor: Color = LionTheme.colors.NegativeText,
    icon: ImageVector = UiIcons.Trash,
    enabled: Boolean = true
) {
    val haptics = rememberLionHaptics()
    val tokens = LionTheme.tokens.hold
    val confirm by rememberUpdatedState(onConfirm)
    var progress by remember { mutableFloatStateOf(0f) }
    var from by remember { mutableStateOf(Offset.Zero) }
    var holding by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    val active = enabled && !done

    // Con el reloj y no con una animación: con las animaciones del teléfono apagadas, un toque bastaría para borrar
    LaunchedEffect(holding, tokens) {
        if (done) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (if (holding) progress < 1f else progress > 0f) {
            val now = withFrameNanos { it }
            val millis = (now - last) / 1_000_000f
            last = now
            val before = holdTicks(progress, HoldTicks)
            progress = (progress + if (holding) millis / tokens.millis else -millis / tokens.back.coerceAtLeast(1)).coerceIn(0f, 1f)
            if (holding && progress < 1f && holdTicks(progress, HoldTicks) > before) haptics.fill(progress)
        }
        if (holding) done = true
    }
    // Aparte: levantar el dedo justo al llenarse no puede dejarlo a medias
    LaunchedEffect(done) {
        if (!done) return@LaunchedEffect
        haptics.delete()
        delay(FullMillis)
        confirm()
        // Si quien lo pidió no se fue, queda listo para otra vez
        delay(FullMillis * 4)
        progress = 0f
        done = false
    }

    val pressed by animateFloatAsState(if (holding && !done) tokens.shrink else 1f, LionTheme.tokens.motion.let { spring(it.popDamping, it.popStiffness) }, label = "hold")
    val path = remember { Path() }
    val label: @Composable (Color, Modifier) -> Unit = { ink, layer ->
        Row(
            layer.fillMaxSize().padding(horizontal = LionSpace.x20), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LionSpace.x10, Alignment.CenterHorizontally)
        ) {
            Icon(
                icon, null, tint = ink,
                modifier = Modifier.size(LionIcon.Row).graphicsLayer {
                    // Tiembla cada vez más
                    rotationZ = sin(progress * 14f * PI.toFloat()) * tokens.shake * progress * if (done) 0f else 1f
                    scaleX = 1f + 0.16f * progress
                    scaleY = scaleX
                }
            )
            Text(text, style = LionType.button.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    Box(
        modifier.fillMaxWidth().height(LionTheme.tokens.slide.height.dp)
            .graphicsLayer {
                scaleX = pressed
                scaleY = pressed
            }
            .frostControl(LionShapes.Pill, base = LionTheme.colors.Menu)
            .pointerInput(active) {
                if (active) awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    if (progress == 0f) from = down.position
                    holding = true
                    try {
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            // Es suyo: la hoja que lo lleva no se arrastra con él
                            change.consume()
                            val slack = size.height / 2f
                            val inside = change.position.x in -slack..(size.width + slack) && change.position.y in -slack..(size.height + slack)
                            if (!change.pressed || !inside) break
                        }
                    } finally {
                        holding = false
                    }
                }
            }
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = text
                if (active) onClick(label = text) {
                    haptics.delete()
                    confirm()
                    true
                } else disabled()
            }
    ) {
        label(if (enabled) textColor else LionTheme.colors.TextTertiary, Modifier)
        // Encima, la misma etiqueta sobre el relleno, recortada a él: la letra cambia de color justo por donde pasa
        label(onColor, Modifier.drawWithContent {
            if (progress <= 0f) return@drawWithContent
            val fill = holdFill(from.x, from.y, size.width, size.height, progress)
            path.rewind()
            path.addRoundRect(RoundRect(Rect(fill.left, fill.top, fill.right, fill.bottom), CornerRadius(fill.height / 2)))
            clipPath(path) {
                drawRect(color)
                this@drawWithContent.drawContent()
            }
        })
    }
}
