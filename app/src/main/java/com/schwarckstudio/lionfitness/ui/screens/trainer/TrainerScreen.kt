package com.schwarckstudio.lionfitness.ui.screens.trainer

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.AiProblem
import com.schwarckstudio.lionfitness.domain.logic.readableAnswer
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionAlert
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.screens.community.ReportSheet
import com.schwarckstudio.lionfitness.ui.screens.share.AiPlanSheet
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Por dónde empezar a preguntar. */
private val Openers = listOf(R.string.trainer_ask_week, R.string.trainer_ask_today, R.string.trainer_ask_stuck, R.string.trainer_ask_rest)

/** Hablar con una IA que conoce tus entrenos. Se elige cuál y se pone la clave propia; la rutina que proponga se guarda con un toque. */
@Composable
fun TrainerScreen(viewModel: TrainerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var settingUp by rememberSaveable { mutableStateOf(false) }
    var plan by rememberSaveable { mutableStateOf<String?>(null) }
    ConfigureTopBar(
        stringResource(R.string.trainer_title), onBackClick = { navigator.back() },
        actions = if (state.isReady) listOf(TopBarAction(stringResource(R.string.trainer_setup), UiIcons.Settings) { settingUp = true }) else emptyList(),
        menuItems = if (state.said.isEmpty()) emptyList() else listOf(TopBarMenuItem(stringResource(R.string.trainer_start_over), viewModel::startOver, UiIcons.Undo))
    )
    if (settingUp) TrainerSetupSheet(state, viewModel) { settingUp = false }
    plan?.let { answer -> AiPlanSheet(answer) { plan = null } }
    var flagging by remember { mutableStateOf<Said?>(null) }
    val toasts = LocalToasts.current
    val sent = stringResource(R.string.flag_sent)
    val notSent = stringResource(R.string.flag_not_sent)
    flagging?.let { said ->
        ReportSheet(false, { reason -> viewModel.flag(said, reason) { if (it) toasts.show(sent, LionTone.Success) else toasts.show(notSent, LionTone.Warning) }; flagging = null }, stringResource(R.string.flag_answer_note)) { flagging = null }
    }
    if (state.isLoading) return
    if (!state.isReady) return LazyColumn(Modifier.fillMaxSize(), contentPadding = barsPadding(BottomBar.None)) {
        item {
            LionEmpty(UiIcons.Bolt, stringResource(R.string.trainer_welcome), stringResource(R.string.trainer_welcome_note), hero = true) {
                LionButton(stringResource(R.string.trainer_begin), { settingUp = true }, Modifier.fillMaxWidth())
            }
        }
    }
    Column(Modifier.fillMaxSize().imePadding()) {
        val list = rememberLazyListState()
        val answering = state.answering
        // Se sigue lo que va llegando, salvo que se haya subido a leer
        LaunchedEffect(state.said.size, answering?.length) { if (!list.canScrollForward || state.said.lastOrNull()?.message?.isMine == true) list.scrollToItem(list.layoutInfo.totalItemsCount.coerceAtLeast(1) - 1, Int.MAX_VALUE / 2) }
        val bars = barsPadding(BottomBar.None)
        LazyColumn(Modifier.weight(1f).fillMaxWidth().fadingEdges(list), list, bars, verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            if (state.said.isEmpty()) item(key = "openers") { OpenersCard(state.setup!!.provider.label, viewModel::ask) }
            itemsIndexed(state.said) { _, said -> SaidCard(said, { flagging = said }) { plan = said.message.text } }
            if (answering != null) item(key = "answering") {
                Answer {
                    val text = readableAnswer(answering)
                    if (text.isEmpty()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                        LionSpinner(size = LionSize.Dot)
                        Text(stringResource(R.string.trainer_thinking), color = LionTheme.colors.TextSecondary, style = LionType.body)
                    } else Text(marked(text), color = LionTheme.colors.TextPrimary, style = LionType.body)
                }
            }
            state.problem?.let { problem -> item(key = "problem") { LionAlert(stringResource(problem.text), Modifier.fillMaxWidth(), tone = LionTone.Warning, action = stringResource(R.string.exercises_retry), onAction = viewModel::retry) } }
            if (state.refused) item(key = "refused") { LionAlert(stringResource(R.string.trainer_refused), Modifier.fillMaxWidth(), tone = LionTone.Warning) }
        }
        AskBar(answering != null, viewModel::ask, viewModel::stop)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpenersCard(name: String, onAsk: (String) -> Unit) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
    Text(stringResource(R.string.trainer_hello), color = LionTheme.colors.TextPrimary, style = LionType.section)
    Text(stringResource(R.string.trainer_hello_note, name), color = LionTheme.colors.TextSecondary, style = LionType.body)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Openers.forEach { opener ->
            val text = stringResource(opener)
            LionChip(text, false, { onAsk(text) })
        }
    }
}

