package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.schwarckstudio.lionfitness.MainViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ReadyRoutine
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.model.ProgramItem
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.SUGGESTION
import com.schwarckstudio.lionfitness.ui.components.coach.RecommendRow
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PagerSync
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.rememberListHold
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.PinnedHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.components.routines.FolderEditSheet
import com.schwarckstudio.lionfitness.ui.components.routines.FolderPill
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramActions
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCard
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramsCalendar
import com.schwarckstudio.lionfitness.ui.components.routines.ReadyCarousel
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineActions
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.SuggestionActions
import com.schwarckstudio.lionfitness.ui.components.routines.SuggestionCard
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyActions
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyCard
import com.schwarckstudio.lionfitness.ui.components.routines.upNextText
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.ProgramAsk
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.newPlanScreen
import com.schwarckstudio.lionfitness.ui.screens.share.AiPlanSheet
import com.schwarckstudio.lionfitness.ui.theme.ColorGroup.Routines
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

private const val SHARE_LINK = "lionfitness://share/"

/** Las rutinas, los planes semanales y los programas de la persona. */
@Composable
fun RoutinesScreen(selectedTab: Int, onTabSelected: (Int) -> Unit, viewModel: RoutinesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val pager = rememberPagerState(initialPage = selectedTab) { 3 }
    PagerSync(pager, selectedTab, onTabSelected)

    val tabs = rememberPinnedHeader(estimate = 48.dp) {
        LionTabs(
            options = listOf(
                stringResource(R.string.routines_individual_tab), stringResource(R.string.routines_weekly_tab), stringResource(R.string.routines_programs_tab)
            ),
            selectedIndex = pager.targetPage,
            onSelect = onTabSelected,
            modifier = Modifier.padding(start = LionSpace.x16, end = LionSpace.x16, top = LionSpace.x4)
        )
    }
    var bringing by rememberSaveable { mutableStateOf(false) }
    if (bringing) AiPlanSheet { bringing = false }
    ConfigureTopBar(
        title = stringResource(R.string.routines_title),
        pinned = tabs,
        actions = listOf(TopBarAction(stringResource(R.string.plans_scan), UiIcons.Scan, scanSharedPlan())),
        menuItems = listOf(
            TopBarMenuItem(stringResource(R.string.plans_new), { navigator.navigate(newPlanScreen(pager.targetPage)) }, UiIcons.Plus),
            TopBarMenuItem(stringResource(R.string.ai_bring), { bringing = true }, UiIcons.Sparkle)
        ) + if (state.makesRoutines) listOf(TopBarMenuItem(stringResource(R.string.recommend_title), { navigator.navigate(Screen.Recommend()) }, UiIcons.Target)) else emptyList()
    )

    Box(Modifier.fillMaxSize()) {
        HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1, flingBehavior = lionPagerFling(pager)) { page ->
            if (state.isLoading) return@HorizontalPager
            when (page) {
                0 -> RoutineList(state, tabs, viewModel)
                1 -> WeeklyList(state, tabs)
                else -> ProgramList(state.plans.programs, tabs, viewModel)
            }
        }
    }
}

