package com.schwarckstudio.lionfitness.ui.components.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.domain.logic.FeelingDraft
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text

private const val MostNote = 1000

/** Contar cómo fue. Nada es obligatorio: con tocar una cara basta. [first] es la cara que ya se tocó fuera. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeelingSheet(state: FeelingUiState, first: Int?, onSave: (FeelingDraft) -> Unit, onDismiss: () -> Unit) {
    var draft by remember { mutableStateOf(state.draft.let { if (first != null) it.copy(feeling = first) else it }) }
    val ofExercise = state.subject.exerciseId != null
    val day = state.day.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() }
    LionSheet(
        onDismiss, title = stringResource(if (ofExercise) R.string.feeling_exercise_title else if (state.report != null) R.string.feeling_title else R.string.feeling_day_title),
        subtitle = state.exerciseName?.replaceFirstChar { it.uppercase() } ?: state.report?.let { "${it.name} · $day" } ?: day,
        scrolls = false
    ) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x20)) {
            MoodPicker(draft.feeling, { draft = draft.copy(feeling = if (draft.feeling == it) null else it) })
            if (!ofExercise) Asked(stringResource(R.string.feeling_energy), draft.energy?.let { stringResource(energyName(it)) }) {
                EnergyPicker(draft.energy) { draft = draft.copy(energy = if (draft.energy == it) null else it) }
            }
            Asked(stringResource(R.string.feeling_pain)) {
                Chips(Pains.toList(), draft.pain, { stringResource(painName(it)) }) { draft = draft.copy(pain = if (draft.pain == it) null else it) }
            }
            if (draft.hurts) {
                Asked(stringResource(R.string.feeling_where)) { Chips(PainArea.entries, draft.area, { it.label }) { draft = draft.copy(area = if (draft.area == it) null else it) } }
                val done = state.report?.exercises.orEmpty()
                if (done.isNotEmpty() && !ofExercise) Asked(stringResource(R.string.feeling_which)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                        done.forEach { exercise ->
                            val chosen = exercise.exerciseId in draft.hurtBy
                            LionChip(exercise.displayName(), chosen, { draft = draft.copy(hurtBy = if (chosen) draft.hurtBy - exercise.exerciseId else draft.hurtBy + exercise.exerciseId) })
                        }
                    }
                }
            }
            LionTextField(
                draft.note, { draft = draft.copy(note = it.take(MostNote)) }, label = stringResource(R.string.feeling_note), placeholder = stringResource(R.string.feeling_note_hint),
                singleLine = false, minLines = 3, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
        }
        Spacer(Modifier.height(LionSpace.x16))
        // Vaciarlo todo y guardar borra lo que había
        LionButton(
            stringResource(if (draft.isEmpty && state.told.isNotEmpty()) R.string.feeling_remove else R.string.common_save),
            { onSave(draft); onDismiss() }, Modifier.fillMaxWidth(), enabled = !draft.isEmpty || state.told.isNotEmpty()
        )
    }
}

@Composable
private fun Asked(title: String, answer: String? = null, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Text(title, Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
            if (answer != null) Text(answer, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Chips(options: List<T>, selected: T?, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        options.forEach { LionChip(label(it), it == selected, { onSelect(it) }) }
    }
}

/** Cinco barras, como una batería: se llena hasta la que se toca. */
@Composable
private fun EnergyPicker(selected: Int?, onSelect: (Int) -> Unit) {
    val colors = LionTheme.colors
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        Moods.forEach { level ->
            val name = stringResource(energyName(level))
            Box(
                Modifier.weight(1f).pressable({ onSelect(level) }, role = Role.RadioButton).heightIn(min = LionSize.Large).semantics {
                    contentDescription = name
                    this.selected = level == selected
                },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.fillMaxWidth().padding(vertical = LionSpace.x8).height(LionSpace.x28).clip(LionShapes.Tile)
                        .background(if (selected != null && level <= selected) moodColor(selected) else colors.TextPrimary.copy(alpha = LionVeil.Faint))
                )
            }
        }
    }
}
