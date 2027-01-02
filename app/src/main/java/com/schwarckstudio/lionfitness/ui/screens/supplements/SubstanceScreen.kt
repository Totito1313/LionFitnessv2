package com.schwarckstudio.lionfitness.ui.screens.supplements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.Approval
import com.schwarckstudio.lionfitness.domain.model.Doping
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.PosterArt
import com.schwarckstudio.lionfitness.ui.components.kit.rememberPageOpener
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** La ficha de una sustancia: qué es, qué dice la ciencia, qué riesgos tiene y de dónde sale todo. */
@Composable
fun SubstanceScreen(id: String, viewModel: SupplementsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val substance = state.substance(id)
    ConfigureTopBar(substance?.let { stringResource(it.group.label) }.orEmpty(), onBackClick = { navigator.back() })
    if (substance == null) return
    val plan = state.plans.find { it.substanceId == id }
    var isPlanning by rememberSaveable { mutableStateOf(false) }
    if (isPlanning) PlanSheet(plan, substance, viewModel::save, viewModel::delete) { isPlanning = false }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        EmptyPoster(substance.words.name, substance.words.what, substance.group.color) { PosterArt(substance.group.icon) }
        if (!substance.group.isSupplement) LionAlert(
            stringResource(if (substance.approval == Approval.Medicine) R.string.supp_is_medicine else R.string.supp_is_unapproved),
            text = stringResource(if (substance.approval == Approval.Medicine) R.string.supp_is_medicine_note else R.string.supp_is_unapproved_note), tone = LionTone.Danger
        )
        if (substance.canBePlanned) LionButton(stringResource(if (plan == null) R.string.supp_add else R.string.supp_change), { isPlanning = true }, Modifier.fillMaxWidth(), icon = if (plan == null) UiIcons.Plus else UiIcons.Edit)
        Science(substance)
        if (substance.words.amount != null) Told(
            stringResource(R.string.supp_amount) to substance.words.amount, stringResource(R.string.supp_timing) to substance.words.timing.orEmpty()
        )
        Told(
            stringResource(R.string.supp_effects) to listOfNotNull(substance.words.effects, substance.family?.effects).joinToString("\n\n"),
            stringResource(R.string.supp_careful) to listOfNotNull(substance.words.careful, substance.family?.careful).joinToString("\n\n")
        )
        Told(stringResource(R.string.supp_sport) to stringResource(substance.doping.label), *listOfNotNull(substance.words.legal?.let { stringResource(R.string.supp_legal) to it }).toTypedArray())
        Sources(substance)
        Text(stringResource(R.string.supp_disclaimer), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.secondary)
    }
}

@Composable
private fun Science(substance: Substance) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    Text(stringResource(R.string.supp_science), Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
    substance.evidence?.let { EvidenceMeter(it) }
    substance.approval?.let { Text(stringResource(it.label), style = LionType.control, color = LionTheme.colors.WarningText) }
    Text(substance.words.science, style = LionType.body, color = LionTheme.colors.TextPrimary)
}

/** Varias respuestas en una tarjeta, cada una bajo su pregunta. */
@Composable
private fun Told(vararg parts: Pair<String, String>) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
    parts.filter { it.second.isNotBlank() }.forEachIndexed { index, (title, text) ->
        if (index > 0) Hairline()
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
            Text(title, Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
            Text(text, style = LionType.body, color = LionTheme.colors.TextPrimary)
        }
    }
}

@Composable
private fun Sources(substance: Substance) {
    val open = rememberPageOpener()
    LionRowGroup(stringResource(R.string.supp_sources)) {
        substance.sources.forEachIndexed { index, source ->
            if (index > 0) Hairline()
            LionRow(source.title, subtitle = source.where.ifEmpty { null }, onClick = { open(source.url) })
        }
    }
}
