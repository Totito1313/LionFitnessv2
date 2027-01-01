package com.schwarckstudio.lionfitness.ui.screens.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.FirstPlan
import com.schwarckstudio.lionfitness.domain.logic.PlannedSession
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.SessionKind
import com.schwarckstudio.lionfitness.domain.logic.note
import com.schwarckstudio.lionfitness.ui.components.blocks.LoadingBarbell
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.weekDayName
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.DayOfWeek
import java.time.format.TextStyle

// El plan que sale

@Composable
internal fun ColumnScope.PlanStep(plan: FirstPlan?) {
    if (plan == null) return Box(Modifier.fillMaxWidth().height(PosterTall), Alignment.Center) { LionSpinner(size = LionSize.Loader) }
    PlanPoster(plan)
    var open by rememberSaveable { mutableIntStateOf(-1) }
    plan.sessions.forEach { session ->
        LionPill(open == session.day, { open = if (open == session.day) -1 else session.day }, Modifier.padding(top = LionSpace.x6), header = {
            PillHeader(session.name, stringResource(R.string.start_plan_day, weekDayName(session.day), session.kind.begins), stringResource(R.string.start_minutes_value, session.draft.minutes)) {
                BodyMedal(session.kind.work, session.kind.tone.color, kind = session.kind.tone)
            }
        }) {
            session.draft.exercises.forEach { line ->
                Row(Modifier.fillMaxWidth().padding(vertical = LionSpace.x4), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                    ExerciseMark(line.exercise.name, line.exercise.work, session.kind.tone.color, size = LionSize.Medium)
                    Text(line.exercise.name, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Medium))
                    Text(line.seconds?.let { stringResource(R.string.start_plan_holds, line.sets, it) } ?: stringResource(R.string.start_plan_sets, line.sets, line.repsText), style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary)
                }
            }
        }
    }
    LionCard(Modifier.fillMaxWidth().padding(top = LionSpace.x10), contentPadding = PaddingValues(horizontal = LionSpace.x18, vertical = LionSpace.x14), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Reason(pluralStringResource(R.plurals.start_plan_times, plan.timesEach, plan.timesEach))
        Reason(stringResource(R.string.start_plan_volume, plan.setsEach))
        plan.answers.care.distinctBy { it.area }.forEach { Reason(it.note) }
        plan.short?.let { Reason(stringResource(R.string.start_plan_short, it), isGood = false) }
        if (plan.missing.isNotEmpty()) Reason(stringResource(R.string.start_plan_no_pull), isGood = false)
        Reason(stringResource(R.string.start_plan_weights), isGood = false)
    }
}

@Composable
private fun PlanPoster(plan: FirstPlan) {
    val ink = LionTheme.colors.OnDark
    val kind = plan.sessions.firstOrNull { it.kind.tone == RoutineKind.Pull }?.kind ?: SessionKind.UpperB
    Box(Modifier.fillMaxWidth().height(PosterTall).poster(kind.tone.color, RoundedCornerShape(LionTheme.tokens.poster.radius.dp))) {
        BodyPoster(kind.work, PlanBody, Modifier.fillMaxSize(), kind.tone, centerX = 0.76f, focusY = 0.5f)
        Column(Modifier.fillMaxHeight().padding(LionSpace.x20)) {
            Text(stringResource(R.string.start_plan_kicker), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink)
            Text(plan.title, Modifier.width(PlanTitle).semantics { heading() }, ink, style = LionType.headline)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.start_plan_total, pluralStringResource(R.plurals.start_days, plan.sessions.size, plan.sessions.size), hours(plan.minutes)), style = LionType.body.copy(fontWeight = FontWeight.Bold), color = ink)
        }
    }
}

@Composable
private fun hours(minutes: Int): String = if (minutes < 60) stringResource(R.string.start_minutes_value, minutes) else if (minutes % 60 == 0) stringResource(R.string.start_hours, minutes / 60) else stringResource(R.string.start_hours_minutes, minutes / 60, minutes % 60)

