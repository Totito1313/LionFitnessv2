package com.schwarckstudio.lionfitness.ui.screens.journal

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.dao.GymVisitDao
import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.DOOR_LINK
import com.schwarckstudio.lionfitness.domain.logic.around
import com.schwarckstudio.lionfitness.domain.logic.corrected
import com.schwarckstudio.lionfitness.domain.logic.minutes
import com.schwarckstudio.lionfitness.domain.logic.openAt
import com.schwarckstudio.lionfitness.domain.logic.throughTheDoor
import com.schwarckstudio.lionfitness.domain.logic.trainedShare
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTimeWheel
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class GymVisitsViewModel @Inject constructor(private val dao: GymVisitDao, private val settings: SettingsRepository) : ViewModel() {
    /** Null mientras se leen. */
    val visits: StateFlow<List<GymVisitEntity>?> = dao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun throughTheDoor() {
        viewModelScope.launch { dao.save(visits.value.orEmpty().throughTheDoor(System.currentTimeMillis())) }
    }

    fun correct(old: GymVisitEntity, new: GymVisitEntity) {
        viewModelScope.launch { dao.replace(old, new) }
    }

    fun delete(visit: GymVisitEntity) {
        viewModelScope.launch { dao.delete(visit.arrivedAt) }
    }

    fun linkDoor(tag: String) {
        viewModelScope.launch { settings.linkSticker(tag, DOOR_LINK) }
    }
}

/** Llegar y salir del gimnasio, con un toque. */
@Composable
internal fun DoorPill(viewModel: GymVisitsViewModel = hiltViewModel()) {
    val visits = viewModel.visits.collectAsStateWithLifecycle().value ?: return
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(visits) {
        while (true) {
            now = System.currentTimeMillis()
            delay(EACH_MINUTE)
        }
    }
    val inside = visits.openAt(now)
    LionPill {
        PillHeader(
            stringResource(if (inside != null) R.string.visit_inside else R.string.visit_title),
            if (inside != null) stringResource(R.string.visit_since, clockTime(inside.arrivedAt), durationText((now - inside.arrivedAt) / 1000)) else stringResource(R.string.visit_note),
            trailing = {
                LionButton(stringResource(if (inside != null) R.string.visit_leave else R.string.visit_arrive), viewModel::throughTheDoor, style = if (inside != null) LionButtonStyle.Primary else LionButtonStyle.Secondary, size = LionButtonSize.Small)
            }
        ) { IconCircle(UiIcons.ClockFilled, color = LionTheme.colors.TealText) }
    }
}

private const val EACH_MINUTE = 60_000L

/** En un entreno guardado: cuánto se estuvo en el gimnasio y cuánto de eso fue entrenar. Tocarla corrige las horas. */
@Composable
fun VisitCard(start: Long, end: Long, trainedSeconds: Long, viewModel: GymVisitsViewModel = hiltViewModel()) {
    val visit = viewModel.visits.collectAsStateWithLifecycle().value?.around(start, end) ?: return
    var correcting by rememberSaveable { mutableStateOf(false) }
    if (correcting) VisitSheet(visit, { viewModel.correct(visit, it) }, { viewModel.delete(visit) }) { correcting = false }
    val left = visit.leftAt
    val share = visit.trainedShare(trainedSeconds)
    LionPill(onClick = { correcting = true }) {
        PillHeader(
            stringResource(R.string.visit_title), if (left == null) stringResource(R.string.visit_no_exit, clockTime(visit.arrivedAt)) else stringResource(R.string.visit_hours, clockTime(visit.arrivedAt), clockTime(left)),
            visit.minutes?.let { durationText(it * 60L) }, share?.let { stringResource(R.string.visit_share, it) }
        ) { IconCircle(UiIcons.ClockFilled, color = LionTheme.colors.TealText) }
    }
}

/** La hora, como la enseña el teléfono. */
@Composable
internal fun clockTime(millis: Long): String = DateFormat.getTimeFormat(LocalContext.current).format(Date(millis))

@Composable
private fun VisitSheet(visit: GymVisitEntity, onSave: (GymVisitEntity) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val zone = ZoneId.systemDefault()
    fun timeOf(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone).toLocalTime()
    var tab by rememberSaveable { mutableIntStateOf(if (visit.leftAt == null) 1 else 0) }
    var arrived by remember(visit) { mutableStateOf(timeOf(visit.arrivedAt)) }
    var left by remember(visit) { mutableStateOf(visit.leftAt?.let(::timeOf)) }
    val day = visit.arrivedAt.toLocalDate()
    fun LocalTime.onDay() = day.atTime(this).atZone(zone).toInstant().toEpochMilli()
    // Sin tocar la rueda se queda como estaba, con sus segundos
    val new = visit.corrected(if (arrived == timeOf(visit.arrivedAt)) visit.arrivedAt else arrived.onDay(), left?.let { if (visit.leftAt != null && it == timeOf(visit.leftAt)) visit.leftAt else it.onDay() })
    LionSheet(onDismiss, title = stringResource(R.string.visit_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            LionTabs(listOf(stringResource(R.string.visit_in), stringResource(R.string.visit_out)), tab, { tab = it })
            if (tab == 0) LionTimeWheel(arrived, { arrived = it }) else LionTimeWheel(left ?: arrived.plusHours(1), { left = it })
            Text(
                new?.minutes?.let { stringResource(R.string.visit_total, durationText(it * 60L)) } ?: stringResource(if (new == null) R.string.visit_wrong else R.string.visit_no_exit_yet),
                Modifier.padding(horizontal = LionSpace.x4), if (new == null) LionTheme.colors.WarningText else LionTheme.colors.TextSecondary, style = LionType.secondary
            )
            LionButton(stringResource(R.string.common_save), { new?.let(onSave); onDismiss() }, Modifier.fillMaxWidth(), enabled = new != null)
            LionButton(stringResource(R.string.common_delete), { onDelete(); onDismiss() }, Modifier.fillMaxWidth(), LionButtonStyle.Ghost)
        }
    }
}
