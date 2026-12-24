package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.blocks.icon
import com.schwarckstudio.lionfitness.ui.components.challenges.label
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que se hace a diario, a un toque desde Inicio. */
@Composable
internal fun QuickActionsCard(onTrain: () -> Unit, onRoutine: () -> Unit, onWeight: () -> Unit, onExercises: () -> Unit) {
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x8, vertical = LionSpace.x16)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Action(UiIcons.Play, R.string.home_action_train, onTrain, Modifier.weight(1f))
            Action(UiIcons.Layers, R.string.home_action_routine, onRoutine, Modifier.weight(1f))
            Action(UiIcons.Scale, R.string.home_action_weight, onWeight, Modifier.weight(1f))
            Action(UiIcons.Search, R.string.home_action_exercises, onExercises, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Action(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.pressable(onClick).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        IconCircle(icon, color = LionTheme.colors.OnPrimary, size = LionTheme.tokens.blocks.action.dp, background = LionTheme.colors.Primary)
        Text(
            stringResource(label), style = LionType.secondary, color = LionTheme.colors.TextPrimary, textAlign = TextAlign.Center, maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
