package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LocalPosterSource
import com.schwarckstudio.lionfitness.ui.components.kit.frostControl
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.detail.PosterButton
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText

/** Lo mismo con texto. Con [filled], entero: lo que más conviene tocar. */
@Composable
fun PosterPill(
    onClick: () -> Unit, modifier: Modifier = Modifier, onClickLabel: String? = null, description: String? = null, filled: Boolean = false, height: Dp = LionTheme.tokens.topBar.buttonSize.dp,
    content: @Composable RowScope.(ink: Color) -> Unit
) {
    val colors = LionTheme.colors
    val isGlass = LocalPosterSource.current != null
    Row(
        modifier.pressable(onClick, onClickLabel = onClickLabel).height(height)
            .then(if (isGlass && !filled) Modifier.frostControl(LionShapes.Pill, colors.CardBackground) else Modifier.clip(LionShapes.Pill).background(if (filled) colors.OnDark else colors.OnDark.copy(alpha = LionTheme.tokens.poster.button)))
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier).padding(horizontal = LionSpace.x16),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8, Alignment.CenterHorizontally)
    ) { content(if (filled) colors.Ink else if (isGlass) colors.TextPrimary else colors.OnDark) }
}

/**
 * Lo de arriba: salir sin terminar, qué se entrena y cuánto va, y terminar. El reloj se toca para pausarlo. Con [restLeft], lo que
 * queda del descanso mientras se mira otra cosa: tocarlo vuelve a él.
 */
@Composable
fun WorkoutHeader(state: ActiveWorkoutState, restLeft: Int?, onBack: () -> Unit, onTogglePause: () -> Unit, onRest: () -> Unit, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    val bold = LionType.body.copy(fontWeight = FontWeight.Bold)
    Row(
        modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = LionSpace.x14, vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        PosterButton(UiIcons.ChevronDown, stringResource(R.string.train_back), onBack)
        Row(Modifier.weight(1f)) {
            if (restLeft != null) PosterPill(onRest, filled = true, onClickLabel = stringResource(R.string.train_rest_back)) { ink ->
                Icon(UiIcons.Timer, stringResource(R.string.train_rest), tint = ink, modifier = Modifier.size(LionIcon.Small))
                Text(clockText(restLeft.toLong()), style = LionType.number.copy(fontWeight = FontWeight.Bold), color = ink)
            } else PosterPill(onTogglePause, onClickLabel = stringResource(if (state.isPaused) R.string.train_resume else R.string.train_pause)) { ink ->
                // Siempre a la vista: sin él nadie sabría que el reloj se toca
                Icon(if (state.isPaused) UiIcons.Play else UiIcons.Pause, if (state.isPaused) stringResource(R.string.train_paused) else null, tint = ink, modifier = Modifier.size(LionIcon.Small))
                Text(state.routineName, Modifier.weight(1f, fill = false), ink, style = bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(clockText(state.liveStats.durationSeconds), style = LionType.number.copy(fontWeight = FontWeight.Bold), color = ink)
                if (!state.isPaused && state.liveStats.heartRate > 0) {
                    Icon(UiIcons.HeartFilled, null, tint = ink, modifier = Modifier.size(LionIcon.Tiny))
                    Text(state.liveStats.heartRate.toString(), style = LionType.number, color = ink)
                }
            }
        }
        PosterPill(onFinish) { ink ->
            Icon(UiIcons.Check, null, tint = ink, modifier = Modifier.size(LionIcon.Small))
            Text(stringResource(R.string.train_finish), style = bold, color = ink)
        }
    }
}
