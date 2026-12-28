package com.schwarckstudio.lionfitness.ui.screens.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.DOOR_LINK
import com.schwarckstudio.lionfitness.domain.logic.ExerciseComfort
import com.schwarckstudio.lionfitness.domain.logic.JournalItem
import com.schwarckstudio.lionfitness.domain.logic.JournalSummary
import com.schwarckstudio.lionfitness.ui.components.coach.AdviceCard
import com.schwarckstudio.lionfitness.ui.components.coach.RestGuideSheet
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.journal.FeelingSheet
import com.schwarckstudio.lionfitness.ui.components.journal.FeelingSubject
import com.schwarckstudio.lionfitness.ui.components.journal.FeelingViewModel
import com.schwarckstudio.lionfitness.ui.components.journal.MoodFace
import com.schwarckstudio.lionfitness.ui.components.journal.Told
import com.schwarckstudio.lionfitness.ui.components.journal.moodName
import com.schwarckstudio.lionfitness.ui.components.journal.text
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPage
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.rememberTopList
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.nfc.NfcState
import com.schwarckstudio.lionfitness.ui.components.nfc.nfcState
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.exercises.StickerSheet
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import java.time.YearMonth

/** Hasta cuántos días atrás se invita a contar cómo fue: de lo de antes ya nadie se acuerda. */
private const val RemembersFor = 10L

/** Todo lo que la persona cuenta de sí misma, junto: cómo le fue en cada entreno, sus notas y cómo le sienta cada ejercicio. */
@Composable
fun JournalScreen(viewModel: JournalViewModel = hiltViewModel(), feelings: FeelingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val asked by feelings.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val today = remember(state) { LocalDate.now() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var hasGuide by rememberSaveable { mutableStateOf(false) }
    var telling by rememberSaveable { mutableStateOf<FeelingSubject?>(null) }
    LaunchedEffect(telling) { telling?.let(feelings::show) }
    telling?.let { subject ->
        asked?.takeIf { if (subject.sessionId != null) it.subject.sessionId == subject.sessionId else it.subject.entryId == subject.entryId && it.subject.sessionId == null }
            ?.let { FeelingSheet(it, null, feelings::save) { telling = null } }
    }
    if (hasGuide) RestGuideSheet { hasGuide = false }
    var recording by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val visits = hiltViewModel<GymVisitsViewModel>()
    if (recording) StickerSheet(DOOR_LINK, stringResource(R.string.visit_door), visits::linkDoor) { recording = false }
    ConfigureTopBar(
        stringResource(R.string.journal_title), onBackClick = { navigator.back() }, actions = listOf(TopBarAction(stringResource(R.string.journal_add), UiIcons.Plus) { telling = FeelingSubject() }),
        menuItems = if (remember { nfcState(context) } == NfcState.None) emptyList() else listOf(TopBarMenuItem(stringResource(R.string.visit_sticker), { recording = true }, UiIcons.Sticker))
    )
    if (state.isLoading) return
    if (state.months.isEmpty()) {
        EmptyPage(UiIcons.Note, stringResource(R.string.journal_empty_title), stringResource(R.string.journal_empty_message), color = LionTheme.colors.RoutineFull) {
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                LionButton(stringResource(R.string.journal_add), { telling = FeelingSubject() }, Modifier.fillMaxWidth(), icon = UiIcons.Plus)
                DoorPill()
            }
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize(), rememberTopList(state.advice), contentPadding = barsPadding(BottomBar.None), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        item(key = "door") { DoorPill() }
        items(state.advice) { AdviceCard(it, onPainGone = viewModel::painIsGone) }
        state.summary?.let { item(key = "summary") { SummaryCard(it) } }
        item(key = "guide") {
            LionRowGroup(null) { LionRow(stringResource(R.string.guide_title), icon = UiIcons.Heart, subtitle = stringResource(R.string.guide_row_note), onClick = { hasGuide = true }) }
        }
        item(key = "tabs") {
            LionTabs(listOf(R.string.journal_all, R.string.journal_told, R.string.nav_exercises).map { stringResource(it) }, tab, { tab = it }, Modifier.padding(top = LionSpace.x4))
        }
        when (tab) {
            2 -> comfort(state.comfort) { navigator.navigate(Screen.ExerciseDetail(it)) }
            else -> days(
                if (tab == 0) state.months else state.told, state.names, today,
                onOpen = { item ->
                    val muscle = item.entry?.muscle
                    if (muscle != null) navigator.navigate(Screen.Photos(muscle)) else item.report?.let { navigator.navigate(Screen.WorkoutDetail(it.id)) } ?: run { telling = FeelingSubject(entryId = item.entry?.id) }
                },
                onTell = { telling = FeelingSubject(sessionId = it) }
            )
        }
    }
}

private fun LazyListScope.days(
    months: List<Pair<YearMonth, List<JournalItem>>>, names: Map<String, String>, today: LocalDate, onOpen: (JournalItem) -> Unit, onTell: (String) -> Unit
) {
    if (months.isEmpty()) item(key = "nothing") { LionEmpty(UiIcons.Note, stringResource(R.string.journal_nothing_title), stringResource(R.string.journal_nothing_message)) }
    months.forEach { (month, items) ->
        item(key = month.toString()) {
            SectionTitle(month.atDay(1).text(if (month.year == today.year) "MMMM" else "MMMMy", appLocale).replaceFirstChar { it.uppercase() }, Modifier.padding(top = LionSpace.x8))
        }
        items(items, key = { it.report?.id ?: it.entry!!.id }) { item ->
            DayCard(item, names, { onOpen(item) }, item.report?.takeIf { item.entry == null && item.day > today.minusDays(RemembersFor) }?.let { { onTell(it.id) } })
        }
    }
}

/** Un día del diario: qué se hizo, cómo se estuvo y lo que se escribió. */
@Composable
private fun DayCard(item: JournalItem, names: Map<String, String>, onOpen: () -> Unit, onTell: (() -> Unit)?) {
    val colors = LionTheme.colors
    val report = item.report
    LionCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            (item.entry?.feeling ?: item.entry?.look)?.let { MoodFace(it) } ?: IconCircle(if (report != null) UiIcons.Barbell else UiIcons.Note, color = if (report != null) colors.InfoText else colors.TextSecondary, size = LionSize.Large)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(
                    report?.name ?: item.entry?.muscle?.label ?: item.entry?.exerciseId?.let(names::get)?.replaceFirstChar { it.uppercase() } ?: stringResource(R.string.journal_day),
                    style = LionType.title, color = colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                val day = item.day.text("EEEdMMM", appLocale).replaceFirstChar { it.uppercase() }
                Text(
                    if (report != null) stringResource(R.string.journal_workout, day, durationText(report.seconds), pluralStringResource(R.plurals.train_sets_count, report.workingSets, report.workingSets)) else day, style = LionType.caption, color = colors.TextSecondary
                )
                if (item.entry != null || item.byExercise.isNotEmpty()) Told(item.entry, item.byExercise, { names[it]?.replaceFirstChar { letter -> letter.uppercase() } })
                report?.session?.note?.takeIf { it.isNotBlank() }?.let { Text(it, style = LionType.secondary, color = colors.TextPrimary) }
                if (onTell != null) LionButton(stringResource(R.string.journal_tell), onTell, style = LionButtonStyle.Secondary, size = LionButtonSize.Small)
            }
        }
    }
}

