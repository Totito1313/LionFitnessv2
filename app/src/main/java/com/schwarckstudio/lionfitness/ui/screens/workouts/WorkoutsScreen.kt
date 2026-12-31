package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.byDay
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCheckbox
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionHeld
import com.schwarckstudio.lionfitness.ui.components.kit.LionHint
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbar
import com.schwarckstudio.lionfitness.ui.components.kit.LionToolbarDivider
import com.schwarckstudio.lionfitness.ui.components.kit.LionTour
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.Tour
import com.schwarckstudio.lionfitness.ui.components.kit.TourSpot
import com.schwarckstudio.lionfitness.ui.components.kit.rememberListHold
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.kit.tourSpot
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderExtra
import com.schwarckstudio.lionfitness.ui.components.navigation.HeaderFigure
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.morphingContent
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberFigureHeaderState
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.components.share.shareText
import com.schwarckstudio.lionfitness.ui.components.workouts.HeatCalendar
import com.schwarckstudio.lionfitness.ui.components.workouts.LogActions
import com.schwarckstudio.lionfitness.ui.components.workouts.WeekMedals
import com.schwarckstudio.lionfitness.ui.components.workouts.WeekMedalsHeight
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutLine
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutPill
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutsTable
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.SettingsSection
import com.schwarckstudio.lionfitness.ui.screens.photos.AddPhotoSheet
import com.schwarckstudio.lionfitness.ui.screens.photos.PhotosViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.forSearch
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightText
import com.schwarckstudio.lionfitness.util.wholeMinutes
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.flow.drop

/**
 * Lo entrenado hasta hoy: el mes teñido por lo que pesó cada día y, debajo, cada entreno en su píldora. Mantener una pulsada saca lo que
 * se le puede hacer; desde el menú se eligen varias, para compararlas o borrarlas de una vez.
 */
