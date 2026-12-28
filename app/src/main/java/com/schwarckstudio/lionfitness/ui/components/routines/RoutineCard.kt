package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.colors
import com.schwarckstudio.lionfitness.ui.components.navigation.TravelKey
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsButton
import com.schwarckstudio.lionfitness.ui.components.navigation.travelsPart
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale

/** Cuántos ejercicios se enseñan sin entrar en la rutina. */
private const val SHOWN = 5

/** Lo que se puede hacer con una rutina desde una lista. */
class RoutineActions(val onOpen: () -> Unit, val onStart: () -> Unit, val onEdit: () -> Unit, val onRepeat: ((sessionId: String) -> Unit)?)

/** Una rutina en una lista: plegada, de qué va y cómo fue la última vez; abierta, su franja, lo que lleva y empezarla. [day] es cuándo toca, si toca. */
@Composable
fun RoutineCard(routine: RoutineLook, open: Boolean, onToggle: () -> Unit, actions: RoutineActions, modifier: Modifier = Modifier, day: Int? = null) {
    val count = pluralStringResource(R.plurals.detail_exercises, routine.exercises.size, routine.exercises.size)
    val note = routine.last?.note()
    val subtitle = listOfNotNull(if (day != null) daysAheadText(day) else count, routine.minutes.takeIf { it > 0 }?.let { "$it min" }).joinToString(" · ")
    LionPill(
        open, onToggle, modifier,
        cover = { RoutineStrip(routine, subtitle, big = day != null, tag = routine.last?.let { listOfNotNull(it.valueText(), note?.first).joinToString(" · ") }, travels = true) },
        header = {
            PillHeader(
                title = routine.name, subtitle = subtitle, value = routine.last?.valueText(), note = note?.first, noteColor = note?.second ?: Color.Unspecified,
                trailing = if (!routine.isFavorite) null else ({
                    Icon(UiIcons.HeartFilled, stringResource(R.string.plans_favorite), tint = LionTheme.colors.AccentRed, modifier = Modifier.padding(start = LionSpace.x10).size(LionIcon.Small))
                })
            ) { RoutineMedal(routine) }
        }
    ) {
        ExerciseLines(routine, travels = true)
        Spacer(Modifier.height(LionSpace.x12))
        PlanButtons(
            main = {
                LionSplitButton(
                    startText(routine.id, stringResource(if (day != null && day > 0) R.string.plans_start_early else R.string.plans_start)), actions.onStart, stringResource(R.string.program_more), it.travelsButton(TravelKey.start(routine.id)), UiIcons.Play,
                    fill = true, enabled = routine.exercises.isNotEmpty(), tone = routine.color
                ) { close ->
                    val last = routine.last
                    if (last != null && actions.onRepeat != null) LionDropdownMenuItem(stringResource(R.string.plans_repeat_last), { close(); actions.onRepeat.invoke(last.sessionId) }, icon = UiIcons.Repeat)
                    LionDropdownMenuItem(stringResource(R.string.common_edit), { close(); actions.onEdit() }, icon = UiIcons.Edit)
                }
            },
            openLabel = stringResource(R.string.plans_see_routine), onOpen = actions.onOpen
        )
    }
}

/** El botón de lo que se hace y, al lado, el que lleva a la ficha entera. */
@Composable
fun PlanButtons(main: @Composable (Modifier) -> Unit, openLabel: String, onOpen: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector = UiIcons.ChevronRight) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        main(Modifier.weight(1f))
        LionIconButton(icon, openLabel, onOpen)
    }
}

/** Los ejercicios de una rutina, cada uno con su figura y lo que pide. Si son muchos, los primeros y cuántos faltan. Con [travels], al abrirla cada uno va a su fila. */
@Composable
fun ExerciseLines(routine: RoutineLook, modifier: Modifier = Modifier, travels: Boolean = false) {
    if (routine.exercises.isEmpty()) {
        Text(stringResource(R.string.routine_no_exercises), modifier.padding(LionSpace.x8), style = LionType.body, color = LionTheme.colors.TextSecondary)
        return
    }
    val shown = if (routine.exercises.size > SHOWN + 1) SHOWN else routine.exercises.size
    Column(modifier) {
        routine.exercises.take(shown).forEach { ExerciseLine(it, routine.color, routine.id.takeIf { travels }) }
        val more = routine.exercises.size - shown
        if (more > 0) Text(
            stringResource(R.string.plans_more_exercises, more), Modifier.padding(start = LionSpace.x40 + LionSpace.x4, top = LionSpace.x4),
            style = LionType.secondary, color = LionTheme.colors.TextSecondary
        )
    }
}

@Composable
private fun ExerciseLine(line: PlannedLine, color: Color, travelsFrom: String?) {
    Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Medium).padding(vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically) {
        ExerciseMark(line.name, line.work, color, Modifier.travelsPart(travelsFrom?.let { TravelKey.mark(line.exerciseId, it) }), 34.dp)
        Text(
            line.name, Modifier.weight(1f).padding(horizontal = LionSpace.x10).wrapContentWidth(Alignment.Start).travelsPart(travelsFrom?.let { TravelKey.exercise(line.exerciseId, it) }),
            LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        Text(line.valueText(appLocale), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary, maxLines = 1)
    }
}
