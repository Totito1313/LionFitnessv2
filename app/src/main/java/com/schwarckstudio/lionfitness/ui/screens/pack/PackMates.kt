package com.schwarckstudio.lionfitness.ui.screens.pack

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Pack
import com.schwarckstudio.lionfitness.domain.logic.PackMate
import com.schwarckstudio.lionfitness.domain.logic.PackMood
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionToast
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.fadingHorizontalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterPill
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.weighed
import kotlinx.coroutines.delay

/** Por dónde va cada uno de la manada, sobre el cartel del entreno. Tocarla abre la sala. Fuera de una sala no hay nada. */
@Composable
fun PackStrip(modifier: Modifier = Modifier, viewModel: PackViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val workout by viewModel.workout.collectAsStateWithLifecycle()
    var isOpen by rememberSaveable { mutableStateOf(false) }
    if (isOpen) PackSheet({ isOpen = false })
    val pack = state.pack
    val haptics = rememberLionHaptics()
    val toasts = LocalToasts.current
    val nameless = stringResource(R.string.pack_nameless)
    val roared = stringResource(R.string.pack_roared, "%s")
    val sent = stringResource(R.string.pack_roar_sent)
    LaunchedEffect(Unit) {
        viewModel.roars.collect { name ->
            haptics.roar()
            toasts.show(LionToast(roared.replace("%s", name.ifEmpty { nameless }), LionTone.Accent, UiIcons.Roar))
        }
    }
    AnimatedVisibility(pack.isActive, modifier) {
        val now = rememberClock(pack.mates)
        val turn = Pack.turnAt(workout.next?.exercise, workout.restTimeRemaining, workout.isRestTimerRunning, pack.mates, now)
        Row(Modifier.fillMaxWidth().fadingHorizontalScroll().padding(horizontal = LionSpace.x14, vertical = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (pack.mates.isEmpty()) PosterPill({ isOpen = true }, onClickLabel = stringResource(R.string.pack_see)) { ink ->
                Icon(UiIcons.Users, null, Modifier.size(LionIcon.Row), ink)
                Text(stringResource(if (pack.isJoined) R.string.pack_waiting else R.string.pack_joining), color = ink, style = LionType.control.copy(fontWeight = FontWeight.Bold))
            }
            // Con uno solo hay sitio para decir también en qué está
            if (pack.mates.isNotEmpty()) PosterPill({ if (viewModel.roar()) { haptics.roar(); toasts.show(LionToast(sent, LionTone.Accent, UiIcons.Roar)) } }, description = stringResource(R.string.pack_roar)) { ink -> Icon(UiIcons.Roar, null, Modifier.size(LionIcon.Row), ink) }
            pack.mates.forEach { mate -> key(mate.status.id) { MatePill(mate, now, isTurn = mate == turn, isFull = pack.mates.size == 1, state.names) { isOpen = true } } }
        }
    }
}

@Composable
private fun MatePill(mate: PackMate, now: Long, isTurn: Boolean, isFull: Boolean, names: Map<String, String>, onClick: () -> Unit) = PosterPill(onClick, onClickLabel = stringResource(R.string.pack_see), filled = isTurn) { ink ->
    Initial(mate, ink, if (isTurn) LionTheme.colors.OnDark else LionTheme.colors.CardBackground, LionSize.Small)
    Text(mate.shownName(), color = ink, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1)
    Text(if (isTurn) stringResource(R.string.pack_turn) else mate.told(now, isFull, names), color = ink, style = LionType.control, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Su inicial en un círculo. */
@Composable
internal fun Initial(mate: PackMate, background: Color, ink: Color, size: androidx.compose.ui.unit.Dp = LionSize.Thumb) = Box(Modifier.size(size).background(background, CircleShape).clearAndSetSemantics {}, Alignment.Center) {
    Text(mate.shownName().take(1).uppercase(), color = ink, style = (if (size == LionSize.Thumb) LionType.title else LionType.secondary).copy(fontWeight = FontWeight.Bold))
}

@Composable
internal fun SameIcon() = IconCircle(UiIcons.Barbell, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = LionTheme.colors.RoutineLegs)

@Composable
internal fun PackMate.shownName(): String = status.name.ifBlank { stringResource(R.string.pack_nameless) }

/** «Serie 2 de 4», «Descansa 0:45», «Terminó». Con [full], también el ejercicio, como se llama aquí si está en [names]. */
@Composable
internal fun PackMate.told(now: Long, full: Boolean, names: Map<String, String>): String {
    if (isSilent(now)) return stringResource(R.string.pack_silent)
    val left = restLeft(now)
    val doing = when (status.mood) {
        PackMood.Rest -> if (left > 0) stringResource(R.string.pack_resting, clockText(left.toLong())) else stringResource(R.string.pack_ready)
        PackMood.Set -> if (status.set > 0) stringResource(R.string.pack_set, status.set, status.sets) else stringResource(R.string.pack_ready)
        PackMood.Paused -> stringResource(R.string.pack_paused)
        PackMood.Done -> return pluralStringResource(R.plurals.pack_done, status.done, status.done)
        PackMood.Waiting, PackMood.Gone -> return stringResource(R.string.pack_not_yet)
    }
    return if (full) listOfNotNull(status.exerciseId?.let(names::get) ?: status.exercise, doing).joinToString(" · ") else doing
}

/** Lo último que levantó. */
@Composable
internal fun Mark.told(): String = if (weight > 0) "${weight.weighed()} × $reps" else "× $reps"

/** La hora, segundo a segundo mientras alguien descansa; si no, de vez en cuando, para notar a quién se le fue la señal. */
@Composable
internal fun rememberClock(mates: List<PackMate>): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(mates) {
        while (true) {
            now = System.currentTimeMillis()
            delay(if (mates.any { it.restLeft(now) > 0 }) 1_000L else 15_000L)
        }
    }
    return now
}