private val PosterTall = 196.dp
private val PlanBody = 470.dp
private val PlanTitle = 232.dp

@Composable
private fun Reason(text: String, isGood: Boolean = true) = Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    Icon(if (isGood) UiIcons.Check else UiIcons.Info, null, Modifier.padding(top = LionSpace.x2).size(LionIcon.Medium), if (isGood) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary)
    Text(text, style = LionType.body, color = LionTheme.colors.TextPrimary)
}

@Composable
internal fun PlanButtons(state: OnboardingUiState, onUse: () -> Unit, onEdit: () -> Unit, onAlone: () -> Unit) {
    val ready = state.plan?.sessions?.isNotEmpty() == true
    LionButton(stringResource(R.string.start_plan_use), onUse, Modifier.fillMaxWidth(), enabled = ready, loading = state.isSaving)
    Row(Modifier.fillMaxWidth().padding(top = LionSpace.x4), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        LionButton(stringResource(R.string.start_plan_edit), onEdit, Modifier.weight(1f), LionButtonStyle.Ghost, LionButtonSize.Medium, enabled = ready && !state.isSaving)
        LionButton(stringResource(R.string.start_plan_alone), onAlone, Modifier.weight(1f), LionButtonStyle.Ghost, LionButtonSize.Medium, enabled = !state.isSaving)
    }
}

// Los avisos

@Composable
internal fun ColumnScope.NoticesStep(plan: FirstPlan?) {
    Spacer(Modifier.height(LionSpace.x32))
    StartTitle(stringResource(R.string.start_notices_title), stringResource(R.string.start_notices_note))
    LockScreen(plan?.sessions?.firstOrNull())
}

/** Cómo se ve la serie en la pantalla de bloqueo, con el primer ejercicio del plan. */
@Composable
private fun LockScreen(session: PlannedSession?) {
    val locale = appLocale
    val ink = LionTheme.colors.OnDark
    val tone = (session?.kind?.tone ?: RoutineKind.Push).color.asGround()
    val line = session?.draft?.exercises?.firstOrNull()
    val said = stringResource(R.string.start_notices_sample)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = LionSpace.x14).height(LockTall).clip(RoundedCornerShape(topStart = LockRound, topEnd = LockRound)).background(Brush.verticalGradient(0.3f to tone, 0.98f to tone.copy(alpha = 0f)))
            .clearAndSetSemantics { contentDescription = said }
    ) {
        Column(Modifier.fillMaxWidth().padding(top = LionSpace.x32), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(remember { LocalTime.now().format(DateTimeFormatter.ofPattern("H:mm")) }, style = LionType.hero, color = ink)
            Text(remember(locale) { LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)).substringBeforeLast(if (locale.language == "es") " de " else ",") }, style = LionType.body, color = ink)
        }
        LionCard(Modifier.align(Alignment.BottomCenter).padding(LionSpace.x12).fillMaxWidth(), color = LionTheme.colors.Sheet) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
                if (line != null) ExerciseMark(line.exercise.name, line.exercise.work, tone, size = LionSize.Medium)
                Column(Modifier.weight(1f)) {
                    Text(line?.exercise?.name ?: stringResource(R.string.start_notices_rest), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1)
                    Text(stringResource(R.string.start_notices_set, 1, line?.sets ?: 3), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                }
                Text("1:12", style = LionType.section, color = LionTheme.colors.TextPrimary)
            }
            Row(Modifier.fillMaxWidth().padding(top = LionSpace.x12), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                repeat(10) { Box(Modifier.weight(1f).height(LionSpace.x8).background(if (it < 6) LionTheme.colors.Primary else LionTheme.colors.Track, LionShapes.Pill)) }
            }
        }
    }
}

private val LockTall = 288.dp
private val LockRound = 44.dp