@Composable
private fun RoutineList(state: RoutinesUiState, tabs: PinnedHeader, viewModel: RoutinesViewModel) {
    val navigator = LocalNavigator.current
    val toasts = LocalToasts.current
    val saved = stringResource(R.string.ready_saved)
    val (routines, _, _, inUse, next) = state.plans
    val list = rememberLazyListState()
    val opened = rememberOpened(next?.what?.id, list)
    val card: @Composable (RoutineLook, Modifier, Int?) -> Unit = { routine, modifier, day ->
        RoutineCard(
            routine, opened.isOpen(routine.id), { opened.toggle(routine.id) },
            RoutineActions(
                onOpen = { navigator.navigate(Screen.RoutineDetail(routine.id)) }, onStart = { navigator.navigate(Screen.ActiveWorkout(routine.id)) },
                onEdit = { navigator.navigate(Screen.CreateRoutine(routine.id, isEditMode = true)) }, onRepeat = { navigator.navigate(Screen.RepeatWorkout(it)) }
            ), modifier, day
        )
    }
    val openReady: (ReadyRoutine) -> Unit = { navigator.navigate(Screen.ReadyRoutines(it)) }
    var openFolder by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    editing?.let { folder ->
        FolderEditSheet(folder, { viewModel.renameFolder(folder, it); openFolder = it; editing = null }, { viewModel.renameFolder(folder, null); editing = null }) { editing = null }
    }
    val folders = routines.filter { it.look.folder != null }.groupBy({ it.look.folder!! }, { it.look }).toSortedMap(String.CASE_INSENSITIVE_ORDER)
    // Lo que toca hoy se ve siempre, esté donde esté; lo demás de una carpeta, dentro de ella
    val others = routines.filter { it.look.id != next?.what?.id && it.look.folder == null }
    val sections = others.groupBy {
        when {
            it.isInPlan -> R.string.plans_in_plan
            it.look.isFavorite -> R.string.plans_favorites
            it.look.isImported -> R.string.plans_imported
            else -> R.string.plans_mine
        }
    }
    PlanList(
        list, isEmpty = routines.isEmpty(), empty = EmptyPlans.Routines, pinned = tabs, onCreate = { navigator.navigate(newPlanScreen(0)) },
        // Con algo que conviene en la lista, la fila de recomendar sobra
        onRecommend = { navigator.navigate(Screen.Recommend()) }.takeIf { state.makesRoutines && state.suggestion == null },
        more = { if (state.ready.isNotEmpty()) ReadyCarousel(state.ready, openReady, { navigator.navigate(Screen.ReadyRoutines()) }) }
    ) { entrance ->
        if (next != null) {
            item(key = "next") { ListLabel(upNextText(next.daysAhead), entrance(), inUse.programName?.takeIf { inUse.week > 0 } ?: inUse.planName) }
            item(key = next.what.id) { card(next.what, entrance(), next.daysAhead) }
        }
        state.suggestion?.let { suggestion ->
            item(key = "suggest") { ListLabel(stringResource(R.string.suggest_title), entrance().padding(top = LionSpace.x10), stringResource(R.string.suggest_note)) }
            item(key = SUGGESTION) {
                SuggestionCard(
                    suggestion, opened.isOpen(SUGGESTION), { opened.toggle(SUGGESTION) },
                    SuggestionActions(
                        onStart = { viewModel.keepSuggestion { navigator.navigate(Screen.ActiveWorkout(it)) } },
                        onSave = { viewModel.keepSuggestion { toasts.show(saved, LionTone.Success); navigator.navigate(Screen.RoutineDetail(it)) } },
                        onAnother = viewModel::another, onOpen = { navigator.navigate(Screen.Recommend()) }
                    ), entrance()
                )
            }
        }
        if (state.ready.isNotEmpty()) item(key = "ready") { ReadyCarousel(state.ready, openReady, { navigator.navigate(Screen.ReadyRoutines()) }, entrance().padding(top = LionSpace.x4)) }
        if (folders.isNotEmpty()) item(key = "folders") { ListLabel(stringResource(R.string.folder_title), entrance().padding(top = LionSpace.x10), folders.size.toString()) }
        folders.forEach { (folder, inside) ->
            item(key = "folder $folder") { FolderPill(folder, inside, openFolder == folder, { openFolder = folder.takeIf { it != openFolder } }, { editing = folder }, entrance()) }
            if (openFolder == folder) items(inside.filter { it.id != next?.what?.id }.sortedBy { it.name }, key = { it.id }) { card(it, Modifier.padding(start = LionSpace.x20).animateItem(), null) }
        }
        listOf(R.string.plans_in_plan, R.string.plans_favorites, R.string.plans_mine, R.string.plans_imported).forEach { section ->
            val rows = sections[section] ?: return@forEach
            // Con una sola parte no hace falta título
            if (next != null || sections.size > 1 || folders.isNotEmpty()) item(key = section) { ListLabel(stringResource(section), entrance().padding(top = LionSpace.x10), rows.size.toString()) }
            items(rows, key = { it.look.id }) { card(it.look, entrance(), null) }
        }
    }
}

