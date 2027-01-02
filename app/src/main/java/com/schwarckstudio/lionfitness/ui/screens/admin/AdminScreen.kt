package com.schwarckstudio.lionfitness.ui.screens.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.share.shareFile
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.settings.BackdropPicker
import com.schwarckstudio.lionfitness.ui.screens.settings.BackdropSwitches
import com.schwarckstudio.lionfitness.ui.theme.Backdrop
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Administración: un índice por temas y una página por tema. Todo cambia en vivo en la app entera. */
@Composable
fun AdminScreen(pageName: String?, viewModel: AdminViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val page = AdminPage.from(pageName)
    ConfigureTopBar(page?.title ?: AdminTexts.title, onBackClick = { navigator.back() })
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)),
        verticalArrangement = Arrangement.spacedBy(LionSpace.x22)
    ) {
        if (!state.ready) return@Column
        if (page == null) AdminIndex(state, { navigator.navigate(Screen.Admin(it.name)) }, { navigator.navigate(Screen.Settings) }, if (viewModel.hasSupplements) ({ navigator.navigate(Screen.Supplements) }) else null)
        else AdminPageContent(page, state, viewModel)
    }
}

@Composable
private fun AdminIndex(state: AdminUiState, onOpen: (AdminPage) -> Unit, onSettings: () -> Unit, onSupplements: (() -> Unit)?) {
    LionRowGroup(null) { AdminRow(AdminTexts.inSettings, AdminTexts.inSettingsNote, UiIcons.Heart, settingsChanges(state.look), onSettings) }
    if (onSupplements != null) LionRowGroup(AdminTexts.inTrial) { AdminRow(AdminTexts.supplements, AdminTexts.supplementsNote, UiIcons.Capsule, 0, onSupplements) }
    AdminSection.entries.forEach { section ->
        LionRowGroup(section.title) {
            AdminPage.entries.filter { it.section == section }.forEachIndexed { index, page ->
                if (index > 0) Hairline()
                AdminRow(page.title, page.summary, page.icon, page.changes(state.tokens, state.look)) { onOpen(page) }
            }
        }
    }
    Text(
        "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}", Modifier.fillMaxWidth(),
        style = LionType.caption, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
    )
}

@Composable
private fun AdminRow(title: String, summary: String, icon: ImageVector, changes: Int, onClick: () -> Unit) {
    val status = changesText(changes)
    LionRow(title, icon = icon, subtitle = summary, onClick = onClick, trailing = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (status != null) Text(status, style = LionType.tag, color = LionTheme.colors.AccentText, maxLines = 1)
            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Small))
        }
    })
}

@Composable
private fun AdminPageContent(page: AdminPage, state: AdminUiState, viewModel: AdminViewModel) {
    when (page) {
        AdminPage.Colors -> ColorsPage(state.tokens, viewModel::setColor)
        AdminPage.Type -> TypePreview(state.look, viewModel::setTitleFont, viewModel::setBodyFont)
        AdminPage.Cards, AdminPage.Space -> Preview { CardSample() }
        AdminPage.Controls -> Preview { ControlSample() }
        AdminPage.Sheets -> SheetSample()
        AdminPage.Backdrop -> {
            LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                BackdropPicker(state.look.backdrop, viewModel::setBackdrop)
                BackdropSwitches(state.look, viewModel::setBackdropMoves, viewModel::setBackdropTrains)
            }
            if (state.look.backdrop != Backdrop.Clean && state.look.backdropTrains) WorkoutBackdropSample(state.look.backdrop)
        }
        AdminPage.Frost -> LionRowGroup(null) {
            LionSwitchRow("Frost", state.look.frost, viewModel::setFrost, subtitle = AdminTexts.frostSwitchNote)
        }
        AdminPage.Edges -> EdgeOptions(state.look.edges, viewModel::setEdges)
        AdminPage.Motion -> Preview { MotionSample() }
        AdminPage.Confirm -> Preview { SlideSample() }
        AdminPage.Notices -> NoticeSample()
        AdminPage.Data -> DataSample()
        AdminPage.Coach -> CoachPage()
        AdminPage.Lab -> LabPage()
        AdminPage.Catalog -> CatalogPage()
        AdminPage.Setup -> SetupPage(state, viewModel::apply, viewModel::reset)
        AdminPage.Island -> {
            IslandKinds(state.tokens, state.island, viewModel::update)
            val navigator = LocalNavigator.current
            LionRowGroup(null) {
                LionRow(AdminTexts.islandContents, icon = UiIcons.Layers, subtitle = AdminTexts.islandContentsNote, onClick = { navigator.navigate(Screen.Island) })
            }
        }
        AdminPage.Bars -> Unit
    }
    page.groups.forEach { KnobCard(it, state.tokens, viewModel::update) }
    if (page.groups.any { group -> group.knobs.any { it.changed(state.tokens) } }) {
        LionButton(
            AdminTexts.resetPage,
            { viewModel.update { page.groups.flatMap { group -> group.knobs }.fold(it) { tokens, knob -> knob.reset(tokens) } } },
            Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Undo
        )
    }
}