@Composable
fun WorkoutsScreen(viewModel: WorkoutsViewModel = hiltViewModel(), photos: PhotosViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    if (state.isLoading || state.reports.isEmpty()) {
        ConfigureTopBar(stringResource(R.string.nav_workouts_short))
        if (state.isLoading) return
        WorkoutsEmpty(barsPadding(BottomBar.IslandAndRow), today, { navigator.navigate(Screen.ActiveTraining) }, { navigator.navigate(Screen.Recommend()) }) { navigator.navigate(Screen.SettingsPage(SettingsSection.Data)) }
        return
    }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var chosen by rememberSaveable { mutableStateOf<List<String>?>(null) }
    var query by rememberSaveable { mutableStateOf<String?>(null) }
    var seesMuscles by rememberSaveable { mutableStateOf(false) }
    var held by remember { mutableStateOf<Pair<String, Rect>?>(null) }
    var photoOf by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var onDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val byId = remember(state.reports) { state.reports.associateBy { it.id } }
    val byDay = remember(state.reports) { state.reports.byDay() }
    val changes = remember(state.reports) { state.reports.associate { one -> one.id to state.reports.previousOf(one)?.let { one.volumeKg - it.volumeKg } } }

    fun actionsOf(report: WorkoutReport) = LogActions(
        onOpen = { navigator.navigate(Screen.WorkoutDetail(report.id)) }, onRepeat = { navigator.navigate(Screen.RepeatWorkout(report.id)) }, onEdit = { navigator.navigate(Screen.EditWorkout(report.id)) }, onPhoto = { photoOf = report.id },
        onCopy = { navigator.navigate(Screen.CreateRoutine(preloadedExerciseIds = report.exercises.map { it.exerciseId })) }, onShare = { navigator.navigate(Screen.Share(ShareTopic.Workout, report.id)) }, onDelete = { deleting = listOf(report.id) }
    )
    photoOf?.let { id -> byId[id]?.let { report -> AddPhotoSheet(null, null, photos, onDay = report.startTime.toLocalDate()) { photoOf = null } } }
    onDay?.let { day -> DaySheet(LocalDate.ofEpochDay(day), byDay[LocalDate.ofEpochDay(day)].orEmpty(), changes, { onDay = null; navigator.navigate(Screen.WorkoutDetail(it)) }) { onDay = null } }
    if (deleting.isNotEmpty()) LionConfirmSheet(
        title = pluralStringResource(R.plurals.log_delete_title, deleting.size, deleting.size), message = stringResource(R.string.report_delete_message), confirmText = stringResource(R.string.common_delete),
        onConfirm = { viewModel.delete(*deleting.toTypedArray()); deleting = emptyList(); chosen = null }, onDismissRequest = { deleting = emptyList() }, icon = UiIcons.Trash, destructive = true
    )
    held?.let { (id, at) -> byId[id]?.let { report -> Held(report, changes[id], at, actionsOf(report)) { held = null } } }

    val picking = chosen
    val header = rememberFigureHeaderState(extraHeight = WeekMedalsHeight)
    val search = rememberPinnedHeader(estimate = SearchHeight) { SearchField(query.orEmpty()) { query = it } }
    BackHandler(picking != null || query != null) { if (picking != null) chosen = null else query = null }
    if (picking != null) ConfigureTopBar(
        pluralStringResource(R.plurals.log_chosen, picking.size, picking.size), onBackClick = { chosen = null }, closes = true, hidesAction = true, actions = listOf(TopBarAction(stringResource(R.string.log_choose_all), UiIcons.Check) { chosen = state.reports.map { it.id } })
    ) else if (query != null) ConfigureTopBar(
        // Fijo bajo la barra: dentro de la lista quedaba tapado por ella
        stringResource(R.string.nav_workouts_short), pinned = search, hidesAction = true, actions = listOf(TopBarAction(stringResource(R.string.log_search_close), UiIcons.Close) { query = null })
    ) else ConfigureTopBar(
        stringResource(R.string.nav_workouts_short), actions = listOf(TopBarAction(stringResource(R.string.log_search), UiIcons.CalendarSearch) { query = "" }),
        menuItems = listOf(TopBarMenuItem(stringResource(R.string.log_choose), { chosen = emptyList(); opened = null }, UiIcons.Target)),
        header = state.week?.let { TopBarHeader(header, workoutsFigure(it, byDay, state.planned, state.planDays, today)) }
    )

    val words = query.orEmpty().forSearch().split(' ').filter { it.isNotBlank() }
    val locale = appLocale
    val history = if (words.isEmpty()) state.history else state.history.map { (period, workouts) ->
        period to workouts.filter { report -> "${report.name} ${report.startTime.toLocalDate().text("EEEEdMMMMy", locale)} ${report.exercises.joinToString(" ") { it.name.orEmpty() }}".forSearch().let { text -> words.all { it in text } } }
    }.filter { it.second.isNotEmpty() }
    val cascade = rememberStagger()
    val list = rememberLazyListState()
    val hold = rememberListHold(list, header.takeIf { picking == null && query == null })
    // Buscar y dejar de buscar cambian lo que hay arriba: con la lista a medias, el encabezado abierto se montaría encima
    val isSearching by rememberUpdatedState(query != null)
    LionTour(Tour.Workouts, history.isNotEmpty() && picking == null && query == null)
    LaunchedEffect(list) { snapshotFlow { isSearching }.drop(1).collect { list.scrollToItem(0) } }
    Box(Modifier.fillMaxSize()) {
        LazyColumn((if (picking == null && query == null) Modifier.morphingContent(header) else Modifier).fillMaxSize(), list, contentPadding = barsPadding(BottomBar.IslandAndRow, pinned = search.takeIf { query != null && picking == null }), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (picking == null && query == null) item(key = "calendar") {
                HeatCalendar(
                    byDay, today, state.planned, state.heatBy, viewModel::setHeatBy, seesMuscles, { seesMuscles = it },
                    { day -> byDay[day]?.singleOrNull()?.let { navigator.navigate(Screen.WorkoutDetail(it.id)) } ?: run { onDay = day.toEpochDay() } }, Modifier.tourSpot(TourSpot.Week).staggerIn(cascade)
                )
            }
            if (history.isEmpty()) item(key = "nothing") { LionEmpty(UiIcons.Search, stringResource(R.string.log_nothing_title), stringResource(R.string.log_nothing_message)) }
            history.forEach { (period, workouts) ->
                item(key = period.toString()) {
                    val kilos = workouts.sumOf { it.volumeKg }.weighed(0)
                    val done = if (period == HistoryPeriod.ThisWeek && state.planDays > 0) stringResource(R.string.log_of, workouts.size, state.planDays) else workouts.size.toString()
                    ListLabel(period.title(), Modifier.staggerIn(cascade).padding(top = LionSpace.x10), "$done · $kilos")
                }
                items(workouts, key = { it.id }) { report ->
                    if (picking != null) Column(Modifier.animateItem(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                        ChoicePill(report, report.id in picking) { chosen = if (report.id in picking) picking - report.id else picking + report.id }
                        // Con dos elegidos se ven frente a frente junto al último que se tocó, sin tener que ir a buscarlos
                        val pair = if (picking.size == 2 && picking.last() == report.id) picking.mapNotNull(byId::get).sortedByDescending { it.startTime } else emptyList()
                        if (pair.size == 2) WorkoutsTable(pair[0], pair[1])
                    }
                    else WorkoutPill(
                        report, changes[report.id], state.moods[report.id], opened == report.id, { hold(report.id); opened = if (opened == report.id) null else report.id }, actionsOf(report), (if (report.id == history.first().second.first().id) Modifier.tourSpot(TourSpot.WorkoutRow) else Modifier).staggerIn(cascade), onHold = { held = report.id to it }
                    )
                }
            }
        }
        if (!picking.isNullOrEmpty()) LionToolbar(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = ToolbarUp)) {
            if (picking.size == 2) {
                LionButton(stringResource(R.string.log_compare), { byId[picking[0]]?.let { navigator.navigate(Screen.CompareWorkouts(picking[0], picking[1])) } }, style = LionButtonStyle.Ghost, size = LionButtonSize.Medium, icon = UiIcons.Turn)
                LionToolbarDivider()
            }
            LionButton(
                stringResource(R.string.common_share), { if (picking.size == 1) navigator.navigate(Screen.Share(ShareTopic.Workout, picking[0])) else context.shareText(picking.mapNotNull(byId::get).sortedByDescending { it.startTime }.asText(locale)) },
                style = LionButtonStyle.Ghost, size = LionButtonSize.Medium, icon = UiIcons.Share
            )
            LionToolbarDivider()
            LionIconButton(UiIcons.Trash, stringResource(R.string.common_delete), { deleting = picking }, background = Color.Transparent, tint = LionTheme.colors.NegativeText)
        }
    }
}

