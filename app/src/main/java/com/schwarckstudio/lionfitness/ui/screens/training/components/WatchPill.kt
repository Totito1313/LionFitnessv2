package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.watch.WatchLinkViewModel
import com.schwarckstudio.lionfitness.ui.components.watch.WatchStatus
import com.schwarckstudio.lionfitness.ui.components.watch.WatchTrainingRows
import com.schwarckstudio.lionfitness.ui.components.watch.PulseCards
import com.schwarckstudio.lionfitness.ui.components.watch.color
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.watch.PulseZone

/**
 * Que el reloj está: su dibujo con un punto y, si mide, el pulso del color de su zona. Con el punto verde lleva este mismo entreno; en gris, está cerca pero aún no se ha abierto. Sin reloj no ocupa
 * nada. Tocarlo cuenta qué está haciendo.
 */
@Composable
fun WatchPill(state: ActiveWorkoutState, modifier: Modifier = Modifier, viewModel: WatchLinkViewModel = hiltViewModel()) {
    if (!Module.Watch.isOn) return
    val watch by viewModel.watch.collectAsStateWithLifecycle()
    val shared by viewModel.shared.collectAsStateWithLifecycle()
    val beats = state.liveStats.heartRate
    val isShared = state.isActive && shared == state.sessionId || beats > 0
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val motion = LionTheme.tokens.motion
    AnimatedVisibility(isShared || watch?.isReady == true, modifier, enter = scaleIn(tween(motion.short), 0.8f) + fadeIn(tween(motion.short)), exit = scaleOut(tween(motion.quick), 0.8f) + fadeOut(tween(motion.quick))) {
        val said = if (beats > 0) stringResource(R.string.watch_pill_beats, beats) else stringResource(R.string.watch_pill_said)
        PosterPill({ isOpen = true }, description = said, height = LionSize.Thumb + LionSpace.x16) { ink ->
            Box(Modifier.clearAndSetSemantics { }) {
                Icon(UiIcons.Watch, null, tint = ink, modifier = Modifier.size(LionIcon.Medium))
                Box(Modifier.align(Alignment.TopEnd).size(LionSpace.x6).background(if (isShared) LionTheme.colors.PositiveText else LionTheme.colors.TextTertiary, CircleShape))
            }
            if (beats > 0) {
                val zone = PulseZone.of(beats, state.topPulse)
                Icon(UiIcons.HeartFilled, null, tint = zone.color, modifier = Modifier.size(LionIcon.Tiny))
                Text("$beats", Modifier.clearAndSetSemantics { }, ink, style = LionType.number.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
    if (!isOpen) return
    val looks by viewModel.looks.collectAsStateWithLifecycle()
    LionSheet({ isOpen = false }, title = stringResource(if (isShared) R.string.watch_together else R.string.watch_near), subtitle = stringResource(if (isShared) R.string.watch_together_note else R.string.watch_near_note)) {
        WatchStatus(watch, Modifier.padding(bottom = LionSpace.x14))
        val spent = PulseZone.entries.zip(state.heart.zones.ifEmpty { List(PulseZone.entries.size) { 0L } }).associate { (zone, millis) -> zone to millis / 1000 }
        if (state.heart.count > 0) {
            val sets = state.exercises.flatMap { it.sets }.mapNotNull { set -> set.completedAt?.takeIf { set.isCompleted }?.let { it - state.startTime } }
            PulseCards(state.heart.average, state.heart.top, state.heart.line.since(state.startTime), spent.takeIf { it.values.any { seconds -> seconds > 0 } }.orEmpty(), sets, Modifier.padding(bottom = LionSpace.x10))
        }
        LionCard(Modifier.fillMaxWidth()) { Column { WatchTrainingRows(looks, viewModel::use) } }
    }
}
