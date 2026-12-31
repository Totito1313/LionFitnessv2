package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.wear.R

private val PulseZone.label: Int
    get() = when (this) {
        PulseZone.Warm -> R.string.zone_warm
        PulseZone.Easy -> R.string.zone_easy
        PulseZone.Steady -> R.string.zone_steady
        PulseZone.Hard -> R.string.zone_hard
        PulseZone.Peak -> R.string.zone_peak
    }

/** El pulso del entreno: la media, el más alto y cuánto se estuvo en cada zona. [seconds], uno por zona. */
@Composable
internal fun PulseCard(average: Int, top: Int, seconds: List<Long>, calories: Int) = Card {
    Say(stringResource(R.string.pulse), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
    Row(Modifier.rolls().fillMaxWidth().padding(top = px(4), bottom = px(8)), Arrangement.SpaceEvenly) {
        Fact("$average", stringResource(R.string.pulse_average))
        Fact("$top", stringResource(R.string.pulse_top))
        if (calories > 0) Fact("$calories", stringResource(R.string.calories))
    }
    val most = seconds.maxOrNull()?.coerceAtLeast(1) ?: return@Card
    // La más fuerte arriba, como en Samsung Health
    PulseZone.entries.reversed().forEach { zone ->
        val spent = seconds.getOrElse(zone.ordinal) { 0 }
        Row(Modifier.rolls().fillMaxWidth().height(px(44)), Arrangement.spacedBy(px(12)), Alignment.CenterVertically) {
            Say(stringResource(zone.label), 22, Modifier.weight(1.1f), zone.color, align = TextAlign.Start)
            Canvas(Modifier.weight(1.3f).height(px(14)).clearAndSetSemantics { }) {
                val round = size.height
                drawLine(StrongVeil, Offset(round / 2, center.y), Offset(size.width - round / 2, center.y), round, StrokeCap.Round)
                if (spent > 0) drawLine(zone.color, Offset(round / 2, center.y), Offset(round / 2 + (size.width - round) * spent / most, center.y), round, StrokeCap.Round)
            }
            Say(clock(spent), 22, Modifier.weight(0.6f), align = TextAlign.End)
        }
    }
}
