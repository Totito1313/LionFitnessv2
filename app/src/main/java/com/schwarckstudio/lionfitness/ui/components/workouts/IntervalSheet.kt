package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.IntervalKind
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.clockText

private const val MostRounds = 60
private const val MostMinutes = 60

/** «Cada minuto, 10 vueltas», «Contra el reloj, 10 min» o «8 × 20 s y 10 s de pausa». */
@Composable
fun Interval.told(): String = when (kind) {
    IntervalKind.Emom -> stringResource(R.string.interval_emom, if (workSeconds == 60) kind.label else stringResource(R.string.interval_every, clockText(workSeconds.toLong())), pluralStringResource(R.plurals.interval_rounds, rounds, rounds))
    IntervalKind.Amrap -> stringResource(R.string.interval_amrap, kind.label, workSeconds / 60)
    IntervalKind.Tabata -> stringResource(R.string.interval_tabata, rounds, workSeconds, restSeconds)
}

/** Hacer un ejercicio, o una superserie, con el reloj: cada minuto, contra el tiempo o a intervalos. Null al guardar es volver a las series de siempre. */
@Composable
fun IntervalSheet(current: Interval?, onChange: (Interval?) -> Unit, onDismiss: () -> Unit) {
    var saved by rememberSaveable { mutableStateOf((current ?: Interval.usual(IntervalKind.Emom)).write()) }
    val shown = Interval.read(saved) ?: Interval.usual(IntervalKind.Emom)
    val edit = { next: Interval -> saved = next.write() }
    LionSheet(onDismiss, title = stringResource(R.string.interval_title), subtitle = shown.told()) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTabs(IntervalKind.entries.map { it.label }, shown.kind.ordinal, { at -> IntervalKind.entries[at].let { if (it != shown.kind) edit(Interval.usual(it)) } })
            Text(shown.kind.note, color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            when (shown.kind) {
                IntervalKind.Emom -> {
                    Asked(stringResource(R.string.interval_rounds_ask)) { LionStepper(shown.rounds, { edit(shown.copy(rounds = it)) }, 2..MostRounds, it) }
                    Asked(stringResource(R.string.interval_every_ask)) { LionStepper(shown.workSeconds, { edit(shown.copy(workSeconds = it)) }, 30..300, it, step = 15, valueText = clockText(shown.workSeconds.toLong())) }
                }
                IntervalKind.Amrap -> Asked(stringResource(R.string.interval_minutes_ask)) { LionStepper(shown.workSeconds / 60, { edit(shown.copy(workSeconds = it * 60)) }, 1..MostMinutes, it, unit = "min") }
                IntervalKind.Tabata -> {
                    Asked(stringResource(R.string.interval_rounds_ask)) { LionStepper(shown.rounds, { edit(shown.copy(rounds = it)) }, 2..MostRounds, it) }
                    Asked(stringResource(R.string.interval_work_ask)) { LionStepper(shown.workSeconds, { edit(shown.copy(workSeconds = it)) }, 5..300, it, step = 5, unit = "s") }
                    Asked(stringResource(R.string.interval_rest_ask)) { LionStepper(shown.restSeconds, { edit(shown.copy(restSeconds = it)) }, 5..300, it, step = 5, unit = "s") }
                }
            }
            LionButton(stringResource(R.string.interval_use), { onChange(shown) }, Modifier.fillMaxWidth().padding(top = LionSpace.x4))
            if (current != null) LionButton(stringResource(R.string.interval_none), { onChange(null) }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
        }
    }
}

@Composable
private fun Asked(label: String, control: @Composable (label: String) -> Unit) = Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(label, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body)
    control(label)
}
