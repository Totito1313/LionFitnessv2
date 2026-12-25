package com.schwarckstudio.lionfitness.ui.screens.bring

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text

/** Traer el historial de Strong o de Hevy. Devuelve lo que hay que llamar para elegir el archivo; lo demás, la hoja y los avisos, lo pone solo. */
@Composable
fun rememberBringHistory(viewModel: BringViewModel = hiltViewModel(), onDone: () -> Unit = {}): BringHistory {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val pick = rememberLauncherForActivityResult(OpenDocument()) { uri -> uri?.let(viewModel::open) }
    val noFiles = stringResource(R.string.backup_no_file_app)
    val problem = state.problem?.let { stringResource(if (it == BringProblem.Unreadable) R.string.bring_unreadable else R.string.bring_failed) }
    val done = state.result?.let { result -> if (result.added == 0) stringResource(R.string.bring_nothing_new) else pluralStringResource(R.plurals.bring_done, result.added, result.added) }
    LaunchedEffect(problem, done) {
        (problem ?: done)?.let { toasts.show(it, if (problem != null) LionTone.Warning else LionTone.Success) }
        if (done != null) onDone()
        if (problem != null || done != null) viewModel.close()
    }
    state.offer?.let { OfferSheet(it, state.isWorking, viewModel) }
    return BringHistory(state.isWorking) {
        try {
            // Según de dónde venga, una hoja se anuncia de varias maneras
            pick.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "application/csv", "application/vnd.ms-excel", "application/octet-stream"))
        } catch (e: ActivityNotFoundException) {
            toasts.show(noFiles, LionTone.Warning)
        }
    }
}

class BringHistory(val isWorking: Boolean, val start: () -> Unit)

/** Lo que trae el archivo, antes de guardarlo: cuánto, en qué unidad y qué ejercicio es cada uno. */
@Composable
private fun OfferSheet(offer: BringOffer, isWorking: Boolean, viewModel: BringViewModel) {
    val locale = appLocale
    val workouts = offer.history.workouts
    val new = offer.exercises.filter { it.match == null }
    val known = offer.exercises.filter { it.match != null }
    val list = rememberLazyListState()
    LionSheet(
        viewModel::close, title = stringResource(R.string.bring_title, offer.history.source.label), scrolls = false,
        subtitle = stringResource(R.string.bring_dates, workouts.first().start.toLocalDate().text("dMMMy", locale), workouts.last().start.toLocalDate().text("dMMMy", locale))
    ) {
        LazyColumn(Modifier.weight(1f, fill = false).fadingEdges(list), list, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            item(key = "figures") {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    val cell = Modifier.weight(1f).fillMaxHeight()
                    StatCell(stringResource(R.string.nav_workouts_short), workouts.size.toDouble().localText(0), cell)
                    StatCell(stringResource(R.string.report_sets), workouts.sumOf { one -> one.exercises.sumOf { it.sets.size } }.toDouble().localText(0), cell)
                    StatCell(stringResource(R.string.bring_exercises), offer.exercises.size.toString(), cell)
                }
            }
            // Si el archivo ya lo dice, no se pregunta
            if (offer.history.inPounds == null) item(key = "units") {
                Column(Modifier.padding(vertical = LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Text(stringResource(R.string.bring_units), Modifier.padding(start = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.title)
                    LionTabs(listOf("kg", "lb"), if (offer.inPounds) 1 else 0, { viewModel.setPounds(it == 1) })
                }
            }
            if (new.isNotEmpty()) item(key = "new") { ListLabel(stringResource(R.string.bring_new), Modifier.padding(top = LionSpace.x6), new.size.toString()) }
            items(new, key = { it.name }) { ExerciseRow(it) { exercise -> viewModel.choose(it.name, exercise) } }
            if (known.isNotEmpty()) item(key = "known") { ListLabel(stringResource(R.string.bring_known), Modifier.padding(top = LionSpace.x6), known.size.toString()) }
            items(known, key = { it.name }) { ExerciseRow(it) { exercise -> viewModel.choose(it.name, exercise) } }
        }
        LionButton(pluralStringResource(R.plurals.bring_go, workouts.size, workouts.size), viewModel::bring, Modifier.fillMaxWidth().padding(top = LionSpace.x14), icon = UiIcons.ArrowDown, loading = isWorking)
    }
}

/** Un nombre de allí y en qué se queda aquí. Abierto, los otros que podrían ser y crear uno nuevo. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseRow(one: BroughtExercise, onChoose: (Exercise?) -> Unit) {
    var open by rememberSaveable(one.name) { mutableStateOf(false) }
    val match = one.match
    LionPill(open, { open = !open }, header = {
        PillHeader(one.name, match?.name?.replaceFirstChar { it.uppercase() } ?: stringResource(R.string.bring_created)) {
            if (match != null) ExerciseMark(match.name, match.work, LionTheme.colors.InfoText, size = LionSize.Thumb) else IconCircle(UiIcons.Plus, color = LionTheme.colors.GoldText, size = LionSize.Thumb)
        }
    }) {
        FlowRow(Modifier.padding(horizontal = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            (listOfNotNull(match) + one.near).distinctBy { it.id }.forEach { exercise -> LionChip(exercise.name.replaceFirstChar { it.uppercase() }, exercise.id == match?.id, { onChoose(exercise); open = false }) }
            LionChip(stringResource(R.string.bring_create), match == null, { onChoose(null); open = false }, icon = UiIcons.Plus)
        }
    }
}
