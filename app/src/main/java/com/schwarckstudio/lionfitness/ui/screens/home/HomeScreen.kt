package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.MotionSession
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.rememberStagger
import com.schwarckstudio.lionfitness.ui.components.kit.staggerIn
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.routines.creation.PlanIcon
import com.schwarckstudio.lionfitness.ui.components.workouts.ActivityCalendar
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.routines.RoutineItem
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekCard
import com.schwarckstudio.lionfitness.ui.screens.workouts.WorkoutRow
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate

/** Lo primero que se ve: qué toca hoy, cómo va la semana y con qué empezar. */
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val today = remember { LocalDate.now() }
    ConfigureTopBar(
        title = state.userName?.let { stringResource(R.string.home_hello, it) } ?: stringResource(R.string.nav_home),
        subtitle = today.text("EEEEdMMMM", appLocale).replaceFirstChar { it.uppercase() }
    )
    if (state.isLoading) return

    // Las tarjetas suben una tras otra solo al abrir la app: volver a Inicio no hace esperar
    val entrance = rememberStagger(active = remember { MotionSession.firstTime("home") }, stepMillis = 70)
    @Composable fun Modifier.enters() = staggerIn(entrance, offsetY = 20.dp)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = barsPadding(BottomBar.Island),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "today") {
            Box(Modifier.enters()) {
                TodayCard(
                    plan = state.plan,
                    hasRoutines = state.routines.isNotEmpty(),
                    onStart = { navigator.navigate(Screen.ActiveWorkout(it)) },
                    onFreeWorkout = { navigator.navigate(Screen.ActiveTraining) },
                    onOpenRoutines = { navigator.replace(Screen.Routines) },
                    onCreateRoutine = { navigator.navigate(Screen.CreateRoutine()) }
                )
            }
        }
        state.week?.let { week ->
            item(key = "week") {
                WeekCard(week, Modifier.enters(), onClick = { navigator.replace(Screen.Workouts) }, planned = state.plan?.days?.map { it != null })
            }
        }
        if (state.routines.isNotEmpty()) {
            item(key = "routines_title") {
                SectionTitle(stringResource(R.string.home_your_routines), Modifier.enters().padding(top = 10.dp)) {
                    SeeAll { navigator.replace(Screen.Routines) }
                }
            }
            item(key = "routines") {
                LazyRow(Modifier.enters().bleed(16), contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.routines, key = { it.id }) { routine ->
                        RoutineTile(
                            routine,
                            onClick = { navigator.navigate(Screen.RoutineDetail(routine.id)) },
                            onStart = { navigator.navigate(Screen.ActiveWorkout(routine.id)) }
                        )
                    }
                }
            }
        }
        if (state.recent.isNotEmpty()) {
            item(key = "recent_title") {
                SectionTitle(stringResource(R.string.home_recent), Modifier.enters().padding(top = 10.dp)) { SeeAll { navigator.replace(Screen.Workouts) } }
            }
            items(state.recent, key = { it.id }) { workout ->
                WorkoutRow(
                    workout,
                    onClick = { navigator.navigate(Screen.WorkoutDetail(workout.id)) },
                    onRepeat = { navigator.navigate(Screen.RepeatWorkout(workout.id)) },
                    modifier = Modifier.enters()
                )
            }
            item(key = "activity_title") {
                SectionTitle(stringResource(R.string.home_activity), Modifier.padding(top = 10.dp)) {
                    if (state.streakWeeks > 1) {
                        LionTag(
                            pluralStringResource(R.plurals.home_streak, state.streakWeeks, state.streakWeeks),
                            color = LionTheme.colors.PositiveText, icon = UiIcons.Flame
                        )
                    }
                }
            }
            item(key = "activity") { ActivityCalendar(state.setsByDay, today) }
        }
    }
}

@Composable
private fun SeeAll(onClick: () -> Unit) =
    LionButton(stringResource(R.string.home_see_all), onClick, style = LionButtonStyle.Link, size = LionButtonSize.Small)

/** Una rutina para empezarla sin salir de Inicio. */
@Composable
private fun RoutineTile(routine: RoutineItem, onClick: () -> Unit, onStart: () -> Unit) {
    LionCard(Modifier.width(164.dp), contentPadding = PaddingValues(16.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.CenterStart) { PlanIcon(routine.iconKey, UiIcons.Barbell) }
            Spacer(Modifier.weight(1f))
            if (routine.exercises > 0) {
                LionIconButton(
                    UiIcons.Play, stringResource(R.string.detail_start_today, routine.name), onStart,
                    size = 40.dp, background = LionTheme.colors.Primary, tint = LionTheme.colors.OnPrimary
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            routine.name, style = LionType.title, color = LionTheme.colors.TextPrimary, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        Text(
            listOfNotNull(
                pluralStringResource(R.plurals.detail_exercises, routine.exercises, routine.exercises),
                routine.minutes.takeIf { it > 0 }?.let { "$it min" }
            ).joinToString(" · "),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Una fila que se desplaza de lado llega hasta los bordes de la pantalla, aunque la lista tenga margen. */
private fun Modifier.bleed(margin: Int): Modifier = layout { measurable, constraints ->
    val extra = margin.dp.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + extra * 2, maxWidth = constraints.maxWidth + extra * 2))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra, 0) }
}
