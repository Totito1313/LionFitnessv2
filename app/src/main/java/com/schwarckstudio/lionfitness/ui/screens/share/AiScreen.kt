package com.schwarckstudio.lionfitness.ui.screens.share

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.AiPart
import com.schwarckstudio.lionfitness.domain.logic.AiSpan
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.share.copyText
import com.schwarckstudio.lionfitness.ui.components.share.saveText
import com.schwarckstudio.lionfitness.ui.components.share.shareFile
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Los datos de la persona, por partes, en un archivo que cualquier IA entiende sin conocer la app. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiScreen(viewModel: AiViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(R.string.ai_title), onBackClick = { navigator.back() })
    var bringing by rememberSaveable { mutableStateOf(false) }
    if (bringing) AiPlanSheet { bringing = false }
    var linking by rememberSaveable { mutableStateOf(false) }
    if (linking) AiLinkSheet { linking = false }
    if (state.isLoading) return

    Box(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding()).padding(bottom = LionSpace.action), verticalArrangement = Arrangement.spacedBy(LionSpace.x20)) {
            LionAlert(stringResource(R.string.ai_intro_title), Modifier.fillMaxWidth(), stringResource(R.string.ai_intro), LionTone.Accent)
            LionRowGroup(stringResource(R.string.ai_parts)) {
                state.possible.forEachIndexed { index, part ->
                    if (index > 0) Hairline()
                    LionSwitchRow(part.label, part in state.chosen, { viewModel.setPart(part, it) }, icon = part.icon, subtitle = part.note)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                SectionTitle(stringResource(R.string.ai_span))
                LionTabs(
                    listOf(stringResource(R.string.ai_span_month), stringResource(R.string.ai_span_quarter), stringResource(R.string.ai_span_year), stringResource(R.string.ai_span_all)),
                    state.span.ordinal, { viewModel.setSpan(AiSpan.entries[it]) }
                )
                // Cuánto lleva lo elegido: así se ve lo que cambia al mover algo
                val size = Formatter.formatShortFileSize(LocalContext.current, state.text.toByteArray().size.toLong())
                val inside = if (state.workouts > 0) " · " + pluralStringResource(R.plurals.ai_workouts, state.workouts, state.workouts) else ""
                Text(
                    if (state.chosen.isNotEmpty()) stringResource(R.string.ai_size, size) + inside else stringResource(R.string.ai_nothing),
                    style = LionType.caption, color = LionTheme.colors.TextSecondary
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                SectionTitle(stringResource(R.string.ai_request))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    Requests.forEach { (label, text) ->
                        val asked = stringResource(text)
                        LionChip(stringResource(label), state.request == asked, { viewModel.setRequest(if (state.request == asked) "" else asked) })
                    }
                }
                LionTextField(state.request, viewModel::setRequest, Modifier.fillMaxWidth(), placeholder = stringResource(R.string.ai_request_hint), singleLine = false, minLines = 3)
            }
            LionRowGroup(stringResource(R.string.ai_back_section)) {
                LionRow(stringResource(R.string.ai_bring), icon = UiIcons.Sparkle, subtitle = stringResource(R.string.ai_bring_note), onClick = { bringing = true })
                // Lee de la nube: sin ella no habría nada que leer
                if (state.hasCloud) {
                    Hairline()
                    LionRow(stringResource(R.string.ai_link_title), icon = UiIcons.Link, subtitle = stringResource(R.string.ai_link_row), onClick = { linking = true })
                }
            }
        }
        BottomAction(Modifier.align(Alignment.BottomCenter)) { Send(state) }
    }
}

/** Mandarlo, guardarlo o copiarlo. */
@Composable
private fun Send(state: AiUiState) {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    val name = remember { "LionFitness ${LocalDate.now()}.json" }
    val saved = stringResource(R.string.ai_saved)
    val copied = stringResource(R.string.ai_copied)
    val failed = stringResource(R.string.ai_failed)
    fun use(done: String?, action: suspend () -> Unit) {
        scope.launch {
            try {
                action()
                if (done != null) toasts.show(done, LionTone.Success)
            } catch (stopped: CancellationException) {
                throw stopped
            } catch (_: Exception) {
                toasts.show(failed, LionTone.Danger)
            }
        }
    }
    val pickPlace = rememberLauncherForActivityResult(CreateDocument(JsonType)) { place -> if (place != null) use(saved) { context.saveText(state.text, place) } }
    val hasAny = state.chosen.isNotEmpty()
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10), verticalAlignment = Alignment.CenterVertically) {
        // Un portapapeles no lleva un año de entrenos: Android lo corta
        LionIconButton(UiIcons.Copy, stringResource(R.string.ai_copy), { use(copied) { context.copyText(state.text) } }, enabled = hasAny && state.text.length < MostCopied)
        LionIconButton(UiIcons.Save, stringResource(R.string.ai_save), { pickPlace.launch(name) }, enabled = hasAny)
        LionButton(
            stringResource(R.string.common_share), { use(null) { context.shareFile(state.text, name, JsonType) } }, Modifier.weight(1f), icon = UiIcons.Share, enabled = hasAny
        )
    }
}

private const val JsonType = "application/json"
private const val MostCopied = 300_000

private val Requests = listOf(
    R.string.ai_ask_review to R.string.ai_ask_review_text, R.string.ai_ask_routine to R.string.ai_ask_routine_text,
    R.string.ai_ask_stalled to R.string.ai_ask_stalled_text, R.string.ai_ask_muscles to R.string.ai_ask_muscles_text
)

private val AiPart.icon
    get() = when (this) {
        AiPart.Profile -> UiIcons.User
        AiPart.Training -> UiIcons.Barbell
        AiPart.Strength -> UiIcons.Trend
        AiPart.Muscles -> UiIcons.Target
        AiPart.Body -> UiIcons.Ruler
        AiPart.Routines -> UiIcons.Layers
        AiPart.Journal -> UiIcons.Note
    }
