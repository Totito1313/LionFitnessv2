package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.VitalEntity
import com.schwarckstudio.lionfitness.data.model.Vital
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalText
import java.time.LocalDate

/** Lo que midió el reloj sin pedírselo: la última noche en grande y, debajo, lo demás que haya. Tocarla enseña cómo ha ido cada cosa. */
@Composable
internal fun RestCard(vitals: Map<Vital, List<VitalEntity>>, onOpen: () -> Unit) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14), onClick = onOpen) {
    val lead = vitals[Vital.SLEEP]?.last()
    if (lead != null) Column(Modifier.semantics(mergeDescendants = true) { }) {
        Text(stringResource(if (lead.day == LocalDate.now().toEpochDay()) R.string.rest_last_night else R.string.rest_night_of, lead.date), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Text(lead.said(), style = LionType.display, color = LionTheme.colors.TextPrimary)
    }
    // De dos en dos: con la letra grande, cuatro en fila no caben
    vitals.filterKeys { it != Vital.SLEEP }.values.map { it.last() }.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            pair.forEach { one ->
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) { }) {
                    Text(figureWithUnit(one.value.localText(one.vital.decimals), one.vital.unit), style = LionType.title, color = LionTheme.colors.TextPrimary)
                    Text(stringResource(one.vital.label), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

/** Cada cosa, con su línea en el tiempo y qué es. */
@Composable
internal fun RestSheet(vitals: Map<Vital, List<VitalEntity>>, onDismiss: () -> Unit) = LionSheet(
    onDismiss, title = stringResource(R.string.vitals_title), subtitle = stringResource(R.string.rest_from, vitals.values.flatten().map { it.source }.distinct().joinToString(", "))
) {
    Column(Modifier.fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x24)) { vitals.values.forEach { VitalHistory(it) } }
}

@Composable
private fun VitalHistory(entries: List<VitalEntity>) {
    var selected by remember(entries) { mutableStateOf<Int?>(null) }
    val shown = entries[selected?.coerceAtMost(entries.lastIndex) ?: entries.lastIndex]
    val locale = appLocale
    val name = stringResource(shown.vital.label)
    Column {
        Column(Modifier.semantics(mergeDescendants = true) { }) {
            Text(name, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            Text(if (shown.vital == Vital.SLEEP) figureWithUnit(shown.said(), "") else figureWithUnit(shown.value.localText(shown.vital.decimals), shown.vital.unit), style = LionType.display, color = LionTheme.colors.TextPrimary)
            Text(if (selected == null) stringResource(shown.vital.note) else shown.date, style = LionType.body, color = LionTheme.colors.TextSecondary)
        }
        if (entries.size < 2) return@Column
        Spacer(Modifier.height(LionSpace.x12))
        LionLineChart(
            values = entries.map { it.value }, days = entries.map { it.day }, startLabel = entries.first().date, endLabel = entries.last().date, selected = selected, onSelect = { selected = it },
            description = "$name. ${entries.last().said()}", format = { it.toLocalText(locale, shown.vital.decimals) }
        )
    }
}

private val VitalEntity.date: String @Composable get() = LocalDate.ofEpochDay(day).text("dMMM", appLocale)

/** «7 h 12 min» lo dormido; lo demás, con su unidad. */
@Composable
private fun VitalEntity.said(): String = if (vital == Vital.SLEEP) durationText((value * 3_600).toLong()) else "${value.localText(vital.decimals)} ${vital.unit}"

private val Vital.label: Int
    get() = when (this) {
        Vital.SLEEP -> R.string.vital_sleep
        Vital.PULSE -> R.string.vital_pulse
        Vital.OXYGEN -> R.string.vital_oxygen
        Vital.VO2 -> R.string.vital_vo2
        Vital.BASAL -> R.string.vital_basal
    }

private val Vital.note: Int
    get() = when (this) {
        Vital.SLEEP -> R.string.vital_sleep_note
        Vital.PULSE -> R.string.vital_pulse_note
        Vital.OXYGEN -> R.string.vital_oxygen_note
        Vital.VO2 -> R.string.vital_vo2_note
        Vital.BASAL -> R.string.vital_basal_note
    }
