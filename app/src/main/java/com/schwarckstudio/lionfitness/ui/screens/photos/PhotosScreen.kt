package com.schwarckstudio.lionfitness.ui.screens.photos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ProgressPhotoEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.PhotoGroup
import com.schwarckstudio.lionfitness.domain.logic.changeBetween
import com.schwarckstudio.lionfitness.domain.logic.measuredBy
import com.schwarckstudio.lionfitness.domain.logic.weightOn
import com.schwarckstudio.lionfitness.ui.components.kit.EmptyPage
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionConfirmSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarAction
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.photos.PhotoCurtain
import com.schwarckstudio.lionfitness.ui.components.photos.PhotoRatio
import com.schwarckstudio.lionfitness.ui.components.photos.ProgressPhoto
import com.schwarckstudio.lionfitness.ui.components.photos.dayText
import com.schwarckstudio.lionfitness.ui.components.photos.name
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.screens.body.label
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.shown
import com.schwarckstudio.lionfitness.util.shownUnit
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.weighed
import java.io.File
import java.time.LocalDate

private const val Columns = 3

/** Las fotos de progreso: dos frente a frente, lo que cambió entre ellas y todas las demás. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotosScreen(muscle: Muscle?, viewModel: PhotosViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var adding by rememberSaveable { mutableStateOf(false) }
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var beforeId by rememberSaveable { mutableStateOf<String?>(null) }
    var afterId by rememberSaveable { mutableStateOf<String?>(null) }
    ConfigureTopBar(
        stringResource(R.string.photos_title), subtitle = stringResource(R.string.photos_private), onBackClick = { navigator.back() },
        actions = listOf(TopBarAction(stringResource(R.string.photos_add), UiIcons.Plus) { adding = true })
    )
    if (state.isLoading) return
    fun key(group: PhotoGroup) = "${group.pose}:${group.muscle}"
    val group = state.groups.find { key(it) == picked } ?: state.groups.find { muscle != null && it.muscle == muscle } ?: state.groups.firstOrNull()
    if (adding) AddPhotoSheet(muscle ?: group?.muscle, group?.pose, viewModel) { adding = false }
    if (group == null) {
        EmptyPage(UiIcons.Camera, stringResource(R.string.photos_empty_title), stringResource(R.string.photos_empty_message), color = LionTheme.colors.RoutineCore) {
            LionButton(stringResource(R.string.photos_add), { adding = true }, Modifier.fillMaxWidth(), icon = UiIcons.Plus)
        }
        return
    }
    val photos = group.photos
    // Las elegidas mandan mientras sigan ahí y en su orden; si no, la primera y la última
    val before = photos.find { it.id == beforeId } ?: photos.first()
    val after = photos.find { it.id == afterId && it.day > before.day } ?: photos.last()
    photos.find { it.id == opened }?.let { photo ->
        PhotoSheet(
            photo, viewModel.fileOf(photo), state.series[BodyMetric.WEIGHT].orEmpty().weightOn(LocalDate.ofEpochDay(photo.day)).takeIf { photos.isNotEmpty() },
            onBefore = if (photo.day < photos.last().day) ({ beforeId = photo.id; if (after.day <= photo.day) afterId = null; opened = null }) else null,
            onAfter = if (photo.day > photos.first().day) ({ afterId = photo.id; if (before.day >= photo.day) beforeId = null; opened = null }) else null,
            onRemove = { opened = null; viewModel.remove(photo) }, onDismiss = { opened = null }
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        if (state.groups.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            state.groups.forEach { one -> LionChip(one.name(), one == group, { picked = key(one); beforeId = null; afterId = null }) }
        }
        if (before.day == after.day) {
            ProgressPhoto(before, viewModel.fileOf(before), Modifier.fillMaxWidth().aspectRatio(PhotoRatio))
            Text(stringResource(R.string.photos_one), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        } else Comparison(before, after, viewModel::fileOf, state)
        SectionTitle(stringResource(R.string.photos_all), Modifier.padding(top = LionSpace.x8))
        photos.asReversed().chunked(Columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                row.forEach { photo ->
                    val role = if (before.day == after.day) null else if (photo == before) stringResource(R.string.photos_before) else if (photo == after) stringResource(R.string.photos_after) else null
                    ProgressPhoto(photo, viewModel.fileOf(photo), Modifier.weight(1f).aspectRatio(PhotoRatio).pressable({ opened = photo.id }), label = role ?: photo.dayText())
                }
                repeat(Columns - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Comparison(before: ProgressPhotoEntity, after: ProgressPhotoEntity, fileOf: (ProgressPhotoEntity) -> File, state: PhotosUiState) {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    LionTabs(listOf(stringResource(R.string.photos_slide), stringResource(R.string.photos_together)), mode, { mode = it })
    if (mode == 0) PhotoCurtain(before, after, fileOf) else Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        listOf(before, after).forEach { ProgressPhoto(it, fileOf(it), Modifier.weight(1f).aspectRatio(PhotoRatio)) }
    }
    val days = (after.day - before.day).toInt()
    val metrics = listOfNotNull(BodyMetric.WEIGHT, BodyMetric.FAT, BodyMetric.WAIST, after.muscle?.measuredBy).distinct()
    val changes = state.series.changeBetween(before.day, after.day, metrics)
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Text(pluralStringResource(R.plurals.photos_days, days, days), style = LionType.title, color = LionTheme.colors.TextPrimary)
        if (changes.isEmpty()) Text(stringResource(R.string.photos_no_measures), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        changes.forEach { change ->
            Row(Modifier.fillMaxWidth()) {
                Text(change.metric.label(), Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextSecondary)
                Text(
                    stringResource(R.string.photos_change, change.metric.shown(change.before).localText(1), change.metric.shown(change.after).localText(1), change.metric.shownUnit, change.metric.shown(change.delta).signedText()), style = LionType.number, color = LionTheme.colors.TextPrimary
                )
            }
        }
    }
}

/** Una foto en grande: ponerla en la comparación o borrarla. */
@Composable
private fun PhotoSheet(
    photo: ProgressPhotoEntity, file: File, weight: Double?, onBefore: (() -> Unit)?, onAfter: (() -> Unit)?, onRemove: () -> Unit, onDismiss: () -> Unit
) {
    var removing by rememberSaveable { mutableStateOf(false) }
    if (removing) return LionConfirmSheet(
        stringResource(R.string.photos_remove_title), stringResource(R.string.photos_remove_message), stringResource(R.string.common_delete), onRemove, { removing = false }, icon = UiIcons.Trash, destructive = true
    )
    LionSheet(onDismiss, title = photo.dayText(), subtitle = listOfNotNull(photo.muscle?.label, photo.pose.label, weight?.let { it.weighed(1) }).joinToString(" · "), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            ProgressPhoto(photo, file, Modifier.fillMaxWidth().aspectRatio(PhotoRatio), label = null)
            photo.note?.let { Text(it, style = LionType.body, color = LionTheme.colors.TextPrimary) }
        }
        Row(Modifier.padding(top = LionSpace.x14), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            if (onBefore != null) LionButton(stringResource(R.string.photos_as_before), onBefore, Modifier.weight(1f), LionButtonStyle.Secondary)
            if (onAfter != null) LionButton(stringResource(R.string.photos_as_after), onAfter, Modifier.weight(1f), LionButtonStyle.Secondary)
        }
        LionButton(stringResource(R.string.photos_remove), { removing = true }, Modifier.fillMaxWidth().padding(top = LionSpace.x8), LionButtonStyle.Danger, icon = UiIcons.Trash)
    }
}
