package com.schwarckstudio.lionfitness.ui.screens.share

import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.AiPlan
import com.schwarckstudio.lionfitness.domain.logic.RoutineDraft
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.weighed

/** Pegar lo que respondió la IA, ver qué rutinas trae y guardarlas. */
@Composable
fun AiPlanSheet(answer: String? = null, viewModel: AiPlanViewModel = hiltViewModel(), onDismiss: () -> Unit) {
    // Lo que contestó la IA dentro de la app ya está leído: se va derecho a lo que propone
    LaunchedEffect(answer) { answer?.let(viewModel::read) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val toasts = LocalToasts.current
    val saved = stringResource(R.string.ai_plan_saved)
    val plan = state.plan
    fun close() {
        viewModel.read("")
        onDismiss()
    }
    if (answer != null && plan == null) return
    LionSheet(::close, title = stringResource(if (answer != null) R.string.trainer_plan else R.string.ai_bring), subtitle = stringResource(R.string.ai_plan_hint).takeIf { answer == null }, scrolls = false) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            if (plan == null) {
                LionTextField(
                    state.text, viewModel::read, Modifier.fillMaxWidth(), placeholder = stringResource(R.string.ai_plan_field), singleLine = false, minLines = 4,
                    error = if (state.isUnreadable) stringResource(R.string.ai_plan_unreadable) else null
                )
                LionButton(
                    stringResource(R.string.ai_plan_paste),
                    { viewModel.read(context.getSystemService(ClipboardManager::class.java).primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()) },
                    Modifier.fillMaxWidth(), icon = UiIcons.Copy
                )
            } else {
                Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) { Found(plan) }
                LionButton(
                    pluralStringResource(R.plurals.ai_plan_save, plan.routines.size, plan.routines.size),
                    {
                        viewModel.save(plan.routines) { only ->
                            toasts.show(saved, LionTone.Success)
                            onDismiss()
                            navigator.navigate(if (only != null) Screen.RoutineDetail(only) else Screen.Routines)
                        }
                    },
                    Modifier.fillMaxWidth(), icon = UiIcons.Check, loading = state.isSaving
                )
                if (answer == null) LionButton(stringResource(R.string.ai_plan_other), { viewModel.read("") }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
            }
        }
    }
}

@Composable
private fun Found(plan: AiPlan) {
    if (plan.unknown.isNotEmpty()) LionAlert(
        pluralStringResource(R.plurals.ai_plan_unknown, plan.unknown.size, plan.unknown.size), Modifier.fillMaxWidth(), plan.unknown.joinToString(", "), LionTone.Warning
    )
    plan.routines.forEach { DraftCell(it) }
}

@Composable
private fun DraftCell(draft: RoutineDraft) = LionCell(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    val colors = LionTheme.colors
    Text(draft.name, style = LionType.title, color = colors.TextPrimary)
    if (draft.note.isNotBlank()) Text(draft.note, style = LionType.secondary, color = colors.TextSecondary)
    draft.exercises.forEach { exercise ->
        val kilos = exercise.kilos?.let { it.weighed(1) }
        val amount = if (exercise.reps != null) "${exercise.sets} × ${exercise.repsText}" else listOfNotNull("${exercise.sets} ×", exercise.seconds?.let { "$it s" }, exercise.meters?.let { "${it.localText(0)} m" }).joinToString(" ")
        Column {
            Text(exercise.exercise.name, style = LionType.body, color = colors.TextPrimary)
            Text(listOfNotNull(amount, kilos).joinToString(" · "), style = LionType.secondary, color = colors.TextSecondary)
            if (exercise.why.isNotBlank()) Text(exercise.why, style = LionType.secondary, color = colors.AccentText)
        }
    }
}