@Composable
private fun WeeklyList(state: RoutinesUiState, tabs: PinnedHeader) {
    val weekly = state.plans.weekly
    val navigator = LocalNavigator.current
    val list = rememberLazyListState()
    val opened = rememberOpened(weekly.find { it.isActive }?.id, list)
    PlanList(list, weekly.isEmpty(), EmptyPlans.Weekly, tabs, { navigator.navigate(newPlanScreen(1)) }) { entrance ->
        items(weekly.sortedByDescending { it.isActive }, key = { it.id }) { plan ->
            WeeklyCard(
                plan, opened.isOpen(plan.id), { opened.toggle(plan.id) },
                WeeklyActions(
                    onOpen = { navigator.navigate(Screen.WeeklyRoutineDetail(plan.id)) }, onStart = { navigator.navigate(Screen.ActiveWorkout(it)) },
                    onEdit = { navigator.navigate(Screen.CreateWeeklyRoutine(plan.id, isEditMode = true)) }, onOpenProgram = { navigator.navigate(Screen.ProgramDetail(it)) }
                ), entrance(), state.short[plan.id]
            )
        }
    }
}

@Composable
private fun ProgramList(programs: List<ProgramItem>, tabs: PinnedHeader, viewModel: RoutinesViewModel) {
    val navigator = LocalNavigator.current
    val list = rememberLazyListState()
    val opened = rememberOpened(programs.find { it.isActive }?.id, list)
    var cycling by rememberSaveable { mutableStateOf(false) }
    if (cycling) CycleSheet({ cycling = false; navigator.navigate(Screen.ProgramDetail(it)) }, { cycling = false })
    PlanList(list, programs.isEmpty(), EmptyPlans.Programs, tabs, { navigator.navigate(newPlanScreen(2)) }, more = { CyclePill { cycling = true } }) { entrance ->
        if (programs.any { it.span != null }) item(key = "calendar") { ProgramsCalendar(programs, { navigator.navigate(Screen.ProgramDetail(it)) }, entrance()) }
        // El que se sigue, los que esperan, los que no se han empezado y, al final, los que ya se acabaron
        items(programs.sortedBy { if (it.isActive) 0 else if (it.pausedWeek != null) 1 else if (it.finishedOn == null) 2 else 3 }, key = { it.id }) { program ->
            ProgramCard(
                program, opened.isOpen(program.id), { opened.toggle(program.id) },
                ProgramActions(
                    onOpen = { navigator.navigate(Screen.ProgramDetail(program.id)) }, onEdit = { navigator.navigate(Screen.CreateProgram(program.id, isEditMode = true)) },
                    onOpenRoutine = { navigator.navigate(Screen.RoutineDetail(it)) }, onPause = { viewModel.pause(program.id) }, onResume = { viewModel.resume(program.id) },
                    onChangeWeek = { navigator.navigate(Screen.ProgramDetail(program.id, ProgramAsk.ChangeWeek)) }, onTimes = { navigator.navigate(Screen.ProgramDetail(program.id, ProgramAsk.Times)) }
                ), entrance()
            )
        }
        item(key = "cycle") { CyclePill(entrance().padding(top = LionSpace.x10)) { cycling = true } }
    }
}

/** El ciclo de fuerza que la app sabe armar. */
@Composable
private fun CyclePill(modifier: Modifier = Modifier, onClick: () -> Unit) = LionPill(modifier, onClick) {
    PillHeader(stringResource(R.string.cycle_title), stringResource(R.string.cycle_subtitle), trailing = { Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Row), LionTheme.colors.TextTertiary) }) {
        IconCircle(UiIcons.Barbell, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = RoutineKind.Legs.color)
    }
}

/** Cuál está abierta en una lista: una a la vez. Hasta que se toca algo, la que más importa. */
private class Opened(private val first: String?, private val chosen: MutableState<String?>, private val hold: (String) -> Unit) {
    private val current: String? get() = chosen.value ?: first
    fun isOpen(id: String): Boolean = current == id
    fun toggle(id: String) {
        hold(id)
        chosen.value = if (isOpen(id)) NONE else id
    }

