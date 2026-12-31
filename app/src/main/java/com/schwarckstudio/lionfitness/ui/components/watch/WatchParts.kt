package com.schwarckstudio.lionfitness.ui.components.watch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.service.WatchNow
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.watch.WatchLooks

val PulseZone.label: Int
    get() = when (this) {
        PulseZone.Warm -> R.string.zone_warm
        PulseZone.Easy -> R.string.zone_easy
        PulseZone.Steady -> R.string.zone_steady
        PulseZone.Hard -> R.string.zone_hard
        PulseZone.Peak -> R.string.zone_peak
    }

/** «Conectado, 82 %», «Lejos o apagado»: con su punto de color. */
@Composable
fun WatchStatus(watch: WatchNow?, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    val text = when {
        watch == null -> stringResource(R.string.watch_none)
        !watch.isNear -> stringResource(R.string.watch_far)
        !watch.hasApp -> stringResource(R.string.watch_no_app)
        watch.state != null -> stringResource(R.string.watch_connected_battery, watch.state.battery)
        else -> stringResource(R.string.watch_connected)
    }
    Row(modifier, Arrangement.spacedBy(LionSpace.x6), Alignment.CenterVertically) {
        Box(Modifier.size(LionSpace.x8).background(if (watch?.isReady == true) colors.PositiveText else colors.TextTertiary, CircleShape))
        Text(text, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), color = colors.TextSecondary)
    }
}

/** Lo que hace el reloj mientras se entrena. Lo mismo en Ajustes y en la hoja del entreno. */
@Composable
fun WatchTrainingRows(looks: WatchLooks, onUse: (WatchLooks) -> Unit) {
    LionSwitchRow(stringResource(R.string.watch_counts), looks.countsReps, { onUse(looks.copy(countsReps = it)) }, icon = UiIcons.CountReps, subtitle = stringResource(R.string.watch_counts_note))
    RowDivider()
    LionSwitchRow(stringResource(R.string.watch_advances), looks.advances, { onUse(looks.copy(advances = it)) }, icon = UiIcons.Goal, subtitle = stringResource(R.string.watch_advances_note))
    RowDivider()
    LionSwitchRow(stringResource(R.string.watch_pulse), looks.pulse, { onUse(looks.copy(pulse = it)) }, icon = UiIcons.HeartFilled, subtitle = stringResource(R.string.watch_pulse_note))
}

/** Cuánto se estuvo en cada zona, de la más fuerte a la más suave. [seconds], por zona. */
@Composable
fun ZoneBars(seconds: Map<PulseZone, Long>, modifier: Modifier = Modifier) {
    val most = seconds.values.maxOrNull()?.takeIf { it > 0 } ?: return
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        PulseZone.entries.reversed().forEach { zone ->
            val spent = seconds[zone] ?: 0
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                Text(stringResource(zone.label), Modifier.weight(1f), if (spent > 0) LionTheme.colors.TextPrimary else LionTheme.colors.TextTertiary, style = LionType.secondary.copy(fontWeight = FontWeight.Medium), maxLines = 1)
                LionProgressBar(spent / most.toFloat(), Modifier.weight(1.5f), zone.color, height = LionSpace.x8)
                Text(clockText(spent), Modifier.weight(0.5f), LionTheme.colors.TextSecondary, style = LionType.secondary, textAlign = androidx.compose.ui.text.style.TextAlign.End, maxLines = 1)
            }
        }
    }
}

/** Una función del reloj, en una línea, para contar qué hace. */
@Composable
fun WatchFeature(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, note: String) = Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(LionSpace.x14), Alignment.CenterVertically) {
    IconCircle(icon, color = LionTheme.colors.TextPrimary, size = LionSize.Medium)
    Column(Modifier.weight(1f)) {
        Text(title, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
        Text(note, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
}

/** Lo que se puede hacer con un reloj, contado una vez: en la bienvenida y en Ajustes de quien no tiene ninguno. */
@Composable
fun WatchFeatures(modifier: Modifier = Modifier) = Column(modifier.padding(horizontal = LionSpace.x4), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
    WatchFeature(UiIcons.CountReps, stringResource(R.string.watch_sells_reps), stringResource(R.string.watch_sells_reps_note))
    WatchFeature(UiIcons.HeartFilled, stringResource(R.string.watch_sells_pulse), stringResource(R.string.watch_sells_pulse_note))
    WatchFeature(UiIcons.Turn, stringResource(R.string.watch_sells_both), stringResource(R.string.watch_sells_both_note))
}
