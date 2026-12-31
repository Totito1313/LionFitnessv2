package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.domain.logic.ShareTopic
import com.schwarckstudio.lionfitness.domain.logic.zonesOf
import com.schwarckstudio.lionfitness.domain.model.toLook
import com.schwarckstudio.lionfitness.domain.usecase.previousOf
import com.schwarckstudio.lionfitness.ui.components.exercises.BothSides
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.tint
import com.schwarckstudio.lionfitness.ui.components.journal.WorkoutFeeling
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarMenuItem
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.routines.detail.BottomAction
import com.schwarckstudio.lionfitness.ui.components.routines.detail.MuscleFocusCard
import com.schwarckstudio.lionfitness.ui.components.watch.ZoneBars
import com.schwarckstudio.lionfitness.ui.components.workouts.HeavyCard
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportExercisePill
import com.schwarckstudio.lionfitness.ui.components.workouts.ReportHero
import com.schwarckstudio.lionfitness.ui.components.workouts.WorkoutsTable
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.screens.community.TellSheet
import com.schwarckstudio.lionfitness.ui.screens.journal.VisitCard
import com.schwarckstudio.lionfitness.ui.screens.photos.AddPhotoSheet
import com.schwarckstudio.lionfitness.ui.screens.photos.PhotosViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.watch.PulseZone
import java.io.File

/** Un entreno guardado: cuánto se movió y qué se trabajó, y cada ejercicio con sus series junto a las de la vez anterior. */
@Composable
fun WorkoutDetailsScreen(workoutId: String, viewModel: WorkoutsViewModel = hiltViewModel(), photos: PhotosViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    val report = state.reports.find { it.id == workoutId }
    val previous = remember(state.reports, workoutId) { report?.let(state.reports::previousOf) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var addingPhoto by rememberSaveable { mutableStateOf(false) }
    var telling by rememberSaveable { mutableStateOf(false) }
    if (telling) TellSheet(workoutId = workoutId) { telling = false }
    val copy = { navigator.navigate(Screen.CreateRoutine(preloadedExerciseIds = report?.exercises.orEmpty().map { it.exerciseId })) }
    val edit = { navigator.navigate(Screen.EditWorkout(workoutId)) }

    ConfigureTopBar(
        title = report?.name ?: stringResource(R.string.report_title), onBackClick = { navigator.back() },
        actions = if (report == null) emptyList() else listOf(
            TopBarAction(stringResource(R.string.log_photo), UiIcons.Camera) { addingPhoto = true }, TopBarAction(stringResource(R.string.common_share), UiIcons.Share) { navigator.navigate(Screen.Share(ShareTopic.Workout, workoutId)) }
        ),
        menuItems = if (report == null) emptyList() else listOf(
            TopBarMenuItem(stringResource(R.string.feed_tell), { telling = true }, UiIcons.Community), TopBarMenuItem(stringResource(R.string.log_edit), edit, UiIcons.Edit), TopBarMenuItem(stringResource(R.string.log_copy), copy, UiIcons.Copy),
            TopBarMenuItem(stringResource(R.string.common_delete), { confirmDelete = true }, UiIcons.Trash, LionTheme.colors.NegativeText)
        )
    )
    if (confirmDelete) LionConfirmSheet(
        title = stringResource(R.string.report_delete_title), message = stringResource(R.string.report_delete_message), confirmText = stringResource(R.string.common_delete),
        onConfirm = {
            confirmDelete = false
            viewModel.delete(workoutId)
            navigator.back()
        },
        onDismissRequest = { confirmDelete = false }, icon = UiIcons.Trash, destructive = true
    )

    Box(Modifier.fillMaxSize()) {
        if (report == null) {
            if (!state.isLoading) LionEmpty(UiIcons.Search, stringResource(R.string.detail_missing_title), stringResource(R.string.report_missing_message), Modifier.align(Alignment.Center), hero = true)
            return@Box
        }
        val day = report.startTime.toLocalDate()
        if (addingPhoto) AddPhotoSheet(null, null, photos, onDay = day) { addingPhoto = false }
        val color = remember(report) { report.toLook() }.color
        LazyColumn(Modifier.fillMaxSize(), contentPadding = barsPadding(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            item { ReportHero(report, previous) }
            state.photos[day]?.let { taken -> item { Shots(taken, viewModel::fileOf) { navigator.navigate(Screen.Photos()) } } }
            itemsIndexed(report.exercises, key = { _, it -> it.exerciseId }) { index, exercise ->
                ReportExercisePill(exercise, previous?.exercises?.find { it.exerciseId == exercise.exerciseId }, previous?.startTime?.toLocalDate(), color, opensFirst = index < OpenAtFirst) { navigator.navigate(Screen.ExerciseDetail(exercise.exerciseId)) }
            }
            item { VisitCard(report.startTime, report.session.endTime ?: report.startTime, report.seconds) }
            if (report.session.avgHeartRate > 0) item { PulseCard(report.session.avgHeartRate, report.session.maxHeartRate, zonesOf(report.session.pulseZones)) }
            item { WorkoutFeeling(report.id) }
            if (report.volumeKg > 0) item { HeavyCard(report.volumeKg) }
            if (!report.session.note.isNullOrBlank()) item { LionCard(Modifier.fillMaxWidth()) { Text(report.session.note, style = LionType.body, color = LionTheme.colors.TextPrimary) } }
            item { MuscleFocusCard(report.muscles.entries.associate { it.key.label to it.value.toFloat() }, work = report.muscleWork) }
            item { Box(Modifier.padding(bottom = LionSpace.action - LionSpace.x28)) }
        }
        BottomAction(Modifier.align(Alignment.BottomCenter)) {
            LionSplitButton(stringResource(R.string.log_repeat), { navigator.navigate(Screen.RepeatWorkout(workoutId)) }, stringResource(R.string.content_desc_more), Modifier.fillMaxWidth(), UiIcons.Repeat, fill = true) { close ->
                LionDropdownMenuItem(stringResource(R.string.log_copy), { close(); copy() }, icon = UiIcons.Copy)
                previous?.let { LionDropdownMenuItem(stringResource(R.string.log_compare_last), { close(); navigator.navigate(Screen.CompareWorkouts(workoutId, it.id)) }, icon = UiIcons.Turn) }
                LionDropdownMenuItem(stringResource(R.string.log_edit), { close(); edit() }, icon = UiIcons.Edit)
            }
        }
    }
}

/** Los que se enseñan abiertos: con todos, un entreno de ocho no se acabaría nunca. */
private const val OpenAtFirst = 2

/** El pulso que midió el reloj mientras se entrenaba. */
@Composable
private fun PulseCard(average: Int, highest: Int, zones: Map<PulseZone, Long>) {
    val header: @Composable RowScope.() -> Unit = {
        PillHeader(stringResource(R.string.pulse_title), stringResource(R.string.pulse_highest, highest), stringResource(R.string.pulse_beats, average)) { IconCircle(UiIcons.HeartFilled, color = LionTheme.colors.NegativeText) }
    }
    if (zones.values.none { it > 0 }) return LionPill(header = header)
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x12)) {
        Row(Modifier.fillMaxWidth().padding(end = LionSpace.x6), verticalAlignment = Alignment.CenterVertically, content = header)
        ZoneBars(zones, Modifier.padding(horizontal = LionSpace.x6).padding(top = LionSpace.x14, bottom = LionSpace.x6))
    }
}