    private companion object {
        const val NONE = ""
    }
}

@Composable
private fun rememberOpened(first: String?, list: LazyListState): Opened {
    val chosen = rememberSaveable { mutableStateOf<String?>(null) }
    val hold = rememberListHold(list)
    // Al empezar otro plan cambia lo que va primero. La lista se quedaría con lo que se veía, que ahora está abajo, y el nuevo no saldría
    var shown by rememberSaveable { mutableStateOf(first) }
    LaunchedEffect(first) {
        if (first == shown) return@LaunchedEffect
        shown = first
        chosen.value = null
        list.requestScrollToItem(0)
    }
    return remember(first, hold) { Opened(first, chosen, hold) }
}

private enum class EmptyPlans(val icon: ImageVector, val kind: RoutineKind, val title: Int, val message: Int, val action: Int) {
    Routines(UiIcons.Barbell, RoutineKind.Legs, R.string.plans_empty_routines_title, R.string.plans_empty_routines_message, R.string.quick_new_routine),
    Weekly(UiIcons.Calendar, RoutineKind.Pull, R.string.plans_empty_weekly_title, R.string.plans_empty_weekly_message, R.string.quick_new_weekly),
    Programs(UiIcons.Layers, RoutineKind.Full, R.string.plans_empty_programs_title, R.string.plans_empty_programs_message, R.string.quick_new_program)
}

/** Una lista de píldoras, o qué hacer si aún no hay ninguna, con [more] debajo. [content] recibe cómo entra cada una, en cascada. */
@Composable
private fun PlanList(
    list: LazyListState, isEmpty: Boolean, empty: EmptyPlans, pinned: PinnedHeader, onCreate: () -> Unit, onRecommend: (() -> Unit)? = null, more: (@Composable () -> Unit)? = null,
    content: LazyListScope.(entrance: @Composable () -> Modifier) -> Unit
) {
    val padding = barsPadding(BottomBar.IslandAndRow, pinned = pinned)
    if (isEmpty) {
        Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(padding), Arrangement.spacedBy(LionSpace.x24), Alignment.CenterHorizontally) {
            LionEmpty(empty.icon, stringResource(empty.title), stringResource(empty.message), hero = true, color = empty.kind.color) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    LionButton(stringResource(empty.action), onCreate, Modifier.fillMaxWidth(), icon = UiIcons.Plus)
                    if (onRecommend != null) LionButton(stringResource(R.string.recommend_make), onRecommend, Modifier.fillMaxWidth(), style = LionButtonStyle.Secondary, icon = UiIcons.Sparkle)
                }
            }
            more?.invoke()
        }
        return
    }
    val cascade = rememberStagger()
    LazyColumn(Modifier.fillMaxSize(), list, contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        content { Modifier.staggerIn(cascade) }
        if (onRecommend != null) item(key = "recommend") { RecommendRow(Modifier.staggerIn(cascade).padding(top = LionSpace.x10), onRecommend) }
    }
}

/** Lee el QR de algo compartido; lo que se encuentre se muestra antes de guardarlo. */
@Composable
internal fun scanSharedPlan(): () -> Unit {
    val context = LocalContext.current
    val mainViewModel = hiltViewModel<MainViewModel>(context as ComponentActivity)
    val toasts = LocalToasts.current
    val notOurs = stringResource(R.string.plans_scan_invalid)
    val failed = stringResource(R.string.plans_scan_failed)
    return {
        GmsBarcodeScanning.getClient(context).startScan()
            .addOnSuccessListener { code ->
                val link = code.rawValue.orEmpty()
                if (link.startsWith(SHARE_LINK)) mainViewModel.handleShareDeepLink(link.removePrefix(SHARE_LINK))
                else toasts.show(notOurs, LionTone.Warning)
            }
            .addOnFailureListener { toasts.show(failed, LionTone.Warning) }
    }
}
