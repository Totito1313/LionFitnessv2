package com.schwarckstudio.lionfitness.ui.screens.supplements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Dose
import com.schwarckstudio.lionfitness.domain.logic.matching
import com.schwarckstudio.lionfitness.domain.model.DoseUnit
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.domain.model.SubstanceGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCheckbox
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.settings.hourText
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo que toca tomar hoy y, en la otra pestaña, el catálogo. Todavía en revisión: solo se llega desde Administración. */
@Composable
fun SupplementsScreen(viewModel: SupplementsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf<SubstanceGroup?>(null) }
    // Lo que se está apuntando: un plan que ya existe, o uno nuevo de lo que se escriba
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    editing?.let { id ->
        val plan = state.plans.find { it.id == id }
        if (plan != null || id == NEW) PlanSheet(plan, state.substance(plan?.substanceId), viewModel::save, viewModel::delete) { editing = null }
    }
    ConfigureTopBar(stringResource(R.string.supp_title), onBackClick = { navigator.back() }, actions = listOf(TopBarAction(stringResource(R.string.supp_add_own), UiIcons.Plus) { editing = NEW }))
    if (state.isLoading) return
    // Lo que se busca se busca en todo: con un apartado puesto, diría que no existe algo que sí está
    val found = remember(state.substances, query, group) { if (query.isBlank()) state.substances.filter { group == null || it.group == group } else state.substances.matching(query) }
    LazyColumn(Modifier.fillMaxSize(), rememberLazyListState(), contentPadding = barsPadding(BottomBar.None), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        item(key = "trial") { LionAlert(stringResource(R.string.supp_trial), text = stringResource(R.string.supp_trial_note), tone = LionTone.Warning) }
        item(key = "tabs") { LionTabs(listOf(stringResource(R.string.supp_today), stringResource(R.string.supp_catalog)), tab, { tab = it }) }
        if (tab == 0) today(state, viewModel, { editing = it }) { tab = 1 }
        else catalog(found, state.substances, query, { query = it }, group, { group = it }) { navigator.navigate(Screen.Substance(it)) }
    }
}

internal const val NEW = "new"

private fun LazyListScope.today(state: SupplementsUiState, viewModel: SupplementsViewModel, onEdit: (String) -> Unit, onCatalog: () -> Unit) {
    if (state.plans.isEmpty() && state.loose.isEmpty()) {
        item(key = "nothing") {
            LionEmpty(UiIcons.Capsule, stringResource(R.string.supp_empty_title), stringResource(R.string.supp_empty_message), hero = true, color = LionTheme.colors.RoutineFull) {
                LionButton(stringResource(R.string.supp_see_catalog), onCatalog, Modifier.fillMaxWidth(), icon = UiIcons.Search)
            }
        }
        return
    }
    item(key = "summary") { Summary(state) }
    items(state.over, key = { "over ${it.first.id}" }) { (substance, total) ->
        LionAlert(
            stringResource(R.string.supp_over, substance.words.name), text = stringResource(R.string.supp_over_note, amountText(total.value, total.unit), amountText(substance.limit!!.value, substance.limit.unit)), tone = LionTone.Danger
        )
    }
    if (state.doses.isEmpty()) item(key = "rest") { LionEmpty(UiIcons.Check, stringResource(R.string.supp_nothing_today), stringResource(R.string.supp_nothing_today_note)) }
    state.doses.groupBy { it.minute }.forEach { (minute, doses) ->
        item(key = "at $minute") { ListLabel(hourText(minute), Modifier.padding(top = LionSpace.x8)) }
        items(doses, key = { "${it.plan.id} $minute" }) { dose -> DosePill(dose, state.substance(dose.plan.substanceId), { viewModel.mark(dose) }) { onEdit(dose.plan.id) } }
    }
    if (state.loose.isNotEmpty()) item(key = "loose") { ListLabel(stringResource(R.string.supp_loose), Modifier.padding(top = LionSpace.x8)) }
    items(state.loose, key = { it.id }) { intake ->
        LionPill {
            PillHeader(intake.name, hourText(intake.minute), amountText(intake.amount, DoseUnit.of(intake.unit) ?: DoseUnit.Pill)) { GroupCircle(state.substance(intake.substanceId)?.group) }
        }
    }
    val others = state.plans.filter { plan -> state.doses.none { it.plan.id == plan.id } }
    if (others.isNotEmpty()) item(key = "others") { ListLabel(stringResource(R.string.supp_other_days), Modifier.padding(top = LionSpace.x8)) }
    items(others, key = { it.id }) { plan ->
        LionPill(onClick = { onEdit(plan.id) }) {
            PillHeader(plan.name, daysText(plan.days), amountText(plan.amount, DoseUnit.of(plan.unit) ?: DoseUnit.Pill)) { GroupCircle(state.substance(plan.substanceId)?.group) }
        }
    }
}

