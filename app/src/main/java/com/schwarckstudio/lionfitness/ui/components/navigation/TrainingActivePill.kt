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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.kit.LionRing
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText

/** El entrenamiento que sigue en marcha mientras se mira otra pantalla. Al tocarlo se vuelve a él. */
@Composable
fun TrainingActivePill(state: ActiveWorkoutState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val total = state.completedSets + state.pendingSets
    val resting = state.isRestTimerRunning && state.restTimeTotal > 0
    Row(
        modifier = modifier
            .pressable(onClick, scaleDown = 0.97f, onClickLabel = stringResource(R.string.train_pill_open), haptic = { tap() })
            .softShadow(CircleShape)
            .height(58.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(LionTheme.colors.HeroStart, LionTheme.colors.HeroEnd)))
            .padding(start = 8.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LionRing(
            progress = when {
                resting -> state.restTimeRemaining / state.restTimeTotal.toFloat()
                total > 0 -> state.completedSets / total.toFloat()
                else -> 0f
            },
            size = 42.dp,
            stroke = 3.5.dp,
            color = Color.White,
            track = Color.White.copy(alpha = 0.28f)
        ) {
            Icon(if (resting) UiIcons.Timer else UiIcons.Barbell, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.padding(start = 10.dp), verticalArrangement = Arrangement.Center) {
            Text(
                state.routineName, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = Color.White,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            val detail = when {
                resting -> stringResource(R.string.train_pill_rest, clockText(state.restTimeRemaining.toLong()))
                state.isPaused -> stringResource(R.string.train_pill_paused)
                else -> clockText(state.liveStats.durationSeconds)
            }
            Text(
                if (total > 0) "$detail  ·  ${state.completedSets}/$total" else detail,
                style = LionType.secondary, color = Color.White.copy(alpha = 0.86f), maxLines = 1
            )
        }
    }
}
