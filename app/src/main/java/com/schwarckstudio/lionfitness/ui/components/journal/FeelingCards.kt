package com.schwarckstudio.lionfitness.ui.components.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.domain.logic.ExerciseComfort
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.isOn
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate

private const val NotesShown = 3

/** Cómo fue un entreno: si no se ha contado, las caras para contarlo; si sí, lo que se dijo. */
@Composable
fun WorkoutFeeling(sessionId: String, modifier: Modifier = Modifier, inPanel: Boolean = false, viewModel: FeelingViewModel = hiltViewModel(key = "feeling:$sessionId")) {
    if (!Module.Journal.isOn) return
    LaunchedEffect(sessionId) { viewModel.show(FeelingSubject(sessionId = sessionId)) }
    val state = viewModel.uiState.collectAsStateWithLifecycle().value ?: return
    var opened by rememberSaveable { mutableStateOf(false) }
    var first by rememberSaveable { mutableStateOf<Int?>(null) }
    if (opened) FeelingSheet(state, first, viewModel::save) { opened = false; first = null }
    // Dentro de un panel ya hay una tarjeta: otra encima sería una caja en una caja
    val holder: @Composable (@Composable ColumnScope.() -> Unit) -> Unit = {
        if (inPanel) Column(modifier.fillMaxWidth().padding(horizontal = LionSpace.x4), Arrangement.spacedBy(LionSpace.x14), content = it)
        else LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14), content = it)
    }
    holder {
        if (state.told.isEmpty()) {
            Text(stringResource(R.string.feeling_title), style = LionType.title, color = LionTheme.colors.TextPrimary)
            MoodPicker(null, { first = it; opened = true })
        } else Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            state.entry?.feeling?.let { MoodFace(it) } ?: IconCircle(UiIcons.Note)
            Told(state.entry, state.told.filter { it.exerciseId != null }, { id -> state.report?.exercises?.find { it.exerciseId == id }?.displayName() }, Modifier.weight(1f))
            LionIconButton(UiIcons.Edit, stringResource(R.string.common_edit), { opened = true }, size = LionSize.Medium)
        }
    }
}

/** Lo que se dijo, en palabras: la cara, la energía, las molestias y la nota. */
@Composable
fun Told(entry: JournalEntryEntity?, byExercise: List<JournalEntryEntity>, nameOf: @Composable (String) -> String?, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        val feeling = entry?.feeling?.let { stringResource(moodName(it)) }
        val energy = entry?.energy?.let { stringResource(R.string.feeling_energy_was, stringResource(energyName(it)).lowercase()) }
        entry?.look?.let { Text(stringResource(R.string.look_was, stringResource(lookName(it)).lowercase()), style = LionType.body, color = colors.TextPrimary) }
        listOfNotNull(feeling, energy).takeIf { it.isNotEmpty() }?.let { Text(it.joinToString(" · "), style = LionType.body, color = colors.TextPrimary) }
        entry?.painText()?.let { Text(it, style = LionType.secondary, color = painColor(entry.pain!!)) }
            ?: if (entry?.pain == 0) Text(stringResource(R.string.feeling_no_pain), style = LionType.secondary, color = painColor(0)) else Unit
        byExercise.filter { (it.pain ?: 0) > 0 }.mapNotNull { hurt -> hurt.exerciseId?.let { nameOf(it) } }.takeIf { it.isNotEmpty() }?.let {
            Text(stringResource(R.string.feeling_with, it.joinToString(", ")), style = LionType.secondary, color = colors.TextSecondary)
        }
        entry?.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = LionType.secondary, color = colors.TextPrimary) }
    }
}

/** Cómo sienta un ejercicio, lo último que se escribió de él y dónde apuntar algo más. */
@Composable
fun ExerciseFeeling(exerciseId: String, modifier: Modifier = Modifier, viewModel: FeelingViewModel = hiltViewModel(key = "feeling:$exerciseId")) {
    if (!Module.Journal.isOn) return
    var opened by rememberSaveable { mutableStateOf(false) }
    var entryId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(exerciseId, entryId) { viewModel.show(FeelingSubject(exerciseId = exerciseId, entryId = entryId)) }
    val state = viewModel.uiState.collectAsStateWithLifecycle().value ?: return
    if (opened && state.subject.entryId == entryId) FeelingSheet(state, null, viewModel::save) { opened = false; entryId = null }
    val written = state.notes.filter { !it.note.isNullOrBlank() || it.feeling != null }.take(NotesShown)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        SectionTitle(stringResource(R.string.feeling_exercise_section))
        LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                val hurts = state.comfort?.hurts == true
                IconCircle(if (hurts) UiIcons.Warning else UiIcons.Heart, color = when { hurts -> LionTheme.colors.WarningText; state.comfort != null -> LionTheme.colors.PositiveText; else -> LionTheme.colors.TextSecondary })
                Text(state.comfort?.text() ?: stringResource(R.string.comfort_unknown), Modifier.weight(1f), style = LionType.secondary, color = LionTheme.colors.TextPrimary)
            }
            written.forEach { note ->
                Hairline()
                Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    note.feeling?.let { MoodFace(it, size = LionSize.Small) }
                    Column(Modifier.weight(1f)) {
                        Text(LocalDate.ofEpochDay(note.day).text("dMMMy", appLocale), style = LionType.caption, color = LionTheme.colors.TextSecondary)
                        note.note?.let { Text(it, style = LionType.secondary, color = LionTheme.colors.TextPrimary) }
                    }
                    LionIconButton(UiIcons.Edit, stringResource(R.string.common_edit), { entryId = note.id; opened = true }, size = LionSize.Small)
                }
            }
            LionButton(stringResource(R.string.feeling_write), { opened = true }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, LionButtonSize.Medium, UiIcons.Plus)
        }
    }
}

/** «Te molestó 2 de las 5 veces que lo contaste. La última, el 3 dic: hombro.» */
@Composable
fun ExerciseComfort.text(): String {
    if (hurt == 0) return pluralStringResource(R.plurals.comfort_fine, told, told)
    val times = pluralStringResource(R.plurals.comfort_hurt, told, hurt, told)
    val last = lastHurt?.text("dMMM", appLocale) ?: return times
    return times + " " + (area?.let { stringResource(R.string.comfort_last_area, last, it.label.lowercase()) } ?: stringResource(R.string.comfort_last, last))
}
