package com.schwarckstudio.lionfitness.ui.components.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Advice
import com.schwarckstudio.lionfitness.domain.logic.OpenPain
import com.schwarckstudio.lionfitness.domain.logic.Study
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text

/** Un consejo: qué conviene hacer, por qué, y el artículo en que se apoya. */
@Composable
fun TipCard(
    icon: ImageVector, color: Color, title: String, text: String, study: Study?, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}, onClick: (() -> Unit)? = null
) {
    LionCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            IconCircle(icon, color = color)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(title, style = LionType.title, color = LionTheme.colors.TextPrimary)
                Text(text, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                study?.let { SourceLink(it) }
                if (action != null) LionButton(action, onAction, style = LionButtonStyle.Secondary, size = LionButtonSize.Small)
            }
        }
    }
}

/** «Bickel et al., 2011»: al tocarlo se abre el artículo. */
@Composable
fun SourceLink(study: Study, modifier: Modifier = Modifier) {
    val browser = LocalUriHandler.current
    Text(
        stringResource(R.string.study_source, study.authors, study.year), modifier.pressable({ runCatching { browser.openUri(study.url) } }, role = Role.Button).heightIn(min = LionSize.Small).wrapContentHeight(),
        style = LionType.caption, color = LionTheme.colors.AccentText
    )
}

/** El consejo con sus datos. [onPainGone]: la persona dice que ya no molesta. */
@Composable
fun AdviceCard(advice: Advice, modifier: Modifier = Modifier, onPainGone: (() -> Unit)? = null) {
    val colors = LionTheme.colors
    val painGone = if (onPainGone != null) stringResource(R.string.advice_pain_gone) else null
    when (advice) {
        is Advice.RestPain -> TipCard(
            UiIcons.Warning, colors.NegativeText, stringResource(R.string.advice_rest_title, advice.pain.area.label), stringResource(R.string.advice_rest, advice.pain.said()), null, modifier,
            painGone, { onPainGone?.invoke() }
        )
        is Advice.WatchPain -> TipCard(
            UiIcons.Eye, colors.WarningText, stringResource(R.string.advice_watch_title, advice.pain.area.label), stringResource(R.string.advice_watch, advice.pain.said()), advice.study, modifier,
            painGone, { onPainGone?.invoke() }
        )
        is Advice.ShortBreak -> TipCard(
            UiIcons.Clock, colors.InfoText, pluralStringResource(R.plurals.advice_short_title, advice.days, advice.days), stringResource(R.string.advice_short), advice.study, modifier
        )
        is Advice.LongBreak -> TipCard(
            UiIcons.Undo, colors.InfoText, stringResource(R.string.advice_long_title), pluralStringResource(R.plurals.advice_long, advice.days, advice.days, advice.dropPercent), advice.study, modifier
        )
        is Advice.LowEnergy -> TipCard(
            UiIcons.Drop, colors.WarningText, stringResource(R.string.advice_energy_title), stringResource(R.string.advice_energy, advice.times), advice.study, modifier
        )
        is Advice.KeepHabit -> TipCard(
            UiIcons.Flame, colors.WarningText, stringResource(R.string.advice_habit_title), pluralStringResource(R.plurals.advice_habit, advice.streak, advice.streak), advice.study, modifier
        )
        is Advice.KeepWithLess -> TipCard(
            UiIcons.Layers, colors.InfoText, stringResource(R.string.advice_less_title), stringResource(R.string.advice_less, advice.usual, advice.enough), advice.study, modifier
        )
    }
}

/** «El 3 dic, con Press de banca.» */
@Composable
private fun OpenPain.said(): String {
    val date = day.text("dMMM", appLocale)
    return if (exercises.isEmpty()) stringResource(R.string.advice_pain_day, date) else stringResource(R.string.advice_pain_with, date, exercises.joinToString(", "))
}

/** Todo junto, para leerlo con calma: descansar activo, no perder músculo, volver de un parón o de una lesión y mantener el hábito. */
@Composable
fun RestGuideSheet(onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.guide_title), subtitle = stringResource(R.string.guide_note), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
            Chapter(UiIcons.Bicycle, stringResource(R.string.guide_active), stringResource(R.string.guide_active_text), Study.ActiveRecovery)
            Chapter(UiIcons.Barbell, stringResource(R.string.guide_muscle), stringResource(R.string.guide_muscle_text), Study.Maintenance)
            Chapter(UiIcons.Undo, stringResource(R.string.guide_break), stringResource(R.string.guide_break_text), Study.Detraining)
            Chapter(UiIcons.Eye, stringResource(R.string.guide_pain), stringResource(R.string.guide_pain_text), Study.PainMonitoring)
            Chapter(UiIcons.Repeat, stringResource(R.string.guide_side), stringResource(R.string.guide_side_text), Study.OtherSide)
            Chapter(UiIcons.Drop, stringResource(R.string.guide_deload), stringResource(R.string.guide_deload_text), Study.Deload)
            Chapter(UiIcons.Flame, stringResource(R.string.guide_habit), stringResource(R.string.guide_habit_text), Study.Habits)
        }
    }
}

@Composable
private fun Chapter(icon: ImageVector, title: String, text: String, study: Study) {
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        IconCircle(icon, color = LionTheme.colors.InfoText)
        Column(Modifier.weight(1f)) {
            Text(title, style = LionType.title, color = LionTheme.colors.TextPrimary)
            Text(text, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            SourceLink(study)
        }
    }
}