/** Por encima de la isla. */
private val ToolbarUp = 96.dp
private val SearchHeight = 60.dp

/** La semana en grande, con lo de cada día. Al bajar se encoge hasta la barra. */
@Composable
private fun workoutsFigure(week: WeekSummary, byDay: Map<LocalDate, List<WorkoutReport>>, planned: Map<LocalDate, RoutineLook>, planDays: Int, today: LocalDate): HeaderFigure {
    val monday = today.weekStart()
    val days = remember(byDay, planned, monday) {
        (0L..6L).map { monday.plusDays(it) }.map { day -> byDay[day]?.maxByOrNull { it.workingSets }?.toLook().let { done -> GlanceDay(done ?: planned[day], done != null) } }
    }
    return HeaderFigure(
        "week", stringResource(R.string.workouts_this_week), week.workouts.toString(),
        // Con entrenos de más, «5 de 4» no se entiende
        if (planDays >= week.workouts && planDays > 0) pluralStringResource(R.plurals.home_of_goal, planDays, planDays) else pluralStringResource(R.plurals.workouts_unit, week.workouts),
        if (week.workouts > 0) "${week.volumeKg.weighed(0)}  ·  ${durationText(week.seconds)}" else stringResource(R.string.home_week_empty),
        extra = HeaderExtra(WeekMedalsHeight, collapsedWidth = 176.dp, scales = true) { collapsed -> WeekMedals(days, today.dayOfWeek.value - 1, lettersAlpha = { 1f - collapsed() * 2 }) }
    )
}

