package com.schwarckstudio.lionfitness.ui.components.muscles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.MetricPair
import com.schwarckstudio.lionfitness.domain.logic.MuscleThen
import com.schwarckstudio.lionfitness.domain.logic.measuredBy
import com.schwarckstudio.lionfitness.ui.components.journal.MoodPicker
import com.schwarckstudio.lionfitness.ui.components.journal.lookName
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.photos.PhotosCard
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.inShownLength
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate

/** El músculo antes y ahora: en cifras, en fotos y según lo ve su dueño. */
@Composable
internal fun BeforeAndNow(state: MuscleSheetState, onLook: (Int) -> Unit, onPhotos: () -> Unit) {
    val muscle = state.profile.muscle
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        SectionTitle(stringResource(R.string.then_title))
        state.then?.let { Figures(it, muscle.measuredBy?.label()) }
        PhotosCard(onPhotos, muscle = muscle)
        LionCell(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Text(stringResource(R.string.look_title), style = LionType.body, color = LionTheme.colors.TextPrimary)
            val today = LocalDate.now().toEpochDay()
            MoodPicker(state.look?.look?.takeIf { state.look.day == today }, onLook, nameOf = ::lookName)
            state.look?.takeIf { it.day != today }?.let { last ->
                Text(
                    stringResource(R.string.look_last, LocalDate.ofEpochDay(last.day).text("dMMM", appLocale), stringResource(lookName(last.look ?: 3)).lowercase()), style = LionType.caption,
                    color = LionTheme.colors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun Figures(then: MuscleThen, tape: String?) {
    LionCell(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(stringResource(R.string.then_since, then.since.text("dMMMy", appLocale)), style = LionType.caption, color = LionTheme.colors.TextSecondary)
        then.lift?.let { (name, pair) -> Change(name, pair, Units.weight, 0, pair.percent.signedText(0).percent(), 1 / Units.kilos) }
        if (then.lift != null && then.tape != null) Hairline()
        if (tape != null) then.tape?.let { Change(tape, it, Units.length, 1, it.delta.inShownLength().signedText(), 1 / Units.centimeters) }
        if (then.sets != null && (then.lift != null || then.tape != null)) Hairline()
        then.sets?.let { Change(stringResource(R.string.then_sets), it, "", 1, it.delta.signedText()) }
        then.look?.let { (before, after) ->
            Hairline()
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                Text(stringResource(R.string.then_look), Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                Text("${stringResource(lookName(before))} → ${stringResource(lookName(after))}", style = LionType.number, color = LionTheme.colors.TextPrimary)
            }
        }
        then.lift?.let { Text(stringResource(R.string.then_note), Modifier.padding(top = LionSpace.x2), style = LionType.caption, color = LionTheme.colors.TextSecondary) }
    }
}

@Composable
private fun Change(label: String, pair: MetricPair, unit: String, decimals: Int, delta: String, scale: Double = 1.0) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(label.replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text("${(pair.before * scale).localText(decimals)} → ${(pair.after * scale).localText(decimals)} $unit".trim(), style = LionType.number, color = LionTheme.colors.TextPrimary)
        Text(if (pair.delta == 0.0) "=" else delta, style = LionType.number, color = if (pair.delta > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary)
    }
}
