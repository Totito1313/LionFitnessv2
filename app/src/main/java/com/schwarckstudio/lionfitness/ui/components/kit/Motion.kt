package com.schwarckstudio.lionfitness.ui.components.kit

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import com.schwarckstudio.lionfitness.ui.theme.LocalHapticFeedbackEnabled

/** La curva de la app: sale rápido y frena suave. */
val LionEasing = CubicBezierEasing(0.25f, 0.95f, 0.25f, 1f)

/** Las vibraciones de la app, por lo que significan. Con "Hápticos" apagado en Ajustes no suena ninguna. */
class LionHaptics internal constructor(private val view: View, private val enabled: Boolean) {
    /** Cambiar de pestaña, un paso de un selector. */
    fun tick() = play(HapticFeedbackConstants.CLOCK_TICK)

    /** Un botón. */
    fun tap() = play(HapticFeedbackConstants.VIRTUAL_KEY)

    /** Algo quedó hecho: una serie, un entrenamiento. */
    fun confirm() = play(HapticFeedbackConstants.CONFIRM)

    /** Algo no se pudo: falta un dato. */
    fun reject() = play(HapticFeedbackConstants.REJECT)

    private fun play(constant: Int) {
        if (enabled) view.performHapticFeedback(constant)
    }
}

@Composable
fun rememberLionHaptics(): LionHaptics {
    val view = LocalView.current
    val enabled = LocalHapticFeedbackEnabled.current
    return remember(view, enabled) { LionHaptics(view, enabled) }
}

/** Lo que se toca se encoge mientras se presiona y vuelve con un resorte. Sin "ripple". */
@Composable
fun Modifier.pressable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    scaleDown: Float = 0.96f,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    haptic: (LionHaptics.() -> Unit)? = { tick() }
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptics = rememberLionHaptics()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "press"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = role,
            onClickLabel = onClickLabel
        ) {
            haptic?.invoke(haptics)
            onClick()
        }
}
