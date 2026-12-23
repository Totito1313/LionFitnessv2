package com.schwarckstudio.lionfitness.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.CoachPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.PickFactor
import com.schwarckstudio.lionfitness.domain.logic.ScoredExercise
import com.schwarckstudio.lionfitness.domain.logic.TipKind
import com.schwarckstudio.lionfitness.domain.logic.TipRules
import com.schwarckstudio.lionfitness.domain.logic.recommendRoutine
import com.schwarckstudio.lionfitness.domain.logic.tipsOf
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.ui.components.coach.icon
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.localText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class CoachPageState(
    val rules: CoachRules = CoachRules(),
    /** Los consejos que saltan ahora con los datos del teléfono, también los apagados. */
    val firing: Set<TipKind> = emptySet(),
    val plan: CoachPlan? = null,
    val ready: Boolean = false
)

@HiltViewModel
internal class CoachPageViewModel @Inject constructor(getFacts: GetCoachFactsUseCase, private val settings: SettingsRepository) : ViewModel() {
    /** Lo que se está moviendo: el deslizador no espera a que se guarde. */
    private val edited = MutableStateFlow<CoachRules?>(null)

    val uiState: StateFlow<CoachPageState> = combine(getFacts(), settings.coachWish, edited) { context, wish, edited ->
        val rules = edited ?: context.rules
        CoachPageState(rules, tipsOf(context.facts, context.series, rules.tip.copy(off = emptySet())).map { it.kind }.toSet(), recommendRoutine(context.facts, wish, rules), ready = true)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CoachPageState())

    fun update(change: CoachRules.() -> CoachRules) {
        if (!uiState.value.ready) return
        val next = (edited.value ?: uiState.value.rules).change()
        edited.value = next
        viewModelScope.launch { settings.setCoachRules(next) }
    }
}

private val TipKind.title: String
    get() = when (this) {
        TipKind.Behind -> inLanguage("Un músculo se queda corto", "A muscle falls short")
        TipKind.TooHard -> inLanguage("Todo va al límite", "Everything goes to the limit")
        TipKind.FastLoss -> inLanguage("Se baja de peso muy deprisa", "Weight drops too fast")
        TipKind.Over -> inLanguage("Demasiadas series", "Too many sets")
        TipKind.Stalled -> inLanguage("Un ejercicio parado", "A stalled exercise")
        TipKind.Untouched -> inLanguage("Músculos sin tocar", "Untouched muscles")
        TipKind.Unbalanced -> inLanguage("Empuje y tirón descompensados", "Push and pull out of balance")
        TipKind.SideGap -> inLanguage("Un lado va por delante", "One side is ahead")
        TipKind.Protein -> inLanguage("Proteína al día", "Daily protein")
    }

private val PickFactor.Kind.title: String
    get() = when (this) {
        PickFactor.Kind.Compound -> inLanguage("Compuesto", "Compound")
        PickFactor.Kind.Favorite -> inLanguage("Favorito", "Favourite")
        PickFactor.Kind.Known -> inLanguage("Ya lo hace", "Already does it")
        PickFactor.Kind.Standard -> inLanguage("De toda la vida", "Staple")
        PickFactor.Kind.Rare -> inLanguage("Poco corriente", "Uncommon")
        PickFactor.Kind.Repeat -> inLanguage("Otro de lo mismo", "More of the same")
        PickFactor.Kind.Away -> inLanguage("Hace tiempo", "It’s been a while")
        PickFactor.Kind.Forgotten -> inLanguage("Parte olvidada", "Forgotten part")
    }

/** Las recomendaciones por dentro: qué se aconseja, con qué criterios y qué está decidiendo ahora mismo. */
@Composable
internal fun CoachPage(viewModel: CoachPageViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (!state.ready) return
    val rules = state.rules
    LionRowGroup(inLanguage("Qué aconseja la app", "What the app advises")) {
        LionSwitchRow(inLanguage("Recomendaciones", "Recommendations"), rules.enabled, { viewModel.update { copy(enabled = it) } }, subtitle = inLanguage("Todas a la vez", "All of them at once"))
        Hairline()
        LionSwitchRow(inLanguage("Rutinas recomendadas", "Recommended routines"), rules.routines, { viewModel.update { copy(routines = it) } }, enabled = rules.enabled)
        Hairline()
        LionSwitchRow(inLanguage("Qué peso probar", "Which weight to try"), rules.loads, { viewModel.update { copy(loads = it) } }, enabled = rules.enabled)
        Hairline()
        LionSwitchRow(inLanguage("Descanso, parones y molestias", "Rest, breaks and pain"), rules.rests, { viewModel.update { copy(rests = it) } }, enabled = rules.enabled)
        Hairline()
        LionSwitchRow(inLanguage("Consejos de la semana y del mes", "Tips for the week and month"), rules.tips, { viewModel.update { copy(tips = it) } }, enabled = rules.enabled)
    }
    LionRowGroup(inLanguage("Cada consejo", "Each tip")) {
        TipKind.entries.forEachIndexed { index, kind ->
            if (index > 0) Hairline()
            LionSwitchRow(
                kind.title, kind !in rules.tip.off, { on -> viewModel.update { copy(tip = tip.copy(off = if (on) tip.off - kind else tip.off + kind)) } }, icon = kind.icon, enabled = rules.enabled && rules.tips,
                subtitle = listOfNotNull(
                    if (kind in state.firing) inLanguage("Salta con tus datos de ahora", "Showing with your current data") else inLanguage("Ahora no salta", "Not showing now"), kind.study?.let { "${it.authors}, ${it.year}" }
                ).joinToString(" · ")
            )
        }
    }
    state.plan?.let { Deciding(it) }
    CoachKnobGroups.forEach { group -> CoachKnobCard(group, rules) { change -> viewModel.update(change) } }
    if (rules != CoachRules()) LionButton(AdminTexts.resetPage, { viewModel.update { CoachRules(tip = TipRules()) } }, Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Undo)
}