@Composable
private fun SaidCard(said: Said, onFlag: () -> Unit, onPlan: () -> Unit) {
    if (said.message.isMine) return Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
        Text(
            said.message.text, Modifier.fillMaxWidth(MineWidth).padding(start = LionSpace.x40).background(LionTheme.colors.Cta, LionShapes.Card).padding(horizontal = LionSpace.x16, vertical = LionSpace.x12), LionTheme.colors.OnCta,
            style = LionType.body
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        val text = readableAnswer(said.message.text)
        if (text.isNotEmpty()) Answer {
            SelectionContainer { Text(marked(text), color = LionTheme.colors.TextPrimary, style = LionType.body) }
            if (said.cut) Text(stringResource(R.string.trainer_cut), Modifier.padding(top = LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.secondary)
            Text(
                stringResource(if (said.flagged) R.string.flag_done else R.string.feed_report), Modifier.align(Alignment.End).then(if (said.flagged) Modifier else Modifier.pressable(onFlag)).padding(top = LionSpace.x8),
                LionTheme.colors.TextTertiary, style = LionType.caption.copy(fontWeight = FontWeight.Bold)
            )
        }
        if (said.plan) LionPill(onClick = onPlan) { PillHeader(stringResource(R.string.trainer_plan), stringResource(R.string.trainer_plan_note)) { IconCircle(UiIcons.Barbell, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = LionTheme.colors.RoutinePush) } }
    }
}

private const val MineWidth = 0.92f

@Composable
private fun Answer(content: @Composable ColumnScope.() -> Unit) = LionCard(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) { content() }

/** Donde se escribe. Mientras contesta, el botón la para. */
@Composable
private fun AskBar(isAnswering: Boolean, onAsk: (String) -> Unit, onStop: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    fun send() {
        if (text.isBlank() || isAnswering) return
        onAsk(text)
        text = ""
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = LionSpace.x14).padding(top = LionSpace.x6, bottom = barsPadding(BottomBar.None).calculateBottomPadding().coerceAtMost(LionSpace.x40)),
        verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        LionTextField(
            text, { text = it.take(MostAsked) }, Modifier.weight(1f), placeholder = stringResource(R.string.trainer_field), singleLine = false,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send), keyboardActions = KeyboardActions(onSend = { send() })
        )
        if (isAnswering) LionIconButton(UiIcons.Close, stringResource(R.string.trainer_stop), onStop)
        else LionIconButton(UiIcons.ArrowUp, stringResource(R.string.trainer_send), ::send, background = LionTheme.colors.Cta, tint = LionTheme.colors.OnCta, enabled = text.isNotBlank())
    }
}

private const val MostAsked = 4_000

/** Las IA escriben con algo de Markdown: la negrita se ve como negrita, y las listas y los títulos, sin sus signos. */
private fun marked(text: String): AnnotatedString = buildAnnotatedString {
    text.lines().forEachIndexed { index, line ->
        if (index > 0) append('\n')
        val title = line.startsWith("#")
        val clean = if (title) line.trimStart('#', ' ') else if (line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ")) "• " + line.trimStart().drop(2) else line
        clean.split("**").forEachIndexed { part, piece -> if (part % 2 == 1 || title) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(piece) } else append(piece) }
    }
}

@get:StringRes
internal val AiProblem.text: Int
    get() = when (this) {
        AiProblem.Offline -> R.string.trainer_offline
        AiProblem.Key -> R.string.trainer_bad_key
        AiProblem.Limit -> R.string.trainer_limit
        AiProblem.Busy -> R.string.trainer_busy
        AiProblem.Model -> R.string.trainer_bad_model
        AiProblem.Other -> R.string.trainer_failed
    }
