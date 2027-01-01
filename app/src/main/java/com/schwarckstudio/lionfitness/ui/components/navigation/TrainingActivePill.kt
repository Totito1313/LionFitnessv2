package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.kind
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText

/** El entrenamiento que sigue en marcha mientras se mira otra pantalla, con el color de su rutina. Al tocarlo se vuelve a él. */
@Composable
fun TrainingActivePill(state: ActiveWorkoutState, ownColor: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val total = state.completedSets + state.pendingSets
    val resting = state.isRestTimerRunning && state.restTimeTotal > 0
    val kind = remember(state.exercises) { state.kind }
    Row(
        modifier = modifier
            .pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide, onClickLabel = stringResource(R.string.train_pill_open), haptic = { tap() })
            .islandShadow()
            .height(LionTheme.tokens.island.rowHeight.dp)
            .poster(routineColor(ownColor, kind), CircleShape)
            .padding(start = LionSpace.x8, end = LionSpace.x18),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LionRing(
            progress = when {
                resting -> state.restTimeRemaining / state.restTimeTotal.toFloat()
                total > 0 -> state.completedSets / total.toFloat()
                else -> 0f
            },
            size = LionSize.Medium,
            stroke = 3.5.dp,
            color = LionTheme.colors.OnDark,
            track = LionTheme.colors.OnDark.copy(alpha = 0.28f)
        ) {
            Icon(if (resting) UiIcons.Timer else UiIcons.Barbell, null, tint = LionTheme.colors.OnDark, modifier = Modifier.size(LionIcon.Row))
        }
        Column(Modifier.padding(start = LionSpace.x10), verticalArrangement = Arrangement.Center) {
            Text(
                state.routineName, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.OnDark,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            val detail = when {
                resting -> stringResource(R.string.train_pill_rest, clockText(state.restTimeRemaining.toLong()))
                state.isPaused -> stringResource(R.string.train_pill_paused)
                else -> clockText(state.liveStats.durationSeconds)
            }
            Text(
                if (total > 0) "$detail  ·  ${state.completedSets}/$total" else detail,
                style = LionType.secondary, color = LionTheme.colors.OnDark.copy(alpha = LionVeil.Dense), maxLines = 1
            )
        }
    }
}
