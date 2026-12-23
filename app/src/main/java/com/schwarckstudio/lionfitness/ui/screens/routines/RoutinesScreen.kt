package com.schwarckstudio.lionfitness.ui.screens.routines

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import com.schwarckstudio.lionfitness.ui.components.coach.RecommendRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.PinnedHeader
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPinnedHeader
import com.schwarckstudio.lionfitness.ui.components.routines.ProgramCard
import com.schwarckstudio.lionfitness.ui.components.routines.RoutineCard
import com.schwarckstudio.lionfitness.ui.components.routines.WeeklyCard
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.navigation.newPlanScreen
import com.schwarckstudio.lionfitness.ui.screens.share.AiPlanSheet
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate
import kotlinx.coroutines.flow.drop

private const val SHARE_LINK = "lionfitness://share/"

/** Las rutinas, los planes semanales y los programas de la persona. */
@Composable
fun RoutinesScreen(selectedTab: Int, onTabSelected: (Int) -> Unit, viewModel: RoutinesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val today = remember { LocalDate.now().dayOfWeek.value - 1 }
    val pager = rememberPagerState(initialPage = selectedTab) { 3 }
    LaunchedEffect(selectedTab) { if (pager.currentPage != selectedTab) pager.animateScrollToPage(selectedTab) }
    LaunchedEffect(pager) { snapshotFlow { pager.settledPage }.drop(1).collect(onTabSelected) }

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
        actions = listOf(TopBarAction(stringResource(R.string.plans_scan), SamsungIcons.Scan, scanSharedPlan())),
        menuItems = listOf(
            TopBarMenuItem(stringResource(R.string.plans_new), { navigator.navigate(newPlanScreen(pager.targetPage)) }, UiIcons.Plus),
            TopBarMenuItem(stringResource(R.string.ai_bring), { bringing = true }, UiIcons.Sparkle)
        ) + if (state.makesRoutines) listOf(TopBarMenuItem(stringResource(R.string.recommend_title), { navigator.navigate(Screen.Recommend()) }, UiIcons.Target)) else emptyList()
    )

    Box(Modifier.fillMaxSize()) {
        HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1) { page ->
            if (state.isLoading) return@HorizontalPager
            when (page) {
                0 -> PlanList(state.routines, EmptyPlans.Routines, tabs, { navigator.navigate(newPlanScreen(0)) }, onRecommend = { navigator.navigate(Screen.Recommend()) }.takeIf { state.makesRoutines }) { routine, entrance ->
                    RoutineCard(
                        routine,
                        onClick = { navigator.navigate(Screen.RoutineDetail(routine.id)) },
                        onStart = { navigator.navigate(Screen.ActiveWorkout(routine.id)) },
                        modifier = entrance
                    )
                }
                1 -> PlanList(state.weekly, EmptyPlans.Weekly, tabs, { navigator.navigate(newPlanScreen(1)) }) { weekly, entrance ->
                    WeeklyCard(weekly, today, onClick = { navigator.navigate(Screen.WeeklyRoutineDetail(weekly.id)) }, modifier = entrance)
                }
                else -> PlanList(state.programs, EmptyPlans.Programs, tabs, { navigator.navigate(newPlanScreen(2)) }) { program, entrance ->
                    ProgramCard(program, onClick = { navigator.navigate(Screen.ProgramDetail(program.id)) }, modifier = entrance)
                }
            }
        }
    }
}

private enum class EmptyPlans(val icon: ImageVector, val title: Int, val message: Int, val action: Int) {
    Routines(UiIcons.Barbell, R.string.plans_empty_routines_title, R.string.plans_empty_routines_message, R.string.quick_new_routine),
    Weekly(UiIcons.Calendar, R.string.plans_empty_weekly_title, R.string.plans_empty_weekly_message, R.string.quick_new_weekly),
    Programs(UiIcons.Layers, R.string.plans_empty_programs_title, R.string.plans_empty_programs_message, R.string.quick_new_program)
}

/** Una lista por secciones: en uso, favoritos, propios e importados. Con una sola sección no hacen falta títulos. */
@Composable
private fun <T : PlanItem> PlanList(plans: List<T>, empty: EmptyPlans, pinned: PinnedHeader, onCreate: () -> Unit, onRecommend: (() -> Unit)? = null, card: @Composable (T, Modifier) -> Unit) {
    val padding = barsPadding(BottomBar.IslandAndRow, pinned = pinned)
    if (plans.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            LionEmpty(empty.icon, stringResource(empty.title), stringResource(empty.message), hero = true) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                    LionButton(stringResource(empty.action), onCreate, icon = UiIcons.Plus)
                    if (onRecommend != null) LionButton(stringResource(R.string.recommend_make), onRecommend, style = LionButtonStyle.Secondary, icon = UiIcons.Sparkle)
                }
            }
        }
        return
    }
    val sections = plans.groupBy {
        when {
            it.isActive -> R.string.plans_in_use
            it.isFavorite -> R.string.plans_favorites
            it.isImported -> R.string.plans_imported
            else -> R.string.plans_mine
        }
    }
    val order = listOf(R.string.plans_in_use, R.string.plans_favorites, R.string.plans_mine, R.string.plans_imported)
    val cascade = rememberStagger()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        if (onRecommend != null) item(key = "recommend") { RecommendRow(Modifier.staggerIn(cascade), onRecommend) }
        order.forEach { section ->
            val items = sections[section] ?: return@forEach
            if (sections.size > 1) item(key = section) { SectionTitle(stringResource(section), Modifier.staggerIn(cascade).padding(top = LionSpace.x6)) }
            items(items, key = { it.id }) { card(it, Modifier.staggerIn(cascade)) }
        }
    }
}

/** Lee el QR de algo compartido; lo que se encuentre se muestra antes de guardarlo. */
@Composable
private fun scanSharedPlan(): () -> Unit {
    val context = LocalContext.current
    val mainViewModel = hiltViewModel<MainViewModel>(context as ComponentActivity)
    val notOurs = stringResource(R.string.plans_scan_invalid)
    val failed = stringResource(R.string.plans_scan_failed)
    return {
        GmsBarcodeScanning.getClient(context).startScan()
            .addOnSuccessListener { code ->
                val link = code.rawValue.orEmpty()
                if (link.startsWith(SHARE_LINK)) mainViewModel.handleShareDeepLink(link.removePrefix(SHARE_LINK))
                else Toast.makeText(context, notOurs, Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { Toast.makeText(context, failed, Toast.LENGTH_LONG).show() }
    }
}
