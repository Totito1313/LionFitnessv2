package com.schwarckstudio.lionfitness.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GlanceDay
import com.schwarckstudio.lionfitness.domain.logic.OpenCard
import com.schwarckstudio.lionfitness.domain.model.ReadyItem
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionPageDots
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.lionPagerFling
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterMove
import com.schwarckstudio.lionfitness.ui.components.navigation.staysWith
import com.schwarckstudio.lionfitness.ui.components.navigation.travels
import com.schwarckstudio.lionfitness.ui.components.routines.startText
import com.schwarckstudio.lionfitness.ui.components.workouts.WeekMedals
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Lo que se puede hacer desde las cartas de Inicio sin plan. */
class OpenActions(
    val onStart: (routineId: String) -> Unit, val onOpen: (routineId: String) -> Unit, val onRepeat: (sessionId: String) -> Unit, val onFree: () -> Unit,
    /** Empezar y ver la que conviene: aún no está guardada. */
    val onStartSuited: () -> Unit, val onSeeSuited: () -> Unit, val onAnother: () -> Unit, val onStartReady: (ReadyItem) -> Unit, val onSeeReady: (ReadyItem) -> Unit, val onPlan: () -> Unit, val onCreate: () -> Unit
)

/**
 * Lo de arriba de Inicio cuando no se sigue ningún plan: la semana con lo hecho y, en las mismas cartas que con plan, por dónde seguir.
 * La primera es la que más sentido tiene hoy.
 */
