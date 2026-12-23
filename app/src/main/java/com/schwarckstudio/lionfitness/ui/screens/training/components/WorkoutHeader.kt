package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionSegments
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.localText

/** Cabecera fija: qué se entrena, cuánto va y cuánto falta. El reloj se toca para pausarlo. */
@Composable
fun WorkoutHeader(
    state: ActiveWorkoutState,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LionTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = LionSpace.x16)
            .padding(top = LionSpace.x8, bottom = LionSpace.x12)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LionIconButton(UiIcons.ChevronDown, stringResource(R.string.train_back), onBack)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(
                    text = state.routineName,
                    style = LionType.stat,
                    color = colors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                // Va sobre el fondo, que aquí cambia de color: en gris no siempre se leería
                val clockColor = if (state.isPaused) colors.WarningText else colors.TextPrimary
                Row(
                    modifier = Modifier
                        .clip(LionShapes.Pill)
                        .pressable(
                            onTogglePause,
                            onClickLabel = stringResource(if (state.isPaused) R.string.train_resume else R.string.train_pause)
                        )
                        .heightIn(min = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
                ) {
                    Icon(if (state.isPaused) UiIcons.Play else UiIcons.Timer, null, tint = clockColor, modifier = Modifier.size(LionIcon.Small))
                    Text(clockText(state.liveStats.durationSeconds), style = LionType.number, color = clockColor)
                    if (state.isPaused) {
                        Text(stringResource(R.string.train_paused), style = LionType.secondary, color = clockColor)
                    } else if (state.liveStats.heartRate > 0) {
                        Spacer(Modifier.size(LionSpace.x4))
                        Icon(UiIcons.HeartFilled, null, tint = colors.AccentRed, modifier = Modifier.size(LionIcon.Tiny))
                        Text(state.liveStats.heartRate.toString(), style = LionType.number, color = clockColor)
                    }
                }
            }
            LionButton(stringResource(R.string.train_finish), onFinish, size = LionButtonSize.Medium)
        }
        if (state.exercises.isNotEmpty()) {
            Spacer(Modifier.height(LionSpace.x14))
            LionSegments(state.exercises.map { if (it.sets.isEmpty()) 0f else it.completedSets / it.sets.size.toFloat() })
            Spacer(Modifier.height(LionSpace.x8))
            Row {
                Text(
                    text = stringResource(R.string.train_sets_done, state.completedSets, state.completedSets + state.pendingSets),
                    style = LionType.secondary,
                    color = colors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text("${state.liveStats.totalVolumeKg.localText(0)} kg", style = LionType.secondary, color = colors.TextPrimary)
            }
        }
    }
}
