package com.schwarckstudio.lionfitness.ui.components.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.Advice
import com.schwarckstudio.lionfitness.domain.logic.BalancePair
import com.schwarckstudio.lionfitness.domain.logic.BlockLook
import com.schwarckstudio.lionfitness.domain.logic.BlockPage
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.Tip
import com.schwarckstudio.lionfitness.domain.logic.TipKind
import com.schwarckstudio.lionfitness.ui.components.blocks.ExerciseAdviceWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.Move
import com.schwarckstudio.lionfitness.ui.components.blocks.MuscleAdviceWidget
import com.schwarckstudio.lionfitness.ui.components.blocks.SaidWidget
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.weighed

/** Lo que toca saber en una pantalla. En Inicio, además, dónde pedir una rutina. */
@Composable
fun CoachCards(page: BlockPage, state: CoachUiState, onPainGone: () -> Unit) {
    val navigator = LocalNavigator.current
    val (rests, tips) = state.shownIn(page)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp)) {
        rests.forEach { AdviceCard(it, onPainGone = onPainGone) }
        tips.forEach { TipOf(it, state.makesRoutines) }
        if (page == BlockPage.Home && state.makesRoutines) RecommendRow { navigator.navigate(Screen.Recommend()) }
    }
}

@Composable
fun RecommendRow(modifier: Modifier = Modifier, onClick: () -> Unit) =
    TipCard(UiIcons.Bolt, LionTheme.colors.TextPrimary, stringResource(R.string.recommend_title), stringResource(R.string.recommend_note), null, modifier, onClick = onClick)

/** Un consejo en su tarjeta, con lo que se puede hacer al respecto. */
@Composable
fun TipOf(tip: Tip, makesRoutines: Boolean, modifier: Modifier = Modifier) {
    val navigator = LocalNavigator.current
    val (action, onAction) = tip.action(makesRoutines, { navigator.navigate(Screen.Recommend(it)) }, { navigator.navigate(Screen.ExerciseDetail(it)) })
    TipCard(tip.kind.icon, tip.kind.color, tip.title(), tip.text(), tip.kind.study, modifier, action, onAction)
}

@Composable
private fun Tip.action(makesRoutines: Boolean, onRoutine: (Muscle) -> Unit, onExercise: (String) -> Unit): Pair<String?, () -> Unit> {
    val muscle = muscles.firstOrNull()
    return when {
        kind == TipKind.Stalled && exercise != null -> stringResource(R.string.tip_see_exercise) to { onExercise(exercise.exerciseId) }
        makesRoutines && muscle != null && kind != TipKind.Over -> stringResource(R.string.tip_make_routine) to { onRoutine(muscle) }
        else -> null to {}
    }
}

val TipKind.icon: ImageVector
    get() = when (this) {
        TipKind.Behind, TipKind.Untouched -> UiIcons.Target
        TipKind.TooHard -> UiIcons.Level
        TipKind.FastLoss -> UiIcons.Scale
        TipKind.Over -> UiIcons.Layers
        TipKind.Stalled -> UiIcons.Trend
        TipKind.Unbalanced, TipKind.SideGap -> UiIcons.Scale
        TipKind.Protein -> UiIcons.Fridge
    }

private val TipKind.color: Color
    @Composable get() = when (this) {
        TipKind.TooHard, TipKind.FastLoss, TipKind.Over -> LionTheme.colors.WarningText
        TipKind.Stalled -> LionTheme.colors.PurpleText
        TipKind.Protein, TipKind.SideGap -> LionTheme.colors.TealText
        else -> LionTheme.colors.InfoText
    }

@Composable
private fun Tip.names(): String = muscles.joinToString(", ") { it.label.lowercase() }

