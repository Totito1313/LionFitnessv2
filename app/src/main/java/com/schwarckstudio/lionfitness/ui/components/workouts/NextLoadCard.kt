package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.LoadReason
import com.schwarckstudio.lionfitness.domain.logic.NextLoad
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.localText

/** Qué peso probar y por qué. Con [onUse], para ponerlo en las series; sin él, solo se dice. */
@Composable
fun NextLoadCard(next: NextLoad, modifier: Modifier = Modifier, color: Color = LionTheme.colors.Cell, onUse: (() -> Unit)? = null, onDismiss: (() -> Unit)? = null) {
    val colors = LionTheme.colors
    LionCell(modifier.fillMaxWidth(), color = color, contentPadding = PaddingValues(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            IconCircle(
                when (next.reason) { LoadReason.Up -> UiIcons.ArrowUp; LoadReason.Reps -> UiIcons.Repeat; LoadReason.Down -> UiIcons.ArrowDown; LoadReason.Back -> UiIcons.Clock },
                color = if (next.reason == LoadReason.Up) colors.PositiveText else colors.InfoText
            )
            Text(stringResource(R.string.load_try, next.kilos.localText(2), next.reps), Modifier.weight(1f), style = LionType.title, color = colors.TextPrimary)
            if (onDismiss != null) LionIconButton(UiIcons.Close, stringResource(R.string.load_dismiss), onDismiss, size = LionSize.Medium)
        }
        Column(Modifier.padding(top = LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(next.why(), style = LionType.secondary, color = colors.TextSecondary)
            if (onUse != null) LionButton(stringResource(R.string.load_use), onUse, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, LionButtonSize.Medium)
        }
    }
}

@Composable
internal fun NextLoad.why(): String {
    val done = lastReps.map { it.toString() }.let { if (it.size > 1) it.dropLast(1).joinToString(", ") + inLanguage(" y ", " and ") + it.last() else it.first() }
    val kilos = lastKilos.localText(2)
    return when (reason) {
        LoadReason.Up -> stringResource(R.string.load_why_up, done, kilos)
        LoadReason.Reps -> stringResource(R.string.load_why_reps, done, kilos, reps)
        LoadReason.Down -> stringResource(R.string.load_why_down, done, kilos)
        LoadReason.Back -> pluralStringResource(R.plurals.load_why_back, daysAway, daysAway, kilos)
    }
}