/** Las fotos de ese día. */
@Composable
private fun Shots(photos: List<ProgressPhotoEntity>, fileOf: (ProgressPhotoEntity) -> File, onOpen: () -> Unit) {
    val scroll = rememberLazyListState()
    val label = stringResource(R.string.photos_title)
    val side = LionTheme.tokens.topBar.side.dp
    LazyRow(Modifier.bleed(side).fadingEdges(scroll, vertical = false), scroll, PaddingValues(horizontal = side), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        items(photos, key = { it.id }) { photo -> AsyncImage(fileOf(photo), label, Modifier.pressable(onOpen).height(ShotHeight).aspectRatio(0.75f).clip(LionShapes.Tile).background(LionTheme.colors.Cell), contentScale = ContentScale.Crop) }
    }
}

private val ShotHeight = 150.dp

/** Dos entrenos frente a frente: su cuerpo, sus kilos y lo que comparten. */
@Composable
fun CompareWorkoutsScreen(first: String, second: String, viewModel: WorkoutsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(R.string.log_compare), onBackClick = { navigator.back() })
    val pair = state.reports.filter { it.id == first || it.id == second }.sortedBy { it.startTime }
    if (pair.size < 2) return
    val (before, now) = pair
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding()), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            pair.forEach { report ->
                val look = remember(report) { report.toLook() }
                LionCard(Modifier.weight(1f), onClick = { navigator.navigate(Screen.WorkoutDetail(report.id)) }) {
                    Text(report.startTime.toLocalDate().text("dMMM", appLocale).replace(".", ""), style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextSecondary)
                    Text(report.volumeKg.localWeight(0), style = LionType.display, color = LionTheme.colors.TextPrimary, maxLines = 1)
                    Text(report.name, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    BothSides(look.shape, look.tint, Modifier.padding(top = LionSpace.x12).height(ShotHeight).align(Alignment.CenterHorizontally))
                }
            }
        }
        WorkoutsTable(now, before)
    }
}
