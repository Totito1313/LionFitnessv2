package com.schwarckstudio.lionfitness.ui.screens.statistics

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Progreso antes del primer entreno: desde dónde se parte y qué se verá aquí, sin enseñar cifras que no existen. */
@Composable
internal fun ProgressEmpty(padding: PaddingValues, onStart: () -> Unit) {
    val colors = LionTheme.colors
    Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(padding), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        EmptyPoster(
            stringResource(R.string.stats_empty_title), stringResource(R.string.stats_empty_message), colors.RoutinePull, Modifier.padding(bottom = LionSpace.x4),
            button = { LionButton(stringResource(R.string.workouts_empty_start), onStart, Modifier.fillMaxWidth(0.72f), icon = UiIcons.Play, tone = colors.OnDark) }
        ) { BodyPoster(BodyWork(), LionTheme.tokens.poster.body.dp, centerX = 0.84f, focusY = 0.5f, tone = colors.RoutinePull) }
        ListLabel(stringResource(R.string.stats_empty_what))
        Promise(UiIcons.Trend, colors.RoutinePush, R.string.stats_strength, R.string.stats_empty_strength)
        Promise(UiIcons.Weight, colors.RoutineCore, R.string.report_volume, R.string.stats_empty_kilos)
        Promise(UiIcons.Trophy, colors.RoutineOchre, R.string.stats_records, R.string.stats_empty_records)
        Promise(UiIcons.Scale, colors.RoutineFull, R.string.stats_muscles, R.string.stats_empty_muscles)
    }
}

@Composable
private fun Promise(icon: ImageVector, color: Color, @StringRes title: Int, @StringRes text: Int) = LionPill {
    IconCircle(icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = color)
    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
        PillTitle(stringResource(title))
        Text(stringResource(text), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}