/** Los que molestan y los que sientan bien, según lo que se ha contado. */
private fun LazyListScope.comfort(all: List<ExerciseComfort>, onOpen: (String) -> Unit) {
    if (all.isEmpty()) {
        item(key = "no_comfort") { LionEmpty(UiIcons.Heart, stringResource(R.string.journal_comfort_empty_title), stringResource(R.string.journal_comfort_empty_message)) }
        return
    }
    val (bad, good) = all.partition { it.hurts }
    if (bad.isNotEmpty()) item(key = "bad") { ComfortGroup(stringResource(R.string.journal_bad), bad, onOpen) }
    if (good.isNotEmpty()) item(key = "good") { ComfortGroup(stringResource(R.string.journal_good), good, onOpen) }
}

@Composable
private fun ComfortGroup(title: String, exercises: List<ExerciseComfort>, onOpen: (String) -> Unit) {
    LionRowGroup(title, Modifier.padding(top = LionSpace.x8)) {
        exercises.forEachIndexed { index, comfort ->
            if (index > 0) Hairline()
            val exercise = comfort.exercise
            LionRow(
                exercise.displayName().replaceFirstChar { it.uppercase() }, subtitle = comfort.text(), onClick = { onOpen(exercise.exerciseId) },
                leading = { ExerciseThumb(exercise.gifUrl, exercise.localMediaPath, exercise.target, size = LionSize.Large, work = exercise.work) }
            )
        }
    }
}

/** Cómo se ha estado el último mes, y si mejor o peor que el anterior. */
@Composable
private fun SummaryCard(summary: JournalSummary) {
    val colors = LionTheme.colors
    val feeling = summary.feeling
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        if (feeling != null) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            val level = Math.round(feeling).toInt()
            MoodFace(level, size = LionSize.Tile)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.journal_month), style = LionType.caption, color = colors.TextSecondary)
                Text(stringResource(moodName(level)), style = LionType.section, color = colors.TextPrimary)
                val change = summary.feelingBefore?.let { feeling - it }
                if (change != null) Text(
                    stringResource(if (change > 0.3) R.string.journal_better else if (change < -0.3) R.string.journal_worse else R.string.journal_same), style = LionType.secondary,
                    color = if (change > 0.3) colors.PositiveText else if (change < -0.3) colors.WarningText else colors.TextSecondary
                )
            }
            if (summary.feelings.size > 2) LionSparkline(
                summary.feelings.map { it.second.toDouble() }, stringResource(R.string.journal_trend), Modifier.width(LionSize.Tile * 1.7f).height(LionSize.Large),
                days = summary.feelings.map { it.first.toEpochDay() }, least = 2.0
            )
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val cell = Modifier.weight(1f).fillMaxHeight()
            StatCell(stringResource(R.string.journal_count), summary.told.toString(), cell, icon = UiIcons.Note)
            summary.energy?.let { StatCell(stringResource(R.string.feeling_energy), it.localText(1), cell, stringResource(R.string.journal_of_five), UiIcons.Flame) }
        }
        summary.bestWorkout?.let { Text(stringResource(R.string.journal_best, it), style = LionType.secondary, color = colors.TextSecondary) }
    }
}
