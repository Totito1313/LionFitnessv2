package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.iconGesture
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que se hace a diario, a un toque desde Inicio: cuatro cosas hermanas en una sola píldora. */
@Composable
internal fun QuickActionsCard(onTrain: () -> Unit, onRoutine: () -> Unit, onWeight: () -> Unit, onExercises: () -> Unit) {
    LionCard(Modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(horizontal = LionSpace.x6)) {
        BoxWithConstraints {
            // Con la letra grande no caben al lado: el dibujo sube encima de su nombre
            val isTight = maxWidth < RoomForNames * LocalDensity.current.fontScale
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val each = if (isTight) Modifier.weight(1f) else Modifier
                Action(UiIcons.PlayCircle, R.string.home_quick_free, R.string.home_action_train, isTight, onTrain, each)
                Action(UiIcons.Plus, R.string.home_quick_routine, R.string.home_action_routine, isTight, onRoutine, each)
                Action(UiIcons.Scale, R.string.home_quick_weight, R.string.home_action_weight, isTight, onWeight, each)
                Action(UiIcons.Search, R.string.home_quick_search, R.string.home_action_exercises, isTight, onExercises, each)
            }
        }
    }
}

private val RoomForNames = 318.dp

@Composable
private fun Action(icon: ImageVector, @StringRes label: Int, @StringRes meaning: Int, isTight: Boolean, act: () -> Unit, modifier: Modifier) {
    val colors = LionTheme.colors
    val source = remember { MutableInteractionSource() }
    val description = stringResource(meaning)
    val name = LionType.body.copy(fontWeight = FontWeight.SemiBold)
    val press = modifier.pressable(act, source = source).heightIn(min = LionSize.Row).clearAndSetSemantics { contentDescription = description; role = Role.Button; onClick { act(); true } }
    val drawn: @Composable () -> Unit = { Icon(icon, null, tint = colors.TextPrimary, modifier = Modifier.size(LionIcon.Row).iconGesture(source, icon)) }
    if (isTight) Column(press.padding(vertical = LionSpace.x10), Arrangement.spacedBy(LionSpace.x4, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        drawn()
        Text(stringResource(label), style = LionType.secondary, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    } else Row(press.padding(horizontal = LionSpace.x8), Arrangement.spacedBy(LionSpace.x6), Alignment.CenterVertically) {
        drawn()
        Text(stringResource(label), style = name, color = colors.TextPrimary, maxLines = 1)
    }
}
