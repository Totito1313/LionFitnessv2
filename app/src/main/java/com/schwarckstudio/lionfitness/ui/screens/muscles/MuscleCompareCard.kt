package com.schwarckstudio.lionfitness.ui.screens.muscles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ExerciseNumbers
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.percent

/** Dos ejercicios del mismo músculo, uno al lado del otro: cuál sube más. */
@Composable
internal fun CompareCard(pair: Pair<ExerciseNumbers, ExerciseNumbers>, onOpen: () -> Unit) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x16)) {
            Half(pair.first, LionTheme.colors.Chart, Modifier.weight(1f))
            Half(pair.second, LionTheme.colors.ChartSecond, Modifier.weight(1f))
        }
        LionButton(stringResource(R.string.compare_open), onOpen, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, LionButtonSize.Medium)
    }
}

@Composable
private fun Half(numbers: ExerciseNumbers, color: Color, modifier: Modifier) {
    val colors = LionTheme.colors
    val name = numbers.exercise.displayName().replaceFirstChar { it.uppercase() }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Text(name, style = LionType.secondary, color = colors.TextPrimary, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (numbers.points.size > 1) LionSparkline(
            numbers.points.map { it.max }, stringResource(R.string.compare_trend, name), Modifier.fillMaxWidth().height(LionSize.Large), days = numbers.points.map { it.day.toEpochDay() }, color = color
        )
        val growth = numbers.monthlyGrowth
        Text(growth?.let { ((if (it > 0) "+" else "") + it.localText(1)).percent() } ?: numbers.times.toString(), style = LionType.stat, color = colors.TextPrimary)
        Text(stringResource(if (growth != null) R.string.compare_monthly else R.string.compare_times), style = LionType.caption, color = colors.TextSecondary)
    }
}