@Composable
fun HomeOpenCards(week: List<GlanceDay>, today: Int, cards: List<OpenCard>, actions: OpenActions, modifier: Modifier = Modifier) {
    val done = week.count { it.isDone }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.home_your_week), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.title)
                Text(if (done > 0) "$done ${pluralStringResource(R.plurals.workouts_unit, done)}" else stringResource(R.string.home_week_empty), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            WeekMedals(week, today)
        }
        val pager = rememberPagerState { cards.size }
        HorizontalPager(pager, Modifier.bleed(LionSpace.x16), PaddingValues(horizontal = if (cards.size > 1) LionSpace.x32 else LionSpace.x16), pageSpacing = LionSpace.x10, beyondViewportPageCount = 1, flingBehavior = lionPagerFling(pager, most = 2)) { index ->
            Poster(cards[index], actions, Modifier.fillMaxWidth().height(cardHeight(CardHeight, AroundCard)))
        }
        if (cards.size > 1) LionPageDots(cards.size, pager.currentPage, Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun Poster(card: OpenCard, actions: OpenActions, modifier: Modifier) {
    val see = stringResource(R.string.plans_see_routine)
    when (card) {
        is OpenCard.Mine -> {
            val routine = card.routine
            val ago = routine.last?.let { ChronoUnit.DAYS.between(it.day, LocalDate.now()).toInt() }
            OpenPoster(
                routine, listOfNotNull(stringResource(R.string.home_your_routine), minutes(routine)).joinToString(", "), routine.name,
                when { ago == null -> stringResource(R.string.home_first_time); ago <= 0 -> stringResource(R.string.plans_done); else -> pluralStringResource(R.plurals.home_days_since, ago, ago) },
                startText(routine.id, stringResource(R.string.plans_start)), { actions.onStart(routine.id) }, modifier, travels = true
            ) { close ->
                LionDropdownMenuItem(see, { close(); actions.onOpen(routine.id) }, icon = UiIcons.Barbell)
                routine.last?.let { LionDropdownMenuItem(stringResource(R.string.plans_repeat_last), { close(); actions.onRepeat(it.sessionId) }, icon = UiIcons.Repeat) }
                LionDropdownMenuItem(stringResource(R.string.train_empty_title), { close(); actions.onFree() }, icon = UiIcons.Plus)
            }
        }
        is OpenCard.Suited -> {
            val routine = card.suggestion.look
            val gap = card.suggestion.gaps.firstOrNull()
            OpenPoster(
                routine, listOfNotNull(stringResource(R.string.home_suits_you), minutes(routine)).joinToString(", "), routine.name,
                gap?.let { stringResource(R.string.suggest_missing, it.need.muscle.label, it.need.done.toDouble().localText(1), it.need.goal.from) }.orEmpty(), stringResource(R.string.plans_start), actions.onStartSuited, modifier
            ) { close ->
                LionDropdownMenuItem(see, { close(); actions.onSeeSuited() }, icon = UiIcons.Barbell)
                LionDropdownMenuItem(stringResource(R.string.recommend_another), { close(); actions.onAnother() }, icon = UiIcons.Repeat)
                LionDropdownMenuItem(stringResource(R.string.train_empty_title), { close(); actions.onFree() }, icon = UiIcons.Plus)
            }
        }
        is OpenCard.Ready -> OpenPoster(
            card.item.look, listOfNotNull(stringResource(R.string.home_to_start), minutes(card.item.look)).joinToString(", "), card.item.look.name, card.item.routine.note, stringResource(R.string.plans_start), { actions.onStartReady(card.item) }, modifier
        ) { close ->
            LionDropdownMenuItem(see, { close(); actions.onSeeReady(card.item) }, icon = UiIcons.Barbell)
            LionDropdownMenuItem(stringResource(R.string.train_empty_title), { close(); actions.onFree() }, icon = UiIcons.Plus)
        }
        OpenCard.Plan -> OpenPoster(null, stringResource(R.string.home_plan_kicker), stringResource(R.string.home_plan_title), stringResource(R.string.home_plan_text), stringResource(R.string.home_plan_make), actions.onPlan, modifier, icon = UiIcons.Calendar)
        OpenCard.Create -> OpenPoster(null, stringResource(R.string.home_create_kicker), stringResource(R.string.home_create_title), stringResource(R.string.home_create_text), stringResource(R.string.plans_empty_routines_title), actions.onCreate, modifier, icon = UiIcons.Plus)
    }
}

private fun minutes(routine: RoutineLook): String? = routine.minutes.takeIf { it > 0 }?.let { "$it min" }

/** Una carta con el color y el cuerpo de [routine]; sin ella, gris y en reposo. Con [menu], el botón lleva más opciones. */
@Composable
private fun OpenPoster(
    routine: RoutineLook?, kicker: String, title: String, note: String, button: String, onClick: () -> Unit, modifier: Modifier, icon: ImageVector = UiIcons.Play, travels: Boolean = false, menu: (@Composable ColumnScope.(close: () -> Unit) -> Unit)? = null
) {
    val ink = LionTheme.colors.OnDark
    val color = routine?.color ?: LionTheme.colors.RoutineOther
    val corner = LionTheme.tokens.poster.radius.dp
    val bold = LionType.body.copy(fontWeight = FontWeight.Bold)
    val move = rememberPosterMove(routine.takeIf { travels }, cardPose(LionTheme.tokens.poster.body.dp, corner = corner))
    Box((if (travels) modifier.travels(routine, move) else modifier).poster(color, RoundedCornerShape(corner))) {
        DayBody(routine, color, move.pose, move.isMoving)
        Column(Modifier.staysWith(move).fillMaxSize().padding(start = LionSpace.x22, end = LionSpace.x14, top = LionSpace.x18, bottom = LionSpace.x14)) {
            Text(kicker, style = bold, color = ink, maxLines = 1)
            BasicText(title, Modifier.fillMaxWidth(0.76f), LionType.display.copy(color = ink), maxLines = 2, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(LionType.section.fontSize, LionType.display.fontSize))
            Text(note, Modifier.fillMaxWidth(0.7f).padding(top = LionSpace.x2), ink, style = bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (routine != null) Row(Modifier.padding(top = LionSpace.x12).clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                routine.exercises.take(MostMarks).forEach { ExerciseMark(it.name, it.work, ink.copy(alpha = LionTheme.tokens.poster.button), size = LionSize.Medium) }
            }
            Spacer(Modifier.weight(1f))
            val wide = Modifier.fillMaxWidth(if (LocalDensity.current.fontScale > 1.15f) 1f else ButtonShare)
            if (menu != null) LionSplitButton(button, onClick, stringResource(R.string.program_more), wide, icon, fill = true, tone = ink, menu = menu)
            else LionButton(button, onClick, wide, icon = icon, tone = ink)
        }
    }
}
