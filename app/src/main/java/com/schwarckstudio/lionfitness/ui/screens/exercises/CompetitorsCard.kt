package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.CompetitorPlace
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.weighed

/** Dónde queda uno entre quienes compiten de verdad, con su sexo y su peso. Se dice que compiten: compararse con ellos sin saberlo desanimaría a cualquiera. */
@Composable
internal fun CompetitorsCard(place: CompetitorPlace) {
    if (!Module.Ranks.isOn) return
    val colors = LionTheme.colors
    LionCard(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Text(stringResource(R.string.rivals_title), color = colors.TextPrimary, style = LionType.title)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(place.beats.toString(), color = colors.TextPrimary, style = LionType.figure)
            Text(stringResource(R.string.rivals_beats), Modifier.padding(bottom = LionSpace.x4), colors.TextSecondary, style = LionType.body)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(LionSpace.x14).clearAndSetSemantics {}) {
            Box(Modifier.align(Alignment.CenterStart).fillMaxWidth().height(LionSpace.x6).background(colors.Cell, LionShapes.Pill))
            Box(Modifier.align(Alignment.CenterStart).fillMaxWidth(place.beats / 100f).height(LionSpace.x6).background(colors.Chart, LionShapes.Pill))
            // La mitad, para situarse
            Box(Modifier.align(Alignment.Center).size(LionSpace.x2, LionSpace.x14).background(colors.TextPrimary.copy(alpha = LionVeil.Strong), LionShapes.Pill))
            Box(Modifier.align(Alignment.CenterStart).offset(x = (maxWidth - LionSpace.x14) * (place.beats / 100f)).size(LionSpace.x14).background(colors.TextPrimary, LionShapes.Pill))
        }
        Text(stringResource(R.string.rivals_half, place.half.weighed(0), place.kilos.weighed(0)), color = colors.TextPrimary, style = LionType.body)
        Text(stringResource(R.string.rivals_note, place.people.toDouble().localText(0), place.groupText(), place.until.take(4)), color = colors.TextSecondary, style = LionType.caption)
    }
}

/** «de 66 a 74 kg», «de más de 120 kg». */
@Composable
private fun CompetitorPlace.groupText(): String = when {
    from == null -> stringResource(R.string.rivals_up_to, upTo!!.toDouble().weighed(0))
    upTo == null -> stringResource(R.string.rivals_over, from.toDouble().weighed(0))
    else -> stringResource(R.string.rivals_between, from.toDouble().localWeight(0), upTo.toDouble().weighed(0))
}

/** Sin saber cuánto se pesa o con quién compararse no hay con qué: se pide. */
@Composable
internal fun CompetitorsAsk(lacks: Lacks, onTell: () -> Unit) {
    if (Module.Ranks.isOn) LionPill(onClick = onTell) { PillHeader(stringResource(R.string.rivals_title), stringResource(if (lacks == Lacks.Weight) R.string.rivals_ask else R.string.rivals_ask_sex)) { IconCircle(UiIcons.Trophy, color = LionTheme.colors.GoldText) } }
}