@Composable
fun Tip.title(): String = when (kind) {
    TipKind.Behind -> stringResource(R.string.tip_behind_title, names())
    TipKind.TooHard -> stringResource(R.string.tip_hard_title)
    TipKind.FastLoss -> stringResource(R.string.tip_loss_title)
    TipKind.Over -> stringResource(R.string.tip_over_title, names())
    TipKind.Stalled -> stringResource(R.string.tip_stalled_title, exercise?.displayName()?.replaceFirstChar { it.uppercase() }.orEmpty())
    TipKind.Untouched -> stringResource(R.string.tip_untouched_title)
    TipKind.Unbalanced -> stringResource(
        when (balance?.pair) {
            BalancePair.QuadsHamstrings -> if (balance.isFirstShort) R.string.tip_more_hamstrings else R.string.tip_more_quads
            else -> if (balance?.isFirstShort == true) R.string.tip_more_pull else R.string.tip_more_push
        }
    )
    TipKind.SideGap -> stringResource(R.string.tip_side_title, sides?.metric?.label().orEmpty())
    TipKind.Protein -> stringResource(R.string.tip_protein_title, value.localText(0))
}

@Composable
fun Tip.text(): String = when (kind) {
    TipKind.Behind -> stringResource(R.string.tip_behind, value.localText(1), other.localText(0))
    TipKind.TooHard -> stringResource(R.string.tip_hard, value.localText(1))
    TipKind.FastLoss -> stringResource(R.string.tip_loss, value.localText(1), other.weighed(1))
    TipKind.Over -> stringResource(R.string.tip_over, value.localText(0), other.localText(0))
    TipKind.Stalled -> pluralStringResource(R.plurals.tip_stalled, value.toInt(), value.toInt())
    TipKind.Untouched -> stringResource(R.string.tip_untouched, names().replaceFirstChar { it.uppercase() })
    TipKind.Unbalanced -> pluralStringResource(R.plurals.tip_unbalanced, value.toInt(), value.toInt())
    TipKind.SideGap -> sides?.let { stringResource(R.string.tip_side, stringResource(if (it.difference > 0) R.string.side_right else R.string.side_left).lowercase(), value.localText(1)) }.orEmpty()
    TipKind.Protein -> stringResource(R.string.tip_protein, other.localText(1))
}

/** Lo primero que diría el entrenador, en un widget: tocarlo lleva a todo lo demás. */
@Composable
fun CoachCell(size: BlockSize, look: BlockLook?, page: BlockPage, state: CoachUiState, moves: Map<Muscle, List<Move>> = emptyMap()) {
    val navigator = LocalNavigator.current
    val (rests, tips) = state.shownIn(page)
    val name = stringResource(R.string.widget_advice)
    val open = { navigator.navigate(Screen.Coach) }
    val pain = rests.firstNotNullOfOrNull { (it as? Advice.RestPain)?.pain ?: (it as? Advice.WatchPain)?.pain }
    val tip = tips.firstOrNull()
    val short = state.shortMuscleIn(page)
    val stalled = tip?.exercise
    when {
        pain != null -> SaidWidget(size, name, UiIcons.Warning, LionTheme.colors.NegativeText, stringResource(R.string.advice_watch_title, pain.area.label), null, open)
        tip != null && short != null -> MuscleAdviceWidget(size, look, short, tip.value, tip.other, moves[short].orEmpty(), { navigator.navigate(Screen.Recommend(short)) }.takeIf { state.makesRoutines }, open)
        tip != null && stalled != null -> ExerciseAdviceWidget(size, stalled, pluralStringResource(R.plurals.widget_advice_stalled, tip.value.toInt(), tip.value.toInt()), tip.text(), open)
        tip != null -> SaidWidget(size, name, tip.kind.icon, tip.kind.color, tip.title(), tip.text(), open)
        else -> SaidWidget(size, name, UiIcons.Bolt, LionTheme.colors.TextPrimary, stringResource(R.string.recommend_title), stringResource(R.string.recommend_note)) { navigator.navigate(Screen.Recommend()) }
    }
}