/** Pide el permiso una vez, con para qué es a la vista. El recordatorio de los días solo si hay días y la persona quiere. */
@Composable
internal fun ColumnScope.NoticesButtons(hasPlan: Boolean, onReminder: (Boolean) -> Unit, onDone: () -> Unit) {
    var remind by rememberSaveable { mutableStateOf(true) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onReminder(granted && hasPlan && remind)
        onDone()
    }
    if (hasPlan) LionCard(Modifier.fillMaxWidth().padding(bottom = LionSpace.x14), shape = LionShapes.RowPill, contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x2)) {
        LionSwitchRow(stringResource(R.string.start_notices_days), remind, { remind = it }, icon = UiIcons.Calendar, subtitle = stringResource(R.string.start_notices_days_note))
    }
    LionButton(stringResource(R.string.start_notices_on), {
        if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS) else { onReminder(hasPlan && remind); onDone() }
    }, Modifier.fillMaxWidth())
    LionButton(stringResource(R.string.start_not_now), onDone, Modifier.fillMaxWidth().padding(top = LionSpace.x4), LionButtonStyle.Ghost, LionButtonSize.Medium)
}

// Listo

@Composable
internal fun ReadyStep(state: OnboardingUiState, exits: OnboardingExits) {
    val today = remember { LocalDate.now() }
    val now = state.sessionOn(today)
    val next = now ?: state.sessionAfter(today)
    val kind = next?.kind ?: SessionKind.UpperA
    val color = kind.tone.color.asGround()
    val ink = LionTheme.colors.OnDark
    LightStatusIcons(true)
    Box(Modifier.fillMaxSize().background(color)) {
        BodyPoster(kind.work, ReadyBody, Modifier.fillMaxSize(), kind.tone, focusY = 0.6f)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to color, 0.3f to color, 0.46f to color.copy(alpha = 0f), 0.74f to color.copy(alpha = 0f), 0.9f to color)))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = LionSpace.x20, vertical = LionSpace.x16), horizontalAlignment = Alignment.CenterHorizontally) {
            LoadingBarbell(StartPlates, StartPlates.size, Modifier.fillMaxWidth().padding(top = LionSpace.x20).height(ReadyBar), marksNext = false, onPoster = true)
            Text(
                state.name?.let { stringResource(R.string.start_ready_name, it) } ?: stringResource(R.string.start_ready), Modifier.fillMaxWidth().padding(top = LionSpace.x20).semantics { heading() }, ink, style = LionType.hero, textAlign = TextAlign.Center
            )
            Text(
                when {
                    next == null -> stringResource(R.string.start_ready_alone)
                    now != null -> stringResource(R.string.start_ready_today, now.name, now.draft.exercises.size, now.draft.minutes)
                    else -> stringResource(R.string.start_ready_next, DayOfWeek.of(next.day + 1).getDisplayName(TextStyle.FULL, appLocale), next.name)
                }, Modifier.padding(top = LionSpace.x4), ink, style = LionType.body.copy(fontWeight = FontWeight.Medium), textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(1f))
            val routine = next?.let { state.saved?.routines?.get(it.day) }
            if (routine != null) LionButton(
                if (now != null) stringResource(R.string.start_ready_go) else stringResource(R.string.start_ready_go_early, next.name), { exits.onTrain(routine) }, Modifier.fillMaxWidth(), icon = UiIcons.Play, style = LionButtonStyle.OnHero
            ) else LionButton(stringResource(R.string.start_ready_create), exits.onCreate, Modifier.fillMaxWidth(), icon = UiIcons.Plus, style = LionButtonStyle.OnHero)
            LionButton(stringResource(R.string.start_ready_home), exits.onHome, Modifier.fillMaxWidth().padding(top = LionSpace.x8), LionButtonStyle.OnHeroSoft)
        }
    }
}

private val ReadyBody = 860.dp
private val ReadyBar = 88.dp