/** Varios entrenos en palabras, para un chat. */
private fun List<WorkoutReport>.asText(locale: Locale): String = joinToString("\n\n") { report ->
    "${report.name} · ${report.startTime.toLocalDate().text("EEEEdMMMM", locale)}\n${report.volumeKg.weightText(locale, 0, grouping = true)} · ${durationText(report.seconds)}\n" +
        report.exercises.joinToString("\n") { one -> "${one.name.orEmpty()}: ${one.best?.mark?.text(locale).orEmpty()}" }
}

@Composable
private fun SearchField(text: String, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    LionTextField(text, onChange, Modifier.padding(horizontal = LionSpace.x16).padding(bottom = LionSpace.x8).focusRequester(focus), placeholder = stringResource(R.string.log_search_hint), icon = UiIcons.Search)
}

@Composable
private fun ChoicePill(report: WorkoutReport, isOn: Boolean, onToggle: () -> Unit) {
    val ring by animateColorAsState(if (isOn) LionTheme.colors.Primary else LionTheme.colors.Primary.copy(alpha = 0f), label = "chosenRing")
    LionPill(Modifier.border(2.dp, ring, LionShapes.RowPill).semantics { toggleableState = ToggleableState(isOn) }, onClick = onToggle) {
        WorkoutLine(report, null, leading = { Box(Modifier.size(LionSize.Thumb).clip(CircleShape).background(if (isOn) LionTheme.colors.Primary.copy(alpha = LionVeil.Light) else LionTheme.colors.Cell), contentAlignment = Alignment.Center) { LionCheckbox(ToggleableState(isOn)) } })
    }
}

/** El entreno que se mantiene pulsado, y lo que se le puede hacer. */
@Composable
private fun Held(report: WorkoutReport, change: Double?, at: Rect, actions: LogActions, onDismiss: () -> Unit) {
    @Composable
    fun Tool(icon: ImageVector, label: Int, tint: Color = LionTheme.colors.TextPrimary, onClick: () -> Unit) = LionIconButton(icon, stringResource(label), { onDismiss(); onClick() }, size = LionSize.Large, background = Color.Transparent, tint = tint)
    LionHeld(
        at, onDismiss, hint = { LionHint("workout_photo", stringResource(R.string.log_photo_hint_title), stringResource(R.string.log_photo_hint_text), tail = 0.46f, leavesSeen = true) },
        toolbar = {
            Tool(UiIcons.Repeat, R.string.log_repeat, onClick = actions.onRepeat)
            Tool(UiIcons.Edit, R.string.log_edit, onClick = actions.onEdit)
            LionToolbarDivider()
            Tool(UiIcons.Camera, R.string.log_photo, onClick = actions.onPhoto)
            Tool(UiIcons.Copy, R.string.log_copy, onClick = actions.onCopy)
            Tool(UiIcons.Share, R.string.common_share, onClick = actions.onShare)
            LionToolbarDivider()
            Tool(UiIcons.Trash, R.string.common_delete, LionTheme.colors.NegativeText, actions.onDelete)
        }
    ) { LionPill { WorkoutLine(report, change) } }
}

