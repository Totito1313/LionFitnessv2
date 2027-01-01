package com.schwarckstudio.lionfitness.ui.screens.training.components

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Stillness
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalAppearance
import com.schwarckstudio.lionfitness.ui.theme.LocalMotionEnabled
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.text

/** Si el teléfono lleva unos segundos quieto. Solo escucha al sensor mientras [enabled]. */
@Composable
fun rememberStillness(enabled: Boolean): State<Boolean> {
    val context = LocalContext.current
    val still = remember { mutableStateOf(false) }
    DisposableEffect(enabled) {
        val sensors = context.getSystemService(SensorManager::class.java)
        val sensor = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (!enabled || sensor == null) return@DisposableEffect onDispose { }
        val stillness = Stillness()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                still.value = stillness.next(event.values[0], event.values[1], event.values[2], SystemClock.elapsedRealtime())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensors.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        onDispose {
            sensors.unregisterListener(listener)
            still.value = false
        }
    }
    return still
}

/** Los últimos segundos laten: se ven de reojo. */
private const val LastSeconds = 5

/**
 * El descanso a pantalla entera, para leerlo desde lejos con el teléfono en el banco. El color sube desde abajo mientras pasa el tiempo.
 * Al levantar el teléfono, o al tocarlo, se va.
 */
@Composable
fun BigRest(isShown: Boolean, state: ActiveWorkoutState, color: Color, onLeave: () -> Unit) {
    val motion = LionTheme.tokens.motion
    AnimatedVisibility(isShown, enter = fadeIn(tween(motion.long)) + scaleIn(tween(motion.long, easing = LionEasing), 1.12f), exit = fadeOut(tween(motion.short))) {
        val view = LocalView.current
        DisposableEffect(view) {
            // Apagada no se lee desde ningún sitio
            val before = view.keepScreenOn
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = before }
        }
        val ink = LionTheme.colors.OnDark
        val clock = clockText(state.restTimeRemaining.toLong())
        val passed by animateFloatAsState(if (state.restTimeTotal > 0) 1f - state.restTimeRemaining / state.restTimeTotal.toFloat() else 1f, tween(1_000, easing = LinearEasing), label = "restPassed")
        val beat = remember { Animatable(1f) }
        val moves = LocalMotionEnabled.current
        LaunchedEffect(state.restTimeRemaining) {
            if (!moves || state.restTimeRemaining !in 1..LastSeconds) return@LaunchedEffect
            beat.snapTo(1.08f)
            beat.animateTo(1f, spring(motion.popDamping, motion.popStiffness))
        }
        val said = "${stringResource(R.string.train_rest_title)}, $clock"
        // En negro, lo que sube es el color de la rutina: un velo blanco no se vería
        val water = if (LocalAppearance.current.saver) color.copy(alpha = LionVeil.Medium) else ink.copy(alpha = 0.16f)
        Box(
            Modifier.fillMaxSize().background(color.asGround()).drawBehind { drawRect(water, Offset(0f, size.height * (1 - passed)), Size(size.width, size.height * passed)) }
                .pressable(onLeave, scaleDown = 1f, onClickLabel = stringResource(R.string.content_desc_close)).semantics(mergeDescendants = true) { contentDescription = said }.safeDrawingPadding().padding(LionSpace.x20),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                clock, Modifier.fillMaxWidth().graphicsLayer { scaleX = beat.value; scaleY = beat.value }.clearAndSetSemantics { }, LionType.clock.copy(color = ink, textAlign = TextAlign.Center, lineHeight = TextUnit.Unspecified), maxLines = 1,
                autoSize = TextAutoSize.StepBased(LionType.clock.fontSize, LionType.clock.fontSize * 2.6f)
            )
            val next = remember(state.exercises, state.openId) { state.next }
            if (next != null) Column(Modifier.align(Alignment.BottomStart)) {
                Text(stringResource(R.string.big_rest_next), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
                Text(shortName(next.exercise.exerciseName), style = LionType.hero, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                next.mark.takeIf { !it.isEmpty }?.let { Text(it.text(), style = LionType.headline, color = ink) }
            }
        }
    }
}
