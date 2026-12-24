package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Difficulty
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.routines.creation.EditorScaffold
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.EQUIPMENT_OPTIONS
import com.schwarckstudio.lionfitness.util.equipmentLabel

/** Añadir al catálogo un ejercicio propio. Solo el nombre y el músculo son obligatorios. */
@Composable
fun CreateCustomExerciseScreen(viewModel: CreateCustomExerciseViewModel = hiltViewModel()) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val toasts = LocalToasts.current
    val saved = stringResource(R.string.exercise_saved)
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    val leave: () -> Unit = { viewModel.reset(); navigator.back() }
    val close = { if (draft == ExerciseDraft()) leave() else confirmExit = true }
    val pickPhoto = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> if (uri != null) viewModel.edit { copy(photo = uri) } }

    BackHandler(onBack = close)
    if (confirmExit) {
        LionConfirmSheet(
            title = stringResource(R.string.create_exercise_discard_title), message = stringResource(R.string.create_exercise_discard_message),
            confirmText = stringResource(R.string.create_exercise_discard), onConfirm = { confirmExit = false; leave() },
            onDismissRequest = { confirmExit = false }, icon = UiIcons.Trash, destructive = true
        )
    }
    EditorScaffold(
        title = stringResource(R.string.create_exercise_title),
        saveText = stringResource(R.string.create_exercise_save),
        missing = when {
            draft.name.isBlank() -> stringResource(R.string.create_exercise_needs_name)
            draft.muscle == null -> stringResource(R.string.create_exercise_needs_muscle)
            else -> null
        },
        isSaving = draft.isSaving,
        onSave = {
            viewModel.save { id ->
                toasts.show(saved, LionTone.Success)
                navigator.back()
                // Eligiendo ejercicios se vuelve a la lista; si no, se ve lo que se acaba de crear
                if (navigator.currentScreen == Screen.Exercises) navigator.navigate(Screen.ExerciseDetail(id))
            }
        },
        onClose = close
    ) { padding ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding), verticalArrangement = Arrangement.spacedBy(LionSpace.x22)) {
            LionTextField(
                draft.name, { viewModel.edit { copy(name = it.take(80)) } }, label = stringResource(R.string.create_exercise_name),
                placeholder = stringResource(R.string.create_exercise_name_hint),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            Choice(stringResource(R.string.create_exercise_muscle), MuscleGroup.entries - MuscleGroup.OTHER, draft.muscle, { it.label }) { viewModel.edit { copy(muscle = it) } }
            Choice(stringResource(R.string.create_exercise_equipment), EQUIPMENT_OPTIONS, draft.equipment, ::equipmentLabel) { viewModel.edit { copy(equipment = it) } }
            // Siempre hay una elegida: es lo que se preguntará al entrenar
            Choice(stringResource(R.string.create_exercise_measure), Measure.entries, draft.measureToSave, { it.label }) { chosen -> viewModel.edit { copy(measure = chosen) } }
            Choice(stringResource(R.string.create_exercise_level), Difficulty.entries, draft.level, { it.label }) { viewModel.edit { copy(level = it) } }
            LionTextField(
                draft.instructions, { viewModel.edit { copy(instructions = it.take(2000)) } }, label = stringResource(R.string.create_exercise_steps),
                placeholder = stringResource(R.string.create_exercise_steps_hint), singleLine = false, minLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            val photo = draft.photo
            if (photo == null) {
                LionCard(
                    Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = LionSpace.x24), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(LionSpace.x10), onClick = { pickPhoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
                ) {
                    IconCircle(UiIcons.Camera, size = LionSize.Thumb)
                    Text(stringResource(R.string.create_exercise_photo), style = LionType.title, color = LionTheme.colors.TextPrimary)
                }
            } else Box(Modifier.fillMaxWidth().aspectRatio(1.4f).clip(LionShapes.Card)) {
                AsyncImage(photo, stringResource(R.string.create_exercise_photo_chosen), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                LionIconButton(
                    UiIcons.Close, stringResource(R.string.create_exercise_photo_remove), { viewModel.edit { copy(photo = null) } },
                    Modifier.align(Alignment.TopEnd).padding(LionSpace.x10), size = LionSize.Medium, background = LionTheme.colors.CardBackground
                )
            }
        }
    }
}

/** Una pregunta con sus respuestas a la vista. Tocar la elegida la quita. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choice(label: String, options: List<T>, selected: T?, text: (T) -> String, onSelect: (T?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Eyebrow(label, Modifier.padding(start = LionSpace.x4))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            options.forEach { LionChip(text(it), it == selected, { onSelect(it.takeIf { it != selected }) }) }
        }
    }
}