/** Los entrenos de un día en el que hubo más de uno. */
@Composable
private fun DaySheet(day: LocalDate, reports: List<WorkoutReport>, changes: Map<String, Double?>, onOpen: (String) -> Unit, onDismiss: () -> Unit) =
    LionSheet(onDismiss, title = day.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() }) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) { reports.forEach { report -> LionPill(onClick = { onOpen(report.id) }) { WorkoutLine(report, changes[report.id]) } } }
    }

/** Lo que ocupan los siete días en el encabezado. */
val WeekStripHeight = 60.dp

/** Los entrenos de la semana, y sus siete días, que al encogerse el encabezado quedan en siete puntos. [planned]: los que el plan reserva. */
@Composable
fun weekFigure(
    week: WeekSummary,
    key: String = "week",
    unit: String = pluralStringResource(R.plurals.workouts_unit, week.workouts),
    detail: String? = "${week.volumeKg.weighed(0)}  ·  ${durationText(week.seconds)}".takeIf { week.workouts > 0 },
    detailColor: Color = Color.Unspecified,
    planned: List<Boolean>? = null
) = HeaderFigure(
    key, stringResource(R.string.workouts_this_week), week.workouts.toString(), unit, detail, detailColor,
    HeaderExtra(WeekStripHeight, collapsedWidth = 168.dp, scales = true) { collapsed ->
        WeekStrip(week.days, week.today, planned = planned, lettersAlpha = { 1f - collapsed() * 2 })
    }
)

@Composable
private fun HistoryPeriod.title(): String = when (this) {
    HistoryPeriod.ThisWeek -> stringResource(R.string.workouts_this_week)
    HistoryPeriod.LastWeek -> stringResource(R.string.workouts_last_week)
    is HistoryPeriod.Month -> month.atDay(1).text("MMMMy", appLocale).replaceFirstChar { it.uppercase() }
}

/** Los siete días con los que ya se entrenó marcados, y lo que suman. */
@Composable
fun WeekCard(week: WeekSummary, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, planned: List<Boolean>? = null) {
    LionCard(modifier.fillMaxWidth(), onClick = onClick) {
        WeekStrip(week.days, week.today, planned = planned)
        Spacer(Modifier.height(LionSpace.x14))
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            StatCell(stringResource(R.string.nav_workouts_short), week.workouts.toString(), Modifier.weight(1f))
            StatCell(stringResource(R.string.report_volume), week.volumeKg.localWeight(0), Modifier.weight(1.3f), Units.weight)
            StatCell(stringResource(R.string.report_time), wholeMinutes(week.seconds).toString(), Modifier.weight(1f), "min")
        }
    }
}

/** [planned] rodea los días que el plan reserva para entrenar. */
@Composable
fun WeekStrip(days: List<Boolean>, today: Int, modifier: Modifier = Modifier, planned: List<Boolean>? = null, lettersAlpha: () -> Float = { 1f }) {
    val summary = pluralStringResource(R.plurals.workouts_days_trained, days.count { it }, days.count { it })
    Row(modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = summary }, horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEachIndexed { index, trained ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                Text(
                    weekDayLetter(index), Modifier.graphicsLayer { alpha = lettersAlpha().coerceIn(0f, 1f) }, style = LionType.label,
                    color = if (index == today) LionTheme.colors.TextPrimary else LionTheme.colors.TextTertiary
                )
                Box(
                    Modifier.size(LionSize.Small).clip(CircleShape).background(
                        when {
                            trained -> LionTheme.colors.Primary
                            index == today -> LionTheme.colors.Neutral
                            else -> LionTheme.colors.Cell
                        }
                    ).then(
                        if (!trained && index >= today && planned?.get(index) == true) Modifier.border(1.5.dp, LionTheme.colors.TextTertiary, CircleShape)
                        else Modifier
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    if (trained) Icon(UiIcons.Check, null, tint = LionTheme.colors.OnPrimary, modifier = Modifier.size(LionIcon.Medium))
                    else if (index == today) Box(Modifier.size(6.dp).clip(CircleShape).background(LionTheme.colors.TextPrimary))
                }
            }
        }
    }
}