/** Lo de hoy y cómo va la semana. */
@Composable
private fun Summary(state: SupplementsUiState) {
    val colors = LionTheme.colors
    val done = state.doses.count { it.isTaken }
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(stringResource(R.string.supp_done_of, done, state.doses.size), style = LionType.display, color = colors.TextPrimary)
            Column(Modifier.padding(bottom = LionSpace.x4)) {
                Text(pluralStringResource(R.plurals.supp_doses_today, state.doses.size), style = LionType.title, color = colors.TextPrimary)
                if (state.week.second > 0) Text(stringResource(R.string.supp_week, state.week.first, state.week.second), style = LionType.secondary, color = colors.TextSecondary)
            }
        }
        if (state.doses.isNotEmpty()) LionProgressBar(done / state.doses.size.toFloat(), Modifier.fillMaxWidth(), color = colors.Primary)
    }
}

@Composable
private fun DosePill(dose: Dose, substance: Substance?, onMark: () -> Unit, onEdit: () -> Unit) {
    LionPill(onClick = onEdit) {
        PillHeader(
            dose.plan.name, amountText(dose.plan.amount, DoseUnit.of(dose.plan.unit) ?: DoseUnit.Pill),
            trailing = {
                val label = stringResource(R.string.supp_mark, dose.plan.name)
                Box(Modifier.size(LionSize.Large).toggleable(dose.isTaken, role = Role.Checkbox) { onMark() }.semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
                    LionCheckbox(if (dose.isTaken) ToggleableState.On else ToggleableState.Off)
                }
            }
        ) { GroupCircle(substance?.group) }
    }
}

private fun LazyListScope.catalog(
    found: List<Substance>, all: List<Substance>, query: String, onQuery: (String) -> Unit, group: SubstanceGroup?, onGroup: (SubstanceGroup?) -> Unit, onOpen: (String) -> Unit
) {
    item(key = "search") { LionTextField(query, onQuery, placeholder = stringResource(R.string.supp_search), icon = UiIcons.Search) }
    if (query.isBlank()) item(key = "groups") {
        val chips = rememberLazyListState()
        val groups = remember(all) { SubstanceGroup.entries.filter { one -> all.any { it.group == one } } }
        LazyRow(Modifier.fillMaxWidth().fadingEdges(chips, vertical = false), chips, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            item { LionChip(stringResource(R.string.supp_all), group == null, { onGroup(null) }) }
            items(groups) { LionChip(stringResource(it.label), group == it, { onGroup(if (group == it) null else it) }, icon = it.icon) }
        }
    }
    if (found.isEmpty()) item(key = "none") { LionEmpty(UiIcons.Search, stringResource(R.string.supp_not_found), stringResource(R.string.supp_not_found_note)) }
    val (supplements, others) = found.partition { it.group.isSupplement }
    section(supplements, onOpen)
    if (others.isNotEmpty()) {
        item(key = "warning") {
            LionAlert(stringResource(R.string.supp_not_supplements), Modifier.padding(top = LionSpace.x16), stringResource(R.string.supp_not_supplements_note), LionTone.Danger)
        }
        section(others, onOpen)
    }
}

/** Por apartados y, dentro, lo que más respaldo tiene primero. */
private fun LazyListScope.section(items: List<Substance>, onOpen: (String) -> Unit) = items.groupBy { it.group }.toSortedMap().forEach { (group, inside) ->
    item(key = "group $group") { ListLabel(stringResource(group.label), Modifier.padding(top = LionSpace.x10), note = inside.size.toString()) }
    items(inside.sortedWith(compareBy({ -(it.evidence?.level ?: 0) }, { it.approval?.ordinal ?: 0 })), key = { it.id }) { item ->
        LionPill(onClick = { onOpen(item.id) }) {
            PillHeader(item.words.name, item.evidence?.let { stringResource(it.label) } ?: item.approval?.let { stringResource(it.label) }, trailing = { item.evidence?.let { EvidenceMeter(it, hasText = false) } }) { GroupCircle(item.group) }
        }
    }
}
