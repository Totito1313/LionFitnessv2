package com.schwarckstudio.lionfitness.ui.screens.tools

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.leanIndex
import com.schwarckstudio.lionfitness.domain.logic.strengthPoints
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.body.bmi
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.paceText
import com.schwarckstudio.lionfitness.util.weighed

/** Las cuentas que se hacen en un gimnasio. El nombre va en la dirección de la pantalla. */
enum class Tool(@param:StringRes val title: Int, @param:StringRes val note: Int, val icon: ImageVector, val kind: RoutineKind) {
    Percent(R.string.tool_percent, R.string.tool_percent_note, UiIcons.Barbell, RoutineKind.Push),
    Effort(R.string.tool_effort, R.string.tool_effort_note, UiIcons.Level, RoutineKind.Pull),
    Points(R.string.tool_points, R.string.tool_points_note, UiIcons.Trophy, RoutineKind.Legs),
    Body(R.string.tool_body, R.string.tool_body_note, UiIcons.Scale, RoutineKind.Core),
    Pace(R.string.tool_pace, R.string.tool_pace_note, UiIcons.Timer, RoutineKind.Full)
}

/** Todas las herramientas o una de ellas. [exerciseId], el ejercicio del que se venía. */
@Composable
fun ToolsScreen(tool: Tool?, exerciseId: String?, viewModel: ToolsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(tool?.title ?: R.string.tools_title), onBackClick = { navigator.back() })
    if (state.isLoading) return
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        when (tool) {
            null -> {
                Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Tool.entries.forEach { one ->
                        LionPill(onClick = { navigator.navigate(Screen.Tools(one)) }) {
                            IconCircle(one.icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = one.kind.color)
                            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x14)) {
                                PillTitle(stringResource(one.title), lines = 2)
                                Text(state.summary(one) ?: stringResource(one.note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                            }
                            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
                        }
                    }
                }
                Text(stringResource(R.string.tools_note), style = LionType.caption, color = LionTheme.colors.TextSecondary, modifier = Modifier.padding(horizontal = LionSpace.x4))
            }
            Tool.Percent -> PercentTool(state, exerciseId)
            Tool.Effort -> EffortTool(state, exerciseId)
            Tool.Points -> PointsTool(state)
            Tool.Body -> BodyTool(state)
            Tool.Pace -> PaceTool(state)
        }
    }
}

/** El resultado con lo que ya se sabe de la persona; null si falta algo. */
@Composable
private fun ToolsUiState.summary(tool: Tool): String? = when (tool) {
    Tool.Percent -> lifts.firstOrNull()?.let { stringResource(R.string.tool_percent_yours, it.name, it.max.weighed(0)) }
    Tool.Effort, Tool.Pace -> if (tool == Tool.Pace) run?.let { (seconds, meters) -> stringResource(R.string.tool_pace_yours, paceText(seconds, meters), (meters / 1000).localText(1)) } else null
    Tool.Points -> weight?.let { strengthPoints(form, it, squat ?: 0.0, bench ?: 0.0, deadlift ?: 0.0) }?.let { stringResource(R.string.tool_points_yours, it.dots.localText(0), it.wilks.localText(0), it.gl.localText(1)) }
    Tool.Body -> bmi(weight, height)?.let { bmi ->
        val lean = leanIndex(weight, height, fat)
        if (lean == null) stringResource(R.string.tool_body_bmi, bmi.localText(1)) else stringResource(R.string.tool_body_yours, bmi.localText(1), lean.value.localText(1))
    }
}