@Composable
private fun CoachKnobCard(group: CoachKnobGroup, rules: CoachRules, update: (CoachRules.() -> CoachRules) -> Unit) {
    LionRowGroup(group.title) {
        group.knobs.forEachIndexed { index, knob ->
            if (index > 0) Hairline()
            Column(Modifier.padding(vertical = LionSpace.x10)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(knob.label, style = LionType.body, color = LionTheme.colors.TextPrimary)
                        if (knob.note.isNotEmpty()) Text(knob.note, style = LionType.caption, color = LionTheme.colors.TextSecondary)
                    }
                    val changed = knob.changed(rules)
                    Text(
                        knob.text(rules), if (changed) Modifier.pressable({ update { knob.reset(this) } }, onClickLabel = AdminTexts.reset) else Modifier, style = LionType.number,
                        color = if (changed) LionTheme.colors.AccentText else LionTheme.colors.TextSecondary
                    )
                }
                LionSlider(knob.position(rules), { position -> update { knob.move(this, position) } }, 0..knob.steps, knob.label, valueText = knob.text(rules))
            }
        }
    }
}

private const val NeedsShown = 8
private const val ScoresShown = 5

/** Lo que haría ahora con los datos del teléfono: lo que le falta a cada músculo y la nota de cada ejercicio, con lo que la sube y la baja. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Deciding(plan: CoachPlan) {
    var showsAll by rememberSaveable { mutableStateOf(false) }
    val needs = remember(plan) { plan.needs.filter { it.wanted > 0f } }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        SectionTitle(inLanguage("Qué está decidiendo", "What it is deciding"))
        LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(
                inLanguage("1. Cuántas series le quiere dar hoy a cada músculo: el centro de su meta menos lo de los últimos siete días.", "1. How many sets it wants to give each muscle today: the middle of its goal minus the last seven days."),
                style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
            needs.take(NeedsShown).forEach { need ->
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Text(need.muscle.label, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
                    if (need.isTired) LionTag(inLanguage("cansado", "tired"), color = LionTheme.colors.WarningText)
                    Text("${need.done.toDouble().localText(1)} / ${need.goal.from}–${need.goal.to}", style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    Text("+${need.wanted.toDouble().localText(1)}", style = LionType.number, color = LionTheme.colors.TextPrimary)
                }
            }
        }
        LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Text(
                inLanguage(
                    "2. La nota de cada ejercicio: las series útiles que da, por lo que la sube o la baja. Se coge el primero, se descuenta lo que cubre y se vuelve a puntuar.",
                    "2. Each exercise’s score: the useful sets it gives, times what raises or lowers it. The first is picked, what it covers is subtracted and everything is scored again."
                ), style = LionType.secondary, color = LionTheme.colors.TextSecondary
            )
            plan.considered.take(if (showsAll) plan.considered.size else ScoresShown).forEachIndexed { index, scored ->
                if (index > 0) Hairline()
                Score(scored, scored.exercise.id in plan.draft.exercises.map { it.exercise.id })
            }
            if (plan.considered.size > ScoresShown) LionButton(
                if (showsAll) inLanguage("Ver menos", "Show less") else inLanguage("Ver ${plan.considered.size}", "Show ${plan.considered.size}"), { showsAll = !showsAll }, Modifier.align(Alignment.CenterHorizontally), LionButtonStyle.Link
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Score(scored: ScoredExercise, isPicked: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(scored.exercise.name.replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
            Text(scored.points.toDouble().localText(1), style = LionType.number, color = LionTheme.colors.TextPrimary)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            if (isPicked) LionTag(inLanguage("Elegido", "Picked"), color = LionTheme.colors.PositiveText)
            LionTag(inLanguage("Útil ${scored.fit.toDouble().localText(1)}", "Useful ${scored.fit.toDouble().localText(1)}"), color = LionTheme.colors.InfoText)
            scored.factors.forEach { LionTag("${it.kind.title} ×${it.times.toDouble().localText(2)}", color = LionTheme.colors.TextSecondary) }
        }
    }
}
