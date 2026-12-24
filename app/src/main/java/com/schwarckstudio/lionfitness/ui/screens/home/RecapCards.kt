package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.WeekRecap
import com.schwarckstudio.lionfitness.domain.logic.YearPage
import com.schwarckstudio.lionfitness.domain.logic.YearRecap
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.MuscleCloseUp
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.routines.detail.text
import com.schwarckstudio.lionfitness.ui.screens.statistics.background
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.signedText

/**
 * La semana que se acaba, en tres cifras, y lo único que se propone para la siguiente: una lista de pendientes no la hace nadie.
 * [onFix] hace una rutina para el músculo que se quedó corto; null si la app no hace rutinas.
 */
@Composable
fun WeekRecapCard(recap: WeekRecap, onHide: () -> Unit, onOpen: () -> Unit, onFix: ((Muscle) -> Unit)?) {
    val colors = LionTheme.colors
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12), onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.recap_title), Modifier.semantics { heading() }, colors.TextPrimary, style = LionType.section)
                Text((recap.monday..recap.monday.plusDays(6)).text(), style = LionType.secondary, color = colors.TextSecondary)
            }
            LionIconButton(UiIcons.Close, stringResource(R.string.recap_hide), onHide, size = LionSize.Small, background = colors.Neutral)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            // Con entrenos de más, «5 de 4» no se entiende
            val planned = recap.planned?.takeIf { it >= recap.workouts }
            Told(if (planned != null) stringResource(R.string.recap_of, recap.workouts, planned) else recap.workouts.toString(), pluralStringResource(R.plurals.workouts_unit, planned ?: recap.workouts), Modifier.weight(1f))
            Told(recap.kilos.localText(0), stringResource(R.string.widget_kilos), Modifier.weight(1.2f))
            Told(recap.records.toString(), pluralStringResource(R.plurals.year_records_unit, recap.records), Modifier.weight(0.8f), if (recap.records > 0) colors.GoldText else colors.TextPrimary)
        }
        recap.change?.takeIf { it > 0 }?.let { Text(stringResource(R.string.recap_more, "${it.signedText(0)} kg"), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = colors.PositiveText) }
        val gap = recap.gap
        if (gap != null) Row(
            Modifier.fillMaxWidth().clip(LionShapes.RowPill).background(colors.Cell).padding(LionSpace.x10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)
        ) {
            Box(Modifier.size(LionSize.Thumb).clip(CircleShape).background(colors.CardBackground)) { MuscleCloseUp(setOf(gap.muscle), Modifier.fillMaxSize()) }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.recap_one), style = LionType.secondary, color = colors.TextSecondary)
                Text(stringResource(R.string.recap_gap, gap.muscle.label, gap.sets.toDouble().localText(1), gap.goal.from), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
            }
        }
        if (gap != null && onFix != null) LionButton(stringResource(R.string.recap_fix), { onFix(gap.muscle) }, Modifier.fillMaxWidth(), icon = UiIcons.Bolt)
        if (recap.reachedAll) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Icon(UiIcons.Check, null, Modifier.size(LionIcon.Medium), colors.PositiveText)
            Text(stringResource(R.string.recap_all), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
        }
    }
}

/** Una cifra y lo que es. Se encoge antes que cortarse. */
@Composable
private fun Told(value: String, unit: String, modifier: Modifier, color: Color = LionTheme.colors.TextPrimary) = Column(modifier.semantics(mergeDescendants = true) {}) {
    BasicText(value, style = LionType.headline.copy(color = color), maxLines = 1, autoSize = TextAutoSize.StepBased(LionType.title.fontSize, LionType.headline.fontSize))
    Text(unit, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1)
}

/** La portada de «Tu año» en pequeño: el mismo color y el mismo cuerpo que se abren detrás. */
@Composable
fun YearCard(year: YearRecap, onOpen: () -> Unit) {
    val ink = LionTheme.colors.OnDark
    Box(
        Modifier.fillMaxWidth().height(YearHeight * LocalDensity.current.fontScale.coerceIn(1f, 1.35f)).pressable(onOpen, scaleDown = LionTheme.tokens.motion.pressWide).clip(LionShapes.Card).background(YearPage.Cover.background(year))
            .semantics(mergeDescendants = true) {}
    ) {
        BodyPoster(year.work, YearBody, centerX = 0.8f, focusY = 0.5f)
        Column(Modifier.fillMaxHeight().fillMaxWidth(0.68f).padding(LionSpace.x18), verticalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.year_cover), style = LionType.title.copy(fontWeight = FontWeight.Bold), color = ink)
            BasicText(year.year.toString(), style = LionType.clock.copy(color = ink, lineHeight = TextUnit.Unspecified), maxLines = 1, autoSize = TextAutoSize.StepBased(LionType.headline.fontSize, LionType.clock.fontSize))
        }
    }
}

private val YearHeight = 168.dp
private val YearBody = 420.dp