/** Los mandos de una pieza en una tarjeta. Cada uno dice su valor, y si se cambió, un toque en él lo devuelve. */
@Composable
internal fun KnobCard(group: KnobGroup, tokens: DesignTokens, update: ((DesignTokens) -> DesignTokens) -> Unit) {
    LionRowGroup(group.title) {
        group.knobs.forEachIndexed { index, knob ->
            if (index > 0) Hairline()
            when (knob) {
                is SwitchKnob -> LionSwitchRow(knob.label, knob.read(tokens), { on -> update { knob.write(it, on) } }, subtitle = knob.note)
                is NumberKnob -> Column {
                    KnobTitle(knob, tokens, update)
                    LionSlider(
                        knob.position(tokens), { position -> update { knob.write(it, knob.at(position)) } }, 0..knob.steps, knob.label,
                        valueText = knob.text(tokens)
                    )
                }
                is ChoiceKnob -> Column {
                    KnobTitle(knob, tokens, update)
                    LionTabs(knob.labels, knob.read(tokens), { choice -> update { knob.write(it, choice) } }, Modifier.padding(top = LionSpace.x8, bottom = LionSpace.x12))
                }
            }
        }
    }
}

@Composable
private fun KnobTitle(knob: Knob, tokens: DesignTokens, update: ((DesignTokens) -> DesignTokens) -> Unit) {
    val changed = knob.changed(tokens)
    Row(Modifier.fillMaxWidth().padding(top = LionSpace.x12), verticalAlignment = Alignment.CenterVertically) {
        Text(knob.label, Modifier.weight(1f), style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
        Row(
            if (changed) Modifier.pressable({ update(knob::reset) }, onClickLabel = AdminTexts.reset).heightIn(min = 24.dp) else Modifier.heightIn(min = 24.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
        ) {
            Text(knob.text(tokens), style = LionType.number, color = if (changed) LionTheme.colors.AccentText else LionTheme.colors.TextSecondary)
            if (changed) Icon(UiIcons.Undo, null, tint = LionTheme.colors.AccentText, modifier = Modifier.size(LionIcon.Small))
        }
    }
}

/** El texto de «Configuración actual», para leerlo, mandarlo o traer el de otro teléfono. */
@Composable
private fun SetupPage(state: AdminUiState, onApply: (AdminSetup) -> Unit, onReset: () -> Unit) {
    val context = LocalContext.current
    var onlyChanged by rememberSaveable { mutableStateOf(true) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    val text = remember(state, onlyChanged) { setupText(state.tokens, state.look, BuildConfig.VERSION_NAME, onlyChanged, state.island, state.coach, state.settings) }
    val clipboard = remember(context) { context.getSystemService(ClipboardManager::class.java) }
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    fun bring(found: String?) {
        val setup = found?.let(::setupFrom)
        if (setup != null) onApply(setup)
        if (setup != null) toasts.show(AdminTexts.pasted, LionTone.Success) else toasts.show(AdminTexts.notASetup, LionTone.Danger)
    }
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { file -> if (file != null) scope.launch { bring(context.readSetup(file)) } }
    if (confirming) LionConfirmSheet(
        AdminTexts.resetAllTitle, AdminTexts.resetAllMessage, AdminTexts.reset, { confirming = false; onReset() }, { confirming = false },
        icon = UiIcons.Undo, destructive = true
    )
    Text(AdminTexts.setupHint, Modifier.padding(horizontal = LionSpace.x4), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    Column(verticalArrangement = Arrangement.spacedBy(LionTheme.tokens.card.gap.dp)) {
        LionTabs(listOf(AdminTexts.onlyChanged, AdminTexts.everything), if (onlyChanged) 0 else 1, { onlyChanged = it == 0 })
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            LionButton(AdminTexts.copy, {
                clipboard.setPrimaryClip(ClipData.newPlainText(AdminTexts.title, text))
                toasts.show(AdminTexts.copied, LionTone.Success)
            }, Modifier.weight(1f), LionButtonStyle.Secondary, icon = UiIcons.Copy)
            // En un archivo: es largo, y hay apps que cortan un texto así
            LionButton(AdminTexts.share, { scope.launch { context.shareFile(text, "LionFitness-${LocalDate.now()}.txt", "text/plain") } }, Modifier.weight(1f), icon = UiIcons.Share)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            LionButton(AdminTexts.paste, { bring(clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()) }, Modifier.weight(1f), LionButtonStyle.Outline, icon = UiIcons.Save)
            // Hay gestores que le cambian el tipo al archivo: se deja elegir cualquiera y se mira lo que trae
            LionButton(AdminTexts.open, { opener.launch(arrayOf("*/*")) }, Modifier.weight(1f), LionButtonStyle.Outline, icon = UiIcons.Layers)
        }
        LionCard(Modifier.fillMaxWidth()) {
            SelectionContainer { Text(text, style = LionType.caption, color = LionTheme.colors.TextPrimary) }
        }
        LionButton(AdminTexts.resetAll, { confirming = true }, Modifier.fillMaxWidth(), LionButtonStyle.Danger, icon = UiIcons.Undo)
    }
}

/** Más que esto no es una configuración: no se lee entero un vídeo que se eligió por error. */
private const val SETUP_MAX = 512 * 1024

private suspend fun Context.readSetup(file: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        contentResolver.openInputStream(file)?.reader()?.use { reader ->
            val text = CharArray(SETUP_MAX)
            var read = 0
            while (read < text.size) read += reader.read(text, read, text.size - read).takeIf { it > 0 } ?: break
            String(text, 0, read)
        }
    }.getOrNull()
}
